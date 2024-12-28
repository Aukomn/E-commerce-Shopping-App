package cn.walmart.app.wemorder.order.platform.bean;

import java.util.List;

//老接口bean
/**
 * 优惠券
 */
public class DiscountCouponVO {

    private String shop_id;
    private String name;
    private List<DiscountVO> list;

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<DiscountVO> getList() {
        return list;
    }

    public void setList(List<DiscountVO> list) {
        this.list = list;
    }

}
