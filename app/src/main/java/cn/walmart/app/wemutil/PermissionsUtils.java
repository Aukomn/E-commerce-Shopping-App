package cn.walmart.app.wemutil;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import pub.devrel.easypermissions.EasyPermissions;

public class PermissionsUtils {
    private String descCameraPermission = "您使用扫码购功能识别商品、评价商品或申请售后拍照时，我们需获取您的设备相机权限。若您拒绝，您将无法体验前述功能。";
    private String descReadAndWritePermission = "您使用评价发布拍照或申请售后拍照时，我们需获取您的设备相机权限。若您拒绝，您将无法体验前述功能。";
    private String descCallPhonePermission = "拨打沃尔玛客服电话";
    private String descLocationPermission = "建议您打开位置信息，以便沃尔玛为您提供更准确的商品信息和配送服务。";
    private String descClipPermission = "您在沃尔玛粘贴验证码、邀请码等信息时，我们需获取您的剪贴板权限。若您拒绝，您将无法体验前述功能。";


    //定位所需权限
    public static String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    //手机状态所需权限
    public static String[] readPhoneStatePermissions() {
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }



    private void showPermissionDialog(int type) {
        Dialog dialog = new Dialog(App.getInstance());
        dialog.setContentView(R.layout.dialog_request_permission_hint);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        dialog.getWindow().setAttributes(params);
        Button cancelButton = dialog.findViewById(R.id.btnCancel);
        Button confirmButton = dialog.findViewById(R.id.btnConfirm);
        TextView textView = dialog.findViewById(R.id.tvContent);
        switch (type){
            case 1:
                textView.setText(descCallPhonePermission);
            break;
            case 2:
                textView.setText(descLocationPermission);
                break;
            case 3:
                textView.setText(descCameraPermission);
                break;
            case 4:
                textView.setText(descReadAndWritePermission);
                break;
            case 5:
                textView.setText(descClipPermission);
                break;
        }
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        confirmButton.setOnClickListener(v -> {

        });
        dialog.show();
    }

    public static boolean isHasPermission(int type){

        return false;
    }
    //是否有手机状态权限
    public boolean readPhoneStateEnable() {
        return EasyPermissions.hasPermissions(App.getInstance(), readPhoneStatePermissions());
    }
}
