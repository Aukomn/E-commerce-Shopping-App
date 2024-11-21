package com.sobot.chat.widget.horizontalgridpage;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class SpaceItemDecoration2 extends RecyclerView.ItemDecoration {

    private int left;
    private int right;
    private int top;
    private int bottom;


    public SpaceItemDecoration2(int left,int right, int top,int bottom) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
    }

    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        super.onDraw(c, parent, state);
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        PagerGridLayoutManager layoutManager = (PagerGridLayoutManager) parent.getLayoutManager();
        //竖直方向的
        if (layoutManager.getOrientation() == PagerGridLayoutManager.VERTICAL) {
            //最后一项需要 bottom
            if (parent.getChildAdapterPosition(view) == layoutManager.getItemCount() - 1) {
                outRect.bottom = bottom;
            }
            if (parent.getChildAdapterPosition(view) == 0) {
                outRect.top = 0;
            } else {
                outRect.top = top;
            }
            outRect.left = left;
            outRect.right = right;
        } else {
            //最后一项需要right
            if (parent.getChildAdapterPosition(view) == layoutManager.getItemCount() - 1) {
                outRect.right = right;
            }
            outRect.top = top;
            outRect.left = left;
            outRect.bottom = bottom;
        }
    }


}