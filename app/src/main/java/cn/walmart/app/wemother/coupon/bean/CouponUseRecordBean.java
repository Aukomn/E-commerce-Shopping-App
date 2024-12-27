package cn.walmart.app.wemother.coupon.bean;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 优惠券使用记录
 */
public class CouponUseRecordBean {


    /**
     * code : 0
     * message : 成功
     * data : [{"countDownType":null,"countDownTypeStr":null,"countDownEndTimeStr":null,"countDownSeconds":null,"orderCode":"210820503755228395","parentOrderCode":null,"outOrderCode":null,"isLeaf":null,"userId":null,"userName":null,"sysSource":null,"merchantName":null,"orderSource":null,"orderType":null,"orderSourceCode":null,"orderStatus":null,"orderStatusStr":null,"goodReceiverName":null,"goodReceiverMobile":null,"goodReceiverCity":null,"goodReceiverProvince":null,"goodReceiverArea":null,"goodReceiverProvinceCode":null,"goodReceiverCityCode":null,"goodReceiverAreaCode":null,"goodReceiverAddress":null,"fullGoodReceiverAddress":null,"orders":null,"orderPaymentType":null,"orderPaymentTypeStr":null,"orderPaymentStatus":null,"productAmount":null,"orderAmount":null,"orderDeliveryFee":null,"taxAmount":null,"orderPromotionDiscount":null,"secondPaymentFlows":null,"thirdPaymentFlows":null,"orderPaidByCoupon":null,"firstPaymentAmount":null,"thirdPaymentAmount":null,"remainPaymentAmount":null,"currentPaymentAmount":null,"paymentAmount":null,"needPaymentAmount":null,"orderGivePoints":null,"itemsTotalCount":null,"orderCreateTime":"2021-08-20 21:50:24","orderCreateTimeStr":"2021-08-20 21:50:24","orderPaymentTimeStr":null,"shipTimeStr":null,"receiveTimeStr":null,"orderCompleteDateStr":null,"orderCanceOperateType":null,"orderCanceOperateTypeContext":null,"orderCancelReasonId":null,"orderCancelReasonStr":null,"orderCsCancelReason":null,"orderCancelDateStr":null,"operations":null,"switches":null,"presell":null,"orderReferralAmount":null,"pmUsedPoints":null,"orderShareAmount":null,"rebates":null,"promotions":null,"productOperateType":null,"mealType":null,"equipCode":null,"tableNo":null,"tableName":null,"mealsNum":null,"seqNo":null,"change":null,"storeId":null,"storeName":null,"cashier":null,"latestReturnDates":null,"completedReturn":false,"serviceCode":null,"serviceDateTime":null,"serviceDate":null,"serviceTimeStart":null,"expectArrivalStartTime":null,"expectArrivalEndTime":null,"deductType":null,"deductAmount":null,"paymentChannelStr":null,"paymentChannelAmount":null,"serviceTimeEnd":null,"returnIds":null,"extField1":null,"extField2":null,"extField3":null,"extField4":null,"extField5":null,"salesmanName":null,"salesmanId":null,"mobile":null,"nickname":null,"createUserid":null,"createUsername":null,"couponAmount":10,"couponNum":1,"packagingFee":null,"returnAmount":null,"availableReturnProductAmount":null,"isDeductPay":0,"needDeductPay":0,"telPhones":null,"csTekGroupId":null,"isFlqPay":0,"isPointPay":0,"isTykPay":0,"isCardPay":0,"orderPromotionAndCouponDiscount":0},{"countDownType":null,"countDownTypeStr":null,"countDownEndTimeStr":null,"countDownSeconds":null,"orderCode":"210820725441804395","parentOrderCode":null,"outOrderCode":null,"isLeaf":null,"userId":null,"userName":null,"sysSource":null,"merchantName":null,"orderSource":null,"orderType":null,"orderSourceCode":null,"orderStatus":null,"orderStatusStr":null,"goodReceiverName":null,"goodReceiverMobile":null,"goodReceiverCity":null,"goodReceiverProvince":null,"goodReceiverArea":null,"goodReceiverProvinceCode":null,"goodReceiverCityCode":null,"goodReceiverAreaCode":null,"goodReceiverAddress":null,"fullGoodReceiverAddress":null,"orders":null,"orderPaymentType":null,"orderPaymentTypeStr":null,"orderPaymentStatus":null,"productAmount":null,"orderAmount":null,"orderDeliveryFee":null,"taxAmount":null,"orderPromotionDiscount":null,"secondPaymentFlows":null,"thirdPaymentFlows":null,"orderPaidByCoupon":null,"firstPaymentAmount":null,"thirdPaymentAmount":null,"remainPaymentAmount":null,"currentPaymentAmount":null,"paymentAmount":null,"needPaymentAmount":null,"orderGivePoints":null,"itemsTotalCount":null,"orderCreateTime":"2021-08-20 21:53:20","orderCreateTimeStr":"2021-08-20 21:53:20","orderPaymentTimeStr":null,"shipTimeStr":null,"receiveTimeStr":null,"orderCompleteDateStr":null,"orderCanceOperateType":null,"orderCanceOperateTypeContext":null,"orderCancelReasonId":null,"orderCancelReasonStr":null,"orderCsCancelReason":null,"orderCancelDateStr":null,"operations":null,"switches":null,"presell":null,"orderReferralAmount":null,"pmUsedPoints":null,"orderShareAmount":null,"rebates":null,"promotions":null,"productOperateType":null,"mealType":null,"equipCode":null,"tableNo":null,"tableName":null,"mealsNum":null,"seqNo":null,"change":null,"storeId":null,"storeName":null,"cashier":null,"latestReturnDates":null,"completedReturn":false,"serviceCode":null,"serviceDateTime":null,"serviceDate":null,"serviceTimeStart":null,"expectArrivalStartTime":null,"expectArrivalEndTime":null,"deductType":null,"deductAmount":null,"paymentChannelStr":null,"paymentChannelAmount":null,"serviceTimeEnd":null,"returnIds":null,"extField1":null,"extField2":null,"extField3":null,"extField4":null,"extField5":null,"salesmanName":null,"salesmanId":null,"mobile":null,"nickname":null,"createUserid":null,"createUsername":null,"couponAmount":10,"couponNum":1,"packagingFee":null,"returnAmount":null,"availableReturnProductAmount":null,"isDeductPay":0,"needDeductPay":0,"telPhones":null,"csTekGroupId":null,"isFlqPay":0,"isPointPay":0,"isTykPay":0,"isCardPay":0,"orderPromotionAndCouponDiscount":0}]
     * success : true
     */

