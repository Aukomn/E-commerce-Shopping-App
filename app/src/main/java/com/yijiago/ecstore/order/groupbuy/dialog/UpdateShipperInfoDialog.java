package com.yijiago.ecstore.order.groupbuy.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: UpdateShipperInfoDialog
 * Description: 修改提货人信息弹框
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.dialog
 * @date 2021/6/27 10:33 PM
 */
public class UpdateShipperInfoDialog extends BaseDialog {
    /**
     * 提货人
     */
    private EditText etShipperName;
    /**
     * 提货人的手机号
     */
    private EditText etShipperMobile;

    private UpdateCallBack callBack;

    public UpdateShipperInfoDialog(Context context) {
        super(context);
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.BOTTOM);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_update_shipper_info, parent, false);

        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            UpdateShipperInfoDialog.this.dismiss();
        });

        //确定
        view.findViewById(R.id.tv_submit).setOnClickListener(view1 -> {
            saveChangeTakeDelivery(etShipperName.getText().toString().trim(), etShipperMobile.getText().toString().trim());
        });

        etShipperName = view.findViewById(R.id.et_shipper_name);
        etShipperMobile = view.findViewById(R.id.et_shipper_mobile);

        return view;
    }

    /**
     * 设置数据
     */
    public void setData(String name, String mobile) {
        if (!TextUtils.isEmpty(name)) {
            etShipperName.setText(name);
        }
        if (!TextUtils.isEmpty(mobile)) {
            etShipperMobile.setText(mobile);
        }
    }

    /**
     * 保存提货人信息
     * @param receiverName  自提人
     * @param receiverMobile 自提人的手机号
     */
    @SuppressLint("CheckResult")
    private void saveChangeTakeDelivery(String receiverName, String receiverMobile) {
        if (TextUtils.isEmpty(receiverName)) {
            ToastUtil.alert(getContext(), "请输入自提人");
            return;
        }
        if (TextUtils.isEmpty(receiverMobile)) {
            ToastUtil.alert(getContext(), "请输入自提人的手机号");
            return;
        }
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("receiverName", receiverName);
        options.put("receiverMobileNo", receiverMobile);
        RetrofitClient.getInstance().getNewApiService()
                .saveChangeTakeDelivery(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    DialogUtil.dismissLoadingDialog();
                    if (callBack != null) {
                        callBack.onCallBack(receiverName, receiverMobile);
                    }
                    UpdateShipperInfoDialog.this.dismiss();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public void setUpdateCallBack(UpdateCallBack callBack) {
        this.callBack = callBack;
    }

    public interface UpdateCallBack {
        void onCallBack(String name, String mobile);
    }
}
