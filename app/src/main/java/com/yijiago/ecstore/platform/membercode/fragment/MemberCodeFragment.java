package com.yijiago.ecstore.platform.membercode.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.coupon.fragment.MyCouponFragment;
import com.yijiago.ecstore.depositcard.bean.DepositCardItemBean;
import com.yijiago.ecstore.depositcard.fragment.DepositCardPageFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberCashCouponBean;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.PromotionMsgBean;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.platform.membercode.bean.MemberBannerBean;
import com.yijiago.ecstore.platform.usercenter.JiuLongVipFragment;
import com.yijiago.ecstore.platform.usercenter.UserCenterFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.CashCouponFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.IntegralFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.RebateCouponFragment;
import com.yijiago.ecstore.popup.ImageCartPopup;
import com.yijiago.ecstore.popup.RechargePopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.H5WebFragment;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.utils.WidgetJumpHelper;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.dialog.IntegralDialog;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 会员码
 * 需要的接口    userCommissionAccount  getAdSource  getFjUserQrcode mzkList
 */
public class MemberCodeFragment extends BaseFragment {

    public static final String OPEN_URL = "openUrl";

    public static SupportFragment newInstance(String openUrl) {
        MemberCodeFragment fragment = new MemberCodeFragment();
        Bundle bundle = new Bundle();
        bundle.putString(OPEN_URL, openUrl);
        fragment.setArguments(bundle);
        return fragment;
    }

    //    @BindView(R.id.tv_deposit_card_amount)
//    TextView mTvDepositCardAmount;
    @BindView(R.id.mobile)
    TextView mMobile;
    @BindView(R.id.iv_vip)
    ImageView mVip;
    @BindView(R.id.valid_time)
    TextView mValidTime;
    @BindView(R.id.consume_per_year)
    TextView mConsumePerYear;
    @BindView(R.id.rebate)
    TextView mRebate;
    @BindView(R.id.card)
    TextView mCard;
    @BindView(R.id.integral)
    TextView mIntegral;
    @BindView(R.id.card_number)
    TextView mCardNumber;
    @BindView(R.id.close)
    ImageView mClose;
    @BindView(R.id.ly_top)
    FrameLayout mLyTop;
    @BindView(R.id.ly_title_bar)
    LinearLayout mLyTitleBar;
    @BindView(R.id.avatar)
    ImageView mAvatar;
    @BindView(R.id.tv_member_growth_value)
    TextView mTvMemberGrowthValue;
    @BindView(R.id.tv_year_monetary)
    TextView mTvYearMonetary;
    @BindView(R.id.ll_year_monetary)
    LinearLayout mLlYearMonetary;
    @BindView(R.id.ll_member_growth_value)
    LinearLayout mLlMemberGrowthValue;
    @BindView(R.id.rebate_container)
    LinearLayout mRebateContainer;
    @BindView(R.id.tv_text_card)
    TextView mTvTextCard;
    @BindView(R.id.card_container)
    LinearLayout mCardContainer;
    //    @BindView(R.id.tv_text_deposit_card)
//    TextView mTvTextDepositCard;
//    @BindView(R.id.deposit_card_container)
//    LinearLayout mDepositCardContainer;
    @BindView(R.id.tv_text_integral)
    TextView mTvTextIntegral;
    @BindView(R.id.integral_container)
    LinearLayout mIntegralContainer;
    @BindView(R.id.tip)
    TextView mTip;
    @BindView(R.id.banner)
    Banner mBanner;
    @BindView(R.id.container)
    ScrollView mContainer;
    @BindView(R.id.tv_title_name)
    TextView mTvTitleName;
    @BindView(R.id.ll_member_info_bg)
    LinearLayout mLlMemberInfoBg;
    @BindView(R.id.ll_member_info_top_bg)
    LinearLayout mLlMemberInfoTopBg;
    @BindView(R.id.ll_card_info)
    LinearLayout mLlCardInfo;
    @BindView(R.id.qrcode)
    ImageView mQrCodeIV;

    @BindView(R.id.general_card)
    LinearLayout generalCard;

