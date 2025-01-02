package cn.walmart.app.wemother.checkout.bean;

import android.os.Parcel;
import android.os.Parcelable;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.wemorder.order.platform.bean2.ShopType;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.DrawableRes;

/**
 * 订单确认页信息
 * Copyright 2021 bejson.com
 */

public class CheckoutBean implements Parcelable {

    private AllCoupon allCoupon;
    private double amount;
    private Brokerage brokerage;
    private int businessType;
    private double couponAmount;
    private List<DeliveryTime> deliveryTimeList;
    private List<ExpenseList> expenseList;
    private Ext ext;
    private double freightCouponAmount;
    private GiftCard giftCard;
    private int isIdCardVerifyRequired;
    private List<DeliveryModeListBean> merchantDeliveryModeList;
    private List<MerchantList> merchantList;
    private OrderInvoice orderInvoice;
    private OrderReferralCode orderReferralCode;
    private List<Payments> payments;
    private Points points;
    private String presUrls; //处方单上传图片
    private double productAmount;
    private double promotionSavedAmount;
    private Receiver receiver;
    private ReceiveAddress receiveAddress;
    private int receiverStatus;
    private int referralCodeAmount;
    private Switches switches;
    private double totalDeliveryFee;
    private int totalNum;
    private int totalPointsPrice;
    private double totalSavedAmount;
    private int totalTax;
    private int totalWeight;
    private long userId;
    private String storeName;
    private List<MpList> mpList;
    private double totalAmount;

    List<PayGatewayListBean.PayGatewayList> payGatewayList;
    private double finalAmount;
    private String sessionId;

    private List<CheckoutBean> children;

    private WalmartCheckoutBean.DeliveryInfo deliveryInfo;

    private int deliveryType;
public CheckoutBean(){}

    private long orderId;

    private double freightAmount;
    private double packageAmount;

    public void setPackageAmount(double packageAmount) {
        this.packageAmount = packageAmount;
    }
    public double getPackageAmount() {
        return packageAmount;
    }

    public void setFreightAmount(double freightAmount) {
        this.freightAmount = freightAmount;
    }
    public double getFreightAmount() {
        return freightAmount;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }
    public long getOrderId() {
        return orderId;
    }
    protected CheckoutBean(Parcel in) {
        amount = in.readDouble();
        businessType = in.readInt();
        couponAmount = in.readDouble();
        freightCouponAmount = in.readDouble();
        isIdCardVerifyRequired = in.readInt();
        merchantList = in.createTypedArrayList(MerchantList.CREATOR);
        presUrls = in.readString();
        productAmount = in.readDouble();
        promotionSavedAmount = in.readDouble();
        receiverStatus = in.readInt();
        referralCodeAmount = in.readInt();
        totalDeliveryFee = in.readDouble();
        totalNum = in.readInt();
        totalPointsPrice = in.readInt();
        totalSavedAmount = in.readDouble();
        totalTax = in.readInt();
        totalWeight = in.readInt();
        userId = in.readLong();
        storeName = in.readString();
        totalAmount = in.readDouble();
        finalAmount = in.readDouble();
        sessionId = in.readString();
        children = in.createTypedArrayList(CheckoutBean.CREATOR);
        deliveryType = in.readInt();
        orderId = in.readLong();
        freightAmount = in.readDouble();
        packageAmount = in.readDouble();
    }

    public static final Creator<CheckoutBean> CREATOR = new Creator<CheckoutBean>() {
        @Override
        public CheckoutBean createFromParcel(Parcel in) {
            return new CheckoutBean(in);
        }

        @Override
        public CheckoutBean[] newArray(int size) {
            return new CheckoutBean[size];
        }
    };

