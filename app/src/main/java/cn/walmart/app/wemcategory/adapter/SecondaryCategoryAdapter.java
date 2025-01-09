package cn.walmart.app.wemcategory.adapter;


import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.SecondaryCategoryEntity;


public class SecondaryCategoryAdapter extends BaseQuickAdapter<SecondaryCategoryEntity, BaseViewHolder> {
    public SecondaryCategoryAdapter() {
        super(R.layout.item_secondary_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, SecondaryCategoryEntity item) {
        holder.setText(R.id.tv_content, item.getName());
        holder.setVisible(R.id.indicator, item.isSelected());
//        holder.setGone(R.id.iv_recommend, holder.getLayoutPosition() == 0);

        TextView contentView = holder.getView(R.id.tv_content);

        if (item.isSelected()) {
            contentView.setTextColor(Color.parseColor("#0787F3"));

            if (holder.getLayoutPosition() == 0) {
                holder.setBackgroundRes(R.id.rootLayout, R.drawable.shape_bg_white_left_top_co_12);
            } else {
                holder.setBackgroundColor(R.id.rootLayout, Color.WHITE);
            }
        } else {
            contentView.setTextColor(Color.parseColor("#323638"));
            holder.setBackgroundColor(R.id.rootLayout, ContextCompat.getColor(mContext, R.color.transparent));
        }

    }
}
