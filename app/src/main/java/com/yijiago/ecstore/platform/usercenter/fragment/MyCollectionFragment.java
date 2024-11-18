package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.order.aftersales.fragment.RefundDetailFragment;
import com.yijiago.ecstore.order.myorder.fragment.OrderListFragment;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/14 10:22
 * @description : 我的收藏 - 容器
 */
public class MyCollectionFragment extends BaseFragment implements View.OnClickListener {

    public static final String EXTRA_GOODS = "goods";//商品
    public static final String EXTRA_SHOPS = "shops";//店铺

    public static final String EXTRA_TYPES = "types";//显示哪一个tab

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;
    @BindView(R.id.vp_order_list)
    ViewPager mOrderListVP;

    public static MyCollectionFragment newInstance(int types) {
        MyCollectionFragment fragment = new MyCollectionFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPES, types);
        fragment.setArguments(bundle);
        return fragment;
    }

    private int types;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.my_collection_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        types = getArguments().getInt(EXTRA_TYPES);
        initTab(types);
    }

    private void initTab(int types) {
        final String[] titles = getTitles();

        mOrderListVP.setOffscreenPageLimit(2);
        mOrderListVP.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(mOrderListVP, titles);
        mTabLy.setCurrentTab(types);
    }

    private String[] getTitles() {
        return new String[]{"商品", "店铺"};
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        fragments.add(new MyCollectionGoodsFragment());
        fragments.add(new MyCollectionShopsFragment());
        return fragments;
    }

    @OnClick({R.id.iv_goback})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }
}
