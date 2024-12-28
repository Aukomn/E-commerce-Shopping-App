package cn.walmart.app.wemwidget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Animatable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import cn.walmart.app.R;
import cn.walmart.app.wemutil.SizeUtil;
import cn.walmart.app.wemwidget.drawable.BaseDrawable;
import cn.walmart.app.wemwidget.loading.LoadingView;

public class YJGLoadingView extends LoadingView {

    ImageView mLoadingIV;

    //logo
    private final ImageView mLogoImageView;

    //动画图片
    private final ImageView mAnimatedImageView;

    //动画
    private final CircularAnimatedDrawable mAnimatedDrawable;

    //容器
    private final FrameLayout mContainer;

    public YJGLoadingView(@NonNull Context context) {
        this(context, null);
    }

    public YJGLoadingView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public YJGLoadingView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mContainer = (FrameLayout) LayoutInflater.from(context).inflate(R.layout.loading_view, this, false);
        LayoutParams params = (LayoutParams) mContainer.getLayoutParams();
        params.gravity = Gravity.CENTER;

        addView(mContainer);

        mLoadingIV = findViewById(R.id.iv_loading);
        mLogoImageView = findViewById(R.id.logo);
        mAnimatedImageView = findViewById(R.id.animate_img);

        mAnimatedDrawable = new CircularAnimatedDrawable(getContext());
        mAnimatedDrawable.setIntrinsicWidth(SizeUtil.pxFormDip(31, context));
        mAnimatedDrawable.setIntrinsicHeight(SizeUtil.pxFormDip(31, context));

        mAnimatedImageView.setImageDrawable(mAnimatedDrawable);

        Glide.with(getContext()).load(R.mipmap.gif_loading).into(mLoadingIV);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }

    @Override
    protected void onVisibilityChanged(@NonNull View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        boolean visible = getVisibility() == VISIBLE;
        if (visible) {
            startAnimation();
        } else {
            stopAnimation();
        }
    }

    //开始动画
    private void startAnimation() {
        if (mAnimatedDrawable != null) {
            mAnimatedDrawable.start();
        }
    }

    //结束动画
    private void stopAnimation() {
        if (mAnimatedDrawable != null) {
            mAnimatedDrawable.stop();
        }
    }

    @NonNull
    @Override
    public View getContentView() {
        return mContainer;
    }

    private class CircularAnimatedDrawable extends BaseDrawable implements Animatable {

        //是否在执行
        private boolean mRunning;

        //动画对象
        private final ValueAnimator mValueAnimator;

        //当前弧度
        private float mStartAngle;

        //跨越的弧度
        private float mSweepAngle;

        //结束的弧度
        private float mEndAngle;

        //当前需要旋转的角度
        private float mRotateAngle;

        private Context mContext;

        //监听动画改变
        ValueAnimator.AnimatorUpdateListener mAnimatorUpdateListener = new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float progress = (float) animation.getAnimatedValue();
                float reserve = 0.5f / 1.5f;
                if (progress < reserve) {
                    mStartAngle = 0;
                    mSweepAngle = 255.0f * (progress / reserve);
                    mRotateAngle = 105.0f * (progress / reserve);
                    mEndAngle = mSweepAngle;
                } else {
                    mStartAngle = mEndAngle;
                    mSweepAngle = -255.0f * (1.0f - (progress - reserve) / (1.0f - reserve));
                }
                invalidateSelf();
            }
        };

        public CircularAnimatedDrawable(Context context) {

            super();
            mPaint.setColor(Color.WHITE);
            mPaint.setStrokeWidth(SizeUtil.pxFormDip(2, context));
            mPaint.setStyle(Paint.Style.STROKE);
            mValueAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            mValueAnimator.setRepeatCount(ValueAnimator.INFINITE);
            mValueAnimator.setRepeatMode(ValueAnimator.RESTART);
            mValueAnimator.addUpdateListener(mAnimatorUpdateListener);
            mValueAnimator.setDuration(1500);
            mValueAnimator.setInterpolator(new LinearInterpolator());
            mValueAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationRepeat(Animator animation) {
                    mStartAngle = 0;
                    mSweepAngle = 0;
                    mRotateAngle = 0;
                    mEndAngle = 0;
                }

                @Override
                public void onAnimationStart(Animator animation) {
                    mStartAngle = 0;
                    mSweepAngle = 0;
                    mRotateAngle = 0;
                    mEndAngle = 0;
                }
            });
        }

        @Override
        public void start() {
            if (isRunning())
                return;

            mRunning = true;
            mValueAnimator.start();
            invalidateSelf();
        }

        @Override
        public void stop() {
            if (!isRunning())
                return;

            mRunning = false;
            mValueAnimator.end();
            invalidateSelf();
        }

        @Override
        public boolean isRunning() {
            return mRunning;
        }

        @Override
        public void setBounds(int left, int top, int right, int bottom) {
            super.setBounds(left, top, right, bottom);
            float inset = mPaint.getStrokeWidth();
            mRectF.inset(inset, inset);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            int saveCount = canvas.save();

            if (mRotateAngle > 0) {
                canvas.rotate(mRotateAngle, mRectF.centerX(), mRectF.centerY());
            }

            canvas.drawArc(mRectF, mStartAngle, mSweepAngle, false, mPaint);

            canvas.restoreToCount(saveCount);
        }

        @Override
        public BaseDrawable copy() {
            return new CircularAnimatedDrawable(mContext);
        }
    }


}
