package cn.walmart.app.wemother.group.bean;

import java.util.List;

public class SelectionGoodsBean {

    private String code;
    private String message;
    private Data data;
    private boolean success;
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

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class GoodsList {

        private long id;
        private long mmpId;
        private int productId;
        private String productName;
        private String subTitle;
        private String englishName;
        private String picUrl;
        private double price;
        private String orgPrice;
        private String pointPrice;
        private String ruleId;
        private String pointType;
        private String priceType;
        private int stock;
        private int type;
        private String sale_type;
        private String tax;
        private String merchantSeriesId;
        private long categoryId;
        private String brandId;
        private String brandName;
        private String code;
        private String barcode;
        private long companyId;
        private String channelCode;
        private String channelNames;
        private String cmsModuleId;
        private long merchantId;
        private String merchantName;
        private String merchantType;
        private long storeId;
        private String storeStatus;
        private String itemId;
        private String mpId;
        private String storeType;
        private String measurement_unit;
        private String standard;
        private String categoryName;
        private String productCode;
        private String ean_no;
        private int volume4sale;
        private int realVolume4sale;
        private int ratingCount;
        private int rate;
        private int positiveRate;
        private String merProScripts;
        private String merchantCategoryId;
        private int typeOfProduct;
        private String thirdCode;
        private String promotionRelationMap;
        private long parentId;
        private String refId;
        private String rank;
        private int can_sale;
        private String storeName;
        private int combine_type;
        private String artNo;
        private int pointVolume4sale;
        private String liveStatus;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setMmpId(long mmpId) {
            this.mmpId = mmpId;
        }
        public long getMmpId() {
            return mmpId;
        }

        public void setProductId(int productId) {
            this.productId = productId;
        }
        public int getProductId() {
            return productId;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }
        public String getProductName() {
            return productName;
        }

        public void setSubTitle(String subTitle) {
            this.subTitle = subTitle;
        }
        public String getSubTitle() {
            return subTitle;
        }

        public void setEnglishName(String englishName) {
            this.englishName = englishName;
        }
        public String getEnglishName() {
            return englishName;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }
        public String getPicUrl() {
            return picUrl;
        }

        public void setPrice(double price) {
            this.price = price;
        }
        public double getPrice() {
            return price;
        }

        public void setOrgPrice(String orgPrice) {
            this.orgPrice = orgPrice;
        }
        public String getOrgPrice() {
            return orgPrice;
        }

        public void setPointPrice(String pointPrice) {
            this.pointPrice = pointPrice;
        }
        public String getPointPrice() {
            return pointPrice;
        }

        public void setRuleId(String ruleId) {
            this.ruleId = ruleId;
        }
        public String getRuleId() {
            return ruleId;
        }

        public void setPointType(String pointType) {
            this.pointType = pointType;
        }
        public String getPointType() {
            return pointType;
        }

        public void setPriceType(String priceType) {
            this.priceType = priceType;
        }
        public String getPriceType() {
            return priceType;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }
        public int getStock() {
            return stock;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setSale_type(String sale_type) {
            this.sale_type = sale_type;
        }
        public String getSale_type() {
            return sale_type;
        }

        public void setTax(String tax) {
            this.tax = tax;
        }
        public String getTax() {
            return tax;
        }

        public void setMerchantSeriesId(String merchantSeriesId) {
            this.merchantSeriesId = merchantSeriesId;
        }
        public String getMerchantSeriesId() {
            return merchantSeriesId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }
        public long getCategoryId() {
            return categoryId;
        }

        public void setBrandId(String brandId) {
            this.brandId = brandId;
        }
        public String getBrandId() {
            return brandId;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }
        public String getBrandName() {
            return brandName;
        }

        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }
        public String getBarcode() {
            return barcode;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }
        public long getCompanyId() {
            return companyId;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelNames(String channelNames) {
            this.channelNames = channelNames;
        }
        public String getChannelNames() {
            return channelNames;
        }

        public void setCmsModuleId(String cmsModuleId) {
            this.cmsModuleId = cmsModuleId;
        }
        public String getCmsModuleId() {
            return cmsModuleId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }
        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantType(String merchantType) {
            this.merchantType = merchantType;
        }
        public String getMerchantType() {
            return merchantType;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setStoreStatus(String storeStatus) {
            this.storeStatus = storeStatus;
        }
        public String getStoreStatus() {
            return storeStatus;
        }

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }
        public String getItemId() {
            return itemId;
        }

        public void setMpId(String mpId) {
            this.mpId = mpId;
        }
        public String getMpId() {
            return mpId;
        }

        public void setStoreType(String storeType) {
            this.storeType = storeType;
        }
        public String getStoreType() {
            return storeType;
        }

        public void setMeasurement_unit(String measurement_unit) {
            this.measurement_unit = measurement_unit;
        }
        public String getMeasurement_unit() {
            return measurement_unit;
        }

        public void setStandard(String standard) {
            this.standard = standard;
        }
        public String getStandard() {
            return standard;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }
        public String getCategoryName() {
            return categoryName;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }
        public String getProductCode() {
            return productCode;
        }

        public void setEan_no(String ean_no) {
            this.ean_no = ean_no;
        }
        public String getEan_no() {
            return ean_no;
        }

        public void setVolume4sale(int volume4sale) {
            this.volume4sale = volume4sale;
        }
        public int getVolume4sale() {
            return volume4sale;
        }

        public void setRealVolume4sale(int realVolume4sale) {
            this.realVolume4sale = realVolume4sale;
        }
        public int getRealVolume4sale() {
            return realVolume4sale;
        }

        public void setRatingCount(int ratingCount) {
            this.ratingCount = ratingCount;
        }
        public int getRatingCount() {
            return ratingCount;
        }

        public void setRate(int rate) {
            this.rate = rate;
        }
        public int getRate() {
            return rate;
        }

        public void setPositiveRate(int positiveRate) {
            this.positiveRate = positiveRate;
        }
        public int getPositiveRate() {
            return positiveRate;
        }

        public void setMerProScripts(String merProScripts) {
            this.merProScripts = merProScripts;
        }
        public String getMerProScripts() {
            return merProScripts;
        }

        public void setMerchantCategoryId(String merchantCategoryId) {
            this.merchantCategoryId = merchantCategoryId;
        }
        public String getMerchantCategoryId() {
            return merchantCategoryId;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }
        public int getTypeOfProduct() {
            return typeOfProduct;
        }

        public void setThirdCode(String thirdCode) {
            this.thirdCode = thirdCode;
        }
        public String getThirdCode() {
            return thirdCode;
        }

        public void setPromotionRelationMap(String promotionRelationMap) {
            this.promotionRelationMap = promotionRelationMap;
        }
        public String getPromotionRelationMap() {
            return promotionRelationMap;
        }

        public void setParentId(long parentId) {
            this.parentId = parentId;
        }
        public long getParentId() {
            return parentId;
        }

        public void setRefId(String refId) {
            this.refId = refId;
        }
        public String getRefId() {
            return refId;
        }

        public void setRank(String rank) {
            this.rank = rank;
        }
        public String getRank() {
            return rank;
        }

        public void setCan_sale(int can_sale) {
            this.can_sale = can_sale;
        }
        public int getCan_sale() {
            return can_sale;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }
        public String getStoreName() {
            return storeName;
        }

        public void setCombine_type(int combine_type) {
            this.combine_type = combine_type;
        }
        public int getCombine_type() {
            return combine_type;
        }

        public void setArtNo(String artNo) {
            this.artNo = artNo;
        }
        public String getArtNo() {
            return artNo;
        }

        public void setPointVolume4sale(int pointVolume4sale) {
            this.pointVolume4sale = pointVolume4sale;
        }
        public int getPointVolume4sale() {
            return pointVolume4sale;
        }

        public void setLiveStatus(String liveStatus) {
            this.liveStatus = liveStatus;
        }
        public String getLiveStatus() {
            return liveStatus;
        }

    }

    public static class Data {

        private boolean statusFlag;
        private String title;
        private String itemIds;
        private String selectionVOS;
        private List<GoodsList> goodsList;
        public void setStatusFlag(boolean statusFlag) {
            this.statusFlag = statusFlag;
        }
        public boolean getStatusFlag() {
            return statusFlag;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setItemIds(String itemIds) {
            this.itemIds = itemIds;
        }
        public String getItemIds() {
            return itemIds;
        }

        public void setSelectionVOS(String selectionVOS) {
            this.selectionVOS = selectionVOS;
        }
        public String getSelectionVOS() {
            return selectionVOS;
        }

        public void setGoodsList(List<GoodsList> goodsList) {
            this.goodsList = goodsList;
        }
        public List<GoodsList> getGoodsList() {
            return goodsList;
        }

    }

}
