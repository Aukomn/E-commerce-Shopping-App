package cn.walmart.app.wemutil;

import android.Manifest;
import android.content.Context;

import pub.devrel.easypermissions.EasyPermissions;

public class PermissionsUtils {
    //定位所需权限
    public static String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    //手机状态所需权限
    public static String[] readPhoneStatePermissions() {
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }

    //是否有手机状态权限
    public boolean readPhoneStateEnable(Context context) {
        return EasyPermissions.hasPermissions(context, readPhoneStatePermissions());
    }
}
