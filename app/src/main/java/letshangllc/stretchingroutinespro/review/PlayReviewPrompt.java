package letshangllc.stretchingroutinespro.review;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AlertDialog;

import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import letshangllc.stretchingroutinespro.R;

/**
 * In-app review preask matching iOS AppStoreReviewPrompt / Chase's other apps.
 * At most once per versionName.
 */
public final class PlayReviewPrompt {
    private static final String PREFS = "AppStoreReviewPrompt";
    private static final String OPEN_COUNT = "openCount";
    private static final String ACTION_COUNT = "successfulActionCount";
    private static final String LAST_VERSION = "lastPromptedVersion";

    private static final int MIN_OPENS = 3;
    private static final int MIN_ACTIONS = 2;
    private static final long REQUEST_DELAY_MS = 400L;

    private PlayReviewPrompt() {
    }

    public static void recordOpen(Context context) {
        SharedPreferences prefs = prefs(context);
        prefs.edit().putInt(OPEN_COUNT, prefs.getInt(OPEN_COUNT, 0) + 1).apply();
    }

    /** Call after finishing a stretch routine. Invokes {@code after} when the flow can continue. */
    public static void recordSuccessfulActionAndMaybeRequest(Activity activity, Runnable after) {
        Runnable continueWith = after == null ? () -> {
        } : after;
        if (activity == null || activity.isFinishing()) {
            continueWith.run();
            return;
        }
        SharedPreferences prefs = prefs(activity);
        int actionCount = prefs.getInt(ACTION_COUNT, 0) + 1;
        prefs.edit().putInt(ACTION_COUNT, actionCount).apply();

        int openCount = prefs.getInt(OPEN_COUNT, 0);
        if (openCount < MIN_OPENS || actionCount < MIN_ACTIONS) {
            continueWith.run();
            return;
        }

        String currentVersion = versionName(activity);
        if (currentVersion.isEmpty()
                || currentVersion.equals(prefs.getString(LAST_VERSION, null))) {
            continueWith.run();
            return;
        }

        // Mark this version before presenting so rapid finishes don't stack dialogs.
        prefs.edit().putString(LAST_VERSION, currentVersion).apply();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing()) {
                continueWith.run();
                return;
            }
            presentEnjoymentPreask(activity, continueWith);
        }, REQUEST_DELAY_MS);
    }

    private static void presentEnjoymentPreask(Activity activity, Runnable after) {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.review_title)
                .setMessage(R.string.review_message)
                .setNegativeButton(R.string.review_no, (d, w) -> after.run())
                .setPositiveButton(R.string.review_yes, (d, w) -> {
                    requestPlayReview(activity);
                    after.run();
                })
                .setOnCancelListener(d -> after.run())
                .show();
    }

    private static void requestPlayReview(Activity activity) {
        ReviewManager manager = ReviewManagerFactory.create(activity);
        manager.requestReviewFlow().addOnCompleteListener(task -> {
            if (task.isSuccessful() && !activity.isFinishing()) {
                manager.launchReviewFlow(activity, task.getResult());
            }
        });
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String versionName(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.versionName == null ? "" : info.versionName;
        } catch (Exception e) {
            return "";
        }
    }

    /** Visible for unit tests. */
    public static void resetForTests(Context context) {
        prefs(context).edit().clear().apply();
    }

    public static int getOpenCount(Context context) {
        return prefs(context).getInt(OPEN_COUNT, 0);
    }

    public static int getActionCount(Context context) {
        return prefs(context).getInt(ACTION_COUNT, 0);
    }

    public static String getLastPromptedVersion(Context context) {
        return prefs(context).getString(LAST_VERSION, null);
    }
}
