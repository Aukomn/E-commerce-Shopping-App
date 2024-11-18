package com.yijiago.ecstore.group;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.event.CartNumberEvent;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.TabLayout;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

/**
 * 活动页-联盛团
 */
public class GroupFragment extends BaseFragment {

    public static final String EXTRA_TAB_INDEX_TYPE = "tabIndexType";

    public static final Integer TAB_INDEX_HOME = 0;
    public static final Integer TAB_INDEX_SHOPPING_BAG = 1;
    public static final Integer TAB_INDEX_ORDER = 2;

    Map<Integer, ISupportFragment> mFragments;

    GroupHomeFragment mShopFragment;

    boolean isShowScrollTop;

    @BindView(R.id.ly_shop_home_tabs)
    TabLayout mTabLy;

    boolean isYuGao;
    String cateId;

    /*@Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(TabBarEvent event) {

    }*/

    /*@Subscribe(threadMode = ThreadMode.MAIN)
    public void onShopcartEvent(ShopcartEvent event) {
        switch (event.getType()) {
            case ShopcartEvent.TYPE_SHOP_CART_COUNT_CHANGE:
            case ShopcartEvent.TYPE_SHOP_CART_LOAD:
                updateCartCount();
                break;
        }
    }*/

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 更新购物车数量
        updateCartCount();
    }

    @Override
    public boolean onBackPressedSupport() {
        if (mTabLy != null) {
            final int currentTab = mTabLy.getCurrentTab();
            if (currentTab != TAB_INDEX_HOME) {
                mTabLy.getTabView(TAB_INDEX_HOME).performClick();
                return true;
            } else {
                pop();
                return true;
            }
        }
        return super.onBackPressedSupport();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);
        final Bundle bundle = getArguments();
        final int tabIndexType = bundle.getInt(EXTRA_TAB_INDEX_TYPE, TAB_INDEX_HOME);

        final ArrayList<TabEntity> tabs = getTabEntities();

        mTabLy.setTabData(tabs);
        mTabLy.setOnTabSelectListener(getTabSelectListener());

        mFragments = getFragments();

        loadMultipleRootFragment(R.id.ly_shop_container, tabIndexType
                , mFragments.get(TAB_INDEX_HOME)
                , mFragments.get(TAB_INDEX_SHOPPING_BAG)
                , mFragments.get(TAB_INDEX_ORDER));
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(CartNumberEvent event) {
        // 更新购物车数量
        updateCartCount();
    }

    /**
     * 更新购物车数量
     */
    @SuppressLint("CheckResult")
    private void updateCartCount() {
        if (AccountHelper.getInstance().isLogin()) {
            Map<String, Object> options = new HashMap<>();
            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
            options.put("platformId", "3");
            options.put("companyId", "2100001");
            String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
            options.put("sessionId", sessionId);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartCount(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(o -> {

                        AccountHelper.getInstance().getShopcart().setCount(o.getData());

                        updateTabViewBadge(o.getData());

                    }, throwable -> {
                        Timber.i(throwable, throwable.getMessage());
                    });
        } else {
            updateTabViewBadge(0);
        }
    }

    /**
     * 添加fragment
     */
    private Map<Integer, ISupportFragment> getFragments() {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();
        Bundle bundle = new Bundle();
        bundle.putBoolean("showBack", false);
        map.put(TAB_INDEX_HOME, mShopFragment = new GroupHomeFragment());
        if(isYuGao){
            mShopFragment.onYuGao();
        }
        if(!StringUtil.isEmpty(cateId)){
            mShopFragment.setCateId(cateId);
        }
        map.put(TAB_INDEX_SHOPPING_BAG, new CartFragment());
        map.put(TAB_INDEX_ORDER, OrderFragment.newInstance(OrderFragment.TYPE_ALL,true, true));
        return map;
    }

    private ArrayList<TabEntity> getTabEntities() {
        int[] selectedIcons = {R.mipmap.choice_home
                , R.mipmap.ic_tab_shop_bag_active
                , R.mipmap.ic_tab_order_active};

        int[] unselectedIcons = {R.mipmap.ic_tab_home_normal
                , R.mipmap.ic_tab_shop_bag_normal
                , R.mipmap.ic_tab_order_normal};

        String[] tabTitles = getResources().getStringArray(R.array.tabs_group_home);

        final ArrayList<TabEntity> tabs = new ArrayList<>();

        for (int i = 0; i < tabTitles.length; i++) {

            final String title = tabTitles[i];
            final int selectedIcon = selectedIcons[i];
            final int unselectedIcon = unselectedIcons[i];

            tabs.add(new TabEntity(title, selectedIcon, unselectedIcon));
        }
        return tabs;
    }

    private TabLayout.OnSimpleTabSelectListener getTabSelectListener() {
        return new TabLayout.OnSimpleTabSelectListener() {
            @Override
            public boolean onTabSelect(int position) {

                /*if (position == TAB_INDEX_SHOPPING_BAG || position == TAB_INDEX_ORDER) {
                    return !AccountHelper.getInstance().doLoginIfNeed((currentFragment) -> {
                        mTabLy.setCurrentTab(position);

                        showHideFragment(mFragments.get(position));

                        updateTabViewHolder(false, position);
                    });
                }*/

                showHideFragment(mFragments.get(position));

                updateTabViewHolder(false, position);

                return super.onTabSelect(position);
            }
        };
    }

    private void updateTabViewHolder(boolean holderVisible, int currPosition) {
        if (currPosition == TAB_INDEX_HOME && holderVisible != isShowScrollTop) {
            holderVisible = isShowScrollTop;
        }

        final View homeTabLy = mTabLy.getTabView(TAB_INDEX_HOME);
        homeTabLy.findViewById(R.id.ll_tap).setVisibility(holderVisible ? View.INVISIBLE : View.VISIBLE);
        homeTabLy.findViewById(R.id.iv_holder).setOnClickListener(v -> {
//            if (mShopFragment != null) {
//                mShopFragment.rollBackTop();
//            }
        });
        homeTabLy.findViewById(R.id.iv_holder).setVisibility(holderVisible ? View.VISIBLE : View.GONE);
    }

    /**
     * 设置 - 购物车数量红点
     *
     * @param count 数量
     */
    private void updateTabViewBadge(int count) {
        if (mTabLy != null) {
            if (count > 0) {
                mTabLy.showMsg(TAB_INDEX_SHOPPING_BAG, count);
            } else {
                mTabLy.hideMsg(TAB_INDEX_SHOPPING_BAG);
            }
        }
    }

    /*private void updateTabViewBadge(int count) {
        if (count > 0) {
            mTabLy.showMsg(TAB_INDEX_SHOPPING_BAG, count);
        } else {
            mTabLy.hideMsg(TAB_INDEX_SHOPPING_BAG);
        }
    }*/

    /*@SuppressLint("CheckResult")
    private void updateCartCount() {
        *//*if (AccountHelper.getInstance().isLogin()) {
            RetrofitClient.getInstance()
                    .getApiService()
                    .getCartGoodsCount(1)
                    .map(new ResultTransformFunction<>())
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(integer -> {
                        updateTabViewBadge(integer);
                    });
        }*//*
    }*/

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public void onYuGao() {
        isYuGao = true;
    }

    public void setCateId(String cateId) {
        this.cateId = cateId;
    }
}
