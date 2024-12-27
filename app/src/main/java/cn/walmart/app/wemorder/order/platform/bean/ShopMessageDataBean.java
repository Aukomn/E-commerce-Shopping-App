package cn.walmart.app.wemorder.order.platform.bean;

public class ShopMessageDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public Object shortDesc;
        public String storeType;
        public String storeName;
        public Object storeSign;
        public long orgId;
        public String logoUrl;
        public Object announcement;
        public Object brandNameList;
        public int favoriteNum;
        public Object favoriteNumStr;
        public int isFavorite;
        public Object singleTagList;
        public Object optionTagList;
        public double rate;
        public double storeProductRate;
        public String storeProductRateFlag;
        public double storeLogisticsRate;
        public String storeLogisticsRateFlag;
        public double storeServiceRate;
        public String storeServiceRateFlag;
        public long merchantId;
        public Object countryCode;
        public Object countryName;
        public int provinceCode;
        public String provinceName;
        public int cityCode;
        public String cityName;
        public int regionCode;
        public String regionName;
        public String detailAddress;
        public double longitude;
        public double latitude;
        public Object distance;
        public String contactMobileNo;
        public Object addressTagProvince;
        public Object addressTagCity;
        public Object addressTagDistrict;
        public Object addressTagStreet;
        public Object addressTagAddress;
    }
}
