package cn.walmart.app.wemorder.order.platform.bean;

/**
 * 配送信息
 */
public class ShippingVO {

    private String shipping_type;
    private String shipping_name;

    public String getShipping_type() {
        return shipping_type;
    }

    public void setShipping_type(String shipping_type) {
        this.shipping_type = shipping_type;
    }

    public String getShipping_name() {
        return shipping_name;
    }

    public void setShipping_name(String shipping_name) {
        this.shipping_name = shipping_name;
    }
}