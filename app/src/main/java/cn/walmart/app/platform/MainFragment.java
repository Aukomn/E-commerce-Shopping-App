package cn.walmart.app.platform;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.ArrayMap;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.address.AddressManager;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryFragment;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.flutter.FlutterEngineHandler;
import cn.walmart.app.flutter.HyperFlutterActivity;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.fragment.PlatformHomeFragment;
import cn.walmart.app.platform.membercode.fragment.MemberCodeFragment;
import cn.walmart.app.platform.usercenter.UserCenterFragment;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.JiGuangJumpHelper;
import cn.walmart.app.utils.ShakeHelper;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToMemberCodeUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.tabBar.TabEntity;
import cn.walmart.app.widget.tabBar.TabLayout;
import cn.walmart.app.widget.tabBar.TabWalmartBean;
import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.dart.DartExecutor;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:01
 * @description : 项目一级容器 - 主页
 */
public class MainFragment extends BaseFragment {

    public static final Integer TAB_INDEX_HOME = 0;
    public static final Integer TAB_INDEX_DISCOVER = 1;
    public static final Integer TAB_INDEX_MEMBER_CODE = 2;
    public static final Integer TAB_INDEX_CART = 3;
    public static final Integer TAB_INDEX_MINE = 4;

    @BindView(R.id.ly_main_tabs)
    TabLayout mTabLayout;

    @BindView(R.id.iv_tab_bg)
    ImageView mTabBgIV;

    /**
     * 回答道顶部状态处理（谨慎细节）
     */
    boolean isShowScrollTop;

    PlatformHomeFragment mHomeFragment;

    Map<Integer, SupportFragment> mFragments;

    ShakeHelper mShakeHelper;

    //置顶图片
    String backTopIcon;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_main;
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        SysGlobal.setMainFragment(this);
        EventBus.getDefault().register(this);

        String jiGuangData = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.jiguang.data", "");
        if (!StringUtil.isEmpty(jiGuangData)) {
            CacheUtil.removePrefs(App.getInstance(), "com.yijiago.jiguang.data");
            JiGuangJumpHelper jiGuangJumpHelper = new JiGuangJumpHelper(MainFragment.this);
            jiGuangJumpHelper.linkJump(jiGuangData);
        }

//        checkUpdate();
        verifyToken();

        mFragments = getFragments();

        loadMultipleRootFragment(R.id.ly_container, TAB_INDEX_HOME
                , mFragments.get(TAB_INDEX_HOME)
                , mFragments.get(TAB_INDEX_DISCOVER)
                , mFragments.get(TAB_INDEX_MEMBER_CODE)
                , mFragments.get(TAB_INDEX_CART)
                , mFragments.get(TAB_INDEX_MINE));

        // 接口请求 - 获取底导航数据
        getReleasePageFooter();

