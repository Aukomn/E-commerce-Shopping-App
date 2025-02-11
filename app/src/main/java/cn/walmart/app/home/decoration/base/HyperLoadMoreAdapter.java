package cn.walmart.app.home.decoration.base;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.chad.library.adapter4.util.AdapterUtilsKt;

import cn.walmart.app.R;
import cn.walmart.app.databinding.HyperViewLoadMoreBinding;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;

public class HyperLoadMoreAdapter extends TrailingLoadStateAdapter<EngineViewHolder> {

    public HyperLoadMoreAdapter() {
        setHasStableIds(true);
    }

    @NonNull
    @Override
    public EngineViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, @NonNull LoadState loadState) {
        HyperViewLoadMoreBinding binding = HyperViewLoadMoreBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        EngineViewHolder viewHolder = new EngineViewHolder(binding.getRoot());
        binding.loadMoreFailure.setOnClickListener(v -> invokeFailRetry());
        Glide.with(binding.ivLoadingBody).asGif().load(R.mipmap.gif_loading).into(binding.ivLoadingBody);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull EngineViewHolder holder, @NonNull LoadState loadState) {
        HyperViewLoadMoreBinding binding = HyperViewLoadMoreBinding.bind(holder.itemView);
        if (loadState instanceof LoadState.NotLoading) {
            if (loadState.getEndOfPaginationReached()) {
                binding.loadMoreLoading.setVisibility(View.GONE);
                binding.loadMoreFailure.setVisibility(View.GONE);
                binding.loadMoreCompleted.setVisibility(View.VISIBLE);
            } else {
                binding.loadMoreLoading.setVisibility(View.VISIBLE);
                binding.loadMoreFailure.setVisibility(View.GONE);
                binding.loadMoreCompleted.setVisibility(View.GONE);
            }
        }
        if (loadState instanceof LoadState.Loading) {
            binding.loadMoreLoading.setVisibility(View.VISIBLE);
            binding.loadMoreFailure.setVisibility(View.GONE);
            binding.loadMoreCompleted.setVisibility(View.GONE);
        }
        if (loadState instanceof LoadState.Error) {
            binding.loadMoreLoading.setVisibility(View.GONE);
            binding.loadMoreFailure.setVisibility(View.VISIBLE);
            binding.loadMoreCompleted.setVisibility(View.GONE);
        }
        if (loadState instanceof LoadState.None) {
            binding.loadMoreLoading.setVisibility(View.GONE);
            binding.loadMoreFailure.setVisibility(View.GONE);
            binding.loadMoreCompleted.setVisibility(View.GONE);
        }
    }


    @Override
    public void onViewAttachedToWindow(@NonNull EngineViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        AdapterUtilsKt.asStaggeredGridFullSpan(holder);
    }

    @Override
    public long getItemId(int position) {
        return -1;
    }
}
