package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.GroupAchievementBean;
import com.yijiago.ecstore.group.bean.LastMonthThisMonthBean;
import com.yijiago.ecstore.group.bean.WithdrawalAmountBean;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//佣金管理
public class CommissionManagementFragment extends BaseFragment {

    @BindView(R.id.ly_tab_bar)
    CommonTabLayout mInnerTabLy;

    @BindView(R.id.tab_layout)
    TabLayout OrderTabLy;

    @BindView(R.id.amount_num)
    TextView amount_num;

    @BindView(R.id.last_month_amount)
    TextView last_month_amount;

    @BindView(R.id.this_month_amount)
    TextView this_month_amount;

    @BindView(R.id.sale_amount)
    TextView sale_amount;

    @BindView(R.id.deal_amount)
    TextView deal_amount;

    @BindView(R.id.expected_commission)
    TextView expected_commission;

    //可提现金额
    String canCashOutAmount;
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.login)
    TextView login;
    @BindView(R.id.ly_title_bar)
    RelativeLayout lyTitleBar;
    @BindView(R.id.withdrawal_details_tv)
    TextView withdrawalDetailsTv;
    @BindView(R.id.with_drawable_cash_text)
    TextView withDrawableCashText;
    @BindView(R.id.ly_amount_num)
    LinearLayout lyAmountNum;
    @BindView(R.id.withdrawal_button)
    Button withdrawalButton;
    @BindView(R.id.top)
    RelativeLayout top;
    @BindView(R.id.distribution_details_tv)
    TextView distributionDetailsTv;
    @BindView(R.id.ly_commission_revenues)
    CardView lyCommissionRevenues;
    @BindView(R.id.reminder)
    TextView reminder;
    @BindView(R.id.ly_sale_amount)
    LinearLayout lySaleAmount;
    @BindView(R.id.ly_deal_amount)
    LinearLayout lyDealAmount;
    @BindView(R.id.ly_expected_commission)
    LinearLayout lyExpectedCommission;
    @BindView(R.id.team_leader_performance)
    CardView teamLeaderPerformance;
    @BindView(R.id.collapsingToolbar)
    CollapsingToolbarLayout collapsingToolbar;
    @BindView(R.id.tv_order_more)
    TextView tvOrderMore;
    @BindView(R.id.today_order)
    CardView todayOrder;
    @BindView(R.id.ly_tab_order)
    CardView lyTabOrder;
    @BindView(R.id.appBar)
    AppBarLayout appBar;
    @BindView(R.id.vi_order_list)
    ViewPager viOrderList;
    @BindView(R.id.coordinator_root)
    CoordinatorLayout coordinatorRoot;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        //可提现
        getCommissionAccount();
    }

    @OnClick({R.id.iv_goback, R.id.withdrawal_button, R.id.distribution_details_tv, R.id.withdrawal_details_tv
            , R.id.tv_order_more})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.withdrawal_button://提现
                if (Double.parseDouble(canCashOutAmount) == 0) {
                    ToastUtil.alert(getContext(), "当前没有可提现金额");
                    return;
                }
                start(WithdrawCashFragment.newInstance(canCashOutAmount));
                break;
            case R.id.distribution_details_tv://发放明细
                start(new DistributionDetailsFragment());
                break;
            case R.id.withdrawal_details_tv://提现明细
                start(new WithdrawalDetails());
                break;
            case R.id.tv_order_more://全部订单
                start(new GroupSaleOrderFragment());
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.commission_management;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        //团长业绩
        initChiefAchievement();
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                getCaptainResult(position);
            }
        });
        getCaptainResult(0);

        initChiefOrder();

        //上月/本月预估佣金信息
        getEstimateCommission();
    }

    /**
     * 获取团长业绩
     *
     * @param type
     */
    private void getCaptainResult(int type) {

        RetrofitClient.getInstance().getNewApiService()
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

    /**
     * 佣金收益 上月 本月佣金预估
     */
    private void getEstimateCommission() {
        RetrofitClient.getInstance().getNewApiService()
                .getEstimateCommission()
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(lastMonthThisMonthBean -> {
                    hideLoading();
                    bindLastMonthThisMonth(lastMonthThisMonthBean);
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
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
        amount_num.setText(PriceUtils.formatPrice(canCashOutAmount, false));
    }

    private void bindLastMonthThisMonth(LastMonthThisMonthBean lastMonthThisMonthBean) {
        last_month_amount.setText(PriceUtils.formatPrice(lastMonthThisMonthBean.getPreviousMonth(), false));
        this_month_amount.setText(PriceUtils.formatPrice(lastMonthThisMonthBean.getThisMonth(), false));
    }

    //团长业绩
    private void initChiefAchievement() {
        mInnerTabLy.setTabData(getTabEntities());
    }

    private void initChiefOrder() {

        viOrderList.setOffscreenPageLimit(5);
        viOrderList.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments()));
        OrderTabLy.setupWithViewPager(viOrderList);
    }

    private List<Fragment> getFragments() {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Bundle bundle = new Bundle();
            bundle.putInt(OrderChildFragment.ZITI_TYPE, OrderChildFragment.TYPE_COMMISSION_MANAGER);
            bundle.putInt(OrderChildFragment.ZITI_POS, i);
            OrderChildFragment fragment = new OrderChildFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }


    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("本月"));
        tabEntityList.add(new TabEntity("累计"));

        return tabEntityList;
    }

    public void initGroupAchievement(GroupAchievementBean initGroupAchievement) {
        sale_amount.setText(PriceUtils.formatPrice(initGroupAchievement.getAmount(),false));
        deal_amount.setText(initGroupAchievement.getNum() + "");
        expected_commission.setText(PriceUtils.formatPrice(initGroupAchievement.getEstimateCommission() ,false));
    }
}
