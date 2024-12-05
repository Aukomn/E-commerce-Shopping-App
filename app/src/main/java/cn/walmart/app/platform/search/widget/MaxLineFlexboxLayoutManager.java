package cn.walmart.app.platform.search.widget;

import android.content.Context;
import android.util.Log;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexLine;
import com.google.android.flexbox.FlexboxLayoutManager;

import java.util.List;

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