    private String code;
    private String message;
    private boolean success;
    private List<DataBean> data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<DataBean> getData() {
        return data;
    }

    public void setData(List<DataBean> data) {
        this.data = data;
    }

    public static class DataBean {
        /**
         * countDownType : null
         * countDownTypeStr : null
         * countDownEndTimeStr : null
         * countDownSeconds : null
         * orderCode : 210820503755228395
         * parentOrderCode : null
         * outOrderCode : null
         * isLeaf : null
         * userId : null
         * userName : null
         * sysSource : null
         * merchantName : null
         * orderSource : null
         * orderType : null
         * orderSourceCode : null
         * orderStatus : null
         * orderStatusStr : null
         * goodReceiverName : null
         * goodReceiverMobile : null
         * goodReceiverCity : null
         * goodReceiverProvince : null
         * goodReceiverArea : null
         * goodReceiverProvinceCode : null
         * goodReceiverCityCode : null
         * goodReceiverAreaCode : null
         * goodReceiverAddress : null
         * fullGoodReceiverAddress : null
         * orders : null
         * orderPaymentType : null
         * orderPaymentTypeStr : null
         * orderPaymentStatus : null
         * productAmount : null
         * orderAmount : null
         * orderDeliveryFee : null
         * taxAmount : null
         * orderPromotionDiscount : null
         * secondPaymentFlows : null
         * thirdPaymentFlows : null
         * orderPaidByCoupon : null
         * firstPaymentAmount : null
         * thirdPaymentAmount : null
         * remainPaymentAmount : null
         * currentPaymentAmount : null
         * paymentAmount : null
         * needPaymentAmount : null
         * orderGivePoints : null
         * itemsTotalCount : null
         * orderCreateTime : 2021-08-20 21:50:24
         * orderCreateTimeStr : 2021-08-20 21:50:24
         * orderPaymentTimeStr : null
         * shipTimeStr : null
         * receiveTimeStr : null
         * orderCompleteDateStr : null
         * orderCanceOperateType : null
         * orderCanceOperateTypeContext : null
         * orderCancelReasonId : null
         * orderCancelReasonStr : null
         * orderCsCancelReason : null
         * orderCancelDateStr : null
         * operations : null
         * switches : null
         * presell : null
         * orderReferralAmount : null
         * pmUsedPoints : null
         * orderShareAmount : null
         * rebates : null
         * promotions : null
         * productOperateType : null
         * mealType : null
         * equipCode : null
         * tableNo : null
         * tableName : null
         * mealsNum : null
         * seqNo : null
         * change : null
         * storeId : null
         * storeName : null
         * cashier : null
         * latestReturnDates : null
         * completedReturn : false
         * serviceCode : null
         * serviceDateTime : null
         * serviceDate : null
         * serviceTimeStart : null
         * expectArrivalStartTime : null
         * expectArrivalEndTime : null
         * deductType : null
         * deductAmount : null
         * paymentChannelStr : null
         * paymentChannelAmount : null
         * serviceTimeEnd : null
         * returnIds : null
         * extField1 : null
         * extField2 : null
         * extField3 : null
         * extField4 : null
         * extField5 : null
         * salesmanName : null
         * salesmanId : null
         * mobile : null
         * nickname : null
         * createUserid : null
         * createUsername : null
         * couponAmount : 10.0
         * couponNum : 1
         * packagingFee : null
         * returnAmount : null
         * availableReturnProductAmount : null
         * isDeductPay : 0
         * needDeductPay : 0
         * telPhones : null
         * csTekGroupId : null
         * isFlqPay : 0
         * isPointPay : 0
         * isTykPay : 0
         * isCardPay : 0
         * orderPromotionAndCouponDiscount : 0
         */

