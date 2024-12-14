package cn.walmart.app.order.myorder;

import android.content.Context;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * 禁止滑动的RecyclerView
 */
public class NoScrollLayoutManager extends LinearLayoutManager {
    public NoScrollLayoutManager(Context context) {
        super(context);
    }
    public NoScrollLayoutManager(Context context, @RecyclerView.Orientation int orientation,
                                 boolean reverseLayout) {
        super(context,orientation,reverseLayout);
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
