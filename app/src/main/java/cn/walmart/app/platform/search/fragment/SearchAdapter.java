package cn.walmart.app.platform.search.fragment;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductEntity;

public class SearchAdapter extends CategoryProductAdapter {

    public SearchAdapter(List<CategoryProductEntity> data) {
        super(data, 0);
        addItemType(-1, R.layout.search_item_guess_like);
        addItemType(-2, R.layout.item_load_completed);
    }

    public static class DividerItemDecoration extends RecyclerView.ItemDecoration {

        private Paint mPaint;
        private Paint mPaint2;
        private float marginLeftPx;
        private float lineHeightPX;
        private SearchAdapter adapter;

        public DividerItemDecoration(SearchAdapter adapter, float marginLeftPx, float lineHeightPX) {
            this.adapter = adapter;
            this.marginLeftPx = marginLeftPx;
            this.lineHeightPX = lineHeightPX;
            mPaint = new Paint();
            mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            mPaint.setColor(0xFFe3e5e6);
            mPaint2 = new Paint();
            mPaint2.setStyle(Paint.Style.FILL_AND_STROKE);
            mPaint2.setColor(Color.TRANSPARENT);
        }

        @Override
        public void onDrawOver(Canvas canvas, RecyclerView parent, RecyclerView.State state) {
            int left = parent.getPaddingLeft();
            int right = parent.getWidth() - parent.getPaddingRight();

            int childCount = parent.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View child = parent.getChildAt(i);

                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();

                int top = child.getBottom() + params.bottomMargin;
                float bottom = top + lineHeightPX;// 分割线的高度

                int index = parent.getChildAdapterPosition(child);
                if (index < 0) {
                    canvas.drawRect(left + marginLeftPx, top, right, bottom, mPaint);
                } else if (index < adapter.getData().size() - 1
                        && adapter.getData().get(index + 1).getItemType() < 0) {
                    canvas.drawRect(left + marginLeftPx, top, right, bottom, mPaint2);
                } else if (adapter.getData().get(index).getItemType() < 0) {
                    canvas.drawRect(left + marginLeftPx, top, right, bottom, mPaint2);
                } else {
                    canvas.drawRect(left + marginLeftPx, top, right, bottom, mPaint);
                }
            }
        }
    }
}
