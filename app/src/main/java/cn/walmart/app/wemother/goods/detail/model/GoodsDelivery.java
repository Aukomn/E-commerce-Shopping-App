package cn.walmart.app.wemother.goods.detail.model;

import android.text.TextUtils;

public class GoodsDelivery {

    private String deliveryEndTime;
    private String positioner;
    private Integer deliveryType;
    private Integer deliveryday;
    private String deliveryStartTime;
    private Long storeId;

    private String cutOffTime;

    public void setDeliveryEndTime(String deliveryEndTime) {
        this.deliveryEndTime = deliveryEndTime;
    }

    public String getDeliveryEndTime() {
        return TextUtils.isEmpty(deliveryEndTime)?"":deliveryEndTime;

    }

    public void setPositioner(String positioner) {
        this.positioner = positioner;
    }

    public String getPositioner() {
        return positioner;
    }

    public void setDeliveryType(Integer deliveryType) {
        this.deliveryType = deliveryType;
    }

    public Integer getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryday(Integer deliveryday) {
        this.deliveryday = deliveryday;
    }

    public Integer getDeliveryday() {
        return deliveryday;
    }

    public void setDeliveryStartTime(String deliveryStartTime) {
        this.deliveryStartTime = deliveryStartTime;
    }

    public String getDeliveryStartTime() {

        return TextUtils.isEmpty(deliveryStartTime)?"":deliveryStartTime;
    }

    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    public Long getStoreId() {
        return storeId;
    }

    public String getCutOffTime() {
        return cutOffTime;
    }

    public void setCutOffTime(String cutOffTime) {
        this.cutOffTime = cutOffTime;
    }
}
