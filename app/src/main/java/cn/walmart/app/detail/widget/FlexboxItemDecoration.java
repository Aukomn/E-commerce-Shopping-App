package cn.walmart.app.detail.widget;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class FlexboxItemDecoration extends RecyclerView.ItemDecoration {

    private final int dividerSize; // 分割线的宽度
    private final Paint paint;

    public FlexboxItemDecoration(int dividerSize, int color) {
        this.dividerSize = dividerSize;
        paint = new Paint();
        paint.setColor(color); // 设置分割线颜色
    }

    @Override
    public void onDrawOver(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.onDrawOver(c, parent, state);

        int childCount = parent.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = parent.getChildAt(i);
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();

            // 获取每个 item 的矩形区域
            int left = child.getRight() + params.rightMargin;
            int top = child.getTop() - params.topMargin;
            int right = left + dividerSize;
            int bottom = child.getBottom() + params.bottomMargin;

            // 绘制右侧的分割线
            c.drawRect(left, top, right, bottom, paint);

            // 检查是否是换行的第一个 item，需要绘制下边的分割线
            if (i + 1 < childCount) {
                View nextChild = parent.getChildAt(i + 1);
                RecyclerView.LayoutParams nextParams = (RecyclerView.LayoutParams) nextChild.getLayoutParams();
                // 判断是否换行：下一个项的左侧坐标是否小于当前项的右侧坐标
                if (nextChild.getLeft() < child.getRight()) {
                    int dividerTop = child.getBottom() + params.bottomMargin;
                    int dividerBottom = dividerTop + (dividerSize / 2);
                    c.drawRect(child.getLeft(), dividerTop, nextChild.getRight(), dividerBottom, paint);
                }
            }
        }
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        // 给每个 item 设置间距，用于绘制分割线
        outRect.set(0, 0, dividerSize, 0);
    }
}