    public int getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }

    public void setDeliveryInfo(WalmartCheckoutBean.DeliveryInfo deliveryInfo) {
        this.deliveryInfo = deliveryInfo;
    }
    public WalmartCheckoutBean.DeliveryInfo getDeliveryInfo() {
        return deliveryInfo;
    }

    public void setChildren(List<CheckoutBean> children) {
        this.children = children;
    }
    public List<CheckoutBean> getChildren() {
        return children;
    }
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    public String getSessionId() {
        return sessionId;
    }
    public void setFinalAmount(double finalAmount) {
        this.finalAmount = finalAmount;
    }
    public double getFinalAmount() {
        return finalAmount;
    }

    public void setPayGatewayList(List<PayGatewayListBean.PayGatewayList> payGatewayList) {
        this.payGatewayList = payGatewayList;
    }
    public List<PayGatewayListBean.PayGatewayList> getPayGatewayList() {
        return payGatewayList;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public double getTotalAmount() {
        return totalAmount;
    }

    public void setMpList(List<MpList> mpList) {
        this.mpList = mpList;
    }
    public List<MpList> getMpList() {
        return mpList;
    }
    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }
    public String getStoreName() {
        return storeName;
    }

    public void setReceiveAddress(ReceiveAddress receiveAddress) {
        this.receiveAddress = receiveAddress;
    }
    public ReceiveAddress getReceiveAddress() {
        return receiveAddress;
    }

    public void setReceiver(Receiver receiver) {
        this.receiver = receiver;
    }

    public Receiver getReceiver() {
        return receiver;
    }

    public void setAllCoupon(AllCoupon allCoupon) {
        this.allCoupon = allCoupon;
    }

    public AllCoupon getAllCoupon() {
        return allCoupon;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public void setBrokerage(Brokerage brokerage) {
        this.brokerage = brokerage;
    }

    public Brokerage getBrokerage() {
        return brokerage;
    }

    public void setBusinessType(int businessType) {
        this.businessType = businessType;
    }

    public int getBusinessType() {
        return businessType;
    }

    public void setCouponAmount(double couponAmount) {
        this.couponAmount = couponAmount;
    }

    public double getCouponAmount() {
        return couponAmount;
    }

    public void setDeliveryTimeList(List<DeliveryTime> deliveryTimeList) {
        this.deliveryTimeList = deliveryTimeList;
    }

    public List<DeliveryTime> getDeliveryTimeList() {
        return deliveryTimeList;
    }

    public void setExpenseList(List<ExpenseList> expenseList) {
        this.expenseList = expenseList;
    }

    public List<ExpenseList> getExpenseList() {
        return expenseList;
    }

    public void setExt(Ext ext) {
        this.ext = ext;
    }

    public Ext getExt() {
        return ext;
    }

    public void setFreightCouponAmount(double freightCouponAmount) {
        this.freightCouponAmount = freightCouponAmount;
    }

    public double getFreightCouponAmount() {
        return freightCouponAmount;
    }

    public void setGiftCard(GiftCard giftCard) {
        this.giftCard = giftCard;
    }

    public GiftCard getGiftCard() {
        return giftCard;
    }

    public void setIsIdCardVerifyRequired(int isIdCardVerifyRequired) {
        this.isIdCardVerifyRequired = isIdCardVerifyRequired;
    }

    public int getIsIdCardVerifyRequired() {
        return isIdCardVerifyRequired;
    }

    public void setMerchantDeliveryModeList(List<DeliveryModeListBean> merchantDeliveryModeList) {
        this.merchantDeliveryModeList = merchantDeliveryModeList;
    }

    public List<DeliveryModeListBean> getMerchantDeliveryModeList() {
        return merchantDeliveryModeList;
    }

    public void setMerchantList(List<MerchantList> merchantList) {
        this.merchantList = merchantList;
    }

    public List<MerchantList> getMerchantList() {
        return merchantList;
    }

    public void setOrderInvoice(OrderInvoice orderInvoice) {
        this.orderInvoice = orderInvoice;
    }

    public OrderInvoice getOrderInvoice() {
        return orderInvoice;
    }

    public void setOrderReferralCode(OrderReferralCode orderReferralCode) {
        this.orderReferralCode = orderReferralCode;
    }

    public OrderReferralCode getOrderReferralCode() {
        return orderReferralCode;
    }

    public void setPayments(List<Payments> payments) {
        this.payments = payments;
    }

    public List<Payments> getPayments() {
        return payments;
    }

    public void setPoints(Points points) {
        this.points = points;
    }

    public Points getPoints() {
        return points;
    }

    public String getPresUrls() {
        return presUrls;
    }

    public void setPresUrls(String presUrls) {
        this.presUrls = presUrls;
    }

    public void setProductAmount(double productAmount) {
        this.productAmount = productAmount;
    }

    public double getProductAmount() {
        return productAmount;
    }

    public void setPromotionSavedAmount(double promotionSavedAmount) {
        this.promotionSavedAmount = promotionSavedAmount;
    }

    public double getPromotionSavedAmount() {
        return promotionSavedAmount;
    }

    public void setReceiverStatus(int receiverStatus) {
        this.receiverStatus = receiverStatus;
    }

    public int getReceiverStatus() {
        return receiverStatus;
    }

    public void setReferralCodeAmount(int referralCodeAmount) {
        this.referralCodeAmount = referralCodeAmount;
    }

    public int getReferralCodeAmount() {
        return referralCodeAmount;
    }

    public void setSwitches(Switches switches) {
        this.switches = switches;
    }

    public Switches getSwitches() {
        return switches;
    }

    public void setTotalDeliveryFee(double totalDeliveryFee) {
        this.totalDeliveryFee = totalDeliveryFee;
    }

    public double getTotalDeliveryFee() {
        return totalDeliveryFee;
    }

    public void setTotalNum(int totalNum) {
        this.totalNum = totalNum;
    }

    public int getTotalNum() {
        return totalNum;
    }

    public void setTotalPointsPrice(int totalPointsPrice) {
        this.totalPointsPrice = totalPointsPrice;
    }

    public int getTotalPointsPrice() {
        return totalPointsPrice;
    }

    public void setTotalSavedAmount(double totalSavedAmount) {
        this.totalSavedAmount = totalSavedAmount;
    }

    public double getTotalSavedAmount() {
        return totalSavedAmount;
    }

    public void setTotalTax(int totalTax) {
        this.totalTax = totalTax;
    }

    public int getTotalTax() {
        return totalTax;
    }

    public void setTotalWeight(int totalWeight) {
        this.totalWeight = totalWeight;
    }

    public int getTotalWeight() {
        return totalWeight;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeDouble(amount);
        parcel.writeInt(businessType);
        parcel.writeDouble(couponAmount);
        parcel.writeDouble(freightCouponAmount);
        parcel.writeInt(isIdCardVerifyRequired);
        parcel.writeTypedList(merchantList);
        parcel.writeString(presUrls);
        parcel.writeDouble(productAmount);
        parcel.writeDouble(promotionSavedAmount);
        parcel.writeInt(receiverStatus);
        parcel.writeInt(referralCodeAmount);
        parcel.writeDouble(totalDeliveryFee);
        parcel.writeInt(totalNum);
        parcel.writeInt(totalPointsPrice);
        parcel.writeDouble(totalSavedAmount);
        parcel.writeInt(totalTax);
        parcel.writeInt(totalWeight);
        parcel.writeLong(userId);
        parcel.writeString(storeName);
        parcel.writeDouble(totalAmount);
        parcel.writeDouble(finalAmount);
        parcel.writeString(sessionId);
        parcel.writeTypedList(children);
        parcel.writeInt(deliveryType);
    }

    public static class AllCoupon {
        private int availableQuantity;
        private double actualPayAmount;
        private List<CouponListBean> orderCoupons;
        private List<CouponListBean> freightCoupons;
        private double preferentialPrice;
        private int selected;
        private int selectedCount;
        private List<CouponListBean> tempCoupons;

        public void setActualPayAmount(double actualPayAmount) {
            this.actualPayAmount = actualPayAmount;
        }

        public double getActualPayAmount() {
            return actualPayAmount;
        }

        public void setAvailableQuantity(int availableQuantity) {
            this.availableQuantity = availableQuantity;
        }

        public int getAvailableQuantity() {
            return availableQuantity;
        }

        public void setOrderCoupons(List<CouponListBean> orderCoupons) {
            this.orderCoupons = orderCoupons;
        }

        public List<CouponListBean> getOrderCoupons() {
            return orderCoupons;
        }

        public List<CouponListBean> getFreightCoupons() {
            return freightCoupons;
        }

        public void setFreightCoupons(List<CouponListBean> freightCoupons) {
            this.freightCoupons = freightCoupons;
        }

        public void setPreferentialPrice(double preferentialPrice) {
            this.preferentialPrice = preferentialPrice;
        }

        public double getPreferentialPrice() {
            return preferentialPrice;
        }

        public void setSelected(int selected) {
            this.selected = selected;
        }

        public int getSelected() {
            return selected;
        }

        public void setSelectedCount(int selectedCount) {
            this.selectedCount = selectedCount;
        }

        public int getSelectedCount() {
            return selectedCount;
        }

        public void setTempCoupons(List<CouponListBean> tempCoupons) {
            this.tempCoupons = tempCoupons;
        }

        public List<CouponListBean> getTempCoupons() {
            return tempCoupons;
        }

    }

    public static class CouponListBean {
        /**
         * moneyRule : 满1减10
         * isAvailable : 0
         * unavailableReason : 所结算的商品中没有符合条件的商品
         * isGroupMultiSelect : 0
         * hasUniversal : 0
         * startTimeStr : 2021/06/19
         * themeId : 2106180000006795
         * userPayLimit : []
         * couponId : 2106190000000003
         * type : 1
         * couponLimitType : 0
         * mpIdList : []
         * individualLimit : 1
         * merchantName : Test活动商家1
         * themeTitle : 减10元优惠券
         * merchantId : 2106170000005923
         * useNum : 0.0000
         * hasLast : 0
         * useRange : 1
         * couponDeductionType : 0
         * startTime : 1624071814000
         * couponDiscountType : 0
         * selected : 0
         * overDate : 0
         * orderProductIds : []
         * canShare : 0
         * themeType : 11
         * couponValue : 10.0000
         * refDescription : 每个帐号限用数量:1
         * couponUseType : 1
         * endTimeStr : 2021/09/27
         * endTime : 1632711814000
         * themeDesc : kkkk
         * useLimit : 1.0000
         * couponCode : DEAF0CD9C7B3C7B8
         * channelCodes : ["110001","110002","110003","120001"]
         * payLimitStr : 不限支付方式
         */
        public String moneyRule;//"满12.00减1.96",
        //0不可使用 1可使用
        public int isAvailable;
        public String unavailableReason;
        public int isGroupMultiSelect;
        //是否通用券：0.否、1.是
        public int hasUniversal;
        public String startTimeStr;
        public long themeId;
        public List<String> userPayLimit;
        public long couponId;
        public int type;
        public int couponLimitType;
        public List<String> mpIdList;
        public int individualLimit;
        public String merchantName;
        public String themeTitle;
        public long merchantId;
        public String useNum;
        //是否余额券：0.否、1.是
        public int hasLast;
        public int useRange;
        public int couponDeductionType;
        public long startTime;
        public int couponDiscountType;
        public int selected;
        public int overDate;
        public List<String> orderProductIds;
        public int canShare;
        //0 店铺券 11 平台券
        public int themeType;
        public int isSuperposition;//1表示该券可叠加，=0表示不可叠加
        public int superpositionNum;//表示该券活动配置的最多可叠加的次数
        public int maxSuperpositionNum;//表示该订单在同类型可叠加券数量
        public String couponValue;
        public String couponValueNow; //余额券余额
        public String refDescription;
        public int couponUseType;
        public String endTimeStr;
        public long endTime;
        public String themeDesc;
        public String useLimit;
        public String couponCode;
        public List<String> channelCodes;
        public String payLimitStr;
        //"满12元可用",     ---优惠券门槛文案：满N元可用
        public String couponThreshold;
        //1运费券 0是其他
        public String native_coupon_status;
        //优惠券描述
        public String desc;

        public String getMoneyRule() {
            return moneyRule;
        }

        public void setMoneyRule(String moneyRule) {
            this.moneyRule = moneyRule;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public String getUnavailableReason() {
            return unavailableReason;
        }

        public void setUnavailableReason(String unavailableReason) {
            this.unavailableReason = unavailableReason;
        }

        public int getIsGroupMultiSelect() {
            return isGroupMultiSelect;
        }

        public void setIsGroupMultiSelect(int isGroupMultiSelect) {
            this.isGroupMultiSelect = isGroupMultiSelect;
        }

        public int getHasUniversal() {
            return hasUniversal;
        }

        public void setHasUniversal(int hasUniversal) {
            this.hasUniversal = hasUniversal;
        }

        public String getStartTimeStr() {
            return startTimeStr;
        }

        public void setStartTimeStr(String startTimeStr) {
            this.startTimeStr = startTimeStr;
        }

        public long getThemeId() {
            return themeId;
        }

        public void setThemeId(long themeId) {
            this.themeId = themeId;
        }

        public List<String> getUserPayLimit() {
            return userPayLimit;
        }

        public void setUserPayLimit(List<String> userPayLimit) {
            this.userPayLimit = userPayLimit;
        }

        public long getCouponId() {
            return couponId;
        }

        public void setCouponId(long couponId) {
            this.couponId = couponId;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getCouponLimitType() {
            return couponLimitType;
        }

        public void setCouponLimitType(int couponLimitType) {
            this.couponLimitType = couponLimitType;
        }

        public List<String> getMpIdList() {
            return mpIdList;
        }

        public void setMpIdList(List<String> mpIdList) {
            this.mpIdList = mpIdList;
        }

        public int getIndividualLimit() {
            return individualLimit;
        }

        public void setIndividualLimit(int individualLimit) {
            this.individualLimit = individualLimit;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getThemeTitle() {
            return themeTitle;
        }

        public void setThemeTitle(String themeTitle) {
            this.themeTitle = themeTitle;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getUseNum() {
            return useNum;
        }

        public void setUseNum(String useNum) {
            this.useNum = useNum;
        }

        public int getHasLast() {
            return hasLast;
        }

        public void setHasLast(int hasLast) {
            this.hasLast = hasLast;
        }

        public int getUseRange() {
            return useRange;
        }

        public void setUseRange(int useRange) {
            this.useRange = useRange;
        }

        public int getCouponDeductionType() {
            return couponDeductionType;
        }

        public void setCouponDeductionType(int couponDeductionType) {
            this.couponDeductionType = couponDeductionType;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public int getCouponDiscountType() {
            return couponDiscountType;
        }

        public void setCouponDiscountType(int couponDiscountType) {
            this.couponDiscountType = couponDiscountType;
        }

        public int getSelected() {
            return selected;
        }

        public void setSelected(int selected) {
            this.selected = selected;
        }

        public int getOverDate() {
            return overDate;
        }

        public void setOverDate(int overDate) {
            this.overDate = overDate;
        }

        public List<String> getOrderProductIds() {
            return orderProductIds;
        }

        public void setOrderProductIds(List<String> orderProductIds) {
            this.orderProductIds = orderProductIds;
        }

        public int getCanShare() {
            return canShare;
        }

        public void setCanShare(int canShare) {
            this.canShare = canShare;
        }

        public int getThemeType() {
            return themeType;
        }

        public void setThemeType(int themeType) {
            this.themeType = themeType;
        }

        public int getIsSuperposition() {
            return isSuperposition;
        }

        public void setIsSuperposition(int isSuperposition) {
            this.isSuperposition = isSuperposition;
        }

        public int getSuperpositionNum() {
            return superpositionNum;
        }

        public void setSuperpositionNum(int superpositionNum) {
            this.superpositionNum = superpositionNum;
        }

        public int getMaxSuperpositionNum() {
            return maxSuperpositionNum;
        }

        public void setMaxSuperpositionNum(int maxSuperpositionNum) {
            this.maxSuperpositionNum = maxSuperpositionNum;
        }

        public String getCouponValue() {
            return couponValue;
        }

        public void setCouponValue(String couponValue) {
            this.couponValue = couponValue;
        }

        public String getRefDescription() {
            return refDescription;
        }

        public void setRefDescription(String refDescription) {
            this.refDescription = refDescription;
        }

        public int getCouponUseType() {
            return couponUseType;
        }

        public void setCouponUseType(int couponUseType) {
            this.couponUseType = couponUseType;
        }

        public String getEndTimeStr() {
            return endTimeStr;
        }

        public void setEndTimeStr(String endTimeStr) {
            this.endTimeStr = endTimeStr;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public String getThemeDesc() {
            return themeDesc;
        }

        public void setThemeDesc(String themeDesc) {
            this.themeDesc = themeDesc;
        }

        public String getUseLimit() {
            return useLimit;
        }

        public void setUseLimit(String useLimit) {
            this.useLimit = useLimit;
        }

        public String getCouponCode() {
            return couponCode;
        }

        public void setCouponCode(String couponCode) {
            this.couponCode = couponCode;
        }

        public List<String> getChannelCodes() {
            return channelCodes;
        }

        public void setChannelCodes(List<String> channelCodes) {
            this.channelCodes = channelCodes;
        }

        public String getPayLimitStr() {
            return payLimitStr;
        }

        public void setPayLimitStr(String payLimitStr) {
            this.payLimitStr = payLimitStr;
        }

        public String getCouponValueNow() {
            return couponValueNow;
        }

        public void setCouponValueNow(String couponValueNow) {
            this.couponValueNow = couponValueNow;
        }

        public String getCouponThreshold() {
            return couponThreshold;
        }

        public void setCouponThreshold(String couponThreshold) {
            this.couponThreshold = couponThreshold;
        }

        public String getNative_coupon_status() {
            return native_coupon_status;
        }

        public void setNative_coupon_status(String native_coupon_status) {
            this.native_coupon_status = native_coupon_status;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }
    }

    public static class Brokerage {

        private boolean available;
        private int isAvailable;
        private int residualAmount;
        private int usageAmount;

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public boolean getAvailable() {
            return available;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setResidualAmount(int residualAmount) {
            this.residualAmount = residualAmount;
        }

        public int getResidualAmount() {
            return residualAmount;
        }

        public void setUsageAmount(int usageAmount) {
            this.usageAmount = usageAmount;
        }

        public int getUsageAmount() {
            return usageAmount;
        }

    }

    public static class Ext {

        private List<WcActivity> wcActivity;
        public void setWcActivity(List<WcActivity> wcActivity) {
            this.wcActivity = wcActivity;
        }
        public List<WcActivity> getWcActivity() {
            return wcActivity;
        }

    }

    public static class WcActivity {

        private String activityCode;
        private String activityImg;
        private int channelSource;
        private long couponThemeId;
        private double deductAmount;
        private long endTime;
        private int lastSelected;
        private long startTime;
        private double threshold;
        private long totalLimit;
        private String userLimit;
        public void setActivityCode(String activityCode) {
            this.activityCode = activityCode;
        }
        public String getActivityCode() {
            return activityCode;
        }

        public void setActivityImg(String activityImg) {
            this.activityImg = activityImg;
        }
        public String getActivityImg() {
            return activityImg;
        }

        public void setChannelSource(int channelSource) {
            this.channelSource = channelSource;
        }
        public int getChannelSource() {
            return channelSource;
        }

        public void setCouponThemeId(long couponThemeId) {
            this.couponThemeId = couponThemeId;
        }
        public long getCouponThemeId() {
            return couponThemeId;
        }

        public void setDeductAmount(double deductAmount) {
            this.deductAmount = deductAmount;
        }
        public double getDeductAmount() {
            return deductAmount;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setLastSelected(int lastSelected) {
            this.lastSelected = lastSelected;
        }
        public int getLastSelected() {
            return lastSelected;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        public long getStartTime() {
            return startTime;
        }

        public void setThreshold(double threshold) {
            this.threshold = threshold;
        }
        public double getThreshold() {
            return threshold;
        }

        public void setTotalLimit(long totalLimit) {
            this.totalLimit = totalLimit;
        }
        public long getTotalLimit() {
            return totalLimit;
        }

        public void setUserLimit(String userLimit) {
            this.userLimit = userLimit;
        }
        public String getUserLimit() {
            return userLimit;
        }

    }

    public static class ExpenseList {

        private String label;
        private String operator;
        private String value;

        public void setLabel(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public String getOperator() {
            return operator;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

    }

    public static class GiftCard {

        private boolean available;
        private int availableAmount;
        private int isAvailable;
        private int usageAmount;

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public boolean getAvailable() {
            return available;
        }

        public void setAvailableAmount(int availableAmount) {
            this.availableAmount = availableAmount;
        }

        public int getAvailableAmount() {
            return availableAmount;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setUsageAmount(int usageAmount) {
            this.usageAmount = usageAmount;
        }

        public int getUsageAmount() {
            return usageAmount;
        }

    }

    public static class ProductList {

        private double amount;
        private int isGift;
        private int isVatInvoice;
        private String itemId;
        private long mpId;
        private int mpType;
        private String name;
        private int num;
        private double originalPrice;
        private String picUrl;
        private double price;
        private double productAddPriceAmount;
        private double productAmount;
        private List<PropertyTagBean> propertyTags;
        private int purchaseType;
        private int singlePromFlag;
        private int singlePromProdAmount;
        private int singlePromotionSavedAmount;
        private int stock;
        private int limitNum;
        private int supportInvoiceType;
        private int tax;
        private int totalGroupAmount;
        private int totalGroupPrice;
        private int totalIngredientAmount;
        private int totalIngredientPrice;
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
        private int usedPoints;
        private int weight;
        private int isMedicalRx;//是否处方药，1是显示 0否不显示
        private int goodsType;//"商品类型:1-保税、2-直邮、3-国内贸易"
        private String declarePlan; //申报方案
        private String warehouseCode; //仓库编码
        private String warehouseName; //仓库名称

        private String checkProductAttr;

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

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public double getAmount() {
            return amount;
        }

        public void setIsGift(int isGift) {
            this.isGift = isGift;
        }

        public int getIsGift() {
            return isGift;
        }

        public void setIsVatInvoice(int isVatInvoice) {
            this.isVatInvoice = isVatInvoice;
        }

        public int getIsVatInvoice() {
            return isVatInvoice;
        }

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }

        public String getItemId() {
            return itemId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpType(int mpType) {
            this.mpType = mpType;
        }

        public int getMpType() {
            return mpType;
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

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public double getOriginalPrice() {
            return originalPrice;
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

        public void setProductAddPriceAmount(double productAddPriceAmount) {
            this.productAddPriceAmount = productAddPriceAmount;
        }

        public double getProductAddPriceAmount() {
            return productAddPriceAmount;
        }

        public void setProductAmount(double productAmount) {
            this.productAmount = productAmount;
        }

        public double getProductAmount() {
            return productAmount;
        }

        public void setPropertyTags(List<PropertyTagBean> propertyTags) {
            this.propertyTags = propertyTags;
        }

        public List<PropertyTagBean> getPropertyTags() {
            return propertyTags;
        }

        public void setPurchaseType(int purchaseType) {
            this.purchaseType = purchaseType;
        }

        public int getPurchaseType() {
            return purchaseType;
        }

        public void setSinglePromFlag(int singlePromFlag) {
            this.singlePromFlag = singlePromFlag;
        }

        public int getSinglePromFlag() {
            return singlePromFlag;
        }

        public void setSinglePromProdAmount(int singlePromProdAmount) {
            this.singlePromProdAmount = singlePromProdAmount;
        }

        public int getSinglePromProdAmount() {
            return singlePromProdAmount;
        }

        public void setSinglePromotionSavedAmount(int singlePromotionSavedAmount) {
            this.singlePromotionSavedAmount = singlePromotionSavedAmount;
        }

        public int getSinglePromotionSavedAmount() {
            return singlePromotionSavedAmount;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }

        public int getStock() {
            return stock;
        }

        public int getLimitNum() {
            return limitNum;
        }

        public void setLimitNum(int limitNum) {
            this.limitNum = limitNum;
        }

        public void setSupportInvoiceType(int supportInvoiceType) {
            this.supportInvoiceType = supportInvoiceType;
        }

        public int getSupportInvoiceType() {
            return supportInvoiceType;
        }

        public void setTax(int tax) {
            this.tax = tax;
        }

        public int getTax() {
            return tax;
        }

        public void setTotalGroupAmount(int totalGroupAmount) {
            this.totalGroupAmount = totalGroupAmount;
        }

        public int getTotalGroupAmount() {
            return totalGroupAmount;
        }

        public void setTotalGroupPrice(int totalGroupPrice) {
            this.totalGroupPrice = totalGroupPrice;
        }

        public int getTotalGroupPrice() {
            return totalGroupPrice;
        }

        public void setTotalIngredientAmount(int totalIngredientAmount) {
            this.totalIngredientAmount = totalIngredientAmount;
        }

        public int getTotalIngredientAmount() {
            return totalIngredientAmount;
        }

        public void setTotalIngredientPrice(int totalIngredientPrice) {
            this.totalIngredientPrice = totalIngredientPrice;
        }

        public int getTotalIngredientPrice() {
            return totalIngredientPrice;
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

        public void setUsedPoints(int usedPoints) {
            this.usedPoints = usedPoints;
        }

        public int getUsedPoints() {
            return usedPoints;
        }

        public void setWeight(int weight) {
            this.weight = weight;
        }

        public int getWeight() {
            return weight;
        }

        public int getIsMedicalRx() {
            return isMedicalRx;
        }

        public void setIsMedicalRx(int isMedicalRx) {
            this.isMedicalRx = isMedicalRx;
        }

        public int getGoodsType() {
            return goodsType;
        }

        public void setGoodsType(int goodsType) {
            this.goodsType = goodsType;
        }

        public String getDeclarePlan() {
            return declarePlan;
        }

        public void setDeclarePlan(String declarePlan) {
            this.declarePlan = declarePlan;
        }

        public String getWarehouseCode() {
            return warehouseCode;
        }

        public void setWarehouseCode(String warehouseCode) {
            this.warehouseCode = warehouseCode;
        }

        public String getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(String warehouseName) {
            this.warehouseName = warehouseName;
        }
    }

    public static class PropertyTagBean {
        public String name;
        public String value;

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

    public static class MerchantList implements Parcelable {

        private double amount;
        private String bgColor;
        private double deliveryFee;
        private String fontColor;
        private String iconText;
        private int id;
        private long merchantId;
        private String merchantName;
        private int operateType; //商家经营类型  0到家商家，1实物类商家，2跨境购商家，3服务类商家
        private int pointsPrice;
        private List<ProductList> productList;
        private boolean showServiceDateTime;
        private int tax;
        private int totalNum;
        private double totalWeight;
        private double grossWeightOutFee;
        private String storeId;
        private String storeName;
        private SelfStation selfStation;
        private boolean containDirectDelivery;//是否直邮

        //联系商家的手机号
        private String storeContactMobile;
        /**
         * 商家支持发票的状态。0：不支持 1:支持
         */
        private int supportInvoice;

        /**
         * 备注信息
         */
        private String remark;

        private double distanceHour;

        public void setDistanceHour(double distanceHour) {
            this.distanceHour = distanceHour;
        }

        public double geDistanceHour() {
            return distanceHour;
        }

        @DrawableRes
        public int getShopLabelImageRes() {
            if (ShopType.TYPE_SERVICE == getOperateType()) {
                return R.mipmap.ic_label_markets;
            } /*else if (ShopType.TYPE_OVERSEAS.equals(getShop_type()) && getNational_ornot() == 1) {
                return R.mipmap.ic_label_overseas;
            } else if (ShopType.TYPE_SELF.equals(getShop_type()) && getNational_ornot() != 1) {
                return R.mipmap.ic_label_self_run;
            }*/ else {
                return 0;
            }
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public double getAmount() {
            return amount;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setDeliveryFee(double deliveryFee) {
            this.deliveryFee = deliveryFee;
        }

        public double getDeliveryFee() {
            return deliveryFee;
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

        public void setId(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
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

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public int getOperateType() {
            return operateType;
        }

        public void setPointsPrice(int pointsPrice) {
            this.pointsPrice = pointsPrice;
        }

        public int getPointsPrice() {
            return pointsPrice;
        }

        public void setProductList(List<ProductList> productList) {
            this.productList = productList;
        }

        public List<ProductList> getProductList() {
            return productList;
        }

        public void setShowServiceDateTime(boolean showServiceDateTime) {
            this.showServiceDateTime = showServiceDateTime;
        }

        public boolean getShowServiceDateTime() {
            return showServiceDateTime;
        }

        public void setTax(int tax) {
            this.tax = tax;
        }

        public int getTax() {
            return tax;
        }

        public void setTotalNum(int totalNum) {
            this.totalNum = totalNum;
        }

        public int getTotalNum() {
            return totalNum;
        }

        public void setTotalWeight(double totalWeight) {
            this.totalWeight = totalWeight;
        }

        public double getTotalWeight() {
            return totalWeight;
        }

        public double getGrossWeightOutFee() {
            return grossWeightOutFee;
        }

        public void setGrossWeightOutFee(double grossWeightOutFee) {
            this.grossWeightOutFee = grossWeightOutFee;
        }

        public String getStoreId() {
            return storeId;
        }

        public void setStoreId(String storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public SelfStation getSelfStation() {
            return selfStation;
        }

        public void setSelfStation(SelfStation selfStation) {
            this.selfStation = selfStation;
        }

        public boolean isContainDirectDelivery() {
            return containDirectDelivery;
        }

        public void setContainDirectDelivery(boolean containDirectDelivery) {
            this.containDirectDelivery = containDirectDelivery;
        }

        public String getStoreContactMobile() {
            return storeContactMobile;
        }

        public void setStoreContactMobile(String storeContactMobile) {
            this.storeContactMobile = storeContactMobile;
        }

        public int getSupportInvoice() {
            return supportInvoice;
        }

        public void setSupportInvoice(int supportInvoice) {
            this.supportInvoice = supportInvoice;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeDouble(this.amount);
            dest.writeString(this.bgColor);
            dest.writeDouble(this.deliveryFee);
            dest.writeString(this.fontColor);
            dest.writeString(this.iconText);
            dest.writeInt(this.id);
            dest.writeLong(this.merchantId);
            dest.writeString(this.merchantName);
            dest.writeInt(this.operateType);
            dest.writeInt(this.pointsPrice);
            dest.writeList(this.productList);
            dest.writeByte(this.showServiceDateTime ? (byte) 1 : (byte) 0);
            dest.writeInt(this.tax);
            dest.writeInt(this.totalNum);
            dest.writeDouble(this.totalWeight);
            dest.writeDouble(this.grossWeightOutFee);
            dest.writeString(this.storeId);
            dest.writeString(this.storeName);
            dest.writeParcelable(this.selfStation, flags);
            dest.writeByte(this.containDirectDelivery ? (byte) 1 : (byte) 0);
            dest.writeString(this.storeContactMobile);
            dest.writeInt(this.supportInvoice);
            dest.writeString(this.remark);
            dest.writeDouble(this.distanceHour);
        }

        public MerchantList() {
        }

        protected MerchantList(Parcel in) {
            this.amount = in.readDouble();
            this.bgColor = in.readString();
            this.deliveryFee = in.readDouble();
            this.fontColor = in.readString();
            this.iconText = in.readString();
            this.id = in.readInt();
            this.merchantId = in.readLong();
            this.merchantName = in.readString();
            this.operateType = in.readInt();
            this.pointsPrice = in.readInt();
            this.productList = new ArrayList<ProductList>();
            in.readList(this.productList, ProductList.class.getClassLoader());
            this.showServiceDateTime = in.readByte() != 0;
            this.tax = in.readInt();
            this.totalNum = in.readInt();
            this.totalWeight = in.readDouble();
            this.grossWeightOutFee = in.readDouble();
            this.storeId = in.readString();
            this.storeName = in.readString();
            this.selfStation = in.readParcelable(SelfStation.class.getClassLoader());
            this.containDirectDelivery = in.readByte() != 0;
            this.storeContactMobile = in.readString();
            this.supportInvoice = in.readInt();
            this.remark = in.readString();
            this.distanceHour = in.readDouble();
        }

        public static final Parcelable.Creator<MerchantList> CREATOR = new Parcelable.Creator<MerchantList>() {
            @Override
            public MerchantList createFromParcel(Parcel source) {
                return new MerchantList(source);
            }

            @Override
            public MerchantList[] newArray(int size) {
                return new MerchantList[size];
            }
        };
    }

    public static class SelfStation implements Parcelable {
        /**
         * "cityCode":"null",
         * "detailAddress":"江西省九江市浔阳区人民路街道庐山南路丽景湾花园(长虹大道辅路)",
         * "id":243,
         * "lat":"29.70699499999999915189619059674441814422607421875",
         * "lng":"116.0034480000000058907971833832561969757080078125",
         * "orgName":"九江星星自提点"
         */
        public String contactMobile;
        public String orgName;
        public String city;
        public String cityCode;
        public String provinceCode;
        public String commanderUserMobile;
        public String contactPerson;
        public long commanderUserId;
        public String regionCode;
        public String province;
        public String detailAddress;
        public long id;
        public int attributionType;
        public String region;
        public String lat;
        public String lng;

        public String getContactMobile() {
            return contactMobile;
        }

        public void setContactMobile(String contactMobile) {
            this.contactMobile = contactMobile;
        }

        public String getOrgName() {
            return orgName;
        }

        public void setOrgName(String orgName) {
            this.orgName = orgName;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getCityCode() {
            return cityCode;
        }

        public void setCityCode(String cityCode) {
            this.cityCode = cityCode;
        }

        public String getProvinceCode() {
            return provinceCode;
        }

        public void setProvinceCode(String provinceCode) {
            this.provinceCode = provinceCode;
        }

        public String getCommanderUserMobile() {
            return commanderUserMobile;
        }

        public void setCommanderUserMobile(String commanderUserMobile) {
            this.commanderUserMobile = commanderUserMobile;
        }

        public String getContactPerson() {
            return contactPerson;
        }

        public void setContactPerson(String contactPerson) {
            this.contactPerson = contactPerson;
        }

        public long getCommanderUserId() {
            return commanderUserId;
        }

        public void setCommanderUserId(long commanderUserId) {
            this.commanderUserId = commanderUserId;
        }

        public String getRegionCode() {
            return regionCode;
        }

        public void setRegionCode(String regionCode) {
            this.regionCode = regionCode;
        }

        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public int getAttributionType() {
            return attributionType;
        }

        public void setAttributionType(int attributionType) {
            this.attributionType = attributionType;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getLat() {
            return lat;
        }

        public void setLat(String lat) {
            this.lat = lat;
        }

        public String getLng() {
            return lng;
        }

        public void setLng(String lng) {
            this.lng = lng;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(this.contactMobile);
            dest.writeString(this.orgName);
            dest.writeString(this.city);
            dest.writeString(this.cityCode);
            dest.writeString(this.provinceCode);
            dest.writeString(this.commanderUserMobile);
            dest.writeString(this.contactPerson);
            dest.writeLong(this.commanderUserId);
            dest.writeString(this.regionCode);
            dest.writeString(this.province);
            dest.writeString(this.detailAddress);
            dest.writeLong(this.id);
            dest.writeInt(this.attributionType);
            dest.writeString(this.region);
            dest.writeString(this.lat);
            dest.writeString(this.lng);
        }

        public SelfStation() {
        }

        protected SelfStation(Parcel in) {
            this.contactMobile = in.readString();
            this.orgName = in.readString();
            this.city = in.readString();
            this.cityCode = in.readString();
            this.provinceCode = in.readString();
            this.commanderUserMobile = in.readString();
            this.contactPerson = in.readString();
            this.commanderUserId = in.readLong();
            this.regionCode = in.readString();
            this.province = in.readString();
            this.detailAddress = in.readString();
            this.id = in.readLong();
            this.attributionType = in.readInt();
            this.region = in.readString();
            this.lat = in.readString();
            this.lng = in.readString();
        }

        public static final Parcelable.Creator<SelfStation> CREATOR = new Parcelable.Creator<SelfStation>() {
            @Override
            public SelfStation createFromParcel(Parcel source) {
                return new SelfStation(source);
            }

            @Override
            public SelfStation[] newArray(int size) {
                return new SelfStation[size];
            }
        };
    }

    public static class Invoice {
        /**
         * {
         * "invoiceMode":2,
         * "invoiceTitleContent":"联盛易佳电子商务有限公司",
         * "invoiceTitleType":2,
         * "invoiceType":1,
         * "isNeedDetails":1,
         * "taxpayerIdentificationCode":"91360403314613600C"
         * }
         */
        private int invoiceMode;
        private int invoiceType;
        private String invoiceTitleContent;
        private int invoiceTitleType;//1 个人  2 企业
        private int isNeedDetails;
        private String taxpayerIdentificationCode;

        public void setInvoiceMode(int invoiceMode) {
            this.invoiceMode = invoiceMode;
        }

        public int getInvoiceMode() {
            return invoiceMode;
        }

        public void setInvoiceType(int invoiceType) {
            this.invoiceType = invoiceType;
        }

        public int getInvoiceType() {
            return invoiceType;
        }

        public String getInvoiceTitleContent() {
            return invoiceTitleContent;
        }

        public void setInvoiceTitleContent(String invoiceTitleContent) {
            this.invoiceTitleContent = invoiceTitleContent;
        }

        public int getInvoiceTitleType() {
            return invoiceTitleType;
        }

        public void setInvoiceTitleType(int invoiceTitleType) {
            this.invoiceTitleType = invoiceTitleType;
        }

        public int getIsNeedDetails() {
            return isNeedDetails;
        }

        public void setIsNeedDetails(int isNeedDetails) {
            this.isNeedDetails = isNeedDetails;
        }

        public String getTaxpayerIdentificationCode() {
            return taxpayerIdentificationCode;
        }

        public void setTaxpayerIdentificationCode(String taxpayerIdentificationCode) {
            this.taxpayerIdentificationCode = taxpayerIdentificationCode;
        }
    }

    public static class InvoiceModes {
        //开票方式。1电子发票，2纸质发票
        private int invoiceMode;
        //开票方式名称
        private String invoiceModeName;
        //开票方式是否可用。1可用，0不可用
        private int isAvailable;

        public void setInvoiceMode(int invoiceMode) {
            this.invoiceMode = invoiceMode;
        }

        public int getInvoiceMode() {
            return invoiceMode;
        }

        public void setInvoiceModeName(String invoiceModeName) {
            this.invoiceModeName = invoiceModeName;
        }

        public String getInvoiceModeName() {
            return invoiceModeName;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

    }

    public static class InvoiceProducts {
        //商品id
        private long mpId;
        //商品名称
        private String name;
        //商品图片
        private String picUrl;
        //商品支持的发票类型。0：不支持 1:普票  3：普票和增票
        private int supportInvoiceType;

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

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public void setSupportInvoiceType(int supportInvoiceType) {
            this.supportInvoiceType = supportInvoiceType;
        }

        public int getSupportInvoiceType() {
            return supportInvoiceType;
        }

    }

    public static class OrderInvoice {
        //发票信息
        private Invoice invoice;
        //发票内容
        private List<InvoiceContentBean> invoiceContentList;
        //支持的开票方式
        private List<InvoiceModes> invoiceModes;
        //发票商品
        private List<InvoiceProducts> invoiceProducts;
        private int merchantSupportInvoiceType;

        public void setInvoice(Invoice invoice) {
            this.invoice = invoice;
        }

        public Invoice getInvoice() {
            return invoice;
        }

        public void setInvoiceContentList(List<InvoiceContentBean> invoiceContentList) {
            this.invoiceContentList = invoiceContentList;
        }

        public List<InvoiceContentBean> getInvoiceContentList() {
            return invoiceContentList;
        }

        public void setInvoiceModes(List<InvoiceModes> invoiceModes) {
            this.invoiceModes = invoiceModes;
        }

        public List<InvoiceModes> getInvoiceModes() {
            return invoiceModes;
        }

        public void setInvoiceProducts(List<InvoiceProducts> invoiceProducts) {
            this.invoiceProducts = invoiceProducts;
        }

        public List<InvoiceProducts> getInvoiceProducts() {
            return invoiceProducts;
        }

        public void setMerchantSupportInvoiceType(int merchantSupportInvoiceType) {
            this.merchantSupportInvoiceType = merchantSupportInvoiceType;
        }

        public int getMerchantSupportInvoiceType() {
            return merchantSupportInvoiceType;
        }

    }

    public static class InvoiceContentBean {
        private int invoiceContentId; //发票内容id
        private String invoiceContentValue;//发票内容
        private String bankAccount;//银行账户
        private String invoiceContent;//发票内容
        private String takerEmail;//收票人邮箱
        private String unitName;//单位名称
        private String registerPhone;//注册电话
        private String receiverName;//收票人姓名
        private String taxpayerIdentificationCode;//纳税人识别码
        private String bankDeposit;//开户银行
        private String greceiverMobile;//收票人手机
        private String receiverArea;//收票人四级区域名字
        private String ceiverProvince;//收票人省份名字
        private String invoiceMode;//发票种类
        private int receiverCity;//收票人城市名字
        private String receiverAddress;//收票人详细地址（街道、楼宇、单位）
        private String registerAddress;//注册地址
        private String receiverCountry;//收票人国家名字
        private String invoiceTitleType;//发票抬头类型
        private int takerMobile;//收票人手机
        private String invoiceTitleContent;//发票抬头内容
        private String auditStatus;//审核状态 0未审核，1 审核通过，2审核不通过
        private int invoiceType;//发票类型

        public int getInvoiceContentId() {
            return invoiceContentId;
        }

        public void setInvoiceContentId(int invoiceContentId) {
            this.invoiceContentId = invoiceContentId;
        }

        public String getInvoiceContentValue() {
            return invoiceContentValue;
        }

        public void setInvoiceContentValue(String invoiceContentValue) {
            this.invoiceContentValue = invoiceContentValue;
        }

        public String getBankAccount() {
            return bankAccount;
        }

        public void setBankAccount(String bankAccount) {
            this.bankAccount = bankAccount;
        }

        public String getInvoiceContent() {
            return invoiceContent;
        }

        public void setInvoiceContent(String invoiceContent) {
            this.invoiceContent = invoiceContent;
        }

        public String getTakerEmail() {
            return takerEmail;
        }

        public void setTakerEmail(String takerEmail) {
            this.takerEmail = takerEmail;
        }

        public String getUnitName() {
            return unitName;
        }

        public void setUnitName(String unitName) {
            this.unitName = unitName;
        }

        public String getRegisterPhone() {
            return registerPhone;
        }

        public void setRegisterPhone(String registerPhone) {
            this.registerPhone = registerPhone;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getTaxpayerIdentificationCode() {
            return taxpayerIdentificationCode;
        }

        public void setTaxpayerIdentificationCode(String taxpayerIdentificationCode) {
            this.taxpayerIdentificationCode = taxpayerIdentificationCode;
        }

        public String getBankDeposit() {
            return bankDeposit;
        }

        public void setBankDeposit(String bankDeposit) {
            this.bankDeposit = bankDeposit;
        }

        public String getGreceiverMobile() {
            return greceiverMobile;
        }

        public void setGreceiverMobile(String greceiverMobile) {
            this.greceiverMobile = greceiverMobile;
        }

        public String getReceiverArea() {
            return receiverArea;
        }

        public void setReceiverArea(String receiverArea) {
            this.receiverArea = receiverArea;
        }

        public String getCeiverProvince() {
            return ceiverProvince;
        }

        public void setCeiverProvince(String ceiverProvince) {
            this.ceiverProvince = ceiverProvince;
        }

        public String getInvoiceMode() {
            return invoiceMode;
        }

        public void setInvoiceMode(String invoiceMode) {
            this.invoiceMode = invoiceMode;
        }

        public int getReceiverCity() {
            return receiverCity;
        }

        public void setReceiverCity(int receiverCity) {
            this.receiverCity = receiverCity;
        }

        public String getReceiverAddress() {
            return receiverAddress;
        }

        public void setReceiverAddress(String receiverAddress) {
            this.receiverAddress = receiverAddress;
        }

        public String getRegisterAddress() {
            return registerAddress;
        }

        public void setRegisterAddress(String registerAddress) {
            this.registerAddress = registerAddress;
        }

        public String getReceiverCountry() {
            return receiverCountry;
        }

        public void setReceiverCountry(String receiverCountry) {
            this.receiverCountry = receiverCountry;
        }

        public String getInvoiceTitleType() {
            return invoiceTitleType;
        }

        public void setInvoiceTitleType(String invoiceTitleType) {
            this.invoiceTitleType = invoiceTitleType;
        }

        public int getTakerMobile() {
            return takerMobile;
        }

        public void setTakerMobile(int takerMobile) {
            this.takerMobile = takerMobile;
        }

        public String getInvoiceTitleContent() {
            return invoiceTitleContent;
        }

        public void setInvoiceTitleContent(String invoiceTitleContent) {
            this.invoiceTitleContent = invoiceTitleContent;
        }

        public String getAuditStatus() {
            return auditStatus;
        }

        public void setAuditStatus(String auditStatus) {
            this.auditStatus = auditStatus;
        }

        public int getInvoiceType() {
            return invoiceType;
        }

        public void setInvoiceType(int invoiceType) {
            this.invoiceType = invoiceType;
        }
    }

    public static class OrderReferralCode {

        private int isAvailable;
        private List<String> referralCodes;
        private int selected;

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setReferralCodes(List<String> referralCodes) {
            this.referralCodes = referralCodes;
        }

        public List<String> getReferralCodes() {
            return referralCodes;
        }

        public void setSelected(int selected) {
            this.selected = selected;
        }

        public int getSelected() {
            return selected;
        }

    }

    public static class Payments {

        private int availableCouponNum;
        private int isAvailable;
        private String name;
        private int paymentId;
        private int selected;

        public void setAvailableCouponNum(int availableCouponNum) {
            this.availableCouponNum = availableCouponNum;
        }

        public int getAvailableCouponNum() {
            return availableCouponNum;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setPaymentId(int paymentId) {
            this.paymentId = paymentId;
        }

        public int getPaymentId() {
            return paymentId;
        }

        public void setSelected(int selected) {
            this.selected = selected;
        }

        public int getSelected() {
            return selected;
        }

    }

    public static class Points {

        private int canUseCount;
        private int discount;
        private int isAvailable;
        private int minUseUnit;
        private int rate;
        private int totalCount;

        public void setCanUseCount(int canUseCount) {
            this.canUseCount = canUseCount;
        }

        public int getCanUseCount() {
            return canUseCount;
        }

        public void setDiscount(int discount) {
            this.discount = discount;
        }

        public int getDiscount() {
            return discount;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setMinUseUnit(int minUseUnit) {
            this.minUseUnit = minUseUnit;
        }

        public int getMinUseUnit() {
            return minUseUnit;
        }

        public void setRate(int rate) {
            this.rate = rate;
        }

        public int getRate() {
            return rate;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getTotalCount() {
            return totalCount;
        }

    }

    public static class Switches {

        private boolean showAddress;
        private boolean showCommissionPayment;
        private boolean showCoupon;
        private boolean showDelivery;
        private boolean showExpense;
        private boolean showFooter;
        private boolean showGiftCardPayment;
        private boolean showHeader;
        private boolean showInvoice;
        private boolean showModifyPrice;
        private boolean showPayment;
        private boolean showPointPayment;
        private boolean showPrice;
        private boolean showPricing;
        private boolean showProduct;
        private boolean showReferral;
        private boolean showRemark;
        private boolean showSecondPayment;

        public void setShowAddress(boolean showAddress) {
            this.showAddress = showAddress;
        }

        public boolean getShowAddress() {
            return showAddress;
        }

        public void setShowCommissionPayment(boolean showCommissionPayment) {
            this.showCommissionPayment = showCommissionPayment;
        }

        public boolean getShowCommissionPayment() {
            return showCommissionPayment;
        }

        public void setShowCoupon(boolean showCoupon) {
            this.showCoupon = showCoupon;
        }

        public boolean getShowCoupon() {
            return showCoupon;
        }

        public void setShowDelivery(boolean showDelivery) {
            this.showDelivery = showDelivery;
        }

        public boolean getShowDelivery() {
            return showDelivery;
        }

        public void setShowExpense(boolean showExpense) {
            this.showExpense = showExpense;
        }

        public boolean getShowExpense() {
            return showExpense;
        }

        public void setShowFooter(boolean showFooter) {
            this.showFooter = showFooter;
        }

        public boolean getShowFooter() {
            return showFooter;
        }

        public void setShowGiftCardPayment(boolean showGiftCardPayment) {
            this.showGiftCardPayment = showGiftCardPayment;
        }

        public boolean getShowGiftCardPayment() {
            return showGiftCardPayment;
        }

        public void setShowHeader(boolean showHeader) {
            this.showHeader = showHeader;
        }

        public boolean getShowHeader() {
            return showHeader;
        }

        public void setShowInvoice(boolean showInvoice) {
            this.showInvoice = showInvoice;
        }

        public boolean getShowInvoice() {
            return showInvoice;
        }

        public void setShowModifyPrice(boolean showModifyPrice) {
            this.showModifyPrice = showModifyPrice;
        }

        public boolean getShowModifyPrice() {
            return showModifyPrice;
        }

        public void setShowPayment(boolean showPayment) {
            this.showPayment = showPayment;
        }

        public boolean getShowPayment() {
            return showPayment;
        }

        public void setShowPointPayment(boolean showPointPayment) {
            this.showPointPayment = showPointPayment;
        }

        public boolean getShowPointPayment() {
            return showPointPayment;
        }

        public void setShowPrice(boolean showPrice) {
            this.showPrice = showPrice;
        }

        public boolean getShowPrice() {
            return showPrice;
        }

        public void setShowPricing(boolean showPricing) {
            this.showPricing = showPricing;
        }

        public boolean getShowPricing() {
            return showPricing;
        }

        public void setShowProduct(boolean showProduct) {
            this.showProduct = showProduct;
        }

        public boolean getShowProduct() {
            return showProduct;
        }

        public void setShowReferral(boolean showReferral) {
            this.showReferral = showReferral;
        }

        public boolean getShowReferral() {
            return showReferral;
        }

        public void setShowRemark(boolean showRemark) {
            this.showRemark = showRemark;
        }

        public boolean getShowRemark() {
            return showRemark;
        }

        public void setShowSecondPayment(boolean showSecondPayment) {
            this.showSecondPayment = showSecondPayment;
        }

        public boolean getShowSecondPayment() {
            return showSecondPayment;
        }

    }

    public static class DeliveryTime {
        private String id;
        private String merchantId;
        private String inBusinessFlag;
        private List<OptionalListBean> optionalList;
        private long selectTimeEndDate;
        private long selectTimeStartDate;
        private String selectedDateName;
        private String selectedDateStr;
        private String selectedLabelName;
        private String selectedTimeEndStr;
        private String selectedTimeEndNewStr;
        private String selectedTimeStartStr;
        private long storeId;
        //flag 存在  1 订单已满，仅支持自提  0未满
        private int flag;
        //selectedAdvanceFlag 存在且为0,则表示可以选中一小时达
        private int selectedAdvanceFlag = -1;

        public int getFlag() {
            return flag;
        }

        public void setFlag(int flag) {
            this.flag = flag;
        }

        public int getSelectedAdvanceFlag() {
            return selectedAdvanceFlag;
        }

        public void setSelectedAdvanceFlag(int selectedAdvanceFlag) {
            this.selectedAdvanceFlag = selectedAdvanceFlag;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getInBusinessFlag() {
            return inBusinessFlag;
        }

        public void setInBusinessFlag(String inBusinessFlag) {
            this.inBusinessFlag = inBusinessFlag;
        }

        public List<OptionalListBean> getOptionalList() {
            return optionalList;
        }

        public void setOptionalList(List<OptionalListBean> optionalList) {
            this.optionalList = optionalList;
        }

        public long getSelectTimeEndDate() {
            return selectTimeEndDate;
        }

        public void setSelectTimeEndDate(long selectTimeEndDate) {
            this.selectTimeEndDate = selectTimeEndDate;
        }

        public long getSelectTimeStartDate() {
            return selectTimeStartDate;
        }

        public void setSelectTimeStartDate(long selectTimeStartDate) {
            this.selectTimeStartDate = selectTimeStartDate;
        }

        public String getSelectedDateName() {
            return selectedDateName;
        }

        public void setSelectedDateName(String selectedDateName) {
            this.selectedDateName = selectedDateName;
        }

        public String getSelectedDateStr() {
            return selectedDateStr;
        }

        public void setSelectedDateStr(String selectedDateStr) {
            this.selectedDateStr = selectedDateStr;
        }

        public String getSelectedLabelName() {
            return selectedLabelName;
        }

        public void setSelectedLabelName(String selectedLabelName) {
            this.selectedLabelName = selectedLabelName;
        }

        public String getSelectedTimeEndStr() {
            return selectedTimeEndStr;
        }

        public void setSelectedTimeEndStr(String selectedTimeEndStr) {
            this.selectedTimeEndStr = selectedTimeEndStr;
        }

        public String getSelectedTimeEndNewStr() {
            return selectedTimeEndNewStr;
        }

        public void setSelectedTimeEndNewStr(String selectedTimeEndNewStr) {
            this.selectedTimeEndNewStr = selectedTimeEndNewStr;
        }

        public String getSelectedTimeStartStr() {
            return selectedTimeStartStr;
        }

        public void setSelectedTimeStartStr(String selectedTimeStartStr) {
            this.selectedTimeStartStr = selectedTimeStartStr;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
    }

    public static class OptionalListBean {
        //"周一"
        private String labelName;
        private List<OptionalBean> list;

        public String getLabelName() {
            return labelName;
        }

        public void setLabelName(String labelName) {
            this.labelName = labelName;
        }

        public List<OptionalBean> getList() {
            return list;
        }

        public void setList(List<OptionalBean> list) {
            this.list = list;
        }
    }

    public static class OptionalBean {
        private String dateName;
        private int showTimeType;
        //flag 存在  1 订单已满，仅支持自提  0未满
        private int flag;
        private String dateStr;
        private String timeStartStr;
        private String timeStartNewStr;
        private String timeEndStr;
        private String timeEndNewStr;
        //advanceFlag == 0  一小时送达
        private int advanceFlag;
        private int selected;
        //maxReceiveOrderCount 可以配送的单数
        private String maxReceiveOrderCount;
        //当前选择的时间
        private boolean currentSelectTime = false;

        public String getDateName() {
            return dateName;
        }

        public void setDateName(String dateName) {
            this.dateName = dateName;
        }

        public int getShowTimeType() {
            return showTimeType;
        }

        public void setShowTimeType(int showTimeType) {
            this.showTimeType = showTimeType;
        }

        public int getFlag() {
            return flag;
        }

        public void setFlag(int flag) {
            this.flag = flag;
        }

        public String getDateStr() {
            return dateStr;
        }

        public void setDateStr(String dateStr) {
            this.dateStr = dateStr;
        }

        public String getTimeStartStr() {
            return timeStartStr;
        }

        public void setTimeStartStr(String timeStartStr) {
            this.timeStartStr = timeStartStr;
        }

        public String getTimeEndStr() {
            return timeEndStr;
        }

        public void setTimeEndStr(String timeEndStr) {
            this.timeEndStr = timeEndStr;
        }

        public String getTimeEndNewStr() {
            return timeEndNewStr;
        }

        public void setTimeEndNewStr(String timeEndNewStr) {
            this.timeEndNewStr = timeEndNewStr;
        }

        public String getTimeStartNewStr() {
            return timeStartNewStr;
        }

        public void setTimeStartNewStr(String timeStartNewStr) {
            this.timeStartNewStr = timeStartNewStr;
        }

        public int getAdvanceFlag() {
            return advanceFlag;
        }

        public void setAdvanceFlag(int advanceFlag) {
            this.advanceFlag = advanceFlag;
        }

        public int getSelected() {
            return selected;
        }

        public void setSelected(int selected) {
            this.selected = selected;
        }

        public String getMaxReceiveOrderCount() {
            return maxReceiveOrderCount;
        }

        public void setMaxReceiveOrderCount(String maxReceiveOrderCount) {
            this.maxReceiveOrderCount = maxReceiveOrderCount;
        }

        public boolean isCurrentSelectTime() {
            return currentSelectTime;
        }

        public void setCurrentSelectTime(boolean currentSelectTime) {
            this.currentSelectTime = currentSelectTime;
        }
    }

    public static class ReceiveAddress {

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

    }

    public static class Receiver {

        private String areaCode;
        private String areaName;
        private String cityCode;
        private String cityName;
        private String detailAddress;
        private int isDefault;
        private String mobile;
        private String name;
        private String provinceCode;
        private String provinceName;
        private String isRealNameAuth;

        private long receiverId;

        private boolean bubble;

        public void setBubble(boolean bubble) {
            this.bubble = bubble;
        }

        public boolean getBubble() {
            return bubble;
        }

        public void setAreaCode(String areaCode) {
            this.areaCode = areaCode;
        }

        public String getAreaCode() {
            return areaCode;
        }

        public void setAreaName(String areaName) {
            this.areaName = areaName;
        }

        public String getAreaName() {
            return areaName;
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

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public void setIsDefault(int isDefault) {
            this.isDefault = isDefault;
        }

        public int getIsDefault() {
            return isDefault;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getMobile() {
            return mobile;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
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

        public void setReceiverId(long receiverId) {
            this.receiverId = receiverId;
        }

        public long getReceiverId() {
            return receiverId;
        }

        public String getIsRealNameAuth() {
            return isRealNameAuth;
        }

        public void setIsRealNameAuth(String isRealNameAuth) {
            this.isRealNameAuth = isRealNameAuth;
        }
    }

    public static class DeliveryModeListBean {
        /**
         * deliveryFee : 0.01
         * merchantId : 2106110000014130
         * id : 0
         * storeId : 2106150000008995
         * deliveryModeList : [{"isDefault":1,"code":"22_0","freight":0.01,"name":"外卖配送","orderDeliveryFlag":1},{"code":"24_0","freight":0,"isDefault":0,"name":"到店自提","orderDeliveryFlag":1}]
         * merchantName : lh_超市到家商家
         */
        private double deliveryFee;
        private long merchantId;
        private String id;
        private long storeId;
        private List<DeliveryModeListEntity> deliveryModeList;
        private String merchantName;

        public void setDeliveryFee(double deliveryFee) {
            this.deliveryFee = deliveryFee;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public void setId(String id) {
            this.id = id;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public void setDeliveryModeList(List<DeliveryModeListEntity> deliveryModeList) {
            this.deliveryModeList = deliveryModeList;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public double getDeliveryFee() {
            return deliveryFee;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public String getId() {
            return id;
        }

        public long getStoreId() {
            return storeId;
        }

        public List<DeliveryModeListEntity> getDeliveryModeList() {
            return deliveryModeList;
        }

        public String getMerchantName() {
            return merchantName;
        }
    }

    public static class DeliveryModeListEntity {
        /**
         * isDefault : 1
         * code : 22_0
         * freight : 0.01
         * name : 外卖配送
         * orderDeliveryFlag : 1
         *
         * "distributionCode":"10","distributionName":"快递物流",
         * "distributionCode":"22","distributionName":"外卖配送"
         * "distributionCode":"23","distributionName":"商家自配送"
         * "distributionCode":"24","distributionName":"到店自提"
         */
        private int isDefault;
        private String code;
        private double freight;
        private String name;
        private int orderDeliveryFlag;
        //超重
        private double grossWeightOutFee;
        //超距
        private double distanceOutFee;

        public void setIsDefault(int isDefault) {
            this.isDefault = isDefault;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public void setFreight(double freight) {
            this.freight = freight;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setOrderDeliveryFlag(int orderDeliveryFlag) {
            this.orderDeliveryFlag = orderDeliveryFlag;
        }

        public int getIsDefault() {
            return isDefault;
        }

        public String getCode() {
            return code;
        }

        public double getFreight() {
            return freight;
        }

        public String getName() {
            return name;
        }

        public int getOrderDeliveryFlag() {
            return orderDeliveryFlag;
        }

        public double getGrossWeightOutFee() {
            return grossWeightOutFee;
        }

        public void setGrossWeightOutFee(double grossWeightOutFee) {
            this.grossWeightOutFee = grossWeightOutFee;
        }

        public double getDistanceOutFee() {
            return distanceOutFee;
        }

        public void setDistanceOutFee(double distanceOutFee) {
            this.distanceOutFee = distanceOutFee;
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
        private int packageAmount;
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
        private int hermesAmount;
        private String usedCouponCodes;
        private String usedReferralCodes;
        private List<WalmartCheckoutBean.VirtualPays> virtualPays;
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

        public void setPackageAmount(int packageAmount) {
            this.packageAmount = packageAmount;
        }
        public int getPackageAmount() {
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

        public void setHermesAmount(int hermesAmount) {
            this.hermesAmount = hermesAmount;
        }
        public int getHermesAmount() {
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

        public void setVirtualPays(List<WalmartCheckoutBean.VirtualPays> virtualPays) {
            this.virtualPays = virtualPays;
        }
        public List<WalmartCheckoutBean.VirtualPays> getVirtualPays() {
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

}
