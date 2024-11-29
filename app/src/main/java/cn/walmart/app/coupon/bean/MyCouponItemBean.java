package cn.walmart.app.coupon.bean;

import java.util.List;

public class MyCouponItemBean {


    private String code;
    private String message;
    private List<DataDTO> data;
    private int total;
    private int totalPages;
    private boolean success;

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

    public List<DataDTO> getData() {
        return data;
    }

    public void setData(List<DataDTO> data) {
        this.data = data;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataDTO {
        private String id;
        private String title;
        private Object descZh;
        private long hermesId;
        private String couponId;
        private int isInterestCard;//是否省钱卡：0否，1是
        private int couponScope;
        private int couponType;
        private int useLimit;
        private int subType;
        private int type;
        private int faceValue;
        private String startTime;
        private String endTime;
        private Object unusableReasons;
        private String bindTime;
        private int couponUsageStatus;
        private List<Integer> batchReceiveMethodList;
        private int appCanUse;
        private int storeCanUse;
        private Object storeList;
        private Object deliveryTypeList;
        private Object stackingCouponTypeList;




        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Object getDescZh() {
            return descZh;
        }

        public void setDescZh(Object descZh) {
            this.descZh = descZh;
        }

        public long getHermesId() {
            return hermesId;
        }

        public void setHermesId(long hermesId) {
            this.hermesId = hermesId;
        }

        public String getCouponId() {
            return couponId;
        }

        public void setCouponId(String couponId) {
            this.couponId = couponId;
        }

        public int getCouponScope() {
            return couponScope;
        }

        public void setCouponScope(int couponScope) {
            this.couponScope = couponScope;
        }

        public int getCouponType() {
            return couponType;
        }

        public void setCouponType(int couponType) {
            this.couponType = couponType;
        }

        public int getUseLimit() {
            return useLimit;
        }

        public void setUseLimit(int useLimit) {
            this.useLimit = useLimit;
        }

        public int getSubType() {
            return subType;
        }

        public void setSubType(int subType) {
            this.subType = subType;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getFaceValue() {
            return faceValue;
        }

        public void setFaceValue(int faceValue) {
            this.faceValue = faceValue;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public Object getUnusableReasons() {
            return unusableReasons;
        }

        public void setUnusableReasons(Object unusableReasons) {
            this.unusableReasons = unusableReasons;
        }

        public String getBindTime() {
            return bindTime;
        }

        public void setBindTime(String bindTime) {
            this.bindTime = bindTime;
        }

        public int getCouponUsageStatus() {
            return couponUsageStatus;
        }

        public void setCouponUsageStatus(int couponUsageStatus) {
            this.couponUsageStatus = couponUsageStatus;
        }

        public List<Integer> getBatchReceiveMethodList() {
            return batchReceiveMethodList;
        }

        public void setBatchReceiveMethodList(List<Integer> batchReceiveMethodList) {
            this.batchReceiveMethodList = batchReceiveMethodList;
        }

        public int getAppCanUse() {
            return appCanUse;
        }

        public void setAppCanUse(int appCanUse) {
            this.appCanUse = appCanUse;
        }

        public int getStoreCanUse() {
            return storeCanUse;
        }

        public void setStoreCanUse(int storeCanUse) {
            this.storeCanUse = storeCanUse;
        }

        public Object getStoreList() {
            return storeList;
        }

        public void setStoreList(Object storeList) {
            this.storeList = storeList;
        }

        public Object getDeliveryTypeList() {
            return deliveryTypeList;
        }

        public void setDeliveryTypeList(Object deliveryTypeList) {
            this.deliveryTypeList = deliveryTypeList;
        }

        public Object getStackingCouponTypeList() {
            return stackingCouponTypeList;
        }

        public void setStackingCouponTypeList(Object stackingCouponTypeList) {
            this.stackingCouponTypeList = stackingCouponTypeList;
        }

        public int getIsInterestCard() {
            return isInterestCard;
        }

        public void setIsInterestCard(int isInterestCard) {
            this.isInterestCard = isInterestCard;
        }
    }
}
