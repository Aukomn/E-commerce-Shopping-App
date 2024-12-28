package cn.walmart.app.wemorder.order.platform.bean;

import java.util.List;

//老接口bean
public class CouponsVO {
    private List<DiscountCouponVO> diyong;
    private List<DiscountCouponVO> youhui;

    public List<DiscountCouponVO> getDiyong() {
        return diyong;
    }

    public void setDiyong(List<DiscountCouponVO> diyong) {
        this.diyong = diyong;
    }

    public List<DiscountCouponVO> getYouhui() {
        return youhui;
    }

    public void setYouhui(List<DiscountCouponVO> youhui) {
        this.youhui = youhui;
    }
}