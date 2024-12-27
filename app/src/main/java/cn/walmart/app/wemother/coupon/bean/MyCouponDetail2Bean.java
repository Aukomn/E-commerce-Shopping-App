package cn.walmart.app.wemother.coupon.bean;

import java.util.List;

public class MyCouponDetail2Bean {

    private String code;
    private String message;
    private DataDTO data;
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

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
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
        private String descZh;
        private long hermesId;
        private String couponId;
        private int couponScope;
        private int couponType;
        private String useLimit;
        private int subType;
        private int type;
        private String faceValue;
        private String startTime;
        private String endTime;
        private List<String> unusableReasons;
        private String bindTime;
        private int couponUsageStatus;
        private List<Integer> batchReceiveMethodList;
        private int appCanUse;
        private int storeCanUse;
        private List<StoreListDTO> storeList;
        private List<String> deliveryTypeList;
        private List<Integer> stackingCouponTypeList;
        private String isInterestCard;  //是否省钱卡：0否，1是
        private String interestCardTag;  //是否省钱卡标签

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

        public String getDescZh() {
            return descZh;
        }

        public void setDescZh(String descZh) {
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

        public String getUseLimit() {
            return useLimit;
        }

        public void setUseLimit(String useLimit) {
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

        public String getFaceValue() {
            return faceValue;
        }

        public void setFaceValue(String faceValue) {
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

        public List<String> getUnusableReasons() {
            return unusableReasons;
        }

        public void setUnusableReasons(List<String> unusableReasons) {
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

        public List<StoreListDTO> getStoreList() {
            return storeList;
        }

        public void setStoreList(List<StoreListDTO> storeList) {
            this.storeList = storeList;
        }

        public List<String> getDeliveryTypeList() {
            return deliveryTypeList;
        }

        public void setDeliveryTypeList(List<String> deliveryTypeList) {
            this.deliveryTypeList = deliveryTypeList;
        }

        public List<Integer> getStackingCouponTypeList() {
            return stackingCouponTypeList;
        }

        public void setStackingCouponTypeList(List<Integer> stackingCouponTypeList) {
            this.stackingCouponTypeList = stackingCouponTypeList;
        }

        public String getIsInterestCard() {
            return isInterestCard;
        }

        public void setIsInterestCard(String isInterestCard) {
            this.isInterestCard = isInterestCard;
        }

        public String getInterestCardTag() {
            return interestCardTag;
        }

        public void setInterestCardTag(String interestCardTag) {
            this.interestCardTag = interestCardTag;
        }

        public static class StoreListDTO {
            private String address;
            private String storeNbr;
            private String name;

            public String getAddress() {
                return address;
            }

            public void setAddress(String address) {
                this.address = address;
            }

            public String getStoreNbr() {
                return storeNbr;
            }

            public void setStoreNbr(String storeNbr) {
                this.storeNbr = storeNbr;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }
        }
    }
}