        mShakeHelper = new ShakeHelper(getContext());
        mShakeHelper.setShakeHandler(() -> {
            //startPartnerCodePage(true);
        });
        //暂时没用
        //getPageFooterConfig();
    }

    boolean isNetTab = true;//导航是否网络获取

    /**
     * 接口请求 - 获取底导航数据
     */
    @SuppressLint("CheckResult")
    private void getReleasePageFooter() {
        if (!isNetTab) {
            mTabLayout.setTabData(getTabEntities(null));
            mTabLayout.setOnTabSelectListener(getTabSelectListener());
            return;
        }
        //默认深圳北站
        double longitude = 114.0295;
        double latitude = 22.609875;
        String areaCode = "440309";
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            longitude = latLng.longitude;
            latitude = latLng.latitude;
        }
        if (!StringUtil.isEmpty(SysGlobal.getAreaCode())) {
            areaCode = SysGlobal.getAreaCode();
        }
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPageWidget("zh_CN", "22", areaCode, latitude, longitude, positioner, null, null, null)
                //.getReleasePageFooter("2", "zh_CN", "0", "1", "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    Log.v("dsfdsdss", "mHomeFragment==" + mHomeFragment);
                    for (ReleasePageBean.ModuleListBean module : result.getModuleList()) {
                        final String widgets_type = module.getTemplateCode();
                        TemplateVariableBean templateVariable = module.getTemplateVariable();
                        if ("plat-index".equals(widgets_type)) {// 首页顶部
                            if (mHomeFragment != null) {
                                mHomeFragment.setSearchStyle(templateVariable);
                            }
                        } else if ("nav-bottom".equals(widgets_type)) {//底部导航
                            List<String> listOfStrings = templateVariable.getList();
                            List<TabWalmartBean> tabWalmartList = new ArrayList<>();
                            if (!listOfStrings.isEmpty()) {
                                for (String obj : listOfStrings) {
                                    TabWalmartBean bean = JSON.parseObject(obj, TabWalmartBean.class);
                                    tabWalmartList.add(bean);
                                }
                            }
                            // 设置底导航数据
                            mTabLayout.setTabData(getTabEntities(tabWalmartList));
                            mTabLayout.setOnTabSelectListener(getTabSelectListener());
                            //updateTabViewHolder(isShowScrollTop,TAB_INDEX_HOME);
                            // 会员码中心凸起处理
                            /*ImageView iconView = mTabLayout.getIconView(2);
                            ViewGroup.LayoutParams layoutParams = iconView.getLayoutParams();
                            layoutParams.width = ScreenUtil.dp2px(32);
                            layoutParams.height = ScreenUtil.dp2px(32);
                            iconView.setLayoutParams(layoutParams);*/
                        }
                    }
                    // 更新购物车数量
                    updateCartCount();

                }, throwable -> {
                    Log.v("dsfdsdss", "==" + throwable.getMessage());
                    hideLoading();
                    // 设置底导航数据
                    mTabLayout.setTabData(getTabEntities(null));
                    mTabLayout.setOnTabSelectListener(getTabSelectListener());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (mShakeHelper != null) {
            mShakeHelper.start();
        }
        // 更新购物车数量
        updateCartCount();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        if (mShakeHelper != null) {
            mShakeHelper.stop();
        }
    }

    @Override
    public boolean onBackPressedSupport() {
        new PromptNewPopup(getContext()).setImg()
                .setContent("是否退出沃尔玛")
                .setLeftText("取消")
                .setRightText("确认")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        getActivity().moveTaskToBack(true);
                    }
                })
                .showPopupWindow();
        return true;
    }

    /**
     * 设置底部导航对应fragment
     *
     * @return
     */
    private Map<Integer, SupportFragment> getFragments() {
        final LinkedHashMap<Integer, SupportFragment> map = new LinkedHashMap<>();
        map.put(TAB_INDEX_HOME, mHomeFragment = new PlatformHomeFragment());
        map.put(TAB_INDEX_DISCOVER, CategoryFragment.newInstance(false));
        map.put(TAB_INDEX_MEMBER_CODE, new MemberCodeFragment());
        map.put(TAB_INDEX_CART, new CartFragment());
        map.put(TAB_INDEX_MINE, new UserCenterFragment());
        return map;
    }

    /**
     * 底部导航栏的监听
     *
     * @return
     */
    private TabLayout.OnSimpleTabSelectListener getTabSelectListener() {
        return new TabLayout.OnSimpleTabSelectListener() {
            @Override
            public boolean onTabSelect(int position) {
                if (position == TAB_INDEX_MEMBER_CODE) {
                    if (AccountHelper.getInstance().isLogin()) {
                        startScanBuy(AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getMobile(),
                                AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getId());
                    } else {
                        ToastUtil.alertCenter(getContext(), "请先登录");
                    }
                    return true;
                } else if (position == TAB_INDEX_DISCOVER) {
                    showHideFragment(mFragments.get(position));
                    updateTabViewHolder(false, position);
                } else if (position == TAB_INDEX_CART) {
                    // 已经登录不拦截 tab 切换
                    //final boolean isLogin = AccountHelper.getInstance().doLoginIfNeed(MainFragment.this, (currentFragment) -> {
                    mTabLayout.setCurrentTab(TAB_INDEX_CART);
                    showHideFragment(mFragments.get(position));
                    updateTabViewHolder(false, position);
                    //});
                    return false;
                }

                showHideFragment(mFragments.get(position));
                updateTabViewHolder(false, position);
                return super.onTabSelect(position);
            }

            @Override
            public boolean onTabReselect(int position) {
                return super.onTabReselect(position);
            }
        };
    }

    /**
     * 开始扫码购
     */
    private void startScanBuy(String mobile, String giftCardId) {
        FlutterEngine engine = FlutterEngineHandler.instance().getEngine(FlutterEngineHandler.ENGINE_ID_SGO);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng == null) {
            latLng = LocationAddressInfo.buildDefault().latLng;
        }
        engine.getNavigationChannel().setInitialRoute(
                "/sgo/main?uid=0&mobile=" + mobile + "&token=token&gift=" + giftCardId + "&latitude=" + latLng.latitude + "&longitude=" + latLng.longitude
        );
        engine.getDartExecutor()
                .executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault(), Collections.singletonList("main"));
        Intent intent = new FlutterActivity.CachedEngineIntentBuilder(HyperFlutterActivity.class, FlutterEngineHandler.ENGINE_ID_SGO).build(Objects.requireNonNull(getActivity()));
        startActivity(intent);
    }

    private void startPartnerCodePage(boolean isPlaySound) {
        AccountHelper.getInstance().doLoginIfNeed(MainFragment.this, (currentFragment) -> {
            if (isPlaySound) {
                MediaPlayer.create(getContext(), R.raw.yao).start();
            }
            //start(new MemberCodeFragment());
            ToMemberCodeUtil toMemberCodeUtil = new ToMemberCodeUtil(MainFragment.this);
            toMemberCodeUtil.needRealNameAuth();
        });
    }

    /**
     * 设置底部导航栏数据
     *
     * @param listTab
     * @return
     */
    private String bigHomeIcon = "";
    private String scangoIcon = "";

    private ArrayList<TabEntity> getTabEntities(List<TabWalmartBean> listTab) {
        int[] selectedIcons = {R.mipmap.ic_tab_home_normal
                , R.mipmap.ic_tab_category_active
                , R.mipmap.ic_tab_membership
                , R.mipmap.ic_tab_shop_cart_action
                , R.mipmap.ic_tab_mine_active
        };
        int[] unselectedIcons = {R.mipmap.ic_tab_home_normal
                , R.mipmap.ic_tab_category_normal
                , R.mipmap.ic_tab_membership
                , R.mipmap.ic_tab_shop_cart_normal
                , R.mipmap.ic_tab_mine_normal
        };
        if (listTab == null || listTab.size() == 0) {
            bigHomeIcon = "";
            scangoIcon = "";
        }
        String[] tabTitles = getResources().getStringArray(R.array.tabs_home);
        ArrayList<TabEntity> tabs = new ArrayList<>();
        for (int i = 0; i < tabTitles.length; i++) {
            String title = tabTitles[i];
            int selectedIcon = selectedIcons[i];
            int unselectedIcon = unselectedIcons[i];
            TabEntity tabEntity = new TabEntity(title, selectedIcon, unselectedIcon);

            if (listTab != null && listTab.size() > 0 && listTab.size() >= tabTitles.length) {
                TabWalmartBean tabVO = listTab.get(i);
                if (i == 0) {
                    bigHomeIcon = tabVO.getSelectedIconPath();
                }
                if (tabVO.getText().equals("扫码购")) {
                    scangoIcon = tabVO.getSelectedIconPath();
                }
                tabEntity.setTitle(tabVO.getText());
                tabEntity.setNormalIconUrl(tabVO.getIconPath());
                tabEntity.setSelectedIconUrl(tabVO.getSelectedIconPath());
            }

            tabs.add(tabEntity);
        }
        return tabs;
    }

    private void updateTabViewHolder(boolean holderVisible, int currPosition) {
        if (holderVisible != isShowScrollTop) {
            holderVisible = isShowScrollTop;
        }
        final View homeTabLy = mTabLayout.getTabView(TAB_INDEX_HOME);
        if (homeTabLy == null) return;
        LinearLayout llTap = homeTabLy.findViewById(R.id.ll_tap);
        ImageView iv_holder = homeTabLy.findViewById(R.id.iv_holder);
        if (currPosition == TAB_INDEX_HOME) {
            if (isShowScrollTop) {
                if (!StringUtil.isEmpty(backTopIcon)) {
                    Glide.with(getContext()).load(backTopIcon).into(iv_holder);
                } else {
                    Glide.with(getContext()).load(R.mipmap.ic_tab_home_scroll_top).into(iv_holder);
                }
            } else {
                if (bigHomeIcon.isEmpty()) {
                    Glide.with(getContext()).load(R.mipmap.ic_tab_home_active).into(iv_holder);
                } else {
                    Glide.with(getContext()).load(bigHomeIcon).into(iv_holder);
                }
            }
            iv_holder.setVisibility(View.VISIBLE);
            llTap.setVisibility(View.INVISIBLE);
            homeTabLy.findViewById(R.id.iv_holder).setOnClickListener(v -> {
                if (mHomeFragment != null && isShowScrollTop) {
                    mHomeFragment.rollBackTop();
                }
            });
        } else {
            llTap.setVisibility(View.VISIBLE);
            iv_holder.setVisibility(View.GONE);
        }

        final View curTabLy = mTabLayout.getTabView(TAB_INDEX_MEMBER_CODE);
        if (curTabLy == null) return;
        LinearLayout llTapCur = curTabLy.findViewById(R.id.ll_tap);
        ImageView ivHolderCur = curTabLy.findViewById(R.id.iv_holder);
        llTapCur.setVisibility(View.GONE);
        ivHolderCur.setVisibility(View.VISIBLE);
        if (scangoIcon.isEmpty()) {
            Glide.with(getContext()).load(R.mipmap.ic_tab_membership).into(ivHolderCur);
        } else {
            Glide.with(getContext()).load(scangoIcon).into(ivHolderCur);
        }


    }

    public void setBackTopIcon(String icon) {
        backTopIcon = icon;
    }

    /**
     * 设置 - 购物车数量红点
     *
     * @param count 数量
     */
    private void updateTabViewBadge(int count) {
        Log.v("dsaaaaa", "updateTabViewBadge==" + count);
        // 未登录首次加载判断控件是否为空
        if (mTabLayout != null) {
            if (count > 0) {
                mTabLayout.showMsg(TAB_INDEX_CART, count);
            } else {
                mTabLayout.hideMsg(TAB_INDEX_CART);
            }
        }
    }

    /**
     * 检查更新
     */
    @SuppressLint("CheckResult")
    private void checkUpdate() {
    }

    @SuppressLint("CheckResult")
    private void verifyToken() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUserInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(account -> {
                    //登录失效状态
                    /*if ("770012".equals(account.getCode())) {
                        AccountHelper.getInstance().logout();
                        return;
                    }*/
                    AccountHelper.getInstance().setUserInfo(account);
                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", account.getData().getUserInfo().getUserId());
                }, throwable -> {

                });
    }

    @SuppressLint("CheckResult")
    private void getPageFooterConfig() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPageFooterConfig()
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    ShareInfo info = ShareInfo.getInstance();
                    info.setCategoryIdBeanList(result);
                }, throwable -> {
                });
    }

    /**
     * 更新购物车数量
     */
    /*@SuppressLint("CheckResult")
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
    }*/
    public void updateCartCount() {
        if (AccountHelper.getInstance().isLogin()) {
            Log.v("dsaaaaa", "updateCartCount==");
            Map<String, Object> params = new ArrayMap<>();
            params.put("activityPlatform", 1);
            params.put("businessType", 1);
            params.put("positioner", ShareInfo.getInstance().getPositioner());
            //params.put("positioner", "2410170000000004-1-0");
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartCount2(params)
                    .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        Log.v("dsaaaaa", "updateCartCount11==");
                        if (result.isSuccess()) {
                            int count = result.getData();
                            AccountHelper.getInstance().getShopcart().setCount(count);
                            updateTabViewBadge(count);
                        }
                    }, throwable -> {
                        Log.v("dsaaaaa", "updateCartCount222==");
                        Log.e("goods", "getCartCount--" + throwable.getMessage());
                    });
        } else {
            updateTabViewBadge(0);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(CartNumberEvent event) {
        // 更新购物车数量
        updateCartCount();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLogoutSuccess(UserEvent userEvent) {
        //if (userEvent.getType() == UserEvent.TYPE_LOGOUT ) {
        // 更新购物车数量
        updateCartCount();
        //}
    }

    // 主页切换页卡事件
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(MainTabSelectEvent event) {
        if (mFragments != null && mFragments.size() > 0 && event.getPosition() >= 0) {
            if (event.getPosition() < mFragments.size()) {
                mTabLayout.setCurrentTab(event.getPosition());
                showHideFragment(mFragments.get(event.getPosition()));
                updateTabViewHolder(false, event.getPosition());
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(TabBarEvent event) {
        switch (event.getEventType()) {
            case TabBarEvent.EVENT_TYPE_HOLDER:
                if (TabBarEvent.PAGE_HOME == event.getPageType()) {
                    isShowScrollTop = event.isHolderStatus();
                    if (mTabLayout.getCurrentTab() == TAB_INDEX_HOME) {
                        updateTabViewHolder(isShowScrollTop, mTabLayout.getCurrentTab());
                    } else {
                        updateTabViewHolder(false, mTabLayout.getCurrentTab());
                    }
                }
                break;
            case TabBarEvent.EVENT_TYPE_BADGE:
                updateTabViewBadge(event.getBadgeNumber());
                break;
            case TabBarEvent.EVENT_TYPE_CHANGED:
                if (TabBarEvent.PAGE_HOME == event.getPageType())
                    mTabLayout.getTabView(event.getIndex()).performClick();
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

}
