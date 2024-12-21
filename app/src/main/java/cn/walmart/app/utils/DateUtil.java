package cn.walmart.app.utils;

import android.annotation.SuppressLint;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;

/**
 * 时间工具类
 */

public class DateUtil {
    //2022-04-24 11:37:06
    //yyyy-MM-dd HH:mm:ss
    public static final String DateFormatYMdHms = "yyyy-MM-dd HH:mm:ss";


    //yyyy-MM-dd HH:mm
    public static final String DateFormatYMdHm = "yyyy-MM-dd HH:mm";
    public static final String DateFormatMdHm = "MM-dd HH:mm";

    //yyyy-MM-dd HH:mm
    public static final String DateFormatYMdHmHan = "MM月dd日 HH:mm";
    public static final String DateFormatHm = "HH:mm";

    //yyyy-MM-dd HH:mm
    public static final String DateFormatYMdHmHanReture = "dd天 HH时mm秒";

    //yyyy-MM-dd
    public static final String DateFormatYMd = "yyyy-MM-dd";

    //MM/dd
    public static final String DateFormatMd = "MM/dd";
    //yy/MM/dd
    public static final String DateFormatYMdRod = "yyyy/MM/dd";

    public static final String DateFormatYMdPoint = "yyyy.MM.dd";

    //yyyy-MM-dd HH:mm
    public static final String DateFormatYMdHm2 = "yyyy.MM.dd HH:mm";

    //一天的毫秒值
    public static final long ONE_DAY_MILLS = 24 * 60 * 60 * 1000;

    ///年月日时分秒 {@link #formatMs}
    public static final int Year = 0;
    public static final int Month = 1;
    public static final int Day = 2;
    public static final int Hour = 3;
    public static final int Minutes = 4;
    public static final int Seconds = 5;


    //使用单例， 提升效率
    public static final SimpleDateFormat mYMdHmsDateFormat = new SimpleDateFormat(DateFormatYMdHms, Locale.getDefault());
    public static final SimpleDateFormat mYMdHmDateFormat = new SimpleDateFormat(DateFormatYMdHm, Locale.getDefault());
    public static final SimpleDateFormat mYMdDateFormat = new SimpleDateFormat(DateFormatYMd, Locale.getDefault());


