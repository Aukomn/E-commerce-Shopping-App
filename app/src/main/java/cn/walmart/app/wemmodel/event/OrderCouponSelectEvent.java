package cn.walmart.app.wemmodel.event;

import java.util.List;

import cn.walmart.app.wemother.checkout.bean.CheckoutBean;

/**
 * 下单选择优惠券事件
 */
public class OrderCouponSelectEvent extends BaseEvent {
    //优惠券code值
    private String couponCode;

    //可用优惠券列表
    private List<CheckoutBean.CouponListBean> couponListVOS;

    public OrderCouponSelectEvent(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public List<CheckoutBean.CouponListBean> getCouponListVOS() {
        return couponListVOS;
    }

    public void setCouponListVOS(List<CheckoutBean.CouponListBean> couponListVOS) {
        this.couponListVOS = couponListVOS;
    }
}
