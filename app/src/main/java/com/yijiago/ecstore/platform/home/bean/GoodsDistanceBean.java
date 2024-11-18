package com.yijiago.ecstore.platform.home.bean;

public class GoodsDistanceBean {

    private long distance;
    private long mpId;
    private String storeCode;
    private String storeId;
    private String storeLatitude;
    private String storeLongitude;
    public void setDistance(long distance) {
        this.distance = distance;
    }
    public long getDistance() {
        return distance;
    }

    public void setMpId(long mpId) {
        this.mpId = mpId;
    }
    public long getMpId() {
        return mpId;
    }

    public void setStoreCode(String storeCode) {
        this.storeCode = storeCode;
    }
    public String getStoreCode() {
        return storeCode;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }
    public String getStoreId() {
        return storeId;
    }

    public void setStoreLatitude(String storeLatitude) {
        this.storeLatitude = storeLatitude;
    }
    public String getStoreLatitude() {
        return storeLatitude;
    }

    public void setStoreLongitude(String storeLongitude) {
        this.storeLongitude = storeLongitude;
    }
    public String getStoreLongitude() {
        return storeLongitude;
    }

}
