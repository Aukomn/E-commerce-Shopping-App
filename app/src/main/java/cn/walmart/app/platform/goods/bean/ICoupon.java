package cn.walmart.app.platform.goods.bean;

import cn.walmart.app.R;

public interface ICoupon {

    String TYPE_SHOP = "xiaoyi";
    String TYPE_OVERSEA = "oversea";
    String TYPE_MARKETS = "market";

    default int getCouponLabel(String couponType) {
        if (TYPE_OVERSEA.equals(couponType)) {
            return R.drawable.sel_coupons_label_oversea;
        } else if (TYPE_MARKETS.equals(couponType)) {
//            return R.drawable.sel_coupons_label_markets;
        } else {
//            return R.drawable.sel_coupons_label_shop;
        }
        return 0;
    }

}
