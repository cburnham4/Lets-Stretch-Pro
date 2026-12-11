package letshangllc.stretchingroutinespro.content;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Offline-first content loader matching iOS APIRequests: seed from assets, optionally refresh.
 */
public final class ContentRepository {
    private static final String TAG = "ContentRepository";
    private static final String PREFS = "lets_stretch_content";
    private static final String KEY_DATE = "DateUpdated";
    private static final String KEY_JSON = "CachedContentJson";
    private static final String REMOTE_URL =
            "https://raw.githubusercontent.com/cburnham4/LetsStretch/master/content/data/content.json";
    private static final String ASSET_PATH = "content/data/content.json";

    /** Stable built-in ids (avoid SQLite custom routine collisions). */
    private static final Map<String, Integer> ROUTINE_IDS;
    static {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Back Stretches", 99999);
        map.put("Morning Stretches", 99998);
        map.put("Full Body", 99997);
        map.put("Leg Stretches", 99996);
        map.put("Desk Reset", 99994);
        map.put("Calf & Achilles", 99993);
        ROUTINE_IDS = Collections.unmodifiableMap(map);
    }

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private final Context appContext;
    private final SharedPreferences prefs;
    private final Object lock = new Object();
    private List<RoutineContent> routines = Collections.emptyList();
    private Map<String, StretchContent> stretchesByName = Collections.emptyMap();
    private String updated = "";

    public ContentRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public interface Callback {
        void onContentReady(boolean fromNetwork);
    }

    /** Load archived or bundled content synchronously for immediate UI. */
    public void ensureSeeded() {
        synchronized (lock) {
            if (!routines.isEmpty() && !stretchesByName.isEmpty()) {
                return;
            }
            String cached = prefs.getString(KEY_JSON, null);
            if (cached != null && applyJson(cached)) {
                return;
            }
            String bundled = readAsset(ASSET_PATH);
            if (bundled != null) {
                applyJson(bundled);
            }
        }
    }

    public List<RoutineContent> getRoutines() {
        synchronized (lock) {
            return new ArrayList<>(routines);
        }
    }

    public StretchContent getStretch(String name) {
        synchronized (lock) {
            return stretchesByName.get(name);
        }
    }

    public List<StretchContent> stretchesForRoutine(RoutineContent routine) {
        List<StretchContent> out = new ArrayList<>();
        for (String name : routine.stretchNames) {
            StretchContent stretch = getStretch(name);
            if (stretch != null) {
                out.add(stretch);
            }
        }
        return out;
    }

    public RoutineContent findRoutineById(int id) {
        synchronized (lock) {
            for (RoutineContent routine : routines) {
                if (routine.id == id) {
                    return routine;
                }
            }
            return null;
        }
    }

    public boolean isBuiltInRoutineId(int id) {
        return id >= 99990;
    }

    public Integer iconResForRoutine(String name) {
        switch (name) {
            case "Back Stretches":
                return letshangllc.stretchingroutinespro.R.drawable.routine_back;
            case "Full Body":
                return letshangllc.stretchingroutinespro.R.drawable.routine_full_body;
            case "Leg Stretches":
                return letshangllc.stretchingroutinespro.R.drawable.routine_legs;
            case "Morning Stretches":
                return letshangllc.stretchingroutinespro.R.drawable.routine_morning;
            case "Desk Reset":
                return letshangllc.stretchingroutinespro.R.drawable.routine_desk;
            case "Calf & Achilles":
                return letshangllc.stretchingroutinespro.R.drawable.routine_calf;
            default:
                return null;
        }
    }

    /** Optional background refresh like iOS getDateUpdated. */
    public void refreshIfNeeded(Callback callback) {
        IO.execute(() -> {
            boolean networkOk = false;
            try {
                String remote = download(REMOTE_URL);
                if (remote != null && applyJson(remote)) {
                    prefs.edit().putString(KEY_JSON, remote).putString(KEY_DATE, updated).apply();
                    networkOk = true;
                }
            } catch (Exception e) {
                Log.w(TAG, "Content refresh failed; keeping local seed", e);
            }
            boolean finalNetworkOk = networkOk;
            if (callback != null) {
                callback.onContentReady(finalNetworkOk);
            }
        });
    }

    private boolean applyJson(String json) {
        try {
            JSONObject root = new JSONObject(json);
            Map<String, StretchContent> stretchMap = new HashMap<>();
            JSONObject stretchesObj = root.optJSONObject("Stretches");
            if (stretchesObj != null) {
                Iterator<String> keys = stretchesObj.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject value = stretchesObj.getJSONObject(key);
                    String name = value.optString("name", key);
                    String instructions = value.optString("instructions", "");
                    int time = value.optInt("time", 30);
                    String imageUrl = value.optString("downloadURL", "");
                    stretchMap.put(name, new StretchContent(name, instructions, time, imageUrl));
                }
            }

            List<RoutineContent> routineList = new ArrayList<>();
            JSONObject routinesObj = root.optJSONObject("Routines");
            if (routinesObj != null) {
                List<String> names = new ArrayList<>();
                Iterator<String> keys = routinesObj.keys();
                while (keys.hasNext()) {
                    names.add(keys.next());
                }
                Collections.sort(names);
                for (String name : names) {
                    JSONObject value = routinesObj.getJSONObject(name);
                    JSONArray stretchArr = value.optJSONArray("Stretches");
                    List<String> stretchNames = new ArrayList<>();
                    if (stretchArr != null) {
                        for (int i = 0; i < stretchArr.length(); i++) {
                            stretchNames.add(stretchArr.getString(i));
                        }
                    }
                    String imageUrl = value.optString("downloadURL", "");
                    int id = value.optInt("id", 0);
                    if (id == 0) {
                        Integer mapped = ROUTINE_IDS.get(name);
                        id = mapped != null ? mapped : (99000 + Math.abs(name.hashCode() % 900));
                    }
                    routineList.add(new RoutineContent(id, name, imageUrl, stretchNames));
                }
            }

            synchronized (lock) {
                this.stretchesByName = stretchMap;
                this.routines = routineList;
                this.updated = root.optString("Updated", "");
            }
            return !routineList.isEmpty() && !stretchMap.isEmpty();
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse content.json", e);
            return false;
        }
    }

    private String readAsset(String path) {
        try (InputStream in = appContext.getAssets().open(path);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (Exception e) {
            Log.e(TAG, "Missing asset " + path, e);
            return null;
        }
    }

    private String download(String urlString) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setRequestMethod("GET");
        conn.setUseCaches(false);
        try (InputStream in = conn.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }
}
