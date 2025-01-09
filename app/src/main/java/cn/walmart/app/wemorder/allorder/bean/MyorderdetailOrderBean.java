package cn.walmart.app.wemorder.allorder.bean;

import java.util.List;

public class MyorderdetailOrderBean {

    private String code;


    private String message;

    private DataDTO data;

    private Boolean success;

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

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class DataDTO {

        private String orderCode;

        private String parentOrderCode;

        private String isLeaf;

        private Object userId;

        private Object orderSourceCode;

        private String orderSource;

        private String orderStatus;

        private String orderStatusStr;

        private String fullGoodReceiverAddress;

        private String goodReceiverName;

        private String pickupAddressName;

        private String goodReceiverMobile;

        private String storeName;

        private String storeId;

        private Object orderPaymentType;

        private String orderPaymentTypeStr;

        private String orderPaymentStatus;

        private Double productAmount;

        private Double orderAmount;

        private String orderDeliveryFee;

        private String orderBeforeDeliveryFee;

        private String taxAmount;

        private Object orderPromotionDiscount;

        private Object secondPaymentFlows;

        private Object orderPaidByCoupon;

        private Object firstPaymentAmount;

        private String remainPaymentAmount;

        private Object currentPaymentAmount;

        private Double paymentAmount;

        private String itemsTotalCount;

        private Object orderCreateTime;

        private String orderCreateTimeStr;

        private Object orderPaymentTimeStr;

        private String orderCancelDateStr;

        private OperationsDTO operations;

        private SwitchesDTO switches;

        private Object presell;

        private OrderShareAmountDTO orderShareAmount;

        private Object lat;

        private Object lng;

        private HeaderVODTO headerVO;

        private LatestReturnDatesDTO latestReturnDates;

        private Object vCardType;

        private Object hermesList;

        private String pmUsedPoints;

        private Object orderRemarkUser;

        private Object selfStationBusinessTime;

        private Object selfStationContractMobile;

        private String expectArrivalStartTime;

        private String expectArrivalEndTime;

        private String orderReceiveDateStr;

        private String paymentChannelStr;

        private String payNo;

        private Object delayReceiveDays;

        private String extField1;

        private List<OrdersDTO> orders;



        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public String getParentOrderCode() {
            return parentOrderCode;
        }

        public void setParentOrderCode(String parentOrderCode) {
            this.parentOrderCode = parentOrderCode;
        }

        public String getIsLeaf() {
            return isLeaf;
        }

        public void setIsLeaf(String isLeaf) {
            this.isLeaf = isLeaf;
        }

        public Object getUserId() {
            return userId;
        }

        public void setUserId(Object userId) {
            this.userId = userId;
        }

        public Object getOrderSourceCode() {
            return orderSourceCode;
        }

        public void setOrderSourceCode(Object orderSourceCode) {
            this.orderSourceCode = orderSourceCode;
        }

        public String getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(String orderSource) {
            this.orderSource = orderSource;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
        }

        public String getOrderStatusStr() {
            return orderStatusStr;
        }

        public void setOrderStatusStr(String orderStatusStr) {
            this.orderStatusStr = orderStatusStr;
        }

        public String getFullGoodReceiverAddress() {
            return fullGoodReceiverAddress;
        }

        public void setFullGoodReceiverAddress(String fullGoodReceiverAddress) {
            this.fullGoodReceiverAddress = fullGoodReceiverAddress;
        }

        public String getGoodReceiverName() {
            return goodReceiverName;
        }

        public void setGoodReceiverName(String goodReceiverName) {
            this.goodReceiverName = goodReceiverName;
        }

        public String getPickupAddressName() {
            return pickupAddressName;
        }

        public void setPickupAddressName(String pickupAddressName) {
            this.pickupAddressName = pickupAddressName;
        }

        public String getGoodReceiverMobile() {
            return goodReceiverMobile;
        }

        public void setGoodReceiverMobile(String goodReceiverMobile) {
            this.goodReceiverMobile = goodReceiverMobile;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getStoreId() {
            return storeId;
        }

        public void setStoreId(String storeId) {
            this.storeId = storeId;
        }

        public Object getOrderPaymentType() {
            return orderPaymentType;
        }

        public void setOrderPaymentType(Object orderPaymentType) {
            this.orderPaymentType = orderPaymentType;
        }

        public String getOrderPaymentTypeStr() {
            return orderPaymentTypeStr;
        }

        public void setOrderPaymentTypeStr(String orderPaymentTypeStr) {
            this.orderPaymentTypeStr = orderPaymentTypeStr;
        }

        public String getOrderPaymentStatus() {
            return orderPaymentStatus;
        }

        public void setOrderPaymentStatus(String orderPaymentStatus) {
            this.orderPaymentStatus = orderPaymentStatus;
        }

        public Double getProductAmount() {
            return productAmount;
        }

        public void setProductAmount(Double productAmount) {
            this.productAmount = productAmount;
        }

        public Double getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(Double orderAmount) {
            this.orderAmount = orderAmount;
        }

        public String getOrderDeliveryFee() {
            return orderDeliveryFee;
        }

        public void setOrderDeliveryFee(String orderDeliveryFee) {
            this.orderDeliveryFee = orderDeliveryFee;
        }

        public String getOrderBeforeDeliveryFee() {
            return orderBeforeDeliveryFee;
        }

        public void setOrderBeforeDeliveryFee(String orderBeforeDeliveryFee) {
            this.orderBeforeDeliveryFee = orderBeforeDeliveryFee;
        }

        public String getTaxAmount() {
            return taxAmount;
        }

        public void setTaxAmount(String taxAmount) {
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

        public String getRemainPaymentAmount() {
            return remainPaymentAmount;
        }

        public void setRemainPaymentAmount(String remainPaymentAmount) {
            this.remainPaymentAmount = remainPaymentAmount;
        }

        public Object getCurrentPaymentAmount() {
            return currentPaymentAmount;
        }

        public void setCurrentPaymentAmount(Object currentPaymentAmount) {
            this.currentPaymentAmount = currentPaymentAmount;
        }

        public Double getPaymentAmount() {
            return paymentAmount;
        }

        public void setPaymentAmount(Double paymentAmount) {
            this.paymentAmount = paymentAmount;
        }

        public String getItemsTotalCount() {
            return itemsTotalCount;
        }

        public void setItemsTotalCount(String itemsTotalCount) {
            this.itemsTotalCount = itemsTotalCount;
        }

        public Object getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setOrderCreateTime(Object orderCreateTime) {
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

        public String getOrderCancelDateStr() {
            return orderCancelDateStr;
        }

        public void setOrderCancelDateStr(String orderCancelDateStr) {
            this.orderCancelDateStr = orderCancelDateStr;
        }

        public OperationsDTO getOperations() {
            return operations;
        }

        public void setOperations(OperationsDTO operations) {
            this.operations = operations;
        }

        public SwitchesDTO getSwitches() {
            return switches;
        }

        public void setSwitches(SwitchesDTO switches) {
            this.switches = switches;
        }

        public Object getPresell() {
            return presell;
        }

        public void setPresell(Object presell) {
            this.presell = presell;
        }

        public OrderShareAmountDTO getOrderShareAmount() {
            return orderShareAmount;
        }

        public void setOrderShareAmount(OrderShareAmountDTO orderShareAmount) {
            this.orderShareAmount = orderShareAmount;
        }

        public Object getLat() {
            return lat;
        }

        public void setLat(Object lat) {
            this.lat = lat;
        }

        public Object getLng() {
            return lng;
        }

        public void setLng(Object lng) {
            this.lng = lng;
        }

        public HeaderVODTO getHeaderVO() {
            return headerVO;
        }

        public void setHeaderVO(HeaderVODTO headerVO) {
            this.headerVO = headerVO;
        }

        public LatestReturnDatesDTO getLatestReturnDates() {
            return latestReturnDates;
        }

        public void setLatestReturnDates(LatestReturnDatesDTO latestReturnDates) {
            this.latestReturnDates = latestReturnDates;
        }

        public Object getVCardType() {
            return vCardType;
        }

        public void setVCardType(Object vCardType) {
            this.vCardType = vCardType;
        }

        public Object getHermesList() {
            return hermesList;
        }

        public void setHermesList(Object hermesList) {
            this.hermesList = hermesList;
        }

        public String getPmUsedPoints() {
            return pmUsedPoints;
        }

        public void setPmUsedPoints(String pmUsedPoints) {
            this.pmUsedPoints = pmUsedPoints;
        }

        public Object getOrderRemarkUser() {
            return orderRemarkUser;
        }

        public void setOrderRemarkUser(Object orderRemarkUser) {
            this.orderRemarkUser = orderRemarkUser;
        }

        public Object getSelfStationBusinessTime() {
            return selfStationBusinessTime;
        }

        public void setSelfStationBusinessTime(Object selfStationBusinessTime) {
            this.selfStationBusinessTime = selfStationBusinessTime;
        }

        public Object getSelfStationContractMobile() {
            return selfStationContractMobile;
        }

        public void setSelfStationContractMobile(Object selfStationContractMobile) {
            this.selfStationContractMobile = selfStationContractMobile;
        }

        public String getExpectArrivalStartTime() {
            return expectArrivalStartTime;
        }

        public void setExpectArrivalStartTime(String expectArrivalStartTime) {
            this.expectArrivalStartTime = expectArrivalStartTime;
        }

        public String getExpectArrivalEndTime() {
            return expectArrivalEndTime;
        }

        public void setExpectArrivalEndTime(String expectArrivalEndTime) {
            this.expectArrivalEndTime = expectArrivalEndTime;
        }

        public String getOrderReceiveDateStr() {
            return orderReceiveDateStr;
        }

        public void setOrderReceiveDateStr(String orderReceiveDateStr) {
            this.orderReceiveDateStr = orderReceiveDateStr;
        }

        public String getPaymentChannelStr() {
            return paymentChannelStr;
        }

        public void setPaymentChannelStr(String paymentChannelStr) {
            this.paymentChannelStr = paymentChannelStr;
        }

        public String getPayNo() {
            return payNo;
        }

        public void setPayNo(String payNo) {
            this.payNo = payNo;
        }

        public Object getDelayReceiveDays() {
            return delayReceiveDays;
        }

        public void setDelayReceiveDays(Object delayReceiveDays) {
            this.delayReceiveDays = delayReceiveDays;
        }

        public String getExtField1() {
            return extField1;
        }

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }

        public List<OrdersDTO> getOrders() {
            return orders;
        }

        public void setOrders(List<OrdersDTO> orders) {
            this.orders = orders;
        }


        public static class OperationsDTO {

            private CanPayDTO canPay;

            private CanPayRemainingDTO canPayRemaining;

            private CanPayBookingDTO canPayBooking;

            private CanRecartDTO canRecart;

            private CanShowInvoiceDTO canShowInvoice;

            private CanInviteFriendDTO canInviteFriend;

            private CanGetCarmineDTO canGetCarmine;

            private CanAfterSaleDTO canAfterSale;

            private CanImmediatelyEvaluateDTO canImmediatelyEvaluate;

            private CanConfirmReceiveDTO canConfirmReceive;

            private CanViewCouponDTO canViewCoupon;

            private CanDeleteDTO canDelete;

            private CanUpdateServiceDateDTO canUpdateServiceDate;

            private CanQueryShippingDTO canQueryShipping;

            private CanUpdateAddressDTO canUpdateAddress;

            private CanReorderInvoiceDTO canReorderInvoice;

            private CanCancelDTO canCancel;

            private CanRequireInvoiceDTO canRequireInvoice;

            public CanPayDTO getCanPay() {
                return canPay;
            }

            public void setCanPay(CanPayDTO canPay) {
                this.canPay = canPay;
            }

            public CanPayRemainingDTO getCanPayRemaining() {
                return canPayRemaining;
            }

            public void setCanPayRemaining(CanPayRemainingDTO canPayRemaining) {
                this.canPayRemaining = canPayRemaining;
            }

            public CanPayBookingDTO getCanPayBooking() {
                return canPayBooking;
            }

            public void setCanPayBooking(CanPayBookingDTO canPayBooking) {
                this.canPayBooking = canPayBooking;
            }

            public CanRecartDTO getCanRecart() {
                return canRecart;
            }

            public void setCanRecart(CanRecartDTO canRecart) {
                this.canRecart = canRecart;
            }

            public CanShowInvoiceDTO getCanShowInvoice() {
                return canShowInvoice;
            }

            public void setCanShowInvoice(CanShowInvoiceDTO canShowInvoice) {
                this.canShowInvoice = canShowInvoice;
            }

            public CanInviteFriendDTO getCanInviteFriend() {
                return canInviteFriend;
            }

            public void setCanInviteFriend(CanInviteFriendDTO canInviteFriend) {
                this.canInviteFriend = canInviteFriend;
            }

            public CanGetCarmineDTO getCanGetCarmine() {
                return canGetCarmine;
            }

            public void setCanGetCarmine(CanGetCarmineDTO canGetCarmine) {
                this.canGetCarmine = canGetCarmine;
            }

            public CanAfterSaleDTO getCanAfterSale() {
                return canAfterSale;
            }

            public void setCanAfterSale(CanAfterSaleDTO canAfterSale) {
                this.canAfterSale = canAfterSale;
            }

            public CanImmediatelyEvaluateDTO getCanImmediatelyEvaluate() {
                return canImmediatelyEvaluate;
            }

            public void setCanImmediatelyEvaluate(CanImmediatelyEvaluateDTO canImmediatelyEvaluate) {
                this.canImmediatelyEvaluate = canImmediatelyEvaluate;
            }

            public CanConfirmReceiveDTO getCanConfirmReceive() {
                return canConfirmReceive;
            }

            public void setCanConfirmReceive(CanConfirmReceiveDTO canConfirmReceive) {
                this.canConfirmReceive = canConfirmReceive;
            }

            public CanViewCouponDTO getCanViewCoupon() {
                return canViewCoupon;
            }

            public void setCanViewCoupon(CanViewCouponDTO canViewCoupon) {
                this.canViewCoupon = canViewCoupon;
            }

            public CanDeleteDTO getCanDelete() {
                return canDelete;
            }

            public void setCanDelete(CanDeleteDTO canDelete) {
                this.canDelete = canDelete;
            }

            public CanUpdateServiceDateDTO getCanUpdateServiceDate() {
                return canUpdateServiceDate;
            }

            public void setCanUpdateServiceDate(CanUpdateServiceDateDTO canUpdateServiceDate) {
                this.canUpdateServiceDate = canUpdateServiceDate;
            }

            public CanQueryShippingDTO getCanQueryShipping() {
                return canQueryShipping;
            }

            public void setCanQueryShipping(CanQueryShippingDTO canQueryShipping) {
                this.canQueryShipping = canQueryShipping;
            }

            public CanUpdateAddressDTO getCanUpdateAddress() {
                return canUpdateAddress;
            }

            public void setCanUpdateAddress(CanUpdateAddressDTO canUpdateAddress) {
                this.canUpdateAddress = canUpdateAddress;
            }

            public CanReorderInvoiceDTO getCanReorderInvoice() {
                return canReorderInvoice;
            }

            public void setCanReorderInvoice(CanReorderInvoiceDTO canReorderInvoice) {
                this.canReorderInvoice = canReorderInvoice;
            }

            public CanCancelDTO getCanCancel() {
                return canCancel;
            }

            public void setCanCancel(CanCancelDTO canCancel) {
                this.canCancel = canCancel;
            }

            public CanRequireInvoiceDTO getCanRequireInvoice() {
                return canRequireInvoice;
            }

            public void setCanRequireInvoice(CanRequireInvoiceDTO canRequireInvoice) {
                this.canRequireInvoice = canRequireInvoice;
            }


            public static class CanPayDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanPayRemainingDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanPayBookingDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanRecartDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanShowInvoiceDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanInviteFriendDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanGetCarmineDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanAfterSaleDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanImmediatelyEvaluateDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanConfirmReceiveDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanViewCouponDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanDeleteDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanUpdateServiceDateDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanQueryShippingDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanUpdateAddressDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanReorderInvoiceDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanCancelDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }


            public static class CanRequireInvoiceDTO {

                private Boolean display;

                private Object sort;

                public Boolean isDisplay() {
                    return display;
                }

                public void setDisplay(Boolean display) {
                    this.display = display;
                }

                public Object getSort() {
                    return sort;
                }

                public void setSort(Object sort) {
                    this.sort = sort;
                }
            }
        }


        public static class SwitchesDTO {

            private Boolean showAddress;

            private Boolean showDelivery;

            public Boolean isShowAddress() {
                return showAddress;
            }

            public void setShowAddress(Boolean showAddress) {
                this.showAddress = showAddress;
            }

            public Boolean isShowDelivery() {
                return showDelivery;
            }

            public void setShowDelivery(Boolean showDelivery) {
                this.showDelivery = showDelivery;
            }
        }


        public static class OrderShareAmountDTO {

            private Long id;

            private Object soItemId;

            private String orderCode;

            private String amount;

            private String amountSharePromotion;

            private String amountShareCoupon;

            private String orderReferralAmount;

            private String pmUsedPoints;

            private String pmUsedMoney;

            private String pmPaidByAccount;

            private String pmGiftCardAmount;

            private String amountShareDeliveryFee;

            private Double amountSharePackaging;

            private Object extField1;

            private Object extField2;

            private Object extField3;

            private Object extField4;

            private Object extField5;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public Object getSoItemId() {
                return soItemId;
            }

            public void setSoItemId(Object soItemId) {
                this.soItemId = soItemId;
            }

            public String getOrderCode() {
                return orderCode;
            }

            public void setOrderCode(String orderCode) {
                this.orderCode = orderCode;
            }

            public String getAmount() {
                return amount;
            }

            public void setAmount(String amount) {
                this.amount = amount;
            }

            public String getAmountSharePromotion() {
                return amountSharePromotion;
            }

            public void setAmountSharePromotion(String amountSharePromotion) {
                this.amountSharePromotion = amountSharePromotion;
            }

            public String getAmountShareCoupon() {
                return amountShareCoupon;
            }

            public void setAmountShareCoupon(String amountShareCoupon) {
                this.amountShareCoupon = amountShareCoupon;
            }

            public String getOrderReferralAmount() {
                return orderReferralAmount;
            }

            public void setOrderReferralAmount(String orderReferralAmount) {
                this.orderReferralAmount = orderReferralAmount;
            }

            public String getPmUsedPoints() {
                return pmUsedPoints;
            }

            public void setPmUsedPoints(String pmUsedPoints) {
                this.pmUsedPoints = pmUsedPoints;
            }

            public String getPmUsedMoney() {
                return pmUsedMoney;
            }

            public void setPmUsedMoney(String pmUsedMoney) {
                this.pmUsedMoney = pmUsedMoney;
            }

            public String getPmPaidByAccount() {
                return pmPaidByAccount;
            }

            public void setPmPaidByAccount(String pmPaidByAccount) {
                this.pmPaidByAccount = pmPaidByAccount;
            }

            public String getPmGiftCardAmount() {
                return pmGiftCardAmount;
            }

            public void setPmGiftCardAmount(String pmGiftCardAmount) {
                this.pmGiftCardAmount = pmGiftCardAmount;
            }

            public String getAmountShareDeliveryFee() {
                return amountShareDeliveryFee;
            }

            public void setAmountShareDeliveryFee(String amountShareDeliveryFee) {
                this.amountShareDeliveryFee = amountShareDeliveryFee;
            }

            public Double getAmountSharePackaging() {
                return amountSharePackaging;
            }

            public void setAmountSharePackaging(Double amountSharePackaging) {
                this.amountSharePackaging = amountSharePackaging;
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
        }


        public static class HeaderVODTO {

            private String orderCode;

            private String orderStatus;

            private String orderSource;

            private String orderStatusStr;

            private String statusDescribe;

            private String currentPaymentAmount;

            private String orderType;

            private Object delivery;

            private Object countDownEndTimeStr;

            private Object countDownType;

            private Object presell;

            private Object orderSourceCode;

            private String orderPaymentType;

            public String getOrderCode() {
                return orderCode;
            }

            public void setOrderCode(String orderCode) {
                this.orderCode = orderCode;
            }

            public String getOrderStatus() {
                return orderStatus;
            }

            public void setOrderStatus(String orderStatus) {
                this.orderStatus = orderStatus;
            }

            public String getOrderSource() {
                return orderSource;
            }

            public void setOrderSource(String orderSource) {
                this.orderSource = orderSource;
            }

            public String getOrderStatusStr() {
                return orderStatusStr;
            }

            public void setOrderStatusStr(String orderStatusStr) {
                this.orderStatusStr = orderStatusStr;
            }

            public String getStatusDescribe() {
                return statusDescribe;
            }

            public void setStatusDescribe(String statusDescribe) {
                this.statusDescribe = statusDescribe;
            }

            public String getCurrentPaymentAmount() {
                return currentPaymentAmount;
            }

            public void setCurrentPaymentAmount(String currentPaymentAmount) {
                this.currentPaymentAmount = currentPaymentAmount;
            }

            public String getOrderType() {
                return orderType;
            }

            public void setOrderType(String orderType) {
                this.orderType = orderType;
            }

            public Object getDelivery() {
                return delivery;
            }

            public void setDelivery(Object delivery) {
                this.delivery = delivery;
            }

            public Object getCountDownEndTimeStr() {
                return countDownEndTimeStr;
            }

            public void setCountDownEndTimeStr(Object countDownEndTimeStr) {
                this.countDownEndTimeStr = countDownEndTimeStr;
            }

            public Object getCountDownType() {
                return countDownType;
            }

            public void setCountDownType(Object countDownType) {
                this.countDownType = countDownType;
            }

            public Object getPresell() {
                return presell;
            }

            public void setPresell(Object presell) {
                this.presell = presell;
            }

            public Object getOrderSourceCode() {
                return orderSourceCode;
            }

            public void setOrderSourceCode(Object orderSourceCode) {
                this.orderSourceCode = orderSourceCode;
            }

            public String getOrderPaymentType() {
                return orderPaymentType;
            }

            public void setOrderPaymentType(String orderPaymentType) {
                this.orderPaymentType = orderPaymentType;
            }
        }


        public static class LatestReturnDatesDTO {

            private String $2;

            private String $3;

            private String $4;

            private String $5;

            public String get$2() {
                return $2;
            }

            public void set$2(String $2) {
                this.$2 = $2;
            }

            public String get$3() {
                return $3;
            }

            public void set$3(String $3) {
                this.$3 = $3;
            }

            public String get$4() {
                return $4;
            }

            public void set$4(String $4) {
                this.$4 = $4;
            }

            public String get$5() {
                return $5;
            }

            public void set$5(String $5) {
                this.$5 = $5;
            }
        }


        public static class OrdersDTO {

            private String orderCode;

            private String parentOrderCode;

            private String isLeaf;

            private String orderStatus;

            private String orderStatusStr;

            private String storeName;

            private String storeId;

            private String orderDeliveryMethodId;

            private String orderDeliveryMethod;

            private String orderDeliveryFee;

            private String orderBeforeDeliveryFee;

            private Object serviceCode;

            private Object orderCancelDateStr;

            private Object orderCommunityGroupon;

            private String extField1;

            private String extField2;

            private List<ItemsDTO> items;

            private String returnFlag;

            public String getReturnFlag() {
                return returnFlag;
            }

            public void setReturnFlag(String returnFlag) {
                this.returnFlag = returnFlag;
            }

            public String getOrderCode() {
                return orderCode;
            }

            public void setOrderCode(String orderCode) {
                this.orderCode = orderCode;
            }

            public String getParentOrderCode() {
                return parentOrderCode;
            }

            public void setParentOrderCode(String parentOrderCode) {
                this.parentOrderCode = parentOrderCode;
            }

            public String getIsLeaf() {
                return isLeaf;
            }

            public void setIsLeaf(String isLeaf) {
                this.isLeaf = isLeaf;
            }

            public String getOrderStatus() {
                return orderStatus;
            }

            public void setOrderStatus(String orderStatus) {
                this.orderStatus = orderStatus;
            }

            public String getOrderStatusStr() {
                return orderStatusStr;
            }

            public void setOrderStatusStr(String orderStatusStr) {
                this.orderStatusStr = orderStatusStr;
            }

            public String getStoreName() {
                return storeName;
            }

            public void setStoreName(String storeName) {
                this.storeName = storeName;
            }

            public String getStoreId() {
                return storeId;
            }

            public void setStoreId(String storeId) {
                this.storeId = storeId;
            }

            public String getOrderDeliveryMethodId() {
                return orderDeliveryMethodId;
            }

            public void setOrderDeliveryMethodId(String orderDeliveryMethodId) {
                this.orderDeliveryMethodId = orderDeliveryMethodId;
            }

            public String getOrderDeliveryMethod() {
                return orderDeliveryMethod;
            }

            public void setOrderDeliveryMethod(String orderDeliveryMethod) {
                this.orderDeliveryMethod = orderDeliveryMethod;
            }

            public String getOrderDeliveryFee() {
                return orderDeliveryFee;
            }

            public void setOrderDeliveryFee(String orderDeliveryFee) {
                this.orderDeliveryFee = orderDeliveryFee;
            }

            public String getOrderBeforeDeliveryFee() {
                return orderBeforeDeliveryFee;
            }

            public void setOrderBeforeDeliveryFee(String orderBeforeDeliveryFee) {
                this.orderBeforeDeliveryFee = orderBeforeDeliveryFee;
            }

            public Object getServiceCode() {
                return serviceCode;
            }

            public void setServiceCode(Object serviceCode) {
                this.serviceCode = serviceCode;
            }

            public Object getOrderCancelDateStr() {
                return orderCancelDateStr;
            }

            public void setOrderCancelDateStr(Object orderCancelDateStr) {
                this.orderCancelDateStr = orderCancelDateStr;
            }

            public Object getOrderCommunityGroupon() {
                return orderCommunityGroupon;
            }

            public void setOrderCommunityGroupon(Object orderCommunityGroupon) {
                this.orderCommunityGroupon = orderCommunityGroupon;
            }

            public String getExtField1() {
                return extField1;
            }

            public void setExtField1(String extField1) {
                this.extField1 = extField1;
            }

            public String getExtField2() {
                return extField2;
            }

            public void setExtField2(String extField2) {
                this.extField2 = extField2;
            }

            public List<ItemsDTO> getItems() {
                return items;
            }

            public void setItems(List<ItemsDTO> items) {
                this.items = items;
            }


            public static class ItemsDTO {

                private Long soItemId;
                public String totalAmount;

                public String proportion;

                public String getProportion() {
                    return proportion;
                }

                public void setProportion(String proportion) {
                    this.proportion = proportion;
                }

                public String getTotalAmount() {
                    return totalAmount;
                }

                public void setTotalAmount(String totalAmount) {
                    this.totalAmount = totalAmount;
                }

                private String itemStatus;

                private String itemStatusStr;

                private String orderCode;

                private String productPriceMarket;

                private Double productPriceOriginal;

                private String productPriceSale;

                private Object productPricePoint;

                private Double productItemAmount;

                private Object productGrossWeight;

                public String productItemNum;

                private String unit;

                private String type;

                private String buyType;

                private String productSaleType;

                public String productPicPath;

                public String productCname;

                private Object standard;

                private Long storeMpId;

                private Object differenceAfterAmount;

                private Long seriesParentId;

                private Object serviceDate;

                private Object serviceTimeStart;

                private Object serviceTimeEnd;

                private Object serviceDateTimeStr;

                private Object expiryTime;

                public String getChecked() {
                    return checked;
                }

                public void setChecked(String checked) {
                    this.checked = checked;
                }

                public    String checked="0";//表示选中的意思


                private List<SupportedReturnTypesDTO> supportedReturnTypes;

                public List<ProportionBean>  proportionlist;

                @Override
                public String toString() {
                    return "ItemsDTO{" +
                            "proportionlist=" + proportionlist +
                            '}';
                }

                public List<ProportionBean> getProportionlist() {
                    return proportionlist;
                }

                public void setProportionlist(List<ProportionBean> proportionlist) {
                    this.proportionlist = proportionlist;
                }

                private String applynum;

                public String getApplynum() {
                    return applynum;
                }

                public void setApplynum(String applynum) {
                    this.applynum = applynum;
                }

                public Long getSoItemId() {
                    return soItemId;
                }

                public void setSoItemId(Long soItemId) {
                    this.soItemId = soItemId;
                }

                public String getItemStatus() {
                    return itemStatus;
                }

                public void setItemStatus(String itemStatus) {
                    this.itemStatus = itemStatus;
                }

                public String getItemStatusStr() {
                    return itemStatusStr;
                }

                public void setItemStatusStr(String itemStatusStr) {
                    this.itemStatusStr = itemStatusStr;
                }

                public String getOrderCode() {
                    return orderCode;
                }

                public void setOrderCode(String orderCode) {
                    this.orderCode = orderCode;
                }

                public String getProductPriceMarket() {
                    return productPriceMarket;
                }

                public void setProductPriceMarket(String productPriceMarket) {
                    this.productPriceMarket = productPriceMarket;
                }

                public Double getProductPriceOriginal() {
                    return productPriceOriginal;
                }

                public void setProductPriceOriginal(Double productPriceOriginal) {
                    this.productPriceOriginal = productPriceOriginal;
                }

                public String getProductPriceSale() {
                    return productPriceSale;
                }

                public void setProductPriceSale(String productPriceSale) {
                    this.productPriceSale = productPriceSale;
                }

                public Object getProductPricePoint() {
                    return productPricePoint;
                }

                public void setProductPricePoint(Object productPricePoint) {
                    this.productPricePoint = productPricePoint;
                }

                public Double getProductItemAmount() {
                    return productItemAmount;
                }

                public void setProductItemAmount(Double productItemAmount) {
                    this.productItemAmount = productItemAmount;
                }

                public Object getProductGrossWeight() {
                    return productGrossWeight;
                }

                public void setProductGrossWeight(Object productGrossWeight) {
                    this.productGrossWeight = productGrossWeight;
                }

                public String getProductItemNum() {
                    return productItemNum;
                }

                public void setProductItemNum(String productItemNum) {
                    this.productItemNum = productItemNum;
                }

                public String getUnit() {
                    return unit;
                }

                public void setUnit(String unit) {
                    this.unit = unit;
                }

                public String getType() {
                    return type;
                }

                public void setType(String type) {
                    this.type = type;
                }

                public String getBuyType() {
                    return buyType;
                }

                public void setBuyType(String buyType) {
                    this.buyType = buyType;
                }

                public String getProductSaleType() {
                    return productSaleType;
                }

                public void setProductSaleType(String productSaleType) {
                    this.productSaleType = productSaleType;
                }

                public String getProductPicPath() {
                    return productPicPath;
                }

                public void setProductPicPath(String productPicPath) {
                    this.productPicPath = productPicPath;
                }

                public String getProductCname() {
                    return productCname;
                }

                public void setProductCname(String productCname) {
                    this.productCname = productCname;
                }

                public Object getStandard() {
                    return standard;
                }

                public void setStandard(Object standard) {
                    this.standard = standard;
                }

                public Long getStoreMpId() {
                    return storeMpId;
                }

                public void setStoreMpId(Long storeMpId) {
                    this.storeMpId = storeMpId;
                }

                public Object getDifferenceAfterAmount() {
                    return differenceAfterAmount;
                }

                public void setDifferenceAfterAmount(Object differenceAfterAmount) {
                    this.differenceAfterAmount = differenceAfterAmount;
                }

                public Long getSeriesParentId() {
                    return seriesParentId;
                }

                public void setSeriesParentId(Long seriesParentId) {
                    this.seriesParentId = seriesParentId;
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

                public Object getServiceTimeEnd() {
                    return serviceTimeEnd;
                }

                public void setServiceTimeEnd(Object serviceTimeEnd) {
                    this.serviceTimeEnd = serviceTimeEnd;
                }

                public Object getServiceDateTimeStr() {
                    return serviceDateTimeStr;
                }

                public void setServiceDateTimeStr(Object serviceDateTimeStr) {
                    this.serviceDateTimeStr = serviceDateTimeStr;
                }

                public Object getExpiryTime() {
                    return expiryTime;
                }

                public void setExpiryTime(Object expiryTime) {
                    this.expiryTime = expiryTime;
                }

                public List<SupportedReturnTypesDTO> getSupportedReturnTypes() {
                    return supportedReturnTypes;
                }

                public void setSupportedReturnTypes(List<SupportedReturnTypesDTO> supportedReturnTypes) {
                    this.supportedReturnTypes = supportedReturnTypes;
                }

                public static class  ProportionBean{
                    public String proportion;
                    public String check;
                   public String decimal;

                    @Override
                    public String toString() {
                        return "ProportionBean{" +
                                "proportion='" + proportion + '\'' +
                                ", check='" + check + '\'' +
                                ", decimal='" + decimal + '\'' +
                                '}';
                    }

                    public ProportionBean(String proportion, String check, String decimal) {
                        this.proportion = proportion;
                        this.check = check;
                        this.decimal = decimal;
                    }

                    public ProportionBean() {
                    }

                    public String getDecimal() {
                        return decimal;
                    }

                    public void setDecimal(String decimal) {
                        this.decimal = decimal;
                    }

                    public String getProportion() {
                        return proportion;
                    }

                    public void setProportion(String proportion) {
                        this.proportion = proportion;
                    }

                    public String getCheck() {
                        return check;
                    }

                    public void setCheck(String check) {
                        this.check = check;
                    }
                }

                public static class SupportedReturnTypesDTO {

                    private String type;

                    private String name;

                    private Object reason;

                    private Object isItemReason;

                    private Long id;

                    private String productItemNum;

                    private Double productItemAmount;

                    private String productItemUnionAmount;

                    private String returnedReturnProductItemNum;

                    private String returnedApplyReturnAmount;

                    private String availableReturnProductItemNum;



                    private String availableReturnProductAmount;

                    private Object productGrossWeight;

                    private String returnedGrossWeight;

                    private Object availableReturnGrossWeight;

                    private String packagingFee;

                    private String returnedPoints;

                    private String returnedPointMoney;

                    private String returnedCommission;

                    private String returnedGiftCard;

                    private String onePrice;

                    private String orderCode;

                    private Object itemReason;

                    private String proportionMap;

                    private  String returnSuccessItemNum;

                    public String getReturnSuccessItemNum() {
                        return returnSuccessItemNum;
                    }

                    public void setReturnSuccessItemNum(String returnSuccessItemNum) {
                        this.returnSuccessItemNum = returnSuccessItemNum;
                    }

                    public String getProportionMap() {
                        return proportionMap;
                    }

                    public void setProportionMap(String proportionMap) {
                        this.proportionMap = proportionMap;
                    }

                    public String getType() {
                        return type;
                    }

                    public void setType(String type) {
                        this.type = type;
                    }

                    public String getName() {
                        return name;
                    }

                    public void setName(String name) {
                        this.name = name;
                    }

                    public Object getReason() {
                        return reason;
                    }

                    public void setReason(Object reason) {
                        this.reason = reason;
                    }

                    public Object getIsItemReason() {
                        return isItemReason;
                    }

                    public void setIsItemReason(Object isItemReason) {
                        this.isItemReason = isItemReason;
                    }

                    public Long getId() {
                        return id;
                    }

                    public void setId(Long id) {
                        this.id = id;
                    }

                    public String getProductItemNum() {
                        return productItemNum;
                    }

                    public void setProductItemNum(String productItemNum) {
                        this.productItemNum = productItemNum;
                    }

                    public Double getProductItemAmount() {
                        return productItemAmount;
                    }

                    public void setProductItemAmount(Double productItemAmount) {
                        this.productItemAmount = productItemAmount;
                    }

                    public String getProductItemUnionAmount() {
                        return productItemUnionAmount;
                    }

                    public void setProductItemUnionAmount(String productItemUnionAmount) {
                        this.productItemUnionAmount = productItemUnionAmount;
                    }

                    public String getReturnedReturnProductItemNum() {
                        return returnedReturnProductItemNum;
                    }

                    public void setReturnedReturnProductItemNum(String returnedReturnProductItemNum) {
                        this.returnedReturnProductItemNum = returnedReturnProductItemNum;
                    }

                    public String getReturnedApplyReturnAmount() {
                        return returnedApplyReturnAmount;
                    }

                    public void setReturnedApplyReturnAmount(String returnedApplyReturnAmount) {
                        this.returnedApplyReturnAmount = returnedApplyReturnAmount;
                    }

                    public String getAvailableReturnProductItemNum() {
                        return availableReturnProductItemNum;
                    }

                    public void setAvailableReturnProductItemNum(String availableReturnProductItemNum) {
                        this.availableReturnProductItemNum = availableReturnProductItemNum;
                    }

                    public String getAvailableReturnProductAmount() {
                        return availableReturnProductAmount;
                    }

                    public void setAvailableReturnProductAmount(String availableReturnProductAmount) {
                        this.availableReturnProductAmount = availableReturnProductAmount;
                    }

                    public Object getProductGrossWeight() {
                        return productGrossWeight;
                    }

                    public void setProductGrossWeight(Object productGrossWeight) {
                        this.productGrossWeight = productGrossWeight;
                    }

                    public String getReturnedGrossWeight() {
                        return returnedGrossWeight;
                    }

                    public void setReturnedGrossWeight(String returnedGrossWeight) {
                        this.returnedGrossWeight = returnedGrossWeight;
                    }

                    public Object getAvailableReturnGrossWeight() {
                        return availableReturnGrossWeight;
                    }

                    public void setAvailableReturnGrossWeight(Object availableReturnGrossWeight) {
                        this.availableReturnGrossWeight = availableReturnGrossWeight;
                    }

                    public String getPackagingFee() {
                        return packagingFee;
                    }

                    public void setPackagingFee(String packagingFee) {
                        this.packagingFee = packagingFee;
                    }

                    public String getReturnedPoints() {
                        return returnedPoints;
                    }

                    public void setReturnedPoints(String returnedPoints) {
                        this.returnedPoints = returnedPoints;
                    }

                    public String getReturnedPointMoney() {
                        return returnedPointMoney;
                    }

                    public void setReturnedPointMoney(String returnedPointMoney) {
                        this.returnedPointMoney = returnedPointMoney;
                    }

                    public String getReturnedCommission() {
                        return returnedCommission;
                    }

                    public void setReturnedCommission(String returnedCommission) {
                        this.returnedCommission = returnedCommission;
                    }

                    public String getReturnedGiftCard() {
                        return returnedGiftCard;
                    }

                    public void setReturnedGiftCard(String returnedGiftCard) {
                        this.returnedGiftCard = returnedGiftCard;
                    }

                    public String getOnePrice() {
                        return onePrice;
                    }

                    public void setOnePrice(String onePrice) {
                        this.onePrice = onePrice;
                    }

                    public String getOrderCode() {
                        return orderCode;
                    }

                    public void setOrderCode(String orderCode) {
                        this.orderCode = orderCode;
                    }

                    public Object getItemReason() {
                        return itemReason;
                    }

                    public void setItemReason(Object itemReason) {
                        this.itemReason = itemReason;
                    }
                }
            }
        }
    }
}
