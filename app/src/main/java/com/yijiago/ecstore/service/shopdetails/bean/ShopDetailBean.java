package com.yijiago.ecstore.service.shopdetails.bean;

import com.google.gson.annotations.SerializedName;
import com.yijiago.ecstore.platform.search.fragment.SearchAllFragment;

import java.util.List;

/**
 * 作者：张海清 15230296626
 * 服务店铺详细信息
 */
public class ShopDetailBean {

    /**
     * code : 0
     * data : {"accountingUnitId":null,"auditStatus":null,"autoDeliveryCalc":1,"businessArea":null,"businessAreaUnits":null,"businessLicenseUrl":null,"businessState":1,"channelCode":null,"channelMode":null,"channelName":null,"cityCode":null,"cityName":null,"clientVersionno":null,"companyId":null,"consumptionPerPerson":null,"contactName":"lh_超市到家店铺","countryCode":null,"countryName":null,"createDate":null,"createTime":1623745286000,"createTimeDb":null,"createUserIp":null,"createUserMac":null,"createUserid":null,"createUsername":null,"csTekGroupId":null,"deliveryCompanyId":null,"deliveryPeriod":null,"deliveryType":"22","departmentId":2106150000008998,"departmentName":"lh_超市到家店铺","desc":"店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍","descLan2":null,"detailAddress":"联盛快乐城2号楼6楼","detailAddressLan2":null,"distributionInfo":"[{\"distributionCode\":\"22\",\"distributionName\":\"外卖配送\",\"isNeedDeliveryFee\":\"1\"},{\"distributionCode\":\"24\",\"distributionName\":\"到店自提\",\"isNeedDeliveryFee\":\"0\"}]","distributionInfoArray":[{"distributionCode":"22","distributionName":"外卖配送","isNeedDeliveryFee":"1"},{"distributionCode":"24","distributionName":"到店自提","isNeedDeliveryFee":"0"}],"distributionPrice":0.01,"email":"11@qq.com","entryTermsId":null,"favoriteNum":0,"fileUrls":null,"id":null,"inventoryType":null,"isAvailable":1,"isDeleted":null,"isInvoice":null,"isPeriod":0,"isSelf":1,"latitude":29.701885,"limitOrderStatus":null,"locationPositionAddress":null,"logoUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624453997283_93.35015709575798_0256a6e8-acfe-4943-abda-473193e43350.jpeg","longitude":115.970728,"maxReceiveOrderCount":null,"merchantId":2106110000014130,"merchantIsSelf":null,"merchantName":"lh_超市到家商家","merchantRate":"0.0","minPrice":1,"mobileNo":"13912341234","offlineRuleDesc":null,"offlineSwitch":0,"operateType":0,"orgCode":"lh_csdj_store","orgId":2106150000008995,"orgName":"lh_超市到家店铺","orgNameLan2":"","orgType":null,"parentOrgName":null,"pricingMode":0,"promTag":null,"promTitle":null,"provinceCode":null,"provinceName":null,"regionCode":null,"regionName":null,"rent":null,"selfDelivery":null,"serverIp":null,"serviceType":null,"shortDesc":null,"shortDescLan2":null,"shotDesc":null,"showDeliveryPeriod":null,"signUrl":null,"staffNums":null,"status":null,"storageCapacity":null,"storageCapacityUnits":null,"storeCalendarVOList":[{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":1},{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":2},{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":3},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":4},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":5},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":6},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":7}],"storeId":2106150000008996,"storeOnlineType":"0","storeSign":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624454014887_26.615610900106603_56f7f530-81a0-4cec-9078-a0fa20a7db67.png","storeStatus":"1","storeStatusStr":"营业中","storeType":null,"supportInvoice":1,"telPhone1":"13912341234","telPhone2":null,"telPhone3":null,"triggerAfterMinutes":null,"typeOfOperation":1,"updateTime":null,"updateTimeDb":null,"updateUserIp":null,"updateUserMac":null,"updateUserid":null,"updateUsername":null,"versionNo":0,"warehouseId":null,"warehouseName":null,"weChatQrCodeUrl":null,"weightNo":null}
     * fullStackTrace : null
     * message : null
     * new : null
     * success : true
     * total : null
     * trace : null
     * ut : null
     */

