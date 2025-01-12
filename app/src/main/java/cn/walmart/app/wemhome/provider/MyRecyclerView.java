package cn.walmart.app.wemhome.provider;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.NestedScrollingParent3;
import androidx.core.view.NestedScrollingParentHelper;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import cn.walmart.app.R;

public class MyRecyclerView extends RecyclerView implements NestedScrollingParent3{
    private NestedScrollingParentHelper mParentHelper;


    public MyRecyclerView(@NonNull Context context) {
        super(context);
        mParentHelper = new NestedScrollingParentHelper(this);

    }

    public MyRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mParentHelper = new NestedScrollingParentHelper(this);

    }

    private float startY;

    private MotionEvent downEvent;

//    @Override
//    public boolean dispatchTouchEvent(MotionEvent event) {
//        LinearLayoutManager linearLayoutManager = (LinearLayoutManager) getLayoutManager();
//        int position = linearLayoutManager.findFirstVisibleItemPosition();
//        if (position == 3) {
//            InnerRecyclerView view = findViewHolderForAdapterPosition(3).itemView.findViewById(R.id.rv_recommendation_goods);
//            if (findViewHolderForAdapterPosition(3).itemView.getTop() < 0) {
//                view.setCanScroll(true);
//                if (downEvent==null){
//                    requestDisallowInterceptTouchEvent(true);
//                    view.requestDisallowInterceptTouchEvent(false);
//                    long downTime = event.getDownTime();
//                    long eventTime = event.getEventTime();
//                    int metaState = event.getMetaState();
//                    downEvent = MotionEvent.obtain(downTime, eventTime, MotionEvent.ACTION_DOWN, event.getX(), event.getY(), metaState);
//                    downEvent.recycle();
//                    return view.dispatchTouchEvent(downEvent);
//                }
//
//                return view.dispatchTouchEvent(event);
//            } else {
//                view.setCanScroll(false);
//                requestDisallowInterceptTouchEvent(false);
//
//            }
//            return true;
//        }
//
//        return super.dispatchTouchEvent(event);
//    }
//
//    @Override
//    public boolean onInterceptTouchEvent(MotionEvent event) {
////        switch (event.getAction()) {
////            case MotionEvent.ACTION_DOWN:
////                startY = event.getY();
////                downEvent = null;
////                break;
////            case MotionEvent.ACTION_MOVE:
//////                if (startY > event.getY()) {
////
////
////                break;
////
////        }
////        requestDisallowInterceptTouchEvent(false);
//
//        return super.onInterceptTouchEvent(event);
//    }
//


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Log.i("bb----", "2222==");
        LinearLayoutManager linearLayoutManager = (LinearLayoutManager) getLayoutManager();
        int position = linearLayoutManager.findFirstVisibleItemPosition();
        if (position==3){
            startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL);
            InnerRecyclerView view = findViewHolderForAdapterPosition(3).itemView.findViewById(R.id.rv_recommendation_goods);
            view.setCanScroll(true);
            view.dispatchTouchEvent(event);
            return true;

        }
        return super.onTouchEvent(event);
    }


    @Override
    public void onNestedScroll(@NonNull View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, int type, @NonNull int[] consumed) {
        onNestedScrollInternal(dyUnconsumed, type, consumed);
    }

    @Override
    public void onNestedScroll(@NonNull View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, int type) {
        onNestedScrollInternal(dyUnconsumed, type, null);

    }

    @Override
    public boolean onStartNestedScroll(@NonNull View child, @NonNull View target, int axes, int type) {
        return (axes & ViewCompat.SCROLL_AXIS_VERTICAL) != 0;
    }

    @Override
    public void onNestedScrollAccepted(@NonNull View child, @NonNull View target, int axes, int type) {
        mParentHelper.onNestedScrollAccepted(child, target, axes, type);
        startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL, type);
    }

    @Override
    public void onStopNestedScroll(@NonNull View target, int type) {
        mParentHelper.onStopNestedScroll(target, type);
        stopNestedScroll(type);
    }



    @Override
    public void onNestedPreScroll(@NonNull View target, int dx, int dy, @NonNull int[] consumed, int type) {
        dispatchNestedPreScroll(dx, dy, consumed, null, type);
    }

    private void onNestedScrollInternal(int dyUnconsumed, int type, @Nullable int[] consumed) {
        final int oldScrollY = getScrollY();
        scrollBy(0, dyUnconsumed);
        final int myConsumed = getScrollY() - oldScrollY;

        if (consumed != null) {
            consumed[1] += myConsumed;
        }
        final int myUnconsumed = dyUnconsumed - myConsumed;

        dispatchNestedScroll(0, myConsumed, 0, myUnconsumed, null, type, consumed);
    }

    @Override
    public int getNestedScrollAxes() {
        return mParentHelper.getNestedScrollAxes();
    }
}
