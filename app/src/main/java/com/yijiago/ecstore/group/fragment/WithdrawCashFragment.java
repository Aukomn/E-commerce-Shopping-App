package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.popup.PaymentKeyboardPopup;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//提现
public class WithdrawCashFragment extends BaseFragment {

    @BindView(R.id.cash_amount)
    SeaEditText cash_amount;

    @BindView(R.id.withdraw_cash_button)
    Button withdraw_cash_button;

    @BindView(R.id.cash_all_amount)
    TextView cash_all_amount;

    @BindView(R.id.can_cash_out_amount)
    TextView can_cash_out_amount;

    @BindView(R.id.can_cash_amount)
    TextView can_cash_amount;

    public static final String AMOUNT = "amount";
    String amount;

    private boolean isSign;//是否签约

    PaymentKeyboardPopup mPaymentKeyboardPopup;

    public static WithdrawCashFragment newInstance(String amount) {
        final Bundle bundle = new Bundle();
        bundle.putString(AMOUNT, amount);

        WithdrawCashFragment withdrawCashFragment = new WithdrawCashFragment();
        withdrawCashFragment.setArguments(bundle);

        return withdrawCashFragment;
    }

    @OnClick({R.id.iv_goback, R.id.withdraw_cash_button, R.id.cash_all_amount, R.id.cash_amount})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.withdraw_cash_button:
                if (Double.parseDouble(cash_amount.getText().toString().trim()) <= 50) {
                    ToastUtil.alertCenter(getContext(),"申请提现失败，提现佣金应该大于50元");
                    return;
                }
                if(Double.parseDouble(cash_amount.getText().toString().trim())>Double.parseDouble(amount)){
                    ToastUtil.alertCenter(getContext(),"提现金额大于可提现金额");
                    return;
                }
                if(!isSign){
                    start(new PerfectIdentityFragment(Double.parseDouble(cash_amount.getText().toString().trim())));
                    return;
                }
                cashOut();
                break;
            case R.id.cash_all_amount:
                DecimalFormat formater = new DecimalFormat();
                formater.setMaximumFractionDigits(2);
                formater.setGroupingSize(0);
                formater.setRoundingMode(RoundingMode.FLOOR);
                String amountText = formater.format(Double.valueOf(amount));
                cash_amount.setText(amountText);

                if (mPaymentKeyboardPopup == null) {
                    mPaymentKeyboardPopup = new PaymentKeyboardPopup(getContext());
                    mPaymentKeyboardPopup.withEditText(cash_amount);
                    mPaymentKeyboardPopup.mCallBack = new PaymentKeyboardPopup.ConfirmCallBack() {
                        @Override
                        public void confirm() {
                            if (Double.parseDouble(cash_amount.getText().toString().trim()) <= 50) {
                                ToastUtil.alertCenter(getContext(),"申请提现失败，提现佣金应该大于50元");
                                return;
                            }
                            if(Double.parseDouble(cash_amount.getText().toString().trim())>Double.parseDouble(amount)){
                                ToastUtil.alertCenter(getContext(),"提现金额大于可提现金额");
                                return;
                            }
                            if(!isSign){
                                start(new PerfectIdentityFragment(Double.parseDouble(cash_amount.getText().toString().trim())));
                                return;
                            }
                            cashOut();
                        }
                    };
                }
                mPaymentKeyboardPopup.setCash(true, true);
                mPaymentKeyboardPopup.showPopupWindow();

                break;
            case R.id.cash_amount:
                if (mPaymentKeyboardPopup == null) {
                    mPaymentKeyboardPopup = new PaymentKeyboardPopup(getContext());
                    mPaymentKeyboardPopup.withEditText(cash_amount);
                    mPaymentKeyboardPopup.mCallBack = new PaymentKeyboardPopup.ConfirmCallBack() {
                        @Override
                        public void confirm() {
                            if (Double.parseDouble(cash_amount.getText().toString().trim()) <= 50) {
                                ToastUtil.alertCenter(getContext(),"申请提现失败，提现佣金应该大于50元");
                                return;
                            }
                            if(Double.parseDouble(cash_amount.getText().toString().trim())>Double.parseDouble(amount)){
                                ToastUtil.alertCenter(getContext(),"提现金额大于可提现金额");
                                return;
                            }
                            if(!isSign){
                                start(new PerfectIdentityFragment(Double.parseDouble(cash_amount.getText().toString().trim())));
                                return;
                            }
                            cashOut();
                        }
                    };
                }
                mPaymentKeyboardPopup.setCash(true, false);
                mPaymentKeyboardPopup.showPopupWindow();
                break;
        }
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        amount = getArguments().getString(AMOUNT);
        can_cash_amount.setText("可提现佣金￥"+amount);

        cash_amount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                withdraw_cash_button.setEnabled(!TextUtils.isEmpty(s));
            }
        });

        getCheckCaptain();
    }

    private void getCheckCaptain() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
                    isSign = checkCaptainBean.getData().getSign() == 1;
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void cashOut() {

        Map<String, Object> options = new HashMap<>();
        options.put("cashAmount", cash_amount.getText().toString());
        options.put("openId", "owPSa5ds7Up63cEfcqMvS0iF37Ag");
        options.put("companyId", "2100001");
        /*//手续费
        options.put("poundage","1");
        //商家ID
        options.put("merchantId","1122");
        //礼金卡回收提现的卡号
        options.put("cardCode","");*/

        RetrofitClient.getInstance().getNewApiService()
                .cashOut(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(withdrawalResultBean -> {
                    hideLoading();
                    if ("0".equals(withdrawalResultBean.getCode())) {
                        ToastUtil.alert(getContext(), "提现成功");
                        pop();
                    } else {
                        ToastUtil.alert(getContext(), "提现失败");
                    }

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }


    @Override
    protected int getLayoutId() {
        return R.layout.withdraw_cash_fragment;
    }
}
