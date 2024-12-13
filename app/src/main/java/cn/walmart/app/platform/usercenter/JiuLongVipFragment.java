package cn.walmart.app.platform.usercenter;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.MemberInfoBean;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.goods.bean.ConnectBean;
import cn.walmart.app.platform.goods.view.ConnectPop;
import cn.walmart.app.platform.membercode.fragment.MemberCodeFragment;
import cn.walmart.app.platform.usercenter.adapters.JiuLongInterestsListAdapter;
import cn.walmart.app.platform.usercenter.adapters.JiuLongSalonListAdapter;
import cn.walmart.app.platform.usercenter.adapters.VipInterestsListAdapter;
import cn.walmart.app.platform.usercenter.bean.JiuLongInterestsBean;
import cn.walmart.app.platform.usercenter.bean.JiuLongSalonBean;
import cn.walmart.app.platform.usercenter.bean.VipInterestsBean;
import cn.walmart.app.platform.usercenter.fragment.ConsumptionDetailsListFragment;
import cn.walmart.app.platform.usercenter.fragment.JiuLongDetailsListFragment;
import cn.walmart.app.platform.usercenter.fragment.JiuLongSalonListFragment;
import cn.walmart.app.platform.usercenter.fragment.VipInterestsFragment;
import cn.walmart.app.popup.PhysicalCardActivationPopup;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.H5WebFragment;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToMemberCodeUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

import static cn.walmart.app.utils.DateUtil.DateFormatYMdHms;

public class JiuLongVipFragment extends BaseFragment {

    @BindView(R.id.tv_total_amount)
    TextView tv_total_amount;

    @BindView(R.id.tv_attach_amount)
    TextView tv_attach_amount;

    @BindView(R.id.rv_vip_list)
    RecyclerView rv_vip_list;

    @BindView(R.id.rv_salon_list)
    RecyclerView rv_salon_list;

    @BindView(R.id.ll_salon)
    LinearLayout ll_salon;

    @BindView(R.id.rl_salon)
    RelativeLayout rl_salon;

    @BindView(R.id.vip_state)
    TextView vip_state;

    JiuLongInterestsListAdapter jiuLongInterestsListAdapter;
    JiuLongSalonListAdapter jiuLongSalonListAdapter;

    List<String> phoneList = new ArrayList<>();
    List<ConnectBean> connectBeans = new ArrayList<>();

    boolean isJiuLongVip;

