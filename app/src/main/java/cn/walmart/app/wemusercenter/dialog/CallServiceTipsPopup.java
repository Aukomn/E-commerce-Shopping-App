package cn.walmart.app.wemusercenter.dialog;

import static com.blankj.utilcode.util.SnackbarUtils.getView;

import static cn.walmart.app.wemutil.ContextUtil.getActivity;
import static cn.walmart.app.wemutil.PermissionsUtils.callPermissions;
import static cn.walmart.app.wemutil.PermissionsUtils.necessaryPermissions;

import android.Manifest;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.AppUtil;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;

//放置位置说明
public class CallServiceTipsPopup extends BasePopupWindow implements EasyPermissions.PermissionCallbacks {

    private Fragment context;

    public CallServiceTipsPopup(Fragment context) {
        super(context);
        this.context = context;
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.dialog_service);
    }

    private void initView() {
        TextView tv_call_phone = findViewById(R.id.tv_call_phone);
        TextView cancel = findViewById(R.id.cancel);


        cancel.setOnClickListener(view -> dismiss());

        tv_call_phone.setOnClickListener(v -> {

            if (callEnable()) {
                AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
            } else {
                PermissionsUtils.getInstance((context), isSuccess -> {
                    if (isSuccess) {
                        AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
                    }
                }).showPermissionDialog(PermissionsUtils.PERMISSION_CALL_PHONE);
            }

//            String[] permissions = neededPermissions();
//            if (!EasyPermissions.hasPermissions(getContext(), permissions)) {
//                permissionExplainPopup = new PermissionExplainPopup(getContext());
//                permissionExplainPopup.setContent("拨打电话权限使用说明：\n用于打电话给客服").showPopupWindow();
//            }
//
//            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
//                    .with(v, "权限被拒绝，请授权后使用")
//                    .withOpenSettingsButton(R.string.str_opening)
//                    .build();
//            //联系客服电话
//            Dexter.withActivity(getContext())
//                    .withPermission(Manifest.permission.CALL_PHONE)
//                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
//                        @Override
//                        public void onPermissionGranted(PermissionGrantedResponse response) {
//                            super.onPermissionGranted(response);
//                            if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
//                                permissionExplainPopup.dismiss();
//                            }
//                            AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
//                        }
//                        @Override
//                        public void onPermissionDenied(PermissionDeniedResponse response) {
//                            super.onPermissionDenied(response);
//                            if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
//                                permissionExplainPopup.dismiss();
//                            }
//                        }
//                    }))
//                    .check();
        });
    }

    public boolean callEnable() {
        return EasyPermissions.hasPermissions(getContext(), callPermissions());
    }
    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        Log.e("onPermissions", "CallServiceTipsPopuponPermissionsGranted requestCode=" + requestCode);
        AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        dismiss();
        Log.e("onPermissions", "CallServiceTipsPopuponPermissionsDenied requestCode=" + requestCode);
        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                .with(getView(), "权限被拒绝，请授权后使用")
                .withOpenSettingsButton(R.string.str_opening)
                .build();

        Dexter.withActivity(context.getActivity())
                .withPermission(Manifest.permission.CALL_PHONE)
                .withListener(new CompositePermissionListener(new BasePermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        super.onPermissionGranted(response);
                        AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
                    }
                }, snackbarOnDeniedPermissionListener))
                .check();

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
        Log.e("onPermissions", "CallServiceTipsPopuponRequestPermissionsResult requestCode=" + requestCode);
    }
}