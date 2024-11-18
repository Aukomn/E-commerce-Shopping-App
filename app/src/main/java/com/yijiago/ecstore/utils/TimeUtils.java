package com.yijiago.ecstore.utils;


import android.os.CountDownTimer;

//时间工具类 TimberHelper 本地同步服务端时间
//@Deprecated
public class TimeUtils {

    private static TimeUtils timeUtils;

    //服务器时间戳
    private final long mTimeStamp;

    //计时器
    private CountDownTimer mTimer;

    private TimeUtils() {
        mTimeStamp = System.currentTimeMillis();
    }

    //单例
    public static TimeUtils getInstance() {
        synchronized (TimeUtils.class) {
            if (timeUtils == null) {
                timeUtils = new TimeUtils();
            }
            return timeUtils;
        }
    }

    public static String getDurationInString(int duration) {
        if (duration < 60) {
            return duration + "秒";
        } else if (duration < 3600) {
            return (duration / 60) + "分钟" + (duration % 60) + "秒";
        } else if (duration < 86400) {
            int hours = duration / 3600;
            int minutesLeft = duration % 3600;
            int minutes = minutesLeft / 60;
            return hours + "小时" + minutes + "分钟"+ (duration % 60) + "秒";
        } else {
            int days = duration / 86400;
            int hoursLeft = duration % 86400;
            int hours = hoursLeft / 3600;
            int minutesLeft = duration % 3600;
            int minutes = minutesLeft / 60;
            return days + "天" + hours + "小时" + minutes + "分钟"+ (duration % 60) + "秒";
        }
    }

    public long getTimeStamp() {
        return mTimeStamp;
    }

}
