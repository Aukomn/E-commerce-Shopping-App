package com.yijiago.ecstore.platform.home.bean;

import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.ShopBean;

import java.util.List;

public class StoreModuleDataBean {

    private List<ListObj> listObj;
    private List<String> navCategoryList;
    private int pageNow;
    private int total;
    private int totalPage;
    public void setListObj(List<ListObj> listObj) {
        this.listObj = listObj;
    }
    public List<ListObj> getListObj() {
        return listObj;
    }

    public void setNavCategoryList(List<String> navCategoryList) {
        this.navCategoryList = navCategoryList;
    }
    public List<String> getNavCategoryList() {
        return navCategoryList;
    }

    public void setPageNow(int pageNow) {
        this.pageNow = pageNow;
    }
    public int getPageNow() {
        return pageNow;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }
    public int getTotalPage() {
        return totalPage;
    }

    public static class ProductOperateType {

        private String bgColor;
        private String fontColor;
        private String iconText;
        private int operateType;
        private String merchantName;
        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }
        public String getBgColor() {
            return bgColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }
        public String getFontColor() {
            return fontColor;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }
        public String getIconText() {
            return iconText;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }
        public int getOperateType() {
            return operateType;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }
        public String getMerchantName() {
            return merchantName;
        }

    }

    public static class ListObj {

        private String channelCode;
        private long companyId;
        private long createTime;
        private String createUserid;
        private String createUsername;
        private String distance;
        private boolean exist;
        private long id;
        private int isDeleted;
        private String logoUrl;
        private long merchantId;
        private String merchantName;
        private String merchantRate;
        private double minDeliveryAmount;
        private long moduleId;
        private String monthSalesOrderNum;
        private String multipleArea;
        private List<PromotionIcon> promotionIconList;
        private List<CouponItemBean> couponItemList;
        private double shippingAmount;
        private int sortValue;
        private String storeCode;
        private long storeId;
        private String storeName;
        private String storeSign;
        private String storeType;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        private int versionNo;
        private ProductOperateType productOperateType;
        private int rating;
        private boolean isOpen;//店铺营业状态

        private int inStoreFlag;//为0就是普通模式，为1是进店模式

        private int businessState;//为1是支持预定

        private long nowTime;//服务器时间

        private List<BusinessTime> effectiveTime;//自定义营业时间(BusinessTime类型)

        public List<BusinessTime> getEffectiveTime() {
            return effectiveTime;
        }

        public void setEffectiveTime(List<BusinessTime> effectiveTime) {
            this.effectiveTime = effectiveTime;
        }

        public void setNowTime(long nowTime) {
            this.nowTime = nowTime;
        }

        public long getNowTime() {
            return nowTime;
        }

        public void setBusinessState(int businessState) {
            this.businessState = businessState;
        }

        public int getBusinessState() {
            return businessState;
        }

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public boolean getIsOpen() {
            return isOpen;
        }

        public void setIsOpe(boolean isOpen) {
            this.isOpen = isOpen;
        }

        public void setRating(int rating) {
            this.rating = rating;
        }
        public int getRating() {
            return rating;
        }

        public void setProductOperateType(ProductOperateType productOperateType) {
            this.productOperateType = productOperateType;
        }
        public ProductOperateType getProductOperateType() {
            return productOperateType;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
        public String getChannelCode() {
            return channelCode;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }
        public long getCompanyId() {
            return companyId;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }
        public long getCreateTime() {
            return createTime;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }
        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }
        public String getCreateUsername() {
            return createUsername;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }
        public String getDistance() {
            return distance;
        }

        public void setExist(boolean exist) {
            this.exist = exist;
        }
        public boolean getExist() {
            return exist;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }
        public int getIsDeleted() {
            return isDeleted;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }
        public String getLogoUrl() {
            return logoUrl;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }
        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantRate(String merchantRate) {
            this.merchantRate = merchantRate;
        }
        public String getMerchantRate() {
            return merchantRate;
        }

        public void setMinDeliveryAmount(double minDeliveryAmount) {
            this.minDeliveryAmount = minDeliveryAmount;
        }
        public double getMinDeliveryAmount() {
            return minDeliveryAmount;
        }

        public void setModuleId(long moduleId) {
            this.moduleId = moduleId;
        }
        public long getModuleId() {
            return moduleId;
        }

        public void setMonthSalesOrderNum(String monthSalesOrderNum) {
            this.monthSalesOrderNum = monthSalesOrderNum;
        }
        public String getMonthSalesOrderNum() {
            return monthSalesOrderNum;
        }

        public void setMultipleArea(String multipleArea) {
            this.multipleArea = multipleArea;
        }
        public String getMultipleArea() {
            return multipleArea;
        }

        public void setPromotionIconList(List<PromotionIcon> promotionIconList) {
            this.promotionIconList = promotionIconList;
        }
        public List<PromotionIcon> getPromotionIconList() {
            return promotionIconList;
        }

        public void setCouponItemList(List<CouponItemBean> couponItemList) {
            this.couponItemList = couponItemList;
        }
        public List<CouponItemBean> getCouponItemList() {
            return couponItemList;
        }

        public void setShippingAmount(double shippingAmount) {
            this.shippingAmount = shippingAmount;
        }
        public double getShippingAmount() {
            return shippingAmount;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }
        public int getSortValue() {
            return sortValue;
        }

        public void setStoreCode(String storeCode) {
            this.storeCode = storeCode;
        }
        public String getStoreCode() {
            return storeCode;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }
        public String getStoreName() {
            return storeName;
        }

        public void setStoreSign(String storeSign) {
            this.storeSign = storeSign;
        }
        public String getStoreSign() {
            return storeSign;
        }

        public void setStoreType(String storeType) {
            this.storeType = storeType;
        }
        public String getStoreType() {
            return storeType;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }
        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateUserid(String updateUserid) {
            this.updateUserid = updateUserid;
        }
        public String getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }
        public String getUpdateUsername() {
            return updateUsername;
        }

        public void setVersionNo(int versionNo) {
            this.versionNo = versionNo;
        }
        public int getVersionNo() {
            return versionNo;
        }

    }

}
