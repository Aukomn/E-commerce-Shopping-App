package com.yijiago.ecstore.order.o2ohome.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.drawable.BaseDrawable;

//带标签的textView
public class TagTextView extends AppCompatTextView implements Html.ImageGetter {

    //标签
    TagDrawable mTagDrawable;

    public TagTextView(Context context) {
        this(context, null);
    }

    public TagTextView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TagTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        setIncludeFontPadding(false);
        mTagDrawable = new TagDrawable(getContext());
        mTagDrawable.setPadding(ScreenUtil.dp2px(5));
    }

    public void setTagColor(int color) {

        mTagDrawable.setBorderColor(color);
        mTagDrawable.setBackgroundColor(ColorUtil.colorWithAlpha(color, 0.05f));
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        getTagLineHeight();
    }

    @Override
    public void setTextSize(int unit, float size) {
        super.setTextSize(unit, size);

        getTagLineHeight();
    }

    //获取行高
    private void getTagLineHeight() {

        Rect rect = new Rect();
        getPaint().getTextBounds("行高", 0, 2, rect);
        mTagDrawable.setRealLineHeight(rect.height());
        mTagDrawable.setLineHeight(rect.height());
    }

    public void setText(String text, String tag) {

        if (TextUtils.isEmpty(text)) {
            text = "";
        }
        mTagDrawable.setText(tag);
        SpannableStringBuilder builder = new SpannableStringBuilder(" " + text);
        AlignCenterImageSpan imageSpan = new AlignCenterImageSpan(mTagDrawable);
        builder.setSpan(imageSpan, 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);

        setText(builder);
    }

    @Override
    public Drawable getDrawable(String source) {
        return mTagDrawable;
    }

    private static class TagDrawable extends BaseDrawable {

        //要绘制的文字
        private String mText;

        //文字画笔
        private TextPaint mTextPaint;

        //路径
        private Path mPath;

        //行高不含文字边距
        private int mLineHeight;

        //行高 包含文字边距
        private int mRealLineHeight;

        //间隔
        private int mPadding;

        //圆角
        private int mCornerRadius;

        //边框颜色
        private int mBorderColor;

        //背景颜色
        private int mBackgroundColor;

        public void setBorderColor(int borderColor) {
            mBorderColor = borderColor;
            mTextPaint.setColor(mBorderColor);
        }

        public void setBackgroundColor(int backgroundColor) {
            mBackgroundColor = backgroundColor;
        }

        public TagDrawable(Context context) {

            super();
            mBorderColor = Color.parseColor("#2169e3");
            mBackgroundColor = ColorUtil.colorWithAlpha("#2169e3", 0.1f);
            mCornerRadius = ScreenUtil.dp2px(2);

            mPaint.setColor(mBorderColor);
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(ScreenUtil.dp2px(0.5f));

            mTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            mTextPaint.setTextSize(ScreenUtil.dp2px(10));
            mTextPaint.setColor(mBorderColor);


            mRectF = new RectF();

            mPath = new Path();
        }

        @Override
        public void setAlpha(int alpha) {
            mPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            mPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public void setBounds(int left, int top, int right, int bottom) {
            super.setBounds(left, top, right, bottom);
            //必须的，否则会出现不可预料的bug，如键盘弹出后消失，直接getBounds() 返回越来越小的rect
            mRectF.left = left;
            mRectF.top = top;
            mRectF.right = right;
            mRectF.bottom = bottom;
        }

        public void setLineHeight(int lineHeight) {
            mLineHeight = lineHeight;
        }

        public void setRealLineHeight(int realLineHeight) {
            mRealLineHeight = realLineHeight;
        }

        public void setPadding(int padding) {
            mPadding = padding;
        }

        public void setText(String text) {
            if (!TextUtils.equals(text, mText)) {
                mText = text;
                //计算大小

                setBounds(0, 0, Float.valueOf(mTextPaint.measureText(mText)).intValue() + mPadding + mPadding,
                        mRealLineHeight);

                invalidateSelf();
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {

            mPath.reset();
            RectF rectF = new RectF(mRectF);
            rectF.inset(mPaint.getStrokeWidth(), (mRealLineHeight - mLineHeight) / 2);
            rectF.right -= mPadding;

            mPath.addRoundRect(rectF, mCornerRadius, mCornerRadius, Path.Direction.CCW);

            mPaint.setColor(mBackgroundColor);
            mPaint.setStyle(Paint.Style.FILL);
            canvas.drawPath(mPath, mPaint);

            mPaint.setColor(mBorderColor);
            mPaint.setStyle(Paint.Style.STROKE);
            canvas.drawPath(mPath, mPaint);

            float x = mPadding / 2;
            float y = (mRectF.height() - mTextPaint.getFontMetrics().descent - mTextPaint.getFontMetrics().ascent) / 2.0f;
            canvas.drawText(mText, x, y, mTextPaint);
        }

        @Override
        public BaseDrawable copy() {
            return this;
        }
    }

    //让图片和文字居中对齐
    private class AlignCenterImageSpan extends ImageSpan {

        public AlignCenterImageSpan(Drawable drawable) {
            super(drawable);
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            Drawable drawable = getDrawable();
            Rect rect = drawable.getBounds();
            if (fm != null) {
                Paint.FontMetricsInt fmPaint = paint.getFontMetricsInt();
                int fontHeight = fmPaint.bottom - fmPaint.top;
                int drawableHeight = rect.bottom - rect.top;

                int top = drawableHeight / 2 - fontHeight / 4;
                int bottom = drawableHeight / 2 + fontHeight / 4;

                // ascent: 字体最上端到基线的距离，为负值。
                // descent：字体最下端到基线的距离，为正值。
                fm.ascent = -bottom;
                fm.top = -bottom;
                fm.bottom = top;
                fm.descent = top;
            }
            return rect.right;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            canvas.save();
            Drawable drawable = getDrawable();
            int transY = ((bottom - top) - drawable.getBounds().bottom) / 2 + top;
            canvas.translate(x, transY);
            drawable.draw(canvas);
            canvas.restore();
        }
    }
}
