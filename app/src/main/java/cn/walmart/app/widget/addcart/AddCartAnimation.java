package cn.walmart.app.widget.addcart;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;

public class AddCartAnimation {

    private static PathMeasure mPathMeasure;
    /**
     * 贝塞尔曲线中间过程的点的坐标
     */
    public static float[] mCurrentPosition = new float[2];


    public static void addCart(Context context, int[] startIvLocation, View endIv, ViewGroup parent, cartAnimationListener listener) {
//   一、创造出执行动画的主题---imageview
        //代码new一个imageview，图片资源是上面的imageview的图片
        // (这个图片就是执行动画的图片，从开始位置出发，经过一个抛物线（贝塞尔曲线），移动到购物车里)
        final ImageView goods = new ImageView(context);
        goods.setImageDrawable(context.getDrawable(R.drawable.bg_0787f3));

        RelativeLayout.LayoutParams params = new RelativeLayout.
                LayoutParams(50, 50);
        parent.addView(goods, params);

//    二、计算动画开始/结束点的坐标的准备工作
        //得到父布局的起始点坐标（用于辅助计算动画开始/结束时的点的坐标）
        int[] parentLocation = new int[2];
        parent.getLocationInWindow(parentLocation);

        //得到商品图片的坐标（用于计算动画开始的坐标）
//        int startLoc[] = new int[2];
//        startIv.getLocationInWindow(startLoc);

        //得到购物车图片的坐标(用于计算动画结束后的坐标)
        int[] endPosition = new int[2];

        endIv.getLocationInWindow(endPosition);


//    三、正式开始计算动画开始/结束的坐标
        //开始掉落的商品的起始点：商品起始点-父布局起始点+该商品图片的一半
        float startX = startIvLocation[0] - parentLocation[0] + 30;
        float startY = startIvLocation[1] - parentLocation[1] + 30;

        //商品掉落后的终点坐标：购物车起始点-父布局起始点+购物车图片的1/5
        float toX = endPosition[0] - parentLocation[0] + endIv.getWidth() / 2;
        float toY = endPosition[1] - parentLocation[1] + endIv.getHeight();

//    四、计算中间动画的插值坐标（贝塞尔曲线）（其实就是用贝塞尔曲线来完成起终点的过程）
        //开始绘制贝塞尔曲线
        Path path = new Path();
        //移动到起始点（贝塞尔曲线的起点）
        path.moveTo(startX, startY);

        //使用二次萨贝尔曲线：注意第一个起始坐标越大，贝塞尔曲线的横向距离就会越大，一般按照下面的式子取即可
//        path.quadTo(startX + (startX) / 6, startY - startY / 5, (startX + toX) / 2, startY);
        path.quadTo((startX + endPosition[0]) / 2f, Math.min(startY, endPosition[1]) - 300f, toX, toY);
        //mPathMeasure用来计算贝塞尔曲线的曲线长度和贝塞尔曲线中间插值的坐标，
        // 如果是true，path会形成一个闭环
        mPathMeasure = new PathMeasure(path, false);

        //★★★属性动画实现（从0到贝塞尔曲线的长度之间进行插值计算，获取中间过程的距离值）
        ValueAnimator valueAnimator = ValueAnimator.ofFloat(0f, mPathMeasure.getLength());
        valueAnimator.setDuration(480);
        // 匀速线性插值器
        valueAnimator.setInterpolator(new LinearInterpolator());
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                // 当插值计算进行时，获取中间的每个值，
                // 这里这个值是中间过程中的曲线长度（下面根据这个值来得出中间点的坐标值）
                float value = (Float) animation.getAnimatedValue();
                float fraction = animation.getAnimatedFraction();

                // ★★★★★获取当前点坐标封装到mCurrentPosition
                // boolean getPosTan(float distance, float[] pos, float[] tan) ：
                // 传入一个距离distance(0<=distance<=getLength())，然后会计算当前距
                // 离的坐标点和切线，pos会自动填充上坐标，这个方法很重要。
                mPathMeasure.getPosTan(value, mCurrentPosition, null);//mCurrentPosition此时就是中间距离点的坐标值
                // 移动的商品图片（动画图片）的坐标设置为该中间点的坐标
                goods.setTranslationX(mCurrentPosition[0]);
                goods.setTranslationY(mCurrentPosition[1]);
                float scale = 1f - (fraction * 0.5f);
                goods.setScaleX(scale);
                goods.setScaleY(scale);
            }
        });

        valueAnimator.start();


        valueAnimator.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            //当动画结束后：
            @Override
            public void onAnimationEnd(Animator animation) {
                // 购物车的数量加1
//                i++;
//            count.setText(String.valueOf(i));
                // 把移动的图片imageview从父布局里移除
                if (listener != null) {
                    listener.success();
                }
                parent.removeView(goods);
                animateCartBounce(endIv);

            }

            @Override
            public void onAnimationCancel(Animator animation) {
                if (listener != null) {
                    listener.fail();
                }
            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
    }

    private static void animateCartBounce(View view) {
        ValueAnimator bounceAnimator = ValueAnimator.ofFloat(0f, 1f);
        bounceAnimator.setDuration(300);
        bounceAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        bounceAnimator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            float scale = 1f + (float) Math.sin(fraction * Math.PI) * 0.2f;

            view.setScaleX(scale);
            view.setScaleY(scale);
        });

        bounceAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setScaleX(1f);
                view.setScaleY(1f);
            }
        });

        bounceAnimator.start();
    }
}
