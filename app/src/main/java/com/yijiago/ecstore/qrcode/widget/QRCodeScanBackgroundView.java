package com.yijiago.ecstore.qrcode.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;
import com.yijiago.ecstore.widget.drawable.LoadingDrawable;

import static com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment.TYPE_OTHER;

//二维码扫码背景
public class QRCodeScanBackgroundView extends FrameLayout {

    //扫描框
    private FrameLayout mScanContainer;

    //导航栏
    private FrameLayout mNavigationBar;

    //扫描网
    private ImageView mNetImageView;

    //扫描动画
    private ScaleAnimation mScanAnimation;

    //开灯
    private TextView mLampTextView;

    //键盘
    private TextView mKeyboardTextView;

    //菊花
    private ImageView mLoadingImageView;
    private LoadingDrawable mLoadingDrawable;

    ///画笔
    private Paint mPaint;

    ///绘制路径
    private Path mPath;

    ///扫描框
    private Rect mRect;

    private TextView tip;

    public QRCodeScanBackgroundView(Context context) {
        this(context, null);
    }

    public QRCodeScanBackgroundView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QRCodeScanBackgroundView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mPaint = new Paint();
        mPaint.setAntiAlias(true);

        mPath = new Path();
    }

    ///获取扫描框位置
    public Rect getScanRect() {
        if(mRect == null){
            View parent = (View)mScanContainer.getParent();
            int left = mScanContainer.getLeft() + parent.getLeft();
            int top = mScanContainer.getTop() + parent.getTop();
            int bottom = top + mScanContainer.getHeight();
            int right = left + mScanContainer.getWidth();

            mRect = new Rect(left, top, right, bottom);
        }
        return mRect;
    }

    public TextView getKeyboardTextView() {
        return mKeyboardTextView;
    }

    public TextView getLampTextView() {
        return mLampTextView;
    }

    //设置开灯状态
    public void setOpenLamp(boolean open){

        mLampTextView.setText(open ? "关闭照明" : "打开照明");
        Drawable drawable = ContextCompat.getDrawable(getContext(), open ? R.mipmap.lamp_close : R.mipmap
                .lamp_open);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        mLampTextView.setCompoundDrawables(drawable, null, null, null);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        /*TextView textView = findViewById(R.id.tip);
        SpannableStringBuilder builder = new SpannableStringBuilder("将要识别的条形码/二维码置于方框内");
        builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(getContext(), R.color.color_ff101b)), 5, 13,
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        textView.setText(builder);*/
        tip = findViewById(R.id.tip);

        mScanContainer = findViewById(R.id.scan_box);
        mNetImageView = findViewById(R.id.scan_net);
        mLampTextView = findViewById(R.id.lamp);

        mKeyboardTextView = findViewById(R.id.keyboard);
        setWillNotDraw(false);

        CornerBorderDrawable.setDrawable(mLampTextView, SizeUtil.pxFormDip(15, getContext()), ColorUtil
                .whitePercentColor(0, 0.7f));
        CornerBorderDrawable.setDrawable(mKeyboardTextView, SizeUtil.pxFormDip(15, getContext()), ColorUtil
                .whitePercentColor(0, 0.7f));

        mLoadingImageView = findViewById(R.id.loading);
        mLoadingDrawable = new LoadingDrawable(getContext());
        mLoadingImageView.setImageDrawable(mLoadingDrawable);
        mLoadingDrawable.start();
    }

    public void setNavigationBar(FrameLayout navigationBar) {
        mNavigationBar = navigationBar;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mLoadingDrawable.stop();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int saveCount = canvas.save();

        mPath.reset();
        mPaint.setColor(ColorUtil.whitePercentColor(0, 0.3f));
        mPaint.setStyle(Paint.Style.FILL);

        int width = canvas.getWidth();
        int height = canvas.getHeight();

        Rect rect = getScanRect();

        //上面
        mPath.addRect(0, 18, width, rect.top, Path.Direction.CCW);

        //左边
        mPath.addRect(0, rect.top, rect.left, rect.bottom, Path
                .Direction.CCW);

        //下面
        mPath.addRect(0, rect.bottom, width, height, Path
                .Direction.CCW);

        //右边
        mPath.addRect(rect.right, rect.top, width, rect.bottom, Path
                .Direction.CCW);



        canvas.drawPath(mPath, mPaint);

        //绘制边框
        mPath.reset();
        mPaint.setColor(Color.WHITE);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(SizeUtil.pxFormDip(1.0f, getContext()));

        mPath.addRect(rect.left, rect.top, rect.right, rect.bottom, Path.Direction.CCW);


        canvas.drawPath(mPath, mPaint);

        //绘制角
        mPath.reset();
        mPaint.setColor(ContextCompat.getColor(getContext(), R.color.color_ff101b));

        int lineWidth = SizeUtil.pxFormDip(2.5f, getContext());
        mPaint.setStrokeWidth(lineWidth);

        int size = SizeUtil.pxFormDip(20, getContext());

        //左上
        mPath.moveTo(rect.left + lineWidth, rect.top + size + lineWidth);
        mPath.lineTo(rect.left + lineWidth, rect.top + lineWidth);
        mPath.lineTo(rect.left + lineWidth + size, rect.top + lineWidth);

        //右上
        mPath.moveTo(rect.right - lineWidth - size, rect.top + lineWidth);
        mPath.lineTo(rect.right - lineWidth, rect.top + lineWidth);
        mPath.lineTo(rect.right - lineWidth, rect.top + lineWidth + size);

        //右下
        mPath.moveTo(rect.right - lineWidth, rect.bottom - size - lineWidth);
        mPath.lineTo(rect.right - lineWidth, rect.bottom - lineWidth);
        mPath.lineTo(rect.right - lineWidth - size, rect.bottom - lineWidth);

        //左下
        mPath.moveTo(rect.left + lineWidth + size, rect.bottom - lineWidth);
        mPath.lineTo(rect.left + lineWidth, rect.bottom - lineWidth);
        mPath.lineTo(rect.left + lineWidth, rect.bottom - lineWidth - size);


        canvas.drawPath(mPath, mPaint);

        canvas.restoreToCount(saveCount);
    }

    public void setLoading(boolean loading){
        if(loading){
            mLoadingDrawable.start();
            mLoadingImageView.setVisibility(VISIBLE);
        }else {
            mLoadingDrawable.stop();
            mLoadingImageView.setVisibility(GONE);
        }
    }

    public void setScanType(int scanType){
        if(tip != null){
            if(scanType == TYPE_OTHER){
                tip.setText("请扫描券码核销");
            }
        }
    }

    //开始扫描动画
    public void startScanAnimate(){

        if(mScanAnimation == null){
            mScanAnimation = new ScaleAnimation(1.0f, 1.0f, 0, 1.0f, 0.5f, 0);
            mScanAnimation.setDuration(1500);
            mScanAnimation.setRepeatCount(Animation.INFINITE);
            mScanAnimation.setRepeatMode(Animation.RESTART);
        }

        mNetImageView.setVisibility(VISIBLE);
        mNetImageView.startAnimation(mScanAnimation);
    }

    //停止扫描动画
    public void stopScanAnimate(){

        mNetImageView.clearAnimation();
        mNetImageView.setVisibility(GONE);
    }
}
