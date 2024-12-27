package cn.walmart.app.wemutil;

import android.content.Context;
import android.content.SharedPreferences;


public class SharedPreferencesUtils {

    public static String SP_NAME = "takeout_rider_config";

    public static SharedPreferences sp;

    public static String saveString(Context context, String key, String value) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }

        sp.edit().putString(key, value).commit();

        return key;
    }

    public static String getString(Context context, String key, String defValue) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }

        return sp.getString(key, defValue);
    }

    public static void saveBoolean(Context context, String key, boolean defValue) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }

        sp.edit().putBoolean(key, defValue).commit();
    }

    public static boolean getBoolean(Context context, String key,
                                     boolean defValue) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);

        }

        return sp.getBoolean(key, defValue);
    }

    public static void saveInt(Context context, String key, int value) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }

        sp.edit().putInt(key, value).commit();
    }

    public static int  getInt(Context context, String key, int value) {

        if (sp == null) {

            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);

        }

        return sp.getInt(key, value);
    }
    public static void SharedPreRemove(Context context){
        if (sp == null) {
            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }
        sp.edit().clear();
        sp.edit().apply();
        sp.edit().commit();

    }

}