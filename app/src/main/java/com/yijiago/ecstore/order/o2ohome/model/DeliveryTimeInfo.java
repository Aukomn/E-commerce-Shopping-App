package com.yijiago.ecstore.order.o2ohome.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.utils.TimeUtils;

import java.util.Calendar;
import java.util.Locale;

//配送时间
public class DeliveryTimeInfo implements Parcelable {

    //标题
    public String title;

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    //时间戳
    private long timestamp;

    //是否可以配送
    private boolean isDelivery = true;

    public DeliveryTimeInfo(long timestamp, boolean isDelivery) {
        this.timestamp = timestamp;
        this.isDelivery = isDelivery;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        title = String.format(Locale.getDefault(), "%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get
                (Calendar.MINUTE));
    }
    public long getNormalTimestamp () {
        return timestamp;
    }

    public long getTimestamp() {
        if(isReachAsSoonAsPossible()){
            return TimeUtils.getInstance().getTimeStamp() + 60 * 60 * 1000;
        }
        return timestamp;
    }

    //判断时间是否还有效
    public boolean isValid(){
        if(isReachAsSoonAsPossible()){
            ShopInfo shopInfo = ShareInfo.getInstance().getConfirmShopInfo();
            return shopInfo.isBusiness();
        }
        long time = TimeUtils.getInstance().getTimeStamp();
        return getTimestamp() - time >= 60 * 60 * 1000;
    }

    //是否是尽快送达
    public boolean isReachAsSoonAsPossible(){
        return "1小时送达".equals(title);
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.title);
        dest.writeLong(this.timestamp);
    }

    protected DeliveryTimeInfo(Parcel in) {
        this.title = in.readString();
        this.timestamp = in.readLong();
    }

    public static final Creator<DeliveryTimeInfo> CREATOR = new Creator<DeliveryTimeInfo>() {
        @Override
        public DeliveryTimeInfo createFromParcel(Parcel source) {
            return new DeliveryTimeInfo(source);
        }

        @Override
        public DeliveryTimeInfo[] newArray(int size) {
            return new DeliveryTimeInfo[size];
        }
    };

    public void setDelivery(boolean delivery) {
        isDelivery = delivery;
    }
    public boolean isDelivery() {
        return isDelivery;
    }
}
