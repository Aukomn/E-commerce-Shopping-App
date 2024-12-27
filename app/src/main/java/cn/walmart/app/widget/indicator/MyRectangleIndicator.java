package cn.walmart.app.widget.indicator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Log;

import com.youth.banner.indicator.BaseIndicator;

public class MyRectangleIndicator extends BaseIndicator {

    public MyRectangleIndicator(Context context) {
        this(context, null);
    }

    public MyRectangleIndicator(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MyRectangleIndicator(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int count = config.getIndicatorSize();
        if (count <= 1) return;
        //间距*（总数-1）+默认宽度*总数
        int diff= (int) (config.getSelectedWidth()-config.getNormalWidth());
        int width = (int) ((count - 1) * config.getIndicatorSpace() + config.getNormalWidth() * count)+diff;
        setMeasuredDimension(width, config.getHeight());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int count = config.getIndicatorSize();
        if (count <= 1) return;
        float left = 0;
        int diff= (int) (config.getSelectedWidth()-config.getNormalWidth());
        for (int i = 0; i < count; i++) {
            mPaint.setColor(config.getCurrentPosition() == i ? config.getSelectedColor() : config.getNormalColor());
            RectF rectF = new RectF(left, 0, left + (config.getCurrentPosition() == i? config.getSelectedWidth():config.getNormalWidth()), config.getHeight());
            canvas.drawRoundRect(rectF, config.getRadius(), config.getRadius(), mPaint);

            left = (i+1) * (config.getNormalWidth() + config.getIndicatorSpace());
            if(config.getCurrentPosition() == i){
                left=left+diff;
            }
        }
    }
}
