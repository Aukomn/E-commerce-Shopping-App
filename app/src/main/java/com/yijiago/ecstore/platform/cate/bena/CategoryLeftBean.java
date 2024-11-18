package com.yijiago.ecstore.platform.cate.bena;

import java.util.List;

public class CategoryLeftBean {

    private List<Data> data;

    private String code;
    private String message;
    private String trace;
    private String errorMessage;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }

    public List<Data> getData() {
        return data;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public String getTrace() {
        return trace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static class Data {

        private List<Data> rightGridListData; // 自定义参数 : 二级标题底部_三级商品集合

        private int level;                  // (猜的)等级 3顶部标题 4底部内容集合
        private int isLeaves;               // (猜的)是否折叠 2折叠 1不折叠

        private String pictureUrl;          // 展示图片
        private String name;                // 展示文案

        private int currentPage;
        private int itemsPerPage;
        private long id;
        private String isAvailable;
        private String createUsername;
        private String createTime;
        private String updateUsername;
        private String updateTime;
        private String companyId;
        private String authStoreIds;
        private String authMerchantIds;
        private String bucklePoint;
        private String categoryCode;
        private String code;
        private String description;
        private String fullIdPath;
        private String fullNamePath;
        private String fullNamePathLan2;
        private String isHighlight;
        private int isVisible;
        private int listSort;
        private String merchantId;
        private String nameLan2;
        private long parentId;
        private String taxRate;
        private String thirdCode;
        private int type;
        private long firstCategoryId;
        private int refId;
        private String storeId;
        private int enableAddAtt;
        private String highPrice;
        private String lowPrice;
        private int startItem;

        private boolean isActive;

        public List<Data> getRightGridListData() {
            return rightGridListData;
        }

        public void setRightGridListData(List<Data> rightGridListData) {
            this.rightGridListData = rightGridListData;
        }

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }


        public void setCurrentPage(int currentPage) {
            this.currentPage = currentPage;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public void setItemsPerPage(int itemsPerPage) {
            this.itemsPerPage = itemsPerPage;
        }

        public int getItemsPerPage() {
            return itemsPerPage;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setIsAvailable(String isAvailable) {
            this.isAvailable = isAvailable;
        }

        public String getIsAvailable() {
            return isAvailable;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }

        public String getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }

        public String getCompanyId() {
            return companyId;
        }

        public void setAuthStoreIds(String authStoreIds) {
            this.authStoreIds = authStoreIds;
        }

        public String getAuthStoreIds() {
            return authStoreIds;
        }

        public void setAuthMerchantIds(String authMerchantIds) {
            this.authMerchantIds = authMerchantIds;
        }

        public String getAuthMerchantIds() {
            return authMerchantIds;
        }

        public void setBucklePoint(String bucklePoint) {
            this.bucklePoint = bucklePoint;
        }

        public String getBucklePoint() {
            return bucklePoint;
        }

        public void setCategoryCode(String categoryCode) {
            this.categoryCode = categoryCode;
        }

        public String getCategoryCode() {
            return categoryCode;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public void setFullIdPath(String fullIdPath) {
            this.fullIdPath = fullIdPath;
        }

        public String getFullIdPath() {
            return fullIdPath;
        }

        public void setFullNamePath(String fullNamePath) {
            this.fullNamePath = fullNamePath;
        }

        public String getFullNamePath() {
            return fullNamePath;
        }

        public void setFullNamePathLan2(String fullNamePathLan2) {
            this.fullNamePathLan2 = fullNamePathLan2;
        }

        public String getFullNamePathLan2() {
            return fullNamePathLan2;
        }

        public void setIsHighlight(String isHighlight) {
            this.isHighlight = isHighlight;
        }

        public String getIsHighlight() {
            return isHighlight;
        }

        public void setIsLeaves(int isLeaves) {
            this.isLeaves = isLeaves;
        }

        public int getIsLeaves() {
            return isLeaves;
        }

        public void setIsVisible(int isVisible) {
            this.isVisible = isVisible;
        }

        public int getIsVisible() {
            return isVisible;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public int getLevel() {
            return level;
        }

        public void setListSort(int listSort) {
            this.listSort = listSort;
        }

        public int getListSort() {
            return listSort;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setNameLan2(String nameLan2) {
            this.nameLan2 = nameLan2;
        }

        public String getNameLan2() {
            return nameLan2;
        }

        public void setParentId(long parentId) {
            this.parentId = parentId;
        }

        public long getParentId() {
            return parentId;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setTaxRate(String taxRate) {
            this.taxRate = taxRate;
        }

        public String getTaxRate() {
            return taxRate;
        }

        public void setThirdCode(String thirdCode) {
            this.thirdCode = thirdCode;
        }

        public String getThirdCode() {
            return thirdCode;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

        public void setFirstCategoryId(long firstCategoryId) {
            this.firstCategoryId = firstCategoryId;
        }

        public long getFirstCategoryId() {
            return firstCategoryId;
        }

        public void setRefId(int refId) {
            this.refId = refId;
        }

        public int getRefId() {
            return refId;
        }

        public void setStoreId(String storeId) {
            this.storeId = storeId;
        }

        public String getStoreId() {
            return storeId;
        }

        public void setEnableAddAtt(int enableAddAtt) {
            this.enableAddAtt = enableAddAtt;
        }

        public int getEnableAddAtt() {
            return enableAddAtt;
        }

        public void setHighPrice(String highPrice) {
            this.highPrice = highPrice;
        }

        public String getHighPrice() {
            return highPrice;
        }

        public void setLowPrice(String lowPrice) {
            this.lowPrice = lowPrice;
        }

        public String getLowPrice() {
            return lowPrice;
        }

        public void setStartItem(int startItem) {
            this.startItem = startItem;
        }

        public int getStartItem() {
            return startItem;
        }

    }

}