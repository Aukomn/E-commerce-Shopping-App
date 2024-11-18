package com.yijiago.ecstore.globalshop;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.globalshop.dialog.GlobalShopDetailDialog;
import com.yijiago.ecstore.globalshop.dialog.NewGlobalShopDetailDialog;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeFragment;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeSubGoodsFragment;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeSubSortFragment;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeWidgetFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.home.fragment.NewHomeFragment3;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.BBCShopNavPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.dialog.AlertController;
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
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * ClassName: GlobalShopFragment
 * Description: 普通全球购店铺页
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.global_shop
 */
public class GlobalShopFragment extends BaseFragment {

    public static final Integer TAB_INDEX_HOME = 0;
    public static final Integer TAB_INDEX_GOODS = 1;
    public static final Integer TAB_INDEX_CATE = 2;
    public static final Integer TAB_INDEX_SHOP_DETAIL = 3;

    public static final Integer TAB_INDEX_CATE_NEW = 1;

    Map<Integer, ISupportFragment> mFragments;

    @BindView(R.id.ly_shop_home_tabs)
    TabLayout mTabLy;
    @BindView(R.id.iv_more)
    ImageView ivMore;
    @BindView(R.id.ly_search_bar)
    LinearLayout ly_search_bar;

    //是否配置了首页
    private boolean hasHomePage;

    //是否是新样式
    private boolean isNewUi = true;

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

    GlobalShopHomeWidgetFragment homeWidgetFragment;
    GlobalShopHomeSubGoodsFragment homeSubGoodsFragment;

    public static GlobalShopFragment newInstance(String mStoreId) {
        GlobalShopFragment fragment = new GlobalShopFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_global;
    }

