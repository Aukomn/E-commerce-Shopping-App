package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * 作者：张海清
 * 店铺优惠标签
 */
public class ShopCouponsAdapter extends BaseQuickAdapter<HomeShopCouponsTagsBean.DataBean, BaseViewHolderExt> {

    public ShopCouponsAdapter(@Nullable ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        super(R.layout.item_home_shop_shop_coupons, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, HomeShopCouponsTagsBean.DataBean item) {
        CouponView cv_promotion_type1 = helper.getView(R.id.couponview1);
        cv_promotion_type1.setLeftText(item.getIconText())
                .setPromotionType(item.getPromotionType())
                .setRigthText(item.getDescription());
    }
}
