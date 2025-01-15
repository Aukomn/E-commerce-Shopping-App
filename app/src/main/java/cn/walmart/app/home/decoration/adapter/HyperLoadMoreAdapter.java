package cn.walmart.app.home.decoration.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.chad.library.adapter4.util.AdapterUtilsKt;

import cn.walmart.app.databinding.HyperViewLoadMoreBinding;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;

public class HyperLoadMoreAdapter extends TrailingLoadStateAdapter<EngineViewHolder> {

    @NonNull
    @Override
    public EngineViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, @NonNull LoadState loadState) {
        HyperViewLoadMoreBinding binding = HyperViewLoadMoreBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        EngineViewHolder viewHolder = new EngineViewHolder(binding.getRoot());
        binding.loadMoreLoadFailView.setOnClickListener(v -> invokeFailRetry());
        binding.loadMoreLoadCompleteView.setOnClickListener(v -> invokeLoadMore());
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull EngineViewHolder holder, @NonNull LoadState loadState) {
        HyperViewLoadMoreBinding binding = HyperViewLoadMoreBinding.bind(holder.itemView);
        if(loadState instanceof LoadState.NotLoading){
            if (loadState.getEndOfPaginationReached()) {
                binding.loadMoreLoadCompleteView.setVisibility(View.GONE);
                binding.loadMoreLoadingView.setVisibility(View.GONE);
                binding.loadMoreLoadFailView.setVisibility(View.GONE);
                binding.loadMoreLoadEndView.setVisibility(View.VISIBLE);
            } else {
                binding.loadMoreLoadCompleteView.setVisibility(View.VISIBLE);
                binding.loadMoreLoadingView.setVisibility(View.GONE);
                binding.loadMoreLoadFailView.setVisibility(View.GONE);
                binding.loadMoreLoadEndView.setVisibility(View.GONE);
            }
        }
        if(loadState instanceof LoadState.Loading){
            binding.loadMoreLoadCompleteView.setVisibility(View.GONE);
            binding.loadMoreLoadingView.setVisibility(View.VISIBLE);
            binding.loadMoreLoadFailView.setVisibility(View.GONE);
            binding.loadMoreLoadEndView.setVisibility(View.GONE);
        }
        if(loadState instanceof LoadState.Error){
            binding.loadMoreLoadCompleteView.setVisibility(View.GONE);
            binding.loadMoreLoadingView.setVisibility(View.GONE);
            binding.loadMoreLoadFailView.setVisibility(View.VISIBLE);
            binding.loadMoreLoadEndView.setVisibility(View.GONE);
        }
        if(loadState instanceof LoadState.None){
            binding.loadMoreLoadCompleteView.setVisibility(View.GONE);
            binding.loadMoreLoadingView.setVisibility(View.GONE);
            binding.loadMoreLoadFailView.setVisibility(View.GONE);
            binding.loadMoreLoadEndView.setVisibility(View.GONE);
        }
    }


    @Override
    public void onViewAttachedToWindow(@NonNull EngineViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        AdapterUtilsKt.asStaggeredGridFullSpan(holder);
    }
    
}
