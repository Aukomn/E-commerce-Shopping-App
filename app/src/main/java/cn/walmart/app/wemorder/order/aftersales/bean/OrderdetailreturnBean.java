package cn.walmart.app.wemorder.order.aftersales.bean;

import java.util.List;

public class OrderdetailreturnBean {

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

        private Long id;

        private String returnCode;
        private int orderSource;

        private String orderCode;

        private Long merchantId;

        private String returnStatus;

        private String returnStatusStr;

        private String returnStatusNote;

        private Integer type;

        private Object applyTime;

        private String returnRemark;

        private Object courierNumber;

        private Object logisticsCompany;

        private String consigneeAddress;

        private Object consigneeName;

        private String consigneeMobile;

        private List<String> picUrlList;

        private Object merchantPicUrlList;

        private Object returnVideoUrlList;

        private String createTime;

        private String orderCreateTime;

        private Boolean canUpdate;

        private int goodsReturnType;

        private Object serviceDesc;

        private Object actualReturnAmount;

        private String returnReasonId;

        private String returnReason;

        private Boolean canCancel;

        private String sysSource;

        private String freight;

        private Object auditReason;

        private Object exchangeOrderCode;

        private Object reverseOrderGetRefundmentVO;

        private Double applyUnionReturnAmount;

        private Double actualUnionReturnAmount;
        private Object actualReturnPoints;
        private Object actualReturnPointMoney;
        private Object actualReturnCommission;
        private Object actualReturnGiftCard;

        private String actualReturnExtField1;

        private Object actualReturnExtField2;

        private Object actualReturnExtField3;

        private Object actualReturnExtField4;

        private Object actualReturnExtField5;

        private Object compensatoryAmount;
        private Integer actualReturnAccountAsset;
        private Object goodsStatus;
        private String fullGoodReceiverAddress;
        private String goodReceiverName;
        private String goodReceiverMobile;
        private Object sendBackStatus;
        private Object inspectionDesc;
        private String returnStatusRemark;
        private Object isPickUp;
        private String arriveStoreStartTime;
        private String arriveStoreEndTime;
        private String returnReasonIdStr;
        private String goodsReturnTypeStr;
        private String typeStr;
        private List<RoadsDTO> roads;
        private List<ReturnProductDTO> returnProduct;
        private List<Integer> allowModificationType;
        private List<AllowModificationTypeListDTO> allowModificationTypeList;

        private String storeId;
        private String extField1;
        private String isCancel;

        private String actualReturnPackagingFee;

        public String getExtField1() {
            return extField1;
        }

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

        public String getIsCancel() {
            return isCancel;
        }

        public void setIsCancel(String isCancel) {
            this.isCancel = isCancel;
        }

        public String getActualReturnPackagingFee() {
            return actualReturnPackagingFee;
        }

        public void setActualReturnPackagingFee(String actualReturnPackagingFee) {
            this.actualReturnPackagingFee = actualReturnPackagingFee;
        }

        public String getStoreId() {
            return storeId;
        }

