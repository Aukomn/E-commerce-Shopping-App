package cn.walmart.app.wemother.address.permission;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;

import cn.walmart.app.location.LocationManager;

/**
 * 权限代理实现类
 */
public class ProxyApplyPermissions implements ApplyPermission {

    private static final int REQUEST_CODE_OPEN_GPS = 1000;

    /** 跳转到设置,返回不走回调,需要手动处理 */
    private boolean toLocationSetting = false;

    private final ApplyPermission applyPermission;

    public ProxyApplyPermissions(ApplyPermission applyPermission) {
        this.applyPermission = applyPermission;
    }

    @Override
    public void doApplyPermissions(Activity activity) {
        Dexter.withActivity(activity)
                .withPermissions(
                        //Manifest.permission.INTERNET,
                        //Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
//                            no_permission.setVisibility(View.GONE);
                            if (LocationManager.getInstance().isGpsOPen(activity)) {
                                applyPermissionSuccess();
                            } else {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                activity.startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                                toLocationSetting = true;
                            }
                        } else {
                            if (!LocationManager.getInstance().isGpsOPen(activity)) {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                activity.startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                                toLocationSetting = true;
                            } else {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + activity.getPackageName()));
                                activity.startActivity(intent);
                            }
                        }
                    }
                })
                .check();
    }

    @Override
    public void applyPermissionSuccess() {
        applyPermission.applyPermissionSuccess();
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CODE_OPEN_GPS) {
                applyPermissionSuccess();
            }
        }
    }

    @Override
    public void onSupportVisible() {
        if (toLocationSetting) {
            toLocationSetting = false;
            if (LocationManager.getInstance().locationAndGpsEnable()) {
                applyPermissionSuccess();
            }
        }
    }

    public void setToLocationSetting(boolean toLocationSetting) {
        this.toLocationSetting = toLocationSetting;
    }
}
