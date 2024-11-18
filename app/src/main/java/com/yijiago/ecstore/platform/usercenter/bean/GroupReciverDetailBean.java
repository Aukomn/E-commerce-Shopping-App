package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

/**
 * 收货管理订单详情
 */
public class GroupReciverDetailBean {
    /**
     * code : 0
     * message : 成功
     * data : {"id":2107150000010464,"createUserid":null,"createTime":"2021-07-15 14:12:56","updateUserid":null,"updateTime":null,"createUsername":"13956578428","updateUsername":null,"companyId":2100001,"isDeleted":0,"extField1":null,"extField2":null,"extField3":null,"extField4":"5","extField5":"0.074km","packageCode":"P2107151412541150000","parentPackageCode":null,"isLeaf":2,"userId":null,"orderCode":null,"parentOrderCode":null,"merchantId":2107090000014972,"storeId":2107090000015984,"packageType":null,"deliveryMode":1,"deliveryCompanyId":"LSYJ","deliveryCompanyName":"自有城配","deliveryExpressNbr":"LSYJ0001","orderDeliveryMethodId":"10","goodReceiverAddress":"商务中心2号楼","goodReceiverPostcode":null,"goodReceiverName":"殷安琪","goodReceiverMobile":"18172919686","goodReceiverCountry":null,"goodReceiverProvince":"江西省","goodReceiverCity":"九江市","goodReceiverArea":"浔阳区","identityCardNumber":null,"orderLogisticsTime":"2021-07-15 14:12:56","orderCreateTime":null,"remark":null,"isAvailable":1,"versionNo":null,"createUserip":null,"createUsermac":null,"updateUserip":null,"updateUsermac":null,"clientVersionno":null,"packageStatus":3030,"deliverId":null,"deliverName":null,"deliverMobile":null,"thirdCode":null,"thirdDesc":null,"doCode":"O2107151400011120000","source":null,"weight":null,"volume":null,"deliveryTime":"2021-07-15 14:13:43","goodReceiverCountryCode":null,"goodReceiverProvinceCode":"360000","goodReceiverCityCode":"360400","goodReceiverAreaCode":"360403","outTotalAmount":19.8,"merchantName":"LIVE自提团商家","warehouseId":2107090000016870,"warehouseName":"联盛团中心仓","storeName":"LIVE自提团店铺","doStatus":null,"hasDeliveryInfo":false,"itemList":[{"id":2107150000010465,"createUserid":null,"createTime":"2021-07-15 14:12:56","updateUserid":null,"updateTime":null,"createUsername":"13956578428","updateUsername":null,"companyId":2100001,"isDeleted":0,"extField1":null,"extField2":"[]","extField3":null,"extField4":null,"extField5":null,"packageCode":"P2107151412541150000","orderCode":null,"parentOrderCode":null,"doCode":"O2107151400011120000","userId":null,"merchantId":2107090000014972,"productId":null,"mpId":2107090000016479,"warehouseId":2107090000016870,"productItemAmount":29.7,"productPriceSale":9.9,"productItemNum":3,"productItemOutNum":2,"productCname":"自提团测试商品1","productEname":null,"productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png","productVersionNo":null,"productSaleType":null,"buyType":null,"amountShareCoupon":null,"amountSharePromotion":null,"productGrossWeight":null,"code":"2107090000016478","unit":"份","placeOfOrigin":null,"extInfo":"{\"mainActivityId\":0}","isAvailable":1,"versionNo":null,"createUserip":null,"createUsermac":null,"updateUserip":null,"updateUsermac":null,"clientVersionno":null,"soItemId":null,"thirdMerchantProductCode":null,"brandName":null,"brandId":null,"barCode":null,"artNo":null,"standard":null,"lineNo":1,"warehouseName":"联盛团中心仓","seriesProductCode":"2107090000016478","orderSource":null,"pickupDistribution":null,"packageStatus":null,"standardStr":null,"productItemOutAmount":19.8}],"outOrderCode":null,"pickupAddressId":2106300000018572,"pickupAddressName":"联盛易佳","outTotalNum":2,"receiveUsername":null,"goodReceiverAddressAll":"江西省九江市浔阳区商务中心2号楼","orderCodeStr":null,"pictureUrls":null,"pictureUrlList":null,"packageStatusStr":"已派件","orderDeliveryMethodIdStr":"快递物流","doStatusStr":"","deliveryModeName":"快递物流","receiveStatusStr":"已收货"}
     * success : true
     */

