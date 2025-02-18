package cn.walmart.app.wemutil;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;


public class DeviceUtil {

    public static void printDeviceInfo(Context context) {
        JSONObject build = new JSONObject();
        JSONObject buildVersion = new JSONObject();
        try {
            buildVersion.put("RELEASE", Build.VERSION.RELEASE);
            buildVersion.put("SDK_INT", Build.VERSION.SDK_INT);
            buildVersion.put("CODENAME", Build.VERSION.CODENAME);
            buildVersion.put("INCREMENTAL", Build.VERSION.INCREMENTAL);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                buildVersion.put("BASE_OS", Build.VERSION.BASE_OS);
                buildVersion.put("SECURITY_PATCH", Build.VERSION.SECURITY_PATCH);
                buildVersion.put("PREVIEW_SDK_INT", Build.VERSION.PREVIEW_SDK_INT);
            }
            buildVersion.put("SDK", Build.VERSION.SDK);
            build.put("version", buildVersion);


            build.put("DEVICE", Build.DEVICE);
            build.put("ID", Build.ID);
            build.put("BOARD", Build.BOARD);
            build.put("getRadioVersion", Build.getRadioVersion());
//        json.put("getSerial", Build.getSerial());
            build.put("BOOTLOADER", Build.BOOTLOADER);
            build.put("BRAND", Build.BRAND);
            build.put("DISPLAY", Build.DISPLAY);
            build.put("FINGERPRINT", Build.FINGERPRINT);
            build.put("HARDWARE", Build.HARDWARE);
            build.put("HOST", Build.HOST);
            build.put("MANUFACTURER", Build.MANUFACTURER);
            build.put("MODEL", Build.MODEL);
            build.put("PRODUCT", Build.PRODUCT);
            build.put("TAGS", Build.TAGS);
            build.put("TYPE", Build.TYPE);
            build.put("USER", Build.USER);
            build.put("CPU_ABI", Build.CPU_ABI);
            build.put("CPU_ABI2", Build.CPU_ABI2);
            build.put("RADIO", Build.RADIO);
            build.put("SERIAL", Build.SERIAL);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                JSONArray array1 = new JSONArray();
                for (String value : Build.SUPPORTED_32_BIT_ABIS) {
                    array1.put(value);
                }
                build.put("SUPPORTED_32_BIT_ABIS", array1);
                JSONArray array2 = new JSONArray();
                for (String value : Build.SUPPORTED_64_BIT_ABIS) {
                    array2.put(value);
                }
                build.put("SUPPORTED_64_BIT_ABIS", array2);
                JSONArray array3 = new JSONArray();
                for (String value : Build.SUPPORTED_ABIS) {
                    array3.put(value);
                }
                build.put("SUPPORTED_ABIS", array3);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        Log.i("Alex", build.toString());
    }

    public static String getAndroidOsVersion() {
        return "Android " + Build.VERSION.RELEASE;
    }

    public static String getBrand() {
        return Build.BRAND;
    }

    public static String getModel() {
        return Build.MODEL;
    }

    public static String getDeviceId(Context context) {
        String deviceIdKey = "deviceIdKey";
        @SuppressLint("HardwareIds")
        String deviceId = "";
        if (context != null && context.getContentResolver() != null) {
            deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (TextUtils.isEmpty(deviceId)) {
                SharedPreferences sp = context.getSharedPreferences("SHARE_NAME", Context.MODE_PRIVATE);
                deviceId = sp.getString(deviceIdKey, "");
                if (TextUtils.isEmpty(deviceId)) {
                    deviceId = UUID.randomUUID().toString().replace("-", "");
                    sp.edit().putString(deviceIdKey, deviceId).commit();
                }
            }
        }
        return deviceId;

    }

    private static final String[] huaweiRongyao = {
            "hwH60",    //荣耀6
            "hwPE",     //荣耀6 plus
            "hwH30",    //3c
            "hwHol",    //3c畅玩版
            "hwG750",   //3x
            "hw7D",      //x1
            "hwChe2",      //x1
    };

    public static String getDeviceInfo() {
        String handSetInfo =
                "手机型号：" + Build.DEVICE +
                        "\n系统版本：" + Build.VERSION.RELEASE +
                        "\nSDK版本：" + Build.VERSION.SDK_INT;
        return handSetInfo;
    }

    public static String getDeviceModel() {
        return Build.DEVICE;
    }

    public static boolean isHuaWeiRongyao() {
        int length = huaweiRongyao.length;
        for (int i = 0; i < length; i++) {
            if (huaweiRongyao[i].equals(getDeviceModel())) {
                return true;
            }
        }
        return false;
    }
}
