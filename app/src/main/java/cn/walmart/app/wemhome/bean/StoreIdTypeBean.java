package cn.walmart.app.wemhome.bean;

public class StoreIdTypeBean {
    /** 配送方式:1极速达、2准时达、3全城配、4全球购 */
    private int deliveryType;
    /** 门店 */
    private long storeId;
    /** 距离 */
    private double storeDistance;
    private long storeCoverageId;

    private int walmartCode;


    public long getStoreCoverageId() {
        return storeCoverageId;
    }

    public void setStoreCoverageId(long storeCoverageId) {
        this.storeCoverageId = storeCoverageId;
    }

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

    public int getWalmartCode() {
        return walmartCode;
    }

    public void setWalmartCode(int walmartCode) {
        this.walmartCode = walmartCode;
    }
}
