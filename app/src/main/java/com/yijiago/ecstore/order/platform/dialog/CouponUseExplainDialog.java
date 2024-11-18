package com.yijiago.ecstore.order.platform.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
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
 * Description: 优惠券使用说明
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.dialog
 * @date 2021/6/27 10:33 PM
 */
public class CouponUseExplainDialog extends BaseDialog {
    private TextView tvTitle;
    private TextView tvDesc;
    private String mEntryType;

    public CouponUseExplainDialog(Context context, String entryType) {
        super(context);
        this.mEntryType = entryType;
        getEntryTerm();
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.CENTER);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.MATCH_PARENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_conpou_use_explain, parent, false);
        view.findViewById(R.id.btn_known).setOnClickListener(view12 -> {
            CouponUseExplainDialog.this.dismiss();
        });
        tvDesc = view.findViewById(R.id.tv_desc);
        tvTitle = view.findViewById(R.id.tv_title);
        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    /**
     * 获取商品促销信息
     */
    @SuppressLint("CheckResult")
    private void getEntryTerm() {
        Map<String, Object> options = new HashMap<>();
        options.put("entryType", mEntryType);
        options.put("companyId", "2100001");
        options.put("status", "1");
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTerm(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    tvTitle.setText(infoBean.title);
                    tvDesc.setText(Html.fromHtml(infoBean.content));
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

}
