package cn.walmart.app.wemwidget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;

public class AnimationNestedScrollView extends NestedScrollView {
    public AnimationNestedScrollView(Context context) {
        super(context);
    }
    private OnAnimationScrollChangeListener onAnimationScrollChangeListener;

    public AnimationNestedScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setOnAnimationScrollListener(OnAnimationScrollChangeListener listener) {
        this.onAnimationScrollChangeListener = listener;
    }

   public interface OnAnimationScrollChangeListener {
        void onScrollChanged(Float dy );
    }

//    @Override
//    public boolean dispatchTouchEvent(MotionEvent ev) {
//        return false;
//    }

    @Override
    public boolean onInterceptTouchEvent(@NonNull MotionEvent ev) {
        return false;
    }

    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        super.onScrollChanged(l, t, oldl, oldt);
        if (onAnimationScrollChangeListener != null) {
            onAnimationScrollChangeListener.onScrollChanged(t * 0.65f);  //x0.65 使位移效果更加平滑 解决手指按住停留时抖动问题
        }
    }

}
