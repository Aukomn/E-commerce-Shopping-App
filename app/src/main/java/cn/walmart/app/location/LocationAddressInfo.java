package cn.walmart.app.location;

import com.amap.api.maps2d.model.LatLng;

//当前定位地址信息
public class LocationAddressInfo {

    public LocationAddressInfo(boolean autoLocation) {
        this.autoLocation = autoLocation;
    }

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
    //当前省名称
    public String provinceName;
    //当前省code
    public String provinceCode;
    //当前市名称
    public String cityName;
    //当前市code
    public String cityCode;
    /** 自动定位的数据 */
    public boolean autoLocation;
    //默认1059店定位
    public boolean isDefault;

    public static LocationAddressInfo buildDefault() {
        //默认1059店定位
        LocationAddressInfo locationAddressInfo = new LocationAddressInfo(true);
        locationAddressInfo.address = "沃尔玛(香蜜湖店)";
        locationAddressInfo.latLng = new LatLng(22.554403, 114.031874);
        locationAddressInfo.error = LocationManager.ERROR_NOT;
        locationAddressInfo.areaCode = "440304";
        locationAddressInfo.areaName = "福田区";
        locationAddressInfo.mCity = "深圳市";
        locationAddressInfo.cityCode = "440300";
        locationAddressInfo.provinceCode = "440000";
        locationAddressInfo.provinceName = "广东省";
        locationAddressInfo.isDefault = true;
        return locationAddressInfo;
    }

}