    private String code;
    private DataBean data;
    private boolean success;


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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
         * accountingUnitId : null
         * auditStatus : null
         * autoDeliveryCalc : 1
         * businessArea : null
         * businessAreaUnits : null
         * businessLicenseUrl : null
         * businessState : 1
         * channelCode : null
         * channelMode : null
         * channelName : null
         * cityCode : null
         * cityName : null
         * clientVersionno : null
         * companyId : null
         * consumptionPerPerson : null
         * contactName : lh_超市到家店铺
         * countryCode : null
         * countryName : null
         * createDate : null
         * createTime : 1623745286000
         * createTimeDb : null
         * createUserIp : null
         * createUserMac : null
         * createUserid : null
         * createUsername : null
         * csTekGroupId : null
         * deliveryCompanyId : null
         * deliveryPeriod : null
         * deliveryType : 22
         * departmentId : 2106150000008998
         * departmentName : lh_超市到家店铺
         * desc : 店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍店铺介绍
         * descLan2 : null
         * detailAddress : 联盛快乐城2号楼6楼
         * detailAddressLan2 : null
         * distributionInfo : [{"distributionCode":"22","distributionName":"外卖配送","isNeedDeliveryFee":"1"},{"distributionCode":"24","distributionName":"到店自提","isNeedDeliveryFee":"0"}]
         * distributionInfoArray : [{"distributionCode":"22","distributionName":"外卖配送","isNeedDeliveryFee":"1"},{"distributionCode":"24","distributionName":"到店自提","isNeedDeliveryFee":"0"}]
         * distributionPrice : 0.01
         * email : 11@qq.com
         * entryTermsId : null
         * favoriteNum : 0
         * fileUrls : null
         * id : null
         * inventoryType : null
         * isAvailable : 1
         * isDeleted : null
         * isInvoice : null
         * isPeriod : 0
         * isSelf : 1
         * latitude : 29.701885
         * limitOrderStatus : null
         * locationPositionAddress : null
         * logoUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624453997283_93.35015709575798_0256a6e8-acfe-4943-abda-473193e43350.jpeg
         * longitude : 115.970728
         * maxReceiveOrderCount : null
         * merchantId : 2106110000014130
         * merchantIsSelf : null
         * merchantName : lh_超市到家商家
         * merchantRate : 0.0
         * minPrice : 1.0
         * mobileNo : 13912341234
         * offlineRuleDesc : null
         * offlineSwitch : 0
         * operateType : 0
         * orgCode : lh_csdj_store
         * orgId : 2106150000008995
         * orgName : lh_超市到家店铺
         * orgNameLan2 :
         * orgType : null
         * parentOrgName : null
         * pricingMode : 0
         * promTag : null
         * promTitle : null
         * provinceCode : null
         * provinceName : null
         * regionCode : null
         * regionName : null
         * rent : null
         * selfDelivery : null
         * serverIp : null
         * serviceType : null
         * shortDesc : null
         * shortDescLan2 : null
         * shotDesc : null
         * showDeliveryPeriod : null
         * signUrl : null
         * staffNums : null
         * status : null
         * storageCapacity : null
         * storageCapacityUnits : null
         * storeCalendarVOList : [{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":1},{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":2},{"effectiveTimeList":[{"beginTime":"08:00:00","endTime":"18:00:00"}],"orgId":null,"showType":2,"timeType":1,"type":1,"week":3},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":4},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":5},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":6},{"effectiveTimeList":null,"orgId":null,"showType":null,"timeType":1,"type":3,"week":7}]
         * storeId : 2106150000008996
         * storeOnlineType : 0
         * storeSign : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624454014887_26.615610900106603_56f7f530-81a0-4cec-9078-a0fa20a7db67.png
         * storeStatus : 1
         * storeStatusStr : 营业中
         * storeType : null
         * supportInvoice : 1
         * telPhone1 : 13912341234
         * telPhone2 : null
         * telPhone3 : null
         * triggerAfterMinutes : null
         * typeOfOperation : 1
         * updateTime : null
         * updateTimeDb : null
         * updateUserIp : null
         * updateUserMac : null
         * updateUserid : null
         * updateUsername : null
         * versionNo : 0
         * warehouseId : null
         * warehouseName : null
         * weChatQrCodeUrl : null
         * weightNo : null
         */

