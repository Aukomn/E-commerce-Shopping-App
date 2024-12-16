package cn.walmart.app.platform.improveorder;

import android.graphics.Typeface;
import android.util.TypedValue;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;

public class PriceFilterAdapter extends BaseQuickAdapter<PriceFilterAdapter.PriceRangeChoice, BaseViewHolder> {
    public PriceFilterAdapter() {
        super(R.layout.item_filter_deliver_item);
    }

    private int textSizeSP;

    public void setTextSizeSP(int textSizeSP) {
        this.textSizeSP = textSizeSP;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, PriceRangeChoice item) {
        holder.setText(R.id.tv_content, item.name);
        holder.setChecked(R.id.tv_content, item.isSelected);
        ((TextView) holder.getView(R.id.tv_content)).setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSP);
//        if (item.isSelected) {
//            ((TextView) holder.getView(R.id.tv_content)).setTypeface(null, Typeface.BOLD);
//        } else {
//            ((TextView) holder.getView(R.id.tv_content)).setTypeface(null, Typeface.NORMAL);
//        }
    }

    public static class PriceRangeChoice {
        public boolean isSelected;
        public String name;
        public String priceRange;

        public PriceRangeChoice(String name, String priceRange) {
            this.name = name;
            this.priceRange = priceRange;
        }
    }

    public List<PriceRangeChoice> getPriceRangeChoiceData() {
        List<PriceRangeChoice> rangeList = new ArrayList<>();
        rangeList.add(new PriceRangeChoice("全部", "0,"));
        rangeList.add(new PriceRangeChoice("0-10元", "0,10"));
        rangeList.add(new PriceRangeChoice("10-20元", "10,20"));
        rangeList.add(new PriceRangeChoice("20-50元", "20,50"));
        rangeList.add(new PriceRangeChoice("50-100元", "50,100"));
        rangeList.add(new PriceRangeChoice("100元以上", "100,"));
        return rangeList;
    }
}

