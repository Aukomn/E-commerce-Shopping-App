package cn.walmart.app.platform.about.dialog;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import cn.walmart.app.R;
import cn.walmart.app.dialog.BottomDialog;
import cn.walmart.app.utils.AppUtil;

public class ServiceDialog extends BottomDialog {

    public ServiceDialog(@NonNull Activity activity) {
        super(activity);
    }

    @NonNull
    @Override
    protected View createContentView() {
        View view= LayoutInflater.from(activity).inflate(R.layout.dialog_service,null);
        TextView cancel = view.findViewById(R.id.cancel);
        TextView tv_call_phone = view.findViewById(R.id.tv_call_phone);
        tv_call_phone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(v.getRootView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();

                Dexter.withActivity(activity)
                        .withPermission(Manifest.permission.CALL_PHONE)
                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                super.onPermissionGranted(response);

                                AppUtil.makeSafePhoneCall(getContext(), tv_call_phone.getText().toString());
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        return view;
    }
}
