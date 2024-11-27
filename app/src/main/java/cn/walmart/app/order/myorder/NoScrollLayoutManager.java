package cn.walmart.app.order.myorder;

import android.content.Context;

import androidx.recyclerview.widget.LinearLayoutManager;

public class NoScrollLayoutManager extends LinearLayoutManager {
    public NoScrollLayoutManager(Context context) {
        super(context);
    }

    @Override
    public boolean canScrollHorizontally() {
        return false;
    }

    @Override
    public boolean canScrollVertically() {
        return false;
    }

}
