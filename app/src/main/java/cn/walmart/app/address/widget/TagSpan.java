package cn.walmart.app.address.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.text.TextPaint;
import android.text.style.ReplacementSpan;
import android.util.Log;

import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;

public class TagSpan extends ReplacementSpan {

    private final TextPaint textPaint;
    private final Paint backgroundPaint;

    //    private final float textSize;
    private final int paddingLeftRight;
    private final int minBgWidth;
    private final int paddingTopBottom;
    private final int marginEnd;
    private final float cornerRadius;

    public TagSpan(Context context, String textColor, String backgroundColor, float cornerRadius) {
        float textSize = DisplayUtil.sp2px(context, 9);
        this.paddingLeftRight = DisplayUtil.dip2px(context, 4);
        this.paddingTopBottom = DisplayUtil.dip2px(context, 2);
        this.marginEnd = DisplayUtil.dip2px(context, 4);
        this.minBgWidth = DisplayUtil.dip2px(context, 22);
        this.cornerRadius = DisplayUtil.dip2px(context, cornerRadius);

        textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(textSize);
        textPaint.setColor(Color.parseColor(textColor));
        textPaint.setTextAlign(Paint.Align.CENTER);

        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(Color.parseColor(backgroundColor));
        backgroundPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        // Calculate the width of the background considering padding and margin
        float textWidth = textPaint.measureText(text, start, end);
//        Log.i("TagSpan", "getSize text:" + text + ",start:" + start + ",end:" + end);
        return (int) ((Math.max(textWidth + 2 * paddingLeftRight, minBgWidth) + marginEnd));
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {

//        Paint.FontMetricsInt originFontMetrics = new Paint.FontMetricsInt();
//        paint.getFontMetricsInt(originFontMetrics);
//        int originTextHeight = originFontMetrics.descent - originFontMetrics.ascent;

        CharSequence str = text.subSequence(start, end);
        float textWidth = textPaint.measureText(str.toString());
        Paint.FontMetricsInt fontMetrics = new Paint.FontMetricsInt();
        textPaint.getFontMetricsInt(fontMetrics);
        int textHeight = fontMetrics.descent - fontMetrics.ascent;
        // Calculate the bounds for the background rectangle
//        float textY = textHeight + fontMetrics.descent - paddingTopBottom;
//        float textY = y + (fontMetrics.ascent + fontMetrics.descent) / 2 - fontMetrics.ascent;;
//        float textY = textHeight + fontMetrics.descent - paddingTopBottom + (originTextHeight - textHeight) / 2 + (originFontMetrics.ascent - fontMetrics.ascent) / 2;
        float textY = y + (fontMetrics.descent - fontMetrics.ascent) / 2 + fontMetrics.ascent;
        float bgLeft = x;
        float bgTop = textY + fontMetrics.top - paddingTopBottom;
        float bgRight = Math.max(x + textWidth + paddingLeftRight * 2, minBgWidth);
        float bgBottom = bgTop + (fontMetrics.bottom - fontMetrics.top) + paddingTopBottom * 2;
        float textX = x + (bgRight - bgLeft) / 2;
        // Draw the rounded background
        Path path = new Path();
        //0,14,78,54
//        Log.i("TagSpan", "RectF:" + bgLeft + "," + bgTop + "," + bgRight + "," + bgBottom);
        RectF rect = new RectF(bgLeft, bgTop, bgRight, bgBottom);
        path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW);
        canvas.drawPath(path, backgroundPaint);
//        canvas.drawRoundRect(rect, x, y, backgroundPaint);
        // Draw the text centered inside the background
//        Log.i("TagSpan", "text:" + text);
//        Log.i("TagSpan", "x:" + x + ",y:" + y + ",start:" + start + ",end:" + end + ",top:" + top + ",bottom:" + bottom);
//        Log.i("TagSpan", "textWidth:" + textWidth + ",textHeight:" + textHeight);
//        Log.i("TagSpan", "originTextHeight:" + originTextHeight);
//        Log.i("TagSpan", "paddingLeftRight:" + paddingLeftRight + ",paddingTopBottom:" + paddingTopBottom);

        canvas.drawText(str.toString(), textX, textY, textPaint);
//        Log.i("TagSpan", "fontMetrics:top:" + fontMetrics.top + ",bottom:" + fontMetrics.bottom
//                + ",leading:" + fontMetrics.leading + ",ascent:" + fontMetrics.ascent + ",descent:" + fontMetrics.descent);
//        Log.i("TagSpan", "originFontMetrics:top:" + originFontMetrics.top + ",bottom:" + originFontMetrics.bottom
//                + ",leading:" + originFontMetrics.leading + ",ascent:" + originFontMetrics.ascent + ",descent:" + originFontMetrics.descent);
//        Log.i("TagSpan", "text:x1:" + textX + ",y1:" + textY);
//        Log.i("TagSpan", "bgT:top:" + (textY + fontMetrics.ascent + fontMetrics.leading - paddingTopBottom));
//        Log.i("TagSpan", "-----------------------------------------");
    }
}