package letshangllc.stretchingroutinespro.review;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlayReviewPromptTest {

    @Test
    public void amazonDeepLink_usesPackageName() {
        assertEquals(
                "amzn://apps/android?p=letshangllc.stretchingroutinespro",
                PlayReviewPrompt.amazonDeepLink("letshangllc.stretchingroutinespro")
        );
    }

    @Test
    public void amazonHttpsLink_usesPackageName() {
        assertEquals(
                "https://www.amazon.com/gp/mas/dl/android?p=letshangllc.stretchingroutinespro",
                PlayReviewPrompt.amazonHttpsLink("letshangllc.stretchingroutinespro")
        );
    }

    @Test
    public void amazonInstallerConstant_matchesVenezia() {
        assertEquals("com.amazon.venezia", PlayReviewPrompt.AMAZON_INSTALLER);
        assertEquals("com.android.vending", PlayReviewPrompt.PLAY_STORE_PACKAGE);
    }

    @Test
    public void thresholds_matchIosStyleGates() throws Exception {
        // Reflect private constants via naming contract used in docs / iOS parity.
        java.lang.reflect.Field opens = PlayReviewPrompt.class.getDeclaredField("MIN_OPENS");
        opens.setAccessible(true);
        java.lang.reflect.Field actions = PlayReviewPrompt.class.getDeclaredField("MIN_ACTIONS");
        actions.setAccessible(true);
        assertEquals(3, opens.getInt(null));
        assertEquals(2, actions.getInt(null));
        assertTrue(opens.getInt(null) >= 3);
        assertFalse(actions.getInt(null) < 2);
    }
}
