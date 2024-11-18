package com.yijiago.ecstore.order.o2ohome.model;


import android.os.Parcel;
import android.os.Parcelable;

public class MpListBean implements Parcelable {
    private String storeMpId;
    private int num;

    public MpListBean() {
    }

    protected MpListBean(Parcel in) {
        storeMpId = in.readString();
        num = in.readInt();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(storeMpId);
        dest.writeInt(num);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<MpListBean> CREATOR = new Creator<MpListBean>() {
        @Override
        public MpListBean createFromParcel(Parcel in) {
            return new MpListBean(in);
        }

        @Override
        public MpListBean[] newArray(int size) {
            return new MpListBean[size];
        }
    };

    public String getStoreMpId() {
        return storeMpId;
    }

    public void setStoreMpId(String storeMpId) {
        this.storeMpId = storeMpId;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

}
