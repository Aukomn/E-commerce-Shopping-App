package com.yijiago.ecstore.coupon.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import me.yokeyword.fragmentation.ISupportFragment;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 我的优惠券历史记录
 */
public class MyCouponHistoryFragment extends BaseFragment {

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.my_coupons)
    ViewPager myCouponsViewPager;
    @BindView(R.id.tv_title)
    TextView tvTitle;

    public static MyCouponHistoryFragment getInstance() {
        MyCouponHistoryFragment fragment = new MyCouponHistoryFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.my_coupons;
    }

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
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        findViewById(R.id.ll_bottom_holder).setVisibility(View.GONE);
        bindTab();
    }


    private void bindTab() {
        tvTitle.setText("历史记录");
        String[] titles = getTitles();

        myCouponsViewPager.setOffscreenPageLimit(3);
        myCouponsViewPager.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(myCouponsViewPager, titles);
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            String couponType = "";
            switch (i) {
                case 0:
                    couponType = "2";//已使用
                    break;
                case 1:
                    couponType = "3";//已过期
                    break;
            }
            fragments.add(MyCouponHistoryListFragment.getInstance(couponType));
        }
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"已使用", "已过期"};
    }

}
