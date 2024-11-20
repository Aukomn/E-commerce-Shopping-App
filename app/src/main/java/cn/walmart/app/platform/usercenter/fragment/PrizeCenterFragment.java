package cn.walmart.app.platform.usercenter.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.coupon.bean.GetCouponNumBean;
import cn.walmart.app.coupon.fragment.GetCouponFragment;
import cn.walmart.app.coupon.fragment.MyCouponHistoryFragment;
import cn.walmart.app.coupon.fragment.MyCouponListFragment;
import cn.walmart.app.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

public class PrizeCenterFragment extends BaseFragment {

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.my_prize)
    ViewPager my_prize;

    @Override
    protected int getLayoutId() {
        return R.layout.prize_center_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f6fd)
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

        bindTab();
    }

    private void bindTab() {
        String[] titles = getTitles();

        my_prize.setOffscreenPageLimit(3);
        my_prize.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(my_prize, titles);
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            int status = 0;
            switch (i) {
                case 0:
                    status = 0;
                    break;
                case 1:
                    status = 1;
                    break;
                case 2:
                    status = 3;
                    break;
            }
            fragments.add(PrizeCenterListFragment.getInstance(status));
        }
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"未兑奖", "已兑奖", "已过期"};
    }

}
