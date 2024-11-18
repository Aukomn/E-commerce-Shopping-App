package com.yijiago.ecstore.platform.home.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.List;

public class CmsGroupBean {

    private List<ListObj> listObj;
    private List<String> navCategoryList;
    private int pageNow;
    private int total;
    private int totalPage;
    public void setListObj(List<ListObj> listObj) {
        this.listObj = listObj;
    }
    public List<ListObj> getListObj() {
        return listObj;
    }

    public void setNavCategoryList(List<String> navCategoryList) {
        this.navCategoryList = navCategoryList;
    }
    public List<String> getNavCategoryList() {
        return navCategoryList;
    }

    public void setPageNow(int pageNow) {
        this.pageNow = pageNow;
    }
    public int getPageNow() {
        return pageNow;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }
    public int getTotalPage() {
        return totalPage;
    }

    public static class ListObj {

        private int activityType;
        private String applyEndTime;
        private String applyStartTime;
        private String applyStatus;
        private String applyStatusStr;
        private String channelCodes;
        private String channelCodesStr;
        private String descZh;
        private String descZn;
        private long endDeliveryOrPickUpTime;
        private long endTime;
        private boolean exist;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String extInfo;
        private int groupType;
        private String groupTypeStr;
        private long hermesId;
        private String id;
        private String isAvailable;
        private String label;
        private int orderDistribution;
        private List<PartProducts> partProducts;
        private String remark;
        private String selectionType;
        private int selfStationType;
        private String sortValue;
        private long startDeliveryOrPickUpTime;
        private long startTime;
        private int status;
        private String statusStr;
        private String subTitle;
        private long sysTime;
        private String title;
        private String titleImg;
        private int type;
        public void setActivityType(int activityType) {
            this.activityType = activityType;
        }
        public int getActivityType() {
            return activityType;
        }

        public void setApplyEndTime(String applyEndTime) {
            this.applyEndTime = applyEndTime;
        }
        public String getApplyEndTime() {
            return applyEndTime;
        }

        public void setApplyStartTime(String applyStartTime) {
            this.applyStartTime = applyStartTime;
        }
        public String getApplyStartTime() {
            return applyStartTime;
        }

        public void setApplyStatus(String applyStatus) {
            this.applyStatus = applyStatus;
        }
        public String getApplyStatus() {
            return applyStatus;
        }

        public void setApplyStatusStr(String applyStatusStr) {
            this.applyStatusStr = applyStatusStr;
        }
        public String getApplyStatusStr() {
            return applyStatusStr;
        }

        public void setChannelCodes(String channelCodes) {
            this.channelCodes = channelCodes;
        }
        public String getChannelCodes() {
            return channelCodes;
        }

        public void setChannelCodesStr(String channelCodesStr) {
            this.channelCodesStr = channelCodesStr;
        }
        public String getChannelCodesStr() {
            return channelCodesStr;
        }

        public void setDescZh(String descZh) {
            this.descZh = descZh;
        }
        public String getDescZh() {
            return descZh;
        }

        public void setDescZn(String descZn) {
            this.descZn = descZn;
        }
        public String getDescZn() {
            return descZn;
        }

        public void setEndDeliveryOrPickUpTime(long endDeliveryOrPickUpTime) {
            this.endDeliveryOrPickUpTime = endDeliveryOrPickUpTime;
        }
        public long getEndDeliveryOrPickUpTime() {
            return endDeliveryOrPickUpTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setExist(boolean exist) {
            this.exist = exist;
        }
        public boolean getExist() {
            return exist;
        }

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }
        public String getExtField1() {
            return extField1;
        }

        public void setExtField2(String extField2) {
            this.extField2 = extField2;
        }
        public String getExtField2() {
            return extField2;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }
        public String getExtField3() {
            return extField3;
        }

        public void setExtField4(String extField4) {
            this.extField4 = extField4;
        }
        public String getExtField4() {
            return extField4;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }
        public String getExtField5() {
            return extField5;
        }

        public void setExtInfo(String extInfo) {
            this.extInfo = extInfo;
        }
        public String getExtInfo() {
            return extInfo;
        }

        public void setGroupType(int groupType) {
            this.groupType = groupType;
        }
        public int getGroupType() {
            return groupType;
        }

        public void setGroupTypeStr(String groupTypeStr) {
            this.groupTypeStr = groupTypeStr;
        }
        public String getGroupTypeStr() {
            return groupTypeStr;
        }

        public void setHermesId(long hermesId) {
            this.hermesId = hermesId;
        }
        public long getHermesId() {
            return hermesId;
        }

        public void setId(String id) {
            this.id = id;
        }
        public String getId() {
            return id;
        }

        public void setIsAvailable(String isAvailable) {
            this.isAvailable = isAvailable;
        }
        public String getIsAvailable() {
            return isAvailable;
        }

        public void setLabel(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }

        public void setOrderDistribution(int orderDistribution) {
            this.orderDistribution = orderDistribution;
        }
        public int getOrderDistribution() {
            return orderDistribution;
        }

