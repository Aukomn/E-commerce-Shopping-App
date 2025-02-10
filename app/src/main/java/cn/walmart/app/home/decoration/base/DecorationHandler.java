package cn.walmart.app.home.decoration.base;

import com.chad.library.adapter4.BaseQuickAdapter;

public abstract class DecorationHandler<T> implements BaseQuickAdapter.OnItemChildClickListener<T> {

    protected BaseQuickAdapter<T, ?> adapter;

    public DecorationHandler(BaseQuickAdapter<T, ?> adapter) {
        this.adapter = adapter;
    }

}
