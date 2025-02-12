package cn.walmart.app.wemother.address.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public class AddressListItem implements Parcelable, PopTextBean {

    //是否在服务范围内
    public boolean support;

    private String addressLabel;
    private String channelCode;
    private String cityCode;
    private String cityName;
    private String clientVersionno;
    private String companyId;
    private String countryCode;
    private String countryName;
    private String createTime;
    private String createUserid;
    private String createUserip;
    private String createUsermac;
    private String createUsername;
    private String detailAddress;
    private String exactAddress;
    private String exactAddressNew;
    private String id;
    private String identityCardNumber;
    //1 在配送范围内，其他超出配送范围
    private String isAvailable;
    private int isDefault;
    private String isDeleted;
    private double latitude;
    private double longitude;
    private String mobile;
    private String otherContact;
    private String provinceCode;
    private String provinceName;
    private String regionCode;
    private String regionName;
    private String sex;
    private String updateTime;
    private String updateUserid;
    private String updateUserip;
    private String updateUsermac;
    private String updateUsername;
    private String useTime;
    private long userId;
    private String userName;
    private String versionNo;

    public void setAddressLabel(String addressLabel) {
        this.addressLabel = addressLabel;
    }

    public String getAddressLabel() {
        return addressLabel;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }

    public String getCityCode() {
        return cityCode;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setClientVersionno(String clientVersionno) {
        this.clientVersionno = clientVersionno;
    }

    public String getClientVersionno() {
        return clientVersionno;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateUserid(String createUserid) {
        this.createUserid = createUserid;
    }

    public String getCreateUserid() {
        return createUserid;
    }

    public void setCreateUserip(String createUserip) {
        this.createUserip = createUserip;
    }

    public String getCreateUserip() {
        return createUserip;
    }

    public void setCreateUsermac(String createUsermac) {
        this.createUsermac = createUsermac;
    }

    public String getCreateUsermac() {
        return createUsermac;
    }

    public void setCreateUsername(String createUsername) {
        this.createUsername = createUsername;
    }

    public String getCreateUsername() {
        return createUsername;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setExactAddress(String exactAddress) {
        this.exactAddress = exactAddress;
    }

    public String getExactAddress() {
        return exactAddress;
    }

    public String getExactAddressNew() {
        return exactAddressNew;
    }

    public void setExactAddressNew(String exactAddressNew) {
        this.exactAddressNew = exactAddressNew;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setIdentityCardNumber(String identityCardNumber) {
        this.identityCardNumber = identityCardNumber;
    }

    public String getIdentityCardNumber() {
        return identityCardNumber;
    }

    public void setIsAvailable(String isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getIsAvailable() {
        return isAvailable;
    }

    public void setIsDefault(int isDefault) {
        this.isDefault = isDefault;
    }

    public int getIsDefault() {
        return isDefault;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMobile() {
        return mobile;
    }

    public void setOtherContact(String otherContact) {
        this.otherContact = otherContact;
    }

    public String getOtherContact() {
        return otherContact;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getSex() {
        return sex;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateUserid(String updateUserid) {
        this.updateUserid = updateUserid;
    }

    public String getUpdateUserid() {
        return updateUserid;
    }

    public void setUpdateUserip(String updateUserip) {
        this.updateUserip = updateUserip;
    }

    public String getUpdateUserip() {
        return updateUserip;
    }

    public void setUpdateUsermac(String updateUsermac) {
        this.updateUsermac = updateUsermac;
    }

    public String getUpdateUsermac() {
        return updateUsermac;
    }

    public void setUpdateUsername(String updateUsername) {
        this.updateUsername = updateUsername;
    }

    public String getUpdateUsername() {
        return updateUsername;
    }

    public void setUseTime(String useTime) {
        this.useTime = useTime;
    }

    public String getUseTime() {
        return useTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setVersionNo(String versionNo) {
        this.versionNo = versionNo;
    }

    public String getVersionNo() {
        return versionNo;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.support ? (byte) 1 : (byte) 0);
        dest.writeString(this.addressLabel);
        dest.writeString(this.channelCode);
        dest.writeString(this.cityCode);
        dest.writeString(this.cityName);
        dest.writeString(this.clientVersionno);
        dest.writeString(this.companyId);
        dest.writeString(this.countryCode);
        dest.writeString(this.countryName);
        dest.writeString(this.createTime);
        dest.writeString(this.createUserid);
        dest.writeString(this.createUserip);
        dest.writeString(this.createUsermac);
        dest.writeString(this.createUsername);
        dest.writeString(this.detailAddress);
        dest.writeString(this.exactAddress);
        dest.writeString(this.exactAddressNew);
        dest.writeString(this.id);
        dest.writeString(this.identityCardNumber);
        dest.writeString(this.isAvailable);
        dest.writeInt(this.isDefault);
        dest.writeString(this.isDeleted);
        dest.writeDouble(this.latitude);
        dest.writeDouble(this.longitude);
        dest.writeString(this.mobile);
        dest.writeString(this.otherContact);
        dest.writeString(this.provinceCode);
        dest.writeString(this.provinceName);
        dest.writeString(this.regionCode);
        dest.writeString(this.regionName);
        dest.writeString(this.sex);
        dest.writeString(this.updateTime);
        dest.writeString(this.updateUserid);
        dest.writeString(this.updateUserip);
        dest.writeString(this.updateUsermac);
        dest.writeString(this.updateUsername);
        dest.writeString(this.useTime);
        dest.writeLong(this.userId);
        dest.writeString(this.userName);
        dest.writeString(this.versionNo);
    }

    public AddressListItem() {
    }

    protected AddressListItem(Parcel in) {
        this.support = in.readByte() != 0;
        this.addressLabel = in.readString();
        this.channelCode = in.readString();
        this.cityCode = in.readString();
        this.cityName = in.readString();
        this.clientVersionno = in.readString();
        this.companyId = in.readString();
        this.countryCode = in.readString();
        this.countryName = in.readString();
        this.createTime = in.readString();
        this.createUserid = in.readString();
        this.createUserip = in.readString();
        this.createUsermac = in.readString();
        this.createUsername = in.readString();
        this.detailAddress = in.readString();
        this.exactAddress = in.readString();
        this.exactAddressNew = in.readString();
        this.id = in.readString();
        this.identityCardNumber = in.readString();
        this.isAvailable = in.readString();
        this.isDefault = in.readInt();
        this.isDeleted = in.readString();
        this.latitude = in.readDouble();
        this.longitude = in.readDouble();
        this.mobile = in.readString();
        this.otherContact = in.readString();
        this.provinceCode = in.readString();
        this.provinceName = in.readString();
        this.regionCode = in.readString();
        this.regionName = in.readString();
        this.sex = in.readString();
        this.updateTime = in.readString();
        this.updateUserid = in.readString();
        this.updateUserip = in.readString();
        this.updateUsermac = in.readString();
        this.updateUsername = in.readString();
        this.useTime = in.readString();
        this.userId = in.readLong();
        this.userName = in.readString();
        this.versionNo = in.readString();
    }

    public static final Parcelable.Creator<AddressListItem> CREATOR = new Parcelable.Creator<AddressListItem>() {
        @Override
        public AddressListItem createFromParcel(Parcel source) {
            return new AddressListItem(source);
        }

        @Override
        public AddressListItem[] newArray(int size) {
            return new AddressListItem[size];
        }
    };

    @Override
    public String getText() {
        if (TextUtils.isEmpty(userName) || TextUtils.isEmpty(mobile)) return "";
        String displayMobile = mobile;
        if (mobile.length() > 9) {
            displayMobile = new StringBuilder(mobile).insert(3, " ").insert(8, " ").toString();
        }
        if (userName.length() > 3) {
            return userName.substring(0, 3) + "... " + displayMobile;
        }
        return userName + " " + displayMobile;
    }
}
