package cn.walmart.app.wemorder.allorder.bean;

import android.util.Log;

import java.util.Arrays;
import java.util.List;

import cn.walmart.app.wemorder.orderbean.LocalMedia;
import cn.walmart.app.wemusercenter.usercenter.bean.ShopBiaoQianDataBean;


public class OrderListBean {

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

    public static class PackageList {
        private String packageCode;

        public String getPackageCode() {
            return packageCode;
        }

        public void setPackageCode(String packageCode) {
            this.packageCode = packageCode;
        }
    }


    public static class Items {

        private int viewHeight;

        public int getViewHeight() {
            return viewHeight;
        }

        public void setViewHeight(int viewHeight) {
            this.viewHeight = viewHeight;
        }

        private String productId;
        private long merchantId;
        private long mpId;
        private long storeMpId;
        private String code;
        private String artNo;
        private long categoryId;
        private String categoryName;
        private String brandId;
        private String brandName;
        private String productPicPath;
        private String productCname;
        private String attributes;
        private String standard;
        private String checkProductAttr;
        private int productItemNum;//商品数量
        private int availableReturnProductItemNum;      // 这参数代表的啥
        private float availableReturnProductAmount;
        private long soItemId;
        private int itemStatus;
        private String itemStatusStr;
        private String orderCode;
        private String orderAmount;
        private String productAmount;
        private long seriesParentId;
        private double productPriceMarket;
        private double productPriceFinal;
        private double productPriceOriginal;
        private double productPriceSale;
        private double productItemAmount;
        private String productPricePoint;
        private String productGrossWeight;
        private String unit;
        private int type;
        private String pmGivePoints;
        private int commentStatus;
        private int buyType;
        private List<supportedReturnType> supportedReturnTypes;
        private String setmealCode;
        private String setmealName;
        private String setmealNum;
        private String productAddPrice;
        private String setmealSeqNo;
        private String productSaleType;
        private String relationIngredients;
        private String canTrace;
        private int unDoNum;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String productSetmealNum;
        private String expiryTimeStr;
        private boolean checked;
        private int afterSaleNum;
        //已提货数量
        private int verifyNum;
        //可以提货的数量
        private int canVerifyNum;
        //正在售后数量
        private int refundingNum;
        //已售后数量
        private int refundedNum;
        private String returnPolicy;
        private int newPriceFlag;
        private String leakGoodsStr;
        private int minPurchaserTurn;//起订量开关：0-关，1-开
        private int multiple;//是否倍量：0-否，1-是
        private int minPurchaseQty;//起订量
        private int orderSource;
        private String typePJ;
        private String contentPJ;

        private int returnSuccessItemNum;
        private int returnIngItemNum;
        private int returnFailItemNum;
        private int returnOrderNum;
        private List<String> returnIds;

        public  List<LocalMedia> selectList;
        public  List<ShopBiaoQianDataBean.evaluateTagNamesDTO> evaluateTagNamesDTOList;

        public List<ShopBiaoQianDataBean.evaluateTagNamesDTO> getEvaluateTagNamesDTOList() {
            return evaluateTagNamesDTOList;
        }


        public void setEvaluateTagNamesDTOList(List<ShopBiaoQianDataBean.evaluateTagNamesDTO> evaluateTagNamesDTOList) {
            this.evaluateTagNamesDTOList = evaluateTagNamesDTOList;
        }

        public String getLeakGoodsStr() {
            return leakGoodsStr;
        }

        public void setLeakGoodsStr(String leakGoodsStr) {
            this.leakGoodsStr = leakGoodsStr;
        }

        public int getNewPriceFlag() {
            return newPriceFlag;
        }

        public void setNewPriceFlag(int newPriceFlag) {
            this.newPriceFlag = newPriceFlag;
        }

        public String getReturnPolicy() {
            return returnPolicy;
        }

        public void setReturnPolicy(String returnPolicy) {
            this.returnPolicy = returnPolicy;
        }

        public List<LocalMedia> getSelectList() {
            return selectList;
        }

        public void setSelectList(List<LocalMedia> selectList) {
            this.selectList = selectList;
        }

        public int getReturnSuccessItemNum() {
            return returnSuccessItemNum;
        }

        public void setReturnSuccessItemNum(int returnSuccessItemNum) {
            this.returnSuccessItemNum = returnSuccessItemNum;
        }

        public int getReturnIngItemNum() {
            return returnIngItemNum;
        }

        public void setReturnIngItemNum(int returnIngItemNum) {
            this.returnIngItemNum = returnIngItemNum;
        }

        public int getReturnFailItemNum() {
            return returnFailItemNum;
        }

        public void setReturnFailItemNum(int returnFailItemNum) {
            this.returnFailItemNum = returnFailItemNum;
        }

        public int getReturnOrderNum() {
            return returnOrderNum;
        }

        public void setReturnOrderNum(int returnOrderNum) {
            this.returnOrderNum = returnOrderNum;
        }

        public List<String> getReturnIds() {
            return returnIds;
        }

        public void setReturnIds(List<String> returnIds) {
            this.returnIds = returnIds;
        }

        public String getContentPJ() {
            return contentPJ;
        }

        public void setContentPJ(String contentPJ) {
            this.contentPJ = contentPJ;
        }

        public String getTypePJ() {
            return typePJ;
        }

        public void setTypePJ(String typePJ) {
            this.typePJ = typePJ;
        }

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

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


        public int getRefundingNum() {
            return refundingNum;
        }

        public void setRefundingNum(int refundingNum) {
            this.refundingNum = refundingNum;
        }

        public int getRefundedNum() {
            return refundedNum;
        }

        public void setRefundedNum(int refundedNum) {
            this.refundedNum = refundedNum;
        }

        public int getCanVerifyNum() {
            return canVerifyNum;
        }

        public void setCanVerifyNum(int canVerifyNum) {
            this.canVerifyNum = canVerifyNum;
        }

        public int getVerifyNum() {
            return verifyNum;
        }

        public void setVerifyNum(int verifyNum) {
            this.verifyNum = verifyNum;
        }

        public int getAvailableReturnProductItemNum() {
            return availableReturnProductItemNum;
        }

        public void setAvailableReturnProductItemNum(int availableReturnProductItemNum) {
            this.availableReturnProductItemNum = availableReturnProductItemNum;
        }

        public float getAvailableReturnProductAmount() {
            return availableReturnProductAmount;
        }

        public void setAvailableReturnProductAmount(float availableReturnProductAmount) {
            this.availableReturnProductAmount = availableReturnProductAmount;
        }

        private double allMoney;

        public double getAllMoney() {
            return getProductPriceFinal() * getProductItemNum();
        }

        public String getExpiryTimeStr() {
            return expiryTimeStr;
        }

