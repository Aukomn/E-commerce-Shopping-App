package cn.walmart.app.wemother.search.bean;

import cn.walmart.app.wemother.coupon.bean.CouponItemBean;
import cn.walmart.app.wemother.shop.shopdetails.bean.PromotionIcon;

import java.util.List;

public class ShopBean {
    public boolean isExpandAll = false;
    private long orgId;//商家id
    private String logo;//商家logo
    private String merchantShopName;//商家名称
    private String signboardPic;//门店招牌Url
    private String address;//详细地址-含省市区
    private String awayFrom;//相对距离 单位米
    private String linkMan;//联系人
    private String phone;//手机号
    private String licenseUrl;//营业执照Url
    private int businessState;//营业状态：0，未营业；1，营业中
    private int businessType;//营业类型，1，自定义；2，全天；3，歇业
    private List<BusinessTime> effectiveTime;//自定义营业时间(BusinessTime类型)
    private long storeCoverageId;//店铺配送地理围栏id
    private double minPrice;//起送价
    private int storeStatus = 1;//店铺状态，0停用，1营业中，2休息
    private List<GoodsSearchBean.ProductList> productList;//店铺商品对象列表
    private String operateType;//店铺经营类型  0到家商家，1实物类商家，2跨境购商家，3服务类商家，4全平台，5联盛团
    private String merchantRate = "0";//店铺评分
    private long monthSalesOrderNum;//店铺月售
    private String consumptionPerPerson;//人均消费
    private List<BusinessBean> businessDistricts;//商圈列表
    private List<IconBean> icons;//前缀标签icon列表
    private long storeId;
    private String announcement;
    private double longitude;
    private double latitude;
    private long parentId;
    private String orderVolume;
    private String storeName;
    private double distributionPrice;
    private long nowTime;//服务器时间
    public void setNowTime(long nowTime) {
        this.nowTime = nowTime;
    }

    public long getNowTime() {
        return nowTime;
    }

    //add by lichao
    private List<PromotionIcon> promotionIconList;//促销标签
    private List<CouponItemBean> couponItemList;//券标签
    private boolean isOpen;//店铺营业状态

    private int inStoreFlag;//为0就是普通模式，为1是进店模式

    private int storeNewType;

    public void setStoreNewType(int storeNewType) {
        this.storeNewType = storeNewType;
    }

    public int getStoreNewType() {
        return storeNewType;
    }

    public void setInStoreFlag(int inStoreFlag) {
        this.inStoreFlag = inStoreFlag;
    }

    public int getInStoreFlag() {
        return inStoreFlag;
    }

    public double getDistributionPrice() {
        return distributionPrice;
    }

    public void setDistributionPrice(double distributionPrice) {
        this.distributionPrice = distributionPrice;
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

    public boolean getIsOpen() {
        return isOpen;
    }

    public void setIsOpe(boolean isOpen) {
        this.isOpen = isOpen;
    }


    public long getStoreId() {
        return storeId;
    }

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }

    public String getAnnouncement() {
        return announcement;
    }

    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public long getParentId() {
        return parentId;
    }

    public void setParentId(long parentId) {
        this.parentId = parentId;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getOrderVolume() {
        return orderVolume;
    }

    public void setOrderVolume(String orderVolume) {
        this.orderVolume = orderVolume;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    private String logistics_type;


    public String getLogistics_type() {
        return logistics_type;
    }

    public ShopBean setLogistics_type(String logistics_type) {
        this.logistics_type = logistics_type;
        return this;
    }

    public long getOrgId() {
        return orgId;
    }

    public ShopBean setOrgId(long orgId) {
        this.orgId = orgId;
        return this;
    }

    public String getLogo() {
        return logo;
    }

    public String getMerchantShopName() {
        return merchantShopName;
    }

    public ShopBean setMerchantShopName(String merchantShopName) {
        this.merchantShopName = merchantShopName;
        return this;
    }

    public String getSignboardPic() {
        return signboardPic;
    }

    public ShopBean setSignboardPic(String signboardPic) {
        this.signboardPic = signboardPic;
        return this;
    }

    public String getAddress() {
        return address;
    }

    public ShopBean setAddress(String address) {
        this.address = address;
        return this;
    }

    public String getAwayFrom() {
        return awayFrom;
    }

    public ShopBean setAwayFrom(String awayFrom) {
        this.awayFrom = awayFrom;
        return this;
    }

    public String getLinkMan() {
        return linkMan;
    }

    public ShopBean setLinkMan(String linkMan) {
        this.linkMan = linkMan;
        return this;
    }

    public String getPhone() {
        return phone;
    }

    public ShopBean setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public String getLicenseUrl() {
        return licenseUrl;
    }

    public ShopBean setLicenseUrl(String licenseUrl) {
        this.licenseUrl = licenseUrl;
        return this;
    }

    public int getBusinessState() {
        return businessState;
    }

    public ShopBean setBusinessState(int businessState) {
        this.businessState = businessState;
        return this;
    }

    public int getBusinessType() {
        return businessType;
    }

    public ShopBean setBusinessType(int businessType) {
        this.businessType = businessType;
        return this;
    }

    public List<BusinessTime> getEffectiveTime() {
        return effectiveTime;
    }

    public ShopBean setEffectiveTime(List<BusinessTime> effectiveTime) {
        this.effectiveTime = effectiveTime;
        return this;
    }

    public long getStoreCoverageId() {
        return storeCoverageId;
    }

    public ShopBean setStoreCoverageId(long storeCoverageId) {
        this.storeCoverageId = storeCoverageId;
        return this;
    }

    public double getMinPrice() {
        return minPrice;
    }

    public ShopBean setMinPrice(double minPrice) {
        this.minPrice = minPrice;
        return this;
    }

    public int getStoreStatus() {
        return storeStatus;
    }

    public ShopBean setStoreStatus(int storeStatus) {
        this.storeStatus = storeStatus;
        return this;
    }

    public List<GoodsSearchBean.ProductList> getProductList() {
        return productList;
    }

    public ShopBean setProductList(List<GoodsSearchBean.ProductList> productList) {
        this.productList = productList;
        return this;
    }

    public String getOperateType() {
        return operateType;
    }

    public ShopBean setOperateType(String operateType) {
        this.operateType = operateType;
        return this;
    }

    public String getMerchantRate() {
        return merchantRate;
    }

    public ShopBean setMerchantRate(String merchantRate) {
        this.merchantRate = merchantRate;
        return this;
    }

    public long getMonthSalesOrderNum() {
        return monthSalesOrderNum;
    }

    public ShopBean setMonthSalesOrderNum(long monthSalesOrderNum) {
        this.monthSalesOrderNum = monthSalesOrderNum;
        return this;
    }

    public String getConsumptionPerPerson() {
        return consumptionPerPerson;
    }

    public ShopBean setConsumptionPerPerson(String consumptionPerPerson) {
        this.consumptionPerPerson = consumptionPerPerson;
        return this;
    }

    public List<BusinessBean> getBusinessDistricts() {
        return businessDistricts;
    }

    public ShopBean setBusinessDistricts(List<BusinessBean> businessDistricts) {
        this.businessDistricts = businessDistricts;
        return this;
    }

    public List<IconBean> getIcons() {
        return icons;
    }

    public ShopBean setIcons(List<IconBean> icons) {
        this.icons = icons;
        return this;
    }
}
