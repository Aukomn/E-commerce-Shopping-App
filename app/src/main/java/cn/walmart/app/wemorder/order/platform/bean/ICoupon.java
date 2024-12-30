package cn.walmart.app.wemorder.order.platform.bean;

import cn.walmart.app.R;

public interface ICoupon {

    String TYPE_SHOP = "xiaoyi";
    String TYPE_OVERSEA = "oversea";
    String TYPE_MARKETS = "market";

    default int getCouponLabel(String couponType) {
        if (TYPE_OVERSEA.equals(couponType)) {
            return R.drawable.sel_coupons_label_oversea;
        } else if (TYPE_MARKETS.equals(couponType)) {
            return R.drawable.login_button_selector;
        } else {
            return R.drawable.login_button_selector;
        }
    }

}
