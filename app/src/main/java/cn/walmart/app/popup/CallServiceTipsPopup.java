package cn.walmart.app.popup;

import static com.chinapay.mobilepayment.utils.Utils.activity;

import android.Manifest;
import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.activity.CustomerServiceActivity;
import cn.walmart.app.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;

//放置位置说明
public class CallServiceTipsPopup extends BasePopupWindow {


    public CallServiceTipsPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.dialog_service);
    }

    PermissionExplainPopup permissionExplainPopup;
    private void initView() {
        TextView tv_call_phone = findViewById(R.id.tv_call_phone);
        TextView cancel = findViewById(R.id.cancel);


        cancel.setOnClickListener(view -> dismiss());

        tv_call_phone.setOnClickListener(v -> {


            String[] permissions = neededPermissions();
            if (!EasyPermissions.hasPermissions(getContext(), permissions)) {
                permissionExplainPopup = new PermissionExplainPopup(getContext());
                permissionExplainPopup.setContent("拨打电话权限使用说明：\n用于打电话给客服").showPopupWindow();
            }

            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(v, "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();
            //联系客服电话
            Dexter.withActivity(getContext())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);
                            if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                                permissionExplainPopup.dismiss();
                            }
                            AppUtil.makeSafePhoneCall(getContext(), "400-079-2999");
                        }
                        @Override
                        public void onPermissionDenied(PermissionDeniedResponse response) {
                            super.onPermissionDenied(response);
                            if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                                permissionExplainPopup.dismiss();
                            }
                        }
                    }))
                    .check();
        });
    }
    private String[] neededPermissions() {
        return new String[]{Manifest.permission.CALL_PHONE};
    }
}