package com.yijiago.ecstore.widget.recyclerView.scroller;

import android.content.Context;
import android.util.DisplayMetrics;

import androidx.recyclerview.widget.LinearSmoothScroller;

public class TopSmoothScroller extends LinearSmoothScroller {

    public TopSmoothScroller(Context context) {
        super(context);
    }

    @Override
    protected int getHorizontalSnapPreference() {
        return SNAP_TO_START;//具体见源码注释
    }

    @Override
    protected int getVerticalSnapPreference() {
        return SNAP_TO_START;//具体见源码注释
    }

    @Override
    protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
        // return super.calculateSpeedPerPixel(displayMetrics);
        // Timber.e("Speed: " + v);
        // Speed: 0.056818184
        return 0.005f;// 调整滑动速度，实现取消动画效果要求
    }

}