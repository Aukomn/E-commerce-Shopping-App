package cn.walmart.app.wemorder.order.platform.bean2;

import java.util.List;

import cn.walmart.app.wemother.checkout.bean.CheckoutBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;

public class Children {

    private long userId;
    private String cashier;
    private String cashierName;
    private long orderId;
    private long storeId;
    private String storeName;
    private String walmartCode;
    private WalmartCheckoutBean.StoreInfo storeInfo;
    private int deliveryType;
    private long merchantId;
    private String channelCode;
    private List<CheckoutBean.MpList> mpList;
    private int freight;
    private int freightDiscount;
    private int freightAmount;
    private List<Long> freightMpIds;
    private boolean freeShipping;
    private String freeShippingList;
    private String withoutFreeShippingSkuList;
    private String usedHermesList;
    private int additionalAmount;
    private int packageAmount;
    private double productOriginalAmount;
    private double totalAmount;
    private double orderAmount;
    private double finalAmount;
    private String children;
    private String ignoreChildrenOnSummary;
    private String givePointList;
    private String userCoupon;
    private String userReferral;
    private String userPoint;
    private String userCommission;
    private String userGiftCard;
    private WalmartCheckoutBean.DeliveryMode deliveryMode;
    private WalmartCheckoutBean.DeliveryInfo deliveryInfo;
    private CheckoutBean.ReceiveAddress receiveAddress;
    private WalmartCheckoutBean.OrderConfig orderConfig;
    private String invoice;
    private String sessionId;
    private String note;
    private String payType;
    private String payTypeList;
    private String orderCode;
    private String flowCode;
    private WalmartCheckoutBean.InvoiceConfigVO invoiceConfigVO;
    private List<String> couponShareList;
    private List<String> referralShareList;
    private int couponShare;
    private int referralShare;
    private WalmartCheckoutBean.PointShare pointShare;
    private int commissionAmount;
    private int giftCardAmount;
    private int pickupCardAmount;
    private int businessType;
    private int activityPlatform;
    private String giftCardCode;
    private int orderWeight;
    private String taxAmount;
    private int hermesAmount;
    private int exchangeHermesAmount;
    private int num;
    private String bargainOrderId;
    private String groupBuyId;
    private String communityGroupHermesId;
    private String hermesName;
    private String hermesSubType;
    private String salesmanId;
    private String salesmanName;
    private String agentShareCode;
    private boolean sendGift;
    private String extField1;
    private String extField2;
    private String extField3;
    private String extField4;
    private String extField5;
    private String currency;
    private String currencyName;
    private int currencyRate;
    private String currencySymbol;
    private String hermesOrderCode;
    private WalmartCheckoutBean.Distribution distribution;
    private String needTotalPoint;
    private String needTotalPrice;
    private String pointPriceType;
    private boolean consolidatedSettlement;
    private String selfLiftingId;
    private String identityCardName;
    private String identityCardNumber;
    private String extInfo;
    private String leakGoodsMap;
    private String payGatewayList;
    private WalmartCheckoutBean.SpecifyLocation specifyLocation;
    private String frightSummary;
    private String packageFeeSummary;
    private String groupBuyCode;
    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getUserId() {
        return userId;
    }

