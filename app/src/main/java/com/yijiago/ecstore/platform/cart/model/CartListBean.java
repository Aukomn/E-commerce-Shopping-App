package com.yijiago.ecstore.platform.cart.model;

import androidx.annotation.DrawableRes;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.pay.bean.OrderVO;
import com.yijiago.ecstore.platform.cart.bean.CartAdSourceItemBean;

import java.util.ArrayList;
import java.util.List;

public class CartListBean {

    private List<MerchantList> merchantList = new ArrayList<>();        // 有效商品
    private List<CartTypePackages> cartTypePackages = new ArrayList<>();        // 有效商品（新的分类）
    private List<MerchantList> outOfCompassList;    // 不在配送范围商品
    private List<MerchantList> expireGrouponPurchaseList;    // 联盛团过期商品
    private List<ProductList> failureProducts;      // 失效商品
    private Summary summary;                        // 已选汇总商品信息合计数据

    public void setFailureProducts(List<ProductList> failureProducts) {
        this.failureProducts = failureProducts;
    }

    public List<ProductList> getFailureProducts() {
        return failureProducts;
    }

    public List<MerchantList> getOutOfCompassList() {
        return outOfCompassList;
    }

    public void setOutOfCompassList(List<MerchantList> outOfCompassList) {
        this.outOfCompassList = outOfCompassList;
    }

    public List<MerchantList> getExpireGrouponPurchaseList() {
        return expireGrouponPurchaseList;
    }

    public void setExpireGrouponPurchaseList(List<MerchantList> expireGrouponPurchaseList) {
        this.expireGrouponPurchaseList = expireGrouponPurchaseList;
    }

    public void setMerchantList(List<MerchantList> merchantList) {
        this.merchantList = merchantList;
    }

    public List<MerchantList> getMerchantList() {
        return merchantList;
    }

    public void setCartTypePackages(List<CartTypePackages> cartTypePackages) {
        this.cartTypePackages = cartTypePackages;
    }

    public List<CartTypePackages> getCartTypePackages() {
        return cartTypePackages;
    }

    public void setSummary(Summary summary) {
        this.summary = summary;
    }

    public Summary getSummary() {
        return summary;
    }

    public static class ProductList {

        private CartListBean.MerchantList shop; // 所属 shop_id

        private List<PropertyTagsBean> propertyTags;    // 规格集合



        private String disabledReason;          // 失效商品文案说明

        private long seriesParentId;    // 商品id

        private double amount;
        private String calculationUnit;
        private int canTrace;
        private int checked;
        private int disabled;
        private boolean gift;
        private int ingredientAmount;
        private String itemId;
        private int itemType;
        private int lackOfStock;
        private long merchantId;
        private String mpCode;
        private long mpId;
        private String name;
        private int num;
        private int objectId;
        private int orderMultiple;
        private int orderStartNum;
        private double originalPrice;
        private int overLimitNum;
        private int limitNum;
        private String picUrl;
        private int preferentialPrice;
        private double price;
        private int productAddAmount;
        private int productAddPriceAmount;
        private int promotionSavedAmount;
        private boolean showPromotionLable;
        private int singlePromotionSavedAmount;
        private int stockNum;
        private int tax;
        private double totalPrice;
        private int type;
        private int typeOfProduct;
        private String url100x100;
        private String url120x120;
        private String url160x160;
        private String url220x220;
        private String url300x300;
        private String url400x400;
        private String url500x500;
        private String url60x60;
        private String url800x800;
        private int vipSavedAmount;
        private String checkProductAttr;//到家商品属性

        private int minPurchaserTurn;//起订量开关：0-关，1-开
        private int multiple;//是否倍量：0-否，1-是
        private int minPurchaseQty;//起订量

        public void setMinPurchaserTurn(int minPurchaserTurn) {
            this.minPurchaserTurn = minPurchaserTurn;
        }

        public int getMinPurchaserTurn() {
            return minPurchaserTurn;
        }

        public void setMultiple(int multiple) {
            this.multiple = multiple;
        }

        public int getMultiple() {
            return multiple;
        }