        private Object accountingUnitId;
        private Object auditStatus;
        private int autoDeliveryCalc;
        private Object businessArea;
        private Object businessAreaUnits;
        private Object businessLicenseUrl;
        private int businessState;
        private Object channelCode;
        private Object channelMode;
        private Object channelName;
        private Object cityCode;
        private Object cityName;
        private Object clientVersionno;
        private Object companyId;
        private String consumptionPerPerson;
        private String contactName;
        private Object countryCode;
        private Object countryName;
        private Object createDate;
        private long createTime;
        private Object createTimeDb;
        private Object createUserIp;
        private Object createUserMac;
        private Object createUserid;
        private Object createUsername;
        private String csTekGroupId;
        private Object deliveryCompanyId;
        private Object deliveryPeriod;
        private String deliveryType;
        private long departmentId;
        private String departmentName;
        private String desc;
        private Object descLan2;
        private String detailAddress;
        private Object detailAddressLan2;
        private String distributionInfo;
        private double distributionPrice;
        private String email;
        private Object entryTermsId;
        private int favoriteNum;
        private String fileUrls;
        private Object id;
        private Object inventoryType;
        private int isAvailable;
        private Object isDeleted;
        private Object isInvoice;
        private int isPeriod;
        private int isSelf;
        private float latitude;
        private Object limitOrderStatus;
        private Object locationPositionAddress;
        private String logoUrl;
        private float longitude;
        private Object maxReceiveOrderCount;
        private long merchantId;
        private Object merchantIsSelf;
        private String merchantName;
        private String merchantRate;
        private double minPrice;
        private String mobileNo;
        private String offlineRuleDesc;
        private int offlineSwitch;
        private int operateType;
        private String orgCode;
        private long orgId;
        private String orgName;
        private String orgNameLan2;
        private Object orgType;
        private Object parentOrgName;
        private int pricingMode;
        private String promTag;
        private Object promTitle;
        private Object provinceCode;
        private Object provinceName;
        private Object regionCode;
        private Object regionName;
        private Object rent;
        private Object selfDelivery;
        private Object serverIp;
        private Object serviceType;
        private String shortDesc;
        private Object shortDescLan2;
        private Object shotDesc;
        private Object showDeliveryPeriod;
        private Object signUrl;
        private Object staffNums;
        private Object status;
        private Object storageCapacity;
        private Object storageCapacityUnits;
        private long storeId;
        private String storeOnlineType;
        private String storeSign;
        private String storeStatus;
        private String storeStatusStr;
        private Object storeType;
        private int supportInvoice;
        private String telPhone1;
        private String telPhone2;
        private String telPhone3;
        private int triggerAfterMinutes;
        private int typeOfOperation;
        private Object updateTime;
        private Object updateTimeDb;
        private Object updateUserIp;
        private Object updateUserMac;
        private Object updateUserid;
        private Object updateUsername;
        private int versionNo;
        private Object warehouseId;
        private Object warehouseName;
        private Object weChatQrCodeUrl;
        private Object weightNo;
        private List<DistributionInfoArrayBean> distributionInfoArray;
        private List<StoreCalendarVOListBean> storeCalendarVOList;
        private long nowTime;
        private String[] tags;
        private String shopGuideTitle;
        private String shopGuideContent;
        private int flag;
        private double distanceHour;
        private int jdStoreFlag;
        private int addCartFlag;
        public void setAddCartFlag(int addCartFlag) {
            this.addCartFlag = addCartFlag;
        }

        public int getAddCartFlag() {
            return addCartFlag;
        }

        public void setJdStoreFlag(int jdStoreFlag) {
            this.jdStoreFlag = jdStoreFlag;
        }

