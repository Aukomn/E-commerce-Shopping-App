package com.yijiago.ecstore.platform.usercenter;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.GroupAchievementBean;
import com.yijiago.ecstore.group.fragment.CommissionManagementFragment;
import com.yijiago.ecstore.group.fragment.GroupReceivingManagementFragment;
import com.yijiago.ecstore.group.fragment.GroupSaleOrderFragment;
import com.yijiago.ecstore.group.fragment.GroupShareFragment;
import com.yijiago.ecstore.group.fragment.MyCustomerFragment;
import com.yijiago.ecstore.group.fragment.RecommendGoodFragment;
import com.yijiago.ecstore.group.fragment.ZiTiManagementFragment;
import com.yijiago.ecstore.platform.usercenter.adapters.UserCenterTeamToolsNavItemAdapter;
import com.yijiago.ecstore.platform.usercenter.model.ServiceNavItem;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class GroupCenterFragment extends BaseFragment {

    private int mCaptainSelectPos = 0;
    String captainName;
    @BindView(R.id.ly_tab_bar)
    CommonTabLayout mInnerTabLy;

    @BindView(R.id.sale_amount)
    TextView sale_amount;

    @BindView(R.id.deal_amount)
    TextView deal_amount;

    @BindView(R.id.expected_commission)
    TextView expected_commission;

    //团长工具导航
    List<ServiceNavItem> TeamToolsNavList = new ArrayList<>();

    UserCenterTeamToolsNavItemAdapter teamToolsNavItemAdapter;

    @BindView(R.id.team_leader_tools_rv)
    RecyclerView team_leader_tools_rv;

    @Override
    protected int getLayoutId() {
        return R.layout.group_center_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.tv_section_more})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_section_more:
                // 团长业绩 - 更多
                start(new CommissionManagementFragment());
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

        team_leader_tools_rv.setLayoutManager(new GridLayoutManager(getContext(), 4));
        team_leader_tools_rv.addItemDecoration(new GridItemDecoration.Builder(getContext())
                .horSize(ScreenUtil.dp2px(12))
                .showLastDivider(true)
                .build());
        //团长业绩
        initChiefAchievement();
        //如果是团长才执行
        getCheckCaptain();
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                mCaptainSelectPos = position;
                getCaptainResult(position);
            }
        });

    }

    /**
     * 检查是否是团长
     */
    @SuppressLint("CheckResult")
    private void getCheckCaptain() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_NAME, checkCaptainBean.getData().getCaptainName());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID, checkCaptainBean.getData().getSelfStationId());
                    getCaptainResult(mCaptainSelectPos);
                    captainName = checkCaptainBean.getData().getCaptainName();
                    //团长工具初始化
                    initTeamTools(checkCaptainBean.getData().getSelfStationId());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getCaptainResult(int type) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCaptainResult(type, "2100001")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(groupAchievementBean -> {
                    hideLoading();
                    initGroupAchievement(groupAchievementBean);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void initChiefAchievement() {
        mInnerTabLy.setTabData(getTabEntities());
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("本月"));
        tabEntityList.add(new TabEntity("累计"));
        return tabEntityList;
    }

    public void initGroupAchievement(GroupAchievementBean initGroupAchievement) {
        sale_amount.setText(PriceUtils.formatPrice(initGroupAchievement.getAmount(), false));
        deal_amount.setText(initGroupAchievement.getNum() + "");
        expected_commission.setText(PriceUtils.formatPrice(initGroupAchievement.getEstimateCommission(), false));
    }

    /***
     * 设置团长UI
     * @param selfStationId 自提点id，没有自提点id的时候 个人中心首页 收货管理 自提管理不显示
     */
    private void initTeamTools(String selfStationId) {
        TeamToolsNavList.clear();
        TeamToolsNavList.add(new ServiceNavItem("佣金管理", R.mipmap.commission_management_icon));
        TeamToolsNavList.add(new ServiceNavItem("分销管理", R.mipmap.distribution_order_icon));
        TeamToolsNavList.add(new ServiceNavItem("我的客户", R.mipmap.my_clients_icon));
        TeamToolsNavList.add(new ServiceNavItem("推广二维码", R.mipmap.promotion_of_code));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("收货管理", R.mipmap.receiving_management));
            TeamToolsNavList.add(new ServiceNavItem("自提管理", R.mipmap.self_management_icon));
            TeamToolsNavList.add(new ServiceNavItem("扫码核销", R.mipmap.code_scanning_verification_icon));
        }
        TeamToolsNavList.add(new ServiceNavItem("销售排行", R.mipmap.group_sales_ranking_icon));
        //TeamToolsNavList.add(new ServiceNavItem("推荐好物", R.mipmap.recommend_good_things_icon));
        teamToolsNavItemAdapter = new UserCenterTeamToolsNavItemAdapter(TeamToolsNavList);
        teamToolsNavItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final ServiceNavItem item = teamToolsNavItemAdapter.getItem(position);
            if ("佣金管理".equals(item.getTitle())) {
                start(new CommissionManagementFragment());
            }
            if ("分销管理".equals(item.getTitle())) {
                start(new GroupSaleOrderFragment());
            }
            if ("我的客户".equals(item.getTitle())) {
                start(new MyCustomerFragment());
            }
            if ("推广二维码".equals(item.getTitle())) {
                start(GroupShareFragment.newInstance(captainName));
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
            if ("推荐好物".equals(item.getTitle())) {
                start(new RecommendGoodFragment());
            }
        });


        team_leader_tools_rv.setAdapter(teamToolsNavItemAdapter);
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