    //现金券布局
    @BindView(R.id.cash_coupon_linear)
    LinearLayout cashCouponLinear;

    @BindView(R.id.tv_text_cash_coupon)
    TextView cashCouponTextView;

    @BindView(R.id.tv_text_cash_coupon_amount)
    TextView cashCouponAmountTextView;

    @BindView(R.id.jiu_long_amount)
    TextView jiu_long_amount;

    @BindView(R.id.iv_plus)
    ImageView iv_plus;
    @BindView(R.id.iv_jiu_long)
    ImageView iv_jiu_long;
    @BindView(R.id.ll_bank)
    LinearLayout ll_bank;
    @BindView(R.id.iv_bank_more)
    ImageView iv_bank_more;
    @BindView(R.id.iv_bank_open)
    TextView iv_bank_open;
    @BindView(R.id.tv_bank_title)
    TextView tv_bank_title;
    @BindView(R.id.tv_bank_subtitle)
    TextView tv_bank_subtitle;

    @BindView(R.id.tv_open_pinan)
    TextView tv_open_pinan;

    //容器
    private ScrollView mScrollView;
    //会员码信息
    private MemberInfoBean mInfo;

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice(String price) {

        if (StringUtil.isEmpty(price))
            return "";

        price = String.format(Locale.getDefault(), "%.1f", StringUtil.parseFloat(price));


        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_member_code;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_transparent)
                .init();

        loadMemberInfo();
        //loadMemberCashCoupon();
    }

    @OnClick({R.id.close, R.id.card_container, R.id.qrcode, R.id.ly_jiu_long_amount,R.id.tv_member_growth_value,
            R.id.general_card, R.id.integral_container, R.id.cash_coupon_linear, R.id.rebate_container,
            R.id.rl_bank_item, R.id.iv_bank_open})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.close:
                pop();
                break;
            case R.id.card_container://充值
                //if(PaymentHelper.TYPE_YIN_LIAN){
                    //showRechargePopupNew();
                getPayGatewayPromotion();
                /*}else {
                    showRechargePopup();
                }*/
                break;
            case R.id.qrcode://刷新会员码

                loadQrcode();
                break;
            case R.id.general_card://通用卡
                start(new DepositCardPageFragment());
                break;
            case R.id.integral_container://积分

                /*IntegralDialog dialog = new IntegralDialog(getContext());
                dialog.show();*/
                start(new IntegralFragment());
                break;
            case R.id.rebate_container:
                start(new RebateCouponFragment());
                break;

            case R.id.cash_coupon_linear://现金券
                if(isOpenPinan){
                    toPinanBank();
                } else {
                    toPinanOpen();
                }