    /**
     * 把yyyy-MM-dd HH:mm:ss时间转成给定格式
     *
     * @param time         要转的时间字符串
     * @param targetFromat 目标格式
     * @return 格式化的时间
     */
    public static String formatTime(String time, String targetFromat) {
        try {
            return formatDate(mYMdHmsDateFormat.parse(time), targetFromat);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 时间转成给定格式
     *
     * @param time         要转的时间字符串
     * @param timeFormat   当前时间格式
     * @param targetFormat 目标格式
     * @return 格式化的时间
     */
    public static String formatTime(String time, String timeFormat, String targetFormat) {
        return formatDate(parseTime(time, timeFormat), targetFormat);
    }

    /**
     * 把时间戳转成给定格式
     *
     * @param timestamp    要转的时间戳
     * @param targetFormat 目标格式
     * @return 格式化的时间
     */
    public static String formatTime(long timestamp, String targetFormat) {
        return formatDate(new Date(getMicroTimestamp(timestamp)), targetFormat);
    }

    public static String formatTime2(long timestamp, String targetFormat) {
        return formatDate(new Date(timestamp), targetFormat);
    }

    /**
     * 把时间转成给定格式
     *
     * @param date         要转的时间
     * @param targetFormat 目标格式
     * @return 格式化的时间
     */
    public static String formatDate(Date date, String targetFormat) {
        if (DateFormatYMd.equals(targetFormat)) {
            return mYMdDateFormat.format(date);
        } else if (DateFormatYMdHm.equals(targetFormat)) {
            return mYMdHmDateFormat.format(date);
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat(targetFormat, Locale.getDefault());
            return dateFormat.format(date);
        }
    }

    /**
     * 获取星期几
     *
     * @param date 输入日期
     * @return
     */
    public static int getWeekOfDate(Date date) {
        int wd = 0;
        Calendar cd = Calendar.getInstance();
        cd.setTime(date);
        wd = cd.get(Calendar.DAY_OF_WEEK) - 1;
        return wd;
    }
    public static String getWeek(Date date) {
        int wd=getWeekOfDate(date);
        String name="";
        if(wd==0){
            name="周日";
        }else if(wd==1){
            name="周一";
        }else if(wd==2){
            name="周二";
        }else if(wd==3){
            name="周三";
        }else if(wd==4){
            name="周四";
        }else if(wd==5){
            name="周五";
        }else if(wd==6){
            name="周六";
        }
        return name;
    }


    /**
     * 获取时间戳
     *
     * @param time   时间字符串
     * @param format 时间格式
     * @return 时间戳
     */
    public static long timestampFromTime(String time, String format) {
        Date date = parseTime(time, format);
        if (date != null) {
            return date.getTime();
        }
        return 0;
    }

    /**
     * 获取当前时间
     *
     * @param format 时间格式
     */
    public static String getCurrentTime(String format) {
        return formatDate(new Date(), format);
    }


    @Deprecated
    public static Date praseTime(String time, String format) {
        return parseTime(time, format);
    }

    /**
     * 解析时间
     *
     * @param time   时间
     * @param format 格式
     * @return date
     */
    public static Date parseTime(String time, String format) {
        try {
            if (DateFormatYMd.equals(format)) {
                return mYMdDateFormat.parse(time);
            } else if (DateFormatYMdHm.equals(format)) {
                return mYMdHmDateFormat.parse(time);
            } else if (DateFormatYMdHms.equals(format)) {
                return mYMdHmsDateFormat.parse(time);
            } else {
                SimpleDateFormat dateFormat = new SimpleDateFormat(format, Locale.getDefault());
                return dateFormat.parse(time);
            }

        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 格式化毫秒
     *
     * @param ms   毫秒
     * @param type 返回的类型 {@link #Year}
     * @return
     */
    public static String formatMs(long ms, int type) {

        long seconds = ms / 1000;
        if (type == Seconds) {
            return String.valueOf(seconds);
        }

        long minutes = seconds / 60;
        if (type == Minutes) {
            return String.valueOf(minutes);
        }

        long hour = minutes / 60;
        if (type == Hour) {
            return String.valueOf(hour);
        }

        long day = hour / 24;
        if (type == Day) {
            return String.valueOf(day);
        }

        long month = day / 30;
        if (type == Month) {
            return String.valueOf(month);
        }

        long year = month / 12;
        if (type == Year) {
            return String.valueOf(year);
        }

        return String.valueOf(ms);
    }

    /**
     * 格式化秒
     *
     * @param seconds 要格式化的秒
     * @return 00:00:00
     */
    public static String formatSeconds(int seconds) {
        int result = seconds / 60;
        int second = seconds % 60;
        int minute = result % 60;
        int hour = result / 60;

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, minute, second);
    }


    /**
     * 使用时间：大于72小时显示为“yy.mm.dd-yy.mm.dd”；
     * 小于等于72小时且大于48小时显示为“yy.mm.dd到期”；
     * 小于等于48小时且大于24小时显示为“明天到期”；
     * 小于24小时显示为“仅剩hh:mm:ss”
     */
    public static String formatData(String startTime, String endTime) {
        if (StringUtil.isEmpty(startTime) || StringUtil.isEmpty(endTime)) {
            ToastUtils.show("时间格式不对");
            return "";
        }

        long timeStamp = System.currentTimeMillis();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String nowDate = formatter.format(timeStamp);//当前的时间戳

        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try {
            Date d1 = df.parse(endTime);//结束的时间
            Date d2 = df.parse(nowDate); //当前的时间
            Long diff = d1.getTime() - d2.getTime(); //两时间差，精确到毫秒
            if (diff > 72 * 60 * 60 * 1000) {
                return DateUtil.formatTime(startTime, "yyyy.MM.dd") + " - " + DateUtil.formatTime(endTime, "yyyy.MM.dd");
            }
            if (diff > 48 * 60 * 60 * 1000) {
                return DateUtil.formatTime(endTime, "yyyy.MM.dd") + "到期";
            }
            if (diff > 24 * 60 * 60 * 1000) {
                return "明天到期";
            }
            Long day = diff / (1000 * 60 * 60 * 24); //以天数为单位取整
            Long hour = (diff / (60 * 60 * 1000) - day * 24); //以小时为单位取整
            Long min = ((diff / (60 * 1000)) - day * 24 * 60 - hour * 60); //以分钟为单位取整
            Long second = (diff / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);//秒

            return "仅剩" + String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, min, second);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String hasFormatSeconds(int seconds) {
        int second = (seconds % 3600) % 60;
        int minute = (seconds % 3600) / 60;
        int hour = seconds / 1000 / 60 / 60;

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, minute, second);
    }

    public static boolean isEffective(String startTime) {
        if (StringUtil.isEmpty(startTime)) {
//            ToastUtils.show("时间格式不对");
            return false;
        }
        Calendar now = Calendar.getInstance();
        Calendar start = Calendar.getInstance();
        if (StringUtil.isEmpty(startTime)) {
            return false;
        }
        start.setTime(DateUtil.parseTime(startTime, "yyyy-MM-dd HH:mm:ss"));
        if (now.before(start)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 获取符合java的时间戳
     *
     * @param timestamp 时间戳
     * @return 13位时间戳
     */
    public static long getMicroTimestamp(long timestamp) {
        if (String.valueOf(timestamp).length() == 13) {
            return timestamp;
        }

        return timestamp * 1000;
    }

    public static long getPHPTimestamp(long timestamp) {
        if (String.valueOf(timestamp).length() == 10) {
            return timestamp;
        }

        return timestamp / 1000;
    }

    @SuppressLint("SimpleDateFormat")
    public static String getTime(long time, int type) {
        return getTime(time, type, true);
    }

    /**
     * @param isMillisValue 是不是毫秒值
     */
    @SuppressLint("SimpleDateFormat")
    public static String getTime(long time, int type, boolean isMillisValue) {
        if (time <= 0) {
            return "";
        }
        String strTime = "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        switch (type) {
            case 1:
                sdf = new SimpleDateFormat("yyyy.MM.dd");
                break;
            case 2:
                sdf = new SimpleDateFormat("MM月dd日 HH:mm");
                break;
            case 3:
                sdf = new SimpleDateFormat("MM-dd HH:mm");
                break;
            case 4:
                sdf = new SimpleDateFormat("MM-dd");
                break;
            case 5:
                sdf = new SimpleDateFormat("MM/dd");
                break;
            case 6:
                sdf = new SimpleDateFormat("HH:mm");
                break;
            case 7:
                sdf = new SimpleDateFormat("yyyy/MM/dd");
                break;
            case 8:
                sdf = new SimpleDateFormat("yyyy");
                break;
            case 9:
                sdf = new SimpleDateFormat("yyyy-MM-dd");
                break;
            case 10:
                sdf = new SimpleDateFormat("MM月dd日");
                break;
            case 11:
                sdf = new SimpleDateFormat("yyyy.MM");
                break;
            case 12:
                sdf = new SimpleDateFormat("dd");
                break;
            case 13:
                sdf = new SimpleDateFormat("MM.dd HH:mm");
                break;
            case 14:
                sdf = new SimpleDateFormat("yyyy/MM");
                break;
            case 15:
                sdf = new SimpleDateFormat("MM");
                break;
            case 16:
                sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
                break;
            case 17:
                sdf = new SimpleDateFormat("yyyy年MM月dd日");
                break;
            case 18:
                sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
                break;
            case 19:
                sdf = new SimpleDateFormat("MM月dd日 HH:mm");
                break;

            case 20:
                sdf = new SimpleDateFormat("dd天 HH时mm分ss秒");
                break;
            default:
                break;
        }
        try {
            long longTime = isMillisValue ? time : time * 1000;
            strTime = sdf.format(new Date(longTime));
        } catch (Exception e) {
            strTime = "";
        }
        return strTime;
    }

    /**
     * 获取后几天的日期
     */
    public static String getAfterTime(int day, String type) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, day); // 当前日期后面的7天
        Date date = calendar.getTime();
        return formatDate(date, type);
    }

    public static boolean isToday(Calendar date) {
        Calendar today = Calendar.getInstance();
        return date.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && date.get(Calendar.MONTH) == today.get(Calendar.MONTH)
                && date.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * 是否是当天
     *
     * @param timestamp
     * @return
     */
    public static boolean isToday(long timestamp) {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(timestamp);
        return isToday(date);
    }

    public static String timestampToDate(long timestamp) {
        // 创建SimpleDateFormat对象，指定日期格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd");
        // 根据时间戳创建Date对象
        Date date = new Date(timestamp);
        // 格式化Date对象为指定格式的字符串并返回
        return sdf.format(date);
    }

}
