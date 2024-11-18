package com.yijiago.ecstore.login.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

public class LoginAllFragment extends LoginBaseFragment {

    @BindView(R.id.ly_tab_bar)
    SlidingTabLayout lyTabBar;

    @BindView(R.id.vp_page)
    ViewPager vpPage;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_login_all;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        vpPage.setOffscreenPageLimit(2);
        vpPage.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments()));
        lyTabBar.setViewPager(vpPage, getTitles());
        lyTabBar.setCurrentTab(0);
        TextView title1 = lyTabBar.getTitleView(0);
        TextView title2 = lyTabBar.getTitleView(1);
        title1.setTextSize(28);
        lyTabBar.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                switch (position) {
                    case 0:
                        title1.setTextSize(28);
                        title2.setTextSize(20);
                        break;
                    case 1:
                        title1.setTextSize(20);
                        title2.setTextSize(28);
                        break;
                }
            }

            @Override
            public void onTabReselect(int position) {

            }
        });

    }

    private List<Fragment> getFragments() {
        ArrayList<Fragment> fragments = new ArrayList<>();
        fragments.add(new LoginFragment());
        fragments.add(new LoginPasswordFragment());
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"短信登录", "密码登录"};
    }

}