    @OnClick({R.id.iv_goback,R.id.ll_search,R.id.iv_more})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                back();
                break;
            case R.id.ll_search:
                start(PlatformSearchFragment.newInstance("supermarketGlobal", mStoreId));
                break;
            case R.id.iv_more:
                // 顶部更多
                showQuickNavPopup();
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_search_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);

        final Bundle bundle = getArguments();

        mStoreId = bundle.getString(EXTRA_KEY_STORE_ID);
        mTabLy.setOnTabSelectListener(getTabSelectListener());

        getBottomData(mStoreId);
        //getStoreInfo();
    }

    public void initFragment(){
        mTabLy.setTabData(isNewUi ? getTabEntitiesNew() : getTabEntities());
        mFragments = isNewUi ? getFragmentsNew() : getFragments();
        //判断是否配置首页
        isSetHomePage();
    }

    private int operateType;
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
                        isNewUi = restut.getData().geFlag() == 1;
                        operateType = restut.getData().getOperateType();
                        /*if(globalShopHomeSubSortFragment != null){
                            globalShopHomeSubSortFragment.setOperateType(operateType);
                        }*/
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
                    initFragment();
                }, throwable -> {
                    hideLoading();
                    initFragment();
                });
    }


    private GlobalShopHomeSubSortFragment globalShopHomeSubSortFragment;
    private Map<Integer, ISupportFragment> getFragments() {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();

        Bundle bundle = new Bundle();
        bundle.putBoolean("showBack", false);
        globalShopHomeSubSortFragment = GlobalShopHomeSubSortFragment.newInstance(mStoreId).setParentFragment(this);
        if(globalShopHomeSubSortFragment != null){
            globalShopHomeSubSortFragment.setOperateType(operateType);
        }
        map.put(TAB_INDEX_HOME, homeWidgetFragment = GlobalShopHomeWidgetFragment.getInstance(mStoreId).setParentFragment(this));
        map.put(TAB_INDEX_GOODS, homeSubGoodsFragment = GlobalShopHomeSubGoodsFragment.newInstance(mStoreId).setParentFragment(this));
        map.put(TAB_INDEX_CATE, NewHomeShopAllCateFragment.getInstance(mStoreId).setIsNewUi(true).setIsSimple(true));
        map.put(TAB_INDEX_SHOP_DETAIL, new NewHomeFragment3());

        return map;
    }

    private Map<Integer, ISupportFragment> getFragmentsNew() {
        final LinkedHashMap<Integer, ISupportFragment> map = new LinkedHashMap<>();
        map.put(TAB_INDEX_HOME, homeWidgetFragment = GlobalShopHomeWidgetFragment.getInstance(mStoreId).setParentFragment(this).setIsNewUi(true));
        map.put(TAB_INDEX_CATE_NEW, NewHomeShopAllCateFragment.getInstance(mStoreId).setIsNewUi(true));
        return map;
    }

    private ArrayList<TabEntity> getTabEntities() {
        int[] selectedIcons = {R.mipmap.global_home_clicked_icon
                , R.mipmap.global_goods_clicked_icon
                , R.mipmap.global_cate_clicked_icon
                , R.mipmap.global_shop_clickeddetail};

        int[] unselectedIcons = {R.mipmap.global_home_icon
                , R.mipmap.global_goods_icon
                , R.mipmap.global_cate_icon
                , R.mipmap.global_shop_detail};

        String[] tabTitles = getResources().getStringArray(R.array.tabs_global_home);
        final ArrayList<TabEntity> tabs = new ArrayList<>();
        for (int i = 0; i < tabTitles.length; i++) {
            final String title = tabTitles[i];
            final int selectedIcon = selectedIcons[i];
            final int unselectedIcon = unselectedIcons[i];
            tabs.add(new TabEntity(title, selectedIcon, unselectedIcon));
        }

        return tabs;
    }

    private ArrayList<TabEntity> getTabEntitiesNew() {
        ly_search_bar.setVisibility(View.GONE);
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_shop_container)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();

        int[] selectedIcons = {R.mipmap.global_home_clicked_new_icon
                , R.mipmap.global_cate_clicked_new_icon};

        int[] unselectedIcons = {R.mipmap.global_home_new_icon
                , R.mipmap.global_cate_new_icon};

        String[] tabTitles = getResources().getStringArray(R.array.tabs_global_home_new);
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
                if (position == TAB_INDEX_SHOP_DETAIL ) {
                    /*mTabLy.setCurrentTab(TAB_INDEX_SHOP_DETAIL);
                    //头部店铺详情信息
                    showShopDetailDialog();*/
                    //联系商家tab点击
                    if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
                        contactMerchantDialog();
                    } else if (connectBeans.size() > 1) {
                        ConnectPop connectPop = new ConnectPop(GlobalShopFragment.this);
                        connectPop.setData(connectBeans);
                        connectPop.showPopupWindow();
                    }
                    return true;
                }else if(position == TAB_INDEX_HOME ){
                    if(!hasHomePage){
                        showToast("该店铺暂未配置首页，敬请期待");
                        return true;
                    }
                }
                showHideFragment(mFragments.get(position));
                return super.onTabSelect(position);
            }
        };
    }

    private void isSetHomePage() {
        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN", "1", "0", "11", mStoreId, "3")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    //配置首页
                    if (ReleasePageBeans.getData() != null) {
                        initView(true);
                    } else {//没有配置
                        initView(false);
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    initView(false);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void initView(boolean hasHomePage) {
        this.hasHomePage = hasHomePage;
        if(isNewUi){
            if(!hasHomePage){
                mTabLy.setCurrentTab(1);
                loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_CATE_NEW,
                        mFragments.get(TAB_INDEX_HOME), mFragments.get(TAB_INDEX_CATE_NEW));
            }else {
                loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME,
                        mFragments.get(TAB_INDEX_HOME), mFragments.get(TAB_INDEX_CATE_NEW));
            }
        }else {
            if(!hasHomePage){
                mTabLy.setCurrentTab(1);
                loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_GOODS,
                        mFragments.get(TAB_INDEX_HOME), mFragments.get(TAB_INDEX_GOODS),
                        mFragments.get(TAB_INDEX_CATE), mFragments.get(TAB_INDEX_SHOP_DETAIL));
            }else {
                loadMultipleRootFragment(R.id.ly_shop_container, TAB_INDEX_HOME,
                        mFragments.get(TAB_INDEX_HOME), mFragments.get(TAB_INDEX_GOODS),
                        mFragments.get(TAB_INDEX_CATE), mFragments.get(TAB_INDEX_SHOP_DETAIL));
            }
        }
    }

    /**
     * 获取头部店铺信息
     * 2106150000000155
     */
    private void getStoreInfo() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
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
                    hideLoading();
                    bindStoreInfo(restut);
                }, throwable -> {
                    hideLoading();
                });
    }


    private void bindStoreInfo(ShopDetailBean bean) {
        if (bean == null || bean.getData() == null) {
            return;
        }
        //homeWidgetFragment.bindStoreInfo(bean);
        //homeSubGoodsFragment.bindStoreInfo(bean);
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
            //pop();
        }
    }

    @Override
    public boolean onBackPressedSupport() {
        if (mTabLy != null) {
            final int currentTab = mTabLy.getCurrentTab();
            if (currentTab != TAB_INDEX_HOME && hasHomePage) {
                mTabLy.getTabView(TAB_INDEX_HOME).performClick();
                return true;
            } else {
                pop();
                return true;
            }
        }
        return super.onBackPressedSupport();
    }

    public void back(){
        if (mTabLy != null) {
            final int currentTab = mTabLy.getCurrentTab();
            if (currentTab != TAB_INDEX_HOME && hasHomePage) {
                mTabLy.getTabView(TAB_INDEX_HOME).performClick();
            } else {
                pop();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    private BBCShopNavPopup quickNavPopup;
    /**
     * 更多弹框
     */
    private void showQuickNavPopup() {
        if (quickNavPopup == null) {
            quickNavPopup = new BBCShopNavPopup(getContext(), this);
        }
        quickNavPopup.showPopupWindow(ivMore);
    }

    public String getShopId(){
        return mStoreId;
    }

    public int getOperateType(){
        return operateType;
    }

}
