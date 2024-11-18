package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.usercenter.adapters.VipInterestsListAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.VipInterestsBean;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.VipInterestsCodePopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;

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

/**
 * @description : 会员权益
 */
public class VipInterestsFragment extends BaseFragment {

    @BindView(R.id.recharge_plus)
    Button vip_buy_ly;
    @BindView(R.id.button_recharged)
    Button button_recharged;
    @BindView(R.id.not_plus)
    ImageView not_plus;
    @BindView(R.id.avatar)
    ImageView avatar;
    @BindView(R.id.mobile)
    TextView mobileText;
    @BindView(R.id.valid_time)
    TextView validTimeText;
    @BindView(R.id.is_plus)
    RelativeLayout is_plus;

    @BindView(R.id.rv_vip_list)
    RecyclerView rv_vip_list;

    @BindView(R.id.iv_vip)
    ImageView mVip;

    private boolean isVip;
    VipInterestsListAdapter vipInterestsListAdapter;
    List<String> phoneList = new ArrayList<>();
    List<ConnectBean> connectBeans = new ArrayList<>();

    @Override
    protected int getLayoutId() {
        return R.layout.vip_interests_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_fac7b5)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        rv_vip_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        vipInterestsListAdapter = new VipInterestsListAdapter(getContext(), null);
        vipInterestsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                VipInterestsBean.Data data = (VipInterestsBean.Data)baseQuickAdapter.getItem(i);
                switch (view.getId()) {
                    case R.id.iv_phone:
                        callPhone(data.getPhone());
                        break;
                    case R.id.iv_use:
                    case R.id.iv_use_2:
                        showPopup(data.getType());
                        break;
                }
            }
        });
        rv_vip_list.setAdapter(vipInterestsListAdapter);

        queryMemberInfo();
    }

    @OnClick({R.id.recharge_plus, R.id.iv_goback, R.id.tv_use_list})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.recharge_plus:
                upgradeVip();
                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_use_list:
                start(new EquityUsageRecordsFragment());
                break;
        }
    }

    @SuppressLint("CheckResult")
    private void queryMemberBenefits() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .memberBenefits()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(vipInterestsBean -> {
                    if (vipInterestsListAdapter != null) {
                        vipInterestsListAdapter.setVip(isVip);
                        vipInterestsListAdapter.setNewData(vipInterestsBean.getData());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void queryMemberInfo() {
        Map<String, String> options = new HashMap<>();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mobile);
        options.put("idType", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {
                    queryMemberBenefits();
                    if (!"11".equals(memberInfoBean.getData().getCustType())) {
                        isVip = true;
                        is_plus.setVisibility(View.VISIBLE);
                        not_plus.setVisibility(View.GONE);
                        vip_buy_ly.setVisibility(View.GONE);
                        button_recharged.setVisibility(View.GONE);
                        final UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
                        if (userInfo != null) {
                            final String avatarUrl = userInfo.getData().getUserInfo().getHeadPicUrl();
                            Glide.with(getContext()).load(avatarUrl).placeholder(R.mipmap.ic_avatar_action).into(avatar);
                        }
                        mobileText.setText(memberInfoBean.getData().getMobile());
                        String cmMaxDate = memberInfoBean.getData().getCustMemberInfoResponseData().getCmMaxDate();
                        validTimeText.setText("会员有效期至 "+ DateUtil.formatTime(cmMaxDate, DateUtil.DateFormatYMd));
                        setVipState(Integer.parseInt(memberInfoBean.getData().getCustType()));

                    } else {
                        isVip = false;
                        not_plus.setVisibility(View.VISIBLE);
                        is_plus.setVisibility(View.GONE);
                        button_recharged.setVisibility(View.GONE);
                        vip_buy_ly.setVisibility(View.VISIBLE);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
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

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }

    private void upgradeVip() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_26475e5dbb3a"; // 填小程序原始id
        req.path = "pages/customer/pages/upgradeVip/index?mobile="+mMobile;
        if (BuildConfig.DEBUG) {
            //体验版
            req.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;
        } else {
            //正式版
            req.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;
        }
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
            ConnectPop connectPop = new ConnectPop(VipInterestsFragment.this);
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

    private void showPopup(int type) {
        VipInterestsCodePopup popup = new VipInterestsCodePopup(getContext(), VipInterestsFragment.this);
        popup.setType(type);
        popup.setOnSuccessListener(new VipInterestsCodePopup.OnSuccessListener(){
            @Override
            public void onSuccess() {
                queryMemberInfo();
            }
        });
        if (!popup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            popup.showAtLocation(avatar, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }

}
