package com.yijiago.ecstore.cmsformat;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.cmsformat.homepage.CmsHomePageFragment;
import com.yijiago.ecstore.cmsformat.homepage.HotSellingListFragment;
import com.yijiago.ecstore.event.CartNumberEvent;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.platform.cate.bena.CategoryIdBean;
import com.yijiago.ecstore.platform.cate.fragment.PlatformClassificationFragment;
import com.yijiago.ecstore.platform.home.fragment.NewHomeFragment3;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.TabEntityBean;
import com.yijiago.ecstore.widget.tabBar.TabLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_CHOICE;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_DRUG;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_FOOD;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_GLOBAL;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_MALL;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_SUPERMARKETS;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 11:36
 * @description : 各cms业态整合页面
 */
public class CmsFormatFragment extends BaseFragment {

    public static final String EXTRA_PAGE_ID = "pageId";
    public static final String EXTRA_STORE_ID = "storeId";
    public static final Integer TAB_INDEX_HOME = 0;
    public static final Integer TAB_INDEX_CATEGORY = 1;
    public static final Integer TAB_INDEX_SHOPPING_BAG = 2;
    public static final Integer TAB_INDEX_ORDER = 3;
    public static final String EXTRA_SHOW_YUN = "showYun";
    public int EXTRA_CART;//记录购物车在哪一个
    public boolean EXTRA_HAS_CART;//记录TAB里有没有购物车
    String pageId;
    String storeId;
    String cateType = "";
    private int cmsType;
    Map<Integer, ISupportFragment> mFragments;
    CmsHomePageFragment mPageFragment;
    boolean isShowScrollTop;
    @BindView(R.id.ly_shop_home_tabs)
    TabLayout mTabLy;

    //置顶图片
    String backTopIcon;

    private boolean showYun;

