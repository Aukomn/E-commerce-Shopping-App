package com.yijiago.ecstore.seckill.bean;

import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.goods.bean.PicBean;

import java.util.List;

/**
 * ClassName: SecondKillGoodsList
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.seckill.bean
 * @date 2021/6/29 8:17 PM
 */
public class SecondKillGoodsList {
    private List<GoodsListBean> listObj;

    public List<GoodsListBean> getListObj() {
        return listObj;
    }

    public void setListObj(List<GoodsListBean> listObj) {
        this.listObj = listObj;
    }

    public static class GoodsListBean{
        /**
         * statusStr : null
         * categoryList : null
         * sysTime : 1624967003150
         * startTime : 1624896000000
         * endTime : 1624978800000
         * promotionId : 2106280000003089
         * frontPromotionType : null
         * status : 2
         */
        private String statusStr;
        private String categoryList;
        private long sysTime;
        private long startTime;
        private long endTime;
        private long promotionId;
        private String frontPromotionType;
        private int status;
        private List<MerchantProductsBean> merchantProducts;

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }

        public void setCategoryList(String categoryList) {
            this.categoryList = categoryList;
        }

        public void setSysTime(long sysTime) {
            this.sysTime = sysTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public void setFrontPromotionType(String frontPromotionType) {
            this.frontPromotionType = frontPromotionType;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getStatusStr() {
            return statusStr;
        }

        public String getCategoryList() {
            return categoryList;
        }

        public long getSysTime() {
            return sysTime;
        }

        public long getStartTime() {
            return startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public String getFrontPromotionType() {
            return frontPromotionType;
        }

        public int getStatus() {
            return status;
        }

        public List<MerchantProductsBean> getMerchantProducts() {
            return merchantProducts;
        }

        public void setMerchantProducts(List<MerchantProductsBean> merchantProducts) {
            this.merchantProducts = merchantProducts;
        }
    }

    public static class MerchantProductsBean {
        /**
         * otherSeriesMPList : null
         * code : 2021061503
         * originalPrice : 0.01
         * statusStr : 已售罄
         * crowdFundingVOs : null
         * typeOfProduct : null
         * promotionPrice : 0.01
         * presellDownPrice : null
         * sortIndex : 0
         * canAreaSold : true
         * bookNum : null
         * salesPrice : null
         * description : null
         * merchantSeriesId : 2106150000001307
         * categoryName : 裤子
         * promotionId : 2106280000003089
         * merchantName : null
         * picUrl : http://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624173150885_96.44413945955716_455a2d84-462b-4923-ac74-6ce994e8dc15.jpg@base@tag=imgScale&q=80&m=0&h=800&w=800
         * subTitle : 实物类商家测试商品6-多规格
         * merchantId : 2106130000005546
         * engleshName : null
         * stockNum : 0
         * startTime : null
         * id : null
         * stock : null
         * saleStock : 10
         * frontPromotionType : null
         * individualNum : null
         * promotionRuleId : null
         * lackOfStock : 1
         * productId : null
         * updateNum : 0
         * storeId : 2106150000000155
         * mpId : 2106150000001307
         * allStock : 10
         * presellTotalPrice : null
         * totalLimit : 10
         * presellOffsetPrice : null
         * mmpId : 2106150000001247
         * name : 实物类商家测试商品6-多规格
         * settlementPrice : null
         * chooseFlag : false
         * productOperateType : {"priceStrategy":null,"merchantCode":"lh_shiwu_buiness","iconText":"自营","bgColor":"#f23030","merchantId":2106130000005546,"operateType":1,"merchantTypeName":null,"merchantOrgId":null,"merchantType":"11","fontColor":"#ffffff","merchantName":"lh_实物类商家"}
         * categoryId : 2103290000000035
         * status : 3
         */
        private String otherSeriesMPList;
        private String code;
        private double originalPrice;
        private String statusStr;
        private String crowdFundingVOs;
        private String typeOfProduct;
        private double promotionPrice;
        private String presellDownPrice;
        private int sortIndex;
        private boolean canAreaSold;
        private String bookNum;
        private String salesPrice;
        private String description;
        private long merchantSeriesId;
        private String categoryName;
        private long promotionId;
        private String merchantName;
        private String picUrl;
        private String subTitle;
        private long merchantId;
        private String engleshName;
        private int stockNum;
        private String startTime;
        private String id;
        private String stock;
        private int saleStock;
        private String frontPromotionType;
        private String individualNum;
        private String promotionRuleId;
        private int lackOfStock;
        private String productId;
        private int updateNum;
        private long storeId;
        private long mpId;
        private double allStock;
        private String presellTotalPrice;
        private int totalLimit;
        private String presellOffsetPrice;
        private long mmpId;
        private String name;
        private String settlementPrice;
        private boolean chooseFlag;
        private ProductOperateTypeEntity productOperateType;
        private long categoryId;
        private int status;

        private List<PromotionIcon> promotionIcon;

        public void setOtherSeriesMPList(String otherSeriesMPList) {
            this.otherSeriesMPList = otherSeriesMPList;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }

        public void setCrowdFundingVOs(String crowdFundingVOs) {
            this.crowdFundingVOs = crowdFundingVOs;
        }

        public void setTypeOfProduct(String typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }

        public void setPromotionPrice(double promotionPrice) {
            this.promotionPrice = promotionPrice;
        }

        public void setPresellDownPrice(String presellDownPrice) {
            this.presellDownPrice = presellDownPrice;
        }

        public void setSortIndex(int sortIndex) {
            this.sortIndex = sortIndex;
        }

        public void setCanAreaSold(boolean canAreaSold) {
            this.canAreaSold = canAreaSold;
        }

        public void setBookNum(String bookNum) {
            this.bookNum = bookNum;
        }

        public void setSalesPrice(String salesPrice) {
            this.salesPrice = salesPrice;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public void setMerchantSeriesId(long merchantSeriesId) {
            this.merchantSeriesId = merchantSeriesId;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public void setSubTitle(String subTitle) {
            this.subTitle = subTitle;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public void setEngleshName(String engleshName) {
            this.engleshName = engleshName;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public void setId(String id) {
            this.id = id;
        }

        public void setStock(String stock) {
            this.stock = stock;
        }

        public void setSaleStock(int saleStock) {
            this.saleStock = saleStock;
        }

        public void setFrontPromotionType(String frontPromotionType) {
            this.frontPromotionType = frontPromotionType;
        }

        public void setIndividualNum(String individualNum) {
            this.individualNum = individualNum;
        }

        public void setPromotionRuleId(String promotionRuleId) {
            this.promotionRuleId = promotionRuleId;
        }

        public void setLackOfStock(int lackOfStock) {
            this.lackOfStock = lackOfStock;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public void setUpdateNum(int updateNum) {
            this.updateNum = updateNum;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public void setAllStock(double allStock) {
            this.allStock = allStock;
        }

        public void setPresellTotalPrice(String presellTotalPrice) {
            this.presellTotalPrice = presellTotalPrice;
        }

        public void setTotalLimit(int totalLimit) {
            this.totalLimit = totalLimit;
        }

        public void setPresellOffsetPrice(String presellOffsetPrice) {
            this.presellOffsetPrice = presellOffsetPrice;
        }

        public void setMmpId(long mmpId) {
            this.mmpId = mmpId;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setSettlementPrice(String settlementPrice) {
            this.settlementPrice = settlementPrice;
        }

        public void setChooseFlag(boolean chooseFlag) {
            this.chooseFlag = chooseFlag;
        }

        public void setProductOperateType(ProductOperateTypeEntity productOperateType) {
            this.productOperateType = productOperateType;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getOtherSeriesMPList() {
            return otherSeriesMPList;
        }

        public String getCode() {
            return code;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public String getStatusStr() {
            return statusStr;
        }

        public String getCrowdFundingVOs() {
            return crowdFundingVOs;
        }

        public String getTypeOfProduct() {
            return typeOfProduct;
        }

        public double getPromotionPrice() {
            return promotionPrice;
        }

        public String getPresellDownPrice() {
            return presellDownPrice;
        }

        public int getSortIndex() {
            return sortIndex;
        }

        public boolean isCanAreaSold() {
            return canAreaSold;
        }

        public String getBookNum() {
            return bookNum;
        }

        public String getSalesPrice() {
            return salesPrice;
        }

        public String getDescription() {
            return description;
        }

        public long getMerchantSeriesId() {
            return merchantSeriesId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public String getSubTitle() {
            return subTitle;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public String getEngleshName() {
            return engleshName;
        }

        public int getStockNum() {
            return stockNum;
        }

        public String getStartTime() {
            return startTime;
        }

        public String getId() {
            return id;
        }

        public String getStock() {
            return stock;
        }

        public int getSaleStock() {
            return saleStock;
        }

        public String getFrontPromotionType() {
            return frontPromotionType;
        }

        public String getIndividualNum() {
            return individualNum;
        }

        public String getPromotionRuleId() {
            return promotionRuleId;
        }

        public int getLackOfStock() {
            return lackOfStock;
        }

        public String getProductId() {
            return productId;
        }

        public int getUpdateNum() {
            return updateNum;
        }

        public long getStoreId() {
            return storeId;
        }

        public long getMpId() {
            return mpId;
        }

        public double getAllStock() {
            return allStock;
        }

        public String getPresellTotalPrice() {
            return presellTotalPrice;
        }

        public int getTotalLimit() {
            return totalLimit;
        }

        public String getPresellOffsetPrice() {
            return presellOffsetPrice;
        }

        public long getMmpId() {
            return mmpId;
        }

        public String getName() {
            return name;
        }

        public String getSettlementPrice() {
            return settlementPrice;
        }

        public boolean isChooseFlag() {
            return chooseFlag;
        }

        public ProductOperateTypeEntity getProductOperateType() {
            return productOperateType;
        }

        public long getCategoryId() {
            return categoryId;
        }

        public int getStatus() {
            return status;
        }

        public List<PromotionIcon> getPromotionIcon() {
            return promotionIcon;
        }

        public void setPromotionIcon(List<PromotionIcon> promotionIcon) {
            this.promotionIcon = promotionIcon;
        }
    }

    public static class ProductOperateTypeEntity {
        /**
         * priceStrategy : null
         * merchantCode : lh_shiwu_buiness
         * iconText : 自营
         * bgColor : #f23030
         * merchantId : 2106130000005546
         * operateType : 1
         * merchantTypeName : null
         * merchantOrgId : null
         * merchantType : 11
         * fontColor : #ffffff
         * merchantName : lh_实物类商家
         */
        private String priceStrategy;
        private String merchantCode;
        private String iconText;
        private String bgColor;
        private long merchantId;
        private int operateType;
        private String merchantTypeName;
        private String merchantOrgId;
        private String merchantType;
        private String fontColor;
        private String merchantName;

        public void setPriceStrategy(String priceStrategy) {
            this.priceStrategy = priceStrategy;
        }

        public void setMerchantCode(String merchantCode) {
            this.merchantCode = merchantCode;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public void setMerchantTypeName(String merchantTypeName) {
            this.merchantTypeName = merchantTypeName;
        }

        public void setMerchantOrgId(String merchantOrgId) {
            this.merchantOrgId = merchantOrgId;
        }

        public void setMerchantType(String merchantType) {
            this.merchantType = merchantType;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getPriceStrategy() {
            return priceStrategy;
        }

        public String getMerchantCode() {
            return merchantCode;
        }

        public String getIconText() {
            return iconText;
        }

        public String getBgColor() {
            return bgColor;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public int getOperateType() {
            return operateType;
        }

        public String getMerchantTypeName() {
            return merchantTypeName;
        }

        public String getMerchantOrgId() {
            return merchantOrgId;
        }

        public String getMerchantType() {
            return merchantType;
        }

        public String getFontColor() {
            return fontColor;
        }

        public String getMerchantName() {
            return merchantName;
        }
    }

}
