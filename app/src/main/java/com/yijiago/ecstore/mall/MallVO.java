package com.yijiago.ecstore.mall;

/**
 * 商圈列表
 */
public class MallVO {

    private int cityCode;
    private String cityName;
    private double distance;
    private long id;
    private long pageId;
    private double latitude;
    private int listSort;
    private double longitude;
    private String name;
    private int provinceCode;
    private String provinceName;
    private int regionCode;
    private String regionName;
    private String remark;
    private int status;
    private String tradeAreaBackgroundImg;

    public boolean isOpening() {
        return !"0".equals(getStatus());
    }

    public int getCityCode() {
        return cityCode;
    }

    public void setCityCode(int cityCode) {
        this.cityCode = cityCode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPageId() {
        return pageId;
    }

    public void setPageId(long pageId) {
        this.pageId = pageId;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public int getListSort() {
        return listSort;
    }

    public void setListSort(int listSort) {
        this.listSort = listSort;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(int provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public int getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(int regionCode) {
        this.regionCode = regionCode;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTradeAreaBackgroundImg() {
        return tradeAreaBackgroundImg;
    }

    public void setTradeAreaBackgroundImg(String tradeAreaBackgroundImg) {
        this.tradeAreaBackgroundImg = tradeAreaBackgroundImg;
    }
}
