package com.yijiago.ecstore.globalshop;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeFragment;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.home.fragment.NewHomeFragment3;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.TabLayout;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;

/**
 * ClassName: GlobalShopFragment
 * Description: 普通全球购店铺页
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.global_shop
 */
public class OldGlobalShopFragment extends BaseFragment {

    public static final String EXTRA_TAB_INDEX_TYPE = "tabIndexType";

    public static final Integer TAB_INDEX_HOME = 0;
    public static final Integer TAB_INDEX_ORDER = 1;

    Map<Integer, ISupportFragment> mFragments;

    GlobalShopHomeFragment mShopFragment;

    boolean isShowScrollTop;

    @BindView(R.id.ly_shop_home_tabs)
    TabLayout mTabLy;

    /**
     * 店铺id
     */
    private String mStoreId = "";

    private List<ConnectBean> connectBeans = new ArrayList<>();

    private final static String EXTRA_KEY_STORE_ID = "extra_key_store_id";

    /**
     * 第一个电话
     */
    private String telPhone1;

    public static OldGlobalShopFragment newInstance(String mStoreId) {
        OldGlobalShopFragment fragment = new OldGlobalShopFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_global_old;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);

        final Bundle bundle = getArguments();
        final int tabIndexType = bundle.getInt(EXTRA_TAB_INDEX_TYPE, TAB_INDEX_HOME);

        mStoreId = bundle.getString(EXTRA_KEY_STORE_ID);
        mTabLy.setTabData(getTabEntities());
        mTabLy.setOnTabSelectListener(getTabSelectListener());

        mFragments = getFragments();
        getBottomData(mStoreId);
        loadMultipleRootFragment(R.id.ly_shop_container, tabIndexType, mFragments.get(TAB_INDEX_HOME), mFragments.get(TAB_INDEX_ORDER));
    }

    @SuppressLint("CheckResult")
    private void getBottomData(String mStoreId) {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mStoreId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    if (restut.getData() != null) {
                        String s1 = restut.getData().getTelPhone1();
                        telPhone1 = s1;
                        if (!TextUtils.isEmpty(s1)) {
                            connectBeans.add(new ConnectBean(s1, ""));
                        }
                        String s2 = restut.getData().getTelPhone2();
                        if (!TextUtils.isEmpty(s2)) {
                            connectBeans.add(new ConnectBean(s2, ""));
                        }
                        String s3 = restut.getData().getTelPhone3();
                        if (!TextUtils.isEmpty(s3)) {
                            connectBeans.add(new ConnectBean(s3, ""));
                        }
                        String groupId = restut.getData().getCsTekGroupId();
                        if (!TextUtils.isEmpty(groupId)) {
                            connectBeans.add(new ConnectBean("", groupId));
                        }
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    @OnClick({R.id.tv_sort, R.id.tv_contact_merchant})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.tv_sort:
                //商品分类tab点击
                if (mShopFragment != null) {
                    mShopFragment.replaceFragment();
                }
                break;
            case R.id.tv_contact_merchant:
                //联系商家tab点击
                if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
                    contactMerchantDialog();
                } else if (connectBeans.size() > 1) {
                    ConnectPop connectPop = new ConnectPop(OldGlobalShopFragment.this);
                    connectPop.setData(connectBeans);
                    connectPop.showPopupWindow();
                }
                break;
        }
    }

    private Map<Integer, ISupportFragment> getFragments() {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();

        Bundle bundle = new Bundle();
        bundle.putBoolean("showBack", false);
        map.put(TAB_INDEX_HOME, mShopFragment = GlobalShopHomeFragment.newInstance(mStoreId).setParentFragment(this));
        map.put(TAB_INDEX_ORDER, new NewHomeFragment3());

        return map;
    }

    private ArrayList<TabEntity> getTabEntities() {
        int[] selectedIcons = {R.mipmap.ic_tab_category_normal, R.mipmap.contact_boss_icon};
        int[] unselectedIcons = {R.mipmap.ic_tab_category_normal, R.mipmap.contact_boss_icon};
        String[] tabTitles = getResources().getStringArray(R.array.tabs_global_shop_home);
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
//                if (position == 1) {
//                    contactMerchantDialog();
//                    return true;
//                } else {
////                    showHideFragment(mFragments.get(position));
////                    updateTabViewHolder(false, position);
//                    //return super.onTabSelect(position);
//                    if (mShopFragment != null) {
//                        mShopFragment.replaceFragment();
//                    }
//                    return super.onTabSelect(position);
//                }

                return true;
            }
        };
    }

    /**
     * 更新tab holder
     *
     * @param holderVisible
     * @param currPosition
     */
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
     * 联系商家弹框
     */
    private void contactMerchantDialog() {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + telPhone1)
                .setConfirmText("确认")
                .setCancelText("取消")
                .withConfirmClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AppUtil.makeCallPhoneDial(_mActivity, telPhone1);
                    }
                }, true)
                .showPopupWindow();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(TabBarEvent event) {
        if (event != null) {
            pop();
        }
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
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

}
