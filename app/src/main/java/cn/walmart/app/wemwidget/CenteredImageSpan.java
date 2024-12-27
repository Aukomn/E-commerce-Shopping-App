package cn.walmart.app.wemwidget;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;
import androidx.annotation.NonNull;

public class CenteredImageSpan extends ImageSpan {

    public CenteredImageSpan(@NonNull Drawable d) {
        super(d);
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
        Drawable drawable = getDrawable();
        Rect bounds = drawable.getBounds();
        Paint.FontMetricsInt fm = paint.getFontMetricsInt();
        // 计算垂直方向上的居中偏移量
        int offsetY = (bottom - top - bounds.height()) / 2 + top;
        canvas.save();
        canvas.translate(x, offsetY);
        drawable.draw(canvas);
        canvas.restore();
    }
}
