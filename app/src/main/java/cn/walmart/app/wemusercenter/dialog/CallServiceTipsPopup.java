package cn.walmart.app.wemusercenter.dialog;

import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.AppUtil;
import razerdp.basepopup.BasePopupWindow;

//放置位置说明
public class CallServiceTipsPopup extends BasePopupWindow {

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
            PermissionsUtils.getInstance((context), isSuccess -> AppUtil.makeSafePhoneCall(getContext(), "400-079-2999")).showPermissionDialog(PermissionsUtils.PERMISSION_CALL_PHONE);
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
//    private String[] neededPermissions() {
//        return new String[]{Manifest.permission.CALL_PHONE};
//    }
}