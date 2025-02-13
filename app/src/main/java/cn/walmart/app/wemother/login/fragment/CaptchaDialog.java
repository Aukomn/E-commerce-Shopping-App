package cn.walmart.app.wemother.login.fragment;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import com.dx.mobile.captcha.DXCaptchaListener;
import com.dx.mobile.captcha.DXCaptchaView;
import com.dx.mobile.captcha.DXCaptchaViewV5;
import com.dx.mobile.risk.dx.PrivacyFlag;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.constant.Constant;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/19 22:06
 * @description : 顶像无感验证弹窗
 */
public class CaptchaDialog extends Dialog {

    DXCaptchaViewV5 dxCaptcha;

    DXCaptchaListener mListener;

    public CaptchaDialog(Context context) {
        super(context, android.R.style.Theme_Holo_Dialog_NoActionBar);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_captcha);
        DXCaptchaView.setAllowPrivacyList(PrivacyFlag.ANDROID_ID | PrivacyFlag.DEVICE_ID); // 允许表示具体某项采集的FLAG值，如下表
        dxCaptcha = findViewById(R.id.cv_captcha);
        initView();
    }

    /**
     * 初始化界面控件
     */
    private void initView() {
        dxCaptcha.init(Constant.sdk.dx.DX_CAPTCHA);
        dxCaptcha.startToLoad(mListener,"success", "fail");
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        dxCaptcha.destroy();
    }

    public void setListener(DXCaptchaListener listener) {
        mListener = listener;
    }
}
