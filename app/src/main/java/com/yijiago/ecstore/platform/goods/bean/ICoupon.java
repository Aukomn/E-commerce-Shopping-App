package com.yijiago.ecstore.platform.goods.bean;

import com.yijiago.ecstore.R;

public interface ICoupon {

    String TYPE_SHOP = "xiaoyi";
    String TYPE_OVERSEA = "oversea";
    String TYPE_MARKETS = "market";

    default int getCouponLabel(String couponType) {
        if (TYPE_OVERSEA.equals(couponType)) {
            return R.drawable.sel_coupons_label_oversea;
        } else if (TYPE_MARKETS.equals(couponType)) {
            return R.drawable.sel_coupons_label_markets;
        } else {
            return R.drawable.sel_coupons_label_shop;
        }
    }

}
