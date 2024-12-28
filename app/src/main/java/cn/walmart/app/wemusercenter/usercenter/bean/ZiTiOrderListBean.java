package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class ZiTiOrderListBean {

    private String code;
    private String message;
    private List<Data> data;
    private boolean success;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }

    public List<Data> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private String startDeliverGoodTime;
        private String endDeliverGoodTime;
        private String orderCode;
        private String pickupAddressName;
        private long pickupAddressId;
        private String productCname;
        private int productItemNum;
        private String standard;
        private String artNo;
        private int productPriceOriginal;
        private double productPriceSale;
        private String productPicPath;
        private String verificationCode;
        private long businessId;
        private int canVerifyNum;
        private int verifiedNum;
        private int refundingNum;
        private int refundedNum;
        private long soItemId;
        private int orderNum;
        private String invoiceTitleContent;
        private String orderCreateTime;
        private String orderGivePoints;
        private String orderRemarkUser;
        private String mobile;
        private String goodReceiverName;
        private String soRrturnFlag;
        private boolean checked;
        private int afterSaleNum;

        public boolean getChecked() {
            return checked;
        }

        public void setChecked(boolean checked) {
            this.checked = checked;
        }

        public int getAfterSaleNum() {
            return afterSaleNum;
        }

        public void setAfterSaleNum(int afterSaleNum) {
            this.afterSaleNum = afterSaleNum;
        }

        public void setStartDeliverGoodTime(String startDeliverGoodTime) {
            this.startDeliverGoodTime = startDeliverGoodTime;
        }

        public String getStartDeliverGoodTime() {
            return startDeliverGoodTime;
        }

        public void setEndDeliverGoodTime(String endDeliverGoodTime) {
            this.endDeliverGoodTime = endDeliverGoodTime;
        }

        public String getEndDeliverGoodTime() {
            return endDeliverGoodTime;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setPickupAddressName(String pickupAddressName) {
            this.pickupAddressName = pickupAddressName;
        }

        public String getPickupAddressName() {
            return pickupAddressName;
        }

        public void setPickupAddressId(long pickupAddressId) {
            this.pickupAddressId = pickupAddressId;
        }

        public long getPickupAddressId() {
            return pickupAddressId;
        }

        public void setProductCname(String productCname) {
            this.productCname = productCname;
        }

        public String getProductCname() {
            return productCname;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }

        public int getProductItemNum() {
            return productItemNum;
        }

        public void setStandard(String standard) {
            this.standard = standard;
        }

        public String getStandard() {
            return standard;
        }

        public void setArtNo(String artNo) {
            this.artNo = artNo;
        }

        public String getArtNo() {
            return artNo;
        }

        public void setProductPriceOriginal(int productPriceOriginal) {
            this.productPriceOriginal = productPriceOriginal;
        }

        public int getProductPriceOriginal() {
            return productPriceOriginal;
        }

        public void setProductPriceSale(double productPriceSale) {
            this.productPriceSale = productPriceSale;
        }

        public double getProductPriceSale() {
            return productPriceSale;
        }

        public void setProductPicPath(String productPicPath) {
            this.productPicPath = productPicPath;
        }

        public String getProductPicPath() {
            return productPicPath;
        }

        public void setVerificationCode(String verificationCode) {
            this.verificationCode = verificationCode;
        }

        public String getVerificationCode() {
            return verificationCode;
        }

        public void setBusinessId(long businessId) {
            this.businessId = businessId;
        }

        public long getBusinessId() {
            return businessId;
        }

        public void setCanVerifyNum(int canVerifyNum) {
            this.canVerifyNum = canVerifyNum;
        }

        public int getCanVerifyNum() {
            return canVerifyNum;
        }

        public void setVerifiedNum(int verifiedNum) {
            this.verifiedNum = verifiedNum;
        }

        public int getVerifiedNum() {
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

        public void setSoItemId(long soItemId) {
            this.soItemId = soItemId;
        }

        public long getSoItemId() {
            return soItemId;
        }

        public void setOrderNum(int orderNum) {
            this.orderNum = orderNum;
        }

        public int getOrderNum() {
            return orderNum;
        }

        public void setInvoiceTitleContent(String invoiceTitleContent) {
            this.invoiceTitleContent = invoiceTitleContent;
        }

        public String getInvoiceTitleContent() {
            return invoiceTitleContent;
        }

        public void setOrderCreateTime(String orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }

        public String getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setOrderGivePoints(String orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }

        public String getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setOrderRemarkUser(String orderRemarkUser) {
            this.orderRemarkUser = orderRemarkUser;
        }

        public String getOrderRemarkUser() {
            return orderRemarkUser;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getMobile() {
            return mobile;
        }

        public void setGoodReceiverName(String goodReceiverName) {
            this.goodReceiverName = goodReceiverName;
        }

        public String getGoodReceiverName() {
            return goodReceiverName;
        }

        public void setSoRrturnFlag(String soRrturnFlag) {
            this.soRrturnFlag = soRrturnFlag;
        }

        public String getSoRrturnFlag() {
            return soRrturnFlag;
        }

    }

}