        public void setMinPurchaseQty(int minPurchaseQty) {
            this.minPurchaseQty = minPurchaseQty;
        }

        public int getMinPurchaseQty() {
            return minPurchaseQty;
        }

        public String getCheckProductAttr() {
            return checkProductAttr;
        }

        public void setCheckProductAttr(String checkProductAttr) {
            this.checkProductAttr = checkProductAttr;
        }


        // 是否选中
        public boolean isChecked() {
            return checked == 1;
        }

        public String getDisabledReason() {
            return disabledReason;
        }

        public void setDisabledReason(String disabledReason) {
            this.disabledReason = disabledReason;
        }

        public boolean isGift() {
            return gift;
        }

        public boolean isShowPromotionLable() {
            return showPromotionLable;
        }

        public CartListBean.MerchantList getShop() {
            return shop;
        }

        public void setShop(CartListBean.MerchantList shop) {
            this.shop = shop;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public double getAmount() {
            return amount;
        }

        public void setCalculationUnit(String calculationUnit) {
            this.calculationUnit = calculationUnit;
        }

        public String getCalculationUnit() {
            return calculationUnit;
        }

        public void setCanTrace(int canTrace) {
            this.canTrace = canTrace;
        }

        public int getCanTrace() {
            return canTrace;
        }

        public void setChecked(int checked) {
            this.checked = checked;
        }

        public int getChecked() {
            return checked;
        }

        public void setDisabled(int disabled) {
            this.disabled = disabled;
        }

        public int getDisabled() {
            return disabled;
        }

        public void setGift(boolean gift) {
            this.gift = gift;
        }

        public boolean getGift() {
            return gift;
        }

        public void setIngredientAmount(int ingredientAmount) {
            this.ingredientAmount = ingredientAmount;
        }

        public int getIngredientAmount() {
            return ingredientAmount;
        }

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }

        public String getItemId() {
            return itemId;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }

        public int getItemType() {
            return itemType;
        }

        public void setLackOfStock(int lackOfStock) {
            this.lackOfStock = lackOfStock;
        }