        private Object countDownType;
        private Object countDownTypeStr;
        private Object countDownEndTimeStr;
        private Object countDownSeconds;
        private String orderCode;
        private Object parentOrderCode;
        private Object outOrderCode;
        private Object isLeaf;
        private Object userId;
        private Object userName;
        private Object sysSource;
        private Object merchantName;
        private Object orderSource;
        private Object orderType;
        private Object orderSourceCode;
        private Object orderStatus;
        private Object orderStatusStr;
        private Object goodReceiverName;
        private Object goodReceiverMobile;
        private Object goodReceiverCity;
        private Object goodReceiverProvince;
        private Object goodReceiverArea;
        private Object goodReceiverProvinceCode;
        private Object goodReceiverCityCode;
        private Object goodReceiverAreaCode;
        private Object goodReceiverAddress;
        private Object fullGoodReceiverAddress;
        private Object orders;
        private Object orderPaymentType;
        private Object orderPaymentTypeStr;
        private Object orderPaymentStatus;
        private Object productAmount;
        private Object orderAmount;
        private Object orderDeliveryFee;
        private Object taxAmount;
        private Object orderPromotionDiscount;
        private Object secondPaymentFlows;
        private Object thirdPaymentFlows;
        private Object orderPaidByCoupon;
        private Object firstPaymentAmount;
        private Object thirdPaymentAmount;
        private Object remainPaymentAmount;
        private Object currentPaymentAmount;
        private Object paymentAmount;
        private Object needPaymentAmount;
        private Object orderGivePoints;
        private Object itemsTotalCount;
        private String orderCreateTime;
        private String orderCreateTimeStr;
        private Object orderPaymentTimeStr;
        private Object shipTimeStr;
        private Object receiveTimeStr;
        private Object orderCompleteDateStr;
        private Object orderCanceOperateType;
        private Object orderCanceOperateTypeContext;
        private Object orderCancelReasonId;
        private Object orderCancelReasonStr;
        private Object orderCsCancelReason;
        private Object orderCancelDateStr;
        private Object operations;
        private Object switches;
        private Object presell;
        private Object orderReferralAmount;
        private Object pmUsedPoints;
        private Object orderShareAmount;
        private Object rebates;
        private Object promotions;
        private Object productOperateType;
        private Object mealType;
        private Object equipCode;
        private Object tableNo;
        private Object tableName;
        private Object mealsNum;
        private Object seqNo;
        private Object change;
        private Object storeId;
        private Object storeName;
        private Object cashier;
        private Object latestReturnDates;
        private boolean completedReturn;
        private Object serviceCode;
        private Object serviceDateTime;
        private Object serviceDate;
        private Object serviceTimeStart;
        private Object expectArrivalStartTime;
        private Object expectArrivalEndTime;
        private Object deductType;
        private Object deductAmount;
        private Object paymentChannelStr;
        private Object paymentChannelAmount;
        private Object serviceTimeEnd;
        private Object returnIds;
        private Object extField1;
        private Object extField2;
        private Object extField3;
        private Object extField4;
        private Object extField5;
        private Object salesmanName;
        private Object salesmanId;
        private Object mobile;
        private Object nickname;
        private Object createUserid;
        private Object createUsername;
        private double couponAmount;
        private int couponNum;
        private Object packagingFee;
        private Object returnAmount;
        private Object availableReturnProductAmount;
        private int isDeductPay;
        private int needDeductPay;
        private Object telPhones;
        private Object csTekGroupId;
        private int isFlqPay;
        private int isPointPay;
        private int isTykPay;
        private int isCardPay;
        private int orderPromotionAndCouponDiscount;