        public void setStoreId(String storeId) {
            this.storeId = storeId;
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

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public Long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(Long merchantId) {
            this.merchantId = merchantId;
        }

        public String getReturnStatus() {
            return returnStatus;
        }

        public void setReturnStatus(String returnStatus) {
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

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public Object getApplyTime() {
            return applyTime;
        }

        public void setApplyTime(Object applyTime) {
            this.applyTime = applyTime;
        }

        public String getReturnRemark() {
            return returnRemark;
        }

        public void setReturnRemark(String returnRemark) {
            this.returnRemark = returnRemark;
        }

        public Object getCourierNumber() {
            return courierNumber;
        }

        public void setCourierNumber(Object courierNumber) {
            this.courierNumber = courierNumber;
        }

        public Object getLogisticsCompany() {
            return logisticsCompany;
        }

        public void setLogisticsCompany(Object logisticsCompany) {
            this.logisticsCompany = logisticsCompany;
        }

        public String getConsigneeAddress() {
            return consigneeAddress;
        }

        public void setConsigneeAddress(String consigneeAddress) {
            this.consigneeAddress = consigneeAddress;
        }

        public Object getConsigneeName() {
            return consigneeName;
        }

        public void setConsigneeName(Object consigneeName) {
            this.consigneeName = consigneeName;
        }

        public String getConsigneeMobile() {
            return consigneeMobile;
        }

        public void setConsigneeMobile(String consigneeMobile) {
            this.consigneeMobile = consigneeMobile;
        }

        public List<String> getPicUrlList() {
            return picUrlList;
        }

        public void setPicUrlList(List<String> picUrlList) {
            this.picUrlList = picUrlList;
        }

        public Object getMerchantPicUrlList() {
            return merchantPicUrlList;
        }

        public void setMerchantPicUrlList(Object merchantPicUrlList) {
            this.merchantPicUrlList = merchantPicUrlList;
        }

        public Object getReturnVideoUrlList() {
            return returnVideoUrlList;
        }

        public void setReturnVideoUrlList(Object returnVideoUrlList) {
            this.returnVideoUrlList = returnVideoUrlList;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setOrderCreateTime(String orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }

        public Boolean isCanUpdate() {
            return canUpdate;
        }

        public void setCanUpdate(Boolean canUpdate) {
            this.canUpdate = canUpdate;
        }

        public int getGoodsReturnType() {
            return goodsReturnType;
        }

        public void setGoodsReturnType(int goodsReturnType) {
            this.goodsReturnType = goodsReturnType;
        }

        public Object getServiceDesc() {
            return serviceDesc;
        }

        public void setServiceDesc(Object serviceDesc) {
            this.serviceDesc = serviceDesc;
        }

        public Object getActualReturnAmount() {
            return actualReturnAmount;
        }

        public void setActualReturnAmount(Object actualReturnAmount) {
            this.actualReturnAmount = actualReturnAmount;
        }

        public String getReturnReasonId() {
            return returnReasonId;
        }

        public void setReturnReasonId(String returnReasonId) {
            this.returnReasonId = returnReasonId;
        }

        public String getReturnReason() {
            return returnReason;
        }

        public void setReturnReason(String returnReason) {
            this.returnReason = returnReason;
        }

        public Boolean isCanCancel() {
            return canCancel;
        }

        public void setCanCancel(Boolean canCancel) {
            this.canCancel = canCancel;
        }

        public String getSysSource() {
            return sysSource;
        }

        public void setSysSource(String sysSource) {
            this.sysSource = sysSource;
        }

        public String getFreight() {
            return freight;
        }

        public void setFreight(String freight) {
            this.freight = freight;
        }

        public Object getAuditReason() {
            return auditReason;
        }

        public void setAuditReason(Object auditReason) {
            this.auditReason = auditReason;
        }

        public Object getExchangeOrderCode() {
            return exchangeOrderCode;
        }

        public void setExchangeOrderCode(Object exchangeOrderCode) {
            this.exchangeOrderCode = exchangeOrderCode;
        }

        public Object getReverseOrderGetRefundmentVO() {
            return reverseOrderGetRefundmentVO;
        }

        public void setReverseOrderGetRefundmentVO(Object reverseOrderGetRefundmentVO) {
            this.reverseOrderGetRefundmentVO = reverseOrderGetRefundmentVO;
        }

        public Double getApplyUnionReturnAmount() {
            return applyUnionReturnAmount;
        }

        public void setApplyUnionReturnAmount(Double applyUnionReturnAmount) {
            this.applyUnionReturnAmount = applyUnionReturnAmount;
        }

        public Double getActualUnionReturnAmount() {
            return actualUnionReturnAmount;
        }

        public void setActualUnionReturnAmount(Double actualUnionReturnAmount) {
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

        public String getActualReturnExtField1() {
            return actualReturnExtField1;
        }

        public void setActualReturnExtField1(String actualReturnExtField1) {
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

        public Object getCompensatoryAmount() {
            return compensatoryAmount;
        }

        public void setCompensatoryAmount(Object compensatoryAmount) {
            this.compensatoryAmount = compensatoryAmount;
        }

        public Integer getActualReturnAccountAsset() {
            return actualReturnAccountAsset;
        }

        public void setActualReturnAccountAsset(Integer actualReturnAccountAsset) {
            this.actualReturnAccountAsset = actualReturnAccountAsset;
        }

        public Object getGoodsStatus() {
            return goodsStatus;
        }

        public void setGoodsStatus(Object goodsStatus) {
            this.goodsStatus = goodsStatus;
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

        public String getGoodReceiverMobile() {
            return goodReceiverMobile;
        }

        public void setGoodReceiverMobile(String goodReceiverMobile) {
            this.goodReceiverMobile = goodReceiverMobile;
        }

        public Object getSendBackStatus() {
            return sendBackStatus;
        }

        public void setSendBackStatus(Object sendBackStatus) {
            this.sendBackStatus = sendBackStatus;
        }

        public Object getInspectionDesc() {
            return inspectionDesc;
        }

        public void setInspectionDesc(Object inspectionDesc) {
            this.inspectionDesc = inspectionDesc;
        }

        public String getReturnStatusRemark() {
            return returnStatusRemark;
        }

        public void setReturnStatusRemark(String returnStatusRemark) {
            this.returnStatusRemark = returnStatusRemark;
        }

        public Object getIsPickUp() {
            return isPickUp;
        }

        public void setIsPickUp(Object isPickUp) {
            this.isPickUp = isPickUp;
        }

        public String getArriveStoreStartTime() {
            return arriveStoreStartTime;
        }

        public void setArriveStoreStartTime(String arriveStoreStartTime) {
            this.arriveStoreStartTime = arriveStoreStartTime;
        }

        public String getArriveStoreEndTime() {
            return arriveStoreEndTime;
        }

        public void setArriveStoreEndTime(String arriveStoreEndTime) {
            this.arriveStoreEndTime = arriveStoreEndTime;
        }

        public String getReturnReasonIdStr() {
            return returnReasonIdStr;
        }

        public void setReturnReasonIdStr(String returnReasonIdStr) {
            this.returnReasonIdStr = returnReasonIdStr;
        }

        public String getGoodsReturnTypeStr() {
            return goodsReturnTypeStr;
        }

        public void setGoodsReturnTypeStr(String goodsReturnTypeStr) {
            this.goodsReturnTypeStr = goodsReturnTypeStr;
        }

        public String getTypeStr() {
            return typeStr;
        }

        public void setTypeStr(String typeStr) {
            this.typeStr = typeStr;
        }

        public List<RoadsDTO> getRoads() {
            return roads;
        }

        public void setRoads(List<RoadsDTO> roads) {
            this.roads = roads;
        }

        public List<ReturnProductDTO> getReturnProduct() {
            return returnProduct;
        }

        public void setReturnProduct(List<ReturnProductDTO> returnProduct) {
            this.returnProduct = returnProduct;
        }

        public List<Integer> getAllowModificationType() {
            return allowModificationType;
        }

        public void setAllowModificationType(List<Integer> allowModificationType) {
            this.allowModificationType = allowModificationType;
        }

        public List<AllowModificationTypeListDTO> getAllowModificationTypeList() {
            return allowModificationTypeList;
        }

        public void setAllowModificationTypeList(List<AllowModificationTypeListDTO> allowModificationTypeList) {
            this.allowModificationTypeList = allowModificationTypeList;
        }

        public static class RoadsDTO {
            private Integer index;
            private String name;
            private String notes;
            private Boolean light;

            public Integer getIndex() {
                return index;
            }

            public void setIndex(Integer index) {
                this.index = index;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getNotes() {
                return notes;
            }

            public void setNotes(String notes) {
                this.notes = notes;
            }

            public Boolean isLight() {
                return light;
            }

            public void setLight(Boolean light) {
                this.light = light;
            }
        }

        public static class ReturnProductDTO {
            private Long id;
            private Long soItemId;
            private Long returnId;
            private Long mpId;
            private Long storeMpId;
            private String name;
            private String picUrl;
            private Object attributes;
            private Integer num;
            private Double productPriceSale;
            private Object productPricePoint;
            private String applyUnionReturnAmount;
            private Double availableReturnProductItemNum;
            private Double availableReturnProductAmount;
            private int orderSource;

            private String proportion;
            private String productProportion;

            public int getOrderSource() {
                return orderSource;
            }

            public void setOrderSource(int orderSource) {
                this.orderSource = orderSource;
            }

            public String getProductProportion() {
                return productProportion;
            }

            public void setProductProportion(String productProportion) {
                this.productProportion = productProportion;
            }

            public String getProportion() {
                return proportion;
            }

            public void setProportion(String proportion) {
                this.proportion = proportion;
            }

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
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

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getPicUrl() {
                return picUrl;
            }

            public void setPicUrl(String picUrl) {
                this.picUrl = picUrl;
            }

            public Object getAttributes() {
                return attributes;
            }

            public void setAttributes(Object attributes) {
                this.attributes = attributes;
            }

            public Integer getNum() {
                return num;
            }

            public void setNum(Integer num) {
                this.num = num;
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

            public Double getAvailableReturnProductItemNum() {
                return availableReturnProductItemNum;
            }

            public void setAvailableReturnProductItemNum(Double availableReturnProductItemNum) {
                this.availableReturnProductItemNum = availableReturnProductItemNum;
            }

            public Double getAvailableReturnProductAmount() {
                return availableReturnProductAmount;
            }

            public void setAvailableReturnProductAmount(Double availableReturnProductAmount) {
                this.availableReturnProductAmount = availableReturnProductAmount;
            }
        }

        public static class AllowModificationTypeListDTO {
            private Integer type;
            private String typeStr;

            public Integer getType() {
                return type;
            }

            public void setType(Integer type) {
                this.type = type;
            }

            public String getTypeStr() {
                return typeStr;
            }

            public void setTypeStr(String typeStr) {
                this.typeStr = typeStr;
            }
        }
    }
}
