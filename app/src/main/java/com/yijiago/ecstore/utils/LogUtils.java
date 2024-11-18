package com.yijiago.ecstore.utils;

import android.annotation.SuppressLint;
import android.util.Log;

import com.yijiago.ecstore.BuildConfig;

/**
 * ClassName: LogUtils
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.utils
 * @date 2021/7/13 3:43 PM
 */
@SuppressLint("LogNotTimber")
public class LogUtils {


    public static void d(String tag, String msg) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, msg);
        }
    }

    public static void e(String tag, String msg) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, msg);
        }
    }

    public static void i(String tag, String msg) {
        if (BuildConfig.DEBUG) {
            Log.i(tag, msg);
        }
    }

    public static void v(String tag, String msg) {
        if (BuildConfig.DEBUG) {
            Log.v(tag, msg);
        }
    }
}
