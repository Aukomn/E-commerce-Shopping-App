package cn.walmart.app.platform.search.fragment;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductEntity;

public class SearchAdapter extends CategoryProductAdapter {

    public SearchAdapter(List<CategoryProductEntity> data) {
        super(data);
        addItemType(-1, R.layout.search_item_guess_like);
        addItemType(-2, R.layout.item_load_completed);
    }

    public static class DividerItemDecoration extends RecyclerView.ItemDecoration {

        private static final int[] ATTRS = new int[]{android.R.attr.listDivider};

        private Drawable mDivider;
        private BaseMultiItemQuickAdapter adapter;

        public DividerItemDecoration(Context context, BaseMultiItemQuickAdapter adapter) {
            final TypedArray styledAttributes = context.obtainStyledAttributes(ATTRS);
            this.mDivider = styledAttributes.getDrawable(0);
            this.adapter = adapter;
            styledAttributes.recycle();
        }

        @Override
        public void onDrawOver(Canvas c, RecyclerView parent, RecyclerView.State state) {
            int left = parent.getPaddingLeft();
            int right = parent.getWidth() - parent.getPaddingRight();

            int childCount = parent.getChildCount();
            for (int i = 0; i < childCount; i++) {
                if (adapter.getItemViewType(i) < 0) {
                    continue;
                }
                View child = parent.getChildAt(i);

                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();

                int top = child.getBottom() + params.bottomMargin;
                int bottom = top + mDivider.getIntrinsicHeight();

                mDivider.setBounds(left, top, right, bottom);
                mDivider.draw(c);
            }
        }
    }
}
