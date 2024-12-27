package cn.walmart.app.wemwidget.glide;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import androidx.annotation.ColorInt;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;

import java.security.MessageDigest;

/**
 * @author j0d0pdy
 */
public class OverlayTransformation extends BitmapTransformation {
    private final @ColorInt int color;
    private final float alpha;

    public OverlayTransformation(@ColorInt int color, float alpha) {
        this.color = color;
        this.alpha = alpha;
    }

    @Override
    protected Bitmap transform(BitmapPool pool, Bitmap source, int outWidth, int outHeight) {
        if (source == null) return null;

        // Create a new bitmap with the same dimensions
        Bitmap result = pool.get(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);

        // Create Canvas and Paint for drawing
        Canvas canvas = new Canvas(result);

        // First draw the original image
        Paint paint = new Paint();
        canvas.drawBitmap(source, 0, 0, paint);

        // Then draw the white overlay
        paint.setColor(color);
        paint.setAlpha((int) (255 * alpha));
        canvas.drawRect(0, 0, source.getWidth(), source.getHeight(), paint);

        return result;
    }

    @Override
    public void updateDiskCacheKey(MessageDigest messageDigest) {
        messageDigest.update((color + "_overlay_" + alpha).getBytes());
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof OverlayTransformation;
    }

    @Override
    public int hashCode() {
        return (color + "_overlay_" + alpha).hashCode();
    }
}