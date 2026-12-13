package letshangllc.stretchingroutinespro.settings;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * App settings mirrored from iOS AppSettings.
 */
public final class AppSettings {
    private static final String PREFS = "lets_stretch_settings";
    private static final String KEY_REST = "RestSecondsBetweenStretches";

    public static final int MIN_REST_SECONDS = 1;
    public static final int MAX_REST_SECONDS = 10;
    public static final int DEFAULT_REST_SECONDS = 5;

    private AppSettings() {
    }

    public static int getRestSeconds(Context context) {
        SharedPreferences prefs = prefs(context);
        if (!prefs.contains(KEY_REST)) {
            return DEFAULT_REST_SECONDS;
        }
        return clamp(prefs.getInt(KEY_REST, DEFAULT_REST_SECONDS));
    }

    public static void setRestSeconds(Context context, int seconds) {
        prefs(context).edit().putInt(KEY_REST, clamp(seconds)).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int clamp(int value) {
        return Math.max(MIN_REST_SECONDS, Math.min(MAX_REST_SECONDS, value));
    }
}
