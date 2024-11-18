package com.yijiago.ecstore.platform.home.bean;

public class KillInfoBean {

    private String endHour;
    private long endTime;
    private long promotionId;
    private String startHour;
    private long startTime;
    private int status;
    private long sysTime;
    public void setEndHour(String endHour) {
        this.endHour = endHour;
    }
    public String getEndHour() {
        return endHour;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    public long getEndTime() {
        return endTime;
    }

    public void setPromotionId(long promotionId) {
        this.promotionId = promotionId;
    }
    public long getPromotionId() {
        return promotionId;
    }

    public void setStartHour(String startHour) {
        this.startHour = startHour;
    }
    public String getStartHour() {
        return startHour;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    public long getStartTime() {
        return startTime;
    }

    public void setStatus(int status) {
        this.status = status;
    }
    public int getStatus() {
        return status;
    }

    public void setSysTime(long sysTime) {
        this.sysTime = sysTime;
    }
    public long getSysTime() {
        return sysTime;
    }

}
