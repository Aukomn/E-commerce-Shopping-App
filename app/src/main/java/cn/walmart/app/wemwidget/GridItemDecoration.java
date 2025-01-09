package cn.walmart.app.wemwidget;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GridItemDecoration extends RecyclerView.ItemDecoration{
    private final int hSpace;
    private final int vSpace;
    private int spanCount = -1;
    public GridItemDecoration(int horizontal,int vertical) {
        hSpace = horizontal;
        vSpace = vertical;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
        if (layoutManager instanceof GridLayoutManager) {
            if (spanCount == -1) {
                spanCount = ((GridLayoutManager)layoutManager).getSpanCount();
            }
            int position = parent.getChildAdapterPosition(view);
            /* 绘制垂直边距 */
            if (position >= spanCount) { //第一行之外绘制垂直边距
                outRect.top = vSpace;
            }
            /* 绘制水平边距 */
            int pInLine = position % spanCount; // 行内位置
            if (pInLine == 0) {
                outRect.left = 0;
            } else {
                outRect.left = (int) (pInLine * 1f * hSpace / spanCount);
            }
            outRect.right = (int) ((spanCount - pInLine - 1) * 1f * hSpace / spanCount);
        } else {
            Log.e("GridItemDecoration", "layoutManager isn't GridLayoutManager");
        }
    }
}
