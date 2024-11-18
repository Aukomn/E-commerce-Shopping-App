package com.yijiago.ecstore.group.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.viewpager.widget.ViewPager;

import com.yijiago.ecstore.R;

/**
 * ClassName: NoScrollViewPager
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.widget
 * @date 2021/7/1 3:22 PM
 */
public class NoScrollViewPager2 extends ViewPager {

    private boolean noScroll = false;

    public NoScrollViewPager2(Context context) {
        this(context, null);
    }

    @SuppressLint("Recycle")
    public NoScrollViewPager2(Context context, AttributeSet attrs) {
        super(context, attrs);
        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.NoViewPage);
            noScroll = ta.getBoolean(R.styleable.NoViewPage_is_no_scroll, false);
        }
    }

    public void setNoScroll(boolean noScroll) {
        this.noScroll = noScroll;
    }

    @Override
    public void scrollTo(int x, int y) {
        super.scrollTo(x, y);
    }

    @Override
    public boolean onTouchEvent(MotionEvent arg0) {
        if (noScroll)
            return false;
        else
            return super.onTouchEvent(arg0);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent arg0) {
        if (noScroll)
            return false;
        else
            return super.onInterceptTouchEvent(arg0);
    }

    @Override
    public void setCurrentItem(int item, boolean smoothScroll) {
        super.setCurrentItem(item, smoothScroll);
    }

    @Override
    public void setCurrentItem(int item) {
        super.setCurrentItem(item);
    }
}
