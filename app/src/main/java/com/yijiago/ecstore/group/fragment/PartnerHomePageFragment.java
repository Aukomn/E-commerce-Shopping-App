package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.Visibility;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.group.bean.GroupAchievementBean;
import com.yijiago.ecstore.group.bean.WithdrawalAmountBean;
import com.yijiago.ecstore.platform.usercenter.adapters.UserCenterTeamToolsNavItemAdapter;
import com.yijiago.ecstore.platform.usercenter.fragment.H5MapFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.OpenPartnersFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.OpenPartnersProcessFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.PartnerHeadListFragment;
import com.yijiago.ecstore.platform.usercenter.model.ServiceNavItem;
import com.yijiago.ecstore.popup.CalendarFilterPopup;
import com.yijiago.ecstore.popup.GroupSaleOrderSearchFilterPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.RefundPopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class PartnerHomePageFragment extends BaseFragment {

    @BindView(R.id.ly_tab_bar)
    CommonTabLayout mInnerTabLy;

    @BindView(R.id.rv_team_leader_tools)
    RecyclerView rv_team_leader_tools;

    @BindView(R.id.amount_num)
    TextView amount_num;

    @BindView(R.id.settled_num)
    TextView settled_num;

    @BindView(R.id.estimate_num)
    TextView estimate_num;

    @BindView(R.id.tv_transaction_amount)
    TextView tv_transaction_amount;

    @BindView(R.id.tv_orders_num)
    TextView tv_orders_num;

    @BindView(R.id.tv_people_num)
    TextView tv_people_num;

    @BindView(R.id.ll_compare_transaction)
    LinearLayout ll_compare_transaction;

    @BindView(R.id.ll_compare_orders)
    LinearLayout ll_compare_orders;

    @BindView(R.id.ll_compare_people)
    LinearLayout ll_compare_people;

    @BindView(R.id.ll_amount_bg)
    LinearLayout ll_amount_bg;

    @BindView(R.id.ll_orders_bg)
    LinearLayout ll_orders_bg;

    @BindView(R.id.ll_people_bg)
    LinearLayout ll_people_bg;

    @BindView(R.id.ll_team_leader_data)
    LinearLayout ll_team_leader_data;

    @BindView(R.id.rl_top)
    RelativeLayout rl_top;

    @BindView(R.id.withdrawal_button)
    Button withdrawal_button;

    @BindView(R.id.iv_transaction_amount)
    ImageView iv_transaction_amount;

    @BindView(R.id.iv_orders_num)
    ImageView iv_orders_num;

    @BindView(R.id.iv_people_num)
    ImageView iv_people_num;

    @BindView(R.id.tv_transaction_amount_yoy)
    TextView tv_transaction_amount_yoy;

    @BindView(R.id.tv_orders_num_yoy)
    TextView tv_orders_num_yoy;

    @BindView(R.id.tv_people_num_yoy)
    TextView tv_people_num_yoy;

    //团长工具导航
    List<ServiceNavItem> TeamToolsNavList = new ArrayList<>();
    UserCenterTeamToolsNavItemAdapter teamToolsNavItemAdapter;

    //可提现金额
    String canCashOutAmount;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
        if(!TextUtils.isEmpty(captainId)){
            applyCityPartnerStatus(captainId);
        }
    }

    @OnClick({R.id.iv_goback, R.id.ll_amount_bg, R.id.ll_orders_bg, R.id.ll_people_bg, R.id.withdrawal_button, R.id.detail_button})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ll_amount_bg:
                ll_amount_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_orders_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_people_bg.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_orders_bg:
                ll_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_people_bg.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_people_bg:
                ll_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_people_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                break;
            case R.id.withdrawal_button://提现
                if (Double.parseDouble(canCashOutAmount) == 0) {
                    ToastUtil.alertCenter(getContext(), "当前没有可提现金额");
                    return;
                }
                start(WithdrawCashFragment.newInstance(canCashOutAmount));
                break;
            case R.id.detail_button:
                start(new WithdrawalDetails());
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.partner_page;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        rv_team_leader_tools.setLayoutManager(new GridLayoutManager(getContext(), 4));
        rv_team_leader_tools.addItemDecoration(new GridItemDecoration.Builder(getContext())
                .horSize(ScreenUtil.dp2px(12))
                .showLastDivider(true)
                .build());

        initChiefAchievement();
        getCheckCaptain();
        getCommissionAccount();
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                switch (position) {
                    case 0:
                        getCaptainResult(0, true);
                        break;
                    case 1:
                        getCaptainResult(1, false);
                        break;
                    case 2:
                        getCaptainResult(4, false);
                        break;
                    case 3:
                        //showFilter();
                        getCaptainResult(5, false);
                        break;
                }
            }
        });
    }

    private void initChiefAchievement() {
        mInnerTabLy.setTabData(getTabEntities());
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("近7日"));
        tabEntityList.add(new TabEntity("近30日"));

        return tabEntityList;
    }

    String captainId;//团长id
    /**
     * 检查是否是团长
     */
    @SuppressLint("CheckResult")
    private void getCheckCaptain() {
        captainId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        String selfStationId = CacheUtil.getObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID);
        getEstimateCommission();
        getWaitSettlementCommission();
        getCaptainResult(0, true);
        //团长工具初始化
        initTeamTools(selfStationId);
        //申请合伙人结果查询
        applyCityPartnerStatus(captainId);
    }


    private void initTeamTools(String selfStationId) {
        TeamToolsNavList.clear();
        //TeamToolsNavList.add(new ServiceNavItem("佣金管理", R.mipmap.commission_management_new_icon));
        //TeamToolsNavList.add(new ServiceNavItem("申请合伙人", R.mipmap.applying_partners_icon));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("收货管理", R.mipmap.receiving_management_new));
        }
        TeamToolsNavList.add(new ServiceNavItem("分销订单", R.mipmap.distribution_order_new_icon));
        TeamToolsNavList.add(new ServiceNavItem("我的客户", R.mipmap.my_clients_new_icon));
        TeamToolsNavList.add(new ServiceNavItem("销售排行", R.mipmap.group_sales_ranking_new_icon));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("自提管理", R.mipmap.self_management_new_icon));
            TeamToolsNavList.add(new ServiceNavItem("扫码核销", R.mipmap.code_scanning_verification_new_icon));
            TeamToolsNavList.add(new ServiceNavItem("提货明细", R.mipmap.self_pickup_icon));
        }
        teamToolsNavItemAdapter = new UserCenterTeamToolsNavItemAdapter(TeamToolsNavList);
        teamToolsNavItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final ServiceNavItem item = teamToolsNavItemAdapter.getItem(position);
            if ("佣金管理".equals(item.getTitle())) {
                start(new CommissionManagementFragment());
            }
            if ("分销订单".equals(item.getTitle())) {
                start(new GroupSaleOrderFragment());
            }
            if ("提货明细".equals(item.getTitle())) {
                start(new GroupSelfPickupOrderFragment());
            }
            if ("我的客户".equals(item.getTitle())) {
                start(new MyCustomerFragment());
            }
            if ("收货管理".equals(item.getTitle())) {
                start(new GroupReceivingManagementFragment());
            }
            if ("自提管理".equals(item.getTitle())) {
                start(new ZiTiManagementFragment());
            }
            if ("扫码核销".equals(item.getTitle())) {
                start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_OTHER, new QRCodeScanFragment.OnScanResultListener() {
                    @Override
                    public void onScanResult(int type, String result) {
                        showToast(result);
                    }

                    @Override
                    public int describeContents() {
                        return 0;
                    }

                    @Override
                    public void writeToParcel(Parcel dest, int flags) {

                    }
                }));
            }
            if ("销售排行".equals(item.getTitle())) {
                toSalesRanking();
            }
            if ("申请合伙人".equals(item.getTitle())) {
                if("-1".equals(partnersStatus) || "3".equals(partnersStatus) || "4".equals(partnersStatus)){
                    start(new OpenPartnersFragment());
                } else {
                    start(OpenPartnersProcessFragment.getInstance(partnersStatus, partnersIdStatus));
                }
            }
        });
        rv_team_leader_tools.setAdapter(teamToolsNavItemAdapter);
    }

    private void toSalesRanking() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = Constant.isOnline() ? "gh_2bdd4e3d12f4" : "gh_328ab3fa25c1"; // 填小程序原始id
        req.path = "pages/main/pages/salesRank/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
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
     * 获取可提现金额
     */
    private void getCommissionAccount() {

        Map<String, Object> options = new HashMap<>();
        options.put("entityId", "");

        RetrofitClient.getInstance().getNewApiService()
                .getCommissionAccount(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(withdrawalAmountBean -> {
                    hideLoading();
                    bindWithdrawalAmount(withdrawalAmountBean);

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindWithdrawalAmount(WithdrawalAmountBean withdrawalAmountBean) {
        canCashOutAmount = withdrawalAmountBean.getData().getBalanceAmount() + "";
        amount_num.setText(PriceUtils.zHuan2String2(canCashOutAmount));
    }

    /**
     * 团长中心预估佣金
     */
    private void getEstimateCommission() {
        RetrofitClient.getInstance().getNewApiService()
                .getEstimateCommissionNew(null)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    estimate_num.setText(PriceUtils.zHuan22(result.getData().getEstimateCommission()));
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 团长中心待结算佣金
     */
    private void getWaitSettlementCommission() {
        RetrofitClient.getInstance().getNewApiService()
                .getWaitSettlementCommission(null)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    settled_num.setText(PriceUtils.zHuan22(result.getData()));
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取团长业绩
     *
     * @param type
     */
    private void getCaptainResult(int type, boolean viewYoy) {
        ll_amount_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
        ll_orders_bg.setBackgroundResource(R.drawable.bg_ffffff);
        ll_people_bg.setBackgroundResource(R.drawable.bg_ffffff);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCaptainResultSec(type, null, null, null)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(groupAchievementBean -> {
                    hideLoading();
                    initGroupAchievement(groupAchievementBean, type, viewYoy);
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    double toDayAmount;
    int toDayOrdersNum;
    int toDayPeopleNum;
    double yesterdayAmount;
    int yesterdayOrdersNum;
    int yesterdayPeopleNum;
    public void initGroupAchievement(GroupAchievementBean initGroupAchievement, int type, boolean viewYoy) {
        if(type == 1 && viewYoy){

        }else {
            tv_transaction_amount.setText(PriceUtils.zHuan2(initGroupAchievement.getAmount()));
            tv_orders_num.setText(initGroupAchievement.getNum() + "");
            tv_people_num.setText(initGroupAchievement.getMemberCount() + "");
        }
        ll_compare_transaction.setVisibility(type == 0 || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_orders.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_people.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);

        if(type == 0){
            toDayAmount = initGroupAchievement.getAmount();
            toDayOrdersNum = initGroupAchievement.getNum();
            toDayPeopleNum = initGroupAchievement.getMemberCount();
            getCaptainResult(1, true);
        }
        if(type == 1 && viewYoy){
            yesterdayAmount = initGroupAchievement.getAmount();
            yesterdayOrdersNum = initGroupAchievement.getNum();
            yesterdayPeopleNum = initGroupAchievement.getMemberCount();
            double contrastAmount = toDayAmount - yesterdayAmount;
            int contrastOrdersNum = toDayOrdersNum - yesterdayOrdersNum;
            int contrastPeopleNum = toDayPeopleNum - yesterdayPeopleNum;
            tv_transaction_amount_yoy.setText(PriceUtils.zHuan2(Math.abs(contrastAmount)));
            tv_orders_num_yoy.setText(""+Math.abs(contrastOrdersNum));
            tv_people_num_yoy.setText(""+Math.abs(contrastPeopleNum));
            if(contrastAmount > 0){
                iv_transaction_amount.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastAmount < 0){
                iv_transaction_amount.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_transaction_amount.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_transaction_amount_yoy.setText("持平");
            }
            if(contrastOrdersNum > 0){
                iv_orders_num.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastOrdersNum < 0){
                iv_orders_num.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_orders_num.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_orders_num_yoy.setText("持平");
            }
            if(contrastPeopleNum > 0){
                iv_people_num.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastPeopleNum < 0){
                iv_people_num.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_people_num.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_people_num_yoy.setText("持平");
            }

        }
    }

    String partnersStatus = "-1";
    String partnersIdStatus;
    private void applyCityPartnerStatus(String id) {
        Map<String, Object> options = new HashMap<>();
        options.put("captainId", id);
        RetrofitClient.getInstance().getNewApiService()
                .applyCityPartnerStatus(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(result -> {
                    if(result.getData() != null){
                        partnersStatus = result.getData().getStatus();
                        partnersIdStatus = result.getData().getPartnerId();
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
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
