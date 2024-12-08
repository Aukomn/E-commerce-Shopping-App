package cn.walmart.app.platform.home.widget;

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

        StaggeredGridLayoutManager staggeredLayoutManager = (StaggeredGridLayoutManager) layoutManager;
        StaggeredGridLayoutManager.LayoutParams lp = (StaggeredGridLayoutManager.LayoutParams) view.getLayoutParams();
        int spanIndex = lp.getSpanIndex();
        int spanCount = staggeredLayoutManager.getSpanCount();
        int position = parent.getChildAdapterPosition(view);
        int itemCount = state.getItemCount();

        // No dividers for single-item scenarios or empty lists
        if (itemCount <= 1) {
            return;
        }

        // Horizontal divider (above the item)
        if (!lp.isFullSpan()) {
            // Change here: set full dividerHeight
            outRect.top = dividerHeight;
            outRect.bottom = dividerHeight;
        }

        // Vertical divider (left and right of the item)
        if (!lp.isFullSpan()) {
            if (spanIndex == 0) {
                // First column, only add right divider
                outRect.right = dividerHeight / 2;
            } else if (spanIndex == spanCount - 1) {
                // Last column, only add left divider
                outRect.left = dividerHeight / 2;
            } else {
                // Middle columns, add both left and right dividers
                outRect.left = dividerHeight / 2;
                outRect.right = dividerHeight / 2;
            }
        }

        // Special handling for the first row
        if (isFirstRow(position, spanIndex, spanCount)) {
            outRect.top = 0;
        }

        // Special handling for the last row
        if (isLastRow(position, itemCount, spanCount, staggeredLayoutManager)) {
            outRect.bottom = 0;
        }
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
            int position = parent.getChildAdapterPosition(child);

            // Horizontal divider (above the item)
            // Change here: draw half the height
            if (!lp.isFullSpan() && !isFirstRow(position, lp.getSpanIndex(), spanCount)) {
                c.drawRect(
                        child.getLeft() - (lp.getSpanIndex() > 0 ? dividerHeight / 2f : 0f),
                        child.getTop() - dividerHeight ,
                        child.getRight() + (lp.getSpanIndex() < spanCount - 1 ? dividerHeight / 2f : 0f),
                        child.getTop(),
                        dividerPaint
                );
            }

            // Vertical divider (left of the item)
            if (!lp.isFullSpan() && lp.getSpanIndex() > 0) {
                c.drawRect(
                        child.getLeft() - dividerHeight / 2f,
                        child.getTop() - (isFirstRow(position, lp.getSpanIndex(), spanCount) ? 0f : dividerHeight),
                        child.getLeft() - dividerHeight / 2f + dividerHeight,
                        child.getBottom(),
                        dividerPaint
                );
            }
        }
    }

    private boolean isFirstRow(int position, int spanIndex, int spanCount) {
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