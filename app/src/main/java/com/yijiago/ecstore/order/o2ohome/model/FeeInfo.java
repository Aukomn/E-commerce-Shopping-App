package com.yijiago.ecstore.order.o2ohome.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.yijiago.ecstore.utils.TimeUtils;

import org.json.JSONObject;

import java.util.Calendar;

//费用信息
public class FeeInfo implements Parcelable {

    //最低配送价格
    public String minPrice;

    //配送费
    public String fee;

    //开始时间
    public TimeInfo beginTimeInfo;

    //结束时间
    public TimeInfo endTimeInfo;

    public FeeInfo(JSONObject object) {

        minPrice = object.optString("start_price");
        fee = object.optString("price");

        String time = object.optString("time");
        String[] times = time.split("-");

        beginTimeInfo = new TimeInfo(times[0]);
        endTimeInfo = new TimeInfo(times[1]);
    }

    //是否在当前时间内
    public boolean isInside(){
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getInstance().getTimeStamp());

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if(hour < beginTimeInfo.hour){
            return false;
        }

        if(hour > endTimeInfo.hour){
            return false;
        }

        if(hour == beginTimeInfo.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute < beginTimeInfo.minute){
                return false;
            }
        }else if (hour == endTimeInfo.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute > endTimeInfo.minute){
                return false;
            }
        }

        return true;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.minPrice);
        dest.writeString(this.fee);
        dest.writeParcelable(this.beginTimeInfo, flags);
        dest.writeParcelable(this.endTimeInfo, flags);
    }

    protected FeeInfo(Parcel in) {
        this.minPrice = in.readString();
        this.fee = in.readString();
        this.beginTimeInfo = in.readParcelable(TimeInfo.class.getClassLoader());
        this.endTimeInfo = in.readParcelable(TimeInfo.class.getClassLoader());
    }

    public static final Creator<FeeInfo> CREATOR = new Creator<FeeInfo>() {
        @Override
        public FeeInfo createFromParcel(Parcel source) {
            return new FeeInfo(source);
        }

        @Override
        public FeeInfo[] newArray(int size) {
            return new FeeInfo[size];
        }
    };
}
