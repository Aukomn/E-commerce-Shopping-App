package com.yijiago.ecstore.platform.home.bean;

public class StoreIdTypeBean {

    private int deliveryType;
    private long storeId;
    private double storeDistance;

    public void setStoreDistance(double storeDistance) {
        this.storeDistance = storeDistance;
    }
    public double getStoreDistance() {
        return storeDistance;
    }
    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }
    public int getDeliveryType() {
        return deliveryType;
    }

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }
    public long getStoreId() {
        return storeId;
    }

}
