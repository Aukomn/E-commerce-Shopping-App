package com.yijiago.ecstore.location;

import com.amap.api.maps2d.model.LatLng;

//当前定位地址信息
public class LocationAddressInfo {

    ///当前位置
    public LatLng latLng;

    //当前地址
    public String address;

    //当前错误
    public int error;

    //当前区号
    public String areaCode;

    //当前区域名称
    public String areaName;

    public String mCity;
}
