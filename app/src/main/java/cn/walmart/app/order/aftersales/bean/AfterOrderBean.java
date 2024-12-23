package cn.walmart.app.order.aftersales.bean;

import java.util.List;

public class AfterOrderBean {


    private String code;

    private String message;

    private Integer total;

    private Integer totalPages;

    private Boolean success;

    private List<DataDTO> data;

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

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public List<DataDTO> getData() {
        return data;
    }

    public void setData(List<DataDTO> data) {
        this.data = data;
    }

    public static class DataDTO {

        private Long id;

        private String returnCode;
        private int orderSource;

        private String orderCode;

        private Integer returnStatus;

        private String returnStatusStr;

        private String returnStatusNote;

        private double applyUnionReturnAmount;

        private Object actualUnionReturnAmount;

        private Object actualReturnPoints;

        private Object actualReturnPointMoney;

        private Object actualReturnCommission;

        private Object actualReturnGiftCard;

        private Object actualReturnExtField1;

        private Object actualReturnExtField2;

        private Object actualReturnExtField3;

        private Object actualReturnExtField4;

        private Object actualReturnExtField5;

        private Integer type;

        private String applyTime;

        private Object operatorId;

        private String userName;

        private Long storeId;

        private String storeName;

        private Integer refundStatus;

        private String refundStatusStr;

        private Object auditReason;

        private Object sendBackStatus;

        private String freight;

        private Object compensatoryAmount;

        private Object isPickUp;

        private String typeStr;

        private List<ReturnProductDTO> returnProduct;


        private String goodsReturnType;

        private String arriveStoreStartTime;

        private String arriveStoreEndTime;
        String address;
        private String returnReason;
        private String isCancel;

        public String getIsCancel() {
            return isCancel;
        }

        public void setIsCancel(String isCancel) {
            this.isCancel = isCancel;
        }

        public String getReturnReason() {
            return returnReason;
        }

        public void setReturnReason(String returnReason) {
            this.returnReason = returnReason;
        }

        private String actualReturnPackagingFee;

        public String getActualReturnPackagingFee() {
            return actualReturnPackagingFee;
        }

