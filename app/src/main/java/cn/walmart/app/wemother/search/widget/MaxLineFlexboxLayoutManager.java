package cn.walmart.app.wemother.search.widget;

import android.content.Context;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexboxLayoutManager;

public class MaxLineFlexboxLayoutManager extends FlexboxLayoutManager {

    private OnLayoutCompletedListener onLayoutCompletedListener;

    public MaxLineFlexboxLayoutManager(Context context, int flexDirection, int flexWrap) {
        super(context, flexDirection, flexWrap);
    }

    public void setOnLayoutCompletedListener(OnLayoutCompletedListener onLayoutCompletedListener) {
        this.onLayoutCompletedListener = onLayoutCompletedListener;
    }

    @Override
    public void onLayoutCompleted(RecyclerView.State state) {
        super.onLayoutCompleted(state);
        if (onLayoutCompletedListener != null) {
            onLayoutCompletedListener.onLayoutCompleted(state);
        }
    }

    public interface OnLayoutCompletedListener {
        void onLayoutCompleted(RecyclerView.State state);
    }
}