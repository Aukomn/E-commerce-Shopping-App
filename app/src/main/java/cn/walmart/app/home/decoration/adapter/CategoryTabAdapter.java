package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;

public class CategoryTabAdapter extends DecorationSingleAdapter<ThreeColumnsTitle, EngineViewHolder> {

    public CategoryTabAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder engineViewHolder, @Nullable ThreeColumnsTitle threeColumnsTitle) {

    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return null;
    }

}
