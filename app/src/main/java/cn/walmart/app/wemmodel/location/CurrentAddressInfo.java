package cn.walmart.app.wemmodel.location;

import android.text.TextUtils;

import com.amap.api.maps2d.model.LatLng;

import org.json.JSONObject;

import java.io.Serializable;

import cn.walmart.app.wemother.address.model.AddressInfo;
import cn.walmart.app.wemother.address.model.AddressListItem;

//收货地址信息
public class CurrentAddressInfo implements Serializable {

    //是否在服务范围内
    public boolean support;

    public String id_me;

    public String address_me;

    public LatLng latLng_me;

    public String shop_name;

    //手机号
    public String mobile_me;
    /** 顾客收货地址 */
    public AddressInfo deliveryAddressInfo;

    public CurrentAddressInfo() {
    }

    public CurrentAddressInfo(JSONObject object) {
        if (deliveryAddressInfo == null) {
            deliveryAddressInfo = new AddressInfo();
        }
        deliveryAddressInfo.receiverId = object.optLong("addr_id");
        deliveryAddressInfo.userName = object.optString("name");
        deliveryAddressInfo.address = object.optString("addr");
        deliveryAddressInfo.detailAddress = object.optString("unit");
        deliveryAddressInfo.mobile = object.optString("mobile");

        deliveryAddressInfo.latitude = object.optDouble("lat");
        deliveryAddressInfo.longitude = object.optDouble("lng");
        deliveryAddressInfo.sex = object.optInt("sex");

        deliveryAddressInfo.regionName = object.optString("areas");
        deliveryAddressInfo.provinceName = object.optString("provinceName");
        deliveryAddressInfo.provinceCode = object.optString("provinceCode");
        deliveryAddressInfo.cityName = object.optString("cityName");
        deliveryAddressInfo.cityCode = object.optString("cityCode");
        deliveryAddressInfo.regionName = object.optString("regionName");
        deliveryAddressInfo.regionCode = object.optString("regionCode");
    }

    public static CurrentAddressInfo buildCurrentAddressInfo(AddressListItem addressListItem) {
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = AddressInfo.buildAddressInfo(addressListItem);
        return currentAddressInfo;
    }

    public static CurrentAddressInfo buildCurrentAddressInfo(AddressInfo addressInfo) {
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = addressInfo;
        return currentAddressInfo;
    }

    public void setId_me(String id_me) {
        if (TextUtils.isEmpty(id_me)) {
            id_me = "";
        }
        this.id_me = id_me;
    }

    public void setAddress_me(String address_me) {
        if (TextUtils.isEmpty(address_me)) {
            address_me = "";
        }
        this.address_me = address_me;
    }

    public void setLatLng_me(LatLng latLng_me) {
        this.latLng_me = latLng_me;
    }

    public void setShop_name(String shop_name) {
        if (TextUtils.isEmpty(shop_name)) {
            shop_name = "";
        }
        this.shop_name = shop_name;
    }

    public void setMobile_me(String mobile_me) {
        if (TextUtils.isEmpty(mobile_me)) {
            mobile_me = "";
        }
        this.mobile_me = mobile_me;
    }
}
