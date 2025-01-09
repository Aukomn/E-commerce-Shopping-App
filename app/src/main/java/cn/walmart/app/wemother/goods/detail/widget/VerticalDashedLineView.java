package cn.walmart.app.wemother.goods.detail.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

import cn.walmart.app.R;

public class VerticalDashedLineView extends View {

    private Paint mPaint;

    public VerticalDashedLineView(Context context) {
        super(context);
        init();
    }

    public VerticalDashedLineView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VerticalDashedLineView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mPaint = new Paint();
        int mLineColor = 0xfff3f5f6;
        mPaint.setColor(mLineColor);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.dp_1));
        int mDashWidth = getResources().getDimensionPixelSize(R.dimen.dp_4);
        int mDashGap = getResources().getDimensionPixelSize(R.dimen.dp_4);
        mPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{mDashWidth, mDashGap}, 0));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        float startX = getWidth() / 2f;
        float startY = 0;
        float endY = getHeight();

        canvas.drawLine(startX, startY, startX, endY, mPaint);
    }
}
