package cn.walmart.app.home.decoration.adapter;

import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.chad.library.adapter4.util.AdapterUtilsKt;

import cn.walmart.app.home.decoration.engine.EngineViewHolder;

public class HyperLoadMoreAdapter extends TrailingLoadStateAdapter<EngineViewHolder> {


    @Override
    public void onBindViewHolder(@NonNull EngineViewHolder engineViewHolder, @NonNull LoadState loadState) {

    }

    @NonNull
    @Override
    public EngineViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, @NonNull LoadState loadState) {
        return null;
    }

    @Override
    public void onViewAttachedToWindow(@NonNull EngineViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        AdapterUtilsKt.asStaggeredGridFullSpan(holder);
    }
    
}
