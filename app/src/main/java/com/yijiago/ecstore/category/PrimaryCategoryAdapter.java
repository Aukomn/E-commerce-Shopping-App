package com.yijiago.ecstore.category;

import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.GlideUtils;


public class PrimaryCategoryAdapter extends BaseQuickAdapter<CategoryEntity.CategoryList, BaseViewHolder> {

    public PrimaryCategoryAdapter() {
        super(R.layout.item_primary_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CategoryEntity.CategoryList item) {
        ImageView imageView = holder.getView(R.id.iv_icon);
        Glide.with(mContext)
                .load(item.getPictureUrl())
                .apply(GlideUtils.circleCrop(12))
                .into(imageView);
        if (item.isChecked()) {
            imageView.setBackgroundResource(R.drawable.shape_border_078773);
        } else {
            imageView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.transparent));
        }
        holder.setText(R.id.tv_title, item.getName());
        holder.setChecked(R.id.tv_title, item.isChecked());

    }
}
