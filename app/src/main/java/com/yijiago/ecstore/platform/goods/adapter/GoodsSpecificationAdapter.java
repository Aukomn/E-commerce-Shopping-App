package com.yijiago.ecstore.platform.goods.adapter;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GoodsSpecification;
import com.yijiago.ecstore.utils.GlideUtils;

public class GoodsSpecificationAdapter extends BaseQuickAdapter<GoodsSpecification, BaseViewHolder> {
    public GoodsSpecificationAdapter() {
        super(R.layout.item_goods_specification_color);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, GoodsSpecification object) {
        ImageView imageView = holder.getView(R.id.iv_picture);
        Glide.with(mContext)
                .load("")
                .apply(GlideUtils.circleCrop())
                .into(imageView);

        holder.setText(R.id.tv_content, "");

        holder.setGone(R.id.iv_stockout, false);


    }


    private void updateStyle(View view, TextView textView, int type, boolean isSelected) {
        if (type == 0) {
            view.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
            textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_111314));
        } else if (isSelected) {
            view.setBackgroundResource(R.drawable.shape_bg_st_e6f3fe_st_e6f3fe_co_90);
            textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));
        } else {
            textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_888E91));
            view.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
        }
    }
}
