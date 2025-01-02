/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;


import java.util.Arrays;
import java.util.List;

public class AfterSalesBean {

    private String code;
    private String message;
    private List<Data> data;
    private int total;
    private int totalPages;
    private boolean success;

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

    public List<Data> getData() {
        return data;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean getSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class ReturnProduct {

        private String id;
        private String productPicPath;
        private int returnProductItemNum;
        private String productCname;
        private String attributes;
        private String checkProductAttr;
        private long mpId;
        private String productPriceSale;
        private String extField2;
        private String returnId;

        private int productPricePoint;
        private double applyReturnAmount;

        public double getApplyReturnAmount() {
            return applyReturnAmount;
        }

        public void setApplyReturnAmount(double applyReturnAmount) {
            this.applyReturnAmount = applyReturnAmount;
        }

        public int getProductPricePoint() {
            return productPricePoint;
        }

        public void setProductPricePoint(int productPricePoint) {
            this.productPricePoint = productPricePoint;
        }
        public String getReturnId() {
            return returnId;
        }

        public void setReturnId(String returnId) {
            this.returnId = returnId;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getProductPicPath() {
            return productPicPath;
        }

        public void setProductPicPath(String productPicPath) {
            this.productPicPath = productPicPath;
        }

        public int getReturnProductItemNum() {
            return returnProductItemNum;
        }

        public void setReturnProductItemNum(int returnProductItemNum) {
            this.returnProductItemNum = returnProductItemNum;
        }

        public String getCheckProductAttr() {
            return checkProductAttr;
        }

        public void setCheckProductAttr(String checkProductAttr) {
            this.checkProductAttr = checkProductAttr;
        }

        public String getProductCname() {
            return productCname;
        }

        public void setProductCname(String productCname) {
            this.productCname = productCname;
        }


        public String getAttributes() {
            return attributes;
        }

        public void setAttributes(String attributes) {
            this.attributes = attributes;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public String getProductPriceSale() {
            return productPriceSale;
        }

        public void setProductPriceSale(String productPriceSale) {
            this.productPriceSale = productPriceSale;
        }


        public String getExtField2() {
            return extField2;
        }

        public void setExtField2(String extField2) {
            this.extField2 = extField2;
        }

    }

    public static class ProductOperateType {

        private String priceStrategy;
        private String merchantCode;
        private long merchantId;
        private String merchantTypeName;
        private String merchantOrgId;
        private String merchantType;
        private String merchantName;
        private int operateType;
        private String bgColor;
        private String fontColor;
        private String iconText;

        public String getPriceStrategy() {
            return priceStrategy;
        }

        public void setPriceStrategy(String priceStrategy) {
            this.priceStrategy = priceStrategy;
        }

        public String getMerchantCode() {
            return merchantCode;
        }

        public void setMerchantCode(String merchantCode) {
            this.merchantCode = merchantCode;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantTypeName() {
            return merchantTypeName;
        }

        public void setMerchantTypeName(String merchantTypeName) {
            this.merchantTypeName = merchantTypeName;
        }

        public String getMerchantOrgId() {
            return merchantOrgId;
        }

        public void setMerchantOrgId(String merchantOrgId) {
            this.merchantOrgId = merchantOrgId;
        }

        public String getMerchantType() {
            return merchantType;
        }

        public void setMerchantType(String merchantType) {
            this.merchantType = merchantType;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public int getOperateType() {
            return operateType;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public String getFontColor() {
            return fontColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public String getIconText() {
            return iconText;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

    }

    public static class Data {

        public static final int OPERATIONS_APPLY_AFTER_CANCEL = 1; // 取消申请
        public static final int OPERATIONS_CONTRACT_SERVICE = 2; // 联系客服
        public static final int OPERATIONS_COMPLAIN = 3; // 我要投诉
        public static final int OPERATIONS_FILL_LOGISTICS_NUM = 4; // 填写物流单号
        public static final int OPERATIONS_LOGISTICS = 5; // 查询物流
        public static final int OPERATIONS_CHOOSE_DOOR_METHOD = 6; // 选择退货方式
        public static final int OPERATIONS_WAITING_FOR_DOORSTEP = 7; // 等待上门取件

        private String returnStatusStr;         // 状态标题
        private String freight;

        private String triggerAfterMinutes;     // 倒计时 (申请时间:有triggerAfterMinutes字段 展示 倒计时样式 为空为null取 申请时间applyTime)
        private String triggerAfterCountDownSeconds;     // 倒计时 (申请时间:有triggerAfterMinutes字段 展示 倒计时样式 为空为null取 申请时间applyTime)
        private String applyTime;               // 申请时间
        private String updateTime;              // 取消时间
        private String auditReason;             // 驳回原因

        private long id;
        private String returnCode;
        private String orderCode;
        private int returnStatus;
        private String actualReturnAmount;
        private int type;

        private String consigneeAddress;
        private String consigneeName;
        private String consigneeMobile;

        private String operatorId;
        private String userName;
        private List<ReturnProduct> returnProduct;
        private ProductOperateType productOperateType;
        private long storeId;
        private String storeName;
        private String createTime;
        private long merchantId;
        private int isPickUp;
        private String logisticsCompany;
        private String logisticsCompanyId;
        private String courierNumber;
        private String sendBackStatusStr;
        private String strButton;
        private String typeStr;
        private int totalReturnProductNum;
        private String returnReasonId;
        private String returnReasonIdStr;
        private String returnRemark;
        private double packagingFee;
        private List<String> telPhones;
        private String csTekGroupId;
        private String applyReturnAmount;
        private double deductAmount;
        private double actualReturnTotalAmount;
        private String deductTypeStr;
        private String paymentChannelStr;
        private String returnTotalAmount;
        private String actualReturnPackagingFee;
        private long autoCheckMinutes;
        private int orderSource;
        private int totalPricePoint;
        private int returnTotalPoint;
        public int getReturnTotalPoint() {
            return returnTotalPoint;
        }

        public void setReturnTotalPoint(int returnTotalPoint) {
            this.returnTotalPoint = returnTotalPoint;
        }
        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

        public int getTotalPricePoint() {
            return totalPricePoint;
        }

        public void setTotalPricePoint(int totalPricePoint) {
            this.totalPricePoint = totalPricePoint;
        }


        private int inStoreFlag;//为0就是普通模式，为1是进店模式

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public double getActualReturnTotalAmount() {
            return actualReturnTotalAmount;
        }

        public void setActualReturnTotalAmount(double actualReturnTotalAmount) {
            this.actualReturnTotalAmount = actualReturnTotalAmount;
        }

        public String getConsigneeAddress() {
            return consigneeAddress;
        }

        public void setConsigneeAddress(String consigneeAddress) {
            this.consigneeAddress = consigneeAddress;
        }

        public String getConsigneeName() {
            return consigneeName;
        }

        public void setConsigneeName(String consigneeName) {
            this.consigneeName = consigneeName;
        }

        public String getConsigneeMobile() {
            return consigneeMobile;
        }

        public void setConsigneeMobile(String consigneeMobile) {
            this.consigneeMobile = consigneeMobile;
        }

        public String getSendBackStatusStr() {
            return sendBackStatusStr;
        }

        public void setSendBackStatusStr(String sendBackStatusStr) {
            this.sendBackStatusStr = sendBackStatusStr;
        }

        public String getFreight() {
            return freight;
        }

        public void setFreight(String freight) {
            this.freight = freight;
        }


        public String getTriggerAfterCountDownSeconds() {
            return triggerAfterCountDownSeconds;
        }

        public void setTriggerAfterCountDownSeconds(String triggerAfterCountDownSeconds) {
            this.triggerAfterCountDownSeconds = triggerAfterCountDownSeconds;
        }

        public String getTriggerAfterMinutes() {
            return triggerAfterMinutes;
        }

        public void setTriggerAfterMinutes(String triggerAfterMinutes) {
            this.triggerAfterMinutes = triggerAfterMinutes;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        public String getAuditReason() {
            return auditReason;
        }

        public void setAuditReason(String auditReason) {
            this.auditReason = auditReason;
        }

        public String getActualReturnPackagingFee() {
            return actualReturnPackagingFee;
        }

        public void setActualReturnPackagingFee(String actualReturnPackagingFee) {
            this.actualReturnPackagingFee = actualReturnPackagingFee;
        }

        public String getReturnTotalAmount() {
            return returnTotalAmount;
        }

        public void setReturnTotalAmount(String returnTotalAmount) {
            this.returnTotalAmount = returnTotalAmount;
        }

        public double getDeductAmount() {
            return deductAmount;
        }

        public void setDeductAmount(double deductAmount) {
            this.deductAmount = deductAmount;
        }

        public String getDeductTypeStr() {
            return deductTypeStr;
        }

        public void setDeductTypeStr(String deductTypeStr) {
            this.deductTypeStr = deductTypeStr;
        }

        public String getPaymentChannelStr() {
            return paymentChannelStr;
        }

        public void setPaymentChannelStr(String paymentChannelStr) {
            this.paymentChannelStr = paymentChannelStr;
        }

        public String getApplyReturnAmount() {
            return applyReturnAmount;
        }

        public void setApplyReturnAmount(String applyReturnAmount) {
            this.applyReturnAmount = applyReturnAmount;
        }

        public List<String> getTelPhones() {
            return telPhones;
        }

        public void setTelPhones(List<String> telPhones) {
            this.telPhones = telPhones;
        }

        public String getCsTekGroupId() {
            return csTekGroupId;
        }

        public void setCsTekGroupId(String csTekGroupId) {
            this.csTekGroupId = csTekGroupId;
        }

        public String getReturnReasonIdStr() {
            return returnReasonIdStr;
        }

        public void setReturnReasonIdStr(String returnReasonIdStr) {
            this.returnReasonIdStr = returnReasonIdStr;
        }

        public double getPackagingFee() {
            return packagingFee;
        }

        public void setPackagingFee(double packagingFee) {
            this.packagingFee = packagingFee;
        }

        public boolean isOperationEnable(int operations) {
            String strButton = getStrButton();
            if (strButton == null) {
                return false;
            }
            String[] arr = strButton.split(",");

            switch (operations) {
                case OPERATIONS_APPLY_AFTER_CANCEL:
                    return Arrays.asList(arr).contains("1");
                case OPERATIONS_CONTRACT_SERVICE:
                    return Arrays.asList(arr).contains("2");
                case OPERATIONS_COMPLAIN:
                    return Arrays.asList(arr).contains("3");
                case OPERATIONS_FILL_LOGISTICS_NUM:
                    return Arrays.asList(arr).contains("4");
                case OPERATIONS_LOGISTICS:
                    return Arrays.asList(arr).contains("5");
                case OPERATIONS_CHOOSE_DOOR_METHOD:
                    return Arrays.asList(arr).contains("6");
                case OPERATIONS_WAITING_FOR_DOORSTEP:
                    return Arrays.asList(arr).contains("7");
            }

            return false;
        }

        public String getReturnRemark() {
            return returnRemark;
        }

        public void setReturnRemark(String returnRemark) {
            this.returnRemark = returnRemark;
        }

        public String getReturnReasonId() {
            return returnReasonId;
        }

        public void setReturnReasonId(String returnReasonId) {
            this.returnReasonId = returnReasonId;
        }

        public int getTotalReturnProductNum() {
            return totalReturnProductNum;
        }

        public void setTotalReturnProductNum(int totalReturnProductNum) {
            this.totalReturnProductNum = totalReturnProductNum;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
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

        public int getReturnStatus() {
            return returnStatus;
        }

        public void setReturnStatus(int returnStatus) {
            this.returnStatus = returnStatus;
        }

        public String getActualReturnAmount() {
            return actualReturnAmount;
        }

        public void setActualReturnAmount(String actualReturnAmount) {
            this.actualReturnAmount = actualReturnAmount;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getApplyTime() {
            return applyTime;
        }

        public void setApplyTime(String applyTime) {
            this.applyTime = applyTime;
        }

        public String getOperatorId() {
            return operatorId;
        }

        public void setOperatorId(String operatorId) {
            this.operatorId = operatorId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public List<ReturnProduct> getReturnProduct() {
            return returnProduct;
        }

        public void setReturnProduct(List<ReturnProduct> returnProduct) {
            this.returnProduct = returnProduct;
        }

        public ProductOperateType getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(ProductOperateType productOperateType) {
            this.productOperateType = productOperateType;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public int getIsPickUp() {
            return isPickUp;
        }

        public void setIsPickUp(int isPickUp) {
            this.isPickUp = isPickUp;
        }

        public String getLogisticsCompany() {
            return logisticsCompany;
        }

        public void setLogisticsCompany(String logisticsCompany) {
            this.logisticsCompany = logisticsCompany;
        }

        public String getLogisticsCompanyId() {
            return logisticsCompanyId;
        }

        public void setLogisticsCompanyId(String logisticsCompanyId) {
            this.logisticsCompanyId = logisticsCompanyId;
        }

        public String getCourierNumber() {
            return courierNumber;
        }

        public void setCourierNumber(String courierNumber) {
            this.courierNumber = courierNumber;
        }

        public String getStrButton() {
            return strButton;
        }

        public void setStrButton(String strButton) {
            this.strButton = strButton;
        }

        public String getTypeStr() {
            return typeStr;
        }

        public void setTypeStr(String typeStr) {
            this.typeStr = typeStr;
        }

        public String getReturnStatusStr() {
            return returnStatusStr;
        }

        public void setReturnStatusStr(String returnStatusStr) {
            this.returnStatusStr = returnStatusStr;
        }

        public long getAutoCheckMinutes() {
            return autoCheckMinutes;
        }

        public void setAutoCheckMinutes(long autoCheckMinutes) {
            this.autoCheckMinutes = autoCheckMinutes;
        }
    }

}