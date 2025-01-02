//package cn.walmart.app.utils;
//
//import android.app.Notification;
//import android.content.Context;
//
//import cn.walmart.app.R;
//
//import cn.jpush.android.api.BasicPushNotificationBuilder;
//import cn.jpush.android.api.JPushInterface;
//
//
///**
// * 创建于 : 2019/7/23
// * 作者 : licong
// */
//
//public class PushUtils {
//
//    public static void setNoticeAndZD(Context context) {
//        boolean isNoice = context.getSharedPreferences("config", Context.MODE_PRIVATE).getBoolean("noice_state", true);
//        boolean isZD = context.getSharedPreferences("config", Context.MODE_PRIVATE).getBoolean("zd_state", true);
//        BasicPushNotificationBuilder builder = new BasicPushNotificationBuilder(context);
//        builder.statusBarDrawable = R.mipmap.app_icon;
//        if (isZD && !isNoice) {//只有振动
//            builder.notificationDefaults = Notification.DEFAULT_VIBRATE;
//        } else if (isNoice && !isZD) {//只有声音
//            builder.notificationDefaults = Notification.DEFAULT_SOUND;
//        } else if (isNoice && isZD) {//两个都有
//            builder.notificationDefaults = Notification.DEFAULT_ALL;
//        } else {//只有呼吸灯
//            builder.notificationDefaults = Notification.DEFAULT_LIGHTS;
//        }
//        JPushInterface.setDefaultPushNotificationBuilder(builder);
//    }
//
//}
