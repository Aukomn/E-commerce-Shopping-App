package cn.walmart.app.platform.home.bean;

import java.util.List;

public class HomeNewCustomerBean {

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

    public static class Data {
        private int totalPage;
        private int pageNow;
        private String sequenceId;
        private List<NavCategoryList> navCategoryList;
        private List<ListObj> listObj;
        private int total;
        public int getTotalPage() {
            return totalPage;
        }

        public void setTotalPage(int totalPage) {
            this.totalPage = totalPage;
        }

        public int getPageNow() {
            return pageNow;
        }

        public void setPageNow(int pageNow) {
            this.pageNow = pageNow;
        }

        public String getSequenceId() {
            return sequenceId;
        }

        public void setSequenceId(String sequenceId) {
            this.sequenceId = sequenceId;
        }

        public List<NavCategoryList> getNavCategoryList() {
            return navCategoryList;
        }

        public void setNavCategoryList(List<NavCategoryList> navCategoryList) {
            this.navCategoryList = navCategoryList;
        }

        public List<ListObj> getListObj() {
            return listObj;
        }

        public void setListObj(List<ListObj> listObj) {
            this.listObj = listObj;
        }

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }
    }

    public  static class NavCategoryList{
        private int categoryId;
        private String categoryName;
        private String pictureUrl;

        public int getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(int categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }
    }
    public  static class ListObj {
        private String unit;
        private int sortValue;
        private String groupKey;
        private String index;
        private int mpId;
        private int mmpId;
        private int quantityInCart;

        public int getQuantityInCart() {
            return quantityInCart;
        }

        public void setQuantityInCart(int quantityInCart) {
            this.quantityInCart = quantityInCart;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        private int merchantId;
        private int merchantSeriesId;
        private String mpName;
        private int type;
        private String  code;
        private int categoryId;
        private String categoryName;
        private double price;
        private String picUrl;

        public double getStockNum() {
            return stockNum;
        }

        private double stockNum;
        private String merchantName;
        private String standard;
        private String[] sellingPoints;
        private int status;
        private int volume4sale;
        private int companyId;
        private int brandId;
        private String brandName;
        private String thirdCode;
        private int storeId;
        private String storeName;
        private int liveStatus;
        private List<CommentInfo> commentInfo;
        private String channel;
        private String channelCode;
        private String subtitle;
        private double pointVolume4sale;
        private int deliveryType;
        private String deliveryName;
        private int total;
        private List<Scripts> scripts;



        public int getSortValue() {
            return sortValue;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }

        public String getGroupKey() {
            return groupKey;
        }

        public void setGroupKey(String groupKey) {
            this.groupKey = groupKey;
        }

        public String getIndex() {
            return index;
        }

        public void setIndex(String index) {
            this.index = index;
        }

        public int getMpId() {
            return mpId;
        }

        public void setMpId(int mpId) {
            this.mpId = mpId;
        }

        public int getMmpId() {
            return mmpId;
        }

        public void setMmpId(int mmpId) {
            this.mmpId = mmpId;
        }

        public int getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(int merchantId) {
            this.merchantId = merchantId;
        }

        public int getMerchantSeriesId() {
            return merchantSeriesId;
        }

        public void setMerchantSeriesId(int merchantSeriesId) {
            this.merchantSeriesId = merchantSeriesId;
        }

        public String getMpName() {
            return mpName;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public int getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(int categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }


        public void setStockNum(double stockNum) {
            this.stockNum = stockNum;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getStandard() {
            return standard;
        }

        public void setStandard(String standard) {
            this.standard = standard;
        }

        public String[] getSellingPoints() {
            return sellingPoints;
        }

        public void setSellingPoints(String[] sellingPoints) {
            this.sellingPoints = sellingPoints;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getVolume4sale() {
            return volume4sale;
        }

        public void setVolume4sale(int volume4sale) {
            this.volume4sale = volume4sale;
        }

        public int getCompanyId() {
            return companyId;
        }

        public void setCompanyId(int companyId) {
            this.companyId = companyId;
        }

        public int getBrandId() {
            return brandId;
        }

        public void setBrandId(int brandId) {
            this.brandId = brandId;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public String getThirdCode() {
            return thirdCode;
        }

        public void setThirdCode(String thirdCode) {
            this.thirdCode = thirdCode;
        }

        public int getStoreId() {
            return storeId;
        }

        public void setStoreId(int storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public int getLiveStatus() {
            return liveStatus;
        }

        public void setLiveStatus(int liveStatus) {
            this.liveStatus = liveStatus;
        }

        public List<CommentInfo> getCommentInfo() {
            return commentInfo;
        }

        public void setCommentInfo(List<CommentInfo> commentInfo) {
            this.commentInfo = commentInfo;
        }

        public String getChannel() {
            return channel;
        }

        public void setChannel(String channel) {
            this.channel = channel;
        }

        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public double getPointVolume4sale() {
            return pointVolume4sale;
        }

        public void setPointVolume4sale(double pointVolume4sale) {
            this.pointVolume4sale = pointVolume4sale;
        }

        public int getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }

        public String getDeliveryName() {
            return deliveryName;
        }

        public void setDeliveryName(String deliveryName) {
            this.deliveryName = deliveryName;
        }

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public List<Scripts> getScripts() {
            return scripts;
        }

        public void setScripts(List<Scripts> scripts) {
            this.scripts = scripts;
        }
    }

    public static class Scripts{
        private String scriptName;
        private int displayType;
        private String scriptIconUrl;

        public String getScriptName() {
            return scriptName;
        }

        public void setScriptName(String scriptName) {
            this.scriptName = scriptName;
        }

        public int getDisplayType() {
            return displayType;
        }

        public void setDisplayType(int displayType) {
            this.displayType = displayType;
        }

        public String getScriptIconUrl() {
            return scriptIconUrl;
        }

        public void setScriptIconUrl(String scriptIconUrl) {
            this.scriptIconUrl = scriptIconUrl;
        }
    }
    public static class CommentInfo{
        private int commentNum;
        private int goodRate;

        public int getCommentNum() {
            return commentNum;
        }

        public void setCommentNum(int commentNum) {
            this.commentNum = commentNum;
        }

        public int getGoodRate() {
            return goodRate;
        }

        public void setGoodRate(int goodRate) {
            this.goodRate = goodRate;
        }
    }
}
