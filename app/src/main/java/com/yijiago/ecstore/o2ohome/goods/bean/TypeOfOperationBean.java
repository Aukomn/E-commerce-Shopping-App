package com.yijiago.ecstore.o2ohome.goods.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class TypeOfOperationBean implements Parcelable {

    private Integer operateType = -1;           // 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团

    private String bgColor;             // 背景色
    private String fontColor;           // 字体色
    private String iconText;            // 文案

    public Integer getOperateType() {
        return operateType;
    }

    public void setOperateType(Integer operateType) {
        this.operateType = operateType;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public String getIconText() {
        return iconText;
    }

    public void setIconText(String iconText) {
        this.iconText = iconText;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(this.operateType);
        dest.writeString(this.bgColor);
        dest.writeString(this.fontColor);
        dest.writeString(this.iconText);
    }

    public TypeOfOperationBean() {
    }

    protected TypeOfOperationBean(Parcel in) {
        this.operateType = (Integer) in.readValue(Integer.class.getClassLoader());
        this.bgColor = in.readString();
        this.fontColor = in.readString();
        this.iconText = in.readString();
    }

    public static final Parcelable.Creator<TypeOfOperationBean> CREATOR = new Parcelable.Creator<TypeOfOperationBean>() {
        @Override
        public TypeOfOperationBean createFromParcel(Parcel source) {
            return new TypeOfOperationBean(source);
        }

        @Override
        public TypeOfOperationBean[] newArray(int size) {
            return new TypeOfOperationBean[size];
        }
    };
}
