package cn.walmart.app.wemorder.order.o2ohome.model;

import android.os.Parcel;
import android.os.Parcelable;

import cn.walmart.app.wemutil.StringUtil;

//时间信息
public class TimeInfo implements Parcelable {

    //时间
    public String time;

    //小时 24
    public int hour;

    //分
    public int minute;

    public TimeInfo(String time) {
        this.time = time;
        if(time != null){
            String[] strings = time.split(":");
            if(strings.length >= 2){
                hour = StringUtil.parseInt(strings[0]);
                minute = StringUtil.parseInt(strings[1]);
            }
        }
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.time);
        dest.writeInt(this.hour);
        dest.writeInt(this.minute);
    }

    protected TimeInfo(Parcel in) {
        this.time = in.readString();
        this.hour = in.readInt();
        this.minute = in.readInt();
    }

    public static final Creator<TimeInfo> CREATOR = new Creator<TimeInfo>() {
        @Override
        public TimeInfo createFromParcel(Parcel source) {
            return new TimeInfo(source);
        }

        @Override
        public TimeInfo[] newArray(int size) {
            return new TimeInfo[size];
        }
    };
}