    @Override
    protected int getLayoutId() {
        return R.layout.jiu_long_vip_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.online_recharge, R.id.iv_code, R.id.more_salon,
            R.id.physical_card_recharge, R.id.tv_withdrawal_details, R.id.show_equity,
            R.id.ly_transfer, R.id.ly_invoicing})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.online_recharge:
            case R.id.show_equity:
                AccountHelper.getInstance().doLoginIfNeed(JiuLongVipFragment.this, (currentFragment) -> {
                    String appData = Constant.getHost2()+"yjsk_wisdom/KowloonVIP/lnvoiceindex.html?isNeedUT=1&t=123456";
                    String token = AccountHelper.getInstance().getToken();
                    String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                    start(H5WebFragment.getInstance(appData + "&ut=" + token + "&mobile=" + mobile));
                });
                break;
            case R.id.physical_card_recharge:
                PhysicalCardActivationPopup popup = new PhysicalCardActivationPopup(getContext(), JiuLongVipFragment.this);
                popup.setOnSuccessListener(new PhysicalCardActivationPopup.OnSuccessListener(){
                    @Override
                    public void onSuccess() {
                        queryMemberInfo();
                    }
                });
                if (!popup.isShowing()) {
                    //显示窗口 设置layout在PopupWindow中显示的位置
                    popup.showAtLocation(tv_attach_amount, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                }
                break;
            case R.id.tv_withdrawal_details:
                start(new JiuLongDetailsListFragment());
                break;
            case R.id.iv_code:
                //start(new MemberCodeFragment());
                ToMemberCodeUtil toMemberCodeUtil = new ToMemberCodeUtil(JiuLongVipFragment.this);
                toMemberCodeUtil.needRealNameAuth();
                break;
            case R.id.more_salon:
                start(JiuLongSalonListFragment.newInstance(isJiuLongVip));
                break;
            case R.id.ly_transfer:
                transfer();
                break;
            case R.id.ly_invoicing:
                invoicing();
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_000333)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        rv_vip_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_vip_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_32)
                .colorResId(R.color.color_transparent)
                .build());
        jiuLongInterestsListAdapter = new JiuLongInterestsListAdapter(getContext(), null);
        jiuLongInterestsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                JiuLongInterestsBean.Data data = (JiuLongInterestsBean.Data)baseQuickAdapter.getItem(i);
                switch (view.getId()) {
                    case R.id.ly_call_phone:
                        callPhone(data.getTel());
                        break;
                }
            }
        });
        rv_vip_list.setAdapter(jiuLongInterestsListAdapter);

        rv_salon_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_salon_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_19)
                .colorResId(R.color.color_transparent)
                .build());
        jiuLongSalonListAdapter = new JiuLongSalonListAdapter(getContext(), null);
        jiuLongSalonListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                JiuLongSalonBean.ListObj data = (JiuLongSalonBean.ListObj)baseQuickAdapter.getItem(i);
                switch (view.getId()) {
                    case R.id.ly_sign_up:
                        signUp(data.getLink());
                        break;
                }
            }
        });
        rv_salon_list.setAdapter(jiuLongSalonListAdapter);

        //会员信息
        queryMemberInfo();

    }

    private void queryMemberInfo() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, String> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);
        options.put("companyId", "3000");
        options.put("idType", "2");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    MemberInfoBean memberInfo = result;
                    List<MemberInfoBean.ConsumersPremiumInfoResponseData> consumersPremiumInfoResponseData = memberInfo.getData().getConsumersPremiumInfoResponseData();
                    isJiuLongVip = false;
                    if(consumersPremiumInfoResponseData != null && consumersPremiumInfoResponseData.size() > 0){
                        for(MemberInfoBean.ConsumersPremiumInfoResponseData cprData : consumersPremiumInfoResponseData){
                            if("VVIP".equals(cprData.getBaseCode())){
                                isJiuLongVip = true;
                                String maxDate = cprData.getMaxDate();
                                vip_state.setText(maxDate+" 到期");
                                /*long longTime = DateUtil.timestampFromTime(cprData.getMaxDate(), DateUtil.DateFormatYMd);
                                String currentTime = DateUtil.getCurrentTime(DateFormatYMdHms);
                                long timestamp = DateUtil.timestampFromTime(currentTime, DateFormatYMdHms);
                                if(timestamp > longTime){//已过期
                                    vip_state.setVisibility(View.VISIBLE);
                                    vip_state.setText("已过期");
                                }else {
                                    vip_state.setVisibility(View.GONE);
                                }*/
                            }
                        }
                    }
                    queryMemberBenefits(isJiuLongVip);
                    getSalonTheme(isJiuLongVip);
                    getVIPCoupon();
                    if(isJiuLongVip){
                        //getVIPCoupon();
                        //vip_state.setVisibility(View.GONE);
                    }else {
                        vip_state.setVisibility(View.VISIBLE);
                        vip_state.setText("未激活");
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });

    }

    private void queryMemberBenefits(boolean isJiuLongVip) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .telReservationInfo()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (jiuLongInterestsListAdapter != null) {
                        jiuLongInterestsListAdapter.setVip(isJiuLongVip);
                        jiuLongInterestsListAdapter.setNewData(result.getData());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 沙龙预约
     */
    private void getSalonTheme(boolean isJiuLongVip) {
        Map<String, Object> option = new HashMap<>();
        option.put("itemsPerPage", 3);
        option.put("currentPage", 1);
        RetrofitClient.getInstance()
                .getNewApiService()
                .salonTheme(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (jiuLongSalonListAdapter != null && result.getData() != null && result.getData().getListObj().size() > 0) {
                        jiuLongSalonListAdapter.setJiuLongVip(isJiuLongVip);
                        jiuLongSalonListAdapter.setNewData(result.getData().getListObj());
                    } else {
                        ll_salon.setVisibility(View.GONE);
                        rl_salon.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ll_salon.setVisibility(View.GONE);
                    rl_salon.setVisibility(View.GONE);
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
                        tv_total_amount.setText(getPrice(""+zHuan2(result.getData().getTotalAmount())));
                    }
                    if(result.getData().getAttachAmount() > 0){
                        tv_attach_amount.setText("（含赠送金额"+zHuan(result.getData().getAttachAmount())+"元）");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }

    public String zHuan2(double f) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(f);
    }

    private void callPhone(String phoneString) {
        if(StringUtil.isEmpty(phoneString)){
            return;
        }
        phoneList = Arrays.asList(phoneString.split(","));
        connectBeans.clear();
        if(phoneList != null && phoneList.size() > 0){
            for (String phone : phoneList){
                connectBeans.add(new ConnectBean(phone, ""));
            }
        }
        if (connectBeans.size() == 1) {
            contactMerchantDialog(connectBeans.get(0).phone);
        } else if (connectBeans.size() > 1) {
            ConnectPop connectPop = new ConnectPop(JiuLongVipFragment.this);
            connectPop.setData(connectBeans);
            connectPop.showPopupWindow();
        }
    }

    /**
     * 联系商家弹框
     */
    private void contactMerchantDialog(String telPhone) {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + telPhone)
                .setConfirmText("确认")
                .setCancelText("取消")
                .withConfirmClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AppUtil.makeCallPhoneDial(_mActivity, telPhone);
                    }
                }, true)
                .showPopupWindow();
    }

    private void signUp(String link) {
        AccountHelper.getInstance().doLoginIfNeed(JiuLongVipFragment.this, (currentFragment) -> {
            String appData = link;
            String token = AccountHelper.getInstance().getToken();
            String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
            start(H5WebFragment.getInstance(appData + "&ut=" + token + "&mobile=" + mobile));
        });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(28)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    private void transfer() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = Constant.isOnline() ? "gh_2bdd4e3d12f4" : "gh_328ab3fa25c1"; // 填小程序原始id
        req.path = "pages/expand/pages/kowloonVipTransfer/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    private void invoicing() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = Constant.isOnline() ? "gh_2bdd4e3d12f4" : "gh_328ab3fa25c1"; // 填小程序原始id
        req.path = "pages/expand/pages/kowloonVipInvoice/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    /**
     * 是否是华为手机
     */
    public static boolean isEMUI() {
        String manufacturer = Build.MANUFACTURER;
        if ("HUAWEI".equalsIgnoreCase(manufacturer)) {
            return true;
        }
        return false;
    }

}