        public Object getCountDownType() {
            return countDownType;
        }

        public void setCountDownType(Object countDownType) {
            this.countDownType = countDownType;
        }

        public Object getCountDownTypeStr() {
            return countDownTypeStr;
        }

        public void setCountDownTypeStr(Object countDownTypeStr) {
            this.countDownTypeStr = countDownTypeStr;
        }

        public Object getCountDownEndTimeStr() {
            return countDownEndTimeStr;
        }

        public void setCountDownEndTimeStr(Object countDownEndTimeStr) {
            this.countDownEndTimeStr = countDownEndTimeStr;
        }

        public Object getCountDownSeconds() {
            return countDownSeconds;
        }

        public void setCountDownSeconds(Object countDownSeconds) {
            this.countDownSeconds = countDownSeconds;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public Object getParentOrderCode() {
            return parentOrderCode;
        }

        public void setParentOrderCode(Object parentOrderCode) {
            this.parentOrderCode = parentOrderCode;
        }

        public Object getOutOrderCode() {
            return outOrderCode;
        }

        public void setOutOrderCode(Object outOrderCode) {
            this.outOrderCode = outOrderCode;
        }

        public Object getIsLeaf() {
            return isLeaf;
        }

        public void setIsLeaf(Object isLeaf) {
            this.isLeaf = isLeaf;
        }

        public Object getUserId() {
            return userId;
        }

        public void setUserId(Object userId) {
            this.userId = userId;
        }

        public Object getUserName() {
            return userName;
        }

        public void setUserName(Object userName) {
            this.userName = userName;
        }

        public Object getSysSource() {
            return sysSource;
        }

        public void setSysSource(Object sysSource) {
            this.sysSource = sysSource;
        }

        public Object getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(Object merchantName) {
            this.merchantName = merchantName;
        }

        public Object getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(Object orderSource) {
            this.orderSource = orderSource;
        }

        public Object getOrderType() {
            return orderType;
        }

        public void setOrderType(Object orderType) {
            this.orderType = orderType;
        }

        public Object getOrderSourceCode() {
            return orderSourceCode;
        }

        public void setOrderSourceCode(Object orderSourceCode) {
            this.orderSourceCode = orderSourceCode;
        }

        public Object getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(Object orderStatus) {
            this.orderStatus = orderStatus;
        }

        public Object getOrderStatusStr() {
            return orderStatusStr;
        }

        public void setOrderStatusStr(Object orderStatusStr) {
            this.orderStatusStr = orderStatusStr;
        }

        public Object getGoodReceiverName() {
            return goodReceiverName;
        }

        public void setGoodReceiverName(Object goodReceiverName) {
            this.goodReceiverName = goodReceiverName;
        }

        public Object getGoodReceiverMobile() {
            return goodReceiverMobile;
        }

        public void setGoodReceiverMobile(Object goodReceiverMobile) {
            this.goodReceiverMobile = goodReceiverMobile;
        }

        public Object getGoodReceiverCity() {
            return goodReceiverCity;
        }

        public void setGoodReceiverCity(Object goodReceiverCity) {
            this.goodReceiverCity = goodReceiverCity;
        }

        public Object getGoodReceiverProvince() {
            return goodReceiverProvince;
        }

        public void setGoodReceiverProvince(Object goodReceiverProvince) {
            this.goodReceiverProvince = goodReceiverProvince;
        }

        public Object getGoodReceiverArea() {
            return goodReceiverArea;
        }

        public void setGoodReceiverArea(Object goodReceiverArea) {
            this.goodReceiverArea = goodReceiverArea;
        }

        public Object getGoodReceiverProvinceCode() {
            return goodReceiverProvinceCode;
        }

        public void setGoodReceiverProvinceCode(Object goodReceiverProvinceCode) {
            this.goodReceiverProvinceCode = goodReceiverProvinceCode;
        }

        public Object getGoodReceiverCityCode() {
            return goodReceiverCityCode;
        }

        public void setGoodReceiverCityCode(Object goodReceiverCityCode) {
            this.goodReceiverCityCode = goodReceiverCityCode;
        }

        public Object getGoodReceiverAreaCode() {
            return goodReceiverAreaCode;
        }

        public void setGoodReceiverAreaCode(Object goodReceiverAreaCode) {
            this.goodReceiverAreaCode = goodReceiverAreaCode;
        }

        public Object getGoodReceiverAddress() {
            return goodReceiverAddress;
        }

        public void setGoodReceiverAddress(Object goodReceiverAddress) {
            this.goodReceiverAddress = goodReceiverAddress;
        }

        public Object getFullGoodReceiverAddress() {
            return fullGoodReceiverAddress;
        }

        public void setFullGoodReceiverAddress(Object fullGoodReceiverAddress) {
            this.fullGoodReceiverAddress = fullGoodReceiverAddress;
        }

        public Object getOrders() {
            return orders;
        }

        public void setOrders(Object orders) {
            this.orders = orders;
        }

        public Object getOrderPaymentType() {
            return orderPaymentType;
        }

        public void setOrderPaymentType(Object orderPaymentType) {
            this.orderPaymentType = orderPaymentType;
        }

        public Object getOrderPaymentTypeStr() {
            return orderPaymentTypeStr;
        }

        public void setOrderPaymentTypeStr(Object orderPaymentTypeStr) {
            this.orderPaymentTypeStr = orderPaymentTypeStr;
        }

        public Object getOrderPaymentStatus() {
            return orderPaymentStatus;
        }

        public void setOrderPaymentStatus(Object orderPaymentStatus) {
            this.orderPaymentStatus = orderPaymentStatus;
        }

        public Object getProductAmount() {
            return productAmount;
        }

        public void setProductAmount(Object productAmount) {
            this.productAmount = productAmount;
        }

        public Object getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(Object orderAmount) {
            this.orderAmount = orderAmount;
        }

        public Object getOrderDeliveryFee() {
            return orderDeliveryFee;
        }

        public void setOrderDeliveryFee(Object orderDeliveryFee) {
            this.orderDeliveryFee = orderDeliveryFee;
        }

        public Object getTaxAmount() {
            return taxAmount;
        }

        public void setTaxAmount(Object taxAmount) {
            this.taxAmount = taxAmount;
        }

        public Object getOrderPromotionDiscount() {
            return orderPromotionDiscount;
        }

        public void setOrderPromotionDiscount(Object orderPromotionDiscount) {
            this.orderPromotionDiscount = orderPromotionDiscount;
        }

        public Object getSecondPaymentFlows() {
            return secondPaymentFlows;
        }

        public void setSecondPaymentFlows(Object secondPaymentFlows) {
            this.secondPaymentFlows = secondPaymentFlows;
        }

        public Object getThirdPaymentFlows() {
            return thirdPaymentFlows;
        }

        public void setThirdPaymentFlows(Object thirdPaymentFlows) {
            this.thirdPaymentFlows = thirdPaymentFlows;
        }

        public Object getOrderPaidByCoupon() {
            return orderPaidByCoupon;
        }

        public void setOrderPaidByCoupon(Object orderPaidByCoupon) {
            this.orderPaidByCoupon = orderPaidByCoupon;
        }

        public Object getFirstPaymentAmount() {
            return firstPaymentAmount;
        }

        public void setFirstPaymentAmount(Object firstPaymentAmount) {
            this.firstPaymentAmount = firstPaymentAmount;
        }

        public Object getThirdPaymentAmount() {
            return thirdPaymentAmount;
        }

        public void setThirdPaymentAmount(Object thirdPaymentAmount) {
            this.thirdPaymentAmount = thirdPaymentAmount;
        }

        public Object getRemainPaymentAmount() {
            return remainPaymentAmount;
        }

        public void setRemainPaymentAmount(Object remainPaymentAmount) {
            this.remainPaymentAmount = remainPaymentAmount;
        }

        public Object getCurrentPaymentAmount() {
            return currentPaymentAmount;
        }

        public void setCurrentPaymentAmount(Object currentPaymentAmount) {
            this.currentPaymentAmount = currentPaymentAmount;
        }

        public Object getPaymentAmount() {
            return paymentAmount;
        }

        public void setPaymentAmount(Object paymentAmount) {
            this.paymentAmount = paymentAmount;
        }

        public Object getNeedPaymentAmount() {
            return needPaymentAmount;
        }

        public void setNeedPaymentAmount(Object needPaymentAmount) {
            this.needPaymentAmount = needPaymentAmount;
        }

        public Object getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setOrderGivePoints(Object orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }

        public Object getItemsTotalCount() {
            return itemsTotalCount;
        }

        public void setItemsTotalCount(Object itemsTotalCount) {
            this.itemsTotalCount = itemsTotalCount;
        }

        public String getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setOrderCreateTime(String orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }

        public String getOrderCreateTimeStr() {
            return orderCreateTimeStr;
        }

        public void setOrderCreateTimeStr(String orderCreateTimeStr) {
            this.orderCreateTimeStr = orderCreateTimeStr;
        }

        public Object getOrderPaymentTimeStr() {
            return orderPaymentTimeStr;
        }

        public void setOrderPaymentTimeStr(Object orderPaymentTimeStr) {
            this.orderPaymentTimeStr = orderPaymentTimeStr;
        }

        public Object getShipTimeStr() {
            return shipTimeStr;
        }

        public void setShipTimeStr(Object shipTimeStr) {
            this.shipTimeStr = shipTimeStr;
        }

        public Object getReceiveTimeStr() {
            return receiveTimeStr;
        }

        public void setReceiveTimeStr(Object receiveTimeStr) {
            this.receiveTimeStr = receiveTimeStr;
        }

        public Object getOrderCompleteDateStr() {
            return orderCompleteDateStr;
        }

        public void setOrderCompleteDateStr(Object orderCompleteDateStr) {
            this.orderCompleteDateStr = orderCompleteDateStr;
        }

        public Object getOrderCanceOperateType() {
            return orderCanceOperateType;
        }

        public void setOrderCanceOperateType(Object orderCanceOperateType) {
            this.orderCanceOperateType = orderCanceOperateType;
        }

        public Object getOrderCanceOperateTypeContext() {
            return orderCanceOperateTypeContext;
        }

        public void setOrderCanceOperateTypeContext(Object orderCanceOperateTypeContext) {
            this.orderCanceOperateTypeContext = orderCanceOperateTypeContext;
        }

        public Object getOrderCancelReasonId() {
            return orderCancelReasonId;
        }

        public void setOrderCancelReasonId(Object orderCancelReasonId) {
            this.orderCancelReasonId = orderCancelReasonId;
        }

        public Object getOrderCancelReasonStr() {
            return orderCancelReasonStr;
        }

        public void setOrderCancelReasonStr(Object orderCancelReasonStr) {
            this.orderCancelReasonStr = orderCancelReasonStr;
        }

        public Object getOrderCsCancelReason() {
            return orderCsCancelReason;
        }

        public void setOrderCsCancelReason(Object orderCsCancelReason) {
            this.orderCsCancelReason = orderCsCancelReason;
        }

        public Object getOrderCancelDateStr() {
            return orderCancelDateStr;
        }

        public void setOrderCancelDateStr(Object orderCancelDateStr) {
            this.orderCancelDateStr = orderCancelDateStr;
        }

        public Object getOperations() {
            return operations;
        }

        public void setOperations(Object operations) {
            this.operations = operations;
        }

        public Object getSwitches() {
            return switches;
        }

        public void setSwitches(Object switches) {
            this.switches = switches;
        }

        public Object getPresell() {
            return presell;
        }

        public void setPresell(Object presell) {
            this.presell = presell;
        }

        public Object getOrderReferralAmount() {
            return orderReferralAmount;
        }

        public void setOrderReferralAmount(Object orderReferralAmount) {
            this.orderReferralAmount = orderReferralAmount;
        }

        public Object getPmUsedPoints() {
            return pmUsedPoints;
        }

        public void setPmUsedPoints(Object pmUsedPoints) {
            this.pmUsedPoints = pmUsedPoints;
        }

        public Object getOrderShareAmount() {
            return orderShareAmount;
        }

        public void setOrderShareAmount(Object orderShareAmount) {
            this.orderShareAmount = orderShareAmount;
        }

        public Object getRebates() {
            return rebates;
        }

        public void setRebates(Object rebates) {
            this.rebates = rebates;
        }

        public Object getPromotions() {
            return promotions;
        }

        public void setPromotions(Object promotions) {
            this.promotions = promotions;
        }

        public Object getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(Object productOperateType) {
            this.productOperateType = productOperateType;
        }

        public Object getMealType() {
            return mealType;
        }

        public void setMealType(Object mealType) {
            this.mealType = mealType;
        }

        public Object getEquipCode() {
            return equipCode;
        }

        public void setEquipCode(Object equipCode) {
            this.equipCode = equipCode;
        }

        public Object getTableNo() {
            return tableNo;
        }

        public void setTableNo(Object tableNo) {
            this.tableNo = tableNo;
        }

        public Object getTableName() {
            return tableName;
        }

        public void setTableName(Object tableName) {
            this.tableName = tableName;
        }

        public Object getMealsNum() {
            return mealsNum;
        }

        public void setMealsNum(Object mealsNum) {
            this.mealsNum = mealsNum;
        }

        public Object getSeqNo() {
            return seqNo;
        }

        public void setSeqNo(Object seqNo) {
            this.seqNo = seqNo;
        }

        public Object getChange() {
            return change;
        }

        public void setChange(Object change) {
            this.change = change;
        }

        public Object getStoreId() {
            return storeId;
        }

        public void setStoreId(Object storeId) {
            this.storeId = storeId;
        }

        public Object getStoreName() {
            return storeName;
        }

        public void setStoreName(Object storeName) {
            this.storeName = storeName;
        }

        public Object getCashier() {
            return cashier;
        }

        public void setCashier(Object cashier) {
            this.cashier = cashier;
        }

        public Object getLatestReturnDates() {
            return latestReturnDates;
        }

        public void setLatestReturnDates(Object latestReturnDates) {
            this.latestReturnDates = latestReturnDates;
        }

        public boolean isCompletedReturn() {
            return completedReturn;
        }

        public void setCompletedReturn(boolean completedReturn) {
            this.completedReturn = completedReturn;
        }

        public Object getServiceCode() {
            return serviceCode;
        }

        public void setServiceCode(Object serviceCode) {
            this.serviceCode = serviceCode;
        }

        public Object getServiceDateTime() {
            return serviceDateTime;
        }

        public void setServiceDateTime(Object serviceDateTime) {
            this.serviceDateTime = serviceDateTime;
        }

        public Object getServiceDate() {
            return serviceDate;
        }

        public void setServiceDate(Object serviceDate) {
            this.serviceDate = serviceDate;
        }

        public Object getServiceTimeStart() {
            return serviceTimeStart;
        }

        public void setServiceTimeStart(Object serviceTimeStart) {
            this.serviceTimeStart = serviceTimeStart;
        }

        public Object getExpectArrivalStartTime() {
            return expectArrivalStartTime;
        }

        public void setExpectArrivalStartTime(Object expectArrivalStartTime) {
            this.expectArrivalStartTime = expectArrivalStartTime;
        }

        public Object getExpectArrivalEndTime() {
            return expectArrivalEndTime;
        }

        public void setExpectArrivalEndTime(Object expectArrivalEndTime) {
            this.expectArrivalEndTime = expectArrivalEndTime;
        }

        public Object getDeductType() {
            return deductType;
        }

        public void setDeductType(Object deductType) {
            this.deductType = deductType;
        }

        public Object getDeductAmount() {
            return deductAmount;
        }

        public void setDeductAmount(Object deductAmount) {
            this.deductAmount = deductAmount;
        }

        public Object getPaymentChannelStr() {
            return paymentChannelStr;
        }

        public void setPaymentChannelStr(Object paymentChannelStr) {
            this.paymentChannelStr = paymentChannelStr;
        }

        public Object getPaymentChannelAmount() {
            return paymentChannelAmount;
        }

        public void setPaymentChannelAmount(Object paymentChannelAmount) {
            this.paymentChannelAmount = paymentChannelAmount;
        }

        public Object getServiceTimeEnd() {
            return serviceTimeEnd;
        }

        public void setServiceTimeEnd(Object serviceTimeEnd) {
            this.serviceTimeEnd = serviceTimeEnd;
        }

        public Object getReturnIds() {
            return returnIds;
        }

        public void setReturnIds(Object returnIds) {
            this.returnIds = returnIds;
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

        public Object getExtField3() {
            return extField3;
        }

        public void setExtField3(Object extField3) {
            this.extField3 = extField3;
        }

        public Object getExtField4() {
            return extField4;
        }

        public void setExtField4(Object extField4) {
            this.extField4 = extField4;
        }

        public Object getExtField5() {
            return extField5;
        }

        public void setExtField5(Object extField5) {
            this.extField5 = extField5;
        }

        public Object getSalesmanName() {
            return salesmanName;
        }

        public void setSalesmanName(Object salesmanName) {
            this.salesmanName = salesmanName;
        }

        public Object getSalesmanId() {
            return salesmanId;
        }

        public void setSalesmanId(Object salesmanId) {
            this.salesmanId = salesmanId;
        }

        public Object getMobile() {
            return mobile;
        }

        public void setMobile(Object mobile) {
            this.mobile = mobile;
        }

        public Object getNickname() {
            return nickname;
        }

        public void setNickname(Object nickname) {
            this.nickname = nickname;
        }

        public Object getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(Object createUserid) {
            this.createUserid = createUserid;
        }

        public Object getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(Object createUsername) {
            this.createUsername = createUsername;
        }

        public double getCouponAmount() {
            return couponAmount;
        }

        public void setCouponAmount(double couponAmount) {
            this.couponAmount = couponAmount;
        }

        public int getCouponNum() {
            return couponNum;
        }

        public void setCouponNum(int couponNum) {
            this.couponNum = couponNum;
        }

        public Object getPackagingFee() {
            return packagingFee;
        }

        public void setPackagingFee(Object packagingFee) {
            this.packagingFee = packagingFee;
        }

        public Object getReturnAmount() {
            return returnAmount;
        }

        public void setReturnAmount(Object returnAmount) {
            this.returnAmount = returnAmount;
        }

        public Object getAvailableReturnProductAmount() {
            return availableReturnProductAmount;
        }

        public void setAvailableReturnProductAmount(Object availableReturnProductAmount) {
            this.availableReturnProductAmount = availableReturnProductAmount;
        }

        public int getIsDeductPay() {
            return isDeductPay;
        }

        public void setIsDeductPay(int isDeductPay) {
            this.isDeductPay = isDeductPay;
        }

        public int getNeedDeductPay() {
            return needDeductPay;
        }

        public void setNeedDeductPay(int needDeductPay) {
            this.needDeductPay = needDeductPay;
        }

        public Object getTelPhones() {
            return telPhones;
        }

        public void setTelPhones(Object telPhones) {
            this.telPhones = telPhones;
        }

        public Object getCsTekGroupId() {
            return csTekGroupId;
        }

        public void setCsTekGroupId(Object csTekGroupId) {
            this.csTekGroupId = csTekGroupId;
        }

        public int getIsFlqPay() {
            return isFlqPay;
        }

        public void setIsFlqPay(int isFlqPay) {
            this.isFlqPay = isFlqPay;
        }

        public int getIsPointPay() {
            return isPointPay;
        }

        public void setIsPointPay(int isPointPay) {
            this.isPointPay = isPointPay;
        }

        public int getIsTykPay() {
            return isTykPay;
        }

        public void setIsTykPay(int isTykPay) {
            this.isTykPay = isTykPay;
        }

        public int getIsCardPay() {
            return isCardPay;
        }

        public void setIsCardPay(int isCardPay) {
            this.isCardPay = isCardPay;
        }

        public int getOrderPromotionAndCouponDiscount() {
            return orderPromotionAndCouponDiscount;
        }

        public void setOrderPromotionAndCouponDiscount(int orderPromotionAndCouponDiscount) {
            this.orderPromotionAndCouponDiscount = orderPromotionAndCouponDiscount;
        }
    }
}
