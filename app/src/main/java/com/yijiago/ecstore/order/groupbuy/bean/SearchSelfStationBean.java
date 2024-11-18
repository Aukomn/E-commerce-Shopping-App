package com.yijiago.ecstore.order.groupbuy.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.PipedReader;
import java.util.List;

/**
 * ClassName: SearchSelfStation
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.bean
 * @date 2021/7/26 3:32 AM
 */
public class SearchSelfStationBean {
    private long companyId;
    private int totalCount;

    private List<SelfStationItem> selfStationList;

    public long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(long companyId) {
        this.companyId = companyId;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public List<SelfStationItem> getSelfStationList() {
        return selfStationList;
    }

    public void setSelfStationList(List<SelfStationItem> selfStationList) {
        this.selfStationList = selfStationList;
    }

    public static class SelfStationItem implements Parcelable {
        /**
         * contactMobile : 18805418589
         * country : null
         * orgName : 杜贞测试提货点
         * distance : 29.55
         * city : 北京市
         * provinceCode : 110000
         * cityCode : 110100
         * commanderUserMobile : 18805418589
         * contactPerson : 杜贞
         * remark : null
         * commanderUserId : 2107110000014185
         * regionCode : 110102
         * province : 北京市
         * orgCode : null
         * logo : null
         * detailAddress : 123123123123
         * id : 2107150000022754
         * attributionType : 2
         * region : 西城区
         */
        private String contactMobile;
        private String country;
        private String orgName;
        private String distance;
        private String city;
        private String provinceCode;
        private String cityCode;
        private String commanderUserMobile;
        private String contactPerson;
        private String remark;
        private long commanderUserId;
        private String regionCode;
        private String province;
        private String orgCode;
        private String logo;
        private String detailAddress;
        private long id;
        private int attributionType;
        private String region;

        public SelfStationItem() {

        }

        protected SelfStationItem(Parcel in) {
            contactMobile = in.readString();
            country = in.readString();
            orgName = in.readString();
            distance = in.readString();
            city = in.readString();
            provinceCode = in.readString();
            cityCode = in.readString();
            commanderUserMobile = in.readString();
            contactPerson = in.readString();
            remark = in.readString();
            commanderUserId = in.readLong();
            regionCode = in.readString();
            province = in.readString();
            orgCode = in.readString();
            logo = in.readString();
            detailAddress = in.readString();
            id = in.readLong();
            attributionType = in.readInt();
            region = in.readString();
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(contactMobile);
            dest.writeString(country);
            dest.writeString(orgName);
            dest.writeString(distance);
            dest.writeString(city);
            dest.writeString(provinceCode);
            dest.writeString(cityCode);
            dest.writeString(commanderUserMobile);
            dest.writeString(contactPerson);
            dest.writeString(remark);
            dest.writeLong(commanderUserId);
            dest.writeString(regionCode);
            dest.writeString(province);
            dest.writeString(orgCode);
            dest.writeString(logo);
            dest.writeString(detailAddress);
            dest.writeLong(id);
            dest.writeInt(attributionType);
            dest.writeString(region);
        }

        @Override
        public int describeContents() {
            return 0;
        }

        public static final Creator<SelfStationItem> CREATOR = new Creator<SelfStationItem>() {
            @Override
            public SelfStationItem createFromParcel(Parcel in) {
                return new SelfStationItem(in);
            }

            @Override
            public SelfStationItem[] newArray(int size) {
                return new SelfStationItem[size];
            }
        };

        public void setContactMobile(String contactMobile) {
            this.contactMobile = contactMobile;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public void setOrgName(String orgName) {
            this.orgName = orgName;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public void setProvinceCode(String provinceCode) {
            this.provinceCode = provinceCode;
        }

        public void setCityCode(String cityCode) {
            this.cityCode = cityCode;
        }

        public void setCommanderUserMobile(String commanderUserMobile) {
            this.commanderUserMobile = commanderUserMobile;
        }

        public void setContactPerson(String contactPerson) {
            this.contactPerson = contactPerson;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public void setCommanderUserId(long commanderUserId) {
            this.commanderUserId = commanderUserId;
        }

        public void setRegionCode(String regionCode) {
            this.regionCode = regionCode;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public void setOrgCode(String orgCode) {
            this.orgCode = orgCode;
        }

        public void setLogo(String logo) {
            this.logo = logo;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public void setId(long id) {
            this.id = id;
        }

        public void setAttributionType(int attributionType) {
            this.attributionType = attributionType;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getContactMobile() {
            return contactMobile;
        }

        public String getCountry() {
            return country;
        }

        public String getOrgName() {
            return orgName;
        }

        public String getDistance() {
            return distance;
        }

        public String getCity() {
            return city;
        }

        public String getProvinceCode() {
            return provinceCode;
        }

        public String getCityCode() {
            return cityCode;
        }

        public String getCommanderUserMobile() {
            return commanderUserMobile;
        }

        public String getContactPerson() {
            return contactPerson;
        }

        public String getRemark() {
            return remark;
        }

        public long getCommanderUserId() {
            return commanderUserId;
        }

        public String getRegionCode() {
            return regionCode;
        }

        public String getProvince() {
            return province;
        }

        public String getOrgCode() {
            return orgCode;
        }

        public String getLogo() {
            return logo;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public long getId() {
            return id;
        }

        public int getAttributionType() {
            return attributionType;
        }

        public String getRegion() {
            return region;
        }
    }
}
