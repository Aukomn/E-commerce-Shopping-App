package cn.walmart.app.wemcart.bean;

import java.io.Serializable;
import java.util.List;

public class NewCartBean {

    /**
     * refId : null
     * cartViewCommunityGrouponInfo : null
     * cartSummary : {"totalNum":2,"totalAmount":102.98,"totalOriginalAmount":99.98,"storeDiscountAmount":0,"platformDiscountAmount":0,"couponDiscountAmount":0,"totalDiscountAmount":0,"platformSummaryHermesList":null,"storeSummaryHermesList":null,"totalPaidDeposit":0,"totalFreight":2,"totalPackageFee":1,"subSummaryList":[{"weight":8,"itemIdSet":["0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13"],"storeMpIdSet":[2410170000000195],"subNum":2,"subOriginalAmount":99.98,"subCouponDiscountAmount":0,"subHermesDiscountAmount":0,"subFreight":2,"subPackageFee":1,"subOrderAmount":102.98,"group":"全球购"}]}
     * cartStoreList : [{"cartStoreId":"2410170000000004_1","storeId":2410170000000004,"storeName":"沃尔玛2号店","channelCode":"110001","distributionStatus":null,"businessStatus":1,"liveStatus":0,"o2o":null,"cartStoreHermesList":[{"cartHermesId":"","itemList":[{"itemId":"0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13","checked":1,"storeMpId":2410170000000195,"typeOfProduct":0,"type":1,"parentId":2410170000000195,"num":2,"chineseName":"大头玫瑰  10支（不含花瓶)","picUrl":"https://ody-offline-product.obs.cn-east-2.myhuaweicloud.com/prod/ouser-web/1729137056032_30.440678491522977_df0fe931-1519-4aa2-b075-10ef12078aa5.jpg","distributionStatus":1,"attr":null,"status":1,"price":49.99,"useVipPrice":false,"vipPrice":null,"estimatePrice":49.99,"hermesPrice":null,"orderStartNum":null,"orderMultipleNum":null,"combineType":null,"combinationGroupList":[],"cartItemMaterialGroupList":null,"packageHermes":null,"presell":null,"secondKill":null,"singleTagList":null,"singleDiscountTagList":[],"optionTagList":null,"overLimitType":null,"limitQuantity":null,"overLimitCanBuy":false,"overLimitPrompt":null,"overLimitQuantity":null,"availableQuantity":null,"invalidatedQuantity":null,"disable":false,"createTime":"2024-11-11 12:17:41","stockNum":11,"overLimitPrice":null,"canCollection":null,"packageType":null,"packagePrice":null,"noGoodsButShow":null,"itemType":0,"frontCategoryIdList":null,"totalWeight":0,"totalAmount":99.98,"optionalDeliveryTypeList":[],"extField1":null,"extField2":null,"bondedWarehouseCode":null,"bondedWarehouseName":null}],"hermesList":[],"giftList":[],"sendGift":false,"exchangeList":null,"createTime":"2024-11-11 12:17:41"}],"hasCoupon":0,"createTime":"2024-11-11 12:17:41","refId":null,"liveId":null,"deliveryType":4,"deliverDesc":null,"freight":2,"freightDesc":null,"freightCategoryList":null,"packageFee":1,"warehouseCode":"201410170","deliveryName":"全球购"}]
     * invalidCartStoreList : []
     * invalidItemList : []
     * hermesList : []
     * communityGrouponMpNums : 0
     * invalidSelfLifting : null
     */

    private Object refId;
    private Object cartViewCommunityGrouponInfo;
    private CartSummaryBean cartSummary;
    private int communityGrouponMpNums;
    private Object invalidSelfLifting;
    private List<CartStoreListBean> cartStoreList;
    private List<?> invalidCartStoreList;
    private List<InvalidItemBean> invalidItemList;
    private List<HermesBean> hermesList;

    public Object getRefId() {
        return refId;
    }

    public void setRefId(Object refId) {
        this.refId = refId;
    }

    public Object getCartViewCommunityGrouponInfo() {
        return cartViewCommunityGrouponInfo;
    }

    public void setCartViewCommunityGrouponInfo(Object cartViewCommunityGrouponInfo) {
        this.cartViewCommunityGrouponInfo = cartViewCommunityGrouponInfo;
    }

    public CartSummaryBean getCartSummary() {
        return cartSummary;
    }

    public void setCartSummary(CartSummaryBean cartSummary) {
        this.cartSummary = cartSummary;
    }

    public int getCommunityGrouponMpNums() {
        return communityGrouponMpNums;
    }

    public void setCommunityGrouponMpNums(int communityGrouponMpNums) {
        this.communityGrouponMpNums = communityGrouponMpNums;
    }

    public Object getInvalidSelfLifting() {
        return invalidSelfLifting;
    }

    public void setInvalidSelfLifting(Object invalidSelfLifting) {
        this.invalidSelfLifting = invalidSelfLifting;
    }

    public List<CartStoreListBean> getCartStoreList() {
        return cartStoreList;
    }

    public void setCartStoreList(List<CartStoreListBean> cartStoreList) {
        this.cartStoreList = cartStoreList;
    }

    public List<?> getInvalidCartStoreList() {
        return invalidCartStoreList;
    }

    public void setInvalidCartStoreList(List<?> invalidCartStoreList) {
        this.invalidCartStoreList = invalidCartStoreList;
    }

    public List<InvalidItemBean> getInvalidItemList() {
        return invalidItemList;
    }

