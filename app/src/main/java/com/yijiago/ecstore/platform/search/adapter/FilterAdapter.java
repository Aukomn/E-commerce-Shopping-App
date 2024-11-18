package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import androidx.annotation.NonNull;

public class FilterAdapter extends BaseSectionQuickAdapter<SectionEntityImpl<FilterBean>, BaseViewHolderExt> {

    OnItemSelectListener onItemSelectListener;

    public FilterAdapter setOnItemSelectListener(OnItemSelectListener onItemSelectListener) {
        this.onItemSelectListener = onItemSelectListener;
        return this;
    }

    public FilterAdapter(List<SectionEntityImpl<FilterBean>> data) {
        super(R.layout.filter_name, R.layout.filter_title, data);
    }

    @Override
    protected void convertHead(BaseViewHolderExt holder, SectionEntityImpl<FilterBean> entity) {
        FilterBean bean = entity.t;
        holder.setGone(R.id.ll_min_max, "价格区间".equals(bean.name));
        holder.setText(R.id.tv_title, bean.name);
        holder.setText(R.id.edit_min, bean.minPrice);
        holder.setText(R.id.edit_max, bean.maxPrice);
        holder.setText(R.id.tv_select_name, bean.selectName);
        holder.setVisible(R.id.iv_more, !("价格区间".equals(bean.name) || "折扣与服务".equals(bean.name)));
        holder.setVisible(R.id.tv_select_name, !("价格区间".equals(bean.name) || "折扣与服务".equals(bean.name)));
        holder.setImageResource(R.id.iv_more, bean.isExpand ? R.mipmap.ic_arrow_up : R.mipmap.ic_arrow_down);
        holder.setOnClickListener(R.id.iv_more, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemSelectListener != null) {
                    onItemSelectListener.expand(entity);
                }
            }
        });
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
                    .setBackgroundRes(R.id.tv_name, R.drawable.bg_fff0f1_fill_r100);
        } else {
            holder.setTextColor(R.id.tv_name, Color.parseColor("#333333"))
                    .setBackgroundRes(R.id.tv_name, R.drawable.bg_f5f5f5_fill_r100);
        }
    }

    public interface OnItemSelectListener {
        void select(FilterBean bean);

        void expand(SectionEntityImpl<FilterBean> entity);

        void minPriceChange(String minPrice);

        void maxPriceChange(String maxPrice);
    }
}