    private String code;
    private String message;
    private DataBean data;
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

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataBean {
        /**
         * id : 2107150000010464
         * createUserid : null
         * createTime : 2021-07-15 14:12:56
         * updateUserid : null
         * updateTime : null
         * createUsername : 13956578428
         * updateUsername : null
         * companyId : 2100001
         * isDeleted : 0
         * extField1 : null
         * extField2 : null
         * extField3 : null
         * extField4 : 5
         * extField5 : 0.074km
         * packageCode : P2107151412541150000
         * parentPackageCode : null
         * isLeaf : 2
         * userId : null
         * orderCode : null
         * parentOrderCode : null
         * merchantId : 2107090000014972
         * storeId : 2107090000015984
         * packageType : null
         * deliveryMode : 1
         * deliveryCompanyId : LSYJ
         * deliveryCompanyName : 自有城配
         * deliveryExpressNbr : LSYJ0001
         * orderDeliveryMethodId : 10
         * goodReceiverAddress : 商务中心2号楼
         * goodReceiverPostcode : null
         * goodReceiverName : 殷安琪
         * goodReceiverMobile : 18172919686
         * goodReceiverCountry : null
         * goodReceiverProvince : 江西省
         * goodReceiverCity : 九江市
         * goodReceiverArea : 浔阳区
         * identityCardNumber : null
         * orderLogisticsTime : 2021-07-15 14:12:56
         * orderCreateTime : null
         * remark : null
         * isAvailable : 1
         * versionNo : null
         * createUserip : null
         * createUsermac : null
         * updateUserip : null
         * updateUsermac : null
         * clientVersionno : null
         * packageStatus : 3030
         * deliverId : null
         * deliverName : null
         * deliverMobile : null
         * thirdCode : null
         * thirdDesc : null
         * doCode : O2107151400011120000
         * source : null
         * weight : null
         * volume : null
         * deliveryTime : 2021-07-15 14:13:43
         * goodReceiverCountryCode : null
         * goodReceiverProvinceCode : 360000
         * goodReceiverCityCode : 360400
         * goodReceiverAreaCode : 360403
         * outTotalAmount : 19.8
         * merchantName : LIVE自提团商家
         * warehouseId : 2107090000016870
         * warehouseName : 联盛团中心仓
         * storeName : LIVE自提团店铺
         * doStatus : null
         * hasDeliveryInfo : false
         * itemList : [{"id":2107150000010465,"createUserid":null,"createTime":"2021-07-15 14:12:56","updateUserid":null,"updateTime":null,"createUsername":"13956578428","updateUsername":null,"companyId":2100001,"isDeleted":0,"extField1":null,"extField2":"[]","extField3":null,"extField4":null,"extField5":null,"packageCode":"P2107151412541150000","orderCode":null,"parentOrderCode":null,"doCode":"O2107151400011120000","userId":null,"merchantId":2107090000014972,"productId":null,"mpId":2107090000016479,"warehouseId":2107090000016870,"productItemAmount":29.7,"productPriceSale":9.9,"productItemNum":3,"productItemOutNum":2,"productCname":"自提团测试商品1","productEname":null,"productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png","productVersionNo":null,"productSaleType":null,"buyType":null,"amountShareCoupon":null,"amountSharePromotion":null,"productGrossWeight":null,"code":"2107090000016478","unit":"份","placeOfOrigin":null,"extInfo":"{\"mainActivityId\":0}","isAvailable":1,"versionNo":null,"createUserip":null,"createUsermac":null,"updateUserip":null,"updateUsermac":null,"clientVersionno":null,"soItemId":null,"thirdMerchantProductCode":null,"brandName":null,"brandId":null,"barCode":null,"artNo":null,"standard":null,"lineNo":1,"warehouseName":"联盛团中心仓","seriesProductCode":"2107090000016478","orderSource":null,"pickupDistribution":null,"packageStatus":null,"standardStr":null,"productItemOutAmount":19.8}]
         * outOrderCode : null
         * pickupAddressId : 2106300000018572
         * pickupAddressName : 联盛易佳
         * outTotalNum : 2.0
         * receiveUsername : null
         * goodReceiverAddressAll : 江西省九江市浔阳区商务中心2号楼
         * orderCodeStr : null
         * pictureUrls : null
         * pictureUrlList : null
         * packageStatusStr : 已派件
         * orderDeliveryMethodIdStr : 快递物流
         * doStatusStr :
         * deliveryModeName : 快递物流
         * receiveStatusStr : 已收货
         */

        private long id;
        private Object createUserid;
        private String createTime;
        private Object updateUserid;
        private Object updateTime;
        private String createUsername;
        private Object updateUsername;
        private int companyId;
        private int isDeleted;
        private Object extField1;
        private Object extField2;
        private Object extField3;
        private String extField4;
        private String extField5;
        private String packageCode;
        private Object parentPackageCode;
        private int isLeaf;
        private Object userId;
        private Object orderCode;
        private Object parentOrderCode;
        private long merchantId;
        private long storeId;
        private Object packageType;
        private int deliveryMode;
        private String deliveryCompanyId;
        private String deliveryCompanyName;
        private String deliveryExpressNbr;
        private String orderDeliveryMethodId;
        private String goodReceiverAddress;
        private Object goodReceiverPostcode;
        private String goodReceiverName;
        private String goodReceiverMobile;
        private Object goodReceiverCountry;
        private String goodReceiverProvince;
        private String goodReceiverCity;
        private String goodReceiverArea;
        private Object identityCardNumber;
        private String orderLogisticsTime;
        private Object orderCreateTime;
        private Object remark;
        private int isAvailable;
        private Object versionNo;
        private Object createUserip;
        private Object createUsermac;
        private Object updateUserip;
        private Object updateUsermac;
        private Object clientVersionno;
        private int packageStatus;
        private Object deliverId;
        private Object deliverName;
        private Object deliverMobile;
        private Object thirdCode;
        private Object thirdDesc;
        private String doCode;
        private Object source;
        private Object weight;
        private Object volume;
        private String deliveryTime;
        private Object goodReceiverCountryCode;
        private String goodReceiverProvinceCode;
        private String goodReceiverCityCode;
        private String goodReceiverAreaCode;
        private double outTotalAmount;
        private String merchantName;
        private long warehouseId;
        private String warehouseName;
        private String storeName;
        private Object doStatus;
        private boolean hasDeliveryInfo;
        private Object outOrderCode;
        private long pickupAddressId;
        private String pickupAddressName;
        private double outTotalNum;
        private Object receiveUsername;
        private String goodReceiverAddressAll;
        private Object orderCodeStr;
        private Object pictureUrls;
        private Object pictureUrlList;
        private String packageStatusStr;
        private String orderDeliveryMethodIdStr;
        private String doStatusStr;
        private String deliveryModeName;
        private String receiveStatusStr;
        private List<ItemListBean> itemList;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public Object getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(Object createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public Object getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUserid(Object updateUserid) {
            this.updateUserid = updateUserid;
        }

        public Object getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Object updateTime) {
            this.updateTime = updateTime;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public Object getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateUsername(Object updateUsername) {
            this.updateUsername = updateUsername;
        }

        public int getCompanyId() {
            return companyId;
        }

        public void setCompanyId(int companyId) {
            this.companyId = companyId;
        }

        public int getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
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

        public String getPackageCode() {
            return packageCode;
        }

        public void setPackageCode(String packageCode) {
            this.packageCode = packageCode;
        }

        public Object getParentPackageCode() {
            return parentPackageCode;
        }

        public void setParentPackageCode(Object parentPackageCode) {
            this.parentPackageCode = parentPackageCode;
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

        public Object getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(Object orderCode) {
            this.orderCode = orderCode;
        }

        public Object getParentOrderCode() {
            return parentOrderCode;
        }

        public void setParentOrderCode(Object parentOrderCode) {
            this.parentOrderCode = parentOrderCode;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public Object getPackageType() {
            return packageType;
        }

        public void setPackageType(Object packageType) {
            this.packageType = packageType;
        }

        public int getDeliveryMode() {
            return deliveryMode;
        }

        public void setDeliveryMode(int deliveryMode) {
            this.deliveryMode = deliveryMode;
        }

        public String getDeliveryCompanyId() {
            return deliveryCompanyId;
        }

        public void setDeliveryCompanyId(String deliveryCompanyId) {
            this.deliveryCompanyId = deliveryCompanyId;
        }

        public String getDeliveryCompanyName() {
            return deliveryCompanyName;
        }

        public void setDeliveryCompanyName(String deliveryCompanyName) {
            this.deliveryCompanyName = deliveryCompanyName;
        }

        public String getDeliveryExpressNbr() {
            return deliveryExpressNbr;
        }

        public void setDeliveryExpressNbr(String deliveryExpressNbr) {
            this.deliveryExpressNbr = deliveryExpressNbr;
        }

        public String getOrderDeliveryMethodId() {
            return orderDeliveryMethodId;
        }

        public void setOrderDeliveryMethodId(String orderDeliveryMethodId) {
            this.orderDeliveryMethodId = orderDeliveryMethodId;
        }

        public String getGoodReceiverAddress() {
            return goodReceiverAddress;
        }

        public void setGoodReceiverAddress(String goodReceiverAddress) {
            this.goodReceiverAddress = goodReceiverAddress;
        }

        public Object getGoodReceiverPostcode() {
            return goodReceiverPostcode;
        }

        public void setGoodReceiverPostcode(Object goodReceiverPostcode) {
            this.goodReceiverPostcode = goodReceiverPostcode;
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

        public Object getGoodReceiverCountry() {
            return goodReceiverCountry;
        }

        public void setGoodReceiverCountry(Object goodReceiverCountry) {
            this.goodReceiverCountry = goodReceiverCountry;
        }

        public String getGoodReceiverProvince() {
            return goodReceiverProvince;
        }

        public void setGoodReceiverProvince(String goodReceiverProvince) {
            this.goodReceiverProvince = goodReceiverProvince;
        }

        public String getGoodReceiverCity() {
            return goodReceiverCity;
        }

        public void setGoodReceiverCity(String goodReceiverCity) {
            this.goodReceiverCity = goodReceiverCity;
        }

        public String getGoodReceiverArea() {
            return goodReceiverArea;
        }

        public void setGoodReceiverArea(String goodReceiverArea) {
            this.goodReceiverArea = goodReceiverArea;
        }

        public Object getIdentityCardNumber() {
            return identityCardNumber;
        }

        public void setIdentityCardNumber(Object identityCardNumber) {
            this.identityCardNumber = identityCardNumber;
        }

        public String getOrderLogisticsTime() {
            return orderLogisticsTime;
        }

        public void setOrderLogisticsTime(String orderLogisticsTime) {
            this.orderLogisticsTime = orderLogisticsTime;
        }

        public Object getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setOrderCreateTime(Object orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }

        public Object getRemark() {
            return remark;
        }

        public void setRemark(Object remark) {
            this.remark = remark;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public Object getVersionNo() {
            return versionNo;
        }

        public void setVersionNo(Object versionNo) {
            this.versionNo = versionNo;
        }

        public Object getCreateUserip() {
            return createUserip;
        }

        public void setCreateUserip(Object createUserip) {
            this.createUserip = createUserip;
        }

        public Object getCreateUsermac() {
            return createUsermac;
        }

        public void setCreateUsermac(Object createUsermac) {
            this.createUsermac = createUsermac;
        }

        public Object getUpdateUserip() {
            return updateUserip;
        }

        public void setUpdateUserip(Object updateUserip) {
            this.updateUserip = updateUserip;
        }

        public Object getUpdateUsermac() {
            return updateUsermac;
        }

        public void setUpdateUsermac(Object updateUsermac) {
            this.updateUsermac = updateUsermac;
        }

        public Object getClientVersionno() {
            return clientVersionno;
        }

        public void setClientVersionno(Object clientVersionno) {
            this.clientVersionno = clientVersionno;
        }

        public int getPackageStatus() {
            return packageStatus;
        }

        public void setPackageStatus(int packageStatus) {
            this.packageStatus = packageStatus;
        }

        public Object getDeliverId() {
            return deliverId;
        }

        public void setDeliverId(Object deliverId) {
            this.deliverId = deliverId;
        }

        public Object getDeliverName() {
            return deliverName;
        }

        public void setDeliverName(Object deliverName) {
            this.deliverName = deliverName;
        }

        public Object getDeliverMobile() {
            return deliverMobile;
        }

        public void setDeliverMobile(Object deliverMobile) {
            this.deliverMobile = deliverMobile;
        }

        public Object getThirdCode() {
            return thirdCode;
        }

        public void setThirdCode(Object thirdCode) {
            this.thirdCode = thirdCode;
        }

        public Object getThirdDesc() {
            return thirdDesc;
        }

        public void setThirdDesc(Object thirdDesc) {
            this.thirdDesc = thirdDesc;
        }

        public String getDoCode() {
            return doCode;
        }

        public void setDoCode(String doCode) {
            this.doCode = doCode;
        }

        public Object getSource() {
            return source;
        }

        public void setSource(Object source) {
            this.source = source;
        }

        public Object getWeight() {
            return weight;
        }

        public void setWeight(Object weight) {
            this.weight = weight;
        }

        public Object getVolume() {
            return volume;
        }

        public void setVolume(Object volume) {
            this.volume = volume;
        }

        public String getDeliveryTime() {
            return deliveryTime;
        }

        public void setDeliveryTime(String deliveryTime) {
            this.deliveryTime = deliveryTime;
        }

        public Object getGoodReceiverCountryCode() {
            return goodReceiverCountryCode;
        }

        public void setGoodReceiverCountryCode(Object goodReceiverCountryCode) {
            this.goodReceiverCountryCode = goodReceiverCountryCode;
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

        public double getOutTotalAmount() {
            return outTotalAmount;
        }

        public void setOutTotalAmount(double outTotalAmount) {
            this.outTotalAmount = outTotalAmount;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public long getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(long warehouseId) {
            this.warehouseId = warehouseId;
        }

        public String getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(String warehouseName) {
            this.warehouseName = warehouseName;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public Object getDoStatus() {
            return doStatus;
        }

        public void setDoStatus(Object doStatus) {
            this.doStatus = doStatus;
        }

        public boolean isHasDeliveryInfo() {
            return hasDeliveryInfo;
        }

        public void setHasDeliveryInfo(boolean hasDeliveryInfo) {
            this.hasDeliveryInfo = hasDeliveryInfo;
        }

        public Object getOutOrderCode() {
            return outOrderCode;
        }

        public void setOutOrderCode(Object outOrderCode) {
            this.outOrderCode = outOrderCode;
        }

        public long getPickupAddressId() {
            return pickupAddressId;
        }

        public void setPickupAddressId(long pickupAddressId) {
            this.pickupAddressId = pickupAddressId;
        }

        public String getPickupAddressName() {
            return pickupAddressName;
        }

        public void setPickupAddressName(String pickupAddressName) {
            this.pickupAddressName = pickupAddressName;
        }

        public double getOutTotalNum() {
            return outTotalNum;
        }

        public void setOutTotalNum(double outTotalNum) {
            this.outTotalNum = outTotalNum;
        }

        public Object getReceiveUsername() {
            return receiveUsername;
        }

        public void setReceiveUsername(Object receiveUsername) {
            this.receiveUsername = receiveUsername;
        }

        public String getGoodReceiverAddressAll() {
            return goodReceiverAddressAll;
        }

        public void setGoodReceiverAddressAll(String goodReceiverAddressAll) {
            this.goodReceiverAddressAll = goodReceiverAddressAll;
        }

        public Object getOrderCodeStr() {
            return orderCodeStr;
        }

        public void setOrderCodeStr(Object orderCodeStr) {
            this.orderCodeStr = orderCodeStr;
        }

        public Object getPictureUrls() {
            return pictureUrls;
        }

        public void setPictureUrls(Object pictureUrls) {
            this.pictureUrls = pictureUrls;
        }

        public Object getPictureUrlList() {
            return pictureUrlList;
        }

        public void setPictureUrlList(Object pictureUrlList) {
            this.pictureUrlList = pictureUrlList;
        }

        public String getPackageStatusStr() {
            return packageStatusStr;
        }

        public void setPackageStatusStr(String packageStatusStr) {
            this.packageStatusStr = packageStatusStr;
        }

        public String getOrderDeliveryMethodIdStr() {
            return orderDeliveryMethodIdStr;
        }

        public void setOrderDeliveryMethodIdStr(String orderDeliveryMethodIdStr) {
            this.orderDeliveryMethodIdStr = orderDeliveryMethodIdStr;
        }

        public String getDoStatusStr() {
            return doStatusStr;
        }

        public void setDoStatusStr(String doStatusStr) {
            this.doStatusStr = doStatusStr;
        }

        public String getDeliveryModeName() {
            return deliveryModeName;
        }

        public void setDeliveryModeName(String deliveryModeName) {
            this.deliveryModeName = deliveryModeName;
        }

        public String getReceiveStatusStr() {
            return receiveStatusStr;
        }

        public void setReceiveStatusStr(String receiveStatusStr) {
            this.receiveStatusStr = receiveStatusStr;
        }

        public List<ItemListBean> getItemList() {
            return itemList;
        }

        public void setItemList(List<ItemListBean> itemList) {
            this.itemList = itemList;
        }

        public static class ItemListBean {
            /**
             * id : 2107150000010465
             * createUserid : null
             * createTime : 2021-07-15 14:12:56
             * updateUserid : null
             * updateTime : null
             * createUsername : 13956578428
             * updateUsername : null
             * companyId : 2100001
             * isDeleted : 0
             * extField1 : null
             * extField2 : []
             * extField3 : null
             * extField4 : null
             * extField5 : null
             * packageCode : P2107151412541150000
             * orderCode : null
             * parentOrderCode : null
             * doCode : O2107151400011120000
             * userId : null
             * merchantId : 2107090000014972
             * productId : null
             * mpId : 2107090000016479
             * warehouseId : 2107090000016870
             * productItemAmount : 29.7
             * productPriceSale : 9.9
             * productItemNum : 3.0
             * productItemOutNum : 2.0
             * productCname : 自提团测试商品1
             * productEname : null
             * productPicPath : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png
             * productVersionNo : null
             * productSaleType : null
             * buyType : null
             * amountShareCoupon : null
             * amountSharePromotion : null
             * productGrossWeight : null
             * code : 2107090000016478
             * unit : 份
             * placeOfOrigin : null
             * extInfo : {"mainActivityId":0}
             * isAvailable : 1
             * versionNo : null
             * createUserip : null
             * createUsermac : null
             * updateUserip : null
             * updateUsermac : null
             * clientVersionno : null
             * soItemId : null
             * thirdMerchantProductCode : null
             * brandName : null
             * brandId : null
             * barCode : null
             * artNo : null
             * standard : null
             * lineNo : 1
             * warehouseName : 联盛团中心仓
             * seriesProductCode : 2107090000016478
             * orderSource : null
             * pickupDistribution : null
             * packageStatus : null
             * standardStr : null
             * productItemOutAmount : 19.8
             */

            private long id;
            private Object createUserid;
            private String createTime;
            private Object updateUserid;
            private Object updateTime;
            private String createUsername;
            private Object updateUsername;
            private int companyId;
            private int isDeleted;
            private Object extField1;
            private String extField2;
            private Object extField3;
            private Object extField4;
            private Object extField5;
            private String packageCode;
            private Object orderCode;
            private Object parentOrderCode;
            private String doCode;
            private Object userId;
            private long merchantId;
            private Object productId;
            private long mpId;
            private long warehouseId;
            private double productItemAmount;
            private double productPriceSale;
            private int productItemNum;
            private int productItemOutNum;
            private String productCname;
            private Object productEname;
            private String productPicPath;
            private Object productVersionNo;
            private Object productSaleType;
            private Object buyType;
            private Object amountShareCoupon;
            private Object amountSharePromotion;
            private Object productGrossWeight;
            private String code;
            private String unit;
            private Object placeOfOrigin;
            private String extInfo;
            private int isAvailable;
            private Object versionNo;
            private Object createUserip;
            private Object createUsermac;
            private Object updateUserip;
            private Object updateUsermac;
            private Object clientVersionno;
            private Object soItemId;
            private Object thirdMerchantProductCode;
            private Object brandName;
            private Object brandId;
            private Object barCode;
            private Object artNo;
            private Object standard;
            private int lineNo;
            private String warehouseName;
            private String seriesProductCode;
            private Object orderSource;
            private Object pickupDistribution;
            private Object packageStatus;
            private Object standardStr;
            private double productItemOutAmount;

            public long getId() {
                return id;
            }

            public void setId(long id) {
                this.id = id;
            }

            public Object getCreateUserid() {
                return createUserid;
            }

            public void setCreateUserid(Object createUserid) {
                this.createUserid = createUserid;
            }

            public String getCreateTime() {
                return createTime;
            }

            public void setCreateTime(String createTime) {
                this.createTime = createTime;
            }

            public Object getUpdateUserid() {
                return updateUserid;
            }

            public void setUpdateUserid(Object updateUserid) {
                this.updateUserid = updateUserid;
            }

            public Object getUpdateTime() {
                return updateTime;
            }

            public void setUpdateTime(Object updateTime) {
                this.updateTime = updateTime;
            }

            public String getCreateUsername() {
                return createUsername;
            }

            public void setCreateUsername(String createUsername) {
                this.createUsername = createUsername;
            }

            public Object getUpdateUsername() {
                return updateUsername;
            }

            public void setUpdateUsername(Object updateUsername) {
                this.updateUsername = updateUsername;
            }

            public int getCompanyId() {
                return companyId;
            }

            public void setCompanyId(int companyId) {
                this.companyId = companyId;
            }

            public int getIsDeleted() {
                return isDeleted;
            }

            public void setIsDeleted(int isDeleted) {
                this.isDeleted = isDeleted;
            }

            public Object getExtField1() {
                return extField1;
            }

            public void setExtField1(Object extField1) {
                this.extField1 = extField1;
            }

            public String getExtField2() {
                return extField2;
            }

            public void setExtField2(String extField2) {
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

            public String getPackageCode() {
                return packageCode;
            }

            public void setPackageCode(String packageCode) {
                this.packageCode = packageCode;
            }

            public Object getOrderCode() {
                return orderCode;
            }

            public void setOrderCode(Object orderCode) {
                this.orderCode = orderCode;
            }

            public Object getParentOrderCode() {
                return parentOrderCode;
            }

            public void setParentOrderCode(Object parentOrderCode) {
                this.parentOrderCode = parentOrderCode;
            }

            public String getDoCode() {
                return doCode;
            }

            public void setDoCode(String doCode) {
                this.doCode = doCode;
            }

            public Object getUserId() {
                return userId;
            }

            public void setUserId(Object userId) {
                this.userId = userId;
            }

            public long getMerchantId() {
                return merchantId;
            }

            public void setMerchantId(long merchantId) {
                this.merchantId = merchantId;
            }

            public Object getProductId() {
                return productId;
            }

            public void setProductId(Object productId) {
                this.productId = productId;
            }

            public long getMpId() {
                return mpId;
            }

            public void setMpId(long mpId) {
                this.mpId = mpId;
            }

            public long getWarehouseId() {
                return warehouseId;
            }

            public void setWarehouseId(long warehouseId) {
                this.warehouseId = warehouseId;
            }

            public double getProductItemAmount() {
                return productItemAmount;
            }

            public void setProductItemAmount(double productItemAmount) {
                this.productItemAmount = productItemAmount;
            }

            public double getProductPriceSale() {
                return productPriceSale;
            }

            public void setProductPriceSale(double productPriceSale) {
                this.productPriceSale = productPriceSale;
            }

            public int getProductItemNum() {
                return productItemNum;
            }

            public void setProductItemNum(int productItemNum) {
                this.productItemNum = productItemNum;
            }

            public int getProductItemOutNum() {
                return productItemOutNum;
            }

            public void setProductItemOutNum(int productItemOutNum) {
                this.productItemOutNum = productItemOutNum;
            }

            public String getProductCname() {
                return productCname;
            }

            public void setProductCname(String productCname) {
                this.productCname = productCname;
            }

            public Object getProductEname() {
                return productEname;
            }

            public void setProductEname(Object productEname) {
                this.productEname = productEname;
            }

            public String getProductPicPath() {
                return productPicPath;
            }

            public void setProductPicPath(String productPicPath) {
                this.productPicPath = productPicPath;
            }

            public Object getProductVersionNo() {
                return productVersionNo;
            }

            public void setProductVersionNo(Object productVersionNo) {
                this.productVersionNo = productVersionNo;
            }

            public Object getProductSaleType() {
                return productSaleType;
            }

            public void setProductSaleType(Object productSaleType) {
                this.productSaleType = productSaleType;
            }

            public Object getBuyType() {
                return buyType;
            }

            public void setBuyType(Object buyType) {
                this.buyType = buyType;
            }

            public Object getAmountShareCoupon() {
                return amountShareCoupon;
            }

            public void setAmountShareCoupon(Object amountShareCoupon) {
                this.amountShareCoupon = amountShareCoupon;
            }

            public Object getAmountSharePromotion() {
                return amountSharePromotion;
            }

            public void setAmountSharePromotion(Object amountSharePromotion) {
                this.amountSharePromotion = amountSharePromotion;
            }

            public Object getProductGrossWeight() {
                return productGrossWeight;
            }

            public void setProductGrossWeight(Object productGrossWeight) {
                this.productGrossWeight = productGrossWeight;
            }

            public String getCode() {
                return code;
            }

            public void setCode(String code) {
                this.code = code;
            }

            public String getUnit() {
                return unit;
            }

            public void setUnit(String unit) {
                this.unit = unit;
            }

            public Object getPlaceOfOrigin() {
                return placeOfOrigin;
            }

            public void setPlaceOfOrigin(Object placeOfOrigin) {
                this.placeOfOrigin = placeOfOrigin;
            }

            public String getExtInfo() {
                return extInfo;
            }

            public void setExtInfo(String extInfo) {
                this.extInfo = extInfo;
            }

            public int getIsAvailable() {
                return isAvailable;
            }

            public void setIsAvailable(int isAvailable) {
                this.isAvailable = isAvailable;
            }

            public Object getVersionNo() {
                return versionNo;
            }

            public void setVersionNo(Object versionNo) {
                this.versionNo = versionNo;
            }

            public Object getCreateUserip() {
                return createUserip;
            }

            public void setCreateUserip(Object createUserip) {
                this.createUserip = createUserip;
            }

            public Object getCreateUsermac() {
                return createUsermac;
            }

            public void setCreateUsermac(Object createUsermac) {
                this.createUsermac = createUsermac;
            }

            public Object getUpdateUserip() {
                return updateUserip;
            }

            public void setUpdateUserip(Object updateUserip) {
                this.updateUserip = updateUserip;
            }

            public Object getUpdateUsermac() {
                return updateUsermac;
            }

            public void setUpdateUsermac(Object updateUsermac) {
                this.updateUsermac = updateUsermac;
            }

            public Object getClientVersionno() {
                return clientVersionno;
            }

            public void setClientVersionno(Object clientVersionno) {
                this.clientVersionno = clientVersionno;
            }

            public Object getSoItemId() {
                return soItemId;
            }

            public void setSoItemId(Object soItemId) {
                this.soItemId = soItemId;
            }

            public Object getThirdMerchantProductCode() {
                return thirdMerchantProductCode;
            }

            public void setThirdMerchantProductCode(Object thirdMerchantProductCode) {
                this.thirdMerchantProductCode = thirdMerchantProductCode;
            }

            public Object getBrandName() {
                return brandName;
            }

            public void setBrandName(Object brandName) {
                this.brandName = brandName;
            }

            public Object getBrandId() {
                return brandId;
            }

            public void setBrandId(Object brandId) {
                this.brandId = brandId;
            }

            public Object getBarCode() {
                return barCode;
            }

            public void setBarCode(Object barCode) {
                this.barCode = barCode;
            }

            public Object getArtNo() {
                return artNo;
            }

            public void setArtNo(Object artNo) {
                this.artNo = artNo;
            }

            public Object getStandard() {
                return standard;
            }

            public void setStandard(Object standard) {
                this.standard = standard;
            }

            public int getLineNo() {
                return lineNo;
            }

            public void setLineNo(int lineNo) {
                this.lineNo = lineNo;
            }

            public String getWarehouseName() {
                return warehouseName;
            }

            public void setWarehouseName(String warehouseName) {
                this.warehouseName = warehouseName;
            }

            public String getSeriesProductCode() {
                return seriesProductCode;
            }

            public void setSeriesProductCode(String seriesProductCode) {
                this.seriesProductCode = seriesProductCode;
            }

            public Object getOrderSource() {
                return orderSource;
            }

            public void setOrderSource(Object orderSource) {
                this.orderSource = orderSource;
            }

            public Object getPickupDistribution() {
                return pickupDistribution;
            }

            public void setPickupDistribution(Object pickupDistribution) {
                this.pickupDistribution = pickupDistribution;
            }

            public Object getPackageStatus() {
                return packageStatus;
            }

            public void setPackageStatus(Object packageStatus) {
                this.packageStatus = packageStatus;
            }

            public Object getStandardStr() {
                return standardStr;
            }

            public void setStandardStr(Object standardStr) {
                this.standardStr = standardStr;
            }

            public double getProductItemOutAmount() {
                return productItemOutAmount;
            }

            public void setProductItemOutAmount(double productItemOutAmount) {
                this.productItemOutAmount = productItemOutAmount;
            }
        }
    }
}
