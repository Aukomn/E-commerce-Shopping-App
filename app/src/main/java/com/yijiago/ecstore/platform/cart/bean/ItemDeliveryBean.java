package com.yijiago.ecstore.platform.cart.bean;

public class ItemDeliveryBean {
    private long storeMpId;
    private int num;
    private int deliveryType;
    public ItemDeliveryBean(){}
    public ItemDeliveryBean(long storeMpId, int num, int deliveryType) {
        this.storeMpId = storeMpId;
        this.num = num;
        this.deliveryType = deliveryType;
    }
}
