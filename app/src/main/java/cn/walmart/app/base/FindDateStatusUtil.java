package cn.walmart.app.base;



import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class FindDateStatusUtil {
    public static Date getTomorrow(String time) {
        Date date = new Date();
        try {
            // 时间格式 yyyy-MM-dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
              date = sdf.parse(time);
            return date;
//            // -1昨天，0今天，1明天
//            calendar.add(Calendar.DATE, 1);
//            time = sdf.format(calendar.getTime());
//            System.out.println("新的日期是：" + time);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }
    public  static boolean isNow(Date date) {

        // 默认的年月日的格式. yyyy-MM-dd
         String PATTEN_DEFAULT_YMD = "yyyy-MM-dd";
        // 当前时间
        Date now = new Date();
        SimpleDateFormat sf = new SimpleDateFormat(PATTEN_DEFAULT_YMD);
        //获取今天的日期
        String nowDay = sf.format(now);
        //对比的时间
        String day = sf.format(date);

        return day.equals(nowDay);
    }
}

