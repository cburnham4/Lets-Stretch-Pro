package letshangllc.stretchingroutinespro.content;

import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ContentRepositoryParseTest {

    private static final String SAMPLE = "{"
            + "\"Updated\":\"10/04/2026\","
            + "\"Routines\":{"
            + "\"Back Stretches\":{\"Stretches\":[\"Cat Pose\"],\"downloadURL\":\"https://example/content/images/routines/back-stretches.png\"},"
            + "\"Full Body\":{\"Stretches\":[\"Plank\"],\"downloadURL\":\"https://example/content/images/routines/full-body.png\"}"
            + "},"
            + "\"Stretches\":{"
            + "\"Cat Pose\":{\"name\":\"Cat Pose\",\"instructions\":\"Round your back\",\"time\":15,\"downloadURL\":\"https://example/content/images/stretches/cat-pose.png\"},"
            + "\"Plank\":{\"name\":\"Plank\",\"instructions\":\"Hold plank\",\"time\":30,\"downloadURL\":\"https://example/content/images/stretches/plank.png\"}"
            + "}"
            + "}";

    @Test
    public void parsesRoutinesAndStretches() throws Exception {
        JSONObject root = new JSONObject(SAMPLE);
        JSONObject routinesObj = root.getJSONObject("Routines");
        List<String> names = new ArrayList<>();
        Iterator<String> keys = routinesObj.keys();
        while (keys.hasNext()) {
            names.add(keys.next());
        }
        Collections.sort(names);
        assertEquals(2, names.size());
        assertEquals("Back Stretches", names.get(0));
        assertEquals("Full Body", names.get(1));

        JSONObject stretches = root.getJSONObject("Stretches");
        assertTrue(stretches.has("Cat Pose"));
        assertEquals(15, stretches.getJSONObject("Cat Pose").getInt("time"));
        assertEquals(30, stretches.getJSONObject("Plank").getInt("time"));
        assertEquals("10/04/2026", root.getString("Updated"));
    }

    @Test
    public void assetPathFromRemoteUrl_stripsQuery() {
        String remote = "https://raw.githubusercontent.com/cburnham4/LetsStretch/master/content/images/stretches/cat-pose.png?v=20261004";
        assertEquals("content/images/stretches/cat-pose.png", ContentImages.assetPathFromRemoteUrl(remote));
    }

    @Test
    public void assetPathFromRemoteUrl_nullSafe() {
        assertEquals(null, ContentImages.assetPathFromRemoteUrl(null));
        assertEquals(null, ContentImages.assetPathFromRemoteUrl("https://example.com/no-marker.png"));
    }

    @Test
    public void appSettingsClamp() {
        assertEquals(1, letshangllc.stretchingroutinespro.settings.AppSettings.clamp(0));
        assertEquals(10, letshangllc.stretchingroutinespro.settings.AppSettings.clamp(99));
        assertEquals(5, letshangllc.stretchingroutinespro.settings.AppSettings.clamp(5));
        assertFalse(letshangllc.stretchingroutinespro.settings.AppSettings.MIN_REST_SECONDS > 1);
    }
}
