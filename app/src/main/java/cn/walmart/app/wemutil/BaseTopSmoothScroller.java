package cn.walmart.app.wemutil;

import android.content.Context;

import androidx.recyclerview.widget.LinearSmoothScroller;

public class BaseTopSmoothScroller extends LinearSmoothScroller {
    public BaseTopSmoothScroller(Context context) {
        super(context);
    }

    @Override
    protected int getHorizontalSnapPreference() {
        return SNAP_TO_START;
    }

    @Override
    protected int getVerticalSnapPreference() {
        return SNAP_TO_START;
    }
}
