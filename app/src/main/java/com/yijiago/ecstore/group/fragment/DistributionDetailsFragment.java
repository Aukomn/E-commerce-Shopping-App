package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

//发放明细
public class DistributionDetailsFragment extends BaseFragment {

    @BindView(R.id.ly_tab_bar)
    SlidingTabLayout mInnerTabLy;
    @BindView(R.id.vp_list)
    ViewPager mVpList;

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
        return R.layout.distribution_details;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initChiefAchievement();
    }

    private void initChiefAchievement() {
        final String[] titles = getTitles();

        mVpList.setOffscreenPageLimit(3);
        mVpList.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));


        mInnerTabLy.setViewPager(mVpList, titles);
        mInnerTabLy.setCurrentTab(0);
        mInnerTabLy.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {

            }

            @Override
            public void onTabReselect(int position) {

            }
        });
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            Bundle bundle = new Bundle();
            bundle.putInt(DistributionDetailsChildFragment.POS, i);

            DistributionDetailsChildFragment fragment = new DistributionDetailsChildFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }


    private String[] getTitles() {
        return new String[]{"全部", "待审核", "已发放"};
    }
}
