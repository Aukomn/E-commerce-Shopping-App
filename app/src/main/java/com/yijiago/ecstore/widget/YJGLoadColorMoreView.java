package com.yijiago.ecstore.widget;

import android.widget.RelativeLayout;

import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.yijiago.ecstore.R;

public class /**/YJGLoadColorMoreView extends LoadMoreView {

    private int backgroundResId;

    public YJGLoadColorMoreView(int backgroundResId) {
        super();
        this.backgroundResId = backgroundResId;
    }

    @Override
    public int getLayoutId() {
        return R.layout.layout_loading_more;
    }

    @Override
    protected int getLoadingViewId() {
        return R.id.load_more_loading_view;
    }

    @Override
    protected int getLoadFailViewId() {
        return R.id.load_more_load_fail_view;
    }

    @Override
    protected int getLoadEndViewId() {
        return R.id.load_more_load_end_view;
    }

    @Override
    public void convert(BaseViewHolder holder) {
        super.convert(holder);
        RelativeLayout ll = holder.getView(R.id.ll_load_more);
        ll.setBackgroundColor(backgroundResId);
    }
}
