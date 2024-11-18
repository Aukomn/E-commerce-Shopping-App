package com.yijiago.ecstore.platform.home.bean;

public class ActivityCodeBean {

    private int id;
    private String url;
    private String activityCode;
    private int status;
    private int isDeleted;
    private String activityRemark;
    private long createTime;
    private String updateTime;
    public void setId(int id) {
        this.id = id;
    }
    public int getId() {
        return id;
    }

    public void setUrl(String url) {
        this.url = url;
    }
    public String getUrl() {
        return url;
    }

    public void setActivityCode(String activityCode) {
        this.activityCode = activityCode;
    }
    public String getActivityCode() {
        return activityCode;
    }

    public void setStatus(int status) {
        this.status = status;
    }
    public int getStatus() {
        return status;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }
    public int getIsDeleted() {
        return isDeleted;
    }

    public void setActivityRemark(String activityRemark) {
        this.activityRemark = activityRemark;
    }
    public String getActivityRemark() {
        return activityRemark;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    public long getCreateTime() {
        return createTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }
    public String getUpdateTime() {
        return updateTime;
    }

}
