package cn.walmart.app.platform.usercenter.bean;

import java.util.List;

public class UserCenterTuiJianBean {

    private List<?> distributionModes;
    private List<?> navCategoryTreeResult;
    private List<?> salesAttributeResult;
    private boolean hasMore;
    private List<?> productAttributeResultList;
    private int totalCount;
    private String sequenceId;
    private List<?> brandResult;
    private int costTime;
    private List<ProductListDTO> productList;
    private List<?> hotwordsRecommended;

    public List<?> getDistributionModes() {
        return distributionModes;
    }

    public void setDistributionModes(List<?> distributionModes) {
        this.distributionModes = distributionModes;
    }

    public List<?> getNavCategoryTreeResult() {
        return navCategoryTreeResult;
    }

    public void setNavCategoryTreeResult(List<?> navCategoryTreeResult) {
        this.navCategoryTreeResult = navCategoryTreeResult;
    }

    public List<?> getSalesAttributeResult() {
        return salesAttributeResult;
    }

    public void setSalesAttributeResult(List<?> salesAttributeResult) {
        this.salesAttributeResult = salesAttributeResult;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public List<?> getProductAttributeResultList() {
        return productAttributeResultList;
    }

    public void setProductAttributeResultList(List<?> productAttributeResultList) {
        this.productAttributeResultList = productAttributeResultList;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public String getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(String sequenceId) {
        this.sequenceId = sequenceId;
    }

    public List<?> getBrandResult() {
        return brandResult;
    }

    public void setBrandResult(List<?> brandResult) {
        this.brandResult = brandResult;
    }

    public int getCostTime() {
        return costTime;
    }

    public void setCostTime(int costTime) {
        this.costTime = costTime;
    }

    public List<ProductListDTO> getProductList() {
        return productList;
    }

    public void setProductList(List<ProductListDTO> productList) {
        this.productList = productList;
    }

    public List<?> getHotwordsRecommended() {
        return hotwordsRecommended;
    }

    public void setHotwordsRecommended(List<?> hotwordsRecommended) {
        this.hotwordsRecommended = hotwordsRecommended;
    }

    public static class ProductListDTO {
        private String mpName;
        private String url800x800;
        private int typeOfProduct;
        private List<String> deliveryTags;
        private int type;
        private String merchantName;
        private String picUrl;
        private String url160x160;
        private long merchantId;
        private int stockNum;
        private String brandName;
        private long mpId;
        private String url400x400;
        private String url300x300;
        private long brandId;
        private String url220x220;
        private String subtitle;
        private String code;
        private List<String> storeTags;
        private String url100x100;
        private String categoryName;
        private String url500x500;
        private boolean spuFlag;
        private String storeName;
        private List<ScriptsDTO> scripts;
        private String url120x120;
        private String channelCode;
        private String url60x60;
        private long storeId;
        private List<String> sellingPoints;
        private long categoryId;

        public String getMpName() {
            return mpName;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
        }

        public String getUrl800x800() {
            return url800x800;
        }

        public void setUrl800x800(String url800x800) {
            this.url800x800 = url800x800;
        }

        public int getTypeOfProduct() {
            return typeOfProduct;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }

        public List<String> getDeliveryTags() {
            return deliveryTags;
        }

        public void setDeliveryTags(List<String> deliveryTags) {
            this.deliveryTags = deliveryTags;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getUrl160x160() {
            return url160x160;
        }

        public void setUrl160x160(String url160x160) {
            this.url160x160 = url160x160;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public int getStockNum() {
            return stockNum;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public String getUrl400x400() {
            return url400x400;
        }

        public void setUrl400x400(String url400x400) {
            this.url400x400 = url400x400;
        }

        public String getUrl300x300() {
            return url300x300;
        }

        public void setUrl300x300(String url300x300) {
            this.url300x300 = url300x300;
        }

        public long getBrandId() {
            return brandId;
        }

        public void setBrandId(long brandId) {
            this.brandId = brandId;
        }

        public String getUrl220x220() {
            return url220x220;
        }

        public void setUrl220x220(String url220x220) {
            this.url220x220 = url220x220;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public List<String> getStoreTags() {
            return storeTags;
        }

        public void setStoreTags(List<String> storeTags) {
            this.storeTags = storeTags;
        }

        public String getUrl100x100() {
            return url100x100;
        }

        public void setUrl100x100(String url100x100) {
            this.url100x100 = url100x100;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getUrl500x500() {
            return url500x500;
        }

        public void setUrl500x500(String url500x500) {
            this.url500x500 = url500x500;
        }

        public boolean isSpuFlag() {
            return spuFlag;
        }

        public void setSpuFlag(boolean spuFlag) {
            this.spuFlag = spuFlag;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public List<ScriptsDTO> getScripts() {
            return scripts;
        }

        public void setScripts(List<ScriptsDTO> scripts) {
            this.scripts = scripts;
        }

        public String getUrl120x120() {
            return url120x120;
        }

        public void setUrl120x120(String url120x120) {
            this.url120x120 = url120x120;
        }

        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getUrl60x60() {
            return url60x60;
        }

        public void setUrl60x60(String url60x60) {
            this.url60x60 = url60x60;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public List<String> getSellingPoints() {
            return sellingPoints;
        }

        public void setSellingPoints(List<String> sellingPoints) {
            this.sellingPoints = sellingPoints;
        }

        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public static class ScriptsDTO {
            private int displayType;
            private String scriptName;
            private String scriptIconUrl;

            public int getDisplayType() {
                return displayType;
            }

            public void setDisplayType(int displayType) {
                this.displayType = displayType;
            }

            public String getScriptName() {
                return scriptName;
            }

            public void setScriptName(String scriptName) {
                this.scriptName = scriptName;
            }

            public String getScriptIconUrl() {
                return scriptIconUrl;
            }

            public void setScriptIconUrl(String scriptIconUrl) {
                this.scriptIconUrl = scriptIconUrl;
            }
        }
    }
}
