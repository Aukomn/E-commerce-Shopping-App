package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.popup.GroupSaleOrderSearchFilterPopup;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

//分销订单
public class GroupSaleOrderFragment extends BaseFragment {

    @BindView(R.id.tab_layout)
    TabLayout mInnerTabLy;
    @BindView(R.id.vp_sale_order)
    ViewPager mVpSaleOrder;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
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
        return R.layout.group_sale_order;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initChiefAchievement();
    }

    private void initChiefAchievement() {
        mVpSaleOrder.setOffscreenPageLimit(5);
        mVpSaleOrder.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments()));
        mInnerTabLy.setupWithViewPager(mVpSaleOrder);
    }

    ArrayList<Fragment> fragments = new ArrayList<>();

    private List<Fragment> getFragments() {
        for (int i = 0; i < 5; i++) {
            Bundle bundle = new Bundle();
            bundle.putInt(OrderChildFragment.ZITI_TYPE, OrderChildFragment.TYPE_GROUP_SALE_ORDER);
            bundle.putInt(OrderChildFragment.ZITI_POS, i);

            OrderChildFragment fragment = new OrderChildFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }

    @OnClick({R.id.iv_search})
    void OnClick(View view) {
        switch (view.getId()) {
            case R.id.iv_search:
                showFilterDialg();
                break;
        }
    }

    private void showFilterDialg() {
        GroupSaleOrderSearchFilterPopup couponsUsePopup = new GroupSaleOrderSearchFilterPopup(getContext(),GroupSaleOrderFragment.this);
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
                    ((OrderChildFragment) fragment).reLoadData(filterParams);
                }
            }
        });
    }



}
