package com.yijiago.ecstore.group.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.amap.api.maps2d.model.LatLng;

//申请团长第一页数据
public class GroupOnePageInfo implements Parcelable {

    //团长名称
    public String captainName;

    //团长手机
    public String captainMobile;

    //备注
    public String remark;

    //自提点类型 自提类型 1-绑定 2-自带 3-无自提点
    public int selfStationType;

    public GroupOnePageInfo() {

    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.captainName);
        dest.writeString(this.captainMobile);
        dest.writeString(this.remark);
        dest.writeInt(this.selfStationType);
    }

    protected GroupOnePageInfo(Parcel in) {
        this.captainName = in.readString();
        this.captainMobile = in.readString();
        this.remark = in.readString();
        this.selfStationType = in.readInt();
    }

    public static final Creator<GroupOnePageInfo> CREATOR = new Creator<GroupOnePageInfo>() {
        @Override
        public GroupOnePageInfo createFromParcel(Parcel source) {
            return new GroupOnePageInfo(source);
        }

        @Override
        public GroupOnePageInfo[] newArray(int size) {
            return new GroupOnePageInfo[size];
        }
    };

}
