package cn.walmart.app.platform.cart.bean;

public class ItemDeliveryBean {
    private long storeMpId;
    private int num;
    private int deliveryType;


    public long getStoreMpId() {
        return storeMpId;
    }

    public void setStoreMpId(long storeMpId) {
        this.storeMpId = storeMpId;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public int getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }

    @Override
    public String toString() {
        return "ItemDeliveryBean{" +
                "storeMpId=" + storeMpId +
                ", num=" + num +
                ", deliveryType=" + deliveryType +
                '}';
    }
}
