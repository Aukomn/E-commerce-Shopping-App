package com.yijiago.ecstore.platform.usercenter;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.depositcard.fragment.DepositCardPageFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberCashCouponBean;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.fragment.CardRechargeFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.CashCouponFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.IntegralFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.RebateCouponFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebFragment;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class MyWalletFragment extends BaseFragment {

    @BindView(R.id.tv_ye_amount)
    TextView tv_ye_amount;
    @BindView(R.id.tv_jiu_long_amount)
    TextView tv_jiu_long_amount;
    @BindView(R.id.tv_tong_yong_amount)
    TextView tv_tong_yong_amount;
    @BindView(R.id.tv_xian_jin_amount)
    TextView tv_xian_jin_amount;
    @BindView(R.id.tv_ji_fen_amount)
    TextView tv_ji_fen_amount;
    @BindView(R.id.tv_fan_li_amount)
    TextView tv_fan_li_amount;
    @BindView(R.id.rl_ping_an)
    RelativeLayout rl_ping_an;
    @BindView(R.id.tv_ping_an_amount)
    TextView tv_ping_an_amount;

    @Override
    protected int getLayoutId() {
        return R.layout.my_wallet_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.rl_ye, R.id.rl_jiu_long, R.id.rl_tong_yong, R.id.rl_ji_fen, R.id.rl_fan_li, R.id.rl_dian_xin, R.id.rl_ping_an})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rl_ye:
                start(new CardRechargeFragment());
                break;
            case R.id.rl_jiu_long:
                start(new JiuLongVipFragment());
                break;
            case R.id.rl_tong_yong:
                start(new DepositCardPageFragment());
                break;
            case R.id.rl_ji_fen:
                start(new IntegralFragment());
                break;
            case R.id.rl_fan_li:
                start(new RebateCouponFragment());
                break;
            case R.id.rl_dian_xin:
                start(CashCouponFragment.newInstance(tv_xian_jin_amount.getText().toString()));
                break;
            case R.id.rl_ping_an:
                toBankOpen();
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        //会员信息
        queryMemberInfo();
        //获取现金券
        loadMemberCashCoupon();
        //九龙卡金额
        getVIPCoupon();

        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if (memberInfoBean != null && memberInfoBean.getData() != null) {
            mzkList(memberInfoBean.getData().getCid());
        }

        isOpen();
    }

    private void isOpen() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .isOpen()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    boolean data = result.getData();
                    if(data){
                        querySignInfo();
                    }
                }, throwable -> {
                });
    }

    private void querySignInfo() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .querySignInfo()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.getData() != null && result.getData().getObpBank() == 1){
                        rl_ping_an.setVisibility(View.VISIBLE);
                        queryThirdAcctBalanceInfo();
                    }
                }, throwable -> {
                });
    }

    private void queryThirdAcctBalanceInfo() {
        Map<String, Object> map = new HashMap<>();
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryThirdAcctBalanceInfo(map)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.getData() != null && result.getData().getAcctInfoList() != null &&
                    !result.getData().getAcctInfoList().isEmpty()){
                        tv_ping_an_amount.setText("¥"+result.getData().getAcctInfoList().get(0).getHqBalanceDTOList().get(0).getBalance());
                    }

                }, throwable -> {
                });
    }

    public void toBankOpen(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            start(H5WebFragment.getInstance(Constant.isOnline() ?
                    "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/wallet-ping-an.html?isNeedUT=1" + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/wallet-ping-an.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

    //现金券
    private void queryMemberInfo() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, String> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);
        options.put("companyId", "2100001");
        options.put("idType", "2");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    AccountHelper.getInstance().setMemberInfo(result);

                    MemberInfoBean memberInfo = result;
                    tv_ye_amount.setText(getPrice("¥"+memberInfo.getData().getAccntInfoResponseData().getYe()));
                    tv_fan_li_amount.setText(getPrice(memberInfo.getData().getAccntInfoResponseData().getFlq()));
                    tv_ji_fen_amount.setText(((int) Float.parseFloat(memberInfo.getData().getAccntInfoResponseData().getJf())) + "");
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });

    }

    //现金券
    private void loadMemberCashCoupon() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, String> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mMobile);
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberCashCoupon(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    MemberCashCouponBean memberCashCouponBean = result;
                    tv_xian_jin_amount.setText(getPrice("" + (StringUtil.isEmpty(memberCashCouponBean.getData()) ? 0 : memberCashCouponBean.getData())));
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });

    }

    /**
     * 九龙卡金额
     */
    @SuppressLint("CheckResult")
    private void getVIPCoupon() {
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, String> option = new HashMap<>();
        option.put("mobile", mMobile);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getVIPCoupon(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.getData().getTotalAmount() > 0){
                        tv_jiu_long_amount.setText(getPrice("¥"+zHuan2(result.getData().getTotalAmount())));
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取通用卡数量
     *
     * @param cid
     */
    private void mzkList(String cid) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkList(cid, "Y", "1", "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    tv_tong_yong_amount.setText(result.getCountNum() + "张");
                }, throwable -> {
                });
    }

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice2Point(String price) {
        if (StringUtil.isEmpty(price))
            return "";
        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.indexOf(".") == -1){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.length(), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.indexOf("."), 0);
        }
        return spanColor;
    }

    //保留两位，末尾0不要
    public static String zHuan2(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }

}
