package cn.walmart.app.wemother.checkout.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

import cn.walmart.app.wemorder.order.platform.bean2.PayGatewayListBean;

public class WalmartCheckoutBean implements Parcelable {

    private long userId;
    private String cashier;
    private String cashierName;
    private long orderId;
    private long storeId;
    private String storeName;
    private long merchantId;
    private String channelCode;
    private List<MpList> mpList;

    private List<SplitOrderInformation> mpListSplitOrder;
    private int freight;
    private int freightDiscount;
    private double freightAmount;
    private List<Long> freightMpIds;
    private boolean freeShipping;
    private String freeShippingList;
    private String withoutFreeShippingSkuList;
    private String usedHermesList;
    private int additionalAmount;
    private double packageAmount;
    private double productOriginalAmount;
    private double totalAmount;
    private double orderAmount;
    private double finalAmount;
    private List<WalmartCheckoutBean> children;
    private String giftList;
    private List<String> exchangeList;
    private String givePointList;
    private UserCoupon userCoupon;
    private UserReferral userReferral;
    private UserPoint userPoint;
    private String userCommission;
    private UserGiftCard userGiftCard;
    private DeliveryMode deliveryMode;
    private List<DeliveryList> deliveryList;
    private ReceiveAddress receiveAddress;
    private OrderConfig orderConfig;
    private String invoice;
    private String sessionId;
    private String note;
    private PayType payType;
    private List<PayTypeList> payTypeList;
    private String orderCode;
    private String flowCode;
    private InvoiceConfigVO invoiceConfigVO;
    private List<String> couponShareList;
    private List<String> referralShareList;
    private double couponShare;
    private int referralShare;
    private PointShare pointShare;
    private int commissionAmount;
    private int giftCardAmount;
    private int pickupCardAmount;
    private int businessType;
    private int activityPlatform;
    private String giftCardCode;
    private String orderWeight;
    private String taxAmount;
    private double hermesAmount;
    private double exchangeHermesAmount;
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
    private Distribution distribution;
    private String needTotalPoint;
    private String needTotalPrice;
    private String pointPriceType;
    private boolean consolidatedSettlement;
    private boolean ignoreChildrenOnSummary;
    private String splitOrderComment;
    private String selfLiftingId;
    private String groupBuyCode;

    private int deliveryType;

    private int totalNum;

    private double totalSavedAmount;

    public WalmartCheckoutBean(){}

    private SpecifyLocation specifyLocation;

    private StoreInfo storeInfo;

    private int hasNotSupportReturnPolicy;

    private PackageFeeSummary packageFeeSummary;
    private FrightSummary frightSummary;

    public void setPackageFeeSummary(PackageFeeSummary packageFeeSummary) {
        this.packageFeeSummary = packageFeeSummary;
    }
    public PackageFeeSummary getPackageFeeSummary() {
        return packageFeeSummary;
    }

    public void setFrightSummary(FrightSummary frightSummary) {
        this.frightSummary = frightSummary;
    }
    public FrightSummary getFrightSummary() {
        return frightSummary;
    }

    protected WalmartCheckoutBean(Parcel in) {
        userId = in.readLong();
        cashier = in.readString();
        cashierName = in.readString();
        orderId = in.readLong();
        storeId = in.readLong();
        storeName = in.readString();
        merchantId = in.readLong();
        channelCode = in.readString();
        freight = in.readInt();
        freightDiscount = in.readInt();
        freightAmount = in.readDouble();
        freeShipping = in.readByte() != 0;
        freeShippingList = in.readString();
        withoutFreeShippingSkuList = in.readString();
        usedHermesList = in.readString();
        additionalAmount = in.readInt();
        packageAmount = in.readDouble();
        productOriginalAmount = in.readDouble();
        totalAmount = in.readDouble();
        orderAmount = in.readDouble();
        finalAmount = in.readDouble();
        children = in.createTypedArrayList(WalmartCheckoutBean.CREATOR);
        giftList = in.readString();
        exchangeList = in.createStringArrayList();
        givePointList = in.readString();
        userCommission = in.readString();
        invoice = in.readString();
        sessionId = in.readString();
        note = in.readString();
        orderCode = in.readString();
        flowCode = in.readString();
        couponShareList = in.createStringArrayList();
        referralShareList = in.createStringArrayList();
        couponShare = in.readDouble();
        referralShare = in.readInt();
        commissionAmount = in.readInt();
        giftCardAmount = in.readInt();
        pickupCardAmount = in.readInt();
        hasNotSupportReturnPolicy = in.readInt();
        businessType = in.readInt();
        activityPlatform = in.readInt();
        giftCardCode = in.readString();
        orderWeight = in.readString();
        taxAmount = in.readString();
        hermesAmount = in.readDouble();
        exchangeHermesAmount = in.readDouble();
        num = in.readInt();
        bargainOrderId = in.readString();
        groupBuyId = in.readString();
        communityGroupHermesId = in.readString();
        hermesName = in.readString();
        hermesSubType = in.readString();
        salesmanId = in.readString();
        salesmanName = in.readString();
        agentShareCode = in.readString();
        sendGift = in.readByte() != 0;
        extField1 = in.readString();
        extField2 = in.readString();
        extField3 = in.readString();
        extField4 = in.readString();
        extField5 = in.readString();
        currency = in.readString();
        currencyName = in.readString();
        currencyRate = in.readInt();
        currencySymbol = in.readString();
        hermesOrderCode = in.readString();
        needTotalPoint = in.readString();
        needTotalPrice = in.readString();
        pointPriceType = in.readString();
        splitOrderComment = in.readString();
        consolidatedSettlement = in.readByte() != 0;
        ignoreChildrenOnSummary = in.readByte() != 0;
        selfLiftingId = in.readString();
        groupBuyCode = in.readString();
        deliveryType = in.readInt();
        totalNum = in.readInt();
        totalSavedAmount = in.readDouble();
        //this.receiveAddress = in.readParcelable(ReceiveAddress.class.getClassLoader());
    }

    public static final Creator<WalmartCheckoutBean> CREATOR = new Creator<WalmartCheckoutBean>() {
        @Override
        public WalmartCheckoutBean createFromParcel(Parcel in) {
            return new WalmartCheckoutBean(in);
        }

        @Override
        public WalmartCheckoutBean[] newArray(int size) {
            return new WalmartCheckoutBean[size];
        }
    };

    public void setStoreInfo(StoreInfo storeInfo) {
        this.storeInfo = storeInfo;
    }
    public StoreInfo getStoreInfo() {
        return storeInfo;
    }

    public void setSpecifyLocation(SpecifyLocation specifyLocation) {
        this.specifyLocation = specifyLocation;
    }
    public SpecifyLocation getSpecifyLocation() {
        return specifyLocation;
    }

    public void setTotalSavedAmount(double totalSavedAmount) {
        this.totalSavedAmount = totalSavedAmount;
    }

    public double getTotalSavedAmount() {
        return totalSavedAmount;
    }

    public void setTotalNum(int totalNum) {
        this.totalNum = totalNum;
    }

    public int getTotalNum() {
        return totalNum;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }
    public int getDeliveryType() {
        return deliveryType;
    }

    private List<PayGatewayListBean.PayGatewayList> payGatewayList;

    private DeliveryInfo deliveryInfo;

    private String leakGoodsMap;

    public void setLeakGoodsMap(String leakGoodsMap) {
        this.leakGoodsMap = leakGoodsMap;
    }
    public String getLeakGoodsMap() {
        return leakGoodsMap;
    }

    public void setDeliveryInfo(DeliveryInfo deliveryInfo) {
        this.deliveryInfo = deliveryInfo;
    }
    public DeliveryInfo getDeliveryInfo() {
        return deliveryInfo;
    }
    public void setPayGatewayList(List<PayGatewayListBean.PayGatewayList> payGatewayList) {
        this.payGatewayList = payGatewayList;
    }
    public List<PayGatewayListBean.PayGatewayList> getPayGatewayList() {
        return payGatewayList;
    }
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

    public void setMpList(List<MpList> mpList) {
        this.mpList = mpList;
    }
    public List<MpList> getMpList() {
        return mpList;
    }

