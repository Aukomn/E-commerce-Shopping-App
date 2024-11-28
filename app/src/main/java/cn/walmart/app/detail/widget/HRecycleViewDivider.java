package cn.walmart.app.detail.widget;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class HRecycleViewDivider extends RecyclerView.ItemDecoration {

    private final int mDividerWidth;
    private final int mDividerColor;

    // 构造方法
    public HRecycleViewDivider(int dividerWidth, int dividerColor) {
        mDividerWidth = dividerWidth;
        mDividerColor = dividerColor;
    }

    @Override
    public void onDrawOver(@NonNull Canvas c, RecyclerView parent, @NonNull RecyclerView.State state) {
        int childCount = parent.getChildCount();
        Paint paint = new Paint();
        paint.setColor(mDividerColor); // 设置分割线颜色

        // 遍历每个子项，绘制分割线
        for (int i = 0; i < childCount - 1; i++) {  // -1 目的是避免最后一项后绘制分割线
            View child = parent.getChildAt(i);
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();

            // 计算分割线的位置，这里放在每个 item 的右侧
            int left = child.getRight() + params.rightMargin;
            int right = left + mDividerWidth;

            // 计算分割线的上下边界（保持与 item 高度一致）
            int top = child.getTop();
            int bottom = child.getBottom();

            // 绘制分割线
            c.drawRect(left, top, right, bottom, paint);
        }
    }
}
