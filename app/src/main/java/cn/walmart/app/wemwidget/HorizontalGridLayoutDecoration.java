package cn.walmart.app.wemwidget;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class HorizontalGridLayoutDecoration extends RecyclerView.ItemDecoration {
    private final int side;
    private final int space;
    private int row = 1;

    public HorizontalGridLayoutDecoration(int side, int space, int row) {
        this.side = side;
        this.space = space;
        this.row = row;
    }

    public HorizontalGridLayoutDecoration(int side, int space) {
        this.side = side;
        this.space = space;
    }
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        if (row == 1){
            // 设置水平间距
            if (parent.getChildAdapterPosition(view) == 0){//第一个
                outRect.left = side;
            }else {//中间的
                outRect.left = space;
            }
        }else {
            if (parent.getChildAdapterPosition(view) < row){
                outRect.left = side;
            }else {
                outRect.left = space;
            }
            if (parent.getChildAdapterPosition(view) % row == 0){
                outRect.top = 0;
            }else {
                outRect.top = space / 2;//横向和竖向都是space，竖向不知道为什么需要除以2
            }
            if (state.getItemCount() % row == 0){
                int position = parent.getChildAdapterPosition(view);
                if (position > state.getItemCount() - row - 1){
                    outRect.right = side;
                }
            }
        }
        if (parent.getChildAdapterPosition(view) == state.getItemCount()-1){
            outRect.right = side;
        }
    }
}