        public void setActualReturnPackagingFee(String actualReturnPackagingFee) {
            this.actualReturnPackagingFee = actualReturnPackagingFee;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getArriveStoreEndTime() {
            return arriveStoreEndTime;
        }

        public void setArriveStoreEndTime(String arriveStoreEndTime) {
            this.arriveStoreEndTime = arriveStoreEndTime;
        }

        public String getArriveStoreStartTime() {
            return arriveStoreStartTime;
        }

        public void setArriveStoreStartTime(String arriveStoreStartTime) {
            this.arriveStoreStartTime = arriveStoreStartTime;
        }

        public String getGoodsReturnType() {
            return goodsReturnType;
        }

        public void setGoodsReturnType(String goodsReturnType) {
            this.goodsReturnType = goodsReturnType;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getReturnCode() {
            return returnCode;
        }

        public void setReturnCode(String returnCode) {
            this.returnCode = returnCode;
        }

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public Integer getReturnStatus() {
            return returnStatus;
        }

        public void setReturnStatus(Integer returnStatus) {
            this.returnStatus = returnStatus;
        }

        public String getReturnStatusStr() {
            return returnStatusStr;
        }

        public void setReturnStatusStr(String returnStatusStr) {
            this.returnStatusStr = returnStatusStr;
        }

        public String getReturnStatusNote() {
            return returnStatusNote;
        }

        public void setReturnStatusNote(String returnStatusNote) {
            this.returnStatusNote = returnStatusNote;
        }

        public double getApplyUnionReturnAmount() {
            return applyUnionReturnAmount;
        }

        public void setApplyUnionReturnAmount(double applyUnionReturnAmount) {
            this.applyUnionReturnAmount = applyUnionReturnAmount;
        }

        public Object getActualUnionReturnAmount() {
            return actualUnionReturnAmount;
        }

        public void setActualUnionReturnAmount(Object actualUnionReturnAmount) {
            this.actualUnionReturnAmount = actualUnionReturnAmount;
        }

        public Object getActualReturnPoints() {
            return actualReturnPoints;
        }

        public void setActualReturnPoints(Object actualReturnPoints) {
            this.actualReturnPoints = actualReturnPoints;
        }

        public Object getActualReturnPointMoney() {
            return actualReturnPointMoney;
        }

        public void setActualReturnPointMoney(Object actualReturnPointMoney) {
            this.actualReturnPointMoney = actualReturnPointMoney;
        }

        public Object getActualReturnCommission() {
            return actualReturnCommission;
        }

        public void setActualReturnCommission(Object actualReturnCommission) {
            this.actualReturnCommission = actualReturnCommission;
        }

        public Object getActualReturnGiftCard() {
            return actualReturnGiftCard;
        }

        public void setActualReturnGiftCard(Object actualReturnGiftCard) {
            this.actualReturnGiftCard = actualReturnGiftCard;
        }

        public Object getActualReturnExtField1() {
            return actualReturnExtField1;
        }

        public void setActualReturnExtField1(Object actualReturnExtField1) {
            this.actualReturnExtField1 = actualReturnExtField1;
        }

        public Object getActualReturnExtField2() {
            return actualReturnExtField2;
        }

        public void setActualReturnExtField2(Object actualReturnExtField2) {
            this.actualReturnExtField2 = actualReturnExtField2;
        }

        public Object getActualReturnExtField3() {
            return actualReturnExtField3;
        }

        public void setActualReturnExtField3(Object actualReturnExtField3) {
            this.actualReturnExtField3 = actualReturnExtField3;
        }

        public Object getActualReturnExtField4() {
            return actualReturnExtField4;
        }

        public void setActualReturnExtField4(Object actualReturnExtField4) {
            this.actualReturnExtField4 = actualReturnExtField4;
        }

        public Object getActualReturnExtField5() {
            return actualReturnExtField5;
        }

        public void setActualReturnExtField5(Object actualReturnExtField5) {
            this.actualReturnExtField5 = actualReturnExtField5;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getApplyTime() {
            return applyTime;
        }

        public void setApplyTime(String applyTime) {
            this.applyTime = applyTime;
        }

        public Object getOperatorId() {
            return operatorId;
        }

        public void setOperatorId(Object operatorId) {
            this.operatorId = operatorId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public Long getStoreId() {
            return storeId;
        }

        public void setStoreId(Long storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public Integer getRefundStatus() {
            return refundStatus;
        }

        public void setRefundStatus(Integer refundStatus) {
            this.refundStatus = refundStatus;
        }

        public String getRefundStatusStr() {
            return refundStatusStr;
        }

        public void setRefundStatusStr(String refundStatusStr) {
            this.refundStatusStr = refundStatusStr;
        }

        public Object getAuditReason() {
            return auditReason;
        }

        public void setAuditReason(Object auditReason) {
            this.auditReason = auditReason;
        }

        public Object getSendBackStatus() {
            return sendBackStatus;
        }

        public void setSendBackStatus(Object sendBackStatus) {
            this.sendBackStatus = sendBackStatus;
        }

        public String getFreight() {
            return freight;
        }

        public void setFreight(String freight) {
            this.freight = freight;
        }

        public Object getCompensatoryAmount() {
            return compensatoryAmount;
        }

        public void setCompensatoryAmount(Object compensatoryAmount) {
            this.compensatoryAmount = compensatoryAmount;
        }

        public Object getIsPickUp() {
            return isPickUp;
        }

        public void setIsPickUp(Object isPickUp) {
            this.isPickUp = isPickUp;
        }

        public String getTypeStr() {
            return typeStr;
        }

        public void setTypeStr(String typeStr) {
            this.typeStr = typeStr;
        }

        public List<ReturnProductDTO> getReturnProduct() {
            return returnProduct;
        }

        public void setReturnProduct(List<ReturnProductDTO> returnProduct) {
            this.returnProduct = returnProduct;
        }


        public static class ReturnProductDTO {

            private Object id;

            private Long soItemId;

            private Long returnId;

            private String productPicPath;

            private Integer returnProductItemNum;

            private String productCname;
            private int orderSource;


            private Object applyReturnAmount;

            private Object attributes;

            private Long mpId;

            private Long storeMpId;

            private String extInfo;

            private Double productPriceSale;

            private Object productPricePoint;

            private String applyUnionReturnAmount;

            private Object availableReturnProductItemNum;

            private Object availableReturnProductAmount;

            private Double productItemNum;

            private Object proportion;

            public Object getId() {
                return id;
            }

            public void setId(Object id) {
                this.id = id;
            }

            public int getOrderSource() {
                return orderSource;
            }

            public void setOrderSource(int orderSource) {
                this.orderSource = orderSource;
            }

            public Long getSoItemId() {
                return soItemId;
            }

            public void setSoItemId(Long soItemId) {
                this.soItemId = soItemId;
            }

            public Long getReturnId() {
                return returnId;
            }

            public void setReturnId(Long returnId) {
                this.returnId = returnId;
            }

            public String getProductPicPath() {
                return productPicPath;
            }

            public void setProductPicPath(String productPicPath) {
                this.productPicPath = productPicPath;
            }

            public Integer getReturnProductItemNum() {
                return returnProductItemNum;
            }

            public void setReturnProductItemNum(Integer returnProductItemNum) {
                this.returnProductItemNum = returnProductItemNum;
            }

            public String getProductCname() {
                return productCname;
            }

            public void setProductCname(String productCname) {
                this.productCname = productCname;
            }

            public Object getApplyReturnAmount() {
                return applyReturnAmount;
            }

            public void setApplyReturnAmount(Object applyReturnAmount) {
                this.applyReturnAmount = applyReturnAmount;
            }

            public Object getAttributes() {
                return attributes;
            }

            public void setAttributes(Object attributes) {
                this.attributes = attributes;
            }

            public Long getMpId() {
                return mpId;
            }

            public void setMpId(Long mpId) {
                this.mpId = mpId;
            }

            public Long getStoreMpId() {
                return storeMpId;
            }

            public void setStoreMpId(Long storeMpId) {
                this.storeMpId = storeMpId;
            }

            public String getExtInfo() {
                return extInfo;
            }

            public void setExtInfo(String extInfo) {
                this.extInfo = extInfo;
            }

            public Double getProductPriceSale() {
                return productPriceSale;
            }

            public void setProductPriceSale(Double productPriceSale) {
                this.productPriceSale = productPriceSale;
            }

            public Object getProductPricePoint() {
                return productPricePoint;
            }

            public void setProductPricePoint(Object productPricePoint) {
                this.productPricePoint = productPricePoint;
            }

            public String getApplyUnionReturnAmount() {
                return applyUnionReturnAmount;
            }

            public void setApplyUnionReturnAmount(String applyUnionReturnAmount) {
                this.applyUnionReturnAmount = applyUnionReturnAmount;
            }

            public Object getAvailableReturnProductItemNum() {
                return availableReturnProductItemNum;
            }

            public void setAvailableReturnProductItemNum(Object availableReturnProductItemNum) {
                this.availableReturnProductItemNum = availableReturnProductItemNum;
            }

            public Object getAvailableReturnProductAmount() {
                return availableReturnProductAmount;
            }

            public void setAvailableReturnProductAmount(Object availableReturnProductAmount) {
                this.availableReturnProductAmount = availableReturnProductAmount;
            }

            public Double getProductItemNum() {
                return productItemNum;
            }

            public void setProductItemNum(Double productItemNum) {
                this.productItemNum = productItemNum;
            }

            public Object getProportion() {
                return proportion;
            }

            public void setProportion(Object proportion) {
                this.proportion = proportion;
            }
        }
    }
}