    public void setInvalidItemList(List<InvalidItemBean> invalidItemList) {
        this.invalidItemList = invalidItemList;
    }
public class InvalidItemBean implements Serializable{

    /**
     * itemId : 0_b59cfe0f4a527bab42e5edc8cc1104c8_b59cfe0f4a527bab42e5edc8cc1104c8
     * checked : 1
     * storeMpId : 2411130000008674
     * num : 1
     * price : null
     * chineseName : 甜椒
     * picUrl : https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8437649993281134593.jpeg
     * attr : null
     * status : 6
     * stockNum : null
     * createTime : 2024-11-24 16:33:42
     * refId : null
     * parentId : 2411130000008674
     */

    private String itemId;
    private int checked;
    private long storeMpId;
    private int num;
    private Object price;
    private String chineseName;
    private String picUrl;
    private Object attr;
    private int status;
    private Object stockNum;
    private String createTime;
    private Object refId;
    private long parentId;

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public int getChecked() {
        return checked;
    }

    public void setChecked(int checked) {
        this.checked = checked;
    }

    public long getStoreMpId() {
        return storeMpId;
    }

    public void setStoreMpId(long storeMpId) {
        this.storeMpId = storeMpId;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public Object getPrice() {
        return price;
    }

    public void setPrice(Object price) {
        this.price = price;
    }

    public String getChineseName() {
        return chineseName;
    }

    public void setChineseName(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public Object getAttr() {
        return attr;
    }

    public void setAttr(Object attr) {
        this.attr = attr;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Object getStockNum() {
        return stockNum;
    }

    public void setStockNum(Object stockNum) {
        this.stockNum = stockNum;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Object getRefId() {
        return refId;
    }

    public void setRefId(Object refId) {
        this.refId = refId;
    }

    public long getParentId() {
        return parentId;
    }

    public void setParentId(long parentId) {
        this.parentId = parentId;
    }
}
    public List<HermesBean> getHermesList() {
        return hermesList;
    }
public static class HermesBean implements Serializable {
    /**
     * hermesId : 9020017034940800001
     * type : 1000
     * subType : 1003
     * tagName : 满减
     * tagDesc : 每满50元减11元,可享22次
     * satisfy : true
     * satisfyLimit : true
     * tips : 已达活动上限，可立减22元
     * hasGift : 0
     * hasExchange : 0
     * storeMpIds : [2411130000008590,2411130000008795]
     */

//    {"hermesId":903002241230017,
//     "hermesTitle":"非营销活动券",
//     "type":4600,
//            "subType":4601,
//            "tagName":"优惠券",
//            "tagDesc":"满100元减100元",
//            "satisfy":true,
//            "satisfyLimit":true,
//            "tips":"优惠券已减100元",
//            "hasGift":0,
//            "hasExchange":0,
//            "storeMpIds":null,
//            "desc":"极速达/准时达/全城配商品适用，全球购商品不适用"}

    public String hermesId;
    public String hermesTitle;
    public int type;
    public int subType;
    public String tagName;
    public String tagDesc;
    public boolean satisfy;
    public boolean satisfyLimit;
    public String tips;
    public String desc;
    public int hasGift;
    public int hasExchange;
    public List<Long> storeMpIds;

    public String getHermesId() {
        return hermesId;
    }

    public void setHermesId(String hermesId) {
        this.hermesId = hermesId;
    }

    public String getHermesTitle() {
        return hermesTitle;
    }

    public void setHermesTitle(String hermesTitle) {
        this.hermesTitle = hermesTitle;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getSubType() {
        return subType;
    }

    public void setSubType(int subType) {
        this.subType = subType;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagDesc() {
        return tagDesc;
    }

    public void setTagDesc(String tagDesc) {
        this.tagDesc = tagDesc;
    }

    public boolean isSatisfy() {
        return satisfy;
    }

    public void setSatisfy(boolean satisfy) {
        this.satisfy = satisfy;
    }

    public boolean isSatisfyLimit() {
        return satisfyLimit;
    }

    public void setSatisfyLimit(boolean satisfyLimit) {
        this.satisfyLimit = satisfyLimit;
    }

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }

    public int getHasGift() {
        return hasGift;
    }

    public void setHasGift(int hasGift) {
        this.hasGift = hasGift;
    }

    public int getHasExchange() {
        return hasExchange;
    }

    public void setHasExchange(int hasExchange) {
        this.hasExchange = hasExchange;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public List<Long> getStoreMpIds() {
        return storeMpIds;
    }

    public void setStoreMpIds(List<Long> storeMpIds) {
        this.storeMpIds = storeMpIds;
    }
//    {
//        "hermesId": "9020017034940800001",
//            "type": 1000,
//            "subType": 1003,
//            "tagName": "满减",
//            "tagDesc": "每满50元减11元,可享22次",
//            "satisfy": true,
//            "satisfyLimit": true,
//            "tips": "已达活动上限，可立减22元",
//            "hasGift": 0,
//            "hasExchange": 0,
//            "storeMpIds": [2411130000008590, 2411130000008795]
//    }
}
    public void setHermesList(List<HermesBean> hermesList) {
        this.hermesList = hermesList;
    }

    public static class CartSummaryBean {
        /**
         * totalNum : 2
         * totalAmount : 102.98
         * totalOriginalAmount : 99.98
         * storeDiscountAmount : 0.0
         * platformDiscountAmount : 0.0
         * couponDiscountAmount : 0.0
         * totalDiscountAmount : 0.0
         * platformSummaryHermesList : null
         * storeSummaryHermesList : null
         * totalPaidDeposit : 0.0
         * totalFreight : 2.0
         * totalPackageFee : 1.0
         * subSummaryList : [{"weight":8,"itemIdSet":["0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13"],"storeMpIdSet":[2410170000000195],"subNum":2,"subOriginalAmount":99.98,"subCouponDiscountAmount":0,"subHermesDiscountAmount":0,"subFreight":2,"subPackageFee":1,"subOrderAmount":102.98,"group":"全球购"}]
         */

        private int totalNum;
        private double totalAmount;
        private double totalOriginalAmount;
        private double storeDiscountAmount;
        private double platformDiscountAmount;
        private double couponDiscountAmount;
        private double totalDiscountAmount;
        private List<PlatformSummaryHermesBean> platformSummaryHermesList;
        private Object storeSummaryHermesList;
        private double totalPaidDeposit;
        private double totalFreight;
        private double totalPackageFee;
        private List<SubSummaryListBean> subSummaryList;

        public int getTotalNum() {
            return totalNum;
        }

        public void setTotalNum(int totalNum) {
            this.totalNum = totalNum;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public double getTotalOriginalAmount() {
            return totalOriginalAmount;
        }

        public void setTotalOriginalAmount(double totalOriginalAmount) {
            this.totalOriginalAmount = totalOriginalAmount;
        }

        public double getStoreDiscountAmount() {
            return storeDiscountAmount;
        }

        public void setStoreDiscountAmount(double storeDiscountAmount) {
            this.storeDiscountAmount = storeDiscountAmount;
        }

        public double getPlatformDiscountAmount() {
            return platformDiscountAmount;
        }

        public void setPlatformDiscountAmount(double platformDiscountAmount) {
            this.platformDiscountAmount = platformDiscountAmount;
        }

        public double getCouponDiscountAmount() {
            return couponDiscountAmount;
        }

        public void setCouponDiscountAmount(double couponDiscountAmount) {
            this.couponDiscountAmount = couponDiscountAmount;
        }

        public double getTotalDiscountAmount() {
            return totalDiscountAmount;
        }

        public void setTotalDiscountAmount(double totalDiscountAmount) {
            this.totalDiscountAmount = totalDiscountAmount;
        }

        public List<PlatformSummaryHermesBean> getPlatformSummaryHermesList() {
            return platformSummaryHermesList;
        }

        public void setPlatformSummaryHermesList(List<PlatformSummaryHermesBean> platformSummaryHermesList) {
            this.platformSummaryHermesList = platformSummaryHermesList;
        }

        public Object getStoreSummaryHermesList() {
            return storeSummaryHermesList;
        }
public class PlatformSummaryHermesBean implements Serializable {

    /**
     * hermesId : 901011017910000
     * type : 1000
     * tagName : 满减
     * tagDesc : 满111元减1元
     * tips : 可立减1元
     * totalNum : null
     * discountAmount : 1
     * productPicUrls : null
     */

    private long hermesId;
    private int type;
    private String tagName;
    private String tagDesc;
    private String tips;
    private Object totalNum;
    private int discountAmount;
    private Object productPicUrls;

    public long getHermesId() {
        return hermesId;
    }

    public void setHermesId(long hermesId) {
        this.hermesId = hermesId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagDesc() {
        return tagDesc;
    }

    public void setTagDesc(String tagDesc) {
        this.tagDesc = tagDesc;
    }

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }

    public Object getTotalNum() {
        return totalNum;
    }

    public void setTotalNum(Object totalNum) {
        this.totalNum = totalNum;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(int discountAmount) {
        this.discountAmount = discountAmount;
    }

    public Object getProductPicUrls() {
        return productPicUrls;
    }

    public void setProductPicUrls(Object productPicUrls) {
        this.productPicUrls = productPicUrls;
    }
}
        public void setStoreSummaryHermesList(Object storeSummaryHermesList) {
            this.storeSummaryHermesList = storeSummaryHermesList;
        }

        public double getTotalPaidDeposit() {
            return totalPaidDeposit;
        }

        public void setTotalPaidDeposit(double totalPaidDeposit) {
            this.totalPaidDeposit = totalPaidDeposit;
        }

        public double getTotalFreight() {
            return totalFreight;
        }

        public void setTotalFreight(double totalFreight) {
            this.totalFreight = totalFreight;
        }

        public double getTotalPackageFee() {
            return totalPackageFee;
        }

        public void setTotalPackageFee(double totalPackageFee) {
            this.totalPackageFee = totalPackageFee;
        }

        public List<SubSummaryListBean> getSubSummaryList() {
            return subSummaryList;
        }

        public void setSubSummaryList(List<SubSummaryListBean> subSummaryList) {
            this.subSummaryList = subSummaryList;
        }

        public static class SubSummaryListBean {
            /**
             * weight : 8
             * itemIdSet : ["0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13"]
             * storeMpIdSet : [2410170000000195]
             * subNum : 2
             * subOriginalAmount : 商品总金额99.98
             * subCouponDiscountAmount : 优惠券优惠金额0.0
             * subHermesDiscountAmount :促销优惠金额 0.0
             * subFreight : 运费2.0
             * subPackageFee : 包装费	1.0
             * subOrderAmount :订单合计	 102.98
             * group : 全球购
             */

            private int weight;
            private int subNum;
            private double subOriginalAmount;
            private double subCouponDiscountAmount;
            private double subHermesDiscountAmount;
            private double subFreight;
            private double subPackageFee;
            private double subOrderAmount;
            private String group;
            private List<String> itemIdSet;
            private List<Long> storeMpIdSet;

            public int getWeight() {
                return weight;
            }

            public void setWeight(int weight) {
                this.weight = weight;
            }

            public int getSubNum() {
                return subNum;
            }

            public void setSubNum(int subNum) {
                this.subNum = subNum;
            }

            public double getSubOriginalAmount() {
                return subOriginalAmount;
            }

            public void setSubOriginalAmount(double subOriginalAmount) {
                this.subOriginalAmount = subOriginalAmount;
            }

            public double getSubCouponDiscountAmount() {
                return subCouponDiscountAmount;
            }

            public void setSubCouponDiscountAmount(double subCouponDiscountAmount) {
                this.subCouponDiscountAmount = subCouponDiscountAmount;
            }

            public double getSubHermesDiscountAmount() {
                return subHermesDiscountAmount;
            }

            public void setSubHermesDiscountAmount(double subHermesDiscountAmount) {
                this.subHermesDiscountAmount = subHermesDiscountAmount;
            }

            public double getSubFreight() {
                return subFreight;
            }

            public void setSubFreight(double subFreight) {
                this.subFreight = subFreight;
            }

            public double getSubPackageFee() {
                return subPackageFee;
            }

            public void setSubPackageFee(double subPackageFee) {
                this.subPackageFee = subPackageFee;
            }

            public double getSubOrderAmount() {
                return subOrderAmount;
            }

            public void setSubOrderAmount(double subOrderAmount) {
                this.subOrderAmount = subOrderAmount;
            }

            public String getGroup() {
                return group;
            }

            public void setGroup(String group) {
                this.group = group;
            }

            public List<String> getItemIdSet() {
                return itemIdSet;
            }

            public void setItemIdSet(List<String> itemIdSet) {
                this.itemIdSet = itemIdSet;
            }

            public List<Long> getStoreMpIdSet() {
                return storeMpIdSet;
            }

            public void setStoreMpIdSet(List<Long> storeMpIdSet) {
                this.storeMpIdSet = storeMpIdSet;
            }
        }
    }

    public static class CartStoreListBean {
        /**
         * cartStoreId : 2410170000000004_1
         * storeId : 2410170000000004
         * storeName : 沃尔玛2号店
         * channelCode : 110001
         * distributionStatus : null
         * businessStatus : 1
         * liveStatus : 0
         * o2o : null
         * cartStoreHermesList : [{"cartHermesId":"","itemList":[{"itemId":"0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13","checked":1,"storeMpId":2410170000000195,"typeOfProduct":0,"type":1,"parentId":2410170000000195,"num":2,"chineseName":"大头玫瑰  10支（不含花瓶)","picUrl":"https://ody-offline-product.obs.cn-east-2.myhuaweicloud.com/prod/ouser-web/1729137056032_30.440678491522977_df0fe931-1519-4aa2-b075-10ef12078aa5.jpg","distributionStatus":1,"attr":null,"status":1,"price":49.99,"useVipPrice":false,"vipPrice":null,"estimatePrice":49.99,"hermesPrice":null,"orderStartNum":null,"orderMultipleNum":null,"combineType":null,"combinationGroupList":[],"cartItemMaterialGroupList":null,"packageHermes":null,"presell":null,"secondKill":null,"singleTagList":null,"singleDiscountTagList":[],"optionTagList":null,"overLimitType":null,"limitQuantity":null,"overLimitCanBuy":false,"overLimitPrompt":null,"overLimitQuantity":null,"availableQuantity":null,"invalidatedQuantity":null,"disable":false,"createTime":"2024-11-11 12:17:41","stockNum":11,"overLimitPrice":null,"canCollection":null,"packageType":null,"packagePrice":null,"noGoodsButShow":null,"itemType":0,"frontCategoryIdList":null,"totalWeight":0,"totalAmount":99.98,"optionalDeliveryTypeList":[],"extField1":null,"extField2":null,"bondedWarehouseCode":null,"bondedWarehouseName":null}],"hermesList":[],"giftList":[],"sendGift":false,"exchangeList":null,"createTime":"2024-11-11 12:17:41"}]
         * hasCoupon : 0
         * createTime : 2024-11-11 12:17:41
         * refId : null
         * liveId : null
         * deliveryType : 4
         * deliverDesc : null
         * freight : 2
         * freightDesc : null
         * freightCategoryList : null
         * packageFee : 1.0
         * warehouseCode : 201410170
         * deliveryName : 全球购
         */

        private String cartStoreId;
        private long storeId;
        private String storeName;
        private String channelCode;
        private Object distributionStatus;
        private int businessStatus;
        private int liveStatus;
        private Object o2o;
        private int hasCoupon;
        private String createTime;
        private Object refId;
        private Object liveId;
        private int deliveryType;
        private String deliveryDesc;
        private double freight;
        private int   freightStatus;
        private String freightDesc;
        private String freightTemplateId;
        private long[] freightCategoryList;
        private double packageFee;
        private String warehouseCode;
        private String deliveryName;

        private String totalWeight;
        private String overWeight;

        private List<CartStoreHermesListBean> cartStoreHermesList;

        public String getCartStoreId() {
            return cartStoreId;
        }

        public void setCartStoreId(String cartStoreId) {
            this.cartStoreId = cartStoreId;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getFreightTemplateId() {
            return freightTemplateId;
        }

        public void setFreightTemplateId(String freightTemplateId) {
            this.freightTemplateId = freightTemplateId;
        }

        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getTotalWeight() {
            return totalWeight;
        }

        public void setTotalWeight(String totalWeight) {
            this.totalWeight = totalWeight;
        }

        public String getOverWeight() {
            return overWeight;
        }

        public void setOverWeight(String overWeight) {
            this.overWeight = overWeight;
        }

        public Object getDistributionStatus() {
            return distributionStatus;
        }

        public void setDistributionStatus(Object distributionStatus) {
            this.distributionStatus = distributionStatus;
        }

        public int getBusinessStatus() {
            return businessStatus;
        }

        public void setBusinessStatus(int businessStatus) {
            this.businessStatus = businessStatus;
        }

        public int getLiveStatus() {
            return liveStatus;
        }

        public void setLiveStatus(int liveStatus) {
            this.liveStatus = liveStatus;
        }

        public Object getO2o() {
            return o2o;
        }

        public void setO2o(Object o2o) {
            this.o2o = o2o;
        }

        public int getHasCoupon() {
            return hasCoupon;
        }

        public void setHasCoupon(int hasCoupon) {
            this.hasCoupon = hasCoupon;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public Object getRefId() {
            return refId;
        }

        public void setRefId(Object refId) {
            this.refId = refId;
        }

        public Object getLiveId() {
            return liveId;
        }

        public void setLiveId(Object liveId) {
            this.liveId = liveId;
        }

        public int getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }

        public String getDeliveryDesc() {
            return deliveryDesc;
        }

        public void setDeliveryDesc(String deliveryDesc) {
            this.deliveryDesc = deliveryDesc;
        }

        public double getFreight() {
            return freight;
        }

        public void setFreight(double freight) {
            this.freight = freight;
        }

        public int getFreightStatus() {
            return freightStatus;
        }

        public void setFreightStatus(int freightStatus) {
            this.freightStatus = freightStatus;
        }

        public String getFreightDesc() {
            return freightDesc;
        }

        public void setFreightDesc(String freightDesc) {
            this.freightDesc = freightDesc;
        }

        public long[] getFreightCategoryList() {
            return freightCategoryList;
        }

        public void setFreightCategoryList(long[] freightCategoryList) {
            this.freightCategoryList = freightCategoryList;
        }

        public double getPackageFee() {
            return packageFee;
        }

        public void setPackageFee(double packageFee) {
            this.packageFee = packageFee;
        }

        public String getWarehouseCode() {
            return warehouseCode;
        }

        public void setWarehouseCode(String warehouseCode) {
            this.warehouseCode = warehouseCode;
        }

        public String getDeliveryName() {
            return deliveryName;
        }

        public void setDeliveryName(String deliveryName) {
            this.deliveryName = deliveryName;
        }

        public List<CartStoreHermesListBean> getCartStoreHermesList() {
            return cartStoreHermesList;
        }

        public void setCartStoreHermesList(List<CartStoreHermesListBean> cartStoreHermesList) {
            this.cartStoreHermesList = cartStoreHermesList;
        }

        public static class CartStoreHermesListBean {
            /**
             * cartHermesId :
             * itemList : [{"itemId":"0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13","checked":1,"storeMpId":2410170000000195,"typeOfProduct":0,"type":1,"parentId":2410170000000195,"num":2,"chineseName":"大头玫瑰  10支（不含花瓶)","picUrl":"https://ody-offline-product.obs.cn-east-2.myhuaweicloud.com/prod/ouser-web/1729137056032_30.440678491522977_df0fe931-1519-4aa2-b075-10ef12078aa5.jpg","distributionStatus":1,"attr":null,"status":1,"price":49.99,"useVipPrice":false,"vipPrice":null,"estimatePrice":49.99,"hermesPrice":null,"orderStartNum":null,"orderMultipleNum":null,"combineType":null,"combinationGroupList":[],"cartItemMaterialGroupList":null,"packageHermes":null,"presell":null,"secondKill":null,"singleTagList":null,"singleDiscountTagList":[],"optionTagList":null,"overLimitType":null,"limitQuantity":null,"overLimitCanBuy":false,"overLimitPrompt":null,"overLimitQuantity":null,"availableQuantity":null,"invalidatedQuantity":null,"disable":false,"createTime":"2024-11-11 12:17:41","stockNum":11,"overLimitPrice":null,"canCollection":null,"packageType":null,"packagePrice":null,"noGoodsButShow":null,"itemType":0,"frontCategoryIdList":null,"totalWeight":0,"totalAmount":99.98,"optionalDeliveryTypeList":[],"extField1":null,"extField2":null,"bondedWarehouseCode":null,"bondedWarehouseName":null}]
             * hermesList : []
             * giftList : []
             * sendGift : false
             * exchangeList : null
             * createTime : 2024-11-11 12:17:41
             */

            private String cartHermesId;
            private boolean sendGift;
            private Object exchangeList;
            private String createTime;
            private List<ItemListBean> itemList;
            private List<HermesListBean> hermesList;
            private List<?> giftList;

            public String getCartHermesId() {
                return cartHermesId;
            }

            public void setCartHermesId(String cartHermesId) {
                this.cartHermesId = cartHermesId;
            }

            public boolean isSendGift() {
                return sendGift;
            }

            public void setSendGift(boolean sendGift) {
                this.sendGift = sendGift;
            }

            public Object getExchangeList() {
                return exchangeList;
            }

            public void setExchangeList(Object exchangeList) {
                this.exchangeList = exchangeList;
            }

            public String getCreateTime() {
                return createTime;
            }

            public void setCreateTime(String createTime) {
                this.createTime = createTime;
            }

            public List<ItemListBean> getItemList() {
                return itemList;
            }

            public void setItemList(List<ItemListBean> itemList) {
                this.itemList = itemList;
            }

            public List<HermesListBean> getHermesList() {
                return hermesList;
            }
            public static class HermesListBean implements Serializable {


                /**
                 * hermesId : 901011017910000
                 * type : 1000
                 * subType : 1003
                 * tagName : 满减
                 * tagDesc : 满111元减1元
                 * satisfy : true
                 * satisfyLimit : true
                 * tips : 可立减1元
                 * hasGift : 0
                 * hasExchange : 0
                 * storeMpIds : [2411130000014858,2411130000008557,2411130000008972,2411130000008882]
                 */

                public long hermesId;
                public int type;
                public int subType;
                public String tagName;
                public String tagDesc;
                public boolean satisfy;
                public boolean satisfyLimit;
                public String tips;
                public int hasGift;
                public int hasExchange;
                public List<Long> storeMpIds;

                public long getHermesId() {
                    return hermesId;
                }

                public void setHermesId(long hermesId) {
                    this.hermesId = hermesId;
                }

                public int getType() {
                    return type;
                }

                public void setType(int type) {
                    this.type = type;
                }

                public int getSubType() {
                    return subType;
                }

                public void setSubType(int subType) {
                    this.subType = subType;
                }

                public String getTagName() {
                    return tagName;
                }

                public void setTagName(String tagName) {
                    this.tagName = tagName;
                }

                public String getTagDesc() {
                    return tagDesc;
                }

                public void setTagDesc(String tagDesc) {
                    this.tagDesc = tagDesc;
                }

                public boolean isSatisfy() {
                    return satisfy;
                }

                public void setSatisfy(boolean satisfy) {
                    this.satisfy = satisfy;
                }

                public boolean isSatisfyLimit() {
                    return satisfyLimit;
                }

                public void setSatisfyLimit(boolean satisfyLimit) {
                    this.satisfyLimit = satisfyLimit;
                }

                public String getTips() {
                    return tips;
                }

                public void setTips(String tips) {
                    this.tips = tips;
                }

                public int getHasGift() {
                    return hasGift;
                }

                public void setHasGift(int hasGift) {
                    this.hasGift = hasGift;
                }

                public int getHasExchange() {
                    return hasExchange;
                }

                public void setHasExchange(int hasExchange) {
                    this.hasExchange = hasExchange;
                }

                public List<Long> getStoreMpIds() {
                    return storeMpIds;
                }

                public void setStoreMpIds(List<Long> storeMpIds) {
                    this.storeMpIds = storeMpIds;
                }
            }
            public void setHermesList(List<HermesListBean> hermesList) {
                this.hermesList = hermesList;
            }

            public List<?> getGiftList() {
                return giftList;
            }

            public void setGiftList(List<?> giftList) {
                this.giftList = giftList;
            }

            public static class ItemListBean {
                /**
                 * itemId : 0_ed9e0d3677af4b0d972c48d3ae8f5c13_ed9e0d3677af4b0d972c48d3ae8f5c13
                 * checked : 1
                 * storeMpId : 2410170000000195
                 * typeOfProduct : 0
                 * type : 1
                 * parentId : 2410170000000195
                 * num : 2
                 * chineseName : 大头玫瑰  10支（不含花瓶)
                 * picUrl : https://ody-offline-product.obs.cn-east-2.myhuaweicloud.com/prod/ouser-web/1729137056032_30.440678491522977_df0fe931-1519-4aa2-b075-10ef12078aa5.jpg
                 * distributionStatus : 1
                 * attr : null
                 * status : 1
                 * price : 49.99
                 * useVipPrice : false
                 * vipPrice : null
                 * estimatePrice : 49.99
                 * hermesPrice : null
                 * orderStartNum : null
                 * orderMultipleNum : null
                 * combineType : null
                 * combinationGroupList : []
                 * cartItemMaterialGroupList : null
                 * packageHermes : null
                 * presell : null
                 * secondKill : null
                 * singleTagList : null
                 * singleDiscountTagList : []
                 * optionTagList : null
                 * overLimitType : null
                 * limitQuantity : null
                 * overLimitCanBuy : false
                 * overLimitPrompt : null
                 * overLimitQuantity : null
                 * availableQuantity : null
                 * invalidatedQuantity : null
                 * disable : false
                 * createTime : 2024-11-11 12:17:41
                 * stockNum : 11.0
                 * overLimitPrice : null
                 * canCollection : null
                 * packageType : null
                 * packagePrice : null
                 * noGoodsButShow : null
                 * itemType : 0
                 * frontCategoryIdList : null
                 * totalWeight : 0
                 * totalAmount : 99.98
                 * optionalDeliveryTypeList : []
                 * extField1 : null
                 * extField2 : null
                 * bondedWarehouseCode : null
                 * bondedWarehouseName : null
                 */

                private String itemId;
                private int checked;
                private long storeMpId;
                private int typeOfProduct;
                private int type;
                private long parentId;
                private int num;
                private String max;
                private String chineseName;
                private String picUrl;
                private String reducedAmount;
                private int distributionStatus;
                private Object attr;
                private int status;
                private double price;
                private boolean useVipPrice;
                private Object vipPrice;
                private String estimatePrice;
                private String hermesPrice;
                private Object orderStartNum;
                private Object orderMultipleNum;
                private Object combineType;
                private Object cartItemMaterialGroupList;
                private Object packageHermes;
                private Object presell;
                private Object secondKill;
                private Object singleTagList;
                private Object optionTagList;
                private Object overLimitType;
                private Object limitQuantity;
                private boolean overLimitCanBuy;
                private Object overLimitPrompt;
                private Object overLimitQuantity;
                private Object availableQuantity;
                private Object invalidatedQuantity;
                private boolean disable;
                private String createTime;
                private double stockNum;
                private Object overLimitPrice;
                private Object canCollection;
                private Object packageType;
                private Object packagePrice;
                private Object noGoodsButShow;
                private int itemType;
                private Object frontCategoryIdList;
                private int totalWeight;
                private double totalAmount;
                private Object extField1;
                private Object extField2;
                private Object bondedWarehouseCode;
                private Object bondedWarehouseName;
                private List<?> combinationGroupList;
                private List<?> singleDiscountTagList;
                private List<OptionalDeliveryTypeListBean> optionalDeliveryTypeList;

                public String getItemId() {
                    return itemId;
                }

                public void setItemId(String itemId) {
                    this.itemId = itemId;
                }

                public int getChecked() {
                    return checked;
                }

                public void setChecked(int checked) {
                    this.checked = checked;
                }

                public long getStoreMpId() {
                    return storeMpId;
                }

                public void setStoreMpId(long storeMpId) {
                    this.storeMpId = storeMpId;
                }

                public int getTypeOfProduct() {
                    return typeOfProduct;
                }

                public void setTypeOfProduct(int typeOfProduct) {
                    this.typeOfProduct = typeOfProduct;
                }

                public int getType() {
                    return type;
                }

                public void setType(int type) {
                    this.type = type;
                }

                public long getParentId() {
                    return parentId;
                }

                public void setParentId(long parentId) {
                    this.parentId = parentId;
                }

                public int getNum() {
                    return num;
                }

                public void setNum(int num) {
                    this.num = num;
                }

                public String getMax() {
                    return max;
                }

                public void setMax(String max) {
                    this.max = max;
                }

                public String getChineseName() {
                    return chineseName;
                }

                public void setChineseName(String chineseName) {
                    this.chineseName = chineseName;
                }

                public String getPicUrl() {
                    return picUrl;
                }

                public void setPicUrl(String picUrl) {
                    this.picUrl = picUrl;
                }

                public String getReducedAmount() {
                    return reducedAmount;
                }

                public void setReducedAmount(String reducedAmount) {
                    this.reducedAmount = reducedAmount;
                }

                public int getDistributionStatus() {
                    return distributionStatus;
                }

                public void setDistributionStatus(int distributionStatus) {
                    this.distributionStatus = distributionStatus;
                }

                public Object getAttr() {
                    return attr;
                }

                public void setAttr(Object attr) {
                    this.attr = attr;
                }

                public int getStatus() {
                    return status;
                }

                public void setStatus(int status) {
                    this.status = status;
                }

                public double getPrice() {
                    return price;
                }

                public void setPrice(double price) {
                    this.price = price;
                }

                public boolean isUseVipPrice() {
                    return useVipPrice;
                }

                public void setUseVipPrice(boolean useVipPrice) {
                    this.useVipPrice = useVipPrice;
                }

                public Object getVipPrice() {
                    return vipPrice;
                }

                public void setVipPrice(Object vipPrice) {
                    this.vipPrice = vipPrice;
                }

                public String getEstimatePrice() {
                    return estimatePrice;
                }

                public void setEstimatePrice(String estimatePrice) {
                    this.estimatePrice = estimatePrice;
                }

                public String getHermesPrice() {
                    return hermesPrice;
                }

                public void setHermesPrice(String hermesPrice) {
                    this.hermesPrice = hermesPrice;
                }

                public Object getOrderStartNum() {
                    return orderStartNum;
                }

                public void setOrderStartNum(Object orderStartNum) {
                    this.orderStartNum = orderStartNum;
                }

                public Object getOrderMultipleNum() {
                    return orderMultipleNum;
                }

                public void setOrderMultipleNum(Object orderMultipleNum) {
                    this.orderMultipleNum = orderMultipleNum;
                }

                public Object getCombineType() {
                    return combineType;
                }

                public void setCombineType(Object combineType) {
                    this.combineType = combineType;
                }

                public Object getCartItemMaterialGroupList() {
                    return cartItemMaterialGroupList;
                }

                public void setCartItemMaterialGroupList(Object cartItemMaterialGroupList) {
                    this.cartItemMaterialGroupList = cartItemMaterialGroupList;
                }

                public Object getPackageHermes() {
                    return packageHermes;
                }

                public void setPackageHermes(Object packageHermes) {
                    this.packageHermes = packageHermes;
                }

                public Object getPresell() {
                    return presell;
                }

                public void setPresell(Object presell) {
                    this.presell = presell;
                }

                public Object getSecondKill() {
                    return secondKill;
                }

                public void setSecondKill(Object secondKill) {
                    this.secondKill = secondKill;
                }

                public Object getSingleTagList() {
                    return singleTagList;
                }

                public void setSingleTagList(Object singleTagList) {
                    this.singleTagList = singleTagList;
                }

                public Object getOptionTagList() {
                    return optionTagList;
                }

                public void setOptionTagList(Object optionTagList) {
                    this.optionTagList = optionTagList;
                }

                public Object getOverLimitType() {
                    return overLimitType;
                }

                public void setOverLimitType(Object overLimitType) {
                    this.overLimitType = overLimitType;
                }

                public Object getLimitQuantity() {
                    return limitQuantity;
                }

                public void setLimitQuantity(Object limitQuantity) {
                    this.limitQuantity = limitQuantity;
                }

                public boolean isOverLimitCanBuy() {
                    return overLimitCanBuy;
                }

                public void setOverLimitCanBuy(boolean overLimitCanBuy) {
                    this.overLimitCanBuy = overLimitCanBuy;
                }

                public Object getOverLimitPrompt() {
                    return overLimitPrompt;
                }

                public void setOverLimitPrompt(Object overLimitPrompt) {
                    this.overLimitPrompt = overLimitPrompt;
                }

                public Object getOverLimitQuantity() {
                    return overLimitQuantity;
                }

                public void setOverLimitQuantity(Object overLimitQuantity) {
                    this.overLimitQuantity = overLimitQuantity;
                }

                public Object getAvailableQuantity() {
                    return availableQuantity;
                }

                public void setAvailableQuantity(Object availableQuantity) {
                    this.availableQuantity = availableQuantity;
                }

                public Object getInvalidatedQuantity() {
                    return invalidatedQuantity;
                }

                public void setInvalidatedQuantity(Object invalidatedQuantity) {
                    this.invalidatedQuantity = invalidatedQuantity;
                }

                public boolean isDisable() {
                    return disable;
                }

                public void setDisable(boolean disable) {
                    this.disable = disable;
                }

                public String getCreateTime() {
                    return createTime;
                }

                public void setCreateTime(String createTime) {
                    this.createTime = createTime;
                }

                public double getStockNum() {
                    return stockNum;
                }

                public void setStockNum(double stockNum) {
                    this.stockNum = stockNum;
                }

                public Object getOverLimitPrice() {
                    return overLimitPrice;
                }

                public void setOverLimitPrice(Object overLimitPrice) {
                    this.overLimitPrice = overLimitPrice;
                }

                public Object getCanCollection() {
                    return canCollection;
                }

                public void setCanCollection(Object canCollection) {
                    this.canCollection = canCollection;
                }

                public Object getPackageType() {
                    return packageType;
                }

                public void setPackageType(Object packageType) {
                    this.packageType = packageType;
                }

                public Object getPackagePrice() {
                    return packagePrice;
                }

                public void setPackagePrice(Object packagePrice) {
                    this.packagePrice = packagePrice;
                }

                public Object getNoGoodsButShow() {
                    return noGoodsButShow;
                }

                public void setNoGoodsButShow(Object noGoodsButShow) {
                    this.noGoodsButShow = noGoodsButShow;
                }

                public int getItemType() {
                    return itemType;
                }

                public void setItemType(int itemType) {
                    this.itemType = itemType;
                }

                public Object getFrontCategoryIdList() {
                    return frontCategoryIdList;
                }

                public void setFrontCategoryIdList(Object frontCategoryIdList) {
                    this.frontCategoryIdList = frontCategoryIdList;
                }

                public int getTotalWeight() {
                    return totalWeight;
                }

                public void setTotalWeight(int totalWeight) {
                    this.totalWeight = totalWeight;
                }

                public double getTotalAmount() {
                    return totalAmount;
                }

                public void setTotalAmount(double totalAmount) {
                    this.totalAmount = totalAmount;
                }

                public Object getExtField1() {
                    return extField1;
                }

                public void setExtField1(Object extField1) {
                    this.extField1 = extField1;
                }

                public Object getExtField2() {
                    return extField2;
                }

                public void setExtField2(Object extField2) {
                    this.extField2 = extField2;
                }

                public Object getBondedWarehouseCode() {
                    return bondedWarehouseCode;
                }

                public void setBondedWarehouseCode(Object bondedWarehouseCode) {
                    this.bondedWarehouseCode = bondedWarehouseCode;
                }

                public Object getBondedWarehouseName() {
                    return bondedWarehouseName;
                }

                public void setBondedWarehouseName(Object bondedWarehouseName) {
                    this.bondedWarehouseName = bondedWarehouseName;
                }

                public List<?> getCombinationGroupList() {
                    return combinationGroupList;
                }

                public void setCombinationGroupList(List<?> combinationGroupList) {
                    this.combinationGroupList = combinationGroupList;
                }

                public List<?> getSingleDiscountTagList() {
                    return singleDiscountTagList;
                }

                public void setSingleDiscountTagList(List<?> singleDiscountTagList) {
                    this.singleDiscountTagList = singleDiscountTagList;
                }

                public List<OptionalDeliveryTypeListBean> getOptionalDeliveryTypeList() {
                    return optionalDeliveryTypeList;
                }

                public void setOptionalDeliveryTypeList(List<OptionalDeliveryTypeListBean> optionalDeliveryTypeList) {
                    this.optionalDeliveryTypeList = optionalDeliveryTypeList;
                }

                public class OptionalDeliveryTypeListBean {
                    //    {
//        "deliveryType": 3,
//            "storeMpId": 2411130000008975,
//            "deliveryDesc": "预计最快明天送达",
//            "deliveryName": "全城配"
//    }
                    private int deliveryType;
                    private long storeMpId;
                    private String deliveryDesc;
                    private String deliveryName;

                    public int getDeliveryType() {
                        return deliveryType;
                    }

                    public void setDeliveryType(int deliveryType) {
                        this.deliveryType = deliveryType;
                    }

                    public long getStoreMpId() {
                        return storeMpId;
                    }

                    public void setStoreMpId(long storeMpId) {
                        this.storeMpId = storeMpId;
                    }

                    public String getDeliveryDesc() {
                        return deliveryDesc;
                    }

                    public void setDeliveryDesc(String deliveryDesc) {
                        this.deliveryDesc = deliveryDesc;
                    }

                    public String getDeliveryName() {
                        return deliveryName;
                    }

                    public void setDeliveryName(String deliveryName) {
                        this.deliveryName = deliveryName;
                    }
                }
            }
        }
    }
}