    public void setCashier(String cashier) {
        this.cashier = cashier;
    }
    public String getCashier() {
        return cashier;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }
    public String getCashierName() {
        return cashierName;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }
    public long getOrderId() {
        return orderId;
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

    public void setWalmartCode(String walmartCode) {
        this.walmartCode = walmartCode;
    }
    public String getWalmartCode() {
        return walmartCode;
    }

    public void setStoreInfo(WalmartCheckoutBean.StoreInfo storeInfo) {
        this.storeInfo = storeInfo;
    }
    public WalmartCheckoutBean.StoreInfo getStoreInfo() {
        return storeInfo;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }
    public int getDeliveryType() {
        return deliveryType;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }
    public long getMerchantId() {
        return merchantId;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }
    public String getChannelCode() {
        return channelCode;
    }

    public void setMpList(List<CheckoutBean.MpList> mpList) {
        this.mpList = mpList;
    }
    public List<CheckoutBean.MpList> getMpList() {
        return mpList;
    }

    public void setFreight(int freight) {
        this.freight = freight;
    }
    public int getFreight() {
        return freight;
    }

    public void setFreightDiscount(int freightDiscount) {
        this.freightDiscount = freightDiscount;
    }
    public int getFreightDiscount() {
        return freightDiscount;
    }

    public void setFreightAmount(int freightAmount) {
        this.freightAmount = freightAmount;
    }
    public int getFreightAmount() {
        return freightAmount;
    }

    public void setFreightMpIds(List<Long> freightMpIds) {
        this.freightMpIds = freightMpIds;
    }
    public List<Long> getFreightMpIds() {
        return freightMpIds;
    }

    public void setFreeShipping(boolean freeShipping) {
        this.freeShipping = freeShipping;
    }
    public boolean getFreeShipping() {
        return freeShipping;
    }

    public void setFreeShippingList(String freeShippingList) {
        this.freeShippingList = freeShippingList;
    }
    public String getFreeShippingList() {
        return freeShippingList;
    }

    public void setWithoutFreeShippingSkuList(String withoutFreeShippingSkuList) {
        this.withoutFreeShippingSkuList = withoutFreeShippingSkuList;
    }
    public String getWithoutFreeShippingSkuList() {
        return withoutFreeShippingSkuList;
    }

    public void setUsedHermesList(String usedHermesList) {
        this.usedHermesList = usedHermesList;
    }
    public String getUsedHermesList() {
        return usedHermesList;
    }

    public void setAdditionalAmount(int additionalAmount) {
        this.additionalAmount = additionalAmount;
    }
    public int getAdditionalAmount() {
        return additionalAmount;
    }

    public void setPackageAmount(int packageAmount) {
        this.packageAmount = packageAmount;
    }
    public int getPackageAmount() {
        return packageAmount;
    }

    public void setProductOriginalAmount(double productOriginalAmount) {
        this.productOriginalAmount = productOriginalAmount;
    }
    public double getProductOriginalAmount() {
        return productOriginalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public double getTotalAmount() {
        return totalAmount;
    }

    public void setOrderAmount(double orderAmount) {
        this.orderAmount = orderAmount;
    }
    public double getOrderAmount() {
        return orderAmount;
    }

    public void setFinalAmount(double finalAmount) {
        this.finalAmount = finalAmount;
    }
    public double getFinalAmount() {
        return finalAmount;
    }

    public void setChildren(String children) {
        this.children = children;
    }
    public String getChildren() {
        return children;
    }

    public void setIgnoreChildrenOnSummary(String ignoreChildrenOnSummary) {
        this.ignoreChildrenOnSummary = ignoreChildrenOnSummary;
    }
    public String getIgnoreChildrenOnSummary() {
        return ignoreChildrenOnSummary;
    }


    public void setGivePointList(String givePointList) {
        this.givePointList = givePointList;
    }
    public String getGivePointList() {
        return givePointList;
    }

    public void setUserCoupon(String userCoupon) {
        this.userCoupon = userCoupon;
    }
    public String getUserCoupon() {
        return userCoupon;
    }

    public void setUserReferral(String userReferral) {
        this.userReferral = userReferral;
    }
    public String getUserReferral() {
        return userReferral;
    }

    public void setUserPoint(String userPoint) {
        this.userPoint = userPoint;
    }
    public String getUserPoint() {
        return userPoint;
    }

    public void setUserCommission(String userCommission) {
        this.userCommission = userCommission;
    }
    public String getUserCommission() {
        return userCommission;
    }

    public void setUserGiftCard(String userGiftCard) {
        this.userGiftCard = userGiftCard;
    }
    public String getUserGiftCard() {
        return userGiftCard;
    }

    public void setDeliveryMode(WalmartCheckoutBean.DeliveryMode deliveryMode) {
        this.deliveryMode = deliveryMode;
    }
    public WalmartCheckoutBean.DeliveryMode getDeliveryMode() {
        return deliveryMode;
    }

    public void setDeliveryInfo(WalmartCheckoutBean.DeliveryInfo deliveryInfo) {
        this.deliveryInfo = deliveryInfo;
    }
    public WalmartCheckoutBean.DeliveryInfo getDeliveryInfo() {
        return deliveryInfo;
    }

    public void setReceiveAddress(CheckoutBean.ReceiveAddress receiveAddress) {
        this.receiveAddress = receiveAddress;
    }
    public CheckoutBean.ReceiveAddress getReceiveAddress() {
        return receiveAddress;
    }

    public void setOrderConfig(WalmartCheckoutBean.OrderConfig orderConfig) {
        this.orderConfig = orderConfig;
    }
    public WalmartCheckoutBean.OrderConfig getOrderConfig() {
        return orderConfig;
    }

    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }
    public String getInvoice() {
        return invoice;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    public String getSessionId() {
        return sessionId;
    }

    public void setNote(String note) {
        this.note = note;
    }
    public String getNote() {
        return note;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }
    public String getPayType() {
        return payType;
    }

    public void setPayTypeList(String payTypeList) {
        this.payTypeList = payTypeList;
    }
    public String getPayTypeList() {
        return payTypeList;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    public String getOrderCode() {
        return orderCode;
    }

    public void setFlowCode(String flowCode) {
        this.flowCode = flowCode;
    }
    public String getFlowCode() {
        return flowCode;
    }

    public void setInvoiceConfigVO(WalmartCheckoutBean.InvoiceConfigVO invoiceConfigVO) {
        this.invoiceConfigVO = invoiceConfigVO;
    }
    public WalmartCheckoutBean.InvoiceConfigVO getInvoiceConfigVO() {
        return invoiceConfigVO;
    }

    public void setCouponShareList(List<String> couponShareList) {
        this.couponShareList = couponShareList;
    }
    public List<String> getCouponShareList() {
        return couponShareList;
    }

    public void setReferralShareList(List<String> referralShareList) {
        this.referralShareList = referralShareList;
    }
    public List<String> getReferralShareList() {
        return referralShareList;
    }

    public void setCouponShare(int couponShare) {
        this.couponShare = couponShare;
    }
    public int getCouponShare() {
        return couponShare;
    }

    public void setReferralShare(int referralShare) {
        this.referralShare = referralShare;
    }
    public int getReferralShare() {
        return referralShare;
    }

    public void setPointShare(WalmartCheckoutBean.PointShare pointShare) {
        this.pointShare = pointShare;
    }
    public WalmartCheckoutBean.PointShare getPointShare() {
        return pointShare;
    }

    public void setCommissionAmount(int commissionAmount) {
        this.commissionAmount = commissionAmount;
    }
    public int getCommissionAmount() {
        return commissionAmount;
    }

    public void setGiftCardAmount(int giftCardAmount) {
        this.giftCardAmount = giftCardAmount;
    }
    public int getGiftCardAmount() {
        return giftCardAmount;
    }

    public void setPickupCardAmount(int pickupCardAmount) {
        this.pickupCardAmount = pickupCardAmount;
    }
    public int getPickupCardAmount() {
        return pickupCardAmount;
    }

    public void setBusinessType(int businessType) {
        this.businessType = businessType;
    }
    public int getBusinessType() {
        return businessType;
    }

    public void setActivityPlatform(int activityPlatform) {
        this.activityPlatform = activityPlatform;
    }
    public int getActivityPlatform() {
        return activityPlatform;
    }

    public void setGiftCardCode(String giftCardCode) {
        this.giftCardCode = giftCardCode;
    }
    public String getGiftCardCode() {
        return giftCardCode;
    }

    public void setOrderWeight(int orderWeight) {
        this.orderWeight = orderWeight;
    }
    public int getOrderWeight() {
        return orderWeight;
    }

    public void setTaxAmount(String taxAmount) {
        this.taxAmount = taxAmount;
    }
    public String getTaxAmount() {
        return taxAmount;
    }

    public void setHermesAmount(int hermesAmount) {
        this.hermesAmount = hermesAmount;
    }
    public int getHermesAmount() {
        return hermesAmount;
    }

    public void setExchangeHermesAmount(int exchangeHermesAmount) {
        this.exchangeHermesAmount = exchangeHermesAmount;
    }
    public int getExchangeHermesAmount() {
        return exchangeHermesAmount;
    }

    public void setNum(int num) {
        this.num = num;
    }
    public int getNum() {
        return num;
    }

    public void setBargainOrderId(String bargainOrderId) {
        this.bargainOrderId = bargainOrderId;
    }
    public String getBargainOrderId() {
        return bargainOrderId;
    }

    public void setGroupBuyId(String groupBuyId) {
        this.groupBuyId = groupBuyId;
    }
    public String getGroupBuyId() {
        return groupBuyId;
    }

    public void setCommunityGroupHermesId(String communityGroupHermesId) {
        this.communityGroupHermesId = communityGroupHermesId;
    }
    public String getCommunityGroupHermesId() {
        return communityGroupHermesId;
    }

    public void setHermesName(String hermesName) {
        this.hermesName = hermesName;
    }
    public String getHermesName() {
        return hermesName;
    }

    public void setHermesSubType(String hermesSubType) {
        this.hermesSubType = hermesSubType;
    }
    public String getHermesSubType() {
        return hermesSubType;
    }

    public void setSalesmanId(String salesmanId) {
        this.salesmanId = salesmanId;
    }
    public String getSalesmanId() {
        return salesmanId;
    }

    public void setSalesmanName(String salesmanName) {
        this.salesmanName = salesmanName;
    }
    public String getSalesmanName() {
        return salesmanName;
    }

    public void setAgentShareCode(String agentShareCode) {
        this.agentShareCode = agentShareCode;
    }
    public String getAgentShareCode() {
        return agentShareCode;
    }

    public void setSendGift(boolean sendGift) {
        this.sendGift = sendGift;
    }
    public boolean getSendGift() {
        return sendGift;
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

    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public String getCurrency() {
        return currency;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }
    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyRate(int currencyRate) {
        this.currencyRate = currencyRate;
    }
    public int getCurrencyRate() {
        return currencyRate;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }
    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setHermesOrderCode(String hermesOrderCode) {
        this.hermesOrderCode = hermesOrderCode;
    }
    public String getHermesOrderCode() {
        return hermesOrderCode;
    }

    public void setDistribution(WalmartCheckoutBean.Distribution distribution) {
        this.distribution = distribution;
    }
    public WalmartCheckoutBean.Distribution getDistribution() {
        return distribution;
    }

    public void setNeedTotalPoint(String needTotalPoint) {
        this.needTotalPoint = needTotalPoint;
    }
    public String getNeedTotalPoint() {
        return needTotalPoint;
    }

    public void setNeedTotalPrice(String needTotalPrice) {
        this.needTotalPrice = needTotalPrice;
    }
    public String getNeedTotalPrice() {
        return needTotalPrice;
    }

    public void setPointPriceType(String pointPriceType) {
        this.pointPriceType = pointPriceType;
    }
    public String getPointPriceType() {
        return pointPriceType;
    }

    public void setConsolidatedSettlement(boolean consolidatedSettlement) {
        this.consolidatedSettlement = consolidatedSettlement;
    }
    public boolean getConsolidatedSettlement() {
        return consolidatedSettlement;
    }

    public void setSelfLiftingId(String selfLiftingId) {
        this.selfLiftingId = selfLiftingId;
    }
    public String getSelfLiftingId() {
        return selfLiftingId;
    }

    public void setIdentityCardName(String identityCardName) {
        this.identityCardName = identityCardName;
    }
    public String getIdentityCardName() {
        return identityCardName;
    }

    public void setIdentityCardNumber(String identityCardNumber) {
        this.identityCardNumber = identityCardNumber;
    }
    public String getIdentityCardNumber() {
        return identityCardNumber;
    }

    public void setExtInfo(String extInfo) {
        this.extInfo = extInfo;
    }
    public String getExtInfo() {
        return extInfo;
    }

    public void setLeakGoodsMap(String leakGoodsMap) {
        this.leakGoodsMap = leakGoodsMap;
    }
    public String getLeakGoodsMap() {
        return leakGoodsMap;
    }

    public void setPayGatewayList(String payGatewayList) {
        this.payGatewayList = payGatewayList;
    }
    public String getPayGatewayList() {
        return payGatewayList;
    }

    public void setSpecifyLocation(WalmartCheckoutBean.SpecifyLocation specifyLocation) {
        this.specifyLocation = specifyLocation;
    }
    public WalmartCheckoutBean.SpecifyLocation getSpecifyLocation() {
        return specifyLocation;
    }

    public void setFrightSummary(String frightSummary) {
        this.frightSummary = frightSummary;
    }
    public String getFrightSummary() {
        return frightSummary;
    }

    public void setPackageFeeSummary(String packageFeeSummary) {
        this.packageFeeSummary = packageFeeSummary;
    }
    public String getPackageFeeSummary() {
        return packageFeeSummary;
    }

    public void setGroupBuyCode(String groupBuyCode) {
        this.groupBuyCode = groupBuyCode;
    }
    public String getGroupBuyCode() {
        return groupBuyCode;
    }

}