        public int getJdStoreFlag() {
            return jdStoreFlag;
        }

        public void setDistanceHour(double distanceHour) {
            this.distanceHour = distanceHour;
        }

        public double geDistanceHour() {
            return distanceHour;
        }

        public void setFlag(int flag) {
            this.flag = flag;
        }

        public int geFlag() {
            return flag;
        }

        public void setTags(String[] tags) {
            this.tags = tags;
        }

        public String[] getTags() {
            return tags;
        }

        public void setShopGuideTitle(String shopGuideTitle) {
            this.shopGuideTitle = shopGuideTitle;
        }

        public String getShopGuideTitle() {
            return shopGuideTitle;
        }

        public void setShopGuideContent(String shopGuideContent) {
            this.shopGuideContent = shopGuideContent;
        }

        public String getShopGuideContent() {
            return shopGuideContent;
        }


        public void setNowTime(long nowTime) {
            this.nowTime = nowTime;
        }

        public long getNowTime() {
            return nowTime;
        }

        public Object getAccountingUnitId() {
            return accountingUnitId;
        }

        public void setAccountingUnitId(Object accountingUnitId) {
            this.accountingUnitId = accountingUnitId;
        }

        public Object getAuditStatus() {
            return auditStatus;
        }

        public void setAuditStatus(Object auditStatus) {
            this.auditStatus = auditStatus;
        }

        public int getAutoDeliveryCalc() {
            return autoDeliveryCalc;
        }

        public void setAutoDeliveryCalc(int autoDeliveryCalc) {
            this.autoDeliveryCalc = autoDeliveryCalc;
        }

        public Object getBusinessArea() {
            return businessArea;
        }

        public void setBusinessArea(Object businessArea) {
            this.businessArea = businessArea;
        }

        public Object getBusinessAreaUnits() {
            return businessAreaUnits;
        }

        public void setBusinessAreaUnits(Object businessAreaUnits) {
            this.businessAreaUnits = businessAreaUnits;
        }

        public Object getBusinessLicenseUrl() {
            return businessLicenseUrl;
        }

        public void setBusinessLicenseUrl(Object businessLicenseUrl) {
            this.businessLicenseUrl = businessLicenseUrl;
        }

        public int getBusinessState() {
            return businessState;
        }

        public void setBusinessState(int businessState) {
            this.businessState = businessState;
        }

        public Object getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(Object channelCode) {
            this.channelCode = channelCode;
        }

        public Object getChannelMode() {
            return channelMode;
        }

        public void setChannelMode(Object channelMode) {
            this.channelMode = channelMode;
        }

        public Object getChannelName() {
            return channelName;
        }

        public void setChannelName(Object channelName) {
            this.channelName = channelName;
        }

        public Object getCityCode() {
            return cityCode;
        }

        public void setCityCode(Object cityCode) {
            this.cityCode = cityCode;
        }

        public Object getCityName() {
            return cityName;
        }

        public void setCityName(Object cityName) {
            this.cityName = cityName;
        }

        public Object getClientVersionno() {
            return clientVersionno;
        }

        public void setClientVersionno(Object clientVersionno) {
            this.clientVersionno = clientVersionno;
        }

