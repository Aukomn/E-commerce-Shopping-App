package cn.walmart.app.wemother.goods.detail.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;

import com.youth.banner.indicator.BaseIndicator;
import com.youth.banner.util.BannerUtils;

import java.util.ArrayList;

import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.wemother.goods.detail.interfaces.VideoNumIndicatorCallBack;

public class VideoNumIndicator extends BaseIndicator {

    private int indicatorWidth;
    private final int indicatorHeight;
    private final int indicatorRadius;
    private final int indicatorTextSize;
    private final int indicatorBackgroundColor;
    private final int videoIndicatorWidth;
    private final int videoIndicatorHeight;
    private final int videoIndicatorRadius;
    private final int videoIndicatorTextSize;
    private final int videoIndicatorInnerBackgroundColor;
    private final int videoIndicatorTextColor;
    private final int spacing;
    private final int innerPadding;

    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Path combinedBackgroundPath = new Path();
    private final RectF whiteBackgroundRect = new RectF();

    private ArrayList<GoodsBannerBean> list;
    private ArrayList<String> positionIndicator;
    private int videoCount = 0;

    private VideoNumIndicatorCallBack callBack;


    public VideoNumIndicator(Context context) {
        this(context, null);
    }

    public VideoNumIndicator(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VideoNumIndicator(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        indicatorHeight = (int) BannerUtils.dp2px(25);
        indicatorRadius = (int) BannerUtils.dp2px(20);
        indicatorTextSize = (int) BannerUtils.dp2px(12);
        indicatorBackgroundColor = Color.parseColor("#66111314");
        spacing = (int) BannerUtils.dp2px(5);
        videoIndicatorWidth = (int) BannerUtils.dp2px(48);
        videoIndicatorHeight = (int) BannerUtils.dp2px(25);
        videoIndicatorRadius = (int) BannerUtils.dp2px(20);
        videoIndicatorTextSize = (int) BannerUtils.dp2px(12);
        videoIndicatorInnerBackgroundColor = Color.parseColor("#FFFFFF");
        videoIndicatorTextColor = Color.parseColor("#111314");
        innerPadding = (int) BannerUtils.dp2px(2);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (config == null || config.getIndicatorSize() <= 1) {
            return;
        }
        int marginBottom = (int) BannerUtils.dp2px(12);
        int measuredHeight = indicatorHeight + marginBottom;
        int count = config.getIndicatorSize();
        String maxImageText = "图片(" + (count * 10) + "/" + (count * 10) + ")";
        textPaint.setTextSize(indicatorTextSize);
        indicatorWidth = (int) (textPaint.measureText(maxImageText) + BannerUtils.dp2px(16));
        int measuredWidth = indicatorWidth + videoIndicatorWidth + spacing;
        setMeasuredDimension(measuredWidth, measuredHeight);
    }

    @Override
    protected void onSizeChanged(int w, int h, int o_ldw, int o_ldh) {
        super.onSizeChanged(w, h, o_ldw, o_ldh);
        if (config == null || config.getIndicatorSize() <= 1) {
            return;
        }

        int count = config.getIndicatorSize();

        String imageText = "图片(" + count + "/" + count + ")";
        textPaint.setTextSize(indicatorTextSize);
        indicatorWidth = (int) (textPaint.measureText(imageText) + BannerUtils.dp2px(16));

    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (config == null) return;

        int count = config.getIndicatorSize();
        if (count <= 1) {
            return;
        }

        // 绘制组合背景
        combinedBackgroundPath.reset();
        @SuppressLint("DrawAllocation") RectF combinedRect = new RectF(0, 0, videoIndicatorWidth + spacing + indicatorWidth, indicatorHeight);
        @SuppressLint("DrawAllocation") float[] radii = new float[]{
                videoIndicatorRadius, videoIndicatorRadius, indicatorRadius, indicatorRadius,
                indicatorRadius, indicatorRadius, indicatorRadius, indicatorRadius
        };
        combinedBackgroundPath.addRoundRect(combinedRect, radii, Path.Direction.CW);
        mPaint.setColor(indicatorBackgroundColor);
        canvas.drawPath(combinedBackgroundPath, mPaint);

        int padding = innerPadding;
        boolean isVideoPosition = getVideoPosition(config.getCurrentPosition());
        String imageText;
        if (isVideoPosition) {
            whiteBackgroundRect.set(padding, padding, videoIndicatorWidth - padding, videoIndicatorHeight - padding);
            imageText = "图片(" +  (count - videoCount) + ")";

        } else {
            whiteBackgroundRect.set(videoIndicatorWidth + spacing + padding, padding, videoIndicatorWidth + spacing + indicatorWidth - padding, indicatorHeight - padding);
            imageText = "图片(" + positionIndicator.get(config.getCurrentPosition()) + "/" + (count - videoCount) + ")";

        }
        mPaint.setColor(videoIndicatorInnerBackgroundColor);
        canvas.drawRoundRect(whiteBackgroundRect, videoIndicatorRadius - padding, videoIndicatorRadius - padding, mPaint);

        String videoText = "视频";
        textPaint.setTextSize(videoIndicatorTextSize);
        textPaint.setColor(isVideoPosition ? videoIndicatorTextColor : videoIndicatorInnerBackgroundColor);
        drawCenteredText(canvas, videoText, videoIndicatorWidth / 2f, videoIndicatorHeight / 2f, textPaint);


        textPaint.setTextSize(indicatorTextSize);
        textPaint.setColor(isVideoPosition ? videoIndicatorInnerBackgroundColor : videoIndicatorTextColor);
        drawCenteredText(canvas, imageText, videoIndicatorWidth + spacing + indicatorWidth / 2f, indicatorHeight / 2f, textPaint);

    }

    private void drawCenteredText(Canvas canvas, String text, float centerX, float centerY, Paint paint) {
        float textHeight = paint.descent() - paint.ascent();
        float textOffset = (textHeight / 2) - paint.descent();
        canvas.drawText(text, centerX, centerY + textOffset, paint);
    }

    private boolean getVideoPosition(int position) {
        if (list == null || list.isEmpty()) return false;
        return list.get(position).type == 7;
    }

    public void setList(ArrayList<GoodsBannerBean> list) {
        this.list = list;
        positionIndicator = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (getVideoPosition(i)) {
                videoCount++;
                positionIndicator.add(String.valueOf(videoCount));
            } else {
                positionIndicator.add(String.valueOf(i - videoCount + 1));
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();

            if (x <=(videoIndicatorWidth + spacing + indicatorWidth)/2) {
                callBack.click(0);
                return true;
            }else {
                callBack.click(1);

                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    public void setCallBack(VideoNumIndicatorCallBack callBack) {
        this.callBack = callBack;
    }
}