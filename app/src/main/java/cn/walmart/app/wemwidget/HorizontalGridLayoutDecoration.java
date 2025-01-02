package cn.walmart.app.wemwidget;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class HorizontalGridLayoutDecoration extends RecyclerView.ItemDecoration {
    private final int side;
    private final int space;
    public HorizontalGridLayoutDecoration(int side,int space) {
        this.side = side;
        this.space = space;
    }
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        // 设置水平间距
        if (parent.getChildAdapterPosition(view) == 0){//第一个
            outRect.left = side;
        }else {//中间的
            outRect.left = space;
        }
    }
}
