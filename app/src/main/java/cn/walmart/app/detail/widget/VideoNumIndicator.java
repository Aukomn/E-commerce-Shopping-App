package cn.walmart.app.detail.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.annotation.NonNull;

import com.youth.banner.indicator.BaseIndicator;
import com.youth.banner.util.BannerUtils;

public class VideoNumIndicator extends BaseIndicator {

    private final int width;
    private final int height;
    private final int radius;
    private final RectF rectF;

    private final Paint mPaint;

    public VideoNumIndicator(Context context) {
        this(context, null);
    }

    public VideoNumIndicator(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VideoNumIndicator(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mPaint = new Paint();
        mPaint.setTextSize(BannerUtils.dp2px(12));
        mPaint.setTextAlign(Paint.Align.CENTER);

        // Initialize dimensions
        width = (int) BannerUtils.dp2px(100);  // Indicator width
        height = (int) BannerUtils.dp2px(25);  // Indicator height
        radius = (int) BannerUtils.dp2px(12);  // Rounded corners radius

        rectF = new RectF(0, 0, width, height);  // Background rectangle bounds
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int count = config.getIndicatorSize();
        if (count <= 1) {
            return;  // If there's only one page, don't render the indicator
        }

        // Calculate the margin between the indicator and the bottom of the screen
        int marginBottom = (int) BannerUtils.dp2px(12);
        int measuredHeight = height + marginBottom;
        setMeasuredDimension(width, measuredHeight);  // Set the dimensions of the indicator
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int count = config.getIndicatorSize();
        if (count <= 1) {
            return;
        }

        mPaint.setColor(Color.parseColor("#66111314"));
        canvas.drawRoundRect(rectF, radius, radius, mPaint);

        String text = "图片" + (config.getCurrentPosition() + 1) + "/" + count;

        mPaint.setColor(Color.WHITE);
        mPaint.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);

        canvas.drawText(text, (float) width / 2, (float) (height * 0.7), mPaint);
    }
}