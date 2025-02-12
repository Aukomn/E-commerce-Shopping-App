package cn.walmart.app.wemutil;

import android.Manifest;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import pub.devrel.easypermissions.EasyPermissions;

public class PermissionsUtils {
    private static String descCameraPermission = "您使用扫码购功能识别商品、评价商品或申请售后拍照时，我们需获取您的设备相机权限。若您拒绝，您将无法体验前述功能。";
    private static String descReadAndWritePermission = "您使用评价发布拍照或申请售后拍照时，我们需获取您的设备相机权限。若您拒绝，您将无法体验前述功能。";
    private static String descCallPhonePermission = "您在沃尔玛拨打电话时，我们需要访问您的电话权限，若您拒绝，您将无法体验前述功能";
    private static String descLocationPermission = "建议您打开位置信息，以便沃尔玛为您提供更准确的商品信息和配送服务。";
    private static String descClipPermission = "您在沃尔玛粘贴验证码、邀请码等信息时，我们需获取您的剪贴板权限。若您拒绝，您将无法体验前述功能。";

    public static final int PERMISSION_CAMERA = 1;
    public static final int PERMISSION_LOCATION = 2;
    public static final int PERMISSION_CALL_PHONE = 3;
    public static final int PERMISSION_CLIP = 4;
    public static final int PERMISSION_READ_WRITE = 5;
    private Fragment mFragment;
    private OnPermissionListener listener;
    private String desc = "";


    private static PermissionsUtils permissionsUtils;

    public static PermissionsUtils getInstance(Fragment fragment,OnPermissionListener listener) {
//        if (permissionsUtils == null){
            permissionsUtils = new PermissionsUtils(fragment, listener);
//        }
        return permissionsUtils;
    }

    public PermissionsUtils (Fragment fragment,OnPermissionListener listener){
        mFragment = fragment;
        this.listener = listener;
    }

    //定位所需权限
    public static String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }
    public static String[] callPermissions() {
        return new String[]{Manifest.permission.CALL_PHONE};
    }
    public static String[] CarmPermissions() {
        return new String[]{Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_EXTERNAL_STORAGE};
    }

    public void showPermissionDialog(int type) {
        if (isHasPermission(type)) {
            listener.isResult(true);
        } else {
            Dialog dialog = new Dialog(mFragment.getContext());
            dialog.setContentView(R.layout.dialog_request_permission_hint);
            Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(params);
            Button cancelButton = dialog.findViewById(R.id.btnCancel);
            Button confirmButton = dialog.findViewById(R.id.btnConfirm);
            TextView textView = dialog.findViewById(R.id.tvContent);
            switch (type) {
                case PERMISSION_CALL_PHONE:
                    desc = descCallPhonePermission;
                    break;
                case PERMISSION_LOCATION:
                    desc = descLocationPermission;
                    break;
                case PERMISSION_CAMERA:
                    desc = descCameraPermission;
                    break;
                case PERMISSION_READ_WRITE:
                    desc = descReadAndWritePermission;
                    break;
                case PERMISSION_CLIP:
                    desc = descClipPermission;
                    break;
                default:
                    desc = "沃尔玛需要获取相关权限，以便提供服务。";
            }
            textView.setText(desc);
            cancelButton.setOnClickListener(v -> {
                listener.isResult(false);
                dialog.dismiss();
            });
            confirmButton.setOnClickListener(v -> {
                listener.isResult(true);
                EasyPermissions.requestPermissions(mFragment,desc,9001,getPermission(type));
                dialog.dismiss();
            });
            dialog.show();
        }
    }

    public static boolean isHasPermission(int type) {
        String[] per = getPermission(type);
        if (per != null){
            return EasyPermissions.hasPermissions(App.getInstance(),per);
        }else {
            return false;
        }
    }

    private static String[] getPermission(int type){
        String[] permissionPerm;
        switch (type) {
            case PERMISSION_CALL_PHONE:
                permissionPerm = new String[]{Manifest.permission.CALL_PHONE};
                break;
            case PERMISSION_LOCATION:
                permissionPerm = new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION};
                break;
            case PERMISSION_CAMERA:
                permissionPerm = new String[]{Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_MEDIA_IMAGES,
                                Manifest.permission.READ_EXTERNAL_STORAGE};
                break;
            case PERMISSION_READ_WRITE:
                permissionPerm = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE};
                break;
            case PERMISSION_CLIP:
                permissionPerm = new String[]{"android.permission.READ_CLIPBOARD"};
                break;
            default:
                permissionPerm = null;
        }
        return permissionPerm;
    }



    public interface OnPermissionListener {
        void isResult(boolean isSuccess);
    }
}
