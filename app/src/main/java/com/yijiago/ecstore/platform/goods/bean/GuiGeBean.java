package com.yijiago.ecstore.platform.goods.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class GuiGeBean implements Comparable<GuiGeBean>,Parcelable {
    public long attNameId;
    public String attValueId;
    public String attName;
    public String attValue;
    public boolean isSelect;
    public boolean isHead;
    public boolean sellOut;//售罄
    public boolean noNum;//无库存
    public long mpId;//单一多规格时，每种规格对应的mpid

    public GuiGeBean() {
    }

    public GuiGeBean(GuiGeBean guiGeBean) {
        attNameId = guiGeBean.attNameId;
        attName = guiGeBean.attName;
        attValue = guiGeBean.attValue;
        attValueId = guiGeBean.attValueId;
        noNum = guiGeBean.noNum;
        mpId = guiGeBean.mpId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.attNameId);
        dest.writeString(this.attName);
        dest.writeString(this.attValue);
        dest.writeByte(this.isSelect ? (byte) 1 : (byte) 0);
        dest.writeByte(this.isHead ? (byte) 1 : (byte) 0);
        dest.writeByte(this.sellOut ? (byte) 1 : (byte) 0);
        dest.writeByte(this.noNum ? (byte) 1 : (byte) 0);
        dest.writeLong(this.mpId);
    }

    protected GuiGeBean(Parcel in) {
        this.attNameId = in.readLong();
        this.attName = in.readString();
        this.attValue = in.readString();
        this.isSelect = in.readByte() != 0;
        this.isHead = in.readByte() != 0;
        this.sellOut = in.readByte() != 0;
        this.noNum = in.readByte() != 0;
        this.mpId = in.readLong();
    }

    public static final Parcelable.Creator<GuiGeBean> CREATOR = new Parcelable.Creator<GuiGeBean>() {
        @Override
        public GuiGeBean createFromParcel(Parcel source) {
            return new GuiGeBean(source);
        }

        @Override
        public GuiGeBean[] newArray(int size) {
            return new GuiGeBean[size];
        }
    };

    public int compareTo(GuiGeBean guiGeBean) {
        return (int) ((this.attNameId - guiGeBean.attNameId) >>> 32);
    }
}
