package cn.walmart.app.wemwidget;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.ScreenUtil;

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
        void onScrollChanged(Float dy);
    }


    @Override
    public boolean onInterceptTouchEvent(@NonNull MotionEvent ev) {
        return false;
    }

    int h = ScreenUtil.dp2px(63);

    @Override
    public void onNestedPreScroll(@NonNull View target, int dx, int dy, @NonNull int[] consumed, int type) {

       RecyclerView recyclerView= findViewById(R.id.rv_container);
       if (recyclerView. findViewHolderForAdapterPosition(0)!=null){
           int top= recyclerView. findViewHolderForAdapterPosition(0).itemView.getTop();
           Log.i("bb----", "yy==" + getScrollY() + "  top==" + top);
           if (-top<h){
               scrollBy(0, dy);
           }
       }

        super.onNestedPreScroll(target, dx, dy, consumed, type);
    }


    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        super.onScrollChanged(l, t, oldl, oldt);
        if (onAnimationScrollChangeListener != null) {
            onAnimationScrollChangeListener.onScrollChanged(t * 0.65f);  //x0.65 使位移效果更加平滑 解决手指按住停留时抖动问题
        }
    }

}
