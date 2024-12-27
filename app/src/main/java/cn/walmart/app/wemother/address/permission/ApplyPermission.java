package cn.walmart.app.wemother.address.permission;

import android.app.Activity;
import android.os.Bundle;

/**
 * 申请权限
 */
public interface ApplyPermission {
    /** 申请权限 */
    void doApplyPermissions(Activity activity);

    /** 权限申请完成 */
    void applyPermissionSuccess();

    /** 返回结果判断 */
    void onFragmentResult(int requestCode, int resultCode, Bundle data);

    /** 页面显示 */
    void onSupportVisible();

}
