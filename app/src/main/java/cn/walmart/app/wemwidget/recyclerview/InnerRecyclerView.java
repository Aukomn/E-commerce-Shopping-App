package cn.walmart.app.wemwidget.recyclerview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import cn.walmart.app.R;
import cn.walmart.app.wemwidget.AnimationNestedScrollView;

public class InnerRecyclerView extends RecyclerView {

    private int mMaxHeight;

    public InnerRecyclerView(Context context) {
        super(context);
    }

    public InnerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public InnerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void resize(){
        AnimationNestedScrollView layout = (AnimationNestedScrollView)getParent().getParent().getParent().getParent().getParent().getParent();
        mMaxHeight = layout.getHeight();
        //requestLayout();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        if (mMaxHeight > 0){
            heightSpec = MeasureSpec.makeMeasureSpec(mMaxHeight,MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        boolean isParentTop = isParentTop();
        if (!isParentTop){
            //不让子recycler抢夺事件
            getParent().requestDisallowInterceptTouchEvent(false);
            return false;
        }else {
            // 禁止父级 RecyclerView 拦截触摸事件
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return super.onInterceptTouchEvent(e);
    }
    private boolean isParentTop(){
        RelativeLayout layout = (RelativeLayout)getParent().getParent().getParent().getParent().getParent().getParent().getParent();
        return layout.findViewById(R.id.layout_category_filter).getVisibility() == View.VISIBLE;
    }
}
