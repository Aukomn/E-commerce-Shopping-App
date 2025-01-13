package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter4.BaseSingleItemAdapter;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;

public class MainNavigationAdapter extends BaseSingleItemAdapter<PlatformPageMultiItem, EngineViewHolder> {


    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder engineViewHolder, @Nullable PlatformPageMultiItem platformPageMultiItem) {

    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int i) {
        return null;
    }

    @Override
    public boolean isFullSpanItem(int itemType) {
        return true;
    }

}
