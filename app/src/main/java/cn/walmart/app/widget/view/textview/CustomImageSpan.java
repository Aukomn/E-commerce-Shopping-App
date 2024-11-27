package cn.walmart.app.widget.view.textview;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * @author j0d0pdy
 */
public class CustomImageSpan extends ImageSpan {
    private final int size;

    public CustomImageSpan(Drawable drawable, int size) {
        super(drawable);
        this.size = size;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end,
                       @Nullable Paint.FontMetricsInt fontMetricsInt) {
//        Drawable drawable = getDrawable();
//        Rect rect = drawable.getBounds();
//
//        if (fontMetricsInt != null) {
//            Paint.FontMetricsInt fm = paint.getFontMetricsInt();
//            int lineHeight = fm.bottom - fm.top;
//            int drHeight = size == -1 ? lineHeight : size;
//            int centerY = fm.top + lineHeight / 2;
//
//            fontMetricsInt.top = centerY - drHeight / 2;
//            fontMetricsInt.ascent = centerY - drHeight / 2;
//            fontMetricsInt.descent = centerY + drHeight / 2;
//            fontMetricsInt.bottom = centerY + drHeight / 2;
//        }
//        return size == -1 ? rect.right : size;
        return size;
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                     float x, int top, int y, int bottom, @NonNull Paint paint) {
        Drawable drawable = getDrawable();
        canvas.save();

        Paint.FontMetricsInt fm = paint.getFontMetricsInt();
        int lineHeight = fm.bottom - fm.top;
        int drHeight = size == -1 ? lineHeight : size;
        int centerY = y + fm.ascent + (fm.descent - fm.ascent) / 2;
        int transY = centerY - drHeight / 2;

        canvas.translate(x, transY);
        drawable.setBounds(0, 0, size == -1 ? drawable.getBounds().right : size, drHeight);
        drawable.draw(canvas);
        canvas.restore();
    }
}
