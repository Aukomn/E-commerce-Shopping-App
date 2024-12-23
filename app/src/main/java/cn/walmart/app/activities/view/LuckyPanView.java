package cn.walmart.app.activities.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import cn.walmart.app.R;

/**
 * Created by chenzhaohua on 17/3/6.
 */
public class LuckyPanView extends View {

    /**
     * 抽奖的文字
     */
    private String[] mStrs = new String[]{"单反相机", "IPAD", "恭喜发财", "IPHONE",
            "妹子一只", "恭喜发财"};

    /**
     * 与文字对应的图片
     */
    private final String[] mImgs = new String[]{
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg",
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg",
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg",
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg",
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg",
            "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1627029417820_27.416963650351267_5bb34281-094b-4bd5-85c0-7fc7e815ba00.jpg"
            };

    /**
     * 与文字对应图片的bitmap数组
     */
    private Bitmap[] mImgsBitmap;
    /**
     * 盘块的个数
     */
    private final int mItemCount = 6;

    /**
     * 绘制盘块的范围
     */
    private RectF mRange = new RectF();
    /**
     * 圆的直径
     */
    private int mRadius;

    /**
     * 绘制文字的画笔
     */
    private Paint mTextPaint;

    /**
     * 滚动的速度
     */
    private double mSpeed;
    private final float mStartAngle = 0;
    /**
     * 是否点击了停止
     */
    private boolean isShouldEnd;

    /**
     * 控件的中心位置
     */
    private int mCenter;
    /**
     * 控件的padding，这里我们认为4个padding的值一致，以paddingleft为标准
     */
    private int mPadding;

    /**
     * 背景图的bitmap
     */
    private Bitmap mBgBitmap = BitmapFactory.decodeResource(getResources(),
            R.mipmap.lucky_bg);
    /**
     * 文字的大小
     */
    private final float mTextSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 11, getResources().getDisplayMetrics());


    public LuckyPanView(Context context) {
        super(context);
    }

    public LuckyPanView(Context context, AttributeSet attrs) {
        super(context, attrs);

        setFocusable(true);
        setFocusableInTouchMode(true);
        setKeepScreenOn(true);
    }

    public void setBgBitmap(Bitmap mBgBitmap) {
        if(mBgBitmap != null){
            this.mBgBitmap = mBgBitmap;
        }
    }
    public void setStrs(String[] mStrs) {
        this.mStrs = mStrs;
    }
    public void setImgs(Bitmap[] mImgsBitmap) {
        this.mImgsBitmap = mImgsBitmap;
        invalidate();
    }


    /**
     * 设置控件为正方形
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int width = Math.min(getMeasuredWidth(), getMeasuredHeight());

        // 获取圆形的直径
        mRadius = width - getPaddingLeft() - getPaddingRight();

        // padding值
        mPadding = getPaddingLeft();

        // 中心点
        mCenter = width / 2;

        //正方形高宽
        setMeasuredDimension(width, width);

        init();
    }

    public void init() {
        Log.v("dassssss","init");
        // 初始化绘制文字的画笔
        mTextPaint = new Paint();
        mTextPaint.setColor(0xCC222222);
        mTextPaint.setTextSize(mTextSize);


        // 圆弧的绘制范围
        mRange = new RectF(getPaddingLeft(), getPaddingLeft(), mRadius
                + getPaddingLeft(), mRadius + getPaddingLeft());

        Log.v("dassssss","init2");
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Log.v("dassssss","onDraw");
        // 绘制背景图
        drawBg(canvas);

        /**
         * 绘制每个块块，每个块块上的文本，每个块块上的图片
         */
        float tmpAngle = mStartAngle;

        float sweepAngle = (float) (360 / mItemCount);

        for (int i = 0; i < mItemCount; i++) {
            // 绘制文本
            drawText(canvas,tmpAngle, sweepAngle, mStrs[i]);
            // 绘制Icon
            drawIcon(canvas,tmpAngle, i);

            tmpAngle += sweepAngle;
        }
    }

    /**
     * 根据当前旋转的mStartAngle计算当前滚动到的区域 绘制背景，不重要，完全为了美观
     */
    private void drawBg(Canvas canvas) {
        if (mBgBitmap == null){
            return;
        }
        //canvas.drawColor(0xFFFFFFFF);
        canvas.drawBitmap(mBgBitmap, null, new Rect(mPadding / 2,
                mPadding / 2, getMeasuredWidth() - mPadding / 2,
                getMeasuredWidth() - mPadding / 2), null);
    }

    /**
     * 绘制图片
     *
     * @param startAngle
     * @param i
     */
    private void drawIcon(Canvas canvas, float startAngle, int i) {
        if (mImgsBitmap == null || mImgsBitmap[0] == null) {
            return;
        }
        // 设置图片的宽度为直径的1/6
        int imgWidth = mRadius / 6;

        float degrees = 0;
        if(i == 0){
            degrees = 120;
            imgWidth = (int) (mRadius / 6 *1.38);
        } else if(i == 1){
            degrees = 180;
        } else if(i == 2){
            degrees = 240;
            imgWidth = (int) (mRadius / 6 *1.38);
        } else if(i == 3){
            degrees = 300;
            imgWidth = (int) (mRadius / 6 *1.38);
        } else if(i == 4){
            degrees = 360;
        } else if(i == 5){
            degrees = 60;
            imgWidth = (int) (mRadius / 6 *1.38);
        }

        float angle = (float) ((30 + startAngle) * (Math.PI / 180));

        int x = (int) (mCenter + mRadius / 2 / 2 * Math.cos(angle));
        int y = (int) (mCenter + mRadius / 2 / 2 * Math.sin(angle));

        // 确定绘制图片的位置
        Rect rect = new Rect(x - imgWidth / 2, y - imgWidth / 2, x + imgWidth
                / 2, y + imgWidth / 2);

        Matrix matrix = new Matrix();
        // 缩放原图
        matrix.postScale(1f, 1f);
        // 向左旋转45度，参数为正则向右旋转
        matrix.postRotate(degrees, mImgsBitmap[i].getWidth()/2, mImgsBitmap[i].getHeight()/2);
        //bmp.getWidth(), 500分别表示重绘后的位图宽高
        Bitmap dstbmp = Bitmap.createBitmap(mImgsBitmap[i], 0, 0, mImgsBitmap[i].getWidth(), mImgsBitmap[i].getHeight(),
                matrix, true);

        canvas.drawBitmap(dstbmp, null, rect, null);

    }

    /**
     * 绘制文本
     *
     * @param startAngle
     * @param sweepAngle
     * @param string
     */
    private void drawText(Canvas canvas, float startAngle, float sweepAngle, String string) {
        Path path = new Path();
        path.addArc(mRange, startAngle, sweepAngle);
        float textWidth = mTextPaint.measureText(string);
        // 利用水平偏移让文字居中
        float hOffset = (float) (mRadius * Math.PI / mItemCount / 2 - textWidth / 2);// 水平偏移
        float vOffset = mRadius / 2 / 5;// 垂直偏移
        canvas.drawTextOnPath(string, path, hOffset, vOffset, mTextPaint);
    }

}
