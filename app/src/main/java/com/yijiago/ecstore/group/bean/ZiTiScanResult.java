package com.yijiago.ecstore.group.bean;

import java.util.List;

/**
 * 版权所有：农银金科
 * 系统名称：HBST
 * 创建时间：2021/8/25
 * 作者：张海清
 */
public class ZiTiScanResult {
    /**
     * code : 0
     * message : 成功
     * data : [{"id":2108220000021840,"createUserid":null,"createTime":"2021-08-22 11:41:01","updateUserid":null,"updateTime":null,"createUsername":null,"updateUsername":null,"companyId":2100001,"isDeleted":0,"verificationCode":"919464593036820100","businessType":"1","orderCode":"210822290742997037","packageCode":null,"businessId":2108220000021707,"productItemNum":1,"canVerifyNum":1,"verifiedNum":0,"refundingNum":0,"refundedNum":0,"expiryTime":null,"isAvailable":1,"productName":null,"soItemId":null,"productPicPath":null},{"id":2108060000012333,"createUserid":null,"createTime":"2021-08-06 11:18:01","updateUserid":null,"updateTime":null,"createUsername":null,"updateUsername":null,"companyId":2100001,"isDeleted":0,"verificationCode":"940449195904477060","businessType":"1","orderCode":"210806307800536046","packageCode":null,"businessId":2108060000012142,"productItemNum":1,"canVerifyNum":1,"verifiedNum":0,"refundingNum":0,"refundedNum":0,"expiryTime":null,"isAvailable":1,"productName":null,"soItemId":null,"productPicPath":null}]
     * success : true
     */

    private String code;
    private String message;
    private boolean success;
    private List<DataBean> data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<DataBean> getData() {
        return data;
    }

    public void setData(List<DataBean> data) {
        this.data = data;
    }

    public static class DataBean {
        /**
         * id : 2108220000021840
         * createUserid : null
         * createTime : 2021-08-22 11:41:01
         * updateUserid : null
         * updateTime : null
         * createUsername : null
         * updateUsername : null
         * companyId : 2100001
         * isDeleted : 0
         * verificationCode : 919464593036820100
         * businessType : 1
         * orderCode : 210822290742997037
         * packageCode : null
         * businessId : 2108220000021707
         * productItemNum : 1
         * canVerifyNum : 1
         * verifiedNum : 0
         * refundingNum : 0
         * refundedNum : 0
         * expiryTime : null
         * isAvailable : 1
         * productName : null
         * soItemId : null
         * productPicPath : null
         */

        private long id;
        private Object createUserid;
        private String createTime;
        private Object updateUserid;
        private Object updateTime;
        private Object createUsername;
        private Object updateUsername;
        private int companyId;
        private int isDeleted;
        private String verificationCode;
        private String businessType;
        private String orderCode;
        private Object packageCode;
        private long businessId;
        private int productItemNum;
        private int canVerifyNum;
        private int verifiedNum;
        private int refundingNum;
        private int refundedNum;
        private Object expiryTime;
        private int isAvailable;
        private Object productName;
        private Object soItemId;
        private Object productPicPath;
        private String mobile;
        private int pickupOrderNum;

        public int getPickupOrderNum() {
            return pickupOrderNum;
        }

        public void setPickupOrderNum(int pickupOrderNum) {
            this.pickupOrderNum = pickupOrderNum;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public Object getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(Object createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public Object getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUserid(Object updateUserid) {
            this.updateUserid = updateUserid;
        }

        public Object getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Object updateTime) {
            this.updateTime = updateTime;
        }

        public Object getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(Object createUsername) {
            this.createUsername = createUsername;
        }

        public Object getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateUsername(Object updateUsername) {
            this.updateUsername = updateUsername;
        }

        public int getCompanyId() {
            return companyId;
        }

        public void setCompanyId(int companyId) {
            this.companyId = companyId;
        }

        public int getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }

        public String getVerificationCode() {
            return verificationCode;
        }

        public void setVerificationCode(String verificationCode) {
            this.verificationCode = verificationCode;
        }

        public String getBusinessType() {
            return businessType;
        }

        public void setBusinessType(String businessType) {
            this.businessType = businessType;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public Object getPackageCode() {
            return packageCode;
        }

        public void setPackageCode(Object packageCode) {
            this.packageCode = packageCode;
        }

        public long getBusinessId() {
            return businessId;
        }

        public void setBusinessId(long businessId) {
            this.businessId = businessId;
        }

        public int getProductItemNum() {
            return productItemNum;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }

        public int getCanVerifyNum() {
            return canVerifyNum;
        }

        public void setCanVerifyNum(int canVerifyNum) {
            this.canVerifyNum = canVerifyNum;
        }

        public int getVerifiedNum() {
            return verifiedNum;
        }

        public void setVerifiedNum(int verifiedNum) {
            this.verifiedNum = verifiedNum;
        }

        public int getRefundingNum() {
            return refundingNum;
        }

        public void setRefundingNum(int refundingNum) {
            this.refundingNum = refundingNum;
        }

        public int getRefundedNum() {
            return refundedNum;
        }

        public void setRefundedNum(int refundedNum) {
            this.refundedNum = refundedNum;
        }

        public Object getExpiryTime() {
            return expiryTime;
        }

        public void setExpiryTime(Object expiryTime) {
            this.expiryTime = expiryTime;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public Object getProductName() {
            return productName;
        }

        public void setProductName(Object productName) {
            this.productName = productName;
        }

        public Object getSoItemId() {
            return soItemId;
        }

        public void setSoItemId(Object soItemId) {
            this.soItemId = soItemId;
        }

        public Object getProductPicPath() {
            return productPicPath;
        }

        public void setProductPicPath(Object productPicPath) {
            this.productPicPath = productPicPath;
        }
    }
}
