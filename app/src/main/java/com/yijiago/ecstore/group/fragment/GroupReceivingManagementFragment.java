package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.GroupReciverChildFragment;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

//联盛团收货管理
public class GroupReceivingManagementFragment extends BaseFragment {

    @BindView(R.id.ly_tab_bar)
    SlidingTabLayout mInnerTabLy;
    @BindView(R.id.vp_group_receive)
    ViewPager mVpReceive;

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
        return R.layout.group_receiving_management;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initChiefAchievement();
    }

    private void initChiefAchievement() {
        final String[] titles = getTitles();

        mVpReceive.setOffscreenPageLimit(3);
        mVpReceive.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));


        mInnerTabLy.setViewPager(mVpReceive, titles);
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
            bundle.putInt(GroupReciverChildFragment.GRUOP_RECIVER_TYPE, i);

            GroupReciverChildFragment fragment = new GroupReciverChildFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }


    private String[] getTitles() {
        return new String[]{"全部", "待收货", "已完成"};
    }

}
