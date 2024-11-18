package com.yijiago.ecstore.platform.goods.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

public class CouponsItemAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolderExt> {
    public CouponsItemAdapter(@Nullable List<CouponBean> data) {
        super(R.layout.platform_goods_detail_promotions_coupon_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponBean item) {
        if (item.hasRandom == 1){
            helper.setText(R.id.tv_coupon, "随机金额券");
        }else {
            helper.setText(R.id.tv_coupon, item.useRule);
        }
    }
}