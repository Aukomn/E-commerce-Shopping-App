package com.yijiago.ecstore.platform.search.bean;

public class BusinessBean {
    private String id;
    private String name;//商圈名称
    private String regionName;//区域
    private String cityName;

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getId() {
        return id;
    }

    public BusinessBean setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public BusinessBean setName(String name) {
        this.name = name;
        return this;
    }
}
