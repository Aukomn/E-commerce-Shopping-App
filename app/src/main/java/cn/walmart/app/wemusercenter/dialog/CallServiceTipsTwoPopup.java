package cn.walmart.app.wemusercenter.dialog;

import static com.blankj.utilcode.util.SnackbarUtils.getView;
import static cn.walmart.app.wemutil.PermissionsUtils.callPermissions;

import android.Manifest;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemusercenter.PersonalInfoFragment;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.H5WebFragment;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.constant.Constant;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;

//放置位置说明
public class CallServiceTipsTwoPopup extends BasePopupWindow implements EasyPermissions.PermissionCallbacks {

    private Fragment context;
    public LinearLayout lila_phone, lila_line;
    private String nickName;
    private String mobile;
    private String headPicUrl;
    private String city = "";
    private String unionid = "";

    public CallServiceTipsTwoPopup(Fragment context) {
        super(context);
        this.context = context;
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.dialog_service_two);
    }

    protected void initView() {

        try {
            UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            nickName = userInfoBean.getNickname();
            mobile = userInfoBean.getMobile();
            headPicUrl = userInfoBean.getHeadPicUrl();
            unionid = userInfoBean.getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }

        city = ShareInfo.getInstance().getCityName();
        lila_phone = findViewById(R.id.lila_phone);
        lila_line = findViewById(R.id.lila_line);
        ImageView cancel = findViewById(R.id.cancel);
        cancel.setOnClickListener(view -> dismiss());
        lila_phone.setOnClickListener(v -> {

            if (callEnable()) {
                AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
                dismiss();
            } else {
                PermissionsUtils.getInstance((context), isSuccess -> {
                    if (isSuccess) {
                        AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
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
        lila_line.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AccountHelper.getInstance().isLogin()) {

                    JSONObject result = new JSONObject();
                    try {
                        result.put("nickName", nickName);
                        result.put("mobile", mobile);
                        result.put("avatar", headPicUrl);
                        result.put("createTime", DateUtil.getCurrentTime("yyyy-MM-dd HH:mm:ss"));
                        result.put("city", city);
                        result.put("unionid", unionid);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ((SupportFragment) context.getParentFragment()).start(H5WebFragment.getInstance("https://h5-qa-happ.walmartmobile.cn/customer_service/index.html?h5QueryData=" + result.toString()));
                    dismiss();
                } else {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed((BaseFragment) context, null);
                }

            }
        });
    }

    public boolean callEnable() {
        return EasyPermissions.hasPermissions(getContext(), callPermissions());
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        Log.e("onPermissions", "CallServiceTipsPopuponPermissionsGranted requestCode=" + requestCode);
        AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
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
                        AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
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