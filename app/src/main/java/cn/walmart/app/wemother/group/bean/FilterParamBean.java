package cn.walmart.app.wemother.group.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * 筛选条件
 */
public class FilterParamBean implements Parcelable {
    private String startTime;
    private String endTime;
    private String orderName;
    private String orderNum;
    //0 表示全部 1表示自提 2表示快递团 3表示服务团
    private int orderKind;

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public String getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(String orderNum) {
        this.orderNum = orderNum;
    }

    public int getOrderKind() {
        return orderKind;
    }

    public void setOrderKind(int orderKind) {
        this.orderKind = orderKind;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FilterParamBean that = (FilterParamBean) o;
        return Objects.equals(startTime, that.startTime) &&
                Objects.equals(endTime, that.endTime) &&
                Objects.equals(orderName, that.orderName) &&
                Objects.equals(orderNum, that.orderNum) &&
                Objects.equals(orderKind, that.orderKind);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime, orderName, orderNum, orderKind);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.startTime);
        dest.writeString(this.endTime);
        dest.writeString(this.orderName);
        dest.writeString(this.orderNum);
        dest.writeInt(this.orderKind);
    }

    public FilterParamBean() {
    }

    @Override
    public String toString() {
        return "FilterParamBean{" +
                "startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", orderName='" + orderName + '\'' +
                ", orderNum='" + orderNum + '\'' +
                ", orderKind=" + orderKind +
                '}';
    }

    protected FilterParamBean(Parcel in) {
        this.startTime = in.readString();
        this.endTime = in.readString();
        this.orderName = in.readString();
        this.orderNum = in.readString();
        this.orderKind = in.readInt();
    }

    public static final Parcelable.Creator<FilterParamBean> CREATOR = new Parcelable.Creator<FilterParamBean>() {
        @Override
        public FilterParamBean createFromParcel(Parcel source) {
            return new FilterParamBean(source);
        }

        @Override
        public FilterParamBean[] newArray(int size) {
            return new FilterParamBean[size];
        }
    };
}
