package cn.walmart.app.wemorder.order.aftersales.bean;


public class StoreInfoBean {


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

        private Object shortDesc;

        private String storeType;

        private String storeName;

        private Object storeSign;

        private Long orgId;

        private String logoUrl;

        private Object announcement;

        private Object brandNameList;

        private Integer favoriteNum;

        private Object favoriteNumStr;

        private Integer isFavorite;

        private Object singleTagList;

        private Object optionTagList;

        private Object rate;

        private Object storeProductRate;

        private Object storeProductRateFlag;

        private Object storeLogisticsRate;

        private Object storeLogisticsRateFlag;

        private Object storeServiceRate;

        private Object storeServiceRateFlag;

        private Long merchantId;

        private Object countryCode;

        private Object countryName;

        private Integer provinceCode;

        private String provinceName;

        private Integer cityCode;

        private String cityName;

        private Integer regionCode;

        private String regionName;

        private String detailAddress;

        private Double longitude;

        private Double latitude;

        private Object distance;

        private Object addressTagProvince;

        private Object addressTagCity;

        private Object addressTagDistrict;

        private Object addressTagStreet;

        private Object addressTagAddress;

        private String contactMobileNo;

        public Object getShortDesc() {
            return shortDesc;
        }

        public void setShortDesc(Object shortDesc) {
            this.shortDesc = shortDesc;
        }

        public String getStoreType() {
            return storeType;
        }

        public void setStoreType(String storeType) {
            this.storeType = storeType;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public Object getStoreSign() {
            return storeSign;
        }

        public void setStoreSign(Object storeSign) {
            this.storeSign = storeSign;
        }

        public Long getOrgId() {
            return orgId;
        }

        public void setOrgId(Long orgId) {
            this.orgId = orgId;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public Object getAnnouncement() {
            return announcement;
        }

        public void setAnnouncement(Object announcement) {
            this.announcement = announcement;
        }

        public Object getBrandNameList() {
            return brandNameList;
        }

        public void setBrandNameList(Object brandNameList) {
            this.brandNameList = brandNameList;
        }

        public Integer getFavoriteNum() {
            return favoriteNum;
        }

        public void setFavoriteNum(Integer favoriteNum) {
            this.favoriteNum = favoriteNum;
        }

        public Object getFavoriteNumStr() {
            return favoriteNumStr;
        }

        public void setFavoriteNumStr(Object favoriteNumStr) {
            this.favoriteNumStr = favoriteNumStr;
        }

        public Integer getIsFavorite() {
            return isFavorite;
        }

        public void setIsFavorite(Integer isFavorite) {
            this.isFavorite = isFavorite;
        }

        public Object getSingleTagList() {
            return singleTagList;
        }

        public void setSingleTagList(Object singleTagList) {
            this.singleTagList = singleTagList;
        }

        public Object getOptionTagList() {
            return optionTagList;
        }

        public void setOptionTagList(Object optionTagList) {
            this.optionTagList = optionTagList;
        }

        public Object getRate() {
            return rate;
        }

        public void setRate(Object rate) {
            this.rate = rate;
        }

        public Object getStoreProductRate() {
            return storeProductRate;
        }

        public void setStoreProductRate(Object storeProductRate) {
            this.storeProductRate = storeProductRate;
        }

        public Object getStoreProductRateFlag() {
            return storeProductRateFlag;
        }

        public void setStoreProductRateFlag(Object storeProductRateFlag) {
            this.storeProductRateFlag = storeProductRateFlag;
        }

        public Object getStoreLogisticsRate() {
            return storeLogisticsRate;
        }

        public void setStoreLogisticsRate(Object storeLogisticsRate) {
            this.storeLogisticsRate = storeLogisticsRate;
        }

        public Object getStoreLogisticsRateFlag() {
            return storeLogisticsRateFlag;
        }

        public void setStoreLogisticsRateFlag(Object storeLogisticsRateFlag) {
            this.storeLogisticsRateFlag = storeLogisticsRateFlag;
        }

        public Object getStoreServiceRate() {
            return storeServiceRate;
        }

        public void setStoreServiceRate(Object storeServiceRate) {
            this.storeServiceRate = storeServiceRate;
        }

        public Object getStoreServiceRateFlag() {
            return storeServiceRateFlag;
        }

        public void setStoreServiceRateFlag(Object storeServiceRateFlag) {
            this.storeServiceRateFlag = storeServiceRateFlag;
        }

        public Long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(Long merchantId) {
            this.merchantId = merchantId;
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

        public Integer getProvinceCode() {
            return provinceCode;
        }

        public void setProvinceCode(Integer provinceCode) {
            this.provinceCode = provinceCode;
        }

        public String getProvinceName() {
            return provinceName;
        }

        public void setProvinceName(String provinceName) {
            this.provinceName = provinceName;
        }

        public Integer getCityCode() {
            return cityCode;
        }

        public void setCityCode(Integer cityCode) {
            this.cityCode = cityCode;
        }

        public String getCityName() {
            return cityName;
        }

        public void setCityName(String cityName) {
            this.cityName = cityName;
        }

        public Integer getRegionCode() {
            return regionCode;
        }

        public void setRegionCode(Integer regionCode) {
            this.regionCode = regionCode;
        }

        public String getRegionName() {
            return regionName;
        }

        public void setRegionName(String regionName) {
            this.regionName = regionName;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        public Double getLatitude() {
            return latitude;
        }

        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        public Object getDistance() {
            return distance;
        }

        public void setDistance(Object distance) {
            this.distance = distance;
        }

        public Object getAddressTagProvince() {
            return addressTagProvince;
        }

        public void setAddressTagProvince(Object addressTagProvince) {
            this.addressTagProvince = addressTagProvince;
        }

        public Object getAddressTagCity() {
            return addressTagCity;
        }

        public void setAddressTagCity(Object addressTagCity) {
            this.addressTagCity = addressTagCity;
        }

        public Object getAddressTagDistrict() {
            return addressTagDistrict;
        }

        public void setAddressTagDistrict(Object addressTagDistrict) {
            this.addressTagDistrict = addressTagDistrict;
        }

        public Object getAddressTagStreet() {
            return addressTagStreet;
        }

        public void setAddressTagStreet(Object addressTagStreet) {
            this.addressTagStreet = addressTagStreet;
        }

        public Object getAddressTagAddress() {
            return addressTagAddress;
        }

        public void setAddressTagAddress(Object addressTagAddress) {
            this.addressTagAddress = addressTagAddress;
        }

        public String getContactMobileNo() {
            return contactMobileNo;
        }

        public void setContactMobileNo(String contactMobileNo) {
            this.contactMobileNo = contactMobileNo;
        }
    }
}
