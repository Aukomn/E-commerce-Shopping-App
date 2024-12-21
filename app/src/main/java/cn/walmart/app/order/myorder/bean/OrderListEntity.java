package cn.walmart.app.order.myorder.bean;

import java.io.Serializable;
import java.util.List;

public class OrderListEntity implements Serializable {
    public String orderCode;
    public String parentOrderCode;
    public Integer isLeaf;
    public Integer orderType;
    public String orderSourceCode;
    public String expectArrivalEndTime;
    public String expectArrivalTimeStr;

    public Integer orderStatus;
    public String orderStatusStr;
    public String orderCreateTimeStr;
    public String extField1;
    public String extField2;

    public Double itemsTotalCount;
    public List<OrdersDTO> orders;
    public String storeName;
    public Double paymentAmount;
    public OperationsDTO operations;
    public HeaderVODTO headerVO;

    public Double remainPaymentAmount;
    public Object presell;
    public Object vCardType;
    public List<ItemsDTO> allItems;
    public Integer orderSource;
    public Integer orderPaymentStatus;
    public Long storeId;
    public String fullGoodReceiverAddress;
    public String goodReceiverName;
    public String goodReceiverMobile;
    public Double orderBeforeDeliveryFee;
    public Integer pmUsedPoints;
    public Object delayReceiveDays;
    public Object soVerificationCodeList;
    public String countDownEndTimeStr;
    public int newPriceFlag;

    public boolean isSelectMore;

    public boolean isSelectMore() {
        return isSelectMore;
    }

    public void setSelectMore(boolean selectMore) {
        isSelectMore = selectMore;
    }

    public int getNewPriceFlag() {
        return newPriceFlag;
    }

    public void setNewPriceFlag(int newPriceFlag) {
        this.newPriceFlag = newPriceFlag;
    }

    public int getItemsTotalCount() {
        if (itemsTotalCount == null) {
            return 0;
        }
        return (int) itemsTotalCount.longValue();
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
    public static class OperationsDTO {
        public OperationDTO canPay;
        public OperationDTO canPayRemaining;
        public OperationDTO canPayBooking;
        public OperationDTO canRecart;
        public OperationDTO canShowInvoice;
        public OperationDTO canInviteFriend;
        public OperationDTO canGetCarmine;
        public OperationDTO canAfterSale;
        public OperationDTO canImmediatelyEvaluate;
        public OperationDTO canConfirmReceive;
        public OperationDTO canViewCoupon;
        public OperationDTO canDelete;
        public OperationDTO canUpdateServiceDate;
        public OperationDTO canQueryShipping;
        public OperationDTO canUpdateAddress;
        public OperationDTO canCancel;
        public OperationDTO canRequireInvoice;
        public OperationDTO canReorderInvoice;


    }

    public static class OperationDTO {
        public Boolean display;
        public Object sort;
    }


    public static class OrdersDTO {
        public String orderCode;
        public String parentOrderCode;
        public String storeName;
        public Integer isLeaf;
        public Object orderSourceCode;
        public List<ItemsDTO> items;
        public Integer orderStatus;
        public String orderStatusStr;
        public Object orderCommunityGroupon;
        public String extField1;
        public String extField2;

    }

    public static class ItemsDTO {
        public String productPicPath;
        public String productCname;
        public Object standard;
        public Long storeMpId;
        public Long seriesParentId;
        public Double productPriceSale;
        public String unit;
        public Double productItemNum;
    }
}
