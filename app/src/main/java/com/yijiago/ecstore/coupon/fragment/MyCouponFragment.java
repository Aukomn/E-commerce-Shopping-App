package com.yijiago.ecstore.coupon.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.coupon.bean.GetCouponNumBean;
import com.yijiago.ecstore.order.platform.fragment.CouponListFragment;
import com.yijiago.ecstore.platform.home.mode.ThreeColumnsTitle;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 14:34
 * @description : 我的优惠券 - 容器
 */
public class MyCouponFragment extends BaseFragment {

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.my_coupons)
    ViewPager myCouponsViewPager;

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

    @OnClick({R.id.iv_goback, R.id.rl_history, R.id.rl_get_coupon})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rl_history:
                start(MyCouponHistoryFragment.getInstance());
                break;
            case R.id.rl_get_coupon:
                start(new GetCouponFragment());
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        bindTab();

        syncCid();

        getCouponNum();
    }

    private void syncCid() {
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);

        RetrofitClient.getInstance()
                .getNewApiService()
                .syncCid(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                });
    }

    /**
     * 获取优惠券数量
     */
    @SuppressLint("CheckResult")
    private void getCouponNum() {
        Map<String, Object> options = new HashMap<>();
        options.put("couponStatus", "1");

        RetrofitClient.getInstance()
                .getNewApiService()
                .myCouponCount(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    setTitleNum(result);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindTab() {
        String[] titles = getTitles();

        myCouponsViewPager.setOffscreenPageLimit(3);
        myCouponsViewPager.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(myCouponsViewPager, titles);
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            String orderType = "";
            switch (i) {
                case 0:
                    orderType = "1";
                    break;
                case 1:
                    orderType = "2";
                    break;
                case 2:
                    orderType = "3";
                    break;
            }
            fragments.add(MyCouponListFragment.getInstance(orderType));
        }
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"线上券(0)", "通用券(0)", "线下券(0)"};
    }

    public void setTitleNum(GetCouponNumBean getCouponNum) {
        mTabLy.getTitleView(0).setText(String.format("线上券(%s)", getCouponNum.getOnLineNum() + ""));
        mTabLy.getTitleView(1).setText(String.format("通用券(%s)", getCouponNum.getUniversalCount() + ""));
        mTabLy.getTitleView(2).setText(String.format("线下券(%s)", getCouponNum.getOffLineCount() + ""));
    }
}
