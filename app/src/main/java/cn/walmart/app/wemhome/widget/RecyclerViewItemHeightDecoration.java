package cn.walmart.app.wemhome.widget;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import io.reactivex.annotations.NonNull;

public class RecyclerViewItemHeightDecoration  extends RecyclerView.ItemDecoration{
    private final OnItemHeightListener listener;

    public RecyclerViewItemHeightDecoration(OnItemHeightListener listener) {
        this.listener = listener;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        int position = parent.getChildAdapterPosition(view);
        if (listener != null) {
            listener.onItemHeight(position, view.getMeasuredHeight());
        }
    }

    public interface OnItemHeightListener {
        void onItemHeight(int position, int height);
    }
}
