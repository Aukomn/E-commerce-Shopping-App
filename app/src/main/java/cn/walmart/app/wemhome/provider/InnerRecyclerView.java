package cn.walmart.app.wemhome.provider;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

public class InnerRecyclerView extends RecyclerView {
    public InnerRecyclerView(@NonNull Context context) {
        super(context);
    }

    public InnerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    private boolean canScroll;

    public void setCanScroll(boolean canScroll) {
        this.canScroll = canScroll;
        setNestedScrollingEnabled(canScroll);

    }

//
//
//
//    @Override
//    public boolean onInterceptTouchEvent(MotionEvent e) {
//
//        getParent().requestDisallowInterceptTouchEvent(true);
//        requestDisallowInterceptTouchEvent(!canScroll);
//
//        if (!canScroll){
//            return false;
//        }else {
//        }
//
//
//        return super.onInterceptTouchEvent(e);
//    }


    @Override
    public boolean onTouchEvent(MotionEvent e) {
        Log.i("bb----","aaaaa");
        startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL);
        return super.onTouchEvent(e);
    }
}