//                start(CashCouponFragment.newInstance(cashCouponAmountTextView.getText().toString().replace("¥","")));
//                IntegralDialog dialog = new IntegralDialog(getContext());
//                dialog.show();
                break;
            case R.id.ly_jiu_long_amount:
                // 待使用
                start(new JiuLongVipFragment());
                break;
            case R.id.tv_member_growth_value:
                start(new GrowUpDetailFragment());
                break;
            case R.id.rl_bank_item:
                if(isSignStatus){
                    toBankMore();
                }
                break;
            case R.id.iv_bank_open:
                toBankOpen();
                break;
        }
    }

    public void toBankOpen(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            /*start(H5WebFragment.getInstance(Constant.isOnline() ?
                    "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/index.html?isNeedUT=1" + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/index.html?isNeedUT=1"
                            + "&ut=" + token));*/
            start(H5WebFragment.getInstance(openUrl));
        });
    }

    public void toPinanBank(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            start(H5WebFragment.getInstance(Constant.isOnline() ?
                    "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/wallet-ping-an.html?isNeedUT=1" + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/wallet-ping-an.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

    public void toPinanOpen(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            start(H5WebFragment.getInstance(Constant.isOnline() ? "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                            + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

    public void toBankMore(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            start(H5WebFragment.getInstance(Constant.isOnline() ?
                    "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/wallet-list.html?isNeedUT=1" + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/wallet-list.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            openUrl = getArguments().getString(OPEN_URL, "");
        }
        //needRealNameAuth();
        mScrollView = findViewById(R.id.container);
        syncCid();
        isOpen();
        //九龙卡金额
        getVIPCoupon();
    }

    private void needRealNameAuth() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .needRealNameAuth()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null && result.getData()){
                        needThirdRealNameAuth();
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void needThirdRealNameAuth() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .needThirdRealNameAuth()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.getSuccess()){
                        buildClientDataAndSign(result.getData().getIdCardNoId());
                    } else {
                        startWithPop(new AuthenticationFragment());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    String openUrl;
    private void buildClientDataAndSign(String idCardNoId) {
        String androidId = getAndroidId(getContext());
        String getDeviceName = getDeviceName();
        Map<String, String> option = new HashMap<>();
        option.put("idCardNoId", idCardNoId);
        option.put("deviceID", androidId);
        option.put("deviceName", getDeviceName);
        RetrofitClient.getInstance()
                .getNewApiService()
                .buildClientDataAndSign(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    openUrl = result.getMessage();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private String getAndroidId(Context context) {
        String androidId = Settings.System.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return androidId;
    }

    public static String getDeviceName() {
        return Build.DEVICE;
    }


    private void syncCid() {
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);

        RetrofitClient.getInstance()
                .getNewApiService()
                .syncCid(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                });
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
                        ll_bank.setVisibility(View.VISIBLE);
                    }
                    querySignInfo(data);
                }, throwable -> {
                });
    }

    boolean isSignStatus;
    boolean isOpenPinan;
    private void querySignInfo(boolean data) {

        RetrofitClient.getInstance()
                .getNewApiService()
                .querySignInfo()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(data){
                        if(result.getData() != null && "1".equals(result.getData().getSignStatus())){
                            isSignStatus = true;
                            iv_bank_more.setVisibility(View.VISIBLE);
                            iv_bank_open.setVisibility(View.GONE);
                            String bankName = result.getData().getBankName();
                            String bankCardNo = result.getData().getBankCardNo();
                            if(bankName != null && bankCardNo != null){
                                tv_bank_title.setText(bankName+"("+bankCardNo.substring(bankCardNo.length()-4,bankCardNo.length())+")");
                            }
                            tv_bank_subtitle.setText("优先使用此付款方式支付");
                        } else {
                            isSignStatus = false;
                            iv_bank_more.setVisibility(View.GONE);
                            iv_bank_open.setVisibility(View.VISIBLE);
                        }
                    }
                    if(result.getData() != null && result.getData().getObpBank() == 1){
                        queryThirdAcctBalanceInfo();
                        tv_open_pinan.setVisibility(View.GONE);
                        cashCouponAmountTextView.setVisibility(View.VISIBLE);
                        isOpenPinan = true;
                    } else {
                        tv_open_pinan.setVisibility(View.VISIBLE);
                        cashCouponAmountTextView.setVisibility(View.GONE);
                        isOpenPinan = false;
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
                        cashCouponAmountTextView.setText("¥"+result.getData().getAcctInfoList().get(0).getHqBalanceDTOList().get(0).getBalance());
                    }

                }, throwable -> {
                });
    }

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
                        jiu_long_amount.setText("￥"+result.getData().getTotalAmount());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取会员码信息
     * 页面跳转已判断登陆，可以直接取存的用户信息
     */
    @SuppressLint("CheckResult")
    private void loadMemberInfo() {
        Map<String, String> options = new HashMap<>();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mobile);
        options.put("companyId", "2100001");
        options.put("idType", "2");
        if (StringUtil.isEmpty(mobile)) {
            ToastUtil.alert(getContext(), "未获取到缓存手机号");
            return;
        }
        DialogUtil.showYJGLoadingDialog(getContext());
        RetrofitClient.getInstance().getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(info -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    AccountHelper.getInstance().setMemberInfo(info);
                    //加载UI
                    onLoadMemberInfo();

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });

    }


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
                    cashCouponAmountTextView.setText("¥" + PriceUtils.zHuan2String(memberCashCouponBean.getData()));
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });


    }


    /**
     * 加载会员码图片
     */
    private void loadQrcode() {
        String cid = mInfo.getData().getCid();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getFjUserQrcode(cid)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    final Bitmap qrCodeBitmap = GetBitmapUtil.stringToBitmap(result.getMessage());
                    mQrCodeIV.setImageBitmap(qrCodeBitmap);

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    //根据用户信息加载UI
    private void onLoadMemberInfo() {

        final MemberInfoBean account = AccountHelper.getInstance().getMemberInfo();
        mInfo = account;

        //根据会员类型设置会员UI
        setMemberInfoUi(Integer.parseInt(account.getData().getCustType()));

        mMobile.setText(account.getData().getMobile());

        mTvMemberGrowthValue.setText("会员成长值" + account.getData().getAccntInfoResponseData().getCzz());
        mConsumePerYear.setText(formatPrice(account.getData().getAccntInfoResponseData().getDqxf()));

        String cmMaxDate = account.getData().getCustMemberInfoResponseData().getCmMaxDate();
        mValidTime.setText("会员有效期至" + DateUtil.formatTime(cmMaxDate, DateUtil.DateFormatYMd));

        mRebate.setText("￥"+PriceUtils.zHuan2String(account.getData().getAccntInfoResponseData().getFlq()));
        mCard.setText(PriceUtils.formatPrice(account.getData().getAccntInfoResponseData().getYe()));

        mIntegral.setText(Double.valueOf(account.getData().getAccntInfoResponseData().getJf()).intValue() + "");


        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        if (TextUtils.isEmpty(avatar)) {
            mAvatar.setImageResource(R.mipmap.default_avatar_icon);
        } else {
            Glide.with(getContext()).load(avatar).placeholder(R.mipmap.default_avatar_icon).into(mAvatar);
        }
        if (TextUtils.isEmpty(account.getData().getCid())) {
            mCardNumber.setVisibility(View.GONE);
        } else {
            mCardNumber.setVisibility(View.VISIBLE);
            String cid = account.getData().getCid();
            mCardNumber.setText("cid: " + cid.substring(0, 2) + "******" + cid.substring(cid.length() - 5, cid.length()));
        }

        List<MemberInfoBean.ConsumersPremiumInfoResponseData> consumersPremiumInfoResponseData = account.getData().getConsumersPremiumInfoResponseData();
        boolean isPlusVip = false;
        boolean isJiuLongVip = false;
        if(consumersPremiumInfoResponseData != null && consumersPremiumInfoResponseData.size() > 0){
            for(MemberInfoBean.ConsumersPremiumInfoResponseData cprData : consumersPremiumInfoResponseData){
                if("SVIP".equals(cprData.getBaseCode())){
                    isPlusVip = true;
                }
                if("VVIP".equals(cprData.getBaseCode())){
                    isJiuLongVip = true;
                }
            }
        }
        iv_plus.setVisibility(isPlusVip ? View.VISIBLE : View.GONE);
        iv_jiu_long.setVisibility(isJiuLongVip ? View.VISIBLE : View.GONE);

        //加载会员码图片
        loadQrcode();

        //获取优惠券数量
        getCouponNum();

        //获取通用卡数量
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if (memberInfoBean != null && memberInfoBean.getData() != null) {
            mzkList(memberInfoBean.getData().getCid());
        }

        //获取底部广告banner
        getAdsBannerInfo();

        /*DisplayImageOptions.Builder builder = ImageLoaderUtil.getDisplayImageOptionsBuilder(account.getCard().getP_qrcode_url());
        builder.delayBeforeLoading(0);
        builder.resetViewBeforeLoading(false);
        builder.imageScaleType(ImageScaleType.NONE);
        builder.displayer(new SimpleBitmapDisplayer());
        ImageLoaderUtil.displayImage(imageView, account.getCard().getP_qrcode_url(), builder.build());*/
    }

    /**
     * 设置会员信息ui
     */
    private void setMemberInfoUi(int type) {
        //设置会员5种等级
        setVipState(type);
        if (type == 11) {//普通会员
            //顶部标题
            mLyTitleBar.setBackgroundResource(R.mipmap.new_partner_code_bg_top);
            mClose.setImageResource(R.mipmap.ic_goback_light);
            mTvTitleName.setTextColor(getResources().getColor(R.color.white));
            mMobile.setTextColor(getResources().getColor(R.color.color_333333));
            mLlMemberInfoTopBg.setBackgroundResource(R.mipmap.new_partner_code_bg_down);
            mLlMemberInfoBg.setBackgroundResource(R.mipmap.partner_code_card_bg);
            //有效期
            mValidTime.setTextColor(getResources().getColor(R.color.color_333333));
            //会员成长值
            mTvMemberGrowthValue.setBackgroundResource(R.mipmap.coupon_pendant_quan_icon);
            mLlYearMonetary.setBackgroundResource(R.mipmap.coupon_pendant_quan_icon);
            //返利等ui
            /*mRebate.setTextColor(getResources().getColor(R.color.color_333333));
            mCard.setTextColor(getResources().getColor(R.color.color_333333));
            cashCouponAmountTextView.setTextColor(getResources().getColor(R.color.color_333333));
            mIntegral.setTextColor(getResources().getColor(R.color.color_333333));*/
        } else {//vip会员
            //顶部标题
            mLyTitleBar.setBackgroundResource(R.mipmap.new_partner_code_bg_top_yellow);
            mClose.setImageResource(R.mipmap.ic_goback);
            mTvTitleName.setTextColor(getResources().getColor(R.color.color_333333));
            mMobile.setTextColor(getResources().getColor(R.color.white));
            mLlMemberInfoTopBg.setBackgroundResource(R.mipmap.new_partner_code_bg2);
            mLlMemberInfoBg.setBackgroundResource(R.mipmap.partner_code_card_black_bg);
            //有效期
            mValidTime.setTextColor(getResources().getColor(R.color.white));
            //会员成长值
            mTvMemberGrowthValue.setBackgroundResource(R.mipmap.icon_coupon_pendant_quan2);
            mLlYearMonetary.setBackgroundResource(R.mipmap.icon_coupon_pendant_quan2);
            //返利等ui
            /*mRebate.setTextColor(getResources().getColor(R.color.white));
            mCard.setTextColor(getResources().getColor(R.color.white));
            cashCouponAmountTextView.setTextColor(getResources().getColor(R.color.white));
            mIntegral.setTextColor(getResources().getColor(R.color.white));*/
        }

    }

    /**
     * 设置会员d等级
     *
     * @param type
     */
    private void setVipState(int type) {
        switch (type) {
            case 11:
                mVip.setImageResource(R.mipmap.icon_vip1);
                break;
            case 12:
                mVip.setImageResource(R.mipmap.icon_vip2);
                break;
            case 13:
                mVip.setImageResource(R.mipmap.icon_vip3);
                break;
            case 14:
                mVip.setImageResource(R.mipmap.icon_vip4);
                break;
            case 15:
                mVip.setImageResource(R.mipmap.icon_vip5);
                break;
        }
    }

    /**
     * 获取优惠券数量
     */
    private void getCouponNum() {
        Map<String, Object> option = new HashMap<>();
        option.put("couponStatus", "1");
        RetrofitClient.getInstance()
                .getNewApiService()
                .myCouponCount(option)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    BadgeValueTextView valueTextView = findViewById(R.id.coupones_count);
                    valueTextView.setText(result.getTotalCount() + "");
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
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
                    TextView valueTextView = findViewById(R.id.card_count);
                    valueTextView.setText(result.getCountNum() + "张");
                }, throwable -> {
                });
    }

    /**
     * 充值弹框
     */
    @SuppressLint("CheckResult")
    private void showRechargePopup() {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", "");
        options.put("platformId", 0);

        RetrofitClient.getInstance().getNewApiService()
                .getPayGateway(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    final RechargePopup rechargePopup = new RechargePopup(getActivity(),this);
                    rechargePopup.setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, false, false));
                    rechargePopup.setOnRechargeListener(() -> {
                        //充值结果监听  这里不用loadMemberInfo了，放在onSupportVisible里，回到页面就可以刷新，比较快
                        //loadMemberInfo();
                        if (rechargePopup != null && rechargePopup.isShowing()) {
                            rechargePopup.dismiss();
                        }
                    });
                    if (!rechargePopup.isShowing()) {
                        //显示窗口 设置layout在PopupWindow中显示的位置
                        rechargePopup.showAtLocation(mMobile, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void getPayGatewayPromotion() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayPromotion("getPayGatewayNew")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result.getData() != null && result.getData().size() > 0){
                        List<PromotionMsgBean.Data> dataList = new ArrayList<>();
                        for (PromotionMsgBean.Data dataItem : result.getData()){
                            if("recharge".equals(dataItem.getType())){
                                dataList.add(dataItem);
                            }
                        }
                        showRechargePopupNew(dataList);
                    }else {
                        showRechargePopupNew(null);
                    }

                }, throwable -> {
                    showRechargePopupNew(null);
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 充值弹框
     */
    @SuppressLint("CheckResult")
    private void showRechargePopupNew(List<PromotionMsgBean.Data> data) {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", "");
        options.put("businessType", 2);
        options.put("platformId", 0);

        RetrofitClient.getInstance().getNewApiService()
                .getPayGatewayRechargeNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissYJGLoadingDialog();

                    if(data != null && data.size() > 0){
                        List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = paymentChannelVOList.getCommonPayGatewayList();
                        List<PayGatewayListBean.PayGatewayList> payGatewayList = paymentChannelVOList.getPayGatewayList();
                        if(commonPayGatewayList != null && commonPayGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.CommonPayGatewayList commonPayGatewayListItem : commonPayGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(commonPayGatewayListItem.getPaymentGateway())){
                                        commonPayGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                        if(payGatewayList != null && payGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.PayGatewayList payGatewayListItem : payGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(payGatewayListItem.getPaymentGateway())){
                                        payGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                    }

                    final RechargePopup rechargePopup = new RechargePopup(getActivity(),this);
                    rechargePopup.setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, false, false));
                    rechargePopup.setOnRechargeListener(() -> {
                        //充值结果监听  这里不用loadMemberInfo了，放在onSupportVisible里，回到页面就可以刷新，比较快
                        //loadMemberInfo();
                        if (rechargePopup != null && rechargePopup.isShowing()) {
                            rechargePopup.dismiss();
                        }
                    });
                    if (!rechargePopup.isShowing()) {
                        //显示窗口 设置layout在PopupWindow中显示的位置
                        rechargePopup.showAtLocation(mMobile, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                    }

                    ShareInfo info = ShareInfo.getInstance();
                    ImageCartPopup adImagePopup = new ImageCartPopup(getContext());
                    if(!info.isClickMemberPopup){
                        adImagePopup.showPopupWindow();
                    }
                    info.setClickMemberPopup(true);

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取底部广告banner
     */
    @SuppressLint("CheckResult")
    private void getAdsBannerInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getMemberCodeBannerList("MEMBER_CHANNEL", "member_channel", "5")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(bannerBean -> {
                    mBanner.setIndicator(new CircleIndicator(getContext()));
                    mBanner.setAdapter(new BannerAdapter<MemberBannerBean.MemberChannelBean, BaseViewHolderExt>(bannerBean.getMember_channel()) {
                        @Override
                        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
                            View view = View.inflate(getContext(), R.layout.fragment_member_code_image_item, null);
                            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT);
                            view.setLayoutParams(params);
                            return new BaseViewHolderExt(view);
                        }

                        @Override
                        public void onBindView(BaseViewHolderExt holder, MemberBannerBean.MemberChannelBean data, int position, int size) {
                            holder.loadImage(R.id.iv_banner_picture, getContext(), data.getImageUrl())
                                    .setOnClickListener(R.id.iv_banner_picture, v -> {
                                        if (data != null && data.getLinkUrl() != null) {
                                            WidgetJumpHelper widgetJumpHelper = new WidgetJumpHelper(MemberCodeFragment.this);
                                            widgetJumpHelper.linkJump(data.getLinkUrl());
                                        }
                                    });
                        }

                    });
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
