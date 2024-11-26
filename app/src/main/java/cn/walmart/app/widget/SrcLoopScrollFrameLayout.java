package cn.walmart.app.widget;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 监听手势可竖向滑动的控件
 */
public class SrcLoopScrollFrameLayout extends FrameLayout {
    private float startY;
    private GestureDetector gestureDetector;
    public SrcLoopScrollFrameLayout(@NonNull Context context) {
        super(context);
        init(context);
    }
    private void init(Context context){
        gestureDetector = new GestureDetector(context,new GestureDetector.SimpleOnGestureListener(){
            @Override
            public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float distanceX, float distanceY) {
                scrollBy(0,(int) distanceY);
                return true;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }
}
