package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeSearchFilterAdapter extends BaseSectionQuickAdapter<SectionEntityImpl<FilterBean>, BaseViewHolderExt> {

    OnItemSelectListener onItemSelectListener;
    Map<String,String> map = new HashMap<>();

    public HomeSearchFilterAdapter setOnItemSelectListener(OnItemSelectListener onItemSelectListener) {
        this.onItemSelectListener = onItemSelectListener;
        return this;
    }

    public HomeSearchFilterAdapter(List<SectionEntityImpl<FilterBean>> data) {
        super(R.layout.home_search_filter_name, R.layout.home_search_filter_title, data);
    }

    @Override
    protected void convertHead(BaseViewHolderExt holder, SectionEntityImpl<FilterBean> entity) {
        FilterBean bean = entity.t;
        holder.setGone(R.id.ll_min_max, "价格区间（元）".equals(bean.name));
        holder.setText(R.id.tv_title, bean.name);
        holder.setText(R.id.edit_min, bean.minPrice);
        holder.setText(R.id.edit_max, bean.maxPrice);
        EditText min = holder.getView(R.id.edit_min);
        min.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                bean.minPrice = s.toString();
                if (onItemSelectListener != null) {
                    onItemSelectListener.minPriceChange(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        EditText max = holder.getView(R.id.edit_max);
        max.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                bean.maxPrice = s.toString();
                if (onItemSelectListener != null) {
                    onItemSelectListener.maxPriceChange(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, SectionEntityImpl<FilterBean> entity) {
        FilterBean bean = entity.t;
        setNameColor(holder, bean);
        holder.setText(R.id.tv_name, bean.name);
        holder.setOnClickListener(R.id.tv_name, view -> {
            bean.isSelect = !bean.isSelect;
//            setNameColor(holder, bean);
//            bean.parent.updateSelectName(bean.name);
//            notifyDataSetChanged();
            if (onItemSelectListener != null) {
                onItemSelectListener.select(bean);
            }
        });
    }

    private void setNameColor(@NotNull BaseViewHolderExt holder, FilterBean bean) {
        if (bean.isSelect) {
            holder.setTextColor(R.id.tv_name, Color.parseColor("#FF4050"))
                    .setBackgroundRes(R.id.ly_item, R.drawable.shape_30dp_border_ff2942)
                    .setGone(R.id.iv_yes,true);
        } else {
            holder.setTextColor(R.id.tv_name, Color.parseColor("#333333"))
                    .setBackgroundRes(R.id.ly_item, R.drawable.shape_30dp_border_f6f7fb)
                    .setGone(R.id.iv_yes,false);
        }
    }

    public interface OnItemSelectListener {
        void select(FilterBean bean);
        void minPriceChange(String minPrice);
        void maxPriceChange(String maxPrice);
    }
}
