package cn.walmart.app.platform.about.dialog;


import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.nostra13.universalimageloader.utils.L;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.fragment.CountDownTimerButton;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.login.fragment.LoginFragment;
import cn.walmart.app.platform.about.event.GoHomeEvent;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.RSAEncryption;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.AppBaseContainer;
import cn.walmart.app.widget.SeaEditText;
import cn.walmart.app.widget.dialog.BaseDialog;
import cn.walmart.app.widget.dialog.NewBaseDialog;
import cn.walmart.app.widget.dialog.SeaDialog;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.Observable;
import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: AnnulAccountDialog
 * Description: 注销账号
 */
public class AnnulAccountDialog extends Dialog implements View.OnClickListener {
    private final String moblie;
    private TextView tv_code_error;
    private TextView dialog_phone;
    private Button bt_annul;
    private CountDownTimerButton countDownTimerButton;

    @BindView(R.id.ed_annul)
    SeaEditText ed_annul;
    Context context;

    public AnnulAccountDialog(Context context, String moblie) {
        super(context);
        this.context = context;
        this.moblie = moblie;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);    // 获取窗口对象
        Window window = getWindow();
        if (window != null) {
            // 设置背景为透明
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            onConfigure(window);
        }
        setContentView(R.layout.dialog_annul_login);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        tv_code_error = findViewById(R.id.tv_code_error);
        dialog_phone = findViewById(R.id.dialog_phone);
        if (!TextUtils.isEmpty(moblie)) {
            dialog_phone.setText("发送短信验证码到手机\n" + moblie);

        }
        countDownTimerButton = findViewById(R.id.count_down_text);
        ed_annul = findViewById(R.id.ed_annul);
        bt_annul = findViewById(R.id.bt_annul);
        findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            AnnulAccountDialog.this.dismiss();
        });
        countDownTimerButton.setClickBeffor("获取验证码");
        countDownTimerButton.setClickAfter("s");
        countDownTimerButton.setTextColor("#2C68FF");
        countDownTimerButton.setOnClickListener(this);
        findViewById(R.id.bt_annul).setOnClickListener(this);
        ed_annul.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入的内容变化的监听
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bt_annul.setEnabled(s.length() == 6);
            }
        });
    }

//    //验证码错误，请重新输入
//    @NonNull
//    @Override
//    public View getContentView(AppBaseContainer parent) {
//
//
//
//        return view;
//    }

    public void onConfigure(Window window) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.CENTER);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = (int) (ScreenUtil.getDisplayWidth() * 0.8);
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    /**
     * EditText获取焦点并显示软键盘
     */
    public void showSoftInputFromWindow(EditText editText) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
        editText.setFocusable(true);
        editText.requestFocus();
        imm.showSoftInput(editText,0);
    }


    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.count_down_text:

//                countDownTimerButton.setStartTimerFlag(false);
                showSoftInputFromWindow(ed_annul);
                getSmsCode();
                break;
            case R.id.bt_annul:


                annulAccount();
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        dismiss();
//                        EventBus.getDefault().post(new GoHomeEvent());
//                    }
//                }, 500);

                break;
        }

    }

    public void countDown() {
        countDownTimerButton.setStartTimerFlag(true);

//        countDownTimerButton.startTimer();
    }

    @SuppressLint("CheckResult")
    public void getSmsCode() {

        countDown();
        Map<String, Object> options = new HashMap<>();
        options.put("scene", 3);

        RetrofitClient.getInstance()
                .getNewApiService()
                .unnulCode(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                    } else {
                        ToastUtil.alertDefault(context, result.getMsg());
                    }
                    Log.i("注销 获取验证码", result.isSuccessful() + "");

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alertDefault(context, throwable.getMessage());
                });

    }

    @SuppressLint("CheckResult")
    public void annulAccount() {
        DialogUtil.showYJGLoadingDialog(context);
        Map<String, Object> options = new HashMap<>();
        options.put("scene", 3);
        options.put("captchas", ed_annul.getText().toString());

        RetrofitClient.getInstance()
                .getNewApiService()
                .unnulVerifiCode(options)
                .subscribeOn(Schedulers.io())
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(registerResponse -> {
                    if (registerResponse.getCode().equals("0")) {
                        tv_code_error.setVisibility(View.GONE);
                        return RetrofitClient.getInstance().getNewApiService().logOffAdd().subscribeOn(Schedulers.io()).timeout(5, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread());
                    } else {
                        if ("010019".equals(registerResponse.getCode())||"010018".equals(registerResponse.getCode())) {
                            //010205注销账号时输入已过期的验证码
//                        ed_annul.setError("验证码错误");
                            tv_code_error.setVisibility(View.VISIBLE);
                        } else {
                            tv_code_error.setVisibility(View.GONE);
                            ToastUtil.alertDefault(context, !TextUtils.isEmpty(registerResponse.getMessage()) ? registerResponse.getMessage() : "注销失败");
                        }
                        DialogUtil.dismissYJGLoadingDialog();
                        return Observable.empty();
                    }
                }).flatMap(logOffAddResponse -> {
                    if (logOffAddResponse.getCode().equals("0")) {
                        return RetrofitClient.getInstance().getNewApiService().logOffUpdate("默认注销原因").subscribeOn(Schedulers.io()).timeout(5, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread());
                    } else {

                        // 返回一个空的 Observable 表示错误
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertDefault(context, !TextUtils.isEmpty(logOffAddResponse.getMessage()) ? logOffAddResponse.getMessage() : "注销失败");

                        return Observable.empty();
                    }
                })
                .subscribe(finalResult -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (finalResult.getCode().equals("0")) {
                        ToastUtil.alertDefault(context, "注销成功");
                        tv_code_error.setVisibility(View.GONE);
                        AccountHelper.getInstance().emptyLoginData();
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                dismiss();
                                EventBus.getDefault().post(new GoHomeEvent());
                            }
                        }, 500);

//                        Intent intent = LoginBaseActivity.getIntentWithFragment(context, LoginFragment.class);
//                        context.startActivity(intent);

                    } else {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertDefault(context, finalResult.getMessage());
//                        tv_code_error.setVisibility(View.VISIBLE);
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    tv_code_error.setVisibility(View.GONE);
//                    L.e("YAN",!TextUtils.isEmpty(throwable.getMessage()) ? throwable.getMessage() : "注销失败");
                    ToastUtil.alertDefault(context,  "注销失败");
//                    ToastUtil.alert(context, throwable.getMessage());
                });

    }

}