        public void setExpiryTimeStr(String expiryTimeStr) {
            this.expiryTimeStr = expiryTimeStr;
        }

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

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public long getStoreMpId() {
            return storeMpId;
        }

        public void setStoreMpId(long storeMpId) {
            this.storeMpId = storeMpId;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getBrandId() {
            return brandId;
        }

        public void setBrandId(String brandId) {
            this.brandId = brandId;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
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

        public String getAttributes() {
            return attributes;
        }

        public void setAttributes(String attributes) {
            this.attributes = attributes;
        }

        public String getStandard() {
            return standard;
        }

        public void setStandard(String standard) {
            this.standard = standard;
        }

        public String getCheckProductAttr() {
            return checkProductAttr;
        }

        public void setCheckProductAttr(String checkProductAttr) {
            this.checkProductAttr = checkProductAttr;
        }

        public int getProductItemNum() {
            return productItemNum;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }

        public long getSoItemId() {
            return soItemId;
        }

        public void setSoItemId(long soItemId) {
            this.soItemId = soItemId;
        }

        public int getItemStatus() {
            return itemStatus;
        }

        public void setItemStatus(int itemStatus) {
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

        public long getSeriesParentId() {
            return seriesParentId;
        }

        public void setSeriesParentId(long seriesParentId) {
            this.seriesParentId = seriesParentId;
        }

        public double getProductPriceMarket() {
            return productPriceMarket;
        }

        public void setProductPriceMarket(double productPriceMarket) {
            this.productPriceMarket = productPriceMarket;
        }

        public double getProductPriceFinal() {
            return productPriceFinal;
        }

        public void setProductPriceFinal(double productPriceFinal) {
            this.productPriceFinal = productPriceFinal;
        }

        public double getProductPriceOriginal() {
            return productPriceOriginal;
        }

        public void setProductPriceOriginal(double productPriceOriginal) {
            this.productPriceOriginal = productPriceOriginal;
        }

        public double getProductPriceSale() {
            return productPriceSale;
        }

        public void setProductPriceSale(double productPriceSale) {
            this.productPriceSale = productPriceSale;
        }

        public double getProductItemAmount() {
            return productItemAmount;
        }

        public void setProductItemAmount(double productItemAmount) {
            this.productItemAmount = productItemAmount;
        }

        public String getProductPricePoint() {
            return productPricePoint;
        }

        public void setProductPricePoint(String productPricePoint) {
            this.productPricePoint = productPricePoint;
        }

        public String getProductGrossWeight() {
            return productGrossWeight;
        }

        public void setProductGrossWeight(String productGrossWeight) {
            this.productGrossWeight = productGrossWeight;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getPmGivePoints() {
            return pmGivePoints;
        }

        public void setPmGivePoints(String pmGivePoints) {
            this.pmGivePoints = pmGivePoints;
        }

        public int getCommentStatus() {
            return commentStatus;
        }

        public void setCommentStatus(int commentStatus) {
            this.commentStatus = commentStatus;
        }

        public int getBuyType() {
            return buyType;
        }

        public void setBuyType(int buyType) {
            this.buyType = buyType;
        }

        public List<supportedReturnType> getSupportedReturnTypes() {
            return supportedReturnTypes;
        }

        public void setSupportedReturnTypes(List<supportedReturnType> supportedReturnTypes) {
            this.supportedReturnTypes = supportedReturnTypes;
        }

        public String getSetmealCode() {
            return setmealCode;
        }

        public void setSetmealCode(String setmealCode) {
            this.setmealCode = setmealCode;
        }

        public String getSetmealName() {
            return setmealName;
        }

        public void setSetmealName(String setmealName) {
            this.setmealName = setmealName;
        }

        public String getSetmealNum() {
            return setmealNum;
        }

        public void setSetmealNum(String setmealNum) {
            this.setmealNum = setmealNum;
        }

        public String getProductAddPrice() {
            return productAddPrice;
        }

        public void setProductAddPrice(String productAddPrice) {
            this.productAddPrice = productAddPrice;
        }

        public String getSetmealSeqNo() {
            return setmealSeqNo;
        }

        public void setSetmealSeqNo(String setmealSeqNo) {
            this.setmealSeqNo = setmealSeqNo;
        }

        public String getProductSaleType() {
            return productSaleType;
        }

        public void setProductSaleType(String productSaleType) {
            this.productSaleType = productSaleType;
        }

        public String getRelationIngredients() {
            return relationIngredients;
        }

        public void setRelationIngredients(String relationIngredients) {
            this.relationIngredients = relationIngredients;
        }

        public String getCanTrace() {
            return canTrace;
        }

        public void setCanTrace(String canTrace) {
            this.canTrace = canTrace;
        }

        public int getUnDoNum() {
            return unDoNum;
        }

        public void setUnDoNum(int unDoNum) {
            this.unDoNum = unDoNum;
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

        public String getExtField3() {
            return extField3;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }

        public String getExtField4() {
            return extField4;
        }

        public void setExtField4(String extField4) {
            this.extField4 = extField4;
        }

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }

        public String getProductSetmealNum() {
            return productSetmealNum;
        }

        public void setProductSetmealNum(String productSetmealNum) {
            this.productSetmealNum = productSetmealNum;
        }

        public String getArtNo() {
            return artNo;
        }

        public void setArtNo(String artNo) {
            this.artNo = artNo;
        }
    }


    public static class SoCommunityGroupon {

        private String id;
        private String createUserid;
        private String createTime;
        private String updateUserid;
        private String updateTime;
        private String createUsername;
        private String updateUsername;
        private String companyId;
        private String isDeleted;
        private String hermesId;
        private String orderCode;
        private String parentOrderCode;
        private String captainId;
        private String captainName;
        private String pickupUserMobile;
        private String pickupUserName;
        private String groupCode;
        private String orderDistribution;
        private String deliveryConditions;
        private String activityEndTime;
        private String captainMobile;
        private String provinceCode;
        private String cityCode;
        private String regionCode;
        private String province;
        private String city;
        private String region;
        private String detailAddress;
        private String lat;
        private String lng;
        private String dailyClosingTimeStr;
        private String startDeliverGoodTime;
        private String endDeliverGoodTime;
        private String selfPositionName;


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

    public static class Orders {

        public static final int OPERATIONS_GONE = -1; // 隐藏操作按钮状态栏
        public static final int OPERATIONS_PAY = 0; // 立即支付
        public static final int OPERATIONS_CANCEL = 1; // 取消订单
        public static final int OPERATIONS_CONFIRM = 2; // 确认收货
        public static final int OPERATIONS_COMMENT = 3; // 评价
        public static final int OPERATIONS_ADDITIONAL_COMMENT = 4; // 追加评价//暂无
        public static final int OPERATIONS_AFTER_SALES_DETAIL = 5; // 退款详情
        public static final int OPERATIONS_DELIVERY_QUERY = 6; // 配送查询
        public static final int OPERATIONS_LOGISTICS = 7; // 查看物流
        public static final int OPERATIONS_APPLY_REFUND = 8; // 申请退款
        public static final int OPERATIONS_APPLY_AFTER_SALES = 9; // 申请售后
        public static final int OPERATIONS_APPLY_AFTER_CANCEL = 10; // 取消申请
        public static final int OPERATIONS_DELETE = 11; // 删除订单
        public static final int OPERATIONS_CONTRACT_SERVICE = 12; // 联系客服//暂无
        private String orderCode;
        private String parentOrderCode;
        private int isLeaf;
        private int orderStatus;
        private String orderStatusStr;//订单状态
        private long merchantId;
        private String merchantName;
        private String orderDeliveryMethodId;
        private String orderDeliveryMethod;
        private String orderDeliveryFee;
        private String orderRemarkUser;
        private String orderRemarkReply;
        private int orderGivePoints;
        private String invoiceId;
        private String invoiceType;
        private String invoiceTitleType;
        private String invoiceTitleContent;
        private String invoicePdfUrl;
        private String invoiceMode;
        private String invoiceUnitName;
        private String orderCanceOperateType;
        private String orderCanceOperateTypeContext;
        private String orderCancelReasonId;
        private String orderCancelReasonStr;
        private String orderCsCancelReason;
        private String orderCancelDateStr;
        public List<Items> items;

        private List<SoVerificationCodeBean> soVerificationCodeList;
        //private String packageList;
        private long storeId;
        private String serviceCode;
        private String serviceDateTime;
        private String serviceDate;
        private String serviceTimeStart;
        private String serviceTimeEnd;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String taxpayerIdentificationCode;
        private SoCommunityGroupon soCommunityGroupon;
        private String soGiveList;
        private String storeName;
        private float packagingFee;
        private int totalProductNum;
        private float totalProductAmount;
        private List<PackageList> packageList;
        private ProductOperateType productOperateType;
        private double paymentAmount;//实付金额
        private double needPaymentAmount;//待支付金额
        private int orderSource;
        private double orderAmount;
        private boolean isLookMore2;

        public boolean isLookMore2() {
            return isLookMore2;
        }

        public void setLookMore2(boolean lookMore2) {
            isLookMore2 = lookMore2;
        }

        public double getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }


        public double getNeedPaymentAmount() {
            return needPaymentAmount;
        }

        public void setNeedPaymentAmount(double needPaymentAmount) {
            this.needPaymentAmount = needPaymentAmount;
        }

        public double getPaymentAmount() {
            return paymentAmount;
        }

        public void setPaymentAmount(double paymentAmount) {
            this.paymentAmount = paymentAmount;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public ProductOperateType getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(ProductOperateType productOperateType) {
            this.productOperateType = productOperateType;
        }

        public String getTaxpayerIdentificationCode() {
            return taxpayerIdentificationCode;
        }

        public void setTaxpayerIdentificationCode(String taxpayerIdentificationCode) {
            this.taxpayerIdentificationCode = taxpayerIdentificationCode;
        }

        public float getTotalProductAmount() {
            return totalProductAmount;
        }

        public void setTotalProductAmount(float totalProductAmount) {
            this.totalProductAmount = totalProductAmount;
        }

        public List<PackageList> getPackageList() {
            return packageList;
        }

        public void setPackageList(List<PackageList> packageList) {
            this.packageList = packageList;
        }

        public float getPackagingFee() {
            return packagingFee;
        }

        public void setPackagingFee(float packagingFee) {
            this.packagingFee = packagingFee;
        }

        public boolean isOperationEnable(int operations) {
            Log.v("acc", "extField1==" + extField1);
            String extField1 = getExtField1();
            Log.v("acc", "extField1=222=" + extField1);
            if (extField1 == null) {
                return false;
            }

            String[] arr = extField1.split(",");

            switch (operations) {
                case OPERATIONS_PAY:
                    return Arrays.asList(arr).contains("10");
                case OPERATIONS_CANCEL:
                    return Arrays.asList(arr).contains("20");
                case OPERATIONS_APPLY_REFUND:
                    return Arrays.asList(arr).contains("30");
                case OPERATIONS_AFTER_SALES_DETAIL:
                    return Arrays.asList(arr).contains("40");
                case OPERATIONS_APPLY_AFTER_SALES:
                    return Arrays.asList(arr).contains("50");
                case OPERATIONS_DELIVERY_QUERY:
                    return Arrays.asList(arr).contains("60");
                case OPERATIONS_COMMENT:
                    return Arrays.asList(arr).contains("70");
                case OPERATIONS_DELETE:
                    return Arrays.asList(arr).contains("80");
                case OPERATIONS_CONFIRM:
                    return Arrays.asList(arr).contains("90");
                case OPERATIONS_LOGISTICS:
                    return Arrays.asList(arr).contains("100");
            }

            return false;
        }

        public int getTotalProductNum() {
            return totalProductNum;
        }

        public void setTotalProductNum(int totalProductNum) {
            this.totalProductNum = totalProductNum;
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

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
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

        public String getOrderRemarkUser() {
            return orderRemarkUser;
        }

        public void setOrderRemarkUser(String orderRemarkUser) {
            this.orderRemarkUser = orderRemarkUser;
        }

        public String getOrderRemarkReply() {
            return orderRemarkReply;
        }

        public void setOrderRemarkReply(String orderRemarkReply) {
            this.orderRemarkReply = orderRemarkReply;
        }

        public int getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setOrderGivePoints(int orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }

        public String getInvoiceId() {
            return invoiceId;
        }

        public void setInvoiceId(String invoiceId) {
            this.invoiceId = invoiceId;
        }

        public String getInvoiceType() {
            return invoiceType;
        }

        public void setInvoiceType(String invoiceType) {
            this.invoiceType = invoiceType;
        }

        public String getInvoiceTitleType() {
            return invoiceTitleType;
        }

        public void setInvoiceTitleType(String invoiceTitleType) {
            this.invoiceTitleType = invoiceTitleType;
        }

        public String getInvoiceTitleContent() {
            return invoiceTitleContent;
        }

        public void setInvoiceTitleContent(String invoiceTitleContent) {
            this.invoiceTitleContent = invoiceTitleContent;
        }

        public String getInvoicePdfUrl() {
            return invoicePdfUrl;
        }

        public void setInvoicePdfUrl(String invoicePdfUrl) {
            this.invoicePdfUrl = invoicePdfUrl;
        }

        public String getInvoiceMode() {
            return invoiceMode;
        }

        public void setInvoiceMode(String invoiceMode) {
            this.invoiceMode = invoiceMode;
        }

        public String getInvoiceUnitName() {
            return invoiceUnitName;
        }

        public void setInvoiceUnitName(String invoiceUnitName) {
            this.invoiceUnitName = invoiceUnitName;
        }

        public String getOrderCanceOperateType() {
            return orderCanceOperateType;
        }

        public void setOrderCanceOperateType(String orderCanceOperateType) {
            this.orderCanceOperateType = orderCanceOperateType;
        }

        public String getOrderCanceOperateTypeContext() {
            return orderCanceOperateTypeContext;
        }

        public void setOrderCanceOperateTypeContext(String orderCanceOperateTypeContext) {
            this.orderCanceOperateTypeContext = orderCanceOperateTypeContext;
        }

        public String getOrderCancelReasonId() {
            return orderCancelReasonId;
        }

        public void setOrderCancelReasonId(String orderCancelReasonId) {
            this.orderCancelReasonId = orderCancelReasonId;
        }

        public String getOrderCancelReasonStr() {
            return orderCancelReasonStr;
        }

        public void setOrderCancelReasonStr(String orderCancelReasonStr) {
            this.orderCancelReasonStr = orderCancelReasonStr;
        }

        public String getOrderCsCancelReason() {
            return orderCsCancelReason;
        }

        public void setOrderCsCancelReason(String orderCsCancelReason) {
            this.orderCsCancelReason = orderCsCancelReason;
        }

        public String getOrderCancelDateStr() {
            return orderCancelDateStr;
        }

        public void setOrderCancelDateStr(String orderCancelDateStr) {
            this.orderCancelDateStr = orderCancelDateStr;
        }

        public List<Items> getItems() {
            return items;
        }

        public void setItems(List<Items> items) {
            this.items = items;
        }

        public List<SoVerificationCodeBean> getSoVerificationCodeList() {
            return soVerificationCodeList;
        }

        public void setSoVerificationCodeList(List<SoVerificationCodeBean> soVerificationCodeList) {
            this.soVerificationCodeList = soVerificationCodeList;
        }

        /*public void setPackageList(String packageList) {
            this.packageList = packageList;
        }
        public String getPackageList() {
            return packageList;
        }*/

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public String getServiceCode() {
            return serviceCode;
        }

        public void setServiceCode(String serviceCode) {
            this.serviceCode = serviceCode;
        }

        public String getServiceDateTime() {
            return serviceDateTime;
        }

        public void setServiceDateTime(String serviceDateTime) {
            this.serviceDateTime = serviceDateTime;
        }

        public String getServiceDate() {
            return serviceDate;
        }

        public void setServiceDate(String serviceDate) {
            this.serviceDate = serviceDate;
        }

        public String getServiceTimeStart() {
            return serviceTimeStart;
        }

        public void setServiceTimeStart(String serviceTimeStart) {
            this.serviceTimeStart = serviceTimeStart;
        }

        public String getServiceTimeEnd() {
            return serviceTimeEnd;
        }

        public void setServiceTimeEnd(String serviceTimeEnd) {
            this.serviceTimeEnd = serviceTimeEnd;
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

        public String getExtField3() {
            return extField3;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }

        public String getExtField4() {
            return extField4;
        }

        public void setExtField4(String extField4) {
            this.extField4 = extField4;
        }

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }

        public SoCommunityGroupon getSoCommunityGroupon() {
            return soCommunityGroupon;
        }

        public void setSoCommunityGroupon(SoCommunityGroupon soCommunityGroupon) {
            this.soCommunityGroupon = soCommunityGroupon;
        }

        public String getSoGiveList() {
            return soGiveList;
        }

        public void setSoGiveList(String soGiveList) {
            this.soGiveList = soGiveList;
        }

    }

    public static class Operations {

//        private boolean canPay;
//        private boolean canPayBooking;
//        private boolean canReview;
//        private boolean canPayRemaining;
//        private boolean canRecart;
//        private boolean canShowInvoice;
//        private boolean test;
//        private boolean canAfterSale;
//        private boolean canConfirmReceive;
//        private boolean canBatchAfterSafe;
//        private boolean canDelete;
//        private boolean canQueryShipping;
//        private boolean canReorderInvoice;
//        private boolean canCancel;
//        private boolean canRequireInvoice;

//        public boolean getCanPay() {
//            return canPay;
//        }
//
//        public void setCanPay(boolean canPay) {
//            this.canPay = canPay;
//        }
//
//        public boolean getCanPayBooking() {
//            return canPayBooking;
//        }
//
//        public void setCanPayBooking(boolean canPayBooking) {
//            this.canPayBooking = canPayBooking;
//        }
//
//        public boolean getCanReview() {
//            return canReview;
//        }
//
//        public void setCanReview(boolean canReview) {
//            this.canReview = canReview;
//        }
//
//        public boolean getCanPayRemaining() {
//            return canPayRemaining;
//        }
//
//        public void setCanPayRemaining(boolean canPayRemaining) {
//            this.canPayRemaining = canPayRemaining;
//        }
//
//        public boolean getCanRecart() {
//            return canRecart;
//        }
//
//        public void setCanRecart(boolean canRecart) {
//            this.canRecart = canRecart;
//        }
//
//        public boolean getCanShowInvoice() {
//            return canShowInvoice;
//        }
//
//        public void setCanShowInvoice(boolean canShowInvoice) {
//            this.canShowInvoice = canShowInvoice;
//        }
//
//        public boolean getTest() {
//            return test;
//        }
//
//        public void setTest(boolean test) {
//            this.test = test;
//        }
//
//        public boolean getCanAfterSale() {
//            return canAfterSale;
//        }
//
//        public void setCanAfterSale(boolean canAfterSale) {
//            this.canAfterSale = canAfterSale;
//        }
//
//        public boolean getCanConfirmReceive() {
//            return canConfirmReceive;
//        }
//
//        public void setCanConfirmReceive(boolean canConfirmReceive) {
//            this.canConfirmReceive = canConfirmReceive;
//        }
//
//        public boolean getCanBatchAfterSafe() {
//            return canBatchAfterSafe;
//        }
//
//        public void setCanBatchAfterSafe(boolean canBatchAfterSafe) {
//            this.canBatchAfterSafe = canBatchAfterSafe;
//        }
//
//        public boolean getCanDelete() {
//            return canDelete;
//        }
//
//        public void setCanDelete(boolean canDelete) {
//            this.canDelete = canDelete;
//        }
//
//        public boolean getCanQueryShipping() {
//            return canQueryShipping;
//        }
//
//        public void setCanQueryShipping(boolean canQueryShipping) {
//            this.canQueryShipping = canQueryShipping;
//        }
//
//        public boolean getCanReorderInvoice() {
//            return canReorderInvoice;
//        }
//
//        public void setCanReorderInvoice(boolean canReorderInvoice) {
//            this.canReorderInvoice = canReorderInvoice;
//        }
//
//        public boolean getCanCancel() {
//            return canCancel;
//        }
//
//        public void setCanCancel(boolean canCancel) {
//            this.canCancel = canCancel;
//        }
//
//        public boolean getCanRequireInvoice() {
//            return canRequireInvoice;
//        }
//
//        public void setCanRequireInvoice(boolean canRequireInvoice) {
//            this.canRequireInvoice = canRequireInvoice;
//        }

    }

    public static class Switches {

        private boolean showAddress;
        private boolean showDelivery;

        public boolean getShowAddress() {
            return showAddress;
        }

        public void setShowAddress(boolean showAddress) {
            this.showAddress = showAddress;
        }

        public boolean getShowDelivery() {
            return showDelivery;
        }

        public void setShowDelivery(boolean showDelivery) {
            this.showDelivery = showDelivery;
        }

    }

    public static class OrderShareAmount {

        private long id;
        private String soItemId;
        private String orderCode;
        private double amount;
        private double amountSharePromotion;
        private double amountShareCoupon;
        private int orderReferralAmount;
        private int pmUsedPoints;
        private int pmUsedMoney;
        private int pmPaidByAccount;
        private int pmGiftCardAmount;
        private double amountShareDeliveryFee;
        private String amountSharePackaging;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String giftCard;
        private String coupon;
        private String generalCard;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getSoItemId() {
            return soItemId;
        }

        public void setSoItemId(String soItemId) {
            this.soItemId = soItemId;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public double getAmountSharePromotion() {
            return amountSharePromotion;
        }

        public void setAmountSharePromotion(double amountSharePromotion) {
            this.amountSharePromotion = amountSharePromotion;
        }

        public double getAmountShareCoupon() {
            return amountShareCoupon;
        }

        public void setAmountShareCoupon(double amountShareCoupon) {
            this.amountShareCoupon = amountShareCoupon;
        }

        public int getOrderReferralAmount() {
            return orderReferralAmount;
        }

        public void setOrderReferralAmount(int orderReferralAmount) {
            this.orderReferralAmount = orderReferralAmount;
        }

        public int getPmUsedPoints() {
            return pmUsedPoints;
        }

        public void setPmUsedPoints(int pmUsedPoints) {
            this.pmUsedPoints = pmUsedPoints;
        }

        public int getPmUsedMoney() {
            return pmUsedMoney;
        }

        public void setPmUsedMoney(int pmUsedMoney) {
            this.pmUsedMoney = pmUsedMoney;
        }

        public int getPmPaidByAccount() {
            return pmPaidByAccount;
        }

        public void setPmPaidByAccount(int pmPaidByAccount) {
            this.pmPaidByAccount = pmPaidByAccount;
        }

        public int getPmGiftCardAmount() {
            return pmGiftCardAmount;
        }

        public void setPmGiftCardAmount(int pmGiftCardAmount) {
            this.pmGiftCardAmount = pmGiftCardAmount;
        }

        public double getAmountShareDeliveryFee() {
            return amountShareDeliveryFee;
        }

        public void setAmountShareDeliveryFee(double amountShareDeliveryFee) {
            this.amountShareDeliveryFee = amountShareDeliveryFee;
        }

        public String getAmountSharePackaging() {
            return amountSharePackaging;
        }

        public void setAmountSharePackaging(String amountSharePackaging) {
            this.amountSharePackaging = amountSharePackaging;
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

        public String getExtField3() {
            return extField3;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }

        public String getExtField4() {
            return extField4;
        }

        public void setExtField4(String extField4) {
            this.extField4 = extField4;
        }

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }

        public String getGiftCard() {
            return giftCard;
        }

        public void setGiftCard(String giftCard) {
            this.giftCard = giftCard;
        }

        public String getCoupon() {
            return coupon;
        }

        public void setCoupon(String coupon) {
            this.coupon = coupon;
        }

        public String getGeneralCard() {
            return generalCard;
        }

        public void setGeneralCard(String generalCard) {
            this.generalCard = generalCard;
        }

    }

    public static class supportedReturnType {

        private int type;
        private String name;
        private String reason;
        private String isItemReason;
        private long id;
        private int productItemNum;
        private String productItemAmount;
        private int returnedReturnProductItemNum;
        private int returnedApplyReturnAmount;
        private String availableReturnProductItemNum;
        private String availableReturnProductAmount;
        private String productGrossWeight;
        private int returnedGrossWeight;
        private String availableReturnGrossWeight;
        private String packagingFee;



        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getIsItemReason() {
            return isItemReason;
        }

        public void setIsItemReason(String isItemReason) {
            this.isItemReason = isItemReason;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public int getProductItemNum() {
            return productItemNum;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }

        public String getProductItemAmount() {
            return productItemAmount;
        }

        public void setProductItemAmount(String productItemAmount) {
            this.productItemAmount = productItemAmount;
        }

        public int getReturnedReturnProductItemNum() {
            return returnedReturnProductItemNum;
        }

        public void setReturnedReturnProductItemNum(int returnedReturnProductItemNum) {
            this.returnedReturnProductItemNum = returnedReturnProductItemNum;
        }

        public int getReturnedApplyReturnAmount() {
            return returnedApplyReturnAmount;
        }

        public void setReturnedApplyReturnAmount(int returnedApplyReturnAmount) {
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

        public String getProductGrossWeight() {
            return productGrossWeight;
        }

        public void setProductGrossWeight(String productGrossWeight) {
            this.productGrossWeight = productGrossWeight;
        }

        public int getReturnedGrossWeight() {
            return returnedGrossWeight;
        }

        public void setReturnedGrossWeight(int returnedGrossWeight) {
            this.returnedGrossWeight = returnedGrossWeight;
        }

        public String getAvailableReturnGrossWeight() {
            return availableReturnGrossWeight;
        }

        public void setAvailableReturnGrossWeight(String availableReturnGrossWeight) {
            this.availableReturnGrossWeight = availableReturnGrossWeight;
        }

        public String getPackagingFee() {
            return packagingFee;
        }

        public void setPackagingFee(String packagingFee) {
            this.packagingFee = packagingFee;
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
        private int jdStoreFlag;

        private int storeNewType;

        public void setStoreNewType(int storeNewType) {
            this.storeNewType = storeNewType;
        }

        public int getStoreNewType() {
            return storeNewType;
        }

        public int getJdStoreFlag() {
            return jdStoreFlag;
        }

        public void setJdStoreFlag(int jdStoreFlag) {
            this.jdStoreFlag = jdStoreFlag;
        }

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


        private int countDownType;
        private String countDownTypeStr;
        private String countDownEndTimeStr;
        private int countDownSeconds;
        private String orderCode;
        private String parentOrderCode;
        private String outOrderCode;
        private int isLeaf;
        private long userId;
        private String userName;
        private String sysSource;
        private String merchantName;
        private int orderDeliveryMethodId;
        private int orderSource;
        private int orderType;
        private String orderSourceCode;
        private int orderStatus;
        private String orderStatusStr;
        private String goodReceiverName;
        private String goodReceiverMobile;
        private String goodReceiverCity;
        private String goodReceiverProvince;
        private String goodReceiverArea;
        private String goodReceiverProvinceCode;
        private String goodReceiverCityCode;
        private String goodReceiverAreaCode;
        private String goodReceiverAddress;
        private String fullGoodReceiverAddress;
        private List<Orders> orders;
        private int orderPaymentType;
        private String orderPaymentTypeStr;
        private int orderPaymentStatus;
        private double productAmount;
        private double orderAmount;
        private double needPaymentAmount;
        private double orderDeliveryFee;
        private int taxAmount;
        private float orderPromotionDiscount;
        private String secondPaymentFlows;
        private String thirdPaymentFlows;
        private float orderPaidByCoupon;
        private double firstPaymentAmount;
        private int thirdPaymentAmount;
        private double remainPaymentAmount;
        private double currentPaymentAmount;
        private double paymentAmount;//实付金额
        private double returnAmount;//退款金额
        private int orderGivePoints;
        private int itemsTotalCount;
        private String orderCreateTime;
        private String orderCreateTimeStr;
        private String orderPaymentTimeStr;
        private String shipTimeStr;
        private String receiveTimeStr;
        private String orderCompleteDateStr;
        private String orderCanceOperateType;
        private String orderCanceOperateTypeContext;
        private String orderCancelReasonId;
        private String orderCancelReasonStr;
        private String orderCsCancelReason;
        private String orderCancelDateStr;
//        private Operations operations;
        public OrderListEntity.OperationsDTO operations;
        public OrderListEntity.HeaderVODTO headerVO;

        private Switches switches;
        private String presell;
        private int orderReferralAmount;
        private int pmUsedPoints;
        private OrderShareAmount orderShareAmount;
        private String rebates;
        private String promotions;
        private ProductOperateType productOperateType;
        private String mealType;
        private String equipCode;
        private String tableNo;
        private String tableName;
        private String mealsNum;
        private String seqNo;
        private String change;
        private long storeId;
        private String storeName;
        private String cashier;
        private boolean completedReturn;
        private String serviceCode;
        private String serviceDateTime;
        private String serviceDate;
        private String serviceTimeStart;
        private String expectArrivalStartTime;
        private String expectArrivalEndTime;
        private String expectArrivalTimeStr;


        private String deductType;
        private double deductAmount;
        private String paymentChannelStr;
        private float paymentChannelAmount;
        private String serviceTimeEnd;
        private String extField1;
        private String extField2;
        private String extField3;
        private String extField4;
        private String extField5;
        private String extField7;
        private String extField8;
        private String salesmanName;
        private String salesmanId;
        private String mobile;
        private String nickname;
        private String createUserid;
        private String createUsername;
        private String couponAmount;
        private String couponNum;
        private List<String> telPhones;
        private String csTekGroupId;
        //电子购物卡
        private int isCardPay;
        //返利券
        private int isFlqPay;
        //积分
        private int isPointPay;
        //通用卡
        private int isTykPay;
        //现金券
        private int isNewCouponPay;
        //建行券
        private int isCcbPay;
        //九龙金卡
        private int isKowloonPay;
        //是否支付内部资产抵扣运费
        private int isDeductPackingFee;
        private String orderReceiveDateStr;
        private String payNo;
        private String orderRemarkUser;
        private String paymentChannel;
        private int hiddenLogisticFlag;

        public int getHiddenLogisticFlag() {
            return hiddenLogisticFlag;
        }

        public void setHiddenLogisticFlag(int hiddenLogisticFlag) {
            this.hiddenLogisticFlag = hiddenLogisticFlag;
        }

        public String getPaymentChannel() {
            return paymentChannel;
        }

        public void setPaymentChannel(String paymentChannel) {
            this.paymentChannel = paymentChannel;
        }

        public String getOrderRemarkUser() {
            return orderRemarkUser;
        }

        public void setOrderRemarkUser(String orderRemarkUser) {
            this.orderRemarkUser = orderRemarkUser;
        }

        public String getPayNo() {
            return payNo;
        }

        public void setPayNo(String payNo) {
            this.payNo = payNo;
        }

        public String getOrderReceiveDateStr() {
            return orderReceiveDateStr;
        }

        public void setOrderReceiveDateStr(String orderReceiveDateStr) {
            this.orderReceiveDateStr = orderReceiveDateStr;
        }

        private double availableReturnProductAmount;

        public double getAvailableReturnProductAmount() {
            return availableReturnProductAmount;
        }

        public void setAvailableReturnProductAmount(double availableReturnProductAmount) {
            this.availableReturnProductAmount = availableReturnProductAmount;
        }

        public int getIsDeductPackingFee() {
            return isDeductPackingFee;
        }

        public void setIsDeductPackingFee(int isDeductPackingFee) {
            this.isDeductPackingFee = isDeductPackingFee;
        }

        public int getIsKowloonPay() {
            return isKowloonPay;
        }

        public void setIsKowloonPay(int isKowloonPay) {
            this.isKowloonPay = isKowloonPay;
        }

        public int getIsCcbPay() {
            return isCcbPay;
        }

        public void setIsCcbPay(int isCcbPay) {
            this.isCcbPay = isCcbPay;
        }

        public int getIsNewCouponPay() {
            return isNewCouponPay;
        }

        public void setIsNewCouponPay(int isNewCouponPay) {
            this.isNewCouponPay = isNewCouponPay;
        }

        private int inStoreFlag;//为0就是普通模式，为1是进店模式

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public double getReturnAmount() {
            return returnAmount;
        }

        public void setReturnAmount(double returnAmount) {
            this.returnAmount = returnAmount;
        }

        public int getOrderDeliveryMethodId() {
            return orderDeliveryMethodId;
        }

        public void setOrderDeliveryMethodId(int orderDeliveryMethodId) {
            this.orderDeliveryMethodId = orderDeliveryMethodId;
        }

        public int getIsCardPay() {
            return isCardPay;
        }

        public void setIsCardPay(int isCardPay) {
            this.isCardPay = isCardPay;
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

        public boolean isCompletedReturn() {
            return completedReturn;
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

        public int getCountDownType() {
            return countDownType;
        }

        public void setCountDownType(int countDownType) {
            this.countDownType = countDownType;
        }

        public String getCountDownTypeStr() {
            return countDownTypeStr;
        }

        public void setCountDownTypeStr(String countDownTypeStr) {
            this.countDownTypeStr = countDownTypeStr;
        }

        public String getCountDownEndTimeStr() {
            return countDownEndTimeStr;
        }

        public void setCountDownEndTimeStr(String countDownEndTimeStr) {
            this.countDownEndTimeStr = countDownEndTimeStr;
        }

        public int getCountDownSeconds() {
            return countDownSeconds;
        }

        public void setCountDownSeconds(int countDownSeconds) {
            this.countDownSeconds = countDownSeconds;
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

        public String getOutOrderCode() {
            return outOrderCode;
        }

        public void setOutOrderCode(String outOrderCode) {
            this.outOrderCode = outOrderCode;
        }

        public int getIsLeaf() {
            return isLeaf;
        }

        public void setIsLeaf(int isLeaf) {
            this.isLeaf = isLeaf;
        }

        public long getUserId() {
            return userId;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getSysSource() {
            return sysSource;
        }

        public void setSysSource(String sysSource) {
            this.sysSource = sysSource;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public int getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(int orderSource) {
            this.orderSource = orderSource;
        }

        public int getOrderType() {
            return orderType;
        }

        public void setOrderType(int orderType) {
            this.orderType = orderType;
        }

        public String getOrderSourceCode() {
            return orderSourceCode;
        }

        public void setOrderSourceCode(String orderSourceCode) {
            this.orderSourceCode = orderSourceCode;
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

        public String getGoodReceiverCity() {
            return goodReceiverCity;
        }

        public void setGoodReceiverCity(String goodReceiverCity) {
            this.goodReceiverCity = goodReceiverCity;
        }

        public String getGoodReceiverProvince() {
            return goodReceiverProvince;
        }

        public void setGoodReceiverProvince(String goodReceiverProvince) {
            this.goodReceiverProvince = goodReceiverProvince;
        }

        public String getGoodReceiverArea() {
            return goodReceiverArea;
        }

        public void setGoodReceiverArea(String goodReceiverArea) {
            this.goodReceiverArea = goodReceiverArea;
        }

        public String getGoodReceiverProvinceCode() {
            return goodReceiverProvinceCode;
        }

        public void setGoodReceiverProvinceCode(String goodReceiverProvinceCode) {
            this.goodReceiverProvinceCode = goodReceiverProvinceCode;
        }

        public String getGoodReceiverCityCode() {
            return goodReceiverCityCode;
        }

        public void setGoodReceiverCityCode(String goodReceiverCityCode) {
            this.goodReceiverCityCode = goodReceiverCityCode;
        }

        public String getGoodReceiverAreaCode() {
            return goodReceiverAreaCode;
        }

        public void setGoodReceiverAreaCode(String goodReceiverAreaCode) {
            this.goodReceiverAreaCode = goodReceiverAreaCode;
        }

        public String getGoodReceiverAddress() {
            return goodReceiverAddress;
        }

        public void setGoodReceiverAddress(String goodReceiverAddress) {
            this.goodReceiverAddress = goodReceiverAddress;
        }

        public String getFullGoodReceiverAddress() {
            return fullGoodReceiverAddress;
        }

        public void setFullGoodReceiverAddress(String fullGoodReceiverAddress) {
            this.fullGoodReceiverAddress = fullGoodReceiverAddress;
        }

        public List<Orders> getOrders() {
            return orders;
        }

        public void setOrders(List<Orders> orders) {
            this.orders = orders;
        }

        public int getOrderPaymentType() {
            return orderPaymentType;
        }

        public void setOrderPaymentType(int orderPaymentType) {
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

        public double getNeedPaymentAmount() {
            return needPaymentAmount;
        }

        public void setNeedPaymentAmount(double needPaymentAmount) {
            this.needPaymentAmount = needPaymentAmount;
        }

        public double getOrderDeliveryFee() {
            return orderDeliveryFee;
        }

        public void setOrderDeliveryFee(double orderDeliveryFee) {
            this.orderDeliveryFee = orderDeliveryFee;
        }

        public int getTaxAmount() {
            return taxAmount;
        }

        public void setTaxAmount(int taxAmount) {
            this.taxAmount = taxAmount;
        }

        public float getOrderPromotionDiscount() {
            return orderPromotionDiscount;
        }

        public void setOrderPromotionDiscount(float orderPromotionDiscount) {
            this.orderPromotionDiscount = orderPromotionDiscount;
        }

        public String getSecondPaymentFlows() {
            return secondPaymentFlows;
        }

        public void setSecondPaymentFlows(String secondPaymentFlows) {
            this.secondPaymentFlows = secondPaymentFlows;
        }

        public String getThirdPaymentFlows() {
            return thirdPaymentFlows;
        }

        public void setThirdPaymentFlows(String thirdPaymentFlows) {
            this.thirdPaymentFlows = thirdPaymentFlows;
        }

        public float getOrderPaidByCoupon() {
            return orderPaidByCoupon;
        }

        public void setOrderPaidByCoupon(float orderPaidByCoupon) {
            this.orderPaidByCoupon = orderPaidByCoupon;
        }

        public double getFirstPaymentAmount() {
            return firstPaymentAmount;
        }

        public void setFirstPaymentAmount(double firstPaymentAmount) {
            this.firstPaymentAmount = firstPaymentAmount;
        }

        public int getThirdPaymentAmount() {
            return thirdPaymentAmount;
        }

        public void setThirdPaymentAmount(int thirdPaymentAmount) {
            this.thirdPaymentAmount = thirdPaymentAmount;
        }

        public double getRemainPaymentAmount() {
            return remainPaymentAmount;
        }

        public void setRemainPaymentAmount(double remainPaymentAmount) {
            this.remainPaymentAmount = remainPaymentAmount;
        }

        public double getCurrentPaymentAmount() {
            return currentPaymentAmount;
        }

        public void setCurrentPaymentAmount(double currentPaymentAmount) {
            this.currentPaymentAmount = currentPaymentAmount;
        }

        public double getPaymentAmount() {
            return paymentAmount;
        }

        public void setPaymentAmount(double paymentAmount) {
            this.paymentAmount = paymentAmount;
        }

        public int getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setOrderGivePoints(int orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }

        public int getItemsTotalCount() {
            return itemsTotalCount;
        }

        public void setItemsTotalCount(int itemsTotalCount) {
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

        public String getOrderPaymentTimeStr() {
            return orderPaymentTimeStr;
        }

        public void setOrderPaymentTimeStr(String orderPaymentTimeStr) {
            this.orderPaymentTimeStr = orderPaymentTimeStr;
        }

        public String getShipTimeStr() {
            return shipTimeStr;
        }

        public void setShipTimeStr(String shipTimeStr) {
            this.shipTimeStr = shipTimeStr;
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

        public String getOrderCanceOperateType() {
            return orderCanceOperateType;
        }

        public void setOrderCanceOperateType(String orderCanceOperateType) {
            this.orderCanceOperateType = orderCanceOperateType;
        }

        public String getOrderCanceOperateTypeContext() {
            return orderCanceOperateTypeContext;
        }

        public void setOrderCanceOperateTypeContext(String orderCanceOperateTypeContext) {
            this.orderCanceOperateTypeContext = orderCanceOperateTypeContext;
        }

        public String getOrderCancelReasonId() {
            return orderCancelReasonId;
        }

        public void setOrderCancelReasonId(String orderCancelReasonId) {
            this.orderCancelReasonId = orderCancelReasonId;
        }

        public String getOrderCancelReasonStr() {
            return orderCancelReasonStr;
        }

        public void setOrderCancelReasonStr(String orderCancelReasonStr) {
            this.orderCancelReasonStr = orderCancelReasonStr;
        }

        public String getOrderCsCancelReason() {
            return orderCsCancelReason;
        }

        public void setOrderCsCancelReason(String orderCsCancelReason) {
            this.orderCsCancelReason = orderCsCancelReason;
        }

        public String getOrderCancelDateStr() {
            return orderCancelDateStr;
        }

        public void setOrderCancelDateStr(String orderCancelDateStr) {
            this.orderCancelDateStr = orderCancelDateStr;
        }

//        public Operations getOperations() {
//            return operations;
//        }
//
//        public void setOperations(Operations operations) {
//            this.operations = operations;
//        }

        public Switches getSwitches() {
            return switches;
        }

        public void setSwitches(Switches switches) {
            this.switches = switches;
        }

        public String getPresell() {
            return presell;
        }

        public void setPresell(String presell) {
            this.presell = presell;
        }

        public int getOrderReferralAmount() {
            return orderReferralAmount;
        }

        public void setOrderReferralAmount(int orderReferralAmount) {
            this.orderReferralAmount = orderReferralAmount;
        }

        public int getPmUsedPoints() {
            return pmUsedPoints;
        }

        public void setPmUsedPoints(int pmUsedPoints) {
            this.pmUsedPoints = pmUsedPoints;
        }

        public OrderShareAmount getOrderShareAmount() {
            return orderShareAmount;
        }

        public void setOrderShareAmount(OrderShareAmount orderShareAmount) {
            this.orderShareAmount = orderShareAmount;
        }

        public String getRebates() {
            return rebates;
        }

        public void setRebates(String rebates) {
            this.rebates = rebates;
        }

        public String getPromotions() {
            return promotions;
        }

        public void setPromotions(String promotions) {
            this.promotions = promotions;
        }

        public ProductOperateType getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(ProductOperateType productOperateType) {
            this.productOperateType = productOperateType;
        }

        public String getMealType() {
            return mealType;
        }

        public void setMealType(String mealType) {
            this.mealType = mealType;
        }

        public String getEquipCode() {
            return equipCode;
        }

        public void setEquipCode(String equipCode) {
            this.equipCode = equipCode;
        }

        public String getTableNo() {
            return tableNo;
        }

        public void setTableNo(String tableNo) {
            this.tableNo = tableNo;
        }

        public String getTableName() {
            return tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public String getMealsNum() {
            return mealsNum;
        }

        public void setMealsNum(String mealsNum) {
            this.mealsNum = mealsNum;
        }

        public String getSeqNo() {
            return seqNo;
        }

        public void setSeqNo(String seqNo) {
            this.seqNo = seqNo;
        }

        public String getChange() {
            return change;
        }

        public void setChange(String change) {
            this.change = change;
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

        public String getCashier() {
            return cashier;
        }

        public void setCashier(String cashier) {
            this.cashier = cashier;
        }

        public boolean getCompletedReturn() {
            return completedReturn;
        }

        public void setCompletedReturn(boolean completedReturn) {
            this.completedReturn = completedReturn;
        }

        public String getServiceCode() {
            return serviceCode;
        }

        public void setServiceCode(String serviceCode) {
            this.serviceCode = serviceCode;
        }

        public String getServiceDateTime() {
            return serviceDateTime;
        }

        public void setServiceDateTime(String serviceDateTime) {
            this.serviceDateTime = serviceDateTime;
        }

        public String getServiceDate() {
            return serviceDate;
        }

        public void setServiceDate(String serviceDate) {
            this.serviceDate = serviceDate;
        }

        public String getServiceTimeStart() {
            return serviceTimeStart;
        }

        public void setServiceTimeStart(String serviceTimeStart) {
            this.serviceTimeStart = serviceTimeStart;
        }

        public String getExpectArrivalStartTime() {
            return expectArrivalStartTime;
        }

        public void setExpectArrivalStartTime(String expectArrivalStartTime) {
            this.expectArrivalStartTime = expectArrivalStartTime;
        }

        public String getExpectArrivalTimeStr() {
            return expectArrivalTimeStr;
        }

        public void setExpectArrivalTimeStr(String expectArrivalTimeStr) {
            this.expectArrivalTimeStr = expectArrivalTimeStr;
        }

        public String getExpectArrivalEndTime() {
            return expectArrivalEndTime;
        }

        public void setExpectArrivalEndTime(String expectArrivalEndTime) {
            this.expectArrivalEndTime = expectArrivalEndTime;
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

        public String getPaymentChannelStr() {
            return paymentChannelStr;
        }

        public void setPaymentChannelStr(String paymentChannelStr) {
            this.paymentChannelStr = paymentChannelStr;
        }

        public float getPaymentChannelAmount() {
            return paymentChannelAmount;
        }

        public void setPaymentChannelAmount(float paymentChannelAmount) {
            this.paymentChannelAmount = paymentChannelAmount;
        }

        public String getServiceTimeEnd() {
            return serviceTimeEnd;
        }

        public void setServiceTimeEnd(String serviceTimeEnd) {
            this.serviceTimeEnd = serviceTimeEnd;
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

        public String getExtField3() {
            return extField3;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }

        public String getExtField4() {
            return extField4;
        }

        public void setExtField4(String extField4) {
            this.extField4 = extField4;
        }

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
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

        public String getSalesmanName() {
            return salesmanName;
        }

        public void setSalesmanName(String salesmanName) {
            this.salesmanName = salesmanName;
        }

        public String getSalesmanId() {
            return salesmanId;
        }

        public void setSalesmanId(String salesmanId) {
            this.salesmanId = salesmanId;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public String getCouponAmount() {
            return couponAmount;
        }

        public void setCouponAmount(String couponAmount) {
            this.couponAmount = couponAmount;
        }

        public String getCouponNum() {
            return couponNum;
        }

        public void setCouponNum(String couponNum) {
            this.couponNum = couponNum;
        }

    }
}
