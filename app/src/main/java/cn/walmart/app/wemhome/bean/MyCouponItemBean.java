package cn.walmart.app.wemhome.bean;

import java.util.List;

public class MyCouponItemBean {


    private String code;
    private String message;
    private List<DataDTO> data;
    private int total;
    private int totalPages;
    private int nextpage;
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

    public int getNextpage() {
        return nextpage;
    }

    public void setNextpage(int nextpage) {
        this.nextpage = nextpage;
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
        private int isInterestCard;//是否省钱卡：0否，1是

        private String interestCardTag;//是否省钱卡标签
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
        private List<StoreListBean> storeList;
        private List<DeliveryTypeListBean> deliveryTypeList;
        private int[] stackingCouponTypeList;



        public String getInterestCardTag() {
            return interestCardTag;
        }

        public void setInterestCardTag(String interestCardTag) {
            this.interestCardTag = interestCardTag;
        }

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

        public List<StoreListBean> getStoreList() {
            return storeList;
        }

        public void setStoreList(List<StoreListBean> storeList) {
            this.storeList = storeList;
        }

        public List<DeliveryTypeListBean> getDeliveryTypeList() {
            return deliveryTypeList;
        }

        public void setDeliveryTypeList(List<DeliveryTypeListBean> deliveryTypeList) {
            this.deliveryTypeList = deliveryTypeList;
        }

        public int[] getStackingCouponTypeList() {
            return stackingCouponTypeList;
        }

        public void setStackingCouponTypeList(int[] stackingCouponTypeList) {
            this.stackingCouponTypeList = stackingCouponTypeList;
        }

        public int getIsInterestCard() {
            return isInterestCard;
        }

        public void setIsInterestCard(int isInterestCard) {
            this.isInterestCard = isInterestCard;
        }

        public static class StoreListBean {
            private String address;
            private String name;
            private String storeNbr;


            public String getAddress() {
                return address;
            }

            public void setAddress(String address) {
                this.address = address;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getStoreNbr() {
                return storeNbr;
            }

            public void setStoreNbr(String storeNbr) {
                this.storeNbr = storeNbr;
            }
        }

        public static class DeliveryTypeListBean {
            private String descZh;
            private String endTime;
            private int faceValue;
            private String hermesId;
            private String id;

            public String getDescZh() {
                return descZh;
            }

            public void setDescZh(String descZh) {
                this.descZh = descZh;
            }

            public String getEndTime() {
                return endTime;
            }

            public void setEndTime(String endTime) {
                this.endTime = endTime;
            }

            public int getFaceValue() {
                return faceValue;
            }

            public void setFaceValue(int faceValue) {
                this.faceValue = faceValue;
            }

            public String getHermesId() {
                return hermesId;
            }

            public void setHermesId(String hermesId) {
                this.hermesId = hermesId;
            }

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }
        }
    }
}
