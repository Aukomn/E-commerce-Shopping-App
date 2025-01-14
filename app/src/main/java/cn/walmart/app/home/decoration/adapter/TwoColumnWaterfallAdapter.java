package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.walmart.app.home.decoration.base.DecorationQuickAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemwidget.GoodsListItemBean;

public class TwoColumnWaterfallAdapter extends DecorationQuickAdapter<GoodsListItemBean, EngineViewHolder> {

    public TwoColumnWaterfallAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder engineViewHolder, int position, @Nullable GoodsListItemBean goodsListItemBean) {

    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return null;
    }

}
