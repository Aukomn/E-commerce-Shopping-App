package cn.walmart.app.wemmodel.location;

import android.text.TextUtils;

import com.amap.api.maps2d.model.LatLng;

import cn.walmart.app.wemother.LocationManager;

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
    //当前省名称
    public String provinceName;
    //当前市名称
    public String cityName;
    /** 自动定位的数据 */
    public boolean autoLocation;
    //默认1059店定位
    public boolean isDefault;
    /** 临时缓存时间 */
    public long cacheTime;

    public static LocationAddressInfo buildDefault() {
        //默认1059店定位
        LocationAddressInfo locationAddressInfo = new LocationAddressInfo(true);
        locationAddressInfo.address = "沃尔玛(香蜜湖店)";
        locationAddressInfo.latLng = new LatLng(22.554403, 114.031874);
        locationAddressInfo.error = LocationManager.ERROR_NOT;
        locationAddressInfo.areaCode = "440304";
        locationAddressInfo.areaName = "福田区";
        locationAddressInfo.cityName = "深圳市";
        locationAddressInfo.provinceName = "广东省";
        locationAddressInfo.isDefault = true;
        return locationAddressInfo;
    }

    /** 省份code从区域code中截取前四位,后面补00 */
    public String getCityCode() {
        if (TextUtils.isEmpty(areaCode) || areaCode.length() < 6) return "";
        return areaCode.substring(0, 4) + "00";
    }

    /** 省份code从区域code中截取前两位,后面补0000 */
    public String getProvinceCode() {
        if (TextUtils.isEmpty(areaCode) || areaCode.length() < 6) return "";
        return areaCode.substring(0, 2) + "0000";
    }


}
