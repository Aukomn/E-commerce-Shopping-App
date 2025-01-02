package cn.walmart.app.wemother.address.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import cn.walmart.app.wemutil.StringUtil;

//poi信息
public class PoiInfo implements Parcelable {

    //poi
    public PoiItem poiItem;

    //是否在服务范围内
    public boolean support;

    //距离
    public String distance;

    public PoiInfo(PoiItem poiItem) {
        this.poiItem = poiItem;
    }

    //获取地区
    public String getArea() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getProvinceName())) {
            builder.append(poiItem.getProvinceName());
        }

        if (!StringUtil.isEmpty(poiItem.getCityName())) {
            builder.append(poiItem.getCityName());
        }

        if (!StringUtil.isEmpty(poiItem.getAdName())) {
            builder.append(poiItem.getAdName());
        }

        return builder.toString();
    }

    //获取省编码
    public String getProvinceCode() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getProvinceCode())) {
            builder.append(poiItem.getProvinceCode());
        }
        return builder.toString();
    }

    //获取省名称
    public String getProvinceName() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getProvinceName())) {
            builder.append(poiItem.getProvinceName());
        }
        return builder.toString();
    }

    //获取城市编码
    public String getCityCode() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getAdCode())) {
            builder.append(poiItem.getAdCode().substring(0, 4) + "00");
        }
        return builder.toString();
    }

    //获取城市名称
    public String getCityName() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getCityName())) {
            builder.append(poiItem.getCityName());
        }
        return builder.toString();
    }

    //获取地区编码
    public String getAdCode() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getAdCode())) {
            builder.append(poiItem.getAdCode());
        }
        return builder.toString();
    }

    //获取地区名称
    public String getAdName() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtil.isEmpty(poiItem.getAdName())) {
            builder.append(poiItem.getAdName());
        }
        return builder.toString();
    }

    //获取经纬度
    public LatLonPoint getLatLonPoint() {
        return poiItem.getLatLonPoint();
    }

    //获取POI的地址
    public String getSnippet() {
        return poiItem.getSnippet();
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(this.poiItem, flags);
        dest.writeByte(this.support ? (byte) 1 : (byte) 0);
        dest.writeString(this.distance);
    }

    protected PoiInfo(Parcel in) {
        this.poiItem = in.readParcelable(PoiItem.class.getClassLoader());
        this.support = in.readByte() != 0;
        this.distance = in.readString();
    }

    public static final Creator<PoiInfo> CREATOR = new Creator<PoiInfo>() {
        @Override
        public PoiInfo createFromParcel(Parcel source) {
            return new PoiInfo(source);
        }

        @Override
        public PoiInfo[] newArray(int size) {
            return new PoiInfo[size];
        }
    };
}