    public static SupportFragment newInstance(String pageId) {
        CmsFormatFragment fragment = new CmsFormatFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String pageId, boolean showYun) {
        CmsFormatFragment fragment = new CmsFormatFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        bundle.putBoolean(EXTRA_SHOW_YUN, showYun);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String pageId, String storeId) {
        CmsFormatFragment fragment = new CmsFormatFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        bundle.putString(EXTRA_STORE_ID, storeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.cms_format_fragment;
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
        pageId = getArguments().getString(EXTRA_PAGE_ID);
        storeId = getArguments().getString(EXTRA_STORE_ID);
        showYun = getArguments().getBoolean(EXTRA_SHOW_YUN);

        getReleasePageFooter();

        /*mFragments = getFragments();

        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                , mFragments.get(TAB_INDEX_HOME)
                , mFragments.get(TAB_INDEX_CATEGORY)
                , mFragments.get(TAB_INDEX_SHOPPING_BAG)
                , mFragments.get(TAB_INDEX_ORDER));*/
    }

    @SuppressLint("CheckResult")
    private void getReleasePageFooter() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReleasePageFooter(pageId)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();

                    mFragments = getFragments(result);

                    if(result.size() == 1){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0));
                    } else if(result.size() == 2){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0)
                                , mFragments.get(1));
                    } else if(result.size() == 3){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0)
                                , mFragments.get(1)
                                , mFragments.get(2));
                    } else if(result.size() == 4){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0)
                                , mFragments.get(1)
                                , mFragments.get(2)
                                , mFragments.get(3));
                    } else if(result.size() == 5){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0)
                                , mFragments.get(1)
                                , mFragments.get(2)
                                , mFragments.get(3)
                                , mFragments.get(4));
                    } else if(result.size() == 6){
                        loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                                , mFragments.get(0)
                                , mFragments.get(1)
                                , mFragments.get(2)
                                , mFragments.get(3)
                                , mFragments.get(4)
                                , mFragments.get(5));
                    }

                    /*loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME
                            , mFragments.get(TAB_INDEX_HOME)
                            , mFragments.get(TAB_INDEX_CATEGORY)
                            , mFragments.get(TAB_INDEX_SHOPPING_BAG)
                            , mFragments.get(TAB_INDEX_ORDER));*/

                    // 设置底导航数据
                    mTabLy.setTabData(getTabEntitiesNum(result));
                    mTabLy.setOnTabSelectListener(getTabSelectListener());
                    // 更新购物车数量
                    updateCartCount();

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(CartNumberEvent event) {
        // 更新购物车数量
        updateCartCount();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(TabBarEvent event) {
        switch (event.getEventType()) {
            case TabBarEvent.EVENT_TYPE_HOLDER:
                if (TabBarEvent.PAGE_HOME == event.getPageType()) {
                    isShowScrollTop = event.isHolderStatus();
                    if (mTabLy.getCurrentTab() == TAB_INDEX_HOME) {
                        updateTabViewHolder(isShowScrollTop, mTabLy.getCurrentTab());
                    } else {
                        updateTabViewHolder(false, mTabLy.getCurrentTab());
                    }
                }
                break;
        }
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
     * 设置 - 购物车数量红点
     *
     * @param count 数量
     */
    private void updateTabViewBadge(int count) {
        // 未登录首次加载判断控件是否为空
        if (mTabLy != null && EXTRA_HAS_CART) {
            if (count > 0) {
                mTabLy.showMsg(EXTRA_CART, count);
            } else {
                mTabLy.hideMsg(EXTRA_CART);
            }
        }
    }

    private Map<Integer, ISupportFragment> getFragments() {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();

        Bundle bundle = new Bundle();
        bundle.putBoolean("showBack", false);
        if (StringUtil.isEmpty(storeId)) {
            map.put(TAB_INDEX_HOME, mPageFragment = (CmsHomePageFragment) CmsHomePageFragment.newInstance(pageId, false, showYun));
        }else {
            map.put(TAB_INDEX_HOME, mPageFragment = (CmsHomePageFragment) CmsHomePageFragment.newInstance(pageId, storeId));
        }
        map.put(TAB_INDEX_CATEGORY, CmsHomePageFragment.newInstance("",true));
        map.put(TAB_INDEX_SHOPPING_BAG, new CartFragment());
        map.put(TAB_INDEX_ORDER, OrderFragment.newInstance(OrderFragment.TYPE_ALL, true));

        return map;
    }

    private Map<Integer, ISupportFragment> getFragments(List<TabEntityBean> listTab) {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();

        for (int i = 0; i < listTab.size(); i++) {
            if (listTab.get(i).getLink().contains("cart.html")) {
                EXTRA_HAS_CART = true;
                EXTRA_CART = i;
            }
            map.put(i, choiceFragment(listTab.get(i).getLink()));
        }

        /*map.put(TAB_INDEX_HOME, choiceFragment(listTab.get(0).getLink()));
        map.put(TAB_INDEX_CATEGORY, choiceFragment(listTab.get(1).getLink()));
        map.put(TAB_INDEX_SHOPPING_BAG, choiceFragment(listTab.get(2).getLink()));
        map.put(TAB_INDEX_ORDER, choiceFragment(listTab.get(3).getLink()));*/

        return map;
    }

    private ISupportFragment choiceFragment(String link){
        ISupportFragment fragment;

        if (link.contains("index.html")) {
            if (StringUtil.isEmpty(storeId)) {
                mPageFragment = (CmsHomePageFragment) CmsHomePageFragment.newInstance(pageId, false, showYun);
            }else {
                mPageFragment = (CmsHomePageFragment) CmsHomePageFragment.newInstance(pageId, storeId);
            }
            fragment = mPageFragment;
            return fragment;
        }

        if (link.contains("cart.html")) {
            fragment = new CartFragment();
            return fragment;
        }

        if (link.contains("my-order.html") || link.contains("my/home.html")) {
            fragment = OrderFragment.newInstance(OrderFragment.TYPE_ALL, true);
            return fragment;
        }

        if (link.contains("category.html")) {
            fragment = CmsHomePageFragment.newInstance("",true);
            CmsHomePageFragment cmsHomePageFragment = (CmsHomePageFragment) fragment;
            cmsHomePageFragment.setPageId(getPageId(cmsType));
            return fragment;
        }

        if (link.contains("hot-list.html")) {
            fragment = new HotSellingListFragment();
            return fragment;
        }

        return new NewHomeFragment3();
    }

    private ArrayList<TabEntity> getTabEntities(List<TabEntityBean> listTab) {

        int[] selectedIcons = {R.mipmap.ic_tab_supermarkets_active
                , R.mipmap.ic_tab_category_active
                , R.mipmap.ic_tab_shop_cart_action
                , R.mipmap.ic_tab_order_active};

        int[] unselectedIcons = {R.mipmap.ic_tab_supermarkets_active_normal
                , R.mipmap.ic_tab_category_normal
                , R.mipmap.ic_tab_shop_cart_normal
                , R.mipmap.ic_tab_order_normal};

        String[] tabTitles = getResources().getStringArray(R.array.tabs_shop_home);

        ArrayList<TabEntity> tabs = new ArrayList<>();
        for (int i = 0; i < tabTitles.length; i++) {
            String title = tabTitles[i];
            int selectedIcon = selectedIcons[i];
            int unselectedIcon = unselectedIcons[i];

            final TabEntity tabEntity = new TabEntity(title, selectedIcon, unselectedIcon);
            if (listTab != null && listTab.size() > 0) {
                final TabEntityBean tabVO = listTab.get(Math.min(i, listTab.size()));
                tabEntity.setTitle(tabVO.getText());
                tabEntity.setNormalIconUrl(tabVO.getIcon());
                tabEntity.setSelectedIconUrl(tabVO.getActiveIcon());
            }

            tabs.add(tabEntity);
        }
        return tabs;
    }

    private ArrayList<TabEntity> getTabEntitiesNum(List<TabEntityBean> listTab) {

        ArrayList<TabEntity> tabs = new ArrayList<>();
        for (int i = 0; i < listTab.size(); i++) {
            TabEntity tabEntity = new TabEntity(listTab.get(i).getText());
            tabEntity.setNormalIconUrl(listTab.get(i).getIcon());
            tabEntity.setSelectedIconUrl(listTab.get(i).getActiveIcon());
            tabs.add(tabEntity);
        }
        return tabs;
    }

    private TabLayout.OnSimpleTabSelectListener getTabSelectListener() {
        return new TabLayout.OnSimpleTabSelectListener() {
            @Override
            public boolean onTabSelect(int position) {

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
        ImageView iv_holder = homeTabLy.findViewById(R.id.iv_holder);
        if (!StringUtil.isEmpty(backTopIcon)) {
            Glide.with(getContext()).load(backTopIcon).into(iv_holder);
        }
        homeTabLy.findViewById(R.id.iv_holder).setOnClickListener(v -> {
            if (mPageFragment != null) {
                mPageFragment.rollBackTop();
            }
        });
        iv_holder.setVisibility(holderVisible ? View.VISIBLE : View.GONE);
    }

    public void setBackTopIcon(String icon) {
        backTopIcon = icon;
    }

    public void hideTabLy(boolean isMall) {
        mTabLy.setVisibility(isMall ? View.GONE : View.VISIBLE);
    }

    public void cateType(int pageType) {
        cmsType = pageType;
        switch (pageType) {
            case TYPE_SUPERMARKETS:
                cateType = "01";
                break;
            case TYPE_FOOD:
                cateType = "02";
                break;
            case TYPE_DRUG:
                cateType = "03";
                break;
            case TYPE_GLOBAL:
                cateType = "2";
                break;
            case TYPE_CHOICE:
                cateType = "1";
                break;
            case TYPE_MALL:
                //商圈没有分类,随便给一种
                cateType = "099";
                break;
        }
    }

    public String getPageId(int pageType) {
        String pageId = "";
        ShareInfo info = ShareInfo.getInstance();
        if(info.getCategoryIdBeanList() != null && !info.getCategoryIdBeanList().isEmpty()){
            for (CategoryIdBean categoryIdBean : info.getCategoryIdBeanList()){
                if(categoryIdBean.getType() == pageType){
                    pageId = categoryIdBean.getId() + "";
                    break;
                }
            }
        }
        return pageId;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public int getPageType(){
        if(mPageFragment != null){
            return mPageFragment.getPageType();
        }
        return 1;
    }

    public boolean getIsTuan(){
        if(mPageFragment != null){
            String displayTitle = mPageFragment.getDisplayTitle();
            if(!StringUtil.isEmpty(displayTitle) && displayTitle.contains("联盛团")){
                return true;
            }
        }
        return false;
    }

}