        public Object getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Object companyId) {
            this.companyId = companyId;
        }

        public String getConsumptionPerPerson() {
            return consumptionPerPerson;
        }

        public void setConsumptionPerPerson(String consumptionPerPerson) {
            this.consumptionPerPerson = consumptionPerPerson;
        }

        public String getContactName() {
            return contactName;
        }

        public void setContactName(String contactName) {
            this.contactName = contactName;
        }

        public Object getCountryCode() {
            return countryCode;
        }

        public void setCountryCode(Object countryCode) {
            this.countryCode = countryCode;
        }

        public Object getCountryName() {
            return countryName;
        }

        public void setCountryName(Object countryName) {
            this.countryName = countryName;
        }

        public Object getCreateDate() {
            return createDate;
        }

        public void setCreateDate(Object createDate) {
            this.createDate = createDate;
        }

        public long getCreateTime() {
            return createTime;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }

        public Object getCreateTimeDb() {
            return createTimeDb;
        }

        public void setCreateTimeDb(Object createTimeDb) {
            this.createTimeDb = createTimeDb;
        }

        public Object getCreateUserIp() {
            return createUserIp;
        }

        public void setCreateUserIp(Object createUserIp) {
            this.createUserIp = createUserIp;
        }

        public Object getCreateUserMac() {
            return createUserMac;
        }

        public void setCreateUserMac(Object createUserMac) {
            this.createUserMac = createUserMac;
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

        public String getCsTekGroupId() {
            return csTekGroupId;
        }

        public void setCsTekGroupId(String csTekGroupId) {
            this.csTekGroupId = csTekGroupId;
        }

        public Object getDeliveryCompanyId() {
            return deliveryCompanyId;
        }

        public void setDeliveryCompanyId(Object deliveryCompanyId) {
            this.deliveryCompanyId = deliveryCompanyId;
        }

        public Object getDeliveryPeriod() {
            return deliveryPeriod;
        }

        public void setDeliveryPeriod(Object deliveryPeriod) {
            this.deliveryPeriod = deliveryPeriod;
        }

        public String getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryType(String deliveryType) {
            this.deliveryType = deliveryType;
        }

        public long getDepartmentId() {
            return departmentId;
        }

        public void setDepartmentId(long departmentId) {
            this.departmentId = departmentId;
        }

        public String getDepartmentName() {
            return departmentName;
        }

        public void setDepartmentName(String departmentName) {
            this.departmentName = departmentName;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public Object getDescLan2() {
            return descLan2;
        }

        public void setDescLan2(Object descLan2) {
            this.descLan2 = descLan2;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public Object getDetailAddressLan2() {
            return detailAddressLan2;
        }

        public void setDetailAddressLan2(Object detailAddressLan2) {
            this.detailAddressLan2 = detailAddressLan2;
        }

        public String getDistributionInfo() {
            return distributionInfo;
        }

        public void setDistributionInfo(String distributionInfo) {
            this.distributionInfo = distributionInfo;
        }

        public double getDistributionPrice() {
            return distributionPrice;
        }

        public void setDistributionPrice(double distributionPrice) {
            this.distributionPrice = distributionPrice;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Object getEntryTermsId() {
            return entryTermsId;
        }

        public void setEntryTermsId(Object entryTermsId) {
            this.entryTermsId = entryTermsId;
        }

        public int getFavoriteNum() {
            return favoriteNum;
        }

        public void setFavoriteNum(int favoriteNum) {
            this.favoriteNum = favoriteNum;
        }

        public String getFileUrls() {
            return fileUrls;
        }

        public void setFileUrls(String fileUrls) {
            this.fileUrls = fileUrls;
        }

        public Object getId() {
            return id;
        }

        public void setId(Object id) {
            this.id = id;
        }

        public Object getInventoryType() {
            return inventoryType;
        }

        public void setInventoryType(Object inventoryType) {
            this.inventoryType = inventoryType;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public Object getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(Object isDeleted) {
            this.isDeleted = isDeleted;
        }

        public Object getIsInvoice() {
            return isInvoice;
        }

        public void setIsInvoice(Object isInvoice) {
            this.isInvoice = isInvoice;
        }

        public int getIsPeriod() {
            return isPeriod;
        }

        public void setIsPeriod(int isPeriod) {
            this.isPeriod = isPeriod;
        }

        public int getIsSelf() {
            return isSelf;
        }

        public void setIsSelf(int isSelf) {
            this.isSelf = isSelf;
        }

        public float getLatitude() {
            return latitude;
        }

        public void setLatitude(float latitude) {
            this.latitude = latitude;
        }

        public Object getLimitOrderStatus() {
            return limitOrderStatus;
        }

        public void setLimitOrderStatus(Object limitOrderStatus) {
            this.limitOrderStatus = limitOrderStatus;
        }

        public Object getLocationPositionAddress() {
            return locationPositionAddress;
        }

        public void setLocationPositionAddress(Object locationPositionAddress) {
            this.locationPositionAddress = locationPositionAddress;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public float getLongitude() {
            return longitude;
        }

        public void setLongitude(float longitude) {
            this.longitude = longitude;
        }

        public Object getMaxReceiveOrderCount() {
            return maxReceiveOrderCount;
        }

        public void setMaxReceiveOrderCount(Object maxReceiveOrderCount) {
            this.maxReceiveOrderCount = maxReceiveOrderCount;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public Object getMerchantIsSelf() {
            return merchantIsSelf;
        }

        public void setMerchantIsSelf(Object merchantIsSelf) {
            this.merchantIsSelf = merchantIsSelf;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getMerchantRate() {
            return merchantRate;
        }

        public void setMerchantRate(String merchantRate) {
            this.merchantRate = merchantRate;
        }

        public double getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(double minPrice) {
            this.minPrice = minPrice;
        }

        public String getMobileNo() {
            return mobileNo;
        }

        public void setMobileNo(String mobileNo) {
            this.mobileNo = mobileNo;
        }

        public String getOfflineRuleDesc() {
            return offlineRuleDesc;
        }

        public void setOfflineRuleDesc(String offlineRuleDesc) {
            this.offlineRuleDesc = offlineRuleDesc;
        }

        public int getOfflineSwitch() {
            return offlineSwitch;
        }

        public void setOfflineSwitch(int offlineSwitch) {
            this.offlineSwitch = offlineSwitch;
        }

        public int getOperateType() {
            return operateType;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public String getOrgCode() {
            return orgCode;
        }

        public void setOrgCode(String orgCode) {
            this.orgCode = orgCode;
        }

        public long getOrgId() {
            return orgId;
        }

        public void setOrgId(long orgId) {
            this.orgId = orgId;
        }

        public String getOrgName() {
            return orgName;
        }

        public void setOrgName(String orgName) {
            this.orgName = orgName;
        }

        public String getOrgNameLan2() {
            return orgNameLan2;
        }

        public void setOrgNameLan2(String orgNameLan2) {
            this.orgNameLan2 = orgNameLan2;
        }

        public Object getOrgType() {
            return orgType;
        }

        public void setOrgType(Object orgType) {
            this.orgType = orgType;
        }

        public Object getParentOrgName() {
            return parentOrgName;
        }

        public void setParentOrgName(Object parentOrgName) {
            this.parentOrgName = parentOrgName;
        }

        public int getPricingMode() {
            return pricingMode;
        }

        public void setPricingMode(int pricingMode) {
            this.pricingMode = pricingMode;
        }

        public String getPromTag() {
            return promTag;
        }

        public void setPromTag(String promTag) {
            this.promTag = promTag;
        }

        public Object getPromTitle() {
            return promTitle;
        }

        public void setPromTitle(Object promTitle) {
            this.promTitle = promTitle;
        }

        public Object getProvinceCode() {
            return provinceCode;
        }

        public void setProvinceCode(Object provinceCode) {
            this.provinceCode = provinceCode;
        }

        public Object getProvinceName() {
            return provinceName;
        }

        public void setProvinceName(Object provinceName) {
            this.provinceName = provinceName;
        }

        public Object getRegionCode() {
            return regionCode;
        }

        public void setRegionCode(Object regionCode) {
            this.regionCode = regionCode;
        }

        public Object getRegionName() {
            return regionName;
        }

        public void setRegionName(Object regionName) {
            this.regionName = regionName;
        }

        public Object getRent() {
            return rent;
        }

        public void setRent(Object rent) {
            this.rent = rent;
        }

        public Object getSelfDelivery() {
            return selfDelivery;
        }

        public void setSelfDelivery(Object selfDelivery) {
            this.selfDelivery = selfDelivery;
        }

        public Object getServerIp() {
            return serverIp;
        }

        public void setServerIp(Object serverIp) {
            this.serverIp = serverIp;
        }

        public Object getServiceType() {
            return serviceType;
        }

        public void setServiceType(Object serviceType) {
            this.serviceType = serviceType;
        }

        public String getShortDesc() {
            return shortDesc;
        }

        public void setShortDesc(String shortDesc) {
            this.shortDesc = shortDesc;
        }

        public Object getShortDescLan2() {
            return shortDescLan2;
        }

        public void setShortDescLan2(Object shortDescLan2) {
            this.shortDescLan2 = shortDescLan2;
        }

        public Object getShotDesc() {
            return shotDesc;
        }

        public void setShotDesc(Object shotDesc) {
            this.shotDesc = shotDesc;
        }

        public Object getShowDeliveryPeriod() {
            return showDeliveryPeriod;
        }

        public void setShowDeliveryPeriod(Object showDeliveryPeriod) {
            this.showDeliveryPeriod = showDeliveryPeriod;
        }

        public Object getSignUrl() {
            return signUrl;
        }

        public void setSignUrl(Object signUrl) {
            this.signUrl = signUrl;
        }

        public Object getStaffNums() {
            return staffNums;
        }

        public void setStaffNums(Object staffNums) {
            this.staffNums = staffNums;
        }

        public Object getStatus() {
            return status;
        }

        public void setStatus(Object status) {
            this.status = status;
        }

        public Object getStorageCapacity() {
            return storageCapacity;
        }

        public void setStorageCapacity(Object storageCapacity) {
            this.storageCapacity = storageCapacity;
        }

        public Object getStorageCapacityUnits() {
            return storageCapacityUnits;
        }

        public void setStorageCapacityUnits(Object storageCapacityUnits) {
            this.storageCapacityUnits = storageCapacityUnits;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public String getStoreOnlineType() {
            return storeOnlineType;
        }

        public void setStoreOnlineType(String storeOnlineType) {
            this.storeOnlineType = storeOnlineType;
        }

        public String getStoreSign() {
            return storeSign;
        }

        public void setStoreSign(String storeSign) {
            this.storeSign = storeSign;
        }

        public String getStoreStatus() {
            return storeStatus;
        }

        public void setStoreStatus(String storeStatus) {
            this.storeStatus = storeStatus;
        }

        public String getStoreStatusStr() {
            return storeStatusStr;
        }

        public void setStoreStatusStr(String storeStatusStr) {
            this.storeStatusStr = storeStatusStr;
        }

        public Object getStoreType() {
            return storeType;
        }

        public void setStoreType(Object storeType) {
            this.storeType = storeType;
        }

        public int getSupportInvoice() {
            return supportInvoice;
        }

        public void setSupportInvoice(int supportInvoice) {
            this.supportInvoice = supportInvoice;
        }

        public String getTelPhone1() {
            return telPhone1;
        }

        public void setTelPhone1(String telPhone1) {
            this.telPhone1 = telPhone1;
        }

        public String getTelPhone2() {
            return telPhone2;
        }

        public void setTelPhone2(String telPhone2) {
            this.telPhone2 = telPhone2;
        }

        public String getTelPhone3() {
            return telPhone3;
        }

        public void setTelPhone3(String telPhone3) {
            this.telPhone3 = telPhone3;
        }

        public int getTriggerAfterMinutes() {
            return triggerAfterMinutes;
        }

        public void setTriggerAfterMinutes(int triggerAfterMinutes) {
            this.triggerAfterMinutes = triggerAfterMinutes;
        }

        public int getTypeOfOperation() {
            return typeOfOperation;
        }

        public void setTypeOfOperation(int typeOfOperation) {
            this.typeOfOperation = typeOfOperation;
        }

        public Object getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Object updateTime) {
            this.updateTime = updateTime;
        }

        public Object getUpdateTimeDb() {
            return updateTimeDb;
        }

        public void setUpdateTimeDb(Object updateTimeDb) {
            this.updateTimeDb = updateTimeDb;
        }

        public Object getUpdateUserIp() {
            return updateUserIp;
        }

        public void setUpdateUserIp(Object updateUserIp) {
            this.updateUserIp = updateUserIp;
        }

        public Object getUpdateUserMac() {
            return updateUserMac;
        }

        public void setUpdateUserMac(Object updateUserMac) {
            this.updateUserMac = updateUserMac;
        }

        public Object getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUserid(Object updateUserid) {
            this.updateUserid = updateUserid;
        }

        public Object getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateUsername(Object updateUsername) {
            this.updateUsername = updateUsername;
        }

        public int getVersionNo() {
            return versionNo;
        }

        public void setVersionNo(int versionNo) {
            this.versionNo = versionNo;
        }

        public Object getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(Object warehouseId) {
            this.warehouseId = warehouseId;
        }

        public Object getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(Object warehouseName) {
            this.warehouseName = warehouseName;
        }

        public Object getWeChatQrCodeUrl() {
            return weChatQrCodeUrl;
        }

        public void setWeChatQrCodeUrl(Object weChatQrCodeUrl) {
            this.weChatQrCodeUrl = weChatQrCodeUrl;
        }

        public Object getWeightNo() {
            return weightNo;
        }

        public void setWeightNo(Object weightNo) {
            this.weightNo = weightNo;
        }

        public List<DistributionInfoArrayBean> getDistributionInfoArray() {
            return distributionInfoArray;
        }

        public void setDistributionInfoArray(List<DistributionInfoArrayBean> distributionInfoArray) {
            this.distributionInfoArray = distributionInfoArray;
        }

        public List<StoreCalendarVOListBean> getStoreCalendarVOList() {
            return storeCalendarVOList;
        }

        public void setStoreCalendarVOList(List<StoreCalendarVOListBean> storeCalendarVOList) {
            this.storeCalendarVOList = storeCalendarVOList;
        }


        public static class DistributionInfoArrayBean {
            /**
             * distributionCode : 22
             * distributionName : 外卖配送
             * isNeedDeliveryFee : 1
             */

            private String distributionCode;
            private String distributionName;
            private String isNeedDeliveryFee;

            public String getDistributionCode() {
                return distributionCode;
            }

            public void setDistributionCode(String distributionCode) {
                this.distributionCode = distributionCode;
            }

            public String getDistributionName() {
                return distributionName;
            }

            public void setDistributionName(String distributionName) {
                this.distributionName = distributionName;
            }

            public String getIsNeedDeliveryFee() {
                return isNeedDeliveryFee;
            }

            public void setIsNeedDeliveryFee(String isNeedDeliveryFee) {
                this.isNeedDeliveryFee = isNeedDeliveryFee;
            }
        }

        public static class StoreCalendarVOListBean {
            /**
             * effectiveTimeList : [{"beginTime":"08:00:00","endTime":"18:00:00"}]
             * orgId : null
             * showType : 2
             * timeType : 1
             * type : 1
             * week : 1
             */

            private Object orgId;
            private int showType;
            private int timeType;
            private int type;
            private int week;
            private List<EffectiveTimeListBean> effectiveTimeList;

            public Object getOrgId() {
                return orgId;
            }

            public void setOrgId(Object orgId) {
                this.orgId = orgId;
            }

            public int getShowType() {
                return showType;
            }

            public void setShowType(int showType) {
                this.showType = showType;
            }

            public int getTimeType() {
                return timeType;
            }

            public void setTimeType(int timeType) {
                this.timeType = timeType;
            }

            public int getType() {
                return type;
            }

            public void setType(int type) {
                this.type = type;
            }

            public int getWeek() {
                return week;
            }

            public void setWeek(int week) {
                this.week = week;
            }

            public List<EffectiveTimeListBean> getEffectiveTimeList() {
                return effectiveTimeList;
            }

            public void setEffectiveTimeList(List<EffectiveTimeListBean> effectiveTimeList) {
                this.effectiveTimeList = effectiveTimeList;
            }

            public static class EffectiveTimeListBean {
                /**
                 * beginTime : 08:00:00
                 * endTime : 18:00:00
                 */

                private String beginTime;
                private String endTime;

                public String getBeginTime() {
                    return beginTime;
                }

                public void setBeginTime(String beginTime) {
                    this.beginTime = beginTime;
                }

                public String getEndTime() {
                    return endTime;
                }

                public void setEndTime(String endTime) {
                    this.endTime = endTime;
                }
            }
        }
    }
}
