package com.yijiago.ecstore.category;


import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;


public class SecondaryCategoryAdapter extends BaseQuickAdapter<SecondaryCategoryEntity, BaseViewHolder> {
    public SecondaryCategoryAdapter() {
        super(R.layout.item_secondary_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, SecondaryCategoryEntity item) {
        holder.setText(R.id.tv_content, item.getName());
        holder.setGone(R.id.indicator, item.isSelected());
        holder.setGone(R.id.iv_recommend, false);
        if (item.isSelected()) {
            if (holder.getLayoutPosition() == 0) {
                holder.setBackgroundRes(R.id.rootLayout, R.drawable.shape_bg_white_left_top_co_12);
            } else {
                holder.setBackgroundColor(R.id.rootLayout, Color.WHITE);
            }
        } else {
            holder.setBackgroundColor(R.id.rootLayout, ContextCompat.getColor(mContext, R.color.transparent));
        }

    }
}
