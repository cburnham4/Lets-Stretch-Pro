package letshangllc.stretchingroutinespro.review;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AlertDialog;

import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import letshangllc.stretchingroutinespro.R;

/**
 * In-app review preask matching iOS AppStoreReviewPrompt / Chase's other apps.
 * At most once per versionName.
 *
 * <p>Google Play installs use Play In-App Review. Amazon Appstore / Fire devices
 * (or when Play review is unavailable) open the Amazon listing instead.
 * No interstitial ads.
 */
public final class PlayReviewPrompt {
    private static final String PREFS = "AppStoreReviewPrompt";
    private static final String OPEN_COUNT = "openCount";
    private static final String ACTION_COUNT = "successfulActionCount";
    private static final String LAST_VERSION = "lastPromptedVersion";

    private static final int MIN_OPENS = 3;
    private static final int MIN_ACTIONS = 2;
    private static final long REQUEST_DELAY_MS = 400L;

    static final String AMAZON_INSTALLER = "com.amazon.venezia";
    static final String PLAY_STORE_PACKAGE = "com.android.vending";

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
                    requestReview(activity);
                    after.run();
                })
                .setOnCancelListener(d -> after.run())
                .show();
    }

    /**
     * Prefer Play In-App Review on Google Play installs; fall back to Amazon listing
     * when installed from Amazon Appstore, Play Store is missing, or Play review fails.
     */
    private static void requestReview(Activity activity) {
        if (shouldUseAmazonListing(activity)) {
            openAmazonListing(activity);
            return;
        }
        requestPlayReviewWithAmazonFallback(activity);
    }

    static boolean shouldUseAmazonListing(Context context) {
        return isAmazonInstall(context) || !isPlayStoreInstalled(context);
    }

    static boolean isAmazonInstall(Context context) {
        String installer = installerPackageName(context);
        return AMAZON_INSTALLER.equals(installer);
    }

    static boolean isPlayStoreInstalled(Context context) {
        return isPackageInstalled(context, PLAY_STORE_PACKAGE);
    }

    static String installerPackageName(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            String packageName = context.getPackageName();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                String installer = pm.getInstallSourceInfo(packageName).getInstallingPackageName();
                return installer == null ? "" : installer;
            }
            String installer = pm.getInstallerPackageName(packageName);
            return installer == null ? "" : installer;
        } catch (Exception e) {
            return "";
        }
    }

    static boolean isPackageInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static String amazonDeepLink(String packageName) {
        return "amzn://apps/android?p=" + packageName;
    }

    static String amazonHttpsLink(String packageName) {
        return "https://www.amazon.com/gp/mas/dl/android?p=" + packageName;
    }

    private static void requestPlayReviewWithAmazonFallback(Activity activity) {
        try {
            ReviewManager manager = ReviewManagerFactory.create(activity);
            manager.requestReviewFlow().addOnCompleteListener(task -> {
                if (activity.isFinishing()) {
                    return;
                }
                if (task.isSuccessful()) {
                    manager.launchReviewFlow(activity, task.getResult());
                    return;
                }
                // Play In-App Review failed (typical on Fire / Amazon when Play APIs are absent).
                if (shouldUseAmazonListing(activity)) {
                    openAmazonListing(activity);
                }
            });
        } catch (Exception e) {
            if (shouldUseAmazonListing(activity)) {
                openAmazonListing(activity);
            }
        }
    }

    static void openAmazonListing(Context context) {
        String packageName = context.getPackageName();
        Intent deepLink = new Intent(Intent.ACTION_VIEW, Uri.parse(amazonDeepLink(packageName)));
        deepLink.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(deepLink);
        } catch (ActivityNotFoundException e) {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(amazonHttpsLink(packageName)));
            web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                context.startActivity(web);
            } catch (ActivityNotFoundException ignored) {
                // No browser / store handler available.
            }
        }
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
