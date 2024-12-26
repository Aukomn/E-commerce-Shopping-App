package cn.walmart.app.wemorder.allorder.bean;

import java.util.List;

public class OrderNewListBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public String orderCode;
        public String parentOrderCode;
        public int isLeaf;
        public Object userId;
        public Object orderSourceCode;
        public int orderSource;
        public int orderStatus;
        public String orderStatusStr;
        public String fullGoodReceiverAddress;
        public String goodReceiverName;
        public Object pickupAddressName;
        public String goodReceiverMobile;
        public String storeName;
        public long storeId;
        public List<OrdersDTO> orders;
        public Object orderPaymentType;
        public String orderPaymentTypeStr;
        public int orderPaymentStatus;
        public double productAmount;
        public double orderAmount;
        public double orderDeliveryFee;
        public double orderBeforeDeliveryFee;
        public double taxAmount;
        public int orderPromotionDiscount;
        public Object secondPaymentFlows;
        public int orderPaidByCoupon;
        public Object firstPaymentAmount;
        public double remainPaymentAmount;
        public Object currentPaymentAmount;
        public double paymentAmount;
        public double itemsTotalCount;
        public Object orderCreateTime;
        public String orderCreateTimeStr;
        public String orderPaymentTimeStr;
        public String orderCancelDateStr;
        public OperationsDTO operations;


        public SwitchesDTO switches;
        public Object presell;
        public OrderShareAmountDTO orderShareAmount;
        public Object lat;
        public Object lng;
        public HeaderVODTO headerVO;
        public LatestReturnDatesDTO latestReturnDates;
        public Object vCardType;
        public Object hermesList;
        public int pmUsedPoints;
        public Object orderRemarkUser;
        public Object selfStationBusinessTime;
        public Object selfStationContractMobile;
        public String expectArrivalStartTime;
        public String expectArrivalEndTime;
        public String orderReceiveDateStr;
        public String paymentChannelStr;
        public String payNo;
        public int interestsCoupon;
        public Object userInterestsCardId;
        public Object delayReceiveDays;
        public String extField1;
        public String extField7;
        public String extField8;
        public int orderGivePoints;
        public String needPaymentAmount;
        public String receiveTimeStr;
        public String orderCompleteDateStr;
        public String csTekGroupId;
        public String deductType;
        public double deductAmount;

        public float paymentChannelAmount;

        public static class OperationsDTO {
            public CanPayDTO canPay;
            public CanPayRemainingDTO canPayRemaining;
            public CanPayBookingDTO canPayBooking;
            public CanRecartDTO canRecart;
            public CanShowInvoiceDTO canShowInvoice;
            public CanInviteFriendDTO canInviteFriend;
            public CanGetCarmineDTO canGetCarmine;
            public CanAfterSaleDTO canAfterSale;
            public CanImmediatelyEvaluateDTO canImmediatelyEvaluate;
            public CanConfirmReceiveDTO canConfirmReceive;
            public CanViewCouponDTO canViewCoupon;
            public CanDeleteDTO canDelete;
            public CanUpdateServiceDateDTO canUpdateServiceDate;
            public CanQueryShippingDTO canQueryShipping;
            public CanUpdateAddressDTO canUpdateAddress;
            public CanReorderInvoiceDTO canReorderInvoice;
            public CanCancelDTO canCancel;
            public CanRequireInvoiceDTO canRequireInvoice;

            public static class CanPayDTO {
                public boolean display;
                public int sort;
            }

            public static class CanPayRemainingDTO {
                public boolean display;
                public int sort;
            }

            public static class CanPayBookingDTO {
                public boolean display;
                public int sort;
            }

            public static class CanRecartDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanShowInvoiceDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanInviteFriendDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanGetCarmineDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanAfterSaleDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanImmediatelyEvaluateDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanConfirmReceiveDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanViewCouponDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanDeleteDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanUpdateServiceDateDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanQueryShippingDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanUpdateAddressDTO {
                public boolean display;
                public int sort;
            }

            public static class CanReorderInvoiceDTO {
                public boolean display;
                public Object sort;
            }

            public static class CanCancelDTO {
                public boolean display;
                public int sort;
            }

            public static class CanRequireInvoiceDTO {
                public boolean display;
                public Object sort;
            }
        }



        public static class SwitchesDTO {
            public boolean showAddress;
            public boolean showDelivery;
        }

        public static class OrderShareAmountDTO {
            public long id;
            public Object soItemId;
            public String orderCode;
            public double amount;
            public double amountSharePromotion;
            public double amountShareCoupon;
            public double orderReferralAmount;
            public int pmUsedPoints;
            public double pmUsedMoney;
            public double pmPaidByAccount;
            public double pmGiftCardAmount;
            public double amountShareDeliveryFee;
            public Object amountSharePackaging;
            public Object extField1;
            public Object extField2;
            public Object extField3;
            public Object extField4;
            public Object extField5;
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

        public int getIsLeaf() {
            return isLeaf;
        }

        public void setIsLeaf(int isLeaf) {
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

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

        public int getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(int orderStatus) {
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

        public Object getPickupAddressName() {
            return pickupAddressName;
        }

        public void setPickupAddressName(Object pickupAddressName) {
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

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public List<OrdersDTO> getOrders() {
            return orders;
        }

        public void setOrders(List<OrdersDTO> orders) {
            this.orders = orders;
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

        public int getOrderPaymentStatus() {
            return orderPaymentStatus;
        }

        public void setOrderPaymentStatus(int orderPaymentStatus) {
            this.orderPaymentStatus = orderPaymentStatus;
        }

        public double getProductAmount() {
            return productAmount;
        }

        public void setProductAmount(double productAmount) {
            this.productAmount = productAmount;
        }

        public double getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }

        public double getOrderDeliveryFee() {
            return orderDeliveryFee;
        }

        public void setOrderDeliveryFee(double orderDeliveryFee) {
            this.orderDeliveryFee = orderDeliveryFee;
        }

        public double getOrderBeforeDeliveryFee() {
            return orderBeforeDeliveryFee;
        }

        public void setOrderBeforeDeliveryFee(double orderBeforeDeliveryFee) {
            this.orderBeforeDeliveryFee = orderBeforeDeliveryFee;
        }

        public double getTaxAmount() {
            return taxAmount;
        }

        public void setTaxAmount(double taxAmount) {
            this.taxAmount = taxAmount;
        }

        public int getOrderPromotionDiscount() {
            return orderPromotionDiscount;
        }

        public void setOrderPromotionDiscount(int orderPromotionDiscount) {
            this.orderPromotionDiscount = orderPromotionDiscount;
        }

        public Object getSecondPaymentFlows() {
            return secondPaymentFlows;
        }

        public void setSecondPaymentFlows(Object secondPaymentFlows) {
            this.secondPaymentFlows = secondPaymentFlows;
        }

        public int getOrderPaidByCoupon() {
            return orderPaidByCoupon;
        }

        public void setOrderPaidByCoupon(int orderPaidByCoupon) {
            this.orderPaidByCoupon = orderPaidByCoupon;
        }

        public Object getFirstPaymentAmount() {
            return firstPaymentAmount;
        }

        public void setFirstPaymentAmount(Object firstPaymentAmount) {
            this.firstPaymentAmount = firstPaymentAmount;
        }

        public double getRemainPaymentAmount() {
            return remainPaymentAmount;
        }

        public void setRemainPaymentAmount(double remainPaymentAmount) {
            this.remainPaymentAmount = remainPaymentAmount;
        }

        public Object getCurrentPaymentAmount() {
            return currentPaymentAmount;
        }

        public void setCurrentPaymentAmount(Object currentPaymentAmount) {
            this.currentPaymentAmount = currentPaymentAmount;
        }

        public double getPaymentAmount() {
            return paymentAmount;
        }

        public void setPaymentAmount(double paymentAmount) {
            this.paymentAmount = paymentAmount;
        }

        public double getItemsTotalCount() {
            return itemsTotalCount;
        }

        public void setItemsTotalCount(double itemsTotalCount) {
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

        public String getOrderPaymentTimeStr() {
            return orderPaymentTimeStr;
        }

        public void setOrderPaymentTimeStr(String orderPaymentTimeStr) {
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

        public Object getvCardType() {
            return vCardType;
        }

        public void setvCardType(Object vCardType) {
            this.vCardType = vCardType;
        }

        public Object getHermesList() {
            return hermesList;
        }

        public void setHermesList(Object hermesList) {
            this.hermesList = hermesList;
        }

        public int getPmUsedPoints() {
            return pmUsedPoints;
        }

        public void setPmUsedPoints(int pmUsedPoints) {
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

        public int getInterestsCoupon() {
            return interestsCoupon;
        }

        public void setInterestsCoupon(int interestsCoupon) {
            this.interestsCoupon = interestsCoupon;
        }

        public Object getUserInterestsCardId() {
            return userInterestsCardId;
        }

        public void setUserInterestsCardId(Object userInterestsCardId) {
            this.userInterestsCardId = userInterestsCardId;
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

        public String getExtField7() {
            return extField7;
        }

        public void setExtField7(String extField7) {
            this.extField7 = extField7;
        }

        public String getExtField8() {
            return extField8;
        }

        public void setExtField8(String extField8) {
            this.extField8 = extField8;
        }

        public int getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setOrderGivePoints(int orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }

        public String getNeedPaymentAmount() {
            return needPaymentAmount;
        }

        public void setNeedPaymentAmount(String needPaymentAmount) {
            this.needPaymentAmount = needPaymentAmount;
        }

        public String getReceiveTimeStr() {
            return receiveTimeStr;
        }

        public void setReceiveTimeStr(String receiveTimeStr) {
            this.receiveTimeStr = receiveTimeStr;
        }

        public String getOrderCompleteDateStr() {
            return orderCompleteDateStr;
        }

        public void setOrderCompleteDateStr(String orderCompleteDateStr) {
            this.orderCompleteDateStr = orderCompleteDateStr;
        }

        public String getCsTekGroupId() {
            return csTekGroupId;
        }

        public void setCsTekGroupId(String csTekGroupId) {
            this.csTekGroupId = csTekGroupId;
        }

        public String getDeductType() {
            return deductType;
        }

        public void setDeductType(String deductType) {
            this.deductType = deductType;
        }

        public double getDeductAmount() {
            return deductAmount;
        }

        public void setDeductAmount(double deductAmount) {
            this.deductAmount = deductAmount;
        }

        public float getPaymentChannelAmount() {
            return paymentChannelAmount;
        }

        public void setPaymentChannelAmount(float paymentChannelAmount) {
            this.paymentChannelAmount = paymentChannelAmount;
        }

        public static class HeaderVODTO {
            public String orderCode;
            public int orderStatus;
            public int orderSource;
            public String orderStatusStr;
            public String statusDescribe;
            public double currentPaymentAmount;
            public int orderType;
            public Object delivery;
            public String countDownEndTimeStr;
            public int countDownType;
            public Object presell;
            public Object orderSourceCode;
            public int orderPaymentType;
        }

        public static class LatestReturnDatesDTO {
        }

        public static class OrdersDTO {
            public String orderCode;
            public String parentOrderCode;
            public int isLeaf;
            public int orderStatus;
            public String orderStatusStr;
            public String storeName;
            public long storeId;
            public String orderDeliveryMethodId;
            public String orderDeliveryMethod;
            public double orderDeliveryFee;
            public double orderBeforeDeliveryFee;
            public List<ItemsDTO> items;
            public List<SoVerificationCodeListDTO> soVerificationCodeList;

            public Object serviceCode;
            public Object orderCancelDateStr;
            public Object orderCommunityGroupon;
            public String extField1;
            public String extField2;
            public int interestsCoupon;
            public String invoiceTitleContent;
            public String taxpayerIdentificationCode;
            public String orderRemarkUser;
            public float totalProductAmount;
            public float packagingFee;
            public SoCommunityGroupon soCommunityGroupon;
            public int orderSource;

            public static class ItemsDTO {
                public long soItemId;
                public int itemStatus;
                public String itemStatusStr;
                public String orderCode;
                public double productPriceMarket;
                public double productPriceOriginal;
                public double productPriceSale;
                public Object productPricePoint;
                public double productItemAmount;
                public double productGrossWeight;
                public double productItemNum;
                public Object unit;
                public int type;
                public int buyType;
                public List<?> supportedReturnTypes;
                public int productSaleType;
                public String productPicPath;
                public String productCname;
                public Object standard;
                public long storeMpId;
                public Object differenceAfterAmount;
                public long seriesParentId;
                public Object serviceDate;
                public Object serviceTimeStart;
                public Object serviceTimeEnd;
                public Object serviceDateTimeStr;
                public Object expiryTime;
                public int orderSource;
                //可以提货的数量
                public int canVerifyNum;
                //正在售后数量
                public int refundingNum;
                //已售后数量
                public int refundedNum;
            }
            public class SoVerificationCodeListDTO {

                public long id;
                public String createUserid;
                public String createTime;
                public String updateUserid;
                public String updateTime;
                public String createUsername;
                public String updateUsername;
                public long companyId;
                public int isDeleted;
                public String verificationCode;
                public String businessType;
                public String orderCode;
                public String packageCode;
                public long businessId;
                public String productItemNum;
                public int canVerifyNum;
                public String verifiedNum;
                public int refundingNum;
                public int refundedNum;
                public String expiryTime;
                public int isAvailable;
                public String productName;
                public String productPicPath;
                public String selfPositionName;
                public String detailAddress;

                public String getDetailAddress() {
                    return detailAddress;
                }

                public void setDetailAddress(String detailAddress) {
                    this.detailAddress = detailAddress;
                }

                public String getSelfPositionName() {
                    return selfPositionName;
                }

                public void setSelfPositionName(String selfPositionName) {
                    this.selfPositionName = selfPositionName;
                }

                public void setId(long id) {
                    this.id = id;
                }
                public long getId() {
                    return id;
                }

                public void setCreateUserid(String createUserid) {
                    this.createUserid = createUserid;
                }
                public String getCreateUserid() {
                    return createUserid;
                }

                public void setCreateTime(String createTime) {
                    this.createTime = createTime;
                }
                public String getCreateTime() {
                    return createTime;
                }

                public void setUpdateUserid(String updateUserid) {
                    this.updateUserid = updateUserid;
                }
                public String getUpdateUserid() {
                    return updateUserid;
                }

                public void setUpdateTime(String updateTime) {
                    this.updateTime = updateTime;
                }
                public String getUpdateTime() {
                    return updateTime;
                }

                public void setCreateUsername(String createUsername) {
                    this.createUsername = createUsername;
                }
                public String getCreateUsername() {
                    return createUsername;
                }

                public void setUpdateUsername(String updateUsername) {
                    this.updateUsername = updateUsername;
                }
                public String getUpdateUsername() {
                    return updateUsername;
                }

                public void setCompanyId(long companyId) {
                    this.companyId = companyId;
                }
                public long getCompanyId() {
                    return companyId;
                }

                public void setIsDeleted(int isDeleted) {
                    this.isDeleted = isDeleted;
                }
                public int getIsDeleted() {
                    return isDeleted;
                }

                public void setVerificationCode(String verificationCode) {
                    this.verificationCode = verificationCode;
                }
                public String getVerificationCode() {
                    return verificationCode;
                }

                public void setBusinessType(String businessType) {
                    this.businessType = businessType;
                }
                public String getBusinessType() {
                    return businessType;
                }

                public void setOrderCode(String orderCode) {
                    this.orderCode = orderCode;
                }
                public String getOrderCode() {
                    return orderCode;
                }

                public void setPackageCode(String packageCode) {
                    this.packageCode = packageCode;
                }
                public String getPackageCode() {
                    return packageCode;
                }

                public void setBusinessId(long businessId) {
                    this.businessId = businessId;
                }
                public long getBusinessId() {
                    return businessId;
                }

                public void setProductItemNum(String productItemNum) {
                    this.productItemNum = productItemNum;
                }
                public String getProductItemNum() {
                    return productItemNum;
                }

                public void setCanVerifyNum(int canVerifyNum) {
                    this.canVerifyNum = canVerifyNum;
                }
                public int getCanVerifyNum() {
                    return canVerifyNum;
                }

                public void setVerifiedNum(String verifiedNum) {
                    this.verifiedNum = verifiedNum;
                }
                public String getVerifiedNum() {
                    return verifiedNum;
                }

                public void setRefundingNum(int refundingNum) {
                    this.refundingNum = refundingNum;
                }
                public int getRefundingNum() {
                    return refundingNum;
                }

                public void setRefundedNum(int refundedNum) {
                    this.refundedNum = refundedNum;
                }
                public int getRefundedNum() {
                    return refundedNum;
                }

                public void setExpiryTime(String expiryTime) {
                    this.expiryTime = expiryTime;
                }
                public String getExpiryTime() {
                    return expiryTime;
                }

                public void setIsAvailable(int isAvailable) {
                    this.isAvailable = isAvailable;
                }
                public int getIsAvailable() {
                    return isAvailable;
                }

                public void setProductName(String productName) {
                    this.productName = productName;
                }
                public String getProductName() {
                    return productName;
                }

                public void setProductPicPath(String productPicPath) {
                    this.productPicPath = productPicPath;
                }
                public String getProductPicPath() {
                    return productPicPath;
                }

            }
            public static class SoCommunityGroupon {

                public String id;
                public String createUserid;
                public String createTime;
                public String updateUserid;
                public String updateTime;
                public String createUsername;
                public String updateUsername;
                public String companyId;
                public String isDeleted;
                public String hermesId;
                public String orderCode;
                public String parentOrderCode;
                public String captainId;
                public String captainName;
                public String pickupUserMobile;
                public String pickupUserName;
                public String groupCode;
                public String orderDistribution;
                public String deliveryConditions;
                public String activityEndTime;
                public String captainMobile;
                public String provinceCode;
                public String cityCode;
                public String regionCode;
                public String province;
                public String city;
                public String region;
                public String detailAddress;
                public String lat;
                public String lng;
                public String dailyClosingTimeStr;
                public String startDeliverGoodTime;
                public String endDeliverGoodTime;
                public String selfPositionName;

                public String getId() {
                    return id;
                }

                public void setId(String id) {
                    this.id = id;
                }

                public String getCreateUserid() {
                    return createUserid;
                }

                public void setCreateUserid(String createUserid) {
                    this.createUserid = createUserid;
                }

                public String getCreateTime() {
                    return createTime;
                }

                public void setCreateTime(String createTime) {
                    this.createTime = createTime;
                }

                public String getUpdateUserid() {
                    return updateUserid;
                }

                public void setUpdateUserid(String updateUserid) {
                    this.updateUserid = updateUserid;
                }

                public String getUpdateTime() {
                    return updateTime;
                }

                public void setUpdateTime(String updateTime) {
                    this.updateTime = updateTime;
                }

                public String getCreateUsername() {
                    return createUsername;
                }

                public void setCreateUsername(String createUsername) {
                    this.createUsername = createUsername;
                }

                public String getUpdateUsername() {
                    return updateUsername;
                }

                public void setUpdateUsername(String updateUsername) {
                    this.updateUsername = updateUsername;
                }

                public String getCompanyId() {
                    return companyId;
                }

                public void setCompanyId(String companyId) {
                    this.companyId = companyId;
                }

                public String getIsDeleted() {
                    return isDeleted;
                }

                public void setIsDeleted(String isDeleted) {
                    this.isDeleted = isDeleted;
                }

                public String getHermesId() {
                    return hermesId;
                }

                public void setHermesId(String hermesId) {
                    this.hermesId = hermesId;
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

                public String getCaptainId() {
                    return captainId;
                }

                public void setCaptainId(String captainId) {
                    this.captainId = captainId;
                }

                public String getCaptainName() {
                    return captainName;
                }

                public void setCaptainName(String captainName) {
                    this.captainName = captainName;
                }

                public String getPickupUserMobile() {
                    return pickupUserMobile;
                }

                public void setPickupUserMobile(String pickupUserMobile) {
                    this.pickupUserMobile = pickupUserMobile;
                }

                public String getPickupUserName() {
                    return pickupUserName;
                }

                public void setPickupUserName(String pickupUserName) {
                    this.pickupUserName = pickupUserName;
                }

                public String getGroupCode() {
                    return groupCode;
                }

                public void setGroupCode(String groupCode) {
                    this.groupCode = groupCode;
                }

                public String getOrderDistribution() {
                    return orderDistribution;
                }

                public void setOrderDistribution(String orderDistribution) {
                    this.orderDistribution = orderDistribution;
                }

                public String getDeliveryConditions() {
                    return deliveryConditions;
                }

                public void setDeliveryConditions(String deliveryConditions) {
                    this.deliveryConditions = deliveryConditions;
                }

                public String getActivityEndTime() {
                    return activityEndTime;
                }

                public void setActivityEndTime(String activityEndTime) {
                    this.activityEndTime = activityEndTime;
                }

                public String getCaptainMobile() {
                    return captainMobile;
                }

                public void setCaptainMobile(String captainMobile) {
                    this.captainMobile = captainMobile;
                }

                public String getProvinceCode() {
                    return provinceCode;
                }

                public void setProvinceCode(String provinceCode) {
                    this.provinceCode = provinceCode;
                }

                public String getCityCode() {
                    return cityCode;
                }

                public void setCityCode(String cityCode) {
                    this.cityCode = cityCode;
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

                public String getCity() {
                    return city;
                }

                public void setCity(String city) {
                    this.city = city;
                }

                public String getRegion() {
                    return region;
                }

                public void setRegion(String region) {
                    this.region = region;
                }

                public String getDetailAddress() {
                    return detailAddress;
                }

                public void setDetailAddress(String detailAddress) {
                    this.detailAddress = detailAddress;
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

                public String getDailyClosingTimeStr() {
                    return dailyClosingTimeStr;
                }

                public void setDailyClosingTimeStr(String dailyClosingTimeStr) {
                    this.dailyClosingTimeStr = dailyClosingTimeStr;
                }

                public String getStartDeliverGoodTime() {
                    return startDeliverGoodTime;
                }

                public void setStartDeliverGoodTime(String startDeliverGoodTime) {
                    this.startDeliverGoodTime = startDeliverGoodTime;
                }

                public String getEndDeliverGoodTime() {
                    return endDeliverGoodTime;
                }

                public void setEndDeliverGoodTime(String endDeliverGoodTime) {
                    this.endDeliverGoodTime = endDeliverGoodTime;
                }

                public String getSelfPositionName() {
                    return selfPositionName;
                }

                public void setSelfPositionName(String selfPositionName) {
                    this.selfPositionName = selfPositionName;
                }
            }

        }
    }
}
