package com.yijiago.ecstore.order.myorder;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.OrderListEntity;
import com.yijiago.ecstore.utils.GlideUtils;

public class OrderImageAdapter extends BaseQuickAdapter<OrderListEntity.ItemsDTO, BaseViewHolder> {
    public OrderImageAdapter() {
        super(R.layout.item_order_image);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, OrderListEntity.ItemsDTO item) {
        ImageView imageView = holder.getView(R.id.imageView);
        Glide.with(mContext)
                .load(item.productPicPath)
                .apply(GlideUtils.circleCrop(8))
                .into(imageView);

    }
}