        public int getLackOfStock() {
            return lackOfStock;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public long getMerchantId() {
            return merchantId;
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

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setNum(int num) {
            this.num = num;
        }

        public int getNum() {
            return num;
        }

        public void setObjectId(int objectId) {
            this.objectId = objectId;
        }

        public int getObjectId() {
            return objectId;
        }

        public void setOrderMultiple(int orderMultiple) {
            this.orderMultiple = orderMultiple;
        }

        public int getOrderMultiple() {
            return orderMultiple;
        }

        public void setOrderStartNum(int orderStartNum) {
            this.orderStartNum = orderStartNum;
        }

        public int getOrderStartNum() {
            return orderStartNum;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public void setOverLimitNum(int overLimitNum) {
            this.overLimitNum = overLimitNum;
        }

        public int getOverLimitNum() {
            return overLimitNum;
        }

        public int getLimitNum() {
            return limitNum;
        }

        public void setLimitNum(int limitNum) {
            this.limitNum = limitNum;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public void setPreferentialPrice(int preferentialPrice) {
            this.preferentialPrice = preferentialPrice;
        }

        public int getPreferentialPrice() {
            return preferentialPrice;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getPrice() {
            return price;
        }

        public void setProductAddAmount(int productAddAmount) {
            this.productAddAmount = productAddAmount;
        }

        public int getProductAddAmount() {
            return productAddAmount;
        }

        public void setProductAddPriceAmount(int productAddPriceAmount) {
            this.productAddPriceAmount = productAddPriceAmount;
        }

        public int getProductAddPriceAmount() {
            return productAddPriceAmount;
        }

        public void setPromotionSavedAmount(int promotionSavedAmount) {
            this.promotionSavedAmount = promotionSavedAmount;
        }

        public int getPromotionSavedAmount() {
            return promotionSavedAmount;
        }

        public void setPropertyTags(List<PropertyTagsBean> propertyTags) {
            this.propertyTags = propertyTags;
        }

        public List<PropertyTagsBean> getPropertyTags() {
            return propertyTags;
        }

        public void setSeriesParentId(long seriesParentId) {
            this.seriesParentId = seriesParentId;
        }

        public long getSeriesParentId() {
            return seriesParentId;
        }

        public void setShowPromotionLable(boolean showPromotionLable) {
            this.showPromotionLable = showPromotionLable;
        }

        public boolean getShowPromotionLable() {
            return showPromotionLable;
        }

        public void setSinglePromotionSavedAmount(int singlePromotionSavedAmount) {
            this.singlePromotionSavedAmount = singlePromotionSavedAmount;
        }

        public int getSinglePromotionSavedAmount() {
            return singlePromotionSavedAmount;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public int getStockNum() {
            return stockNum;
        }

        public void setTax(int tax) {
            this.tax = tax;
        }

        public int getTax() {
            return tax;
        }

        public void setTotalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }

        public int getTypeOfProduct() {
            return typeOfProduct;
        }

        public void setUrl100x100(String url100x100) {
            this.url100x100 = url100x100;
        }

        public String getUrl100x100() {
            return url100x100;
        }

        public void setUrl120x120(String url120x120) {
            this.url120x120 = url120x120;
        }

        public String getUrl120x120() {
            return url120x120;
        }

        public void setUrl160x160(String url160x160) {
            this.url160x160 = url160x160;
        }

        public String getUrl160x160() {
            return url160x160;
        }

        public void setUrl220x220(String url220x220) {
            this.url220x220 = url220x220;
        }

        public String getUrl220x220() {
            return url220x220;
        }

        public void setUrl300x300(String url300x300) {
            this.url300x300 = url300x300;
        }

        public String getUrl300x300() {
            return url300x300;
        }

        public void setUrl400x400(String url400x400) {
            this.url400x400 = url400x400;
        }

        public String getUrl400x400() {
            return url400x400;
        }

        public void setUrl500x500(String url500x500) {
            this.url500x500 = url500x500;
        }

        public String getUrl500x500() {
            return url500x500;
        }

        public void setUrl60x60(String url60x60) {
            this.url60x60 = url60x60;
        }

        public String getUrl60x60() {
            return url60x60;
        }

        public void setUrl800x800(String url800x800) {
            this.url800x800 = url800x800;
        }

        public String getUrl800x800() {
            return url800x800;
        }

        public void setVipSavedAmount(int vipSavedAmount) {
            this.vipSavedAmount = vipSavedAmount;
        }

        public int getVipSavedAmount() {
            return vipSavedAmount;
        }

    }

    /**
     * 合计
     */
    public static class Summary {

        private double amount;                      // 选中的商品的总金额
        private int totalNum;                       // 结算数量(所有选中主品和选中附加品的数量)

        private double discount;                    // 已优惠金额 = 促销优惠金额 + 会员折扣优惠金额
        private double totalDeliveryFee;            // 配送费(运费)

        private double amountAll;                   // 选中未选中的主品和附加品的计算完促销之后总金额
        private double beforeAmount;                // 所有选中主品加选中附加品计算完促销之前的金额，不扣除singlePromotionSavedAmount
        private double beforePromotionAmount;       // 所有选中的参与促销的主品加附加品促销前的金额
        private int beforePromotionTotalNum;        // 所有选中的参与促销的主品加附加品的数量
        private int checkAndUncheckNum;             // mini购物车商家购物车商品数量包括选中和不选择状态
        private int singlePromotionSavedAmount;     // 选中主品的单一促销优惠金额。需要在beforePromotionAmount扣除

        private double vipDiscount;                 //会员折扣，88折为0.88
        private double vipSavedAmount;              //vip会员优惠金额
        private double userPirceSavedTotal;         //权益优惠的总金额

        private double packagingFee;                // 包装费 (购物车未使用此参数,购物车使用上层的 selectedPackagingFee )
        private String cannotCheckoutReason;        //单品不送，未选必选品

        public String getCannotCheckoutReason() {
            return cannotCheckoutReason;
        }

        public void setCannotCheckoutReason(String cannotCheckoutReason) {
            this.cannotCheckoutReason = cannotCheckoutReason;
        }

        public double getPackagingFee() {
            return packagingFee;
        }

        public void setPackagingFee(double packagingFee) {
            this.packagingFee = packagingFee;
        }

        public double getVipDiscount() {
            return vipDiscount;
        }

        public void setVipDiscount(double vipDiscount) {
            this.vipDiscount = vipDiscount;
        }

        public double getVipSavedAmount() {
            return vipSavedAmount;
        }

        public void setVipSavedAmount(double vipSavedAmount) {
            this.vipSavedAmount = vipSavedAmount;
        }

        public double getUserPirceSavedTotal() {
            return userPirceSavedTotal;
        }

        public void setUserPirceSavedTotal(double userPirceSavedTotal) {
            this.userPirceSavedTotal = userPirceSavedTotal;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public int getTotalNum() {
            return totalNum;
        }

        public void setTotalNum(int totalNum) {
            this.totalNum = totalNum;
        }

        public double getDiscount() {
            return discount;
        }

        public void setDiscount(double discount) {
            this.discount = discount;
        }

        public double getTotalDeliveryFee() {
            return totalDeliveryFee;
        }

        public void setTotalDeliveryFee(double totalDeliveryFee) {
            this.totalDeliveryFee = totalDeliveryFee;
        }

        public double getAmountAll() {
            return amountAll;
        }

        public void setAmountAll(double amountAll) {
            this.amountAll = amountAll;
        }

        public double getBeforeAmount() {
            return beforeAmount;
        }

        public void setBeforeAmount(double beforeAmount) {
            this.beforeAmount = beforeAmount;
        }

        public double getBeforePromotionAmount() {
            return beforePromotionAmount;
        }

        public void setBeforePromotionAmount(double beforePromotionAmount) {
            this.beforePromotionAmount = beforePromotionAmount;
        }

        public int getBeforePromotionTotalNum() {
            return beforePromotionTotalNum;
        }

        public void setBeforePromotionTotalNum(int beforePromotionTotalNum) {
            this.beforePromotionTotalNum = beforePromotionTotalNum;
        }

        public int getCheckAndUncheckNum() {
            return checkAndUncheckNum;
        }

        public void setCheckAndUncheckNum(int checkAndUncheckNum) {
            this.checkAndUncheckNum = checkAndUncheckNum;
        }

        public int getSinglePromotionSavedAmount() {
            return singlePromotionSavedAmount;
        }

        public void setSinglePromotionSavedAmount(int singlePromotionSavedAmount) {
            this.singlePromotionSavedAmount = singlePromotionSavedAmount;
        }
    }

    public static class ProductGroups {

        private boolean isAllChoice;            // 自定义参数 - 是否全部选中

        private List<ProductList> productList;  // 商品列表
        private PromotionBean promotion;        // 促销信息
        private Summary summary;

        private int showStoreFlag = 1;         // 是否需要展示店铺名 1展示 (不展示则和上一个店铺无顶部间距)

        private long storeId;                   // 店铺ID

        private int promotionStatus = -1;       // 4联盛团进行中 非4为未开始（已结束不出现在购物车）
        private long startTime;                 // 开始时间
        private long endTime;                   // 结束时间

        private int operateType = -1;           // 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
        //        private int storeStatus = -1;           // 店铺状态(非购物车使用) 0停用 1营业中 2休息
        private int businessState = -1;         // 店铺状态(购物车专用) 1是营业

        private double minPrice;                // 最小起送金额 ???

        private String storeName;

        private boolean storeState;              // 店铺是否正常营业

        private String freeShippingDesc;    //到家运费说明

        private String warehouseName;       // 配仓文案

        public String getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(String warehouseName) {
            this.warehouseName = warehouseName;
        }

        public void setFreeShippingDesc(String freeShippingDesc) {
            this.freeShippingDesc = freeShippingDesc;
        }

        public String getFreeShippingDesc() {
            return freeShippingDesc;
        }

        private int inStoreFlag;//为0就是普通模式，为1是进店模式

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public boolean isStoreState() {
            return storeState;
        }

        public void setStoreState(boolean storeState) {
            this.storeState = storeState;
        }

        public double getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(double minPrice) {
            this.minPrice = minPrice;
        }

        public int getShowStoreFlag() {
            return showStoreFlag;
        }

        public void setShowStoreFlag(int showStoreFlag) {
            this.showStoreFlag = showStoreFlag;
        }

        public int getBusinessState() {
            return businessState;
        }

        public void setBusinessState(int businessState) {
            this.businessState = businessState;
        }

        public int getOperateType() {
            return operateType;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

//        public int getStoreStatus() {
//            return storeStatus;
//        }
//
//        public void setStoreStatus(int storeStatus) {
//            this.storeStatus = storeStatus;
//        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public long getStoreId() {
            return storeId;
        }

        private List<String> giftProductList;

        public boolean isAllChoice() {
            int effectiveSum = 0;
            if (getProductList() != null && getProductList().size() != 0) {
                // 不为0且有数据时，默认选中，如有未选中商品则为false
                isAllChoice = true;
                for (ProductList goodsVO : getProductList()) {
                    if (!goodsVO.isChecked()) {
                        isAllChoice = false;
                    }
                    effectiveSum++;
                }
            }
            return isAllChoice && (effectiveSum != 0);
        }

        public PromotionBean getPromotion() {
            return promotion;
        }

        public void setPromotion(PromotionBean promotion) {
            this.promotion = promotion;
        }

        public void setAllChoice(boolean allChoice) {
            isAllChoice = allChoice;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public int getPromotionStatus() {
            return promotionStatus;
        }

        public void setPromotionStatus(int promotionStatus) {
            this.promotionStatus = promotionStatus;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public void setGiftProductList(List<String> giftProductList) {
            this.giftProductList = giftProductList;
        }

        public List<String> getGiftProductList() {
            return giftProductList;
        }

        public void setProductList(List<ProductList> productList) {
            this.productList = productList;
        }

        public List<ProductList> getProductList() {
            return productList;
        }

        public void setSummary(Summary summary) {
            this.summary = summary;
        }

        public Summary getSummary() {
            return summary;
        }
    }

    public static class CartTypePackages {
        private List<MerchantList> merchantList;
        public void setMerchantList(List<MerchantList> merchantList) {
            this.merchantList = merchantList;
        }

        public List<MerchantList> getMerchantList() {
            return merchantList;
        }

    }

    public static class MerchantList {

        private List<ProductGroups> productGroups;  // 店铺列表

        private int channelType = -1;       // 最外层类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
        private int channelFlag = -1;       // 1为连胜团
        private int operateType = -1;       // 店铺类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
        private int storeStatus = -1;       // 店铺状态 0停用 1营业中 2休息
        private int deliveryScopeFlag = -1; // 配送范围状态 0超出范围

        private double selectedProductAmount;       // 起送金额差距 ( >0 代表还不足最低起送值)

        private String warehouseName;       // 配仓文案

        private String bgColor;             // 背景色
        private String fontColor;           // 字体色
        private String iconText;            // 文案

        private String merchantName;        // 全球购 - 右侧文案
        private String promotionName;       // 联盛团 - 右侧文案

        private double selectedPackagingFee;                // 包装费

        private long promotionId;           // 活动id ???
        private long storeId;               // 店铺id ???

        private boolean isOutOfCompass = false; // 自定义参数 - 不在配送范围商品
        private boolean isExpireGroupon = false; // 自定义参数 - 联盛团过期商品
        private boolean isFailure = false;      // 自定义参数 - 失效商品
        private boolean isShowChannelType = false;      // 自定义参数 - 显示商家类型头部
        private boolean isShowPromotion = false;      // 自定义参数 - 显示团期类型头部

        private String merchantIconUrl;
        private long merchantId;
        private int merchantType;
        private List<ProductList> productList;
        private String storeName;
        private Summary summary;

        private int groupType; //团类型 0 自提团 1快递团 2服务团

        private CartAdSourceItemBean cartAdSourceItemBean;

        public CartAdSourceItemBean getCartAdSourceItemBean() {
            return cartAdSourceItemBean;
        }

        public void setCartAdSourceItemBean(CartAdSourceItemBean cartAdSourceItemBean) {
            this.cartAdSourceItemBean = cartAdSourceItemBean;
        }

        public String getCartType(){
            if(channelType == 0){
                return "超市到家";
            } else if (channelType == 1) {
                return "精选商城";
            } else if (channelType == 2) {
                return "全球购";
            } else if (channelType == 5) {
                return "联盛团";
            }
            return "";
        }

        public String getCartTypeColor(){
            if(channelType == 0){
                return "#ffFF2942";
            } else if (channelType == 1) {
                return "#ff03C4CB";
            } else if (channelType == 2) {
                return "#ff222222";
            } else if (channelType == 5) {
                return "#ffE88427";
            }
            return "";
        }

        @DrawableRes
        public int getCartTypeBg() {
            if(channelType == 0){
                return R.drawable.bg_cart_top_type;
            } else if (channelType == 1) {
                return R.drawable.bg_cart_top_type_e5f7f7;
            } else if (channelType == 2) {
                return R.drawable.bg_cart_top_type_fff6e7;
            } else if (channelType == 5) {
                return R.drawable.bg_cart_top_type_f9f1ea;
            }
            return R.drawable.bg_cart_top_type;
        }

        @DrawableRes
        public int getCartTypeCheck() {
            if(channelType == 0){
                return R.drawable.tick_selector;
            } else if (channelType == 1) {
                return R.drawable.tick_selector_blue;
            } else if (channelType == 2) {
                return R.drawable.tick_selector_black;
            } else if (channelType == 5) {
                return R.drawable.tick_selector_yellow;
            }
            return R.drawable.tick_selector;
        }

        // 是否是"不在配送范围商品"
        public boolean isOutOfCompass() {
            return isOutOfCompass;
        }

        public void setOutOfCompass(boolean outOfCompass) {
            isOutOfCompass = outOfCompass;
        }

        // 是否是"联盛团过期商品"
        public boolean isExpireGroupon() {
            return isExpireGroupon;
        }

        public void setIsExpireGroupon(boolean expireGroupon) {
            isExpireGroupon = expireGroupon;
        }

        // 是否是"失效商品"
        public boolean isFailure() {
            return isFailure;
        }

        public void setFailure(boolean failure) {
            isFailure = failure;
        }

        // 是否显示商家头部
        public boolean isShowChannelType() {
            return isShowChannelType;
        }

        public void setIsShowChannelType(boolean isShowChannelType) {
            this.isShowChannelType = isShowChannelType;
        }

        public boolean isShowPromotion() {
            return isShowPromotion;
        }

        public void setIsShowPromotion(boolean isShowPromotion) {
            this.isShowPromotion = isShowPromotion;
        }

        public double getSelectedPackagingFee() {
            return selectedPackagingFee;
        }

        public void setSelectedPackagingFee(double selectedPackagingFee) {
            this.selectedPackagingFee = selectedPackagingFee;
        }

        public double getSelectedProductAmount() {
            return selectedProductAmount;
        }

        public void setSelectedProductAmount(double selectedProductAmount) {
            this.selectedProductAmount = selectedProductAmount;
        }

        public int getChannelType() {
            return channelType;
        }

        public void setChannelType(int channelType) {
            this.channelType = channelType;
        }

        public int getChannelFlag() {
            return channelFlag;
        }

        public void setChannelFlag(int channelFlag) {
            this.channelFlag = channelFlag;
        }

        public String getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(String warehouseName) {
            this.warehouseName = warehouseName;
        }

        public String getPromotionName() {
            return promotionName;
        }

        public void setPromotionName(String promotionName) {
            this.promotionName = promotionName;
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

        public void setMerchantIconUrl(String merchantIconUrl) {
            this.merchantIconUrl = merchantIconUrl;
        }

        public String getMerchantIconUrl() {
            return merchantIconUrl;
        }

        public int getDeliveryScopeFlag() {
            return deliveryScopeFlag;
        }

        public void setDeliveryScopeFlag(int deliveryScopeFlag) {
            this.deliveryScopeFlag = deliveryScopeFlag;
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

        public void setMerchantType(int merchantType) {
            this.merchantType = merchantType;
        }

        public int getMerchantType() {
            return merchantType;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public int getOperateType() {
            return operateType;
        }

        public int getStoreStatus() {
            return storeStatus;
        }

        public void setStoreStatus(int storeStatus) {
            this.storeStatus = storeStatus;
        }

        public void setProductGroups(List<ProductGroups> productGroups) {
            this.productGroups = productGroups;
        }

        public List<ProductGroups> getProductGroups() {
            return productGroups;
        }

        public void setProductList(List<ProductList> productList) {
            this.productList = productList;
        }

        public List<ProductList> getProductList() {
            return productList;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public long getPromotionId() {
            return promotionId;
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

        public void setSummary(Summary summary) {
            this.summary = summary;
        }

        public Summary getSummary() {
            return summary;
        }

        public int getGroupType() {
            return groupType;
        }

        public void setGroupType(int groupType) {
            this.groupType = groupType;
        }
    }

    public static class PropertyTagsBean {

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    // 促销数据
    public static class PromotionBean {

        // 注释这部分好像是后面带s Promotions 的数据结构 , 不知道什么用
//        private String iconTxt;                 // 文字
//
//        private int checkType;                  // 是否选中促销,备用字段
//        private int countdown;                  // 秒杀倒计时
//        private String description;             // 促销文描,备用字段
//        private int frontPromotionType;         // 前台促销类型。目前只有买赠1007有值
//        private String iconUrl;                 // 图标
//        private long id;                        // 促销ID
//        private double price;                   // 促销价
//        private double promotionSavedAmount;    // 促销优惠金额，目前是第X件Y折的促销优惠
//        private String title;                   // 促销标题,备用字段
//        private int type;                       // 促销类型

        private int promotionType;              // 促销类型
        private String promIconText;            // 标识文字
        private String displayName;             // 标识右侧文字说明
        private String promTips;                // 去凑单

        private List<Long> mainMpIds;
        private String promIconUrl;
        private int conditionType;
        private int isReachCondition;
        private int needMoney;
        private boolean flag;
        private long promotionId;
        private long promotionRuleId;
        private int savedAmount;

        public int getConditionType() {
            return conditionType;
        }

        public void setConditionType(int conditionType) {
            this.conditionType = conditionType;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public boolean isFlag() {
            return flag;
        }

        public void setFlag(boolean flag) {
            this.flag = flag;
        }

        public int getIsReachCondition() {
            return isReachCondition;
        }

        public void setIsReachCondition(int isReachCondition) {
            this.isReachCondition = isReachCondition;
        }

        public List<Long> getMainMpIds() {
            return mainMpIds;
        }

        public void setMainMpIds(List<Long> mainMpIds) {
            this.mainMpIds = mainMpIds;
        }

        public int getNeedMoney() {
            return needMoney;
        }

        public void setNeedMoney(int needMoney) {
            this.needMoney = needMoney;
        }

        public String getPromIconText() {
            return promIconText;
        }

        public void setPromIconText(String promIconText) {
            this.promIconText = promIconText;
        }

        public String getPromIconUrl() {
            return promIconUrl;
        }

        public void setPromIconUrl(String promIconUrl) {
            this.promIconUrl = promIconUrl;
        }

        public String getPromTips() {
            return promTips;
        }

        public void setPromTips(String promTips) {
            this.promTips = promTips;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public long getPromotionRuleId() {
            return promotionRuleId;
        }

        public void setPromotionRuleId(long promotionRuleId) {
            this.promotionRuleId = promotionRuleId;
        }

        public int getPromotionType() {
            return promotionType;
        }

        public void setPromotionType(int promotionType) {
            this.promotionType = promotionType;
        }

        public int getSavedAmount() {
            return savedAmount;
        }

        public void setSavedAmount(int savedAmount) {
            this.savedAmount = savedAmount;
        }
    }

}
