package cn.walmart.app.wemother.address.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.amap.api.maps2d.model.LatLng;

import timber.log.Timber;

//收货地址信息
public class AddressInfo implements Parcelable {

    //省份名称
    public String provinceName;
    //城市名称
    public String cityName;
    //区域名称
    public String regionName;
    //省份编码
    public String provinceCode;
    //城市编码
    public String cityCode;
    //区域编码
    public String regionCode;

    //地址title
    public String address;
    //详情地址
    public String detailAddress;
    //上传传exactAddress，后台返回用exactAddressNew
    public String exactAddress;
    public String exactAddressNew;

    //经纬度
    public double latitude;
    public double longitude;

    //收货人名称
    public String userName;

    //性别
    public int sex;

    //手机号
    public String mobile;

    //1默认地址,0非默认地址
    public int isDefault;

    public long receiverId;
    /** 地址标签 */
    public String addressLabel;

    public AddressInfo() {
    }

    //性别字符串
    public String getSexString() {
        return sex == 0 ? "女士" : "先生";
    }

    //性别字符串
    public boolean getIsChecked() {
        return isDefault == 1;
    }

    public LatLng getLatLng() {
        return new LatLng(latitude, longitude);
    }


    @Override
    public int describeContents() {
        return 0;
    }

    public static AddressInfo buildAddressInfo(AddressListItem info) {
        AddressInfo addressInfo = new AddressInfo();
        try {
            addressInfo.receiverId = Long.parseLong(info.getId());
        } catch (NumberFormatException e) {
            Timber.e(e, e.getMessage());
        }
        addressInfo.userName = info.getUserName();
        addressInfo.address = info.getDetailAddress();
        addressInfo.detailAddress = info.getDetailAddress();
        addressInfo.exactAddress = info.getExactAddress();
        addressInfo.exactAddressNew = info.getExactAddressNew();
        addressInfo.mobile = info.getMobile();
        addressInfo.isDefault = info.getIsDefault();
        addressInfo.latitude = info.getLatitude();
        addressInfo.longitude = info.getLongitude();
        addressInfo.provinceName = info.getProvinceName();
        addressInfo.cityName = info.getCityName();
        addressInfo.regionName = info.getRegionName();
        addressInfo.provinceCode = info.getProvinceCode();
        addressInfo.cityCode = info.getCityCode();
        addressInfo.regionCode = info.getRegionCode();
        addressInfo.sex = "1".equals(info.getSex()) ? 1 : 0;
        addressInfo.addressLabel = info.getAddressLabel();
        return addressInfo;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.provinceName);
        dest.writeString(this.cityName);
        dest.writeString(this.regionName);
        dest.writeString(this.provinceCode);
        dest.writeString(this.cityCode);
        dest.writeString(this.regionCode);
        dest.writeString(this.address);
        dest.writeString(this.detailAddress);
        dest.writeString(this.userName);
        dest.writeDouble(this.latitude);
        dest.writeDouble(this.longitude);
        dest.writeInt(this.sex);
        dest.writeString(this.mobile);
        dest.writeInt(this.isDefault);
        dest.writeLong(this.receiverId);
        dest.writeString(this.addressLabel);
    }

    protected AddressInfo(Parcel in) {
        this.provinceName = in.readString();
        this.cityName = in.readString();
        this.regionName = in.readString();
        this.provinceCode = in.readString();
        this.cityCode = in.readString();
        this.regionCode = in.readString();
        this.address = in.readString();
        this.detailAddress = in.readString();
        this.userName = in.readString();
        this.latitude = in.readDouble();
        this.longitude = in.readDouble();
        this.sex = in.readInt();
        this.mobile = in.readString();
        this.isDefault = in.readInt();
        this.receiverId = in.readLong();
        this.addressLabel = in.readString();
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

}
