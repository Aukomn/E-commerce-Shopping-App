package cn.walmart.app.home.decoration.widget;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

public class StaggeredDividerItemDecoration extends RecyclerView.ItemDecoration {

    private final int dividerHeight;
    private final Paint dividerPaint;

    public StaggeredDividerItemDecoration(float dividerHeightDp, int dividerColor) {
        this.dividerHeight = (int) (dividerHeightDp * Resources.getSystem().getDisplayMetrics().density);
        this.dividerPaint = new Paint();
        this.dividerPaint.setColor(dividerColor);
        this.dividerPaint.setStyle(Paint.Style.FILL);
    }

    public StaggeredDividerItemDecoration(float dividerHeightDp) {
        this(dividerHeightDp, Color.GRAY);
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);

        RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
        if (!(layoutManager instanceof StaggeredGridLayoutManager)) {
            return;
        }

        StaggeredGridLayoutManager.LayoutParams lp = (StaggeredGridLayoutManager.LayoutParams) view.getLayoutParams();

        if (state.getItemCount() <= 1) {
            return;
        }

        outRect.left = dividerHeight / 2;
        outRect.right = dividerHeight / 2;
        outRect.top = dividerHeight / 2;
        outRect.bottom = dividerHeight / 2;

    }

    @Override
    public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.onDraw(c, parent, state);

        RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
        if (!(layoutManager instanceof StaggeredGridLayoutManager)) {
            return;
        }

        StaggeredGridLayoutManager staggeredLayoutManager = (StaggeredGridLayoutManager) layoutManager;
        int spanCount = staggeredLayoutManager.getSpanCount();

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            StaggeredGridLayoutManager.LayoutParams lp = (StaggeredGridLayoutManager.LayoutParams) child.getLayoutParams();
            //int position = parent.getChildAdapterPosition(child);
            int position = lp.getSpanIndex();

            if (!isFirstRow(position, spanCount)) {
                c.drawRect(
                        child.getLeft() - dividerHeight / 2f,
                        child.getTop() - dividerHeight,
                        child.getRight() + dividerHeight / 2f,
                        child.getTop() - dividerHeight / 2f,
                        dividerPaint
                );
            }

            if (!isLastRow(position, state.getItemCount(), spanCount, staggeredLayoutManager)) {
                c.drawRect(
                        child.getLeft() - dividerHeight / 2f,
                        child.getBottom() + dividerHeight / 2f,
                        child.getRight() + dividerHeight / 2f,
                        child.getBottom() + dividerHeight,
                        dividerPaint
                );
            }

            c.drawRect(
                    child.getLeft() - dividerHeight / 2f,
                    child.getTop() - (isFirstRow(position, spanCount) ? 0 : dividerHeight / 2f),
                    child.getLeft(),
                    child.getBottom() + (isLastRow(position, state.getItemCount(), spanCount, staggeredLayoutManager) ? 0 : dividerHeight / 2f),
                    dividerPaint
            );

            c.drawRect(
                    child.getRight(),
                    child.getTop() - (isFirstRow(position, spanCount) ? 0 : dividerHeight / 2f),
                    child.getRight() + dividerHeight / 2f,
                    child.getBottom() + (isLastRow(position, state.getItemCount(), spanCount, staggeredLayoutManager) ? 0 : dividerHeight / 2f),
                    dividerPaint
            );
        }
    }

    private boolean isFirstRow(int position, int spanCount) {
        return position < spanCount;
    }

    private boolean isLastRow(int position, int itemCount, int spanCount, StaggeredGridLayoutManager layoutManager) {
        if (itemCount == 0) return false;

        int[] firstVisibleItemPositions = new int[spanCount];
        layoutManager.findFirstVisibleItemPositions(firstVisibleItemPositions);
        int lastVisibleItemPosition = 0;
        for (int pos : firstVisibleItemPositions) {
            lastVisibleItemPosition = Math.max(lastVisibleItemPosition, pos);
        }

        return position >= itemCount - (itemCount - lastVisibleItemPosition);
    }
}