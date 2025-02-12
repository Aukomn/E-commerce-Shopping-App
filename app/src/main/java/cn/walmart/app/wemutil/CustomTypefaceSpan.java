package cn.walmart.app.wemutil;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.style.TypefaceSpan;

public class CustomTypefaceSpan extends TypefaceSpan {
    private final Typeface newType;

    public CustomTypefaceSpan(Typeface type) {
        super(""); // 这里传入一个空的字符串，稍后我们会用它来加载字体文件
        newType = type;
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        applyCustomTypeFace(ds, newType);
    }

    @Override
    public void updateMeasureState(TextPaint paint) {
        applyCustomTypeFace(paint, newType);
    }

    private void applyCustomTypeFace(Paint paint, Typeface tf) {
        int oldStyle;
        Typeface old = paint.getTypeface();
        if (old == null) {
            oldStyle = 0;
        } else {
            oldStyle = old.getStyle();
        }

        int fake = oldStyle & ~tf.getStyle(); // Remove bits that are not in the new style.
        paint.setFakeBoldText((fake & Typeface.BOLD) != 0); // Add bold to simulate the original style if present.
        paint.setTypeface(tf); // Set the typeface to the new custom font typeface.
    }
}
