package cn.walmart.app.home.decoration.base;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.List;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

public abstract class DecorationSingleAdapter<T extends EngineEntity, VH extends EngineViewHolder> extends BaseSingleItemAdapter<T, VH> {

    private final int viewType;

    public DecorationSingleAdapter(int viewType) {
        this.viewType = viewType;
    }

    @Override
    protected int getItemViewType(int position, @NonNull List<?> list) {
        return viewType;
    }

    @Override
    public boolean isFullSpanItem(int itemType) {
        return true;
    }

}
