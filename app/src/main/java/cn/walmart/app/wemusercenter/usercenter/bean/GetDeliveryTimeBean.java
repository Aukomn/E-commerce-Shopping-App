package cn.walmart.app.wemusercenter.usercenter.bean;

/**
 * 预计送达时间
 */
public class GetDeliveryTimeBean {
    private String deliveryday;//0：当天 1：明天 2：后天
    private int deliveryType;//0：当天 1：明天 2：后天
    private String deliveryStartTime;
    private String deliveryEndTime;

    public String getDeliveryday() {
        return deliveryday;
    }

    public void setDeliveryday(String deliveryday) {
        this.deliveryday = deliveryday;
    }

    public String getDeliveryStartTime() {
        return deliveryStartTime;
    }

    public void setDeliveryStartTime(String deliveryStartTime) {
        this.deliveryStartTime = deliveryStartTime;
    }

    public String getDeliveryEndTime() {
        return deliveryEndTime;
    }

    public void setDeliveryEndTime(String deliveryEndTime) {
        this.deliveryEndTime = deliveryEndTime;
    }

    public int getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }
}