    public void setMpListSplitOrder(List<SplitOrderInformation> mpListSplitOrder) {
        this.mpListSplitOrder = mpListSplitOrder;
    }
    public List<SplitOrderInformation> getMpListSplitOrder() {
        return mpListSplitOrder;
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

    public void setFreightAmount(double freightAmount) {
        this.freightAmount = freightAmount;
    }
    public double getFreightAmount() {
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

    public void setPackageAmount(double packageAmount) {
        this.packageAmount = packageAmount;
    }
    public double getPackageAmount() {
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

    public void setChildren(List<WalmartCheckoutBean> children) {
        this.children = children;
    }
    public List<WalmartCheckoutBean> getChildren() {
        return children;
    }

    public void setGiftList(String giftList) {
        this.giftList = giftList;
    }
    public String getGiftList() {
        return giftList;
    }

    public void setExchangeList(List<String> exchangeList) {
        this.exchangeList = exchangeList;
    }
    public List<String> getExchangeList() {
        return exchangeList;
    }

    public void setGivePointList(String givePointList) {
        this.givePointList = givePointList;
    }
    public String getGivePointList() {
        return givePointList;
    }

    public void setUserCoupon(UserCoupon userCoupon) {
        this.userCoupon = userCoupon;
    }
    public UserCoupon getUserCoupon() {
        return userCoupon;
    }

    public void setUserReferral(UserReferral userReferral) {
        this.userReferral = userReferral;
    }
    public UserReferral getUserReferral() {
        return userReferral;
    }

    public void setUserPoint(UserPoint userPoint) {
        this.userPoint = userPoint;
    }
    public UserPoint getUserPoint() {
        return userPoint;
    }

    public void setUserCommission(String userCommission) {
        this.userCommission = userCommission;
    }
    public String getUserCommission() {
        return userCommission;
    }

    public void setUserGiftCard(UserGiftCard userGiftCard) {
        this.userGiftCard = userGiftCard;
    }
    public UserGiftCard getUserGiftCard() {
        return userGiftCard;
    }

    public void setDeliveryMode(DeliveryMode deliveryMode) {
        this.deliveryMode = deliveryMode;
    }
    public DeliveryMode getDeliveryMode() {
        return deliveryMode;
    }

    public void setDeliveryList(List<DeliveryList> deliveryList) {
        this.deliveryList = deliveryList;
    }
    public List<DeliveryList> getDeliveryList() {
        return deliveryList;
    }

    public void setReceiveAddress(ReceiveAddress receiveAddress) {
        this.receiveAddress = receiveAddress;
    }
    public ReceiveAddress getReceiveAddress() {
        return receiveAddress;
    }

    public void setOrderConfig(OrderConfig orderConfig) {
        this.orderConfig = orderConfig;
    }
    public OrderConfig getOrderConfig() {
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

    public void setPayType(PayType payType) {
        this.payType = payType;
    }
    public PayType getPayType() {
        return payType;
    }

    public void setPayTypeList(List<PayTypeList> payTypeList) {
        this.payTypeList = payTypeList;
    }
    public List<PayTypeList> getPayTypeList() {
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

    public void setInvoiceConfigVO(InvoiceConfigVO invoiceConfigVO) {
        this.invoiceConfigVO = invoiceConfigVO;
    }
    public InvoiceConfigVO getInvoiceConfigVO() {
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

    public void setCouponShare(double couponShare) {
        this.couponShare = couponShare;
    }
    public double getCouponShare() {
        return couponShare;
    }

    public void setReferralShare(int referralShare) {
        this.referralShare = referralShare;
    }
    public int getReferralShare() {
        return referralShare;
    }

    public void setPointShare(PointShare pointShare) {
        this.pointShare = pointShare;
    }
    public PointShare getPointShare() {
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

    public void setHasNotSupportReturnPolicy(int hasNotSupportReturnPolicy) {
        this.hasNotSupportReturnPolicy = hasNotSupportReturnPolicy;
    }
    public int getHasNotSupportReturnPolicy() {
        return hasNotSupportReturnPolicy;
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

    public void setOrderWeight(String orderWeight) {
        this.orderWeight = orderWeight;
    }
    public String getOrderWeight() {
        return orderWeight;
    }

    public void setTaxAmount(String taxAmount) {
        this.taxAmount = taxAmount;
    }
    public String getTaxAmount() {
        return taxAmount;
    }

    public void setHermesAmount(double hermesAmount) {
        this.hermesAmount = hermesAmount;
    }
    public double getHermesAmount() {
        return hermesAmount;
    }

    public void setExchangeHermesAmount(double exchangeHermesAmount) {
        this.exchangeHermesAmount = exchangeHermesAmount;
    }
    public double getExchangeHermesAmount() {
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

    public void setDistribution(Distribution distribution) {
        this.distribution = distribution;
    }
    public Distribution getDistribution() {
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

    public void setSplitOrderComment(String splitOrderComment) {
        this.splitOrderComment = splitOrderComment;
    }
    public String getSplitOrderComment() {
        return splitOrderComment;
    }

    public void setConsolidatedSettlement(boolean consolidatedSettlement) {
        this.consolidatedSettlement = consolidatedSettlement;
    }
    public boolean getConsolidatedSettlement() {
        return consolidatedSettlement;
    }

    public void setIgnoreChildrenOnSummary(boolean ignoreChildrenOnSummary) {
        this.ignoreChildrenOnSummary = ignoreChildrenOnSummary;
    }
    public boolean getIgnoreChildrenOnSummary() {
        return ignoreChildrenOnSummary;
    }

    public void setSelfLiftingId(String selfLiftingId) {
        this.selfLiftingId = selfLiftingId;
    }
    public String getSelfLiftingId() {
        return selfLiftingId;
    }

    public void setGroupBuyCode(String groupBuyCode) {
        this.groupBuyCode = groupBuyCode;
    }
    public String getGroupBuyCode() {
        return groupBuyCode;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(userId);
        parcel.writeString(cashier);
        parcel.writeString(cashierName);
        parcel.writeLong(orderId);
        parcel.writeLong(storeId);
        parcel.writeString(storeName);
        parcel.writeLong(merchantId);
        parcel.writeString(channelCode);
        parcel.writeInt(freight);
        parcel.writeInt(freightDiscount);
        parcel.writeDouble(freightAmount);
        parcel.writeByte((byte) (freeShipping ? 1 : 0));
        parcel.writeString(freeShippingList);
        parcel.writeString(withoutFreeShippingSkuList);
        parcel.writeString(usedHermesList);
        parcel.writeInt(additionalAmount);
        parcel.writeDouble(packageAmount);
        parcel.writeDouble(productOriginalAmount);
        parcel.writeDouble(totalAmount);
        parcel.writeDouble(orderAmount);
        parcel.writeDouble(finalAmount);
        parcel.writeTypedList(children);
        parcel.writeString(giftList);
        parcel.writeStringList(exchangeList);
        parcel.writeString(givePointList);
        parcel.writeString(userCommission);
        parcel.writeString(invoice);
        parcel.writeString(sessionId);
        parcel.writeString(note);
        parcel.writeString(orderCode);
        parcel.writeString(flowCode);
        parcel.writeStringList(couponShareList);
        parcel.writeStringList(referralShareList);
        parcel.writeDouble(couponShare);
        parcel.writeInt(referralShare);
        parcel.writeInt(commissionAmount);
        parcel.writeInt(giftCardAmount);
        parcel.writeInt(pickupCardAmount);
        parcel.writeInt(hasNotSupportReturnPolicy);
        parcel.writeInt(businessType);
        parcel.writeInt(activityPlatform);
        parcel.writeString(giftCardCode);
        parcel.writeString(orderWeight);
        parcel.writeString(taxAmount);
        parcel.writeDouble(hermesAmount);
        parcel.writeDouble(exchangeHermesAmount);
        parcel.writeInt(num);
        parcel.writeString(bargainOrderId);
        parcel.writeString(groupBuyId);
        parcel.writeString(communityGroupHermesId);
        parcel.writeString(hermesName);
        parcel.writeString(hermesSubType);
        parcel.writeString(salesmanId);
        parcel.writeString(salesmanName);
        parcel.writeString(agentShareCode);
        parcel.writeByte((byte) (sendGift ? 1 : 0));
        parcel.writeString(extField1);
        parcel.writeString(extField2);
        parcel.writeString(extField3);
        parcel.writeString(extField4);
        parcel.writeString(extField5);
        parcel.writeString(currency);
        parcel.writeString(currencyName);
        parcel.writeInt(currencyRate);
        parcel.writeString(currencySymbol);
        parcel.writeString(hermesOrderCode);
        parcel.writeString(needTotalPoint);
        parcel.writeString(needTotalPrice);
        parcel.writeString(pointPriceType);
        parcel.writeString(splitOrderComment);
        parcel.writeByte((byte) (consolidatedSettlement ? 1 : 0));
        parcel.writeByte((byte) (ignoreChildrenOnSummary ? 1 : 0));
        parcel.writeString(selfLiftingId);
        parcel.writeString(groupBuyCode);
        parcel.writeInt(deliveryType);
        parcel.writeInt(totalNum);
        parcel.writeDouble(totalSavedAmount);
        //parcel.writeParcelable(this.receiveAddress, i);
    }

    public static class VirtualPays {

        private String type;
        private double actualPayAmount;
        private int discount;
        private boolean modified;
        public void setType(String type) {
            this.type = type;
        }
        public String getType() {
            return type;
        }

        public void setActualPayAmount(double actualPayAmount) {
            this.actualPayAmount = actualPayAmount;
        }
        public double getActualPayAmount() {
            return actualPayAmount;
        }

        public void setDiscount(int discount) {
            this.discount = discount;
        }
        public int getDiscount() {
            return discount;
        }

        public void setModified(boolean modified) {
            this.modified = modified;
        }
        public boolean getModified() {
            return modified;
        }

    }

    public static class MpList {

        private long orderId;
        private long merchantId;
        private String brandId;
        private long categoryId;
        private long storeMpId;
        private long mpId;
        private long storeId;
        private String mpCode;
        private String mpName;
        private String picUrl;
        private int num;
        private String packagingFee;
        private String packageNum;
        private double packageAmount;
        private int productGrossWeight;
        private String productVolume;
        private String freightTemplateId;
        private double salePrice;
        private int productPriceMarket;
        private int purchasePriceWithTax;
        private double salePriceTax;
        private double finalPrice;
        private double totalAmount;
        private double finalAmount;
        private int warehouseId;
        private int type;
        private int typeOfProduct;
        private int warehouseType;
        private String supplierId;
        private String groupMpId;
        private String groupMpNum;
        private String groupMpCode;
        private String groupMpName;
        private String seriesParentId;
        private String seriesParentMpId;
        private String seriesProductCode;
        private String salePriceUnitType;
        private String saleAttributes;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String needPoint;
        private int isDropShipping;
        private String barCode;
        private int allowUseStoreCoupon;
        private int allowUsePlatformCoupon;
        private int allowUseReferral;
        private int allowUsePoint;
        private int allowUseCommission;
        private int allowUseGiftCard;
        private String isVatInvoice;
        private int isInvoice;
        private List<String> couponShareList;
        private int couponShare;
        private String referralShare;
        private String pointShare;
        private int commissionAmount;
        private int giftCardAmount;
        private double hermesAmount;
        private String usedCouponCodes;
        private String usedReferralCodes;
        private List<VirtualPays> virtualPays;
        private String itemType;
        private String vipPrice;
        private String hermesPrice;
        private String comboPrice;
        private String needPrice;
        private String needTotalPoint;
        private String needTotalPrice;
        private String pointTotalNum;
        private String pointExchangeNum;
        private String pointPriceType;
        private String pointDateType;
        private String pointStartDate;
        private String pointEndDate;
        private double productAmount;
        private int additionalAmount;
        private int isCombo;
        private String shadowUniqueKey;
        private String combineType;
        private String groupId;
        private String groupLevel;
        private String groupName;
        private String children;
        private List<String> ingredientList;
        private String mainHermesId;
        private String mainHermesStageId;
        private String mainHermesType;
        private String mainHermesSubType;
        private String mainHermesPriceTag;
        private List<String> usedHermesList;
        private String giftCardCode;
        private String orderCode;
        private String serviceDate;
        private String serviceTimeStart;
        private String serviceTimeEnd;
        private String expiryTime;
        private String liveId;
        private String traceCodes;
        private String presell;
        private String attributeList;
        private String refId;
        private boolean sendGift;
        private String soItemId;
        private String itemId;
        private double basePrice;
        private boolean useVipPrice;
        private String availableQuantity;
        private String invalidatedQuantity;
        private String scaleAmount;
        private boolean original;
        private String shareCombineProductOriginalAmount;
        private List<String> combinationGroupList;
        private double productOriginalAmount;
        private int returnPolicy = -1;
        public void setReturnPolicy(int returnPolicy) {
            this.returnPolicy = returnPolicy;
        }
        public int getReturnPolicy() {
            return returnPolicy;
        }
        public void setOrderId(long orderId) {
            this.orderId = orderId;
        }
        public long getOrderId() {
            return orderId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setBrandId(String brandId) {
            this.brandId = brandId;
        }
        public String getBrandId() {
            return brandId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }
        public long getCategoryId() {
            return categoryId;
        }

        public void setStoreMpId(long storeMpId) {
            this.storeMpId = storeMpId;
        }
        public long getStoreMpId() {
            return storeMpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setMpCode(String mpCode) {
            this.mpCode = mpCode;
        }
        public String getMpCode() {
            return mpCode;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
        }
        public String getMpName() {
            return mpName;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }
        public String getPicUrl() {
            return picUrl;
        }

        public void setNum(int num) {
            this.num = num;
        }
        public int getNum() {
            return num;
        }

        public void setPackagingFee(String packagingFee) {
            this.packagingFee = packagingFee;
        }
        public String getPackagingFee() {
            return packagingFee;
        }

        public void setPackageNum(String packageNum) {
            this.packageNum = packageNum;
        }
        public String getPackageNum() {
            return packageNum;
        }

        public void setPackageAmount(double packageAmount) {
            this.packageAmount = packageAmount;
        }
        public double getPackageAmount() {
            return packageAmount;
        }

        public void setProductGrossWeight(int productGrossWeight) {
            this.productGrossWeight = productGrossWeight;
        }
        public int getProductGrossWeight() {
            return productGrossWeight;
        }

        public void setProductVolume(String productVolume) {
            this.productVolume = productVolume;
        }
        public String getProductVolume() {
            return productVolume;
        }

        public void setFreightTemplateId(String freightTemplateId) {
            this.freightTemplateId = freightTemplateId;
        }
        public String getFreightTemplateId() {
            return freightTemplateId;
        }

        public void setSalePrice(double salePrice) {
            this.salePrice = salePrice;
        }
        public double getSalePrice() {
            return salePrice;
        }

        public void setProductPriceMarket(int productPriceMarket) {
            this.productPriceMarket = productPriceMarket;
        }
        public int getProductPriceMarket() {
            return productPriceMarket;
        }

        public void setPurchasePriceWithTax(int purchasePriceWithTax) {
            this.purchasePriceWithTax = purchasePriceWithTax;
        }
        public int getPurchasePriceWithTax() {
            return purchasePriceWithTax;
        }

        public void setSalePriceTax(double salePriceTax) {
            this.salePriceTax = salePriceTax;
        }
        public double getSalePriceTax() {
            return salePriceTax;
        }

        public void setFinalPrice(double finalPrice) {
            this.finalPrice = finalPrice;
        }
        public double getFinalPrice() {
            return finalPrice;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }
        public double getTotalAmount() {
            return totalAmount;
        }

        public void setFinalAmount(double finalAmount) {
            this.finalAmount = finalAmount;
        }
        public double getFinalAmount() {
            return finalAmount;
        }

        public void setWarehouseId(int warehouseId) {
            this.warehouseId = warehouseId;
        }
        public int getWarehouseId() {
            return warehouseId;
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

        public void setWarehouseType(int warehouseType) {
            this.warehouseType = warehouseType;
        }
        public int getWarehouseType() {
            return warehouseType;
        }

        public void setSupplierId(String supplierId) {
            this.supplierId = supplierId;
        }
        public String getSupplierId() {
            return supplierId;
        }

        public void setGroupMpId(String groupMpId) {
            this.groupMpId = groupMpId;
        }
        public String getGroupMpId() {
            return groupMpId;
        }

        public void setGroupMpNum(String groupMpNum) {
            this.groupMpNum = groupMpNum;
        }
        public String getGroupMpNum() {
            return groupMpNum;
        }

        public void setGroupMpCode(String groupMpCode) {
            this.groupMpCode = groupMpCode;
        }
        public String getGroupMpCode() {
            return groupMpCode;
        }

        public void setGroupMpName(String groupMpName) {
            this.groupMpName = groupMpName;
        }
        public String getGroupMpName() {
            return groupMpName;
        }

        public void setSeriesParentId(String seriesParentId) {
            this.seriesParentId = seriesParentId;
        }
        public String getSeriesParentId() {
            return seriesParentId;
        }

        public void setSeriesParentMpId(String seriesParentMpId) {
            this.seriesParentMpId = seriesParentMpId;
        }
        public String getSeriesParentMpId() {
            return seriesParentMpId;
        }

        public void setSeriesProductCode(String seriesProductCode) {
            this.seriesProductCode = seriesProductCode;
        }
        public String getSeriesProductCode() {
            return seriesProductCode;
        }

        public void setSalePriceUnitType(String salePriceUnitType) {
            this.salePriceUnitType = salePriceUnitType;
        }
        public String getSalePriceUnitType() {
            return salePriceUnitType;
        }

        public void setSaleAttributes(String saleAttributes) {
            this.saleAttributes = saleAttributes;
        }
        public String getSaleAttributes() {
            return saleAttributes;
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

        public void setNeedPoint(String needPoint) {
            this.needPoint = needPoint;
        }
        public String getNeedPoint() {
            return needPoint;
        }

        public void setIsDropShipping(int isDropShipping) {
            this.isDropShipping = isDropShipping;
        }
        public int getIsDropShipping() {
            return isDropShipping;
        }

        public void setBarCode(String barCode) {
            this.barCode = barCode;
        }
        public String getBarCode() {
            return barCode;
        }

        public void setAllowUseStoreCoupon(int allowUseStoreCoupon) {
            this.allowUseStoreCoupon = allowUseStoreCoupon;
        }
        public int getAllowUseStoreCoupon() {
            return allowUseStoreCoupon;
        }

        public void setAllowUsePlatformCoupon(int allowUsePlatformCoupon) {
            this.allowUsePlatformCoupon = allowUsePlatformCoupon;
        }
        public int getAllowUsePlatformCoupon() {
            return allowUsePlatformCoupon;
        }

        public void setAllowUseReferral(int allowUseReferral) {
            this.allowUseReferral = allowUseReferral;
        }
        public int getAllowUseReferral() {
            return allowUseReferral;
        }

        public void setAllowUsePoint(int allowUsePoint) {
            this.allowUsePoint = allowUsePoint;
        }
        public int getAllowUsePoint() {
            return allowUsePoint;
        }

        public void setAllowUseCommission(int allowUseCommission) {
            this.allowUseCommission = allowUseCommission;
        }
        public int getAllowUseCommission() {
            return allowUseCommission;
        }

        public void setAllowUseGiftCard(int allowUseGiftCard) {
            this.allowUseGiftCard = allowUseGiftCard;
        }
        public int getAllowUseGiftCard() {
            return allowUseGiftCard;
        }

        public void setIsVatInvoice(String isVatInvoice) {
            this.isVatInvoice = isVatInvoice;
        }
        public String getIsVatInvoice() {
            return isVatInvoice;
        }

        public void setIsInvoice(int isInvoice) {
            this.isInvoice = isInvoice;
        }
        public int getIsInvoice() {
            return isInvoice;
        }

        public void setCouponShareList(List<String> couponShareList) {
            this.couponShareList = couponShareList;
        }
        public List<String> getCouponShareList() {
            return couponShareList;
        }

        public void setCouponShare(int couponShare) {
            this.couponShare = couponShare;
        }
        public int getCouponShare() {
            return couponShare;
        }

        public void setReferralShare(String referralShare) {
            this.referralShare = referralShare;
        }
        public String getReferralShare() {
            return referralShare;
        }

        public void setPointShare(String pointShare) {
            this.pointShare = pointShare;
        }
        public String getPointShare() {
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

        public void setHermesAmount(double hermesAmount) {
            this.hermesAmount = hermesAmount;
        }
        public double getHermesAmount() {
            return hermesAmount;
        }

        public void setUsedCouponCodes(String usedCouponCodes) {
            this.usedCouponCodes = usedCouponCodes;
        }
        public String getUsedCouponCodes() {
            return usedCouponCodes;
        }

        public void setUsedReferralCodes(String usedReferralCodes) {
            this.usedReferralCodes = usedReferralCodes;
        }
        public String getUsedReferralCodes() {
            return usedReferralCodes;
        }

        public void setVirtualPays(List<VirtualPays> virtualPays) {
            this.virtualPays = virtualPays;
        }
        public List<VirtualPays> getVirtualPays() {
            return virtualPays;
        }

        public void setItemType(String itemType) {
            this.itemType = itemType;
        }
        public String getItemType() {
            return itemType;
        }

        public void setVipPrice(String vipPrice) {
            this.vipPrice = vipPrice;
        }
        public String getVipPrice() {
            return vipPrice;
        }

        public void setHermesPrice(String hermesPrice) {
            this.hermesPrice = hermesPrice;
        }
        public String getHermesPrice() {
            return hermesPrice;
        }

        public void setComboPrice(String comboPrice) {
            this.comboPrice = comboPrice;
        }
        public String getComboPrice() {
            return comboPrice;
        }

        public void setNeedPrice(String needPrice) {
            this.needPrice = needPrice;
        }
        public String getNeedPrice() {
            return needPrice;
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

        public void setPointTotalNum(String pointTotalNum) {
            this.pointTotalNum = pointTotalNum;
        }
        public String getPointTotalNum() {
            return pointTotalNum;
        }

        public void setPointExchangeNum(String pointExchangeNum) {
            this.pointExchangeNum = pointExchangeNum;
        }
        public String getPointExchangeNum() {
            return pointExchangeNum;
        }

        public void setPointPriceType(String pointPriceType) {
            this.pointPriceType = pointPriceType;
        }
        public String getPointPriceType() {
            return pointPriceType;
        }

        public void setPointDateType(String pointDateType) {
            this.pointDateType = pointDateType;
        }
        public String getPointDateType() {
            return pointDateType;
        }

        public void setPointStartDate(String pointStartDate) {
            this.pointStartDate = pointStartDate;
        }
        public String getPointStartDate() {
            return pointStartDate;
        }

        public void setPointEndDate(String pointEndDate) {
            this.pointEndDate = pointEndDate;
        }
        public String getPointEndDate() {
            return pointEndDate;
        }

        public void setProductAmount(double productAmount) {
            this.productAmount = productAmount;
        }
        public double getProductAmount() {
            return productAmount;
        }

        public void setAdditionalAmount(int additionalAmount) {
            this.additionalAmount = additionalAmount;
        }
        public int getAdditionalAmount() {
            return additionalAmount;
        }

        public void setIsCombo(int isCombo) {
            this.isCombo = isCombo;
        }
        public int getIsCombo() {
            return isCombo;
        }

        public void setShadowUniqueKey(String shadowUniqueKey) {
            this.shadowUniqueKey = shadowUniqueKey;
        }
        public String getShadowUniqueKey() {
            return shadowUniqueKey;
        }

        public void setCombineType(String combineType) {
            this.combineType = combineType;
        }
        public String getCombineType() {
            return combineType;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }
        public String getGroupId() {
            return groupId;
        }

        public void setGroupLevel(String groupLevel) {
            this.groupLevel = groupLevel;
        }
        public String getGroupLevel() {
            return groupLevel;
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName;
        }
        public String getGroupName() {
            return groupName;
        }

        public void setChildren(String children) {
            this.children = children;
        }
        public String getChildren() {
            return children;
        }

        public void setIngredientList(List<String> ingredientList) {
            this.ingredientList = ingredientList;
        }
        public List<String> getIngredientList() {
            return ingredientList;
        }

        public void setMainHermesId(String mainHermesId) {
            this.mainHermesId = mainHermesId;
        }
        public String getMainHermesId() {
            return mainHermesId;
        }

        public void setMainHermesStageId(String mainHermesStageId) {
            this.mainHermesStageId = mainHermesStageId;
        }
        public String getMainHermesStageId() {
            return mainHermesStageId;
        }

        public void setMainHermesType(String mainHermesType) {
            this.mainHermesType = mainHermesType;
        }
        public String getMainHermesType() {
            return mainHermesType;
        }

        public void setMainHermesSubType(String mainHermesSubType) {
            this.mainHermesSubType = mainHermesSubType;
        }
        public String getMainHermesSubType() {
            return mainHermesSubType;
        }

        public void setMainHermesPriceTag(String mainHermesPriceTag) {
            this.mainHermesPriceTag = mainHermesPriceTag;
        }
        public String getMainHermesPriceTag() {
            return mainHermesPriceTag;
        }

        public void setUsedHermesList(List<String> usedHermesList) {
            this.usedHermesList = usedHermesList;
        }
        public List<String> getUsedHermesList() {
            return usedHermesList;
        }

        public void setGiftCardCode(String giftCardCode) {
            this.giftCardCode = giftCardCode;
        }
        public String getGiftCardCode() {
            return giftCardCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setServiceDate(String serviceDate) {
            this.serviceDate = serviceDate;
        }
        public String getServiceDate() {
            return serviceDate;
        }

        public void setServiceTimeStart(String serviceTimeStart) {
            this.serviceTimeStart = serviceTimeStart;
        }
        public String getServiceTimeStart() {
            return serviceTimeStart;
        }

        public void setServiceTimeEnd(String serviceTimeEnd) {
            this.serviceTimeEnd = serviceTimeEnd;
        }
        public String getServiceTimeEnd() {
            return serviceTimeEnd;
        }

        public void setExpiryTime(String expiryTime) {
            this.expiryTime = expiryTime;
        }
        public String getExpiryTime() {
            return expiryTime;
        }

        public void setLiveId(String liveId) {
            this.liveId = liveId;
        }
        public String getLiveId() {
            return liveId;
        }

        public void setTraceCodes(String traceCodes) {
            this.traceCodes = traceCodes;
        }
        public String getTraceCodes() {
            return traceCodes;
        }

        public void setPresell(String presell) {
            this.presell = presell;
        }
        public String getPresell() {
            return presell;
        }

        public void setAttributeList(String attributeList) {
            this.attributeList = attributeList;
        }
        public String getAttributeList() {
            return attributeList;
        }

        public void setRefId(String refId) {
            this.refId = refId;
        }
        public String getRefId() {
            return refId;
        }

        public void setSendGift(boolean sendGift) {
            this.sendGift = sendGift;
        }
        public boolean getSendGift() {
            return sendGift;
        }

        public void setSoItemId(String soItemId) {
            this.soItemId = soItemId;
        }
        public String getSoItemId() {
            return soItemId;
        }

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }
        public String getItemId() {
            return itemId;
        }

        public void setBasePrice(double basePrice) {
            this.basePrice = basePrice;
        }
        public double getBasePrice() {
            return basePrice;
        }

        public void setUseVipPrice(boolean useVipPrice) {
            this.useVipPrice = useVipPrice;
        }
        public boolean getUseVipPrice() {
            return useVipPrice;
        }

        public void setAvailableQuantity(String availableQuantity) {
            this.availableQuantity = availableQuantity;
        }
        public String getAvailableQuantity() {
            return availableQuantity;
        }

        public void setInvalidatedQuantity(String invalidatedQuantity) {
            this.invalidatedQuantity = invalidatedQuantity;
        }
        public String getInvalidatedQuantity() {
            return invalidatedQuantity;
        }

        public void setScaleAmount(String scaleAmount) {
            this.scaleAmount = scaleAmount;
        }
        public String getScaleAmount() {
            return scaleAmount;
        }

        public void setOriginal(boolean original) {
            this.original = original;
        }
        public boolean getOriginal() {
            return original;
        }

        public void setShareCombineProductOriginalAmount(String shareCombineProductOriginalAmount) {
            this.shareCombineProductOriginalAmount = shareCombineProductOriginalAmount;
        }
        public String getShareCombineProductOriginalAmount() {
            return shareCombineProductOriginalAmount;
        }

        public void setCombinationGroupList(List<String> combinationGroupList) {
            this.combinationGroupList = combinationGroupList;
        }
        public List<String> getCombinationGroupList() {
            return combinationGroupList;
        }

        public void setProductOriginalAmount(double productOriginalAmount) {
            this.productOriginalAmount = productOriginalAmount;
        }
        public double getProductOriginalAmount() {
            return productOriginalAmount;
        }

    }

    public static class UserCoupon {

        private double discountAmount;
        private int isAvailable;
        private int checkedNum;
        private int availableNum;
        private int inValidNum;
        private List<CouponList> couponList;
        public void setDiscountAmount(double discountAmount) {
            this.discountAmount = discountAmount;
        }
        public double getDiscountAmount() {
            return discountAmount;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setCheckedNum(int checkedNum) {
            this.checkedNum = checkedNum;
        }
        public int getCheckedNum() {
            return checkedNum;
        }

        public void setAvailableNum(int availableNum) {
            this.availableNum = availableNum;
        }
        public int getAvailableNum() {
            return availableNum;
        }

        public void setInValidNum(int inValidNum) {
            this.inValidNum = inValidNum;
        }
        public int getInValidNum() {
            return inValidNum;
        }

        public void setCouponList(List<CouponList> couponList) {
            this.couponList = couponList;
        }
        public List<CouponList> getCouponList() {
            return couponList;
        }

    }

    public static class UserReferral {

        private int discountAmount;
        private int isAvailable;
        private int checkedNum;
        private int availableNum;
        private int inValidNum;
        private List<String> referralList;
        public void setDiscountAmount(int discountAmount) {
            this.discountAmount = discountAmount;
        }
        public int getDiscountAmount() {
            return discountAmount;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setCheckedNum(int checkedNum) {
            this.checkedNum = checkedNum;
        }
        public int getCheckedNum() {
            return checkedNum;
        }

        public void setAvailableNum(int availableNum) {
            this.availableNum = availableNum;
        }
        public int getAvailableNum() {
            return availableNum;
        }

        public void setInValidNum(int inValidNum) {
            this.inValidNum = inValidNum;
        }
        public int getInValidNum() {
            return inValidNum;
        }

        public void setReferralList(List<String> referralList) {
            this.referralList = referralList;
        }
        public List<String> getReferralList() {
            return referralList;
        }

    }

    public static class UserPoint {

        private int point;
        private int isAvailable;
        private int usedMoney;
        private int usedPoint;
        private int rate;
        private int checked;
        public void setPoint(int point) {
            this.point = point;
        }
        public int getPoint() {
            return point;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setUsedMoney(int usedMoney) {
            this.usedMoney = usedMoney;
        }
        public int getUsedMoney() {
            return usedMoney;
        }

        public void setUsedPoint(int usedPoint) {
            this.usedPoint = usedPoint;
        }
        public int getUsedPoint() {
            return usedPoint;
        }

        public void setRate(int rate) {
            this.rate = rate;
        }
        public int getRate() {
            return rate;
        }

        public void setChecked(int checked) {
            this.checked = checked;
        }
        public int getChecked() {
            return checked;
        }

    }

    public static class UserGiftCard {

        private int giftCardAmount;
        private int isAvailable;
        private int usedMoney;
        private int checkedNum;
        private boolean autoChoose;
        private List<String> giftCardList;
        public void setGiftCardAmount(int giftCardAmount) {
            this.giftCardAmount = giftCardAmount;
        }
        public int getGiftCardAmount() {
            return giftCardAmount;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setUsedMoney(int usedMoney) {
            this.usedMoney = usedMoney;
        }
        public int getUsedMoney() {
            return usedMoney;
        }

        public void setCheckedNum(int checkedNum) {
            this.checkedNum = checkedNum;
        }
        public int getCheckedNum() {
            return checkedNum;
        }

        public void setAutoChoose(boolean autoChoose) {
            this.autoChoose = autoChoose;
        }
        public boolean getAutoChoose() {
            return autoChoose;
        }

        public void setGiftCardList(List<String> giftCardList) {
            this.giftCardList = giftCardList;
        }
        public List<String> getGiftCardList() {
            return giftCardList;
        }

    }

    public static class DeliveryMode {

        private String code;
        private String name;
        private String subCode;
        private String subName;
        private int freight;
        private String pickupAddressId;
        private String pickupAddress;
        private String estimateDate;
        private String estimateStartTime;
        private String estimateEndTime;
        private String pickupMobile;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setSubCode(String subCode) {
            this.subCode = subCode;
        }
        public String getSubCode() {
            return subCode;
        }

        public void setSubName(String subName) {
            this.subName = subName;
        }
        public String getSubName() {
            return subName;
        }

        public void setFreight(int freight) {
            this.freight = freight;
        }
        public int getFreight() {
            return freight;
        }

        public void setPickupAddressId(String pickupAddressId) {
            this.pickupAddressId = pickupAddressId;
        }
        public String getPickupAddressId() {
            return pickupAddressId;
        }

        public void setPickupAddress(String pickupAddress) {
            this.pickupAddress = pickupAddress;
        }
        public String getPickupAddress() {
            return pickupAddress;
        }

        public void setEstimateDate(String estimateDate) {
            this.estimateDate = estimateDate;
        }
        public String getEstimateDate() {
            return estimateDate;
        }

        public void setEstimateStartTime(String estimateStartTime) {
            this.estimateStartTime = estimateStartTime;
        }
        public String getEstimateStartTime() {
            return estimateStartTime;
        }

        public void setEstimateEndTime(String estimateEndTime) {
            this.estimateEndTime = estimateEndTime;
        }
        public String getEstimateEndTime() {
            return estimateEndTime;
        }

        public void setPickupMobile(String pickupMobile) {
            this.pickupMobile = pickupMobile;
        }
        public String getPickupMobile() {
            return pickupMobile;
        }

    }

    public static class DeliveryList {

        private String code;
        private String name;
        private String subCode;
        private String subName;
        private int freight;
        private String pickupAddressList;
        private String estimateDateTimeList;
        private int isNeedDeliveryFee;
        private String pickupMobile;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setSubCode(String subCode) {
            this.subCode = subCode;
        }
        public String getSubCode() {
            return subCode;
        }

        public void setSubName(String subName) {
            this.subName = subName;
        }
        public String getSubName() {
            return subName;
        }

        public void setFreight(int freight) {
            this.freight = freight;
        }
        public int getFreight() {
            return freight;
        }

        public void setPickupAddressList(String pickupAddressList) {
            this.pickupAddressList = pickupAddressList;
        }
        public String getPickupAddressList() {
            return pickupAddressList;
        }

        public void setEstimateDateTimeList(String estimateDateTimeList) {
            this.estimateDateTimeList = estimateDateTimeList;
        }
        public String getEstimateDateTimeList() {
            return estimateDateTimeList;
        }

        public void setIsNeedDeliveryFee(int isNeedDeliveryFee) {
            this.isNeedDeliveryFee = isNeedDeliveryFee;
        }
        public int getIsNeedDeliveryFee() {
            return isNeedDeliveryFee;
        }

        public void setPickupMobile(String pickupMobile) {
            this.pickupMobile = pickupMobile;
        }
        public String getPickupMobile() {
            return pickupMobile;
        }

    }

    public static class ReceiveAddress/* implements Parcelable */{

        private long id;
        private double longitude;
        private double latitude;
        private long userId;
        private String userName;
        private String provinceName;
        private long provinceCode;
        private String cityName;
        private long cityCode;
        private String regionName;
        private long regionCode;
        private String detailAddress;
        private String mobile;
        private String addressLabel;
        private int sex;
        private int isDefault;

        /*protected ReceiveAddress(Parcel in) {
            id = in.readLong();
            longitude = in.readDouble();
            latitude = in.readDouble();
            userId = in.readLong();
            userName = in.readString();
            provinceName = in.readString();
            provinceCode = in.readLong();
            cityName = in.readString();
            cityCode = in.readLong();
            regionName = in.readString();
            regionCode = in.readLong();
            detailAddress = in.readString();
            mobile = in.readString();
            addressLabel = in.readString();
            sex = in.readInt();
            isDefault = in.readInt();
        }

        public static final Creator<ReceiveAddress> CREATOR = new Creator<ReceiveAddress>() {
            @Override
            public ReceiveAddress createFromParcel(Parcel in) {
                return new ReceiveAddress(in);
            }

            @Override
            public ReceiveAddress[] newArray(int size) {
                return new ReceiveAddress[size];
            }
        };*/

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
        public double getLongitude() {
            return longitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }
        public double getLatitude() {
            return latitude;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }
        public long getUserId() {
            return userId;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
        public String getUserName() {
            return userName;
        }

        public void setProvinceName(String provinceName) {
            this.provinceName = provinceName;
        }
        public String getProvinceName() {
            return provinceName;
        }

        public void setProvinceCode(long provinceCode) {
            this.provinceCode = provinceCode;
        }
        public long getProvinceCode() {
            return provinceCode;
        }

        public void setCityName(String cityName) {
            this.cityName = cityName;
        }
        public String getCityName() {
            return cityName;
        }

        public void setCityCode(long cityCode) {
            this.cityCode = cityCode;
        }
        public long getCityCode() {
            return cityCode;
        }

        public void setRegionName(String regionName) {
            this.regionName = regionName;
        }
        public String getRegionName() {
            return regionName;
        }

        public void setRegionCode(long regionCode) {
            this.regionCode = regionCode;
        }
        public long getRegionCode() {
            return regionCode;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }
        public String getDetailAddress() {
            return detailAddress;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
        public String getMobile() {
            return mobile;
        }

        public void setAddressLabel(String addressLabel) {
            this.addressLabel = addressLabel;
        }
        public String getAddressLabel() {
            return addressLabel;
        }

        public void setSex(int sex) {
            this.sex = sex;
        }
        public int getSex() {
            return sex;
        }

        public void setIsDefault(int isDefault) {
            this.isDefault = isDefault;
        }
        public int getIsDefault() {
            return isDefault;
        }

        /*@Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(@NonNull Parcel parcel, int i) {
            parcel.writeLong(id);
            parcel.writeDouble(longitude);
            parcel.writeDouble(latitude);
            parcel.writeLong(userId);
            parcel.writeString(userName);
            parcel.writeString(provinceName);
            parcel.writeLong(provinceCode);
            parcel.writeString(cityName);
            parcel.writeLong(cityCode);
            parcel.writeString(regionName);
            parcel.writeLong(regionCode);
            parcel.writeString(detailAddress);
            parcel.writeString(mobile);
            parcel.writeString(addressLabel);
            parcel.writeInt(sex);
            parcel.writeInt(isDefault);
        }*/
    }

    public static class OrderConfig {

        private int allowUseHermes;
        private int allowUseStoreCoupon;
        private int allowUsePlatformCoupon;
        private int allowUseReferral;
        private int allowUsePoint;
        private int allowUseCommission;
        private int allowUseGiftCard;
        private int allowModifyReceiveAddress;
        private int allowModifyDeliveryMode;
        private int allowInvoice;
        private int allowOrderNote;
        private int isShowReceiveAddress;
        private int isShowDeliveryMode;
        public void setAllowUseHermes(int allowUseHermes) {
            this.allowUseHermes = allowUseHermes;
        }
        public int getAllowUseHermes() {
            return allowUseHermes;
        }

        public void setAllowUseStoreCoupon(int allowUseStoreCoupon) {
            this.allowUseStoreCoupon = allowUseStoreCoupon;
        }
        public int getAllowUseStoreCoupon() {
            return allowUseStoreCoupon;
        }

        public void setAllowUsePlatformCoupon(int allowUsePlatformCoupon) {
            this.allowUsePlatformCoupon = allowUsePlatformCoupon;
        }
        public int getAllowUsePlatformCoupon() {
            return allowUsePlatformCoupon;
        }

        public void setAllowUseReferral(int allowUseReferral) {
            this.allowUseReferral = allowUseReferral;
        }
        public int getAllowUseReferral() {
            return allowUseReferral;
        }

        public void setAllowUsePoint(int allowUsePoint) {
            this.allowUsePoint = allowUsePoint;
        }
        public int getAllowUsePoint() {
            return allowUsePoint;
        }

        public void setAllowUseCommission(int allowUseCommission) {
            this.allowUseCommission = allowUseCommission;
        }
        public int getAllowUseCommission() {
            return allowUseCommission;
        }

        public void setAllowUseGiftCard(int allowUseGiftCard) {
            this.allowUseGiftCard = allowUseGiftCard;
        }
        public int getAllowUseGiftCard() {
            return allowUseGiftCard;
        }

        public void setAllowModifyReceiveAddress(int allowModifyReceiveAddress) {
            this.allowModifyReceiveAddress = allowModifyReceiveAddress;
        }
        public int getAllowModifyReceiveAddress() {
            return allowModifyReceiveAddress;
        }

        public void setAllowModifyDeliveryMode(int allowModifyDeliveryMode) {
            this.allowModifyDeliveryMode = allowModifyDeliveryMode;
        }
        public int getAllowModifyDeliveryMode() {
            return allowModifyDeliveryMode;
        }

        public void setAllowInvoice(int allowInvoice) {
            this.allowInvoice = allowInvoice;
        }
        public int getAllowInvoice() {
            return allowInvoice;
        }

        public void setAllowOrderNote(int allowOrderNote) {
            this.allowOrderNote = allowOrderNote;
        }
        public int getAllowOrderNote() {
            return allowOrderNote;
        }

        public void setIsShowReceiveAddress(int isShowReceiveAddress) {
            this.isShowReceiveAddress = isShowReceiveAddress;
        }
        public int getIsShowReceiveAddress() {
            return isShowReceiveAddress;
        }

        public void setIsShowDeliveryMode(int isShowDeliveryMode) {
            this.isShowDeliveryMode = isShowDeliveryMode;
        }
        public int getIsShowDeliveryMode() {
            return isShowDeliveryMode;
        }

    }

    public static class PayType {

        private int id;
        private int payType;
        private String payTypeName;
        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setPayType(int payType) {
            this.payType = payType;
        }
        public int getPayType() {
            return payType;
        }

        public void setPayTypeName(String payTypeName) {
            this.payTypeName = payTypeName;
        }
        public String getPayTypeName() {
            return payTypeName;
        }

    }

    public static class PayTypeList {

        private int id;
        private int payType;
        private String payTypeName;
        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setPayType(int payType) {
            this.payType = payType;
        }
        public int getPayType() {
            return payType;
        }

        public void setPayTypeName(String payTypeName) {
            this.payTypeName = payTypeName;
        }
        public String getPayTypeName() {
            return payTypeName;
        }

    }

    public static class InvoiceConfigVO {

        private String invoiceTypeList;
        private String invoiceTitleTypeList;
        private String invoiceModeList;
        private int isInvoice;
        public void setInvoiceTypeList(String invoiceTypeList) {
            this.invoiceTypeList = invoiceTypeList;
        }
        public String getInvoiceTypeList() {
            return invoiceTypeList;
        }

        public void setInvoiceTitleTypeList(String invoiceTitleTypeList) {
            this.invoiceTitleTypeList = invoiceTitleTypeList;
        }
        public String getInvoiceTitleTypeList() {
            return invoiceTitleTypeList;
        }

        public void setInvoiceModeList(String invoiceModeList) {
            this.invoiceModeList = invoiceModeList;
        }
        public String getInvoiceModeList() {
            return invoiceModeList;
        }

        public void setIsInvoice(int isInvoice) {
            this.isInvoice = isInvoice;
        }
        public int getIsInvoice() {
            return isInvoice;
        }

    }

    public static class PointShare {

        private String point;
        private int usedMoney;
        private int usedPoint;
        public void setPoint(String point) {
            this.point = point;
        }
        public String getPoint() {
            return point;
        }

        public void setUsedMoney(int usedMoney) {
            this.usedMoney = usedMoney;
        }
        public int getUsedMoney() {
            return usedMoney;
        }

        public void setUsedPoint(int usedPoint) {
            this.usedPoint = usedPoint;
        }
        public int getUsedPoint() {
            return usedPoint;
        }

    }

    public static class SelectedTemplateItem {

        private long id;
        private String templateTempId;
        private String freightTemplateItemId;
        private long merchantId;
        private long freightTemplateId;
        private String distributionCode;
        private int templateType;
        private int type;
        private int chargeWay;
        private String timeRange;
        private String freightRule;
        private String distributionRegion;
        private String regionNames;
        private int isAvailable;
        private String underUnit;
        private String underUnitCost;
        private String perUnit;
        private String perUnitCost;
        private String regionJsonObject;
        private String defaultPrice;
        private String defaultDistance;
        private String addDistance;
        private String addDisPrice;
        private String onWeight;
        private String defaultWeight;
        private String addWeight;
        private String addWeightPrice;
        private String onUpAdd;
        private String reduceRule;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setTemplateTempId(String templateTempId) {
            this.templateTempId = templateTempId;
        }
        public String getTemplateTempId() {
            return templateTempId;
        }

        public void setFreightTemplateItemId(String freightTemplateItemId) {
            this.freightTemplateItemId = freightTemplateItemId;
        }
        public String getFreightTemplateItemId() {
            return freightTemplateItemId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setFreightTemplateId(long freightTemplateId) {
            this.freightTemplateId = freightTemplateId;
        }
        public long getFreightTemplateId() {
            return freightTemplateId;
        }

        public void setDistributionCode(String distributionCode) {
            this.distributionCode = distributionCode;
        }
        public String getDistributionCode() {
            return distributionCode;
        }

        public void setTemplateType(int templateType) {
            this.templateType = templateType;
        }
        public int getTemplateType() {
            return templateType;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setChargeWay(int chargeWay) {
            this.chargeWay = chargeWay;
        }
        public int getChargeWay() {
            return chargeWay;
        }

        public void setTimeRange(String timeRange) {
            this.timeRange = timeRange;
        }
        public String getTimeRange() {
            return timeRange;
        }

        public void setFreightRule(String freightRule) {
            this.freightRule = freightRule;
        }
        public String getFreightRule() {
            return freightRule;
        }

        public void setDistributionRegion(String distributionRegion) {
            this.distributionRegion = distributionRegion;
        }
        public String getDistributionRegion() {
            return distributionRegion;
        }

        public void setRegionNames(String regionNames) {
            this.regionNames = regionNames;
        }
        public String getRegionNames() {
            return regionNames;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setUnderUnit(String underUnit) {
            this.underUnit = underUnit;
        }
        public String getUnderUnit() {
            return underUnit;
        }

        public void setUnderUnitCost(String underUnitCost) {
            this.underUnitCost = underUnitCost;
        }
        public String getUnderUnitCost() {
            return underUnitCost;
        }

        public void setPerUnit(String perUnit) {
            this.perUnit = perUnit;
        }
        public String getPerUnit() {
            return perUnit;
        }

        public void setPerUnitCost(String perUnitCost) {
            this.perUnitCost = perUnitCost;
        }
        public String getPerUnitCost() {
            return perUnitCost;
        }

        public void setRegionJsonObject(String regionJsonObject) {
            this.regionJsonObject = regionJsonObject;
        }
        public String getRegionJsonObject() {
            return regionJsonObject;
        }

        public void setDefaultPrice(String defaultPrice) {
            this.defaultPrice = defaultPrice;
        }
        public String getDefaultPrice() {
            return defaultPrice;
        }

        public void setDefaultDistance(String defaultDistance) {
            this.defaultDistance = defaultDistance;
        }
        public String getDefaultDistance() {
            return defaultDistance;
        }

        public void setAddDistance(String addDistance) {
            this.addDistance = addDistance;
        }
        public String getAddDistance() {
            return addDistance;
        }

        public void setAddDisPrice(String addDisPrice) {
            this.addDisPrice = addDisPrice;
        }
        public String getAddDisPrice() {
            return addDisPrice;
        }

        public void setOnWeight(String onWeight) {
            this.onWeight = onWeight;
        }
        public String getOnWeight() {
            return onWeight;
        }

        public void setDefaultWeight(String defaultWeight) {
            this.defaultWeight = defaultWeight;
        }
        public String getDefaultWeight() {
            return defaultWeight;
        }

        public void setAddWeight(String addWeight) {
            this.addWeight = addWeight;
        }
        public String getAddWeight() {
            return addWeight;
        }

        public void setAddWeightPrice(String addWeightPrice) {
            this.addWeightPrice = addWeightPrice;
        }
        public String getAddWeightPrice() {
            return addWeightPrice;
        }

        public void setOnUpAdd(String onUpAdd) {
            this.onUpAdd = onUpAdd;
        }
        public String getOnUpAdd() {
            return onUpAdd;
        }

        public void setReduceRule(String reduceRule) {
            this.reduceRule = reduceRule;
        }
        public String getReduceRule() {
            return reduceRule;
        }

    }

    public static class SubItemList {

        private String buyType;
        private int productGrossWeight;
        private double productItemAmount;
        private String productVolume;
        private int productItemNum;
        private String freeShipping;
        private String freightTemplateId;
        private String productType;
        private long merchantMpId;
        private long storeMpId;
        private String subItemList;
        private boolean oneFree;
        public void setBuyType(String buyType) {
            this.buyType = buyType;
        }
        public String getBuyType() {
            return buyType;
        }

        public void setProductGrossWeight(int productGrossWeight) {
            this.productGrossWeight = productGrossWeight;
        }
        public int getProductGrossWeight() {
            return productGrossWeight;
        }

        public void setProductItemAmount(double productItemAmount) {
            this.productItemAmount = productItemAmount;
        }
        public double getProductItemAmount() {
            return productItemAmount;
        }

        public void setProductVolume(String productVolume) {
            this.productVolume = productVolume;
        }
        public String getProductVolume() {
            return productVolume;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }
        public int getProductItemNum() {
            return productItemNum;
        }

        public void setFreeShipping(String freeShipping) {
            this.freeShipping = freeShipping;
        }
        public String getFreeShipping() {
            return freeShipping;
        }

        public void setFreightTemplateId(String freightTemplateId) {
            this.freightTemplateId = freightTemplateId;
        }
        public String getFreightTemplateId() {
            return freightTemplateId;
        }

        public void setProductType(String productType) {
            this.productType = productType;
        }
        public String getProductType() {
            return productType;
        }

        public void setMerchantMpId(long merchantMpId) {
            this.merchantMpId = merchantMpId;
        }
        public long getMerchantMpId() {
            return merchantMpId;
        }

        public void setStoreMpId(long storeMpId) {
            this.storeMpId = storeMpId;
        }
        public long getStoreMpId() {
            return storeMpId;
        }

        public void setSubItemList(String subItemList) {
            this.subItemList = subItemList;
        }
        public String getSubItemList() {
            return subItemList;
        }

        public void setOneFree(boolean oneFree) {
            this.oneFree = oneFree;
        }
        public boolean getOneFree() {
            return oneFree;
        }

    }

    public static class Distribution {

        private String distributionCode;
        private int totalFreight;
        private String totalFreightBeforePromotion;
        private List<Long> mpIds;
        private SelectedTemplateItem selectedTemplateItem;
        private int distance;
        public void setDistributionCode(String distributionCode) {
            this.distributionCode = distributionCode;
        }
        public String getDistributionCode() {
            return distributionCode;
        }

        public void setTotalFreight(int totalFreight) {
            this.totalFreight = totalFreight;
        }
        public int getTotalFreight() {
            return totalFreight;
        }

        public void setTotalFreightBeforePromotion(String totalFreightBeforePromotion) {
            this.totalFreightBeforePromotion = totalFreightBeforePromotion;
        }
        public String getTotalFreightBeforePromotion() {
            return totalFreightBeforePromotion;
        }

        public void setMpIds(List<Long> mpIds) {
            this.mpIds = mpIds;
        }
        public List<Long> getMpIds() {
            return mpIds;
        }

        public void setSelectedTemplateItem(SelectedTemplateItem selectedTemplateItem) {
            this.selectedTemplateItem = selectedTemplateItem;
        }
        public SelectedTemplateItem getSelectedTemplateItem() {
            return selectedTemplateItem;
        }

        public void setDistance(int distance) {
            this.distance = distance;
        }
        public int getDistance() {
            return distance;
        }

    }

    public static class SpecifyLocation {

        private String placeCode;
        private String scopeCode;
        private List<PlaceList> placeList;
        private List<ScopeList> scopeList;
        private boolean enable;
        public void setPlaceCode(String placeCode) {
            this.placeCode = placeCode;
        }
        public String getPlaceCode() {
            return placeCode;
        }

        public void setScopeCode(String scopeCode) {
            this.scopeCode = scopeCode;
        }
        public String getScopeCode() {
            return scopeCode;
        }

        public void setPlaceList(List<PlaceList> placeList) {
            this.placeList = placeList;
        }
        public List<PlaceList> getPlaceList() {
            return placeList;
        }

        public void setScopeList(List<ScopeList> scopeList) {
            this.scopeList = scopeList;
        }
        public List<ScopeList> getScopeList() {
            return scopeList;
        }

        public void setEnable(boolean enable) {
            this.enable = enable;
        }
        public boolean getEnable() {
            return enable;
        }

    }

    public static class PlaceList {

        private String code;
        private String name;
        private int checked;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setChecked(int checked) {
            this.checked = checked;
        }
        public int getChecked() {
            return checked;
        }

    }

    public static class ScopeList {

        private String code;
        private String name;
        private int checked;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setChecked(int checked) {
            this.checked = checked;
        }
        public int getChecked() {
            return checked;
        }

    }
    public static class StoreInfo {

        private long storeId;
        private long merchantId;
        private int storeStatus;
        private String storeName;
        private String channelCode;
        private String channelMode;
        private int businessState;
        private String distributionInfoList;
        private String longitude;
        private String latitude;
        private String walmartCode;
        private String contactsMobile;
        private String provinceCode;
        private String provinceName;
        private String cityCode;
        private String cityName;
        private String regionCode;
        private String regionName;
        private String detailAddress;
        private String storeCoverageList;
        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setStoreStatus(int storeStatus) {
            this.storeStatus = storeStatus;
        }
        public int getStoreStatus() {
            return storeStatus;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }
        public String getStoreName() {
            return storeName;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelMode(String channelMode) {
            this.channelMode = channelMode;
        }
        public String getChannelMode() {
            return channelMode;
        }

        public void setBusinessState(int businessState) {
            this.businessState = businessState;
        }
        public int getBusinessState() {
            return businessState;
        }

        public void setDistributionInfoList(String distributionInfoList) {
            this.distributionInfoList = distributionInfoList;
        }
        public String getDistributionInfoList() {
            return distributionInfoList;
        }

        public void setLongitude(String longitude) {
            this.longitude = longitude;
        }
        public String getLongitude() {
            return longitude;
        }

        public void setLatitude(String latitude) {
            this.latitude = latitude;
        }
        public String getLatitude() {
            return latitude;
        }

        public void setWalmartCode(String walmartCode) {
            this.walmartCode = walmartCode;
        }
        public String getWalmartCode() {
            return walmartCode;
        }

        public void setContactsMobile(String contactsMobile) {
            this.contactsMobile = contactsMobile;
        }
        public String getContactsMobile() {
            return contactsMobile;
        }

        public void setProvinceCode(String provinceCode) {
            this.provinceCode = provinceCode;
        }
        public String getProvinceCode() {
            return provinceCode;
        }

        public void setProvinceName(String provinceName) {
            this.provinceName = provinceName;
        }
        public String getProvinceName() {
            return provinceName;
        }

        public void setCityCode(String cityCode) {
            this.cityCode = cityCode;
        }
        public String getCityCode() {
            return cityCode;
        }

        public void setCityName(String cityName) {
            this.cityName = cityName;
        }
        public String getCityName() {
            return cityName;
        }

        public void setRegionCode(String regionCode) {
            this.regionCode = regionCode;
        }
        public String getRegionCode() {
            return regionCode;
        }

        public void setRegionName(String regionName) {
            this.regionName = regionName;
        }
        public String getRegionName() {
            return regionName;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }
        public String getDetailAddress() {
            return detailAddress;
        }

        public void setStoreCoverageList(String storeCoverageList) {
            this.storeCoverageList = storeCoverageList;
        }
        public String getStoreCoverageList() {
            return storeCoverageList;
        }

    }

    public static class DeliveryInfo {

        private String code;
        private String name;
        private String subCode;
        private String subName;
        private int freight;
        private int packageFee;
        private int deliveryType;
        private String deliveryDesc;
        private FreightResult freightResult;
        private String pickupAddressList;
        private List<EstimateDateTimeList> estimateDateTimeList;
        private int isNeedDeliveryFee;
        private String pickupMobile;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setSubCode(String subCode) {
            this.subCode = subCode;
        }
        public String getSubCode() {
            return subCode;
        }

        public void setSubName(String subName) {
            this.subName = subName;
        }
        public String getSubName() {
            return subName;
        }

        public void setFreight(int freight) {
            this.freight = freight;
        }
        public int getFreight() {
            return freight;
        }

        public void setPackageFee(int packageFee) {
            this.packageFee = packageFee;
        }
        public int getPackageFee() {
            return packageFee;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }
        public int getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryDesc(String deliveryDesc) {
            this.deliveryDesc = deliveryDesc;
        }
        public String getDeliveryDesc() {
            return deliveryDesc;
        }

        public void setFreightResult(FreightResult freightResult) {
            this.freightResult = freightResult;
        }
        public FreightResult getFreightResult() {
            return freightResult;
        }

        public void setPickupAddressList(String pickupAddressList) {
            this.pickupAddressList = pickupAddressList;
        }
        public String getPickupAddressList() {
            return pickupAddressList;
        }

        public void setEstimateDateTimeList(List<EstimateDateTimeList> estimateDateTimeList) {
            this.estimateDateTimeList = estimateDateTimeList;
        }
        public List<EstimateDateTimeList> getEstimateDateTimeList() {
            return estimateDateTimeList;
        }

        public void setIsNeedDeliveryFee(int isNeedDeliveryFee) {
            this.isNeedDeliveryFee = isNeedDeliveryFee;
        }
        public int getIsNeedDeliveryFee() {
            return isNeedDeliveryFee;
        }

        public void setPickupMobile(String pickupMobile) {
            this.pickupMobile = pickupMobile;
        }
        public String getPickupMobile() {
            return pickupMobile;
        }

    }

    public static class FreightResult {

        private int fright;
        private int status;
        private int baseFright;
        private String overWeightFees;
        private String overDistanceFees;
        private String reduce;
        private String condition;
        private String descByCart;
        private String descByJoinOrder;
        private String descByCheckout;
        private String descByOther;
        private String storeMpIdList;
        private String categoryIdList;
        public void setFright(int fright) {
            this.fright = fright;
        }
        public int getFright() {
            return fright;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setBaseFright(int baseFright) {
            this.baseFright = baseFright;
        }
        public int getBaseFright() {
            return baseFright;
        }

        public void setOverWeightFees(String overWeightFees) {
            this.overWeightFees = overWeightFees;
        }
        public String getOverWeightFees() {
            return overWeightFees;
        }

        public void setOverDistanceFees(String overDistanceFees) {
            this.overDistanceFees = overDistanceFees;
        }
        public String getOverDistanceFees() {
            return overDistanceFees;
        }

        public void setReduce(String reduce) {
            this.reduce = reduce;
        }
        public String getReduce() {
            return reduce;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }
        public String getCondition() {
            return condition;
        }

        public void setDescByCart(String descByCart) {
            this.descByCart = descByCart;
        }
        public String getDescByCart() {
            return descByCart;
        }

        public void setDescByJoinOrder(String descByJoinOrder) {
            this.descByJoinOrder = descByJoinOrder;
        }
        public String getDescByJoinOrder() {
            return descByJoinOrder;
        }

        public void setDescByCheckout(String descByCheckout) {
            this.descByCheckout = descByCheckout;
        }
        public String getDescByCheckout() {
            return descByCheckout;
        }

        public void setDescByOther(String descByOther) {
            this.descByOther = descByOther;
        }
        public String getDescByOther() {
            return descByOther;
        }

        public void setStoreMpIdList(String storeMpIdList) {
            this.storeMpIdList = storeMpIdList;
        }
        public String getStoreMpIdList() {
            return storeMpIdList;
        }

        public void setCategoryIdList(String categoryIdList) {
            this.categoryIdList = categoryIdList;
        }
        public String getCategoryIdList() {
            return categoryIdList;
        }

    }

    public static class EstimateDateTimeList {

        private String primaryKey;
        private int isAlreadyFull;
        private String estimateDate;
        private String estimateDateStr;
        private int estimateShowType;
        private List<EstimateTimeList> estimateTimeList;
        public void setPrimaryKey(String primaryKey) {
            this.primaryKey = primaryKey;
        }
        public String getPrimaryKey() {
            return primaryKey;
        }

        public void setIsAlreadyFull(int isAlreadyFull) {
            this.isAlreadyFull = isAlreadyFull;
        }
        public int getIsAlreadyFull() {
            return isAlreadyFull;
        }

        public void setEstimateDate(String estimateDate) {
            this.estimateDate = estimateDate;
        }
        public String getEstimateDate() {
            return estimateDate;
        }

        public void setEstimateDateStr(String estimateDateStr) {
            this.estimateDateStr = estimateDateStr;
        }
        public String getEstimateDateStr() {
            return estimateDateStr;
        }

        public void setEstimateShowType(int estimateShowType) {
            this.estimateShowType = estimateShowType;
        }
        public int getEstimateShowType() {
            return estimateShowType;
        }

        public void setEstimateTimeList(List<EstimateTimeList> estimateTimeList) {
            this.estimateTimeList = estimateTimeList;
        }
        public List<EstimateTimeList> getEstimateTimeList() {
            return estimateTimeList;
        }

    }

    public static class EstimateTimeList {

        private long id;
        private int isAlreadyFull;
        private String beginTime;
        private String endTime;
        private boolean selected;
        private String estimateDate;

        // 方法来比较两个EstimateTimeList对象的指定字段
        public static boolean areFieldsEqual(EstimateTimeList list1, EstimateTimeList list2) {
            return list1.getBeginTime().equals(list2.getBeginTime()) &&
                    list1.getEndTime().equals(list2.getEndTime()) &&
                    list1.getEstimateDate().equals(list2.getEstimateDate());
        }

        public String getEstimateDate() {
            return estimateDate;
        }

        public void setEstimateDate(String estimateDate) {
            this.estimateDate = estimateDate;
        }

        public boolean getSelected() {
            return selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
        }
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIsAlreadyFull(int isAlreadyFull) {
            this.isAlreadyFull = isAlreadyFull;
        }
        public int getIsAlreadyFull() {
            return isAlreadyFull;
        }

        public void setBeginTime(String beginTime) {
            this.beginTime = beginTime;
        }
        public String getBeginTime() {
            return beginTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
        public String getEndTime() {
            return endTime;
        }

    }

    public static class PackageFeeSummary {
        public JidasuDa 极速达;
        public JidasuDa 全城配;
        public JidasuDa 准时达;

        // 内部类，用于表示"极速达"的数据
        public static class JidasuDa {
            public double packageFee;
            public List<String> descList;
        }

        /*// 内部类，用于表示"全城配"的数据
        public static class Quanchengpei {
            public int packageFee;
            public List<String> descList;
        }*/
    }

    public static class FrightSummary {
        public FrightDa 极速达;
        public FrightDa 全城配;
        public FrightDa 准时达;
        // 内部类，用于表示"极速达"的数据
        public static class FrightDa {
            public String frightName;
            public double fright;
            public int status;
            public double baseFright;
            public double overWeightFees;
            public double overDistanceFees;
            public double reduce;
            public String descByCheckout;
            public String descByOther;
        }
    }

    public static class SplitOrderInformation {
        public List<MpList> mpList;
        public int hasNotSupportReturnPolicy;
        public String orderWeight;
        public int num;
        public boolean isSplit;//是否拆单
        public double productOriginalAmount;//这一单的价格
    }

    public static class CouponList {

        private String id;
        private long hermesId;
        private int walmartSubType;
        private String title;
        private String couponId;
        private String couponCode;
        private int status;
        private String startTime;
        private String endTime;
        private String bindUserId;
        private double faceValue;
        private int couponType;
        private int scope;
        private String couponTypeStr;
        private double useLimit;
        private int type;
        private int subType;
        private String maxCutPrice;
        private String discountAmount;
        private double productAmount;
        private String lackAmount;
        private List<Long> mpIdList;
        private List<Long> storeMpIdList;
        private List<Long> storeIdList;
        private int checked;
        private int isAvailable;
        private int platformCostSharingRatio;
        private int storeCostSharingRatio;
        private int discountType;
        private String usedStoreIds;
        private List<String> channelNames;
        private List<String> platformTypeNames;
        private int channelAvailable;
        private int platformTypeAvailable;
        private int interestsCoupon;

        private String interestCardTag;

        private boolean appCanUse;
        private boolean storeCanUse;
        private String tips;

        private List<Long> conflictedCouponIds;

        private boolean isStackable;//是否可叠加

        public void setIsStackable(boolean isStackable) {
            this.isStackable = isStackable;
        }
        public boolean getIsStackable() {
            return isStackable;
        }

        public void setConflictedCouponIds(List<Long> conflictedCouponIds) {
            this.conflictedCouponIds = conflictedCouponIds;
        }
        public List<Long> getConflictedCouponIds() {
            return conflictedCouponIds;
        }

        public void setTips(String tips) {
            this.tips = tips;
        }
        public String getTips() {
            return tips;
        }

        public boolean getAppCanUse() {
            return getPlatformTypeNames().contains("App");
        }

        public boolean getStoreCanUse() {
            return getPlatformTypeNames().contains("Store");
        }

        public void setId(String id) {
            this.id = id;
        }
        public String getId() {
            return id;
        }

        public void setHermesId(long hermesId) {
            this.hermesId = hermesId;
        }
        public long getHermesId() {
            return hermesId;
        }

        public void setWalmartSubType(int walmartSubType) {
            this.walmartSubType = walmartSubType;
        }
        public int getWalmartSubType() {
            return walmartSubType;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setCouponId(String couponId) {
            this.couponId = couponId;
        }
        public String getCouponId() {
            return couponId;
        }

        public void setCouponCode(String couponCode) {
            this.couponCode = couponCode;
        }
        public String getCouponCode() {
            return couponCode;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
        public String getStartTime() {
            return startTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
        public String getEndTime() {
            return endTime;
        }

        public void setBindUserId(String bindUserId) {
            this.bindUserId = bindUserId;
        }
        public String getBindUserId() {
            return bindUserId;
        }

        public void setFaceValue(double faceValue) {
            this.faceValue = faceValue;
        }
        public double getFaceValue() {
            return faceValue;
        }

        public void setCouponType(int couponType) {
            this.couponType = couponType;
        }
        public int getCouponType() {
            return couponType;
        }

        public void setScope(int scope) {
            this.scope = scope;
        }
        public int getScope() {
            return scope;
        }

        public void setCouponTypeStr(String couponTypeStr) {
            this.couponTypeStr = couponTypeStr;
        }
        public String getCouponTypeStr() {
            return couponTypeStr;
        }

        public void setUseLimit(double useLimit) {
            this.useLimit = useLimit;
        }
        public double getUseLimit() {
            return useLimit;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setSubType(int subType) {
            this.subType = subType;
        }
        public int getSubType() {
            return subType;
        }

        public void setMaxCutPrice(String maxCutPrice) {
            this.maxCutPrice = maxCutPrice;
        }
        public String getMaxCutPrice() {
            return maxCutPrice;
        }

        public void setDiscountAmount(String discountAmount) {
            this.discountAmount = discountAmount;
        }
        public String getDiscountAmount() {
            return discountAmount;
        }

        public void setProductAmount(double productAmount) {
            this.productAmount = productAmount;
        }
        public double getProductAmount() {
            return productAmount;
        }

        public void setLackAmount(String lackAmount) {
            this.lackAmount = lackAmount;
        }
        public String getLackAmount() {
            return lackAmount;
        }

        public void setMpIdList(List<Long> mpIdList) {
            this.mpIdList = mpIdList;
        }
        public List<Long> getMpIdList() {
            return mpIdList;
        }

        public void setStoreMpIdList(List<Long> storeMpIdList) {
            this.storeMpIdList = storeMpIdList;
        }
        public List<Long> getStoreMpIdList() {
            return storeMpIdList;
        }

        public void setStoreIdList(List<Long> storeIdList) {
            this.storeIdList = storeIdList;
        }
        public List<Long> getStoreIdList() {
            return storeIdList;
        }

        public void setChecked(int checked) {
            this.checked = checked;
        }
        public int getChecked() {
            return checked;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setPlatformCostSharingRatio(int platformCostSharingRatio) {
            this.platformCostSharingRatio = platformCostSharingRatio;
        }
        public int getPlatformCostSharingRatio() {
            return platformCostSharingRatio;
        }

        public void setStoreCostSharingRatio(int storeCostSharingRatio) {
            this.storeCostSharingRatio = storeCostSharingRatio;
        }
        public int getStoreCostSharingRatio() {
            return storeCostSharingRatio;
        }

        public void setDiscountType(int discountType) {
            this.discountType = discountType;
        }
        public int getDiscountType() {
            return discountType;
        }

        public void setUsedStoreIds(String usedStoreIds) {
            this.usedStoreIds = usedStoreIds;
        }
        public String getUsedStoreIds() {
            return usedStoreIds;
        }

        public void setChannelNames(List<String> channelNames) {
            this.channelNames = channelNames;
        }
        public List<String> getChannelNames() {
            return channelNames;
        }

        public void setPlatformTypeNames(List<String> platformTypeNames) {
            this.platformTypeNames = platformTypeNames;
        }
        public List<String> getPlatformTypeNames() {
            return platformTypeNames;
        }

        public void setChannelAvailable(int channelAvailable) {
            this.channelAvailable = channelAvailable;
        }
        public int getChannelAvailable() {
            return channelAvailable;
        }

        public void setPlatformTypeAvailable(int platformTypeAvailable) {
            this.platformTypeAvailable = platformTypeAvailable;
        }
        public int getPlatformTypeAvailable() {
            return platformTypeAvailable;
        }

        public void setInterestsCoupon(int interestsCoupon) {
            this.interestsCoupon = interestsCoupon;
        }
        public int getInterestsCoupon() {
            return interestsCoupon;
        }

        public void setInterestCardTag(String interestCardTag) {
            this.interestCardTag = interestCardTag;
        }

        public String getInterestCardTag() {
            return interestCardTag;
        }
    }

}
