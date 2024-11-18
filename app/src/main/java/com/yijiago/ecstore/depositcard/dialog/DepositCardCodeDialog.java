package com.yijiago.ecstore.depositcard.dialog;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.depositcard.bean.DepositCardItemBean;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.CountDownTimer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class DepositCardCodeDialog extends BaseDialog implements View.OnClickListener {

    ///数据
    DepositCardItemBean.TykList mCardModel;

    ///二维码图片
    ImageView mCodeImageView;

    ///二维码视图
    View mCodeView;

    ///卡号
    TextView mCardNumberView;

    //计时器
    private CountDownTimer mCountDownTimer;

    ///密码
    String mPayPassword;

    public DepositCardCodeDialog(@NonNull Context context, DepositCardItemBean.TykList model, String payPassword) {

        super(context);

        mCardModel = model;

        mPayPassword = payPassword;

        CornerBorderDrawable codeCorner = new CornerBorderDrawable();

        codeCorner.setBackgroundColor(getContext().getResources().getColor(R.color.white));

        codeCorner.setBorderWidth(SizeUtil.pxFormDip(3, getContext()));

        //codeCorner.setBorderColor(mContext.getResources().getColor(mCardModel.status == 0 ? (mCardModel.cardType == 0 ? R.color.yellow_price_color : R.color.blue_price_color) : R.color.color_666666));
        int cornerColor = R.color.default_8368ad;
        switch (mCardModel.getCardType()) {
            case DepositCardItemBean.TykList.CARD_TYPE_SAVINGS:
                cornerColor = R.color.brown_b92e32;
                break;
            case DepositCardItemBean.TykList.CARD_TYPE_COUPON:
                cornerColor = R.color.yellow_f8b846;
                break;
            case DepositCardItemBean.TykList.CARD_TYPE_DISCOUNT:
                cornerColor = R.color.purple_8368ad;
                break;
            case DepositCardItemBean.TykList.CARD_TYPE_GREEN_SAVINGS:
                cornerColor = R.color.green_8368ad;
                break;
        }
        codeCorner.setBorderColor(mContext.getResources().getColor(cornerColor));

        codeCorner.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        codeCorner.attachView(mCodeView);

        mCardNumberView.setText("NO." + mCardModel.getTrack());

        ImageLoaderUtil.displayImage(mCodeImageView, "https://" + Constant.getDomain() + "/qrcode/index.php?v=" + mCardModel.getQrCode());

        getQRCodeRequest();

        startTimer();
    }

    public void startTimer() {
        if (mCountDownTimer == null) {
            mCountDownTimer = new CountDownTimer(5 * 60 * 1000, 1000) {
                @Override
                public void onFinish() {
                    getQRCodeRequest();
                    mCountDownTimer = null;
                    startTimer();
                }

                @Override
                public void onTick(long millisLeft) {
                }
            };
            mCountDownTimer.start();
        }
    }

    public void stopTimer() {
        if (mCountDownTimer != null) {
            mCountDownTimer.stop();
        }
    }

    void getQRCodeRequest() {

        //final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        String cid = null;
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkQrcode(cid, mCardModel.getTrack())
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    //ImageLoaderUtil.displayImage(mCodeImageView,code);
                    //需要生成不同颜色的二维码(注意二维码的值取p_qrcode参数)
                    int color = Color.BLACK;
                    String payCode = result.getPaycode();
                    if (payCode != null) {
                        /*if (payCode.equals("0406")) {
                            color = ColorUtil.hex2Int("#b92e32", Color.BLACK);
                        } else if (payCode.equals("0407")) {
                            color = ColorUtil.hex2Int("#f8b846", Color.BLACK);
                        } else if (payCode.equals("0408")) {
                            color = ColorUtil.hex2Int("#8368ad", Color.BLACK);
                        }*/
                    }
                    final Bitmap qrcode = GetBitmapUtil.createQrCode(result.getQrcode(), 150, 150, color);
                    mCodeImageView.setImageBitmap(qrcode);

                }, throwable -> {
                });
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {

        window.setWindowAnimations(R.style.home_ad_animate);
        WindowManager.LayoutParams layoutParams = window.getAttributes();
        layoutParams.gravity = Gravity.CENTER;
        window.setAttributes(layoutParams);
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {

        parent.setBackgroundColor(Color.TRANSPARENT);

        View view = LayoutInflater.from(mContext).inflate(R.layout.deposit_qrcode_dialog,
                parent, false);

        mCodeImageView = view.findViewById(R.id.code_image);

        view.findViewById(R.id.refresh_code).setOnClickListener(this);

        CornerBorderDrawable corner = new CornerBorderDrawable();

        corner.setBackgroundColor(getContext().getResources().getColor(R.color.white));

        corner.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        corner.attachView(view);

        mCodeView = view.findViewById(R.id.code_container);

        mCardNumberView = view.findViewById(R.id.number);

        view.findViewById(R.id.close).setOnClickListener(this);

        return view;
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.close: {
                dismiss();

                stopTimer();
            }
            break;
            case R.id.refresh_code: {
                getQRCodeRequest();
            }
            break;
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }
}
