package cn.walmart.app.home.decoration.base;

import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.List;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

public abstract class DecorationSingleAdapter<T extends EngineEntity, VH extends EngineViewHolder> extends BaseSingleItemAdapter<T, VH> {

    private final int viewType;
    private final long randomId;

    private DecorationBaseInterFace lister;

    public DecorationSingleAdapter(int viewType) {
        this.viewType = viewType;
        randomId = (long) (Math.random() * 1000000);
        setHasStableIds(true);
    }

    public void setLister(DecorationBaseInterFace lister) {
        this.lister = lister;
    }

    public void addClickEvent(View view, Object item, int position) {
        if (lister != null) {
            lister.setClickListener(view, item, position);
        }
    }

    public void addBuriedPointEvent(View view, Object item, int parentPosition, int childPosition, boolean isClick) {
        if (lister != null) {
            lister.setBuriedPointListener(view, item, parentPosition, childPosition, isClick);
        }
    }

    @Override
    protected int getItemViewType(int position, @NonNull List<?> list) {
        return viewType;
    }

    @Override
    public boolean isFullSpanItem(int itemType) {
        return true;
    }

    @Override
    public long getItemId(int position) {
        return viewType + randomId + position;
    }

}
