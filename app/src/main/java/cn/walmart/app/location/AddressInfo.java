package cn.walmart.app.location;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import com.amap.api.maps2d.model.LatLng;

import org.json.JSONObject;

//收货地址信息
public class AddressInfo implements Parcelable {

    //是否在服务范围内
    public boolean support;

    //id
    public String id;
    public String id_me;

    //地址
    public String address;
    public String address_me;

    //地区
    public String area;

    //经纬度
    public LatLng latLng;
    public LatLng latLng_me;

    //收货人名称
    public String name;
    public String shop_name;

    //性别
    public int sex;

    //手机号
    public String mobile;
    public String mobile_me;

    //门牌号 单元
    public String number;

    //当前省名称
    public String provinceName;
    //当前省code
    public String provinceCode;
    //当前市名称
    public String cityName;
    //当前市code
    public String cityCode;
    //当前区名称
    public String regionName;
    //当前区code
    public String regionCode;


    public AddressInfo() {
    }

    public AddressInfo(JSONObject object) {
        id = object.optString("addr_id");
        name = object.optString("name");
        address = object.optString("addr");
        number = object.optString("unit");
        mobile = object.optString("mobile");

        latLng = new LatLng(object.optDouble("lat"), object.optDouble("lng"));
        sex = object.optInt("sex");

        area = object.optString("areas");
        provinceName = object.optString("provinceName");
        provinceCode = object.optString("provinceCode");
        cityName = object.optString("cityName");
        cityCode = object.optString("cityCode");
        regionName = object.optString("regionName");
        regionCode = object.optString("regionCode");
    }

    //性别字符串
    public String getSexString() {
        return sex == 0 ? "女士" : "先生";
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.support ? (byte) 1 : (byte) 0);
        dest.writeString(this.id);
        dest.writeString(this.id_me);
        dest.writeString(this.address);
        dest.writeString(this.address_me);
        dest.writeString(this.area);
        dest.writeParcelable(this.latLng, flags);
        dest.writeParcelable(this.latLng_me, flags + 1);
        dest.writeString(this.name);
        dest.writeString(this.shop_name);
        dest.writeInt(this.sex);
        dest.writeString(this.mobile);
        dest.writeString(this.mobile_me);
        dest.writeString(this.number);
    }

    protected AddressInfo(Parcel in) {
        this.support = in.readByte() != 0;
        this.id = in.readString();
        this.id_me = in.readString();
        this.address = in.readString();
        this.address_me = in.readString();
        this.area = in.readString();
        this.latLng = in.readParcelable(LatLng.class.getClassLoader());
        this.latLng_me = in.readParcelable(LatLng.class.getClassLoader());
        this.name = in.readString();
        this.shop_name = in.readString();
        this.sex = in.readInt();
        this.mobile = in.readString();
        this.mobile_me = in.readString();
        this.number = in.readString();
    }

    public static final Creator<AddressInfo> CREATOR = new Creator<AddressInfo>() {
        @Override
        public AddressInfo createFromParcel(Parcel source) {
            return new AddressInfo(source);
        }

        @Override
        public AddressInfo[] newArray(int size) {
            return new AddressInfo[size];
        }
    };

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
