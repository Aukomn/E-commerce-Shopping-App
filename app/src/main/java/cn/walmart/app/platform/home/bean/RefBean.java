package cn.walmart.app.platform.home.bean;

/**
 * Copyright 2024 bejson.com
 */

import cn.walmart.app.platform.search.bean.GoodsSearchBean;

public class RefBean {

    private String mpName;
    private String code;
    private String channel;
    private int type;
    private long storeId;
    private long mpId;
    private String categoryName;
    private int pointVolume4sale;
    private String merchantName;
    private String picUrl;
    private GoodsSearchBean.CommentInfo commentInfo;
    private int companyId;
    private long merchantId;
    private double price;
    private long mmpId;
    private int stockNum;
    private String id;
    private String shareTitle;
    private String storeName;
    private int volume4sale;
    private long categoryId;
    private String categoryCode;
    private String channelCode;

    public String getShareTitle() {
        return shareTitle;
    }

    public void setShareTitle(String shareTitle) {
        this.shareTitle = shareTitle;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public void setMpName(String mpName) {
        this.mpName = mpName;
    }
    public String getMpName() {
        return mpName;
    }

    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
    public String getChannel() {
        return channel;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setType(int type) {
        this.type = type;
    }
    public int getType() {
        return type;
    }

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }
    public long getStoreId() {
        return storeId;
    }

    public void setMpId(long mpId) {
        this.mpId = mpId;
    }
    public long getMpId() {
        return mpId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    public String getCategoryName() {
        return categoryName;
    }

    public void setPointVolume4sale(int pointVolume4sale) {
        this.pointVolume4sale = pointVolume4sale;
    }
    public int getPointVolume4sale() {
        return pointVolume4sale;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }
    public String getMerchantName() {
        return merchantName;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }
    public String getPicUrl() {
        return picUrl;
    }

    public void setCommentInfo(GoodsSearchBean.CommentInfo commentInfo) {
        this.commentInfo = commentInfo;
    }
    public GoodsSearchBean.CommentInfo getCommentInfo() {
        return commentInfo;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }
    public int getCompanyId() {
        return companyId;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }
    public long getMerchantId() {
        return merchantId;
    }

    public void setPrice(double price) {
        this.price = price;
    }
    public double getPrice() {
        return price;
    }

    public void setMmpId(long mmpId) {
        this.mmpId = mmpId;
    }
    public long getMmpId() {
        return mmpId;
    }

    public void setStockNum(int stockNum) {
        this.stockNum = stockNum;
    }
    public int getStockNum() {
        return stockNum;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }
    public String getStoreName() {
        return storeName;
    }

    public void setVolume4sale(int volume4sale) {
        this.volume4sale = volume4sale;
    }
    public int getVolume4sale() {
        return volume4sale;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }
    public long getCategoryId() {
        return categoryId;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }
    public String getChannelCode() {
        return channelCode;
    }

}
