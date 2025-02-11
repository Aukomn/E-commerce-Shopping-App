package cn.walmart.app.home.decoration.base;


import androidx.annotation.NonNull;

import com.chad.library.adapter4.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

public abstract class DecorationQuickAdapter<T extends EngineEntity, VH extends EngineViewHolder> extends BaseQuickAdapter<T, VH> {

    private final int viewType;

    private final long randomId;

    public DecorationQuickAdapter(int viewType) {
        this.viewType = viewType;
        randomId = (long) (Math.random() * 10000000);
        setHasStableIds(true);
    }

    @Override
    protected int getItemViewType(int position, @NonNull List<? extends T> list) {
        return viewType;
    }

    @Override
    public long getItemId(int position) {
        return viewType + randomId + position;
    }

}
