/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

public class FillLogisticsBean {

    private long id;
    private String createUserid;
    private String createTime;
    private String updateUserid;
    private String updateTime;
    private String createUsername;
    private String updateUsername;
    private long companyId;
    private int isDeleted;
    private long merchantId;
    private int type;
    private String deliveryCompanyId;
    private String deliveryCompanyName;
    private int isAvailable;
    private String phone;
    private String versionNo;
    private String createUsermac;
    private String updateUsermac;
    private String clientVersionno;
    public void setId(long id) {
        this.id = id;
    }
    public long getId() {
        return id;
    }

    public void setCreateUserid(String createUserid) {
        this.createUserid = createUserid;
    }
    public String getCreateUserid() {
        return createUserid;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
    public String getCreateTime() {
        return createTime;
    }

    public void setUpdateUserid(String updateUserid) {
        this.updateUserid = updateUserid;
    }
    public String getUpdateUserid() {
        return updateUserid;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }
    public String getUpdateTime() {
        return updateTime;
    }

    public void setCreateUsername(String createUsername) {
        this.createUsername = createUsername;
    }
    public String getCreateUsername() {
        return createUsername;
    }

    public void setUpdateUsername(String updateUsername) {
        this.updateUsername = updateUsername;
    }
    public String getUpdateUsername() {
        return updateUsername;
    }

    public void setCompanyId(long companyId) {
        this.companyId = companyId;
    }
    public long getCompanyId() {
        return companyId;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }
    public int getIsDeleted() {
        return isDeleted;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }
    public long getMerchantId() {
        return merchantId;
    }

    public void setType(int type) {
        this.type = type;
    }
    public int getType() {
        return type;
    }

    public void setDeliveryCompanyId(String deliveryCompanyId) {
        this.deliveryCompanyId = deliveryCompanyId;
    }
    public String getDeliveryCompanyId() {
        return deliveryCompanyId;
    }

    public void setDeliveryCompanyName(String deliveryCompanyName) {
        this.deliveryCompanyName = deliveryCompanyName;
    }
    public String getDeliveryCompanyName() {
        return deliveryCompanyName;
    }

    public void setIsAvailable(int isAvailable) {
        this.isAvailable = isAvailable;
    }
    public int getIsAvailable() {
        return isAvailable;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getPhone() {
        return phone;
    }

    public void setVersionNo(String versionNo) {
        this.versionNo = versionNo;
    }
    public String getVersionNo() {
        return versionNo;
    }

    public void setCreateUsermac(String createUsermac) {
        this.createUsermac = createUsermac;
    }
    public String getCreateUsermac() {
        return createUsermac;
    }

    public void setUpdateUsermac(String updateUsermac) {
        this.updateUsermac = updateUsermac;
    }
    public String getUpdateUsermac() {
        return updateUsermac;
    }

    public void setClientVersionno(String clientVersionno) {
        this.clientVersionno = clientVersionno;
    }
    public String getClientVersionno() {
        return clientVersionno;
    }

}