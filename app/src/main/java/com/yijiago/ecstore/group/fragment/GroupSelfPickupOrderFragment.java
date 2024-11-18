package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.popup.GroupPickupOrderSearchFilterPopup;
import com.yijiago.ecstore.popup.GroupSaleOrderSearchFilterPopup;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//自提管理
public class GroupSelfPickupOrderFragment extends BaseFragment {

    @BindView(R.id.tab_layout)
    CommonTabLayout mInnerTabLy;
    @BindView(R.id.vp_self_pick_order)
    ViewPager mVpPickOrder;
    @BindView(R.id.ly_data_tab_bar)
    CommonTabLayout mDtaTabLy;
    @BindView(R.id.tv_delivery_commission)
    TextView tv_delivery_commission;
    @BindView(R.id.tv_pickup_orders_num)
    TextView tv_pickup_orders_num;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.group_self_pickup_order;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initChiefAchievement();
        getSelfStationAmount(0);
    }

    private void initChiefAchievement() {
        mVpPickOrder.setOffscreenPageLimit(4);
        mVpPickOrder.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments()));
        mVpPickOrder.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                mInnerTabLy.setCurrentTab(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        mInnerTabLy.setTabData(getTabEntities());
        mDtaTabLy.setTabData(getTabDataEntities());
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                mVpPickOrder.setCurrentItem(position);
            }
        });
        mDtaTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                switch (position) {
                    case 0:
                        getSelfStationAmount(0);
                        break;
                    case 1:
                        getSelfStationAmount(1);
                        break;
                    case 2:
                        getSelfStationAmount(4);
                        break;
                }
            }
        });
    }

    ArrayList<Fragment> fragments = new ArrayList<>();

    private List<Fragment> getFragments() {
        for (int i = 0; i < 4; i++) {
            Bundle bundle = new Bundle();
            bundle.putInt(SelfPickupOrderChildFragment.ZITI_POS, i);
            SelfPickupOrderChildFragment fragment = new SelfPickupOrderChildFragment();
            fragment.setArguments(bundle);
            fragments.add(fragment);
        }
        return fragments;
    }

    @OnClick({R.id.tv_more_filtering})
    void OnClick(View view) {
        switch (view.getId()) {
            case R.id.tv_more_filtering:
                showFilterDialg();
                break;
        }
    }

    private void showFilterDialg() {
        GroupPickupOrderSearchFilterPopup couponsUsePopup = new GroupPickupOrderSearchFilterPopup(getContext(), GroupSelfPickupOrderFragment.this);
        //couponsUsePopup.showPopupWindow();
        if (!couponsUsePopup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            couponsUsePopup.showAtLocation(mInnerTabLy, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
        couponsUsePopup.getContentView().findViewById(R.id.tv_certain).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FilterParamBean filterParams = couponsUsePopup.getFilterParams();
                couponsUsePopup.dismiss();
                for (Fragment fragment : fragments) {
                    ((SelfPickupOrderChildFragment) fragment).reLoadData(filterParams);
                }
            }
        });
    }

    class QuickPagerAdapter extends FragmentPagerAdapter {

        private final List<Fragment> fragments;
        private String[] titles;

        public QuickPagerAdapter(@NonNull FragmentManager fm, List<Fragment> fragments) {
            super(fm);
            this.fragments = fragments;
            titles = getTitles();
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            return fragments.get(position);
        }

        @Override
        public int getCount() {
            return fragments.size();
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return titles[position];
        }

        private String[] getTitles() {
            return new String[]{"全部订单", "待自提", "已完成", "已退款"};
        }
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("全部订单"));
        tabEntityList.add(new TabEntity("待自提"));
        tabEntityList.add(new TabEntity("已完成"));
        tabEntityList.add(new TabEntity("已退款"));

        return tabEntityList;
    }

    private ArrayList<CustomTabEntity> getTabDataEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("近7日"));

        return tabEntityList;
    }

    /**
     * 获取团长业绩
     *
     * @param type
     */
    private void getSelfStationAmount(int type) {
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getSelfStationAmount(type)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result != null && result.getData() != null){
                        tv_delivery_commission.setText(PriceUtils.zHuan2(result.getData().getEstimateCommission()));
                        tv_pickup_orders_num.setText(result.getData().getNum()+"");
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


}
