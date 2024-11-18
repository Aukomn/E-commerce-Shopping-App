package com.yijiago.ecstore.order.myorder.bean;

import com.yijiago.ecstore.pay.bean.OrderVO;

import java.util.List;


public class SoVerificationCodeBean {

    private long id;
    private String createUserid;
    private String createTime;
    private String updateUserid;
    private String updateTime;
    private String createUsername;
    private String updateUsername;
    private long companyId;
    private int isDeleted;
    private String verificationCode;
    private String businessType;
    private String orderCode;
    private String packageCode;
    private long businessId;
    private String productItemNum;
    private int canVerifyNum;
    private String verifiedNum;
    private int refundingNum;
    private int refundedNum;
    private String expiryTime;
    private int isAvailable;
    private String productName;
    private String productPicPath;
    private String selfPositionName;
    private String detailAddress;

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public String getSelfPositionName() {
        return selfPositionName;
    }

    public void setSelfPositionName(String selfPositionName) {
        this.selfPositionName = selfPositionName;
    }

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

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
    public String getVerificationCode() {
        return verificationCode;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }
    public String getBusinessType() {
        return businessType;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    public String getOrderCode() {
        return orderCode;
    }

    public void setPackageCode(String packageCode) {
        this.packageCode = packageCode;
    }
    public String getPackageCode() {
        return packageCode;
    }

    public void setBusinessId(long businessId) {
        this.businessId = businessId;
    }
    public long getBusinessId() {
        return businessId;
    }

    public void setProductItemNum(String productItemNum) {
        this.productItemNum = productItemNum;
    }
    public String getProductItemNum() {
        return productItemNum;
    }

    public void setCanVerifyNum(int canVerifyNum) {
        this.canVerifyNum = canVerifyNum;
    }
    public int getCanVerifyNum() {
        return canVerifyNum;
    }

    public void setVerifiedNum(String verifiedNum) {
        this.verifiedNum = verifiedNum;
    }
    public String getVerifiedNum() {
        return verifiedNum;
    }

    public void setRefundingNum(int refundingNum) {
        this.refundingNum = refundingNum;
    }
    public int getRefundingNum() {
        return refundingNum;
    }

    public void setRefundedNum(int refundedNum) {
        this.refundedNum = refundedNum;
    }
    public int getRefundedNum() {
        return refundedNum;
    }

    public void setExpiryTime(String expiryTime) {
        this.expiryTime = expiryTime;
    }
    public String getExpiryTime() {
        return expiryTime;
    }

    public void setIsAvailable(int isAvailable) {
        this.isAvailable = isAvailable;
    }
    public int getIsAvailable() {
        return isAvailable;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
    public String getProductName() {
        return productName;
    }

    public void setProductPicPath(String productPicPath) {
        this.productPicPath = productPicPath;
    }
    public String getProductPicPath() {
        return productPicPath;
    }

}
