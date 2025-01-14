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

    private int mMaxHeight = 0;

    public InnerRecyclerView(@NonNull Context context) {
        super(context);
    }

    public InnerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public InnerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void resize(){
        try {
            AnimationNestedScrollView layout = (AnimationNestedScrollView) getParent().getParent().getParent().getParent().getParent().getParent();
            mMaxHeight = layout.getHeight();
            requestLayout();
        } catch (Exception e) {

        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mMaxHeight > 0) {
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(mMaxHeight, MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        boolean parentAtTop = isParentAtTop();
        System.out.println("GoodsListItemAdapter: parentAtTop :"+parentAtTop);
        if (!parentAtTop) {
            // 不让子RecyclerView抢事件
            getParent().requestDisallowInterceptTouchEvent(false);
            return false;
        } else {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return super.onInterceptTouchEvent(e);
    }

    private boolean isParentAtTop() {
        RelativeLayout layout = (RelativeLayout) getParent().getParent().getParent().getParent().getParent().getParent().getParent();
        return layout.findViewById(R.id.layout_category_filter).getVisibility() == View.VISIBLE;
    }
}