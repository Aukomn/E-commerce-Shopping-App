package com.yijiago.ecstore.platform.goods.fragment;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;

public class GoodDetailsCouponAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolder> {
    public GoodDetailsCouponAdapter() {
        super(R.layout.item_good_details_coupon);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CouponBean item) {

        if (holder.getLayoutPosition() == 0) {
            holder.setGone(R.id.tv_ticket, true);
            holder.setBackgroundRes(R.id.tv_discount, R.drawable.shape_bg_ed220b_right_co_3);
        } else {
            holder.setGone(R.id.tv_ticket, false);
            holder.setBackgroundRes(R.id.tv_discount, R.drawable.shape_bg_ed220b_co_3);
        }
        holder.setText(R.id.tv_discount, item.couponDiscount);

    }
}
