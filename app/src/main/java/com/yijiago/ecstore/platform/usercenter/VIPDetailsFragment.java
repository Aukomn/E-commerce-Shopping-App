package com.yijiago.ecstore.platform.usercenter;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.VipAgreementInfoFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.view.BubbleProgressView;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class VIPDetailsFragment extends BaseFragment {

    @BindView(R.id.vip_explain)
    TextView vip_explain;

    @BindView(R.id.vip_grade)
    TextView vip_grade;

    @BindView(R.id.growth_value)
    TextView growth_value;

    @BindView(R.id.next_growth_value)
    TextView next_growth_value;

    @BindView(R.id.residual_growth)
    TextView residual_growth;

    @BindView(R.id.image)
    RelativeLayout image;

    @BindView(R.id.bpv)
    BubbleProgressView bpv;

    @BindView(R.id.upgrade_vip)
    Button upgrade_vip;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    private int currentFullLevel;
    private String currentVIPGrade;
    private int relegationLevel;//保级
    private String nextLevel;//下一级

    private String czz = "0";
    private String custType = "0";
    private String cmMaxDate;
    int drawable = R.mipmap.vip_1_bg;
    public VIPDetailsFragment(String czz,String custType,String cmMaxDate){
        this.czz = czz;
        this.custType = custType;
        this.cmMaxDate = cmMaxDate;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.vip_details_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.upgrade_vip, R.id.user_protocol})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.upgrade_vip:
                if (!cb_item_choice.isChecked()) {
                    showToast("请阅读并勾会员使用规则及权益说明");
                    return;
                }
                upgradeVip();
                break;
            case R.id.user_protocol:
                //start(new VipAgreementInfoFragment());
                //start(CmsFormatFragment.newInstance("2406040000184420"));
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_27));
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_eff6fc)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        if(StringUtil.isEmpty(custType)){
            queryMemberInfo();
        }else {
            initView();
        }

    }

    public void initView(){
        setVipState(Integer.parseInt(custType));
        growth_value.setText(""+zHuan2(Double.parseDouble(czz)));
        if(Integer.parseInt(custType) < 15){
            next_growth_value.setText("/"+currentFullLevel);
            residual_growth.setText("再获得"+zHuan2((currentFullLevel - Double.parseDouble(czz)))+"成长值，可成为"+nextLevel);
        }else {
            next_growth_value.setText("");
            residual_growth.setText("");
            vip_grade.setTextColor(Color.parseColor("#F6E9DD"));
            growth_value.setTextColor(Color.parseColor("#F6E9DD"));
            vip_explain.setTextColor(Color.parseColor("#FFFFFF"));
        }
        vip_grade.setText(currentVIPGrade);
        vip_explain.setText("会员有效期至 " + DateUtil.formatTime(cmMaxDate, DateUtil.DateFormatYMd));

        image.setBackgroundResource(drawable);

        if(Integer.parseInt(custType) < 15 && Integer.parseInt(custType) > 11){
            bpv.setProgressWithAnim((float)relegationLevel/(float) currentFullLevel,relegationLevel);
        }

        bpv.setProgress(Float.parseFloat(czz)/(float) currentFullLevel);

        upgrade_vip.setVisibility(Integer.parseInt(custType) == 11 ? View.VISIBLE : View.GONE);
    }

    private void setVipState(int type) {
        switch (type) {
            case 11:
                currentFullLevel = 10000;
                currentVIPGrade = "Lv1·普通会员";
                drawable = R.mipmap.vip_1_bg;
                nextLevel = "贵宾会员";
                break;
            case 12:
                currentFullLevel = 50000;
                relegationLevel = 8000;
                currentVIPGrade = "Lv2・贵宾会员";
                drawable = R.mipmap.vip_2_bg;
                nextLevel = "金卡会员";
                break;
            case 13:
                currentFullLevel = 100000;
                relegationLevel = 50000;
                currentVIPGrade = "Lv3・金卡会员";
                drawable = R.mipmap.vip_3_bg;
                nextLevel = "铂金会员";
                break;
            case 14:
                currentFullLevel = 150000;
                relegationLevel = 100000;
                currentVIPGrade = "Lv4・铂金会员";
                drawable = R.mipmap.vip_4_bg;
                nextLevel = "钻石会员";
                break;
            case 15:
                currentFullLevel = 1000000;
                relegationLevel = 150000;
                currentVIPGrade = "Lv5・钻石会员";
                drawable = R.mipmap.vip_5_bg;
                break;
        }
    }

    //保留两位，末尾0不要
    public static String zHuan2(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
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
                    czz = memberInfo.getData().getAccntInfoResponseData().getCzz();
                    custType = memberInfo.getData().getCustType();
                    cmMaxDate = memberInfo.getData().getCustMemberInfoResponseData().getCmMaxDate();
                    initView();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });

    }

}
