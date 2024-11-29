package cn.walmart.app.platform.improveorder;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;

public class PriceFilterAdapter extends BaseQuickAdapter<PriceFilterAdapter.PriceRange, BaseViewHolder> {
    public PriceFilterAdapter() {
        super(R.layout.item_three_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, PriceRange item) {
        holder.setText(R.id.tv_content, item.name);
        holder.setChecked(R.id.tv_content, item.isSelected);
    }

    public static class PriceRange {
        public boolean isSelected;
        public String name;
        public float min;
        public float max;

        public PriceRange(String name, float min, float max) {
            this.name = name;
            this.min = min;
            this.max = max;
        }
    }

    public List<PriceRange> getPriceFilterData() {
        List<PriceRange> rangeList = new ArrayList<>();
        rangeList.add(new PriceRange("全部", 0, -1));
        rangeList.add(new PriceRange("0-10元", 0, 10));
        rangeList.add(new PriceRange("10-20元", 10, 20));
        rangeList.add(new PriceRange("20-50元", 20, 50));
        rangeList.add(new PriceRange("50-100元", 50, 100));
        rangeList.add(new PriceRange("100元以上", 100, -1));
        return rangeList;
    }
}