        public void setPartProducts(List<PartProducts> partProducts) {
            this.partProducts = partProducts;
        }
        public List<PartProducts> getPartProducts() {
            return partProducts;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
        public String getRemark() {
            return remark;
        }

        public void setSelectionType(String selectionType) {
            this.selectionType = selectionType;
        }
        public String getSelectionType() {
            return selectionType;
        }

        public void setSelfStationType(int selfStationType) {
            this.selfStationType = selfStationType;
        }
        public int getSelfStationType() {
            return selfStationType;
        }

        public void setSortValue(String sortValue) {
            this.sortValue = sortValue;
        }
        public String getSortValue() {
            return sortValue;
        }

        public void setStartDeliveryOrPickUpTime(long startDeliveryOrPickUpTime) {
            this.startDeliveryOrPickUpTime = startDeliveryOrPickUpTime;
        }
        public long getStartDeliveryOrPickUpTime() {
            return startDeliveryOrPickUpTime;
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

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }
        public String getStatusStr() {
            return statusStr;
        }

        public void setSubTitle(String subTitle) {
            this.subTitle = subTitle;
        }
        public String getSubTitle() {
            return subTitle;
        }

        public void setSysTime(long sysTime) {
            this.sysTime = sysTime;
        }
        public long getSysTime() {
            return sysTime;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setTitleImg(String titleImg) {
            this.titleImg = titleImg;
        }
        public String getTitleImg() {
            return titleImg;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

    }

    public static class PartProducts {

        private String barCode;
        private String captainCommissionType;
        private double captainCommissionTypeValue;
        private double captainCommission;
        private long categoryId;
        private String categoryName;
        private int extractCommissionType;
        private String extractCommissionTypeValue;
        private long hermesId;
        private double hermesPrice;
        private long merchantId;
        private String merchantLimit;
        private String merchantName;
        private String mpCode;
        private long mpId;
        private String mpName;
        private String platCommissionType;
        private String platCommissionTypeValue;
        private String salePrice;
        private String selledNum;
        private String seriesParentId;
        private String storeLimit;
        private int typeOfProduct;
        private String url;
        private String userLimit;
        public void setBarCode(String barCode) {
            this.barCode = barCode;
        }
        public String getBarCode() {
            return barCode;
        }

        public void setCaptainCommissionType(String captainCommissionType) {
            this.captainCommissionType = captainCommissionType;
        }
        public String getCaptainCommissionType() {
            return captainCommissionType;
        }

        public void setCaptainCommissionTypeValue(double captainCommissionTypeValue) {
            this.captainCommissionTypeValue = captainCommissionTypeValue;
        }
        public double getCaptainCommissionTypeValue() {
            return captainCommissionTypeValue;
        }

        public void setCaptainCommission(double captainCommission) {
            this.captainCommission = captainCommission;
        }
        public double getCaptainCommission() {
            return captainCommission;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }
        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }
        public String getCategoryName() {
            return categoryName;
        }

        public void setExtractCommissionType(int extractCommissionType) {
            this.extractCommissionType = extractCommissionType;
        }
        public int getExtractCommissionType() {
            return extractCommissionType;
        }

        public void setExtractCommissionTypeValue(String extractCommissionTypeValue) {
            this.extractCommissionTypeValue = extractCommissionTypeValue;
        }
        public String getExtractCommissionTypeValue() {
            return extractCommissionTypeValue;
        }

        public void setHermesId(long hermesId) {
            this.hermesId = hermesId;
        }
        public long getHermesId() {
            return hermesId;
        }

        public void setHermesPrice(double hermesPrice) {
            this.hermesPrice = hermesPrice;
        }
        public double getHermesPrice() {
            return hermesPrice;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantLimit(String merchantLimit) {
            this.merchantLimit = merchantLimit;
        }
        public String getMerchantLimit() {
            return merchantLimit;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }
        public String getMerchantName() {
            return merchantName;
        }

        public void setMpCode(String mpCode) {
            this.mpCode = mpCode;
        }
        public String getMpCode() {
            return mpCode;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
        }
        public String getMpName() {
            return mpName;
        }

        public void setPlatCommissionType(String platCommissionType) {
            this.platCommissionType = platCommissionType;
        }
        public String getPlatCommissionType() {
            return platCommissionType;
        }

        public void setPlatCommissionTypeValue(String platCommissionTypeValue) {
            this.platCommissionTypeValue = platCommissionTypeValue;
        }
        public String getPlatCommissionTypeValue() {
            return platCommissionTypeValue;
        }

        public void setSalePrice(String salePrice) {
            this.salePrice = salePrice;
        }
        public String getSalePrice() {
            return salePrice;
        }

        public void setSelledNum(String selledNum) {
            this.selledNum = selledNum;
        }
        public String getSelledNum() {
            return selledNum;
        }

        public void setSeriesParentId(String seriesParentId) {
            this.seriesParentId = seriesParentId;
        }
        public String getSeriesParentId() {
            return seriesParentId;
        }

        public void setStoreLimit(String storeLimit) {
            this.storeLimit = storeLimit;
        }
        public String getStoreLimit() {
            return storeLimit;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }
        public int getTypeOfProduct() {
            return typeOfProduct;
        }

        public void setUrl(String url) {
            this.url = url;
        }
        public String getUrl() {
            return url;
        }

        public void setUserLimit(String userLimit) {
            this.userLimit = userLimit;
        }
        public String getUserLimit() {
            return userLimit;
        }

    }

}
