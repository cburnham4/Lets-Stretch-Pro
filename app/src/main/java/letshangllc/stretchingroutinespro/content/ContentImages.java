package letshangllc.stretchingroutinespro.content;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import letshangllc.stretchingroutinespro.R;

/**
 * Resolve stretch/routine art from bundled assets first (iOS ContentImages parity).
 */
public final class ContentImages {
    private static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private ContentImages() {
    }

    public static String assetPathFromRemoteUrl(String remoteUrl) {
        if (remoteUrl == null) {
            return null;
        }
        int marker = remoteUrl.indexOf("/content/");
        if (marker < 0) {
            return null;
        }
        String relative = remoteUrl.substring(marker + 1); // content/...
        int query = relative.indexOf('?');
        if (query >= 0) {
            relative = relative.substring(0, query);
        }
        return relative;
    }

    public static Bitmap decodeAsset(Context context, String assetPath) {
        if (assetPath == null) {
            return null;
        }
        AssetManager assets = context.getAssets();
        try (InputStream in = assets.open(assetPath)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void load(Context context, ImageView imageView, String remoteUrl, Integer placeholderRes) {
        final int placeholder = placeholderRes != null
                ? placeholderRes
                : R.drawable.standing_yoga_stretch;
        imageView.setImageResource(placeholder);
        imageView.setTag(remoteUrl);

        String assetPath = assetPathFromRemoteUrl(remoteUrl);
        if (assetPath == null) {
            return;
        }
        final String tag = remoteUrl;
        IO.execute(() -> {
            Bitmap bitmap = decodeAsset(context.getApplicationContext(), assetPath);
            if (bitmap == null) {
                return;
            }
            imageView.post(() -> {
                Object current = imageView.getTag();
                if (tag.equals(current)) {
                    imageView.setImageBitmap(bitmap);
                }
            });
        });
    }
}
