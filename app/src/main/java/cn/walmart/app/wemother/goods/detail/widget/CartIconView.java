package cn.walmart.app.wemother.goods.detail.widget;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import cn.walmart.app.R;

public class CartIconView extends View {
    private Drawable cartDrawable; // 用于显示购物车图标
    private Paint badgePaint; // 用于绘制徽标背景
    private Paint badgeTextPaint; // 用于绘制徽标数字
    private Paint labelTextPaint; // 用于绘制底部文字

    private int badgeCount = 0; // 默认徽标数字

    private int iconSize; // 图标大小
    private int badgeRadius; // 徽标半径
    private int labelTextHeight; // 底部文字的高度

    private float scaleFactor = 1f;


    public CartIconView(Context context) {
        this(context, null);
    }

    public CartIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // 加载购物车图标 (确保资源文件正确命名为 cart_icon.xml)
        cartDrawable = ContextCompat.getDrawable(context, R.drawable.ic_app_cart);

        // 初始化徽标背景画笔
        badgePaint = new Paint();
        badgePaint.setColor(Color.RED);
        badgePaint.setStyle(Paint.Style.FILL);
        badgePaint.setAntiAlias(true);

        // 初始化徽标文字画笔
        badgeTextPaint = new Paint();
        badgeTextPaint.setColor(Color.WHITE);
        badgeTextPaint.setTextSize(spToPx(context)); // 10sp 转 px
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setAntiAlias(true);

        // 初始化底部文字画笔
        labelTextPaint = new Paint();
        labelTextPaint.setColor(Color.parseColor("#323638"));
        labelTextPaint.setTextSize(spToPx(context)); // 10sp 转 px
        labelTextPaint.setTextAlign(Paint.Align.CENTER);
        labelTextPaint.setAntiAlias(true);
    }

    @Override
    protected void onSizeChanged(int w, int h, int o_ldw, int o_ldh) {
        super.onSizeChanged(w, h, o_ldw, o_ldh);
        // 固定控件的宽高为 56dp
        int size = dpToPx(getContext(), 56); // 控件的宽高是 56dp
        setMeasuredDimension(size, size);

        // 图标大小
        iconSize = dpToPx(getContext(), 24); // 图标固定大小 24dp
        // 徽标半径
        badgeRadius = dpToPx(getContext(), 8); // 徽标大小 10dp
        // 底部文字的高度
        labelTextHeight = getTextHeight(labelTextPaint);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // 1. 绘制购物车图标 (居中显示)
        if (cartDrawable != null) {
            int left = (width - iconSize) / 2;
            int top = (height - iconSize - labelTextHeight) / 2; // 图标和文字紧贴在一起
            cartDrawable.setBounds(left, top, left + iconSize, top + iconSize);
            cartDrawable.draw(canvas);
        }

        // 2. 绘制底部文字
        float labelTextY = (float) height / 2 + iconSize / 2f + labelTextHeight / 2f; // 底部文字位置
        // 底部文字
        String labelText = "购物车";
        canvas.drawText(labelText, width / 2f, labelTextY, labelTextPaint);




        // 3. 如果徽标数字大于 0，才绘制徽标
        if (badgeCount > 0) {
            canvas.save();
            // 绘制徽标背景 (位于图标右上角)
            float badgeCenterX = (float) width / 2 + iconSize / 2f; // 徽标位置相对右上角
            float badgeCenterY = (float) height / 2 - iconSize / 2f; // 徽标位置相对图标的右上角

            // 对文字和图形进行缩放变换
            canvas.scale(scaleFactor, scaleFactor,badgeCenterX,badgeCenterY);

            canvas.drawCircle(badgeCenterX, badgeCenterY, badgeRadius, badgePaint);

            // 绘制徽标文字
            String badgeText = String.valueOf(badgeCount);
            Paint.FontMetrics badgeFontMetrics = badgeTextPaint.getFontMetrics();
            float badgeTextBaseline = badgeCenterY - (badgeFontMetrics.ascent + badgeFontMetrics.descent) / 2;
            canvas.drawText(badgeText, badgeCenterX, badgeTextBaseline, badgeTextPaint);
            canvas.restore();

        }
    }

    // 设置徽标数字
    public void setBadgeCount(int count) {
        this.badgeCount = count;
        invalidate();
    }

    // dp 转 px
    private int dpToPx(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    // sp 转 px
    private int spToPx(Context context) {
        return (int) (10 * context.getResources().getDisplayMetrics().scaledDensity + 0.5f);
    }

    // 计算文字高度
    private int getTextHeight(Paint paint) {
        Paint.FontMetrics metrics = paint.getFontMetrics();
        return (int) (metrics.bottom - metrics.top);
    }

    public void startAnimation() {
        // 创建文字和图形的缩放动画
        ObjectAnimator scaleAnimator = ObjectAnimator.ofFloat(this, "scaleFactor", 1f, 1.2f);
        scaleAnimator.setDuration(240);
        scaleAnimator.setRepeatCount(1);
        scaleAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        scaleAnimator.setInterpolator(new LinearInterpolator());
        scaleAnimator.start();
    }

    public void setScaleFactor(float scaleFactor) {
        this.scaleFactor = scaleFactor;
        invalidate();
    }
}