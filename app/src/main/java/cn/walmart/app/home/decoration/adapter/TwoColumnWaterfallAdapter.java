package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemwidget.GoodsListItemBean;

public class TwoColumnWaterfallAdapter extends BaseQuickAdapter<GoodsListItemBean, EngineViewHolder> {

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder engineViewHolder, int i, @Nullable GoodsListItemBean goodsListItemBean) {

    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int i) {
        return null;
    }

}
