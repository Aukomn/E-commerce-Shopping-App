package com.yijiago.ecstore.widget.web;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.webkit.WebView;

import timber.log.Timber;

/**
 * 处理 ViewPager 嵌套导致滑动异常问题
 */
public class YJGWebView extends WebView {

    private float mDownX;
    private float mDownY;
    private int scaledTouchSlop;// 系统最小滑动像素
    private boolean isDisallowIntercept;

    public YJGWebView(Context context) {
        this(context, null);
    }

    public YJGWebView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public YJGWebView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        initViews();
    }

    private void initViews() {
        scaledTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:

                mDownX = event.getX();
                mDownY = event.getY();
                requestDisallowInterceptTouchEvent(isDisallowIntercept);
                break;
            case MotionEvent.ACTION_MOVE:
                final float dx = Math.abs(event.getX() - mDownX);
                final float dy = Math.abs(event.getY() - mDownY);

                if (!isDisallowIntercept) {
                    if (dx >= scaledTouchSlop || dy >= scaledTouchSlop) {
                        if (dy > dx) {// 垂直滑动
                            isDisallowIntercept = true;
                            requestDisallowInterceptTouchEvent(true);
                        } else {// 横向滑动
                            isDisallowIntercept = false;
                            requestDisallowInterceptTouchEvent(false);
                        }
                    }
                }

                Timber.d("ScaledTouchSlop: %d, DX: %f, DY: %f", scaledTouchSlop, dx, dy);
                break;
            case MotionEvent.ACTION_UP:
                isDisallowIntercept = false;
                break;
        }

        return super.onTouchEvent(event);
    }

}
