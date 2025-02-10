package cn.walmart.app.wemmodel;

import androidx.annotation.Nullable;

import java.util.List;

import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.bean.GoodsDistanceBean;
import cn.walmart.app.wemhome.bean.PriceNewBean;
import cn.walmart.app.wemother.shop.bean.DetailPriceBean;
import cn.walmart.app.wemwidget.RecommendService;

public class GoodModuleDataBean {

    private List<ListObj> listObj;
    private List<NavCategoryList> navCategoryList;
    private int pageNow;
    private int total;
    private int totalPage;

    private boolean hasMore;
    private String sequenceId;

    public String getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(String sequenceId) {
        this.sequenceId = sequenceId;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public void setListObj(List<ListObj> listObj) {
        this.listObj = listObj;
    }

    public List<ListObj> getListObj() {
        return listObj;
    }

    public void setNavCategoryList(List<NavCategoryList> navCategoryList) {
        this.navCategoryList = navCategoryList;
    }

    public List<NavCategoryList> getNavCategoryList() {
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

    public static class ProductOperateType {

        private String bgColor;
        private String fontColor;
        private String iconText;
        private int operateType;

        // 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
        public String getTextBgColor() {
            String bgColor = "#FF4050";
            if (getOperateType() == 0) {
                // 到家
                bgColor = "#FF4050";
            } else if (getOperateType() == 1) {
                // 自营
                bgColor = "#03C4CB";
            } else if (getOperateType() == 2) {
                // 全球购
                bgColor = "#6B3CF3";
            } else if (getOperateType() == 3) {
                // 到店
                bgColor = "#22B38C";
            } else if (getOperateType() == 4) {
                // ???
                bgColor = "#FF4050";
            } else if (getOperateType() == 5) {
                // 联盛团
                bgColor = "#0155CC";
            }
            return bgColor;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public String getFontColor() {
            return fontColor;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public String getIconText() {
            return iconText;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public int getOperateType() {
            return operateType;
        }

    }

    public static class ListObj {
        // 优惠券和省钱卡, 这个才加券的标记
        public List<CategoryProductsPriceEntity.CouponTag> couponTagList;
        // 只有满减
        public List<CategoryProductsPriceEntity.OptionTag> optionTagList;
        private String brandId;
        private String brandName;
        private String calculationUnit;
        private long categoryId;
        private String categoryName;
        private String channel;
        private String code;
        private long companyId;
        private String contentType;
        private String customDesc;
        private String customName;
        private String customPic;
        private String dataType;
        private boolean exist;
        private String frontCategorySet;
        private String h5DetailUrl;
        private String iconTexts;
        private String iconUrls;
        private String lackOfStock;
        private String linkUrl;
        private String liveStatus;
        private String marketPrice;
        private long merchantId;
        private String merchantName;
        private long mmpId;
        private String moduleDataId;
        private String moduleId;
        private String mpCode;
        private String mpId;
        private String mpName;
        private String subtitle;
        private List<String> sellingPoints;//卖点
        private int mpType;
        private String mpsId;
        private String pcDetailUrl;
        private String picUrl;
        private String url300x300;
        private String url600x600;
        private String url1300x1300;
        private String playTime;
        private int positiveRate;
        private String price;
        private String productId;
        private ProductOperateType productOperateType;
        private String promEndDate;
        private String promStartDate;
        private String promType;
        private String promotionId;
        private String promotionInfoExtVO;
        private String promotionPrice;
        private String promotionType;
        private int rate;
        private int ratingCount;
        private String rootCategoryId;
        private String rootCategoryName;
        private String rootCategoryPictureUrl;
        private String rootCategorySort;
        private String sortValue;
        private String standard;
        private String status;
        private String stockNum;
        private long storeId;
        private String storeName;
        private String logoUrl;
        private String merchantRate;
        private String thirdCode;
        private String videoUrl;
        private String volume4sale;
        private int typeOfProduct;      // 规格类型  0单规格  >0多规格
        private String extField5;
        private boolean isLianSheng;//是联盛团商品
        public double captainCommission;//团长佣金
        public double minPrice;//起送价
        private String strikeThroughPrice; // NEW:划线价（null则不展示）

        private boolean isOpen;//店铺营业状态

        private int inStoreFlag;//为0就是普通模式，为1是进店模式

        private int addCartFlag;//0是不可加购，1是可加购
        private String unit;
        //商品组件样式
        private int itemRadius;
        private int picRadius;
        private String addButtonColor;
        private boolean textIsBold;//文本样式 是否加粗
        private int textSize;//文字大小
        private int Spuflag;//是否有多款可选
        private boolean showHermesLabel;//是否展示营销标签 控制 ：满促、优惠券 标签
        private boolean showCorner;//商品角标；（仅控制： 右上角、左上角位置标签）
        private boolean showLinePrice;//是否显示划线价
        private String spuId;
        private String spuName;
        private RecommendService recommendService;
        private String url300x300;
        private String url600x600;
        private String url1300x1300;

        public String getUrl300x300() {
            return url300x300;
        }

        public void setUrl300x300(String url300x300) {
            this.url300x300 = url300x300;
        }

        public String getUrl600x600() {
            return url600x600;
        }

        public void setUrl600x600(String url600x600) {
            this.url600x600 = url600x600;
        }

        public String getUrl1300x1300() {
            return url1300x1300;
        }

        public void setUrl1300x1300(String url1300x1300) {
            this.url1300x1300 = url1300x1300;
        }

        public String getSpuId() {
            return spuId;
        }

        public void setSpuId(String spuId) {
            this.spuId = spuId;
        }

        public String getSpuName() {
            return spuName;
        }

        public void setSpuName(String spuName) {
            this.spuName = spuName;
        }

        public RecommendService getRecommendService() {
            return recommendService;
        }

        public void setRecommendService(RecommendService recommendService) {
            this.recommendService = recommendService;
        }

        public List<String> getSellingPoints() {
            return sellingPoints;
        }

        public void setSellingPoints(List<String> sellingPoints) {
            this.sellingPoints = sellingPoints;
        }

        public int getSpuflag() {
            return Spuflag;
        }

        public void setSpuflag(int spuflag) {
            Spuflag = spuflag;
        }

        private List<String> deliveryTags;

        public List<String> getDeliveryTags() {
            return deliveryTags;
        }

        public void setDeliveryTags(List<String> deliveryTags) {
            this.deliveryTags = deliveryTags;
        }

        public int getItemRadius() {
            return itemRadius;
        }

        public void setItemRadius(int itemRadius) {
            this.itemRadius = itemRadius;
        }

        public int getPicRadius() {
            return picRadius;
        }

        public void setPicRadius(int picRadius) {
            this.picRadius = picRadius;
        }

        public String getAddButtonColor() {
            return addButtonColor;
        }

        public void setAddButtonColor(String addButtonColor) {
            this.addButtonColor = addButtonColor;
        }

        public boolean isTextIsBold() {
            return textIsBold;
        }

        public void setTextIsBold(boolean textIsBold) {
            this.textIsBold = textIsBold;
        }

        public int getTextSize() {
            return textSize;
        }

        public void setTextSize(int textSize) {
            this.textSize = textSize;
        }

        public boolean isShowHermesLabel() {
            return showHermesLabel;
        }

        public void setShowHermesLabel(boolean showHermesLabel) {
            this.showHermesLabel = showHermesLabel;
        }

        public boolean isShowCorner() {
            return showCorner;
        }

        public void setShowCorner(boolean showCorner) {
            this.showCorner = showCorner;
        }

        public boolean isShowLinePrice() {
            return showLinePrice;
        }

        public void setShowLinePrice(boolean showLinePrice) {
            this.showLinePrice = showLinePrice;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        // 1:极速达
        //2:准时达
        //3:全城配
        //4:全球购
        private int deliveryType;

        private int quantityInCart; //  已加车个数

        private String index;//首页橱窗栏目
        private String hermesType;//促销类型

        public List<CategoryProductsPriceEntity.CouponTag> getCouponTagList() {
            return couponTagList;
        }

        public void setCouponTagList(List<CategoryProductsPriceEntity.CouponTag> couponTagList) {
            this.couponTagList = couponTagList;
        }

        public List<CategoryProductsPriceEntity.OptionTag> getOptionTagList() {
            return optionTagList;
        }

        public void setOptionTagList(List<CategoryProductsPriceEntity.OptionTag> optionTagList) {
            this.optionTagList = optionTagList;
        }

        public String getStrikeThroughPrice() {
            return strikeThroughPrice;
        }

        public void setStrikeThroughPrice(String strikeThroughPrice) {
            this.strikeThroughPrice = strikeThroughPrice;
        }

        public String getHermesType() {
            return hermesType;
        }

        public void setHermesType(String hermesType) {
            this.hermesType = hermesType;
        }

        public String getIndex() {
            return index;
        }

        public void setIndex(String index) {
            this.index = index;
        }

        private List<ScriptBean> scripts;  // 角标

        public List<ScriptBean> getScripts() {
            return scripts;
        }

        public int getQuantityInCart() {
            return quantityInCart;
        }

        public void setQuantityInCart(int quantityInCart) {
            this.quantityInCart = quantityInCart;
        }

        public void setScripts(List<ScriptBean> scripts) {
            this.scripts = scripts;
        }

        public void setAddCartFlag(int addCartFlag) {
            this.addCartFlag = addCartFlag;
        }

        public int getAddCartFlag() {
            return addCartFlag;
        }

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public boolean getIsOpen() {
            return isOpen;
        }

        public void setIsOpe(boolean isOpen) {
            this.isOpen = isOpen;
        }

        //价格库存信息
        private DetailPriceBean.Plist plist;
        //价格库存信息
        private PriceNewBean.Data pricedData;

        //距离信息
        private GoodsDistanceBean goodsDistance;

        public void setGoodsDistance(GoodsDistanceBean goodsDistance) {
            this.goodsDistance = goodsDistance;
        }

        public GoodsDistanceBean getGoodsDistance() {
            return goodsDistance;
        }

        public void setPricedData(PriceNewBean.Data pricedData) {
            this.pricedData = pricedData;
        }

        public PriceNewBean.Data getPricedData() {
            return pricedData;
        }

        public void setPlist(DetailPriceBean.Plist plist) {
            this.plist = plist;
        }

        public DetailPriceBean.Plist getPlist() {
            return plist;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setIsLianSheng(boolean isLianSheng) {
            this.isLianSheng = isLianSheng;
        }

        public boolean getIsLianSheng() {
            return isLianSheng;
        }

        public void setCaptainCommission(double captainCommission) {
            this.captainCommission = captainCommission;
        }

        public double getCaptainCommission() {
            return captainCommission;
        }

        public void setMinPrice(double minPrice) {
            this.minPrice = minPrice;
        }

        public double getMinPrice() {
            return minPrice;
        }

        public void setMerchantRate(String merchantRate) {
            this.merchantRate = merchantRate;
        }

        public String getMerchantRate() {
            return merchantRate;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }

        public int getTypeOfProduct() {
            return typeOfProduct;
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

        public void setCalculationUnit(String calculationUnit) {
            this.calculationUnit = calculationUnit;
        }

        public String getCalculationUnit() {
            return calculationUnit;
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

        public void setChannel(String channel) {
            this.channel = channel;
        }

        public String getChannel() {
            return channel;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }

        public long getCompanyId() {
            return companyId;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public String getContentType() {
            return contentType;
        }

        public void setCustomDesc(String customDesc) {
            this.customDesc = customDesc;
        }

        public String getCustomDesc() {
            return customDesc;
        }

        public void setCustomName(String customName) {
            this.customName = customName;
        }

        public String getCustomName() {
            return customName;
        }

        public void setCustomPic(String customPic) {
            this.customPic = customPic;
        }

        public String getCustomPic() {
            return customPic;
        }

        public void setDataType(String dataType) {
            this.dataType = dataType;
        }

        public String getDataType() {
            return dataType;
        }

        public void setExist(boolean exist) {
            this.exist = exist;
        }

        public boolean getExist() {
            return exist;
        }

        public void setFrontCategorySet(String frontCategorySet) {
            this.frontCategorySet = frontCategorySet;
        }

        public String getFrontCategorySet() {
            return frontCategorySet;
        }

        public void setH5DetailUrl(String h5DetailUrl) {
            this.h5DetailUrl = h5DetailUrl;
        }

        public String getH5DetailUrl() {
            return h5DetailUrl;
        }

        public void setIconTexts(String iconTexts) {
            this.iconTexts = iconTexts;
        }

        public String getIconTexts() {
            return iconTexts;
        }

        public void setIconUrls(String iconUrls) {
            this.iconUrls = iconUrls;
        }

        public String getIconUrls() {
            return iconUrls;
        }

        public void setLackOfStock(String lackOfStock) {
            this.lackOfStock = lackOfStock;
        }

        public String getLackOfStock() {
            return lackOfStock;
        }

        public void setLinkUrl(String linkUrl) {
            this.linkUrl = linkUrl;
        }

        public String getLinkUrl() {
            return linkUrl;
        }

        public void setLiveStatus(String liveStatus) {
            this.liveStatus = liveStatus;
        }

        public String getLiveStatus() {
            return liveStatus;
        }

        public void setMarketPrice(String marketPrice) {
            this.marketPrice = marketPrice;
        }

        public String getMarketPrice() {
            return marketPrice;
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

        public void setMmpId(long mmpId) {
            this.mmpId = mmpId;
        }

        public long getMmpId() {
            return mmpId;
        }

        public void setModuleDataId(String moduleDataId) {
            this.moduleDataId = moduleDataId;
        }

        public String getModuleDataId() {
            return moduleDataId;
        }

        public void setModuleId(String moduleId) {
            this.moduleId = moduleId;
        }

        public String getModuleId() {
            return moduleId;
        }

        public void setMpCode(String mpCode) {
            this.mpCode = mpCode;
        }

        public String getMpCode() {
            return mpCode;
        }

        public void setMpId(String mpId) {
            this.mpId = mpId;
        }

        public String getMpId() {
            return mpId;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
        }

        public String getMpName() {
            return mpName;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public void setMpType(int mpType) {
            this.mpType = mpType;
        }

        public int getMpType() {
            return mpType;
        }

        public void setMpsId(String mpsId) {
            this.mpsId = mpsId;
        }

        public String getMpsId() {
            return mpsId;
        }

        public void setPcDetailUrl(String pcDetailUrl) {
            this.pcDetailUrl = pcDetailUrl;
        }

        public String getPcDetailUrl() {
            return pcDetailUrl;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public String getUrl300x300() {
            return url300x300;
        }

        public void setUrl300x300(String url300x300) {
            this.url300x300 = url300x300;
        }

        public String getUrl600x600() {
            return url600x600;
        }

        public void setUrl600x600(String url600x600) {
            this.url600x600 = url600x600;
        }

        public String getUrl1300x1300() {
            return url1300x1300;
        }

        public void setUrl1300x1300(String url1300x1300) {
            this.url1300x1300 = url1300x1300;
        }

        public void setPlayTime(String playTime) {
            this.playTime = playTime;
        }

        public String getPlayTime() {
            return playTime;
        }

        public void setPositiveRate(int positiveRate) {
            this.positiveRate = positiveRate;
        }

        public int getPositiveRate() {
            return positiveRate;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getPrice() {
            return price;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductOperateType(ProductOperateType productOperateType) {
            this.productOperateType = productOperateType;
        }

        public ProductOperateType getProductOperateType() {
            return productOperateType;
        }

        public void setPromEndDate(String promEndDate) {
            this.promEndDate = promEndDate;
        }

        public String getPromEndDate() {
            return promEndDate;
        }

        public void setPromStartDate(String promStartDate) {
            this.promStartDate = promStartDate;
        }

        public String getPromStartDate() {
            return promStartDate;
        }

        public void setPromType(String promType) {
            this.promType = promType;
        }

        public String getPromType() {
            return promType;
        }

        public void setPromotionId(String promotionId) {
            this.promotionId = promotionId;
        }

        public String getPromotionId() {
            return promotionId;
        }

        public void setPromotionInfoExtVO(String promotionInfoExtVO) {
            this.promotionInfoExtVO = promotionInfoExtVO;
        }

        public String getPromotionInfoExtVO() {
            return promotionInfoExtVO;
        }

        public void setPromotionPrice(String promotionPrice) {
            this.promotionPrice = promotionPrice;
        }

        public String getPromotionPrice() {
            return promotionPrice;
        }

        public void setPromotionType(String promotionType) {
            this.promotionType = promotionType;
        }

        public String getPromotionType() {
            return promotionType;
        }

        public void setRate(int rate) {
            this.rate = rate;
        }

        public int getRate() {
            return rate;
        }

        public void setRatingCount(int ratingCount) {
            this.ratingCount = ratingCount;
        }

        public int getRatingCount() {
            return ratingCount;
        }

        public void setRootCategoryId(String rootCategoryId) {
            this.rootCategoryId = rootCategoryId;
        }

        public String getRootCategoryId() {
            return rootCategoryId;
        }

        public void setRootCategoryName(String rootCategoryName) {
            this.rootCategoryName = rootCategoryName;
        }

        public String getRootCategoryName() {
            return rootCategoryName;
        }

        public void setRootCategoryPictureUrl(String rootCategoryPictureUrl) {
            this.rootCategoryPictureUrl = rootCategoryPictureUrl;
        }

        public String getRootCategoryPictureUrl() {
            return rootCategoryPictureUrl;
        }

        public void setRootCategorySort(String rootCategorySort) {
            this.rootCategorySort = rootCategorySort;
        }

        public String getRootCategorySort() {
            return rootCategorySort;
        }

        public void setSortValue(String sortValue) {
            this.sortValue = sortValue;
        }

        public String getSortValue() {
            return sortValue;
        }

        public void setStandard(String standard) {
            this.standard = standard;
        }

        public String getStandard() {
            return standard;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getStatus() {
            return status;
        }

        public void setStockNum(String stockNum) {
            this.stockNum = stockNum;
        }

        public String getStockNum() {
            return stockNum;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setThirdCode(String thirdCode) {
            this.thirdCode = thirdCode;
        }

        public String getThirdCode() {
            return thirdCode;
        }

        public void setVideoUrl(String videoUrl) {
            this.videoUrl = videoUrl;
        }

        public String getVideoUrl() {
            return videoUrl;
        }

        public void setVolume4sale(String volume4sale) {
            this.volume4sale = volume4sale;
        }

        public String getVolume4sale() {
            return volume4sale;
        }

        public int getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }

        public void setProductOperateType(String s) {
        }

        public static class ScriptBean{
            private String scriptName;  // 角标名称

            // 1、主图左上 2、主图右上 3、商品名称前 4、价格区
            private int displayType;
            // 角标图片
            private String scriptIconUrl;

            public ScriptBean() {}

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

        @Override
        public boolean equals(@Nullable Object obj) {
            if (obj instanceof GoodModuleDataBean.ListObj) {
                return this.mpId .equals(((ListObj) obj).mpId);
            } else {
                return false;
            }

        }
    }

    public static class NavCategoryList {

        private String categoryId;
        private String categoryName;
        private String pictureUrl;
        private boolean check;

        public void setCategoryId(String categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryId() {
            return categoryId;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public boolean getCheck() {
            return check;
        }

        public void setCheck(boolean check) {
            this.check = check;
        }

    }

}
