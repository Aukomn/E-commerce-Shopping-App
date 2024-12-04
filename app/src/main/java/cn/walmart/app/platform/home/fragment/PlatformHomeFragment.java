package cn.walmart.app.platform.home.fragment;

import static cn.walmart.app.qrcode.fragment.QRCodeScanFragment.TYPE_UNKNOWN;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.amap.api.maps2d.model.LatLng;
import com.azhon.appupdate.config.UpdateConfiguration;
import com.azhon.appupdate.manager.DownloadManager;
import com.azhon.appupdate.utils.ApkUtil;
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;
import com.sobot.chat.utils.SharedPreferencesUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.address.viewmodel.AddressViewModel;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.event.AddressChangeSuccessEvent;
import cn.walmart.app.event.LoginSuccessEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.event.UserInfoSavedEvent;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.messagecenter.fragment.MessageCenterFragment;
import cn.walmart.app.messagecenter.fragment.MsgCentreFragment;
import cn.walmart.app.order.o2ohome.model.MpListBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.ActivityCodeMessageBean;
import cn.walmart.app.platform.home.bean.BackgroundBean;
import cn.walmart.app.platform.home.bean.HomePopupADListBean;
import cn.walmart.app.platform.home.bean.HoverWindowBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.RightIcon;
import cn.walmart.app.platform.home.bean.StoreIdTypeBean;
import cn.walmart.app.platform.home.bean.TabsBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.search.fragment.PlatformSearchFragment;
import cn.walmart.app.popup.CommonPopup;
import cn.walmart.app.popup.HomeAdPopup;
import cn.walmart.app.popup.ImagePopup;
import cn.walmart.app.popup.PermissionExplainPopup;
import cn.walmart.app.push.PushViewModel;
import cn.walmart.app.qrcode.fragment.QRCodeScanFragment;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.LinkJumpHelper;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PreferenceUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetPopupHelper;
import cn.walmart.app.widget.AllkindTabsPopuWinsow;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.refresh.HomeRefreshHeader;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 首页
 */
public class PlatformHomeFragment extends BaseFragment {

    public static final int REQUEST_CODE_SELECT_CITY = 1;
    private static final int REQUEST_CODE_OPEN_GPS = 2;

    private PushViewModel mPushViewModel;


    @BindView(R.id.ly_search_bar)
    View mSearchBarLy;

    @BindView(R.id.ly_search_bar_style_A)
    View mSearchBarLy_style_A;

    @BindView(R.id.city_name)
    TextView city_name;

    @BindView(R.id.city_name_style_A)
    TextView city_name_style_A;

    @BindView(R.id.tv_search_icon)
    ImageView tv_search_icon;

    @BindView(R.id.tv_search_icon_style_A)
    ImageView tv_search_icon_style_A;

    @BindView(R.id.search_tips)
    TextView search_tips;

    @BindView(R.id.search_tips_style_A)
    TextView search_tips_style_A;

    @BindView(R.id.iv_scan)
    ImageView iv_scan;

    @BindView(R.id.iv_scan_style_A)
    ImageView iv_scan_style_A;

    @BindView(R.id.ly_message)
    RelativeLayout ly_message;

    @BindView(R.id.ly_message_style_A)
    RelativeLayout ly_message_style_A;

    @BindView(R.id.ly_location)
    LinearLayout ly_location;

    @BindView(R.id.ly_location_style_A)
    LinearLayout ly_location_style_A;

    @BindView(R.id.iv_location_icon)
    ImageView iv_location_icon;

    @BindView(R.id.iv_location_icon_style_A)
    ImageView iv_location_icon_style_A;

    @BindView(R.id.iv_down_icon)
    ImageView iv_down_icon;

    @BindView(R.id.iv_down_icon_style_A)
    ImageView iv_down_icon_style_A;

    @BindView(R.id.iv_message)
    ImageView iv_message;

    @BindView(R.id.iv_message_style_A)
    ImageView iv_message_style_A;


    @BindView(R.id.tv_message_badge)
    BadgeValueTextView mMessageBadgeTV;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    /*@BindView(R.id.nested_scrollview)
    NestedScrollView nested_scrollview;*/

    @BindView(R.id.iv_active_small_picture)
    ImageView mActiveSmallIV;

    @BindView(R.id.iv_hover_Window_small_picture)
    ImageView iv_hover_Window_small_picture;

    @BindView(R.id.positioning_failed)
    LinearLayout positioning_failed;

    @BindView(R.id.ly_positioning_instructions)
    LinearLayout ly_positioning_instructions;

    @BindView(R.id.rl_home_bg)
    RelativeLayout rl_home_bg;

    @BindView(R.id.rl_new_user_login)
    RelativeLayout rl_new_user_login;

    @BindView(R.id.rl_new_location)
    RelativeLayout rl_new_location;

    @BindView(R.id.login_message)
    TextView loginMessage;

    @BindView(R.id.tv_category_name)
    TextView tvCategoryName;

    @BindView(R.id.layout_category_filter)
    View layoutCategoryFilter;

    @BindView(R.id.iv_tab_arrow)
    AppCompatImageView ivTabArrow;

    QuickPopup mFullScreenPlayerPopup;

    CmsHomeAdapter mCmsHomeAdapter;

    LinearLayoutManager linearLayoutManager;

//    LocationManager.LocationHandler mLocationHandler;

    //记录挂件id,tab锚点时跳转
    List<Long> itemIds = new ArrayList<>();

    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    //状态栏颜色
    String statusBarColor;

    //置顶图片
    String backTopIcon;
    ImagePopup imagePopup;

    //当前状态栏style
    int statusBarStyle;

    TemplateVariableBean tabTVB;
    TabAdapterStyle2 mTabAdapter;
    //默认选中的tab项
    int defaultTab;

    @BindView(R.id.rv_category_filter)
    RecyclerView rv_category_filter;
    @BindView(R.id.tvDeliveryTime)
    TextView tvDeliveryTime;

    //先关掉无关的接口
    boolean closeApi = true;

    boolean mLocationEnable;
    boolean goToLocation;

    boolean manualCloseLocationTip = false;

    private AddressViewModel mAddressViewModel;
    private boolean mShouldScroll;
    private int mToPostion;
    private List<ThreeColumnsTitle> mAllCateS = new ArrayList<>();
    private String TAG = "PlatformHomeFragment";

    @SuppressLint("WrongConstant")
    @OnClick({R.id.iv_scan, R.id.iv_scan_style_A, R.id.ly_search, R.id.ly_search_style_A,
            R.id.ly_message, R.id.ly_message_style_A, R.id.tv_location_open,
            R.id.city_name, R.id.city_name_style_A, R.id.location_view_close,
            R.id.iv_location_icon_style_A, R.id.tvDeliveryTime,
            R.id.tv_select_location, R.id.tv_open_positioning, R.id.rl_new_user_login, R.id.iv_tab_arrow})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_scan:
            case R.id.iv_scan_style_A:
                ((SupportFragment) getParentFragment()).start(QRCodeScanFragment.newInstance(TYPE_UNKNOWN).setBaseFragment(this));
                break;
            case R.id.ly_search:
            case R.id.ly_search_style_A:
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("platformHome"));
                break;
            case R.id.ly_message:
            case R.id.ly_message_style_A:
                //startMessageIfLogin();
                ArrayList<MpListBean> mpListBeans = new ArrayList<>();
                /*MpListBean mpListBean = new MpListBean();
                mpListBean.setStoreMpId("2411130000009062");
                mpListBean.setNum(1);
                mpListBeans.add(mpListBean);
                MpListBean mpListBean2 = new MpListBean();
                mpListBean2.setStoreMpId("2411130000008963");
                mpListBean2.setNum(1);
                mpListBeans.add(mpListBean2);*/
//                MpListBean mpListBean3 = new MpListBean();
//                mpListBean3.setStoreMpId("2411130000008590");
//                mpListBean3.setNum(1);
//                mpListBeans.add(mpListBean3);
//                String userAddressId = "2411130000024320";
//                ((SupportFragment) getParentFragment()).start(HomeCheckoutFragment.newInstance(mpListBeans, userAddressId));
                //跳转到消息中心
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new MsgCentreFragment());
                });
                break;
            /*case R.id.city_name:
            case R.id.city_name_style_A:
                checkCity();
                break;*/
            case R.id.tv_select_location:
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    //showAddressSelectPop();
                });
                break;
            case R.id.city_name:
            case R.id.city_name_style_A:
            case R.id.iv_location_icon_style_A:
            case R.id.iv_down_icon_style_A:
            case R.id.tvDeliveryTime:
//            case R.id.tv_open_positioning:
//                goToLocation = true;
                ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                break;
                /*if (!locationEnable()) {
                    //ToastUtilWhite.alertCenterLong(getContext(),"位置权限使用说明：\n用于获取附近店铺");
                    if (!CacheUtil.loadPrefsBoolean(getContext(), Constant.permissionDialog.LOCATION_SHOU_YE_ALLOW_ONCE, false)) {
                        permissionExplainPopup = new PermissionExplainPopup(getContext());
                        permissionExplainPopup.setContent("位置权限使用说明：\n用于获取附近店铺").showPopupWindow();
                        doApplyPermissions();
                    } else {
                        new PromptNewPopup(getContext())
                                .setContent("开启定位权限后，沃尔玛将为您获取周边的门店信息")
                                .setLeftText("取消")
                                .setRightText("去开启")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                        intent.setData(Uri.parse("package:" + getContext().getPackageName()));
                                        startActivity(intent);
                                    }
                                })
                                .showPopupWindow();
                    }
                    CacheUtil.savePrefs(getContext(), Constant.permissionDialog.LOCATION_SHOU_YE_ALLOW_ONCE, true);
                    return;
                }
                if (!isGpsOPen(getContext())) {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                } else {
                    //homePageLocation();
                }
                break;*/
            case R.id.rl_new_user_login:
                AccountHelper.getInstance().doLoginIfNeed(this, null);
                break;
            case R.id.tv_location_open:
                doApplyPermissions();
                break;
            case R.id.location_view_close:
                if (rl_new_location != null && rl_new_location.getVisibility() == View.VISIBLE) {
                    rl_new_location.setVisibility(View.GONE);
                    manualCloseLocationTip = true;
                }
                break;
            case R.id.iv_tab_arrow:
                showAllKindTabsWindow(mAllCateS);
                break;
        }
    }

    PermissionExplainPopup permissionExplainPopup;

//    public void checkCity() {
//        startActivityForResult(new Intent(getContext(), SelectCityActivity.class), REQUEST_CODE_SELECT_CITY);
//    }

//    @Override
//    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == Activity.RESULT_OK) {
//            switch (requestCode) {
//                case REQUEST_CODE_SELECT_CITY:
//
//                    ShareInfo info = ShareInfo.getInstance();
//                    city_name.setText(info.getCity());
//                    city_name_style_A.setText(info.getCity());
//
//                    break;
//                case REQUEST_CODE_OPEN_GPS:
//                    positioning_failed.setVisibility(View.GONE);
//                    ly_positioning_instructions.setVisibility(View.GONE);
//                    homePageLocation();
//                    break;
//            }
//        } else {
//            switch (requestCode) {
//                case REQUEST_CODE_OPEN_GPS:
//                    if (isGpsOPen(getContext())) {
//                        homePageLocation();
//                        positioning_failed.setVisibility(View.GONE);
//                        ly_positioning_instructions.setVisibility(View.GONE);
//                    }
//                    break;
//            }
//        }
//    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_platform_home;
    }

    @Override
    public boolean onBackPressedSupport() {
        if (mFullScreenPlayerPopup != null && mFullScreenPlayerPopup.isShowing()) {
            mFullScreenPlayerPopup.dismiss();
            return true;
        }
        return super.onBackPressedSupport();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mPushViewModel = new ViewModelProvider(this).get(PushViewModel.class);
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).statusBarColor("#0787F3").init();
        if (!StringUtil.isEmpty(statusBarColor)) {
            ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).statusBarColor(statusBarColor).init();
        }
        if (statusBarStyle == 1) {
            ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).init();
        } else if (statusBarStyle == 2) {
            ImmersionBar.with(this).titleBar(R.id.ly_search_bar).init();
        }

        // 首页悬浮活动按钮弹窗查询
        ShareInfo info = ShareInfo.getInstance();

        if (!info.isClickCouponPopup & AccountHelper.getInstance().isLogin()) {
            promotionQueryPromotionPackageInfo();
        }
        if (!AccountHelper.getInstance().isLogin() && mActiveSmallIV != null && mActiveSmallIV.getVisibility() == View.VISIBLE) {
            mActiveSmallIV.setVisibility(View.GONE);
        }

        getQrCodeConfig();

        if (city_name_style_A != null && !StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
            city_name_style_A.setText(ShareInfo.getInstance().getAddress());
        }

        if (!mLocationEnable && goToLocation && locationEnable()) {
            goToLocation = false;
            startLocationByEnable();
//            getPositioner();
        }
        setRlNewLocationVisible();
    }

    /**
     * 更改店铺事件触发
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                Log.v("结算页", "修改地址成功");
                city_name.setText(R.string.str_locating);
                city_name_style_A.setText(R.string.str_locating);

                ShareInfo info = ShareInfo.getInstance();
                if (info.getLocationError() == LocationManager.ERROR_NOT) {
                    /*city_name.setText(info.getCity());
                    city_name_style_A.setText(info.getCity());*/
                    //定位成功，再次加载，同时让recycleView显示出来
                    //getWidgetsInfo(true);
                } else {
                    city_name.setText(R.string.str_locate_fail);
                    city_name_style_A.setText(R.string.str_locate_fail);
                }
                if (city_name_style_A != null) {
                    city_name_style_A.setText(ShareInfo.getInstance().getAddress());
                }
                setRlNewLocationVisible();
                getDeliveryTime();
                getWidgetsInfo(true);
                break;
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //doApplyPermissions();
        mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        mAddressViewModel.callAddressChangeLiveData.observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                hideLoading();
                mLocationEnable = false;
                if (success == null) return;
                if (!success) {
                    showToast("更换地址失败，请稍后再试");
                    city_name_style_A.setText("地址获取失败");
                    return;
                }
                if (!mAddressViewModel.hasAddress()) {
                    showNoAddressLocationPopup(LocationManager.getInstance().locationAndGpsEnable());
                }
            }
        });
        imagePopup = new ImagePopup(getContext());
        linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        //mContainerRV.setNestedScrollingEnabled(false);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mContainerRV.setItemViewCacheSize(20);
        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int screenHeight = ScreenUtil.getDisplayHeight();
            nested_scrollview.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    // TabBar 回到顶部
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_HOLDER)
                            .setHolderStatus(scrollY > screenHeight));
                }
            });
        }*/


        //mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment());
        mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment(), this);
        mCmsHomeAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        //mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
        /*mCmsHomeAdapter.setOnLoadMoreListener(() -> {
        });// 站位使用，源码层面判断是否存在监听来返回 loadviewcount*/
        mCmsHomeAdapter.setEnableLoadMore(true);
        mCmsHomeAdapter.setHeaderFooterEmpty(false, false);

        mContainerRV.setAdapter(mCmsHomeAdapter);

        mRefreshLy.setOnMultiPurposeListener(getRefreshListener());

        //这里加载一下，可以让导航栏显示
        //getWidgetsInfo(false);

        if (locationEnable() && isGpsOPen(getContext())) {
            rl_new_location.setVisibility(View.GONE);
            homePageLocation(true);
        } else {
            rl_new_location.setVisibility(View.VISIBLE);
            //自动弹位置授权
            boolean isFirstCome = PreferenceUtil.getBoolean(getContext(), "first_come", true);
            if (isFirstCome) {
                rl_new_location.findViewById(R.id.tv_location_open).performClick();
                PreferenceUtil.putBoolean(getContext(), "first_come", false);
            }

            mRefreshLy.setEnableRefresh(false);
//            city_name.setText("深圳印力中心");
//            city_name_style_A.setText("深圳印力中心");
//            getPositioner();
            homePageLocation(true);
            //positioning_failed.setVisibility(View.VISIBLE);
            //ly_positioning_instructions.setVisibility(View.VISIBLE);
//            getWidgetsInfo(true);

            if (AccountHelper.getInstance().isLogin()) {
                //showAddressSelectPop();
            }
        }

        // 接口请求 - 站内更新
        updataAPKData();

        EventBus.getDefault().register(this);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isNeedShowADPop()) {
                    getAdPopWidgetsInfo();
                }
            }
        }, 3000);


        if (AccountHelper.getInstance().isLogin()) {
            hoverWindow();
            mPushViewModel.bindUser(this);
        }
        /*if(AccountHelper.getInstance().isLogin()){
            listJoinTheme();
        }*/

    }

    private void showNoAddressLocationPopup(boolean isOpenLocation) {
        //每天弹一次
        String noAddressPopRecordKey = "noAddressPopRecord";
        long noAddressPopRecordDate = PreferenceUtil.getLong(getContext(), noAddressPopRecordKey, 0);
        if (DateUtil.isToday(noAddressPopRecordDate)) return;
        PreferenceUtil.putLong(getContext(), noAddressPopRecordKey, System.currentTimeMillis());
        CommonPopup commonPopup = new CommonPopup(getContext());
        commonPopup.setTitle("未找到您的收货地址");
        commonPopup.setContent(isOpenLocation ? "建议您新增收货地址\n便于我们更准确地为您展示商品" : "建议您开启定位或新增收货地址\n便于我们更准确地为您展示商品");
        commonPopup.setCloseListener(new CommonPopup.OnCloseListener() {
            @Override
            public void close() {

            }
        });
        View.OnClickListener onClickListener = v -> AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            city_name_style_A.performClick();
        });
        if (!isOpenLocation) {
            commonPopup.setTopText("开启定位").withTopClick(v -> doApplyPermissions());
            commonPopup.setBottomText("新增收货地址")
                    .withBottomClick(onClickListener)
                    .showPopupWindow();
        } else {
            commonPopup.setTopText("新增收货地址").withTopClick(onClickListener);
        }
        commonPopup.showPopupWindow();
    }

    private void getCheckCaptain() {
        if (closeApi) {
            return;
        }

        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        String tuanZhangName = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_NAME);
        if (!StringUtil.isEmpty(tuanZhangId) && !StringUtil.isEmpty(tuanZhangName)) {
            return;
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
                    if (checkCaptainBean.getData() != null) {
                        CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                        CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_NAME, checkCaptainBean.getData().getCaptainName());
                        CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID, checkCaptainBean.getData().getSelfStationId());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 接口请求 - 站内更新
     */
    @SuppressLint("CheckResult")
    private void updataAPKData() {
        if (closeApi) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUpgrade(0, "yjg.app.android")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        String name = "v" + AppUtil.getAppVersionName(getContext());
                        if (!StringUtil.isEmpty(result.getData().forcedUpdateVersionCode)) {
                            final int netForcedUpdateVersionCode = StringUtil.parseInt(result.getData().forcedUpdateVersionCode.replace(".", ""));
                            if (netForcedUpdateVersionCode > ApkUtil.getVersionCode(getContext())) {
                                result.getData().updateFlag = 1;
                            }
                        }
                        if (result.getData().updateFlag != 0) {
                            if (name.equals(result.getData().versionCode.concat("v"))) {
                                if (!name.equals(result.getData().versionCode)) {
                                    updateAPK(result.getData().obtainUrl, result.getData().describe, result.getData().updateType == 2, result.getData().versionCode, result.getData().forcedUpdateVersionCode);
                                }
                            } else {
                                if (!AppUtil.getAppVersionName(getContext()).equals(result.getData().versionCode)) {
                                    updateAPK(result.getData().obtainUrl, result.getData().describe, result.getData().updateType == 2, result.getData().versionCode, result.getData().forcedUpdateVersionCode);

                                }
                            }
                        }

                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    private void updateAPK(String url, String describe, boolean forcedUpgrade, String versionCode, String forcedUpdateVersionCode) {
        final int netVersion = StringUtil.parseInt(versionCode.replace(".", ""));
        if (!StringUtil.isEmpty(forcedUpdateVersionCode)) {
            final int netForcedUpdateVersionCode = StringUtil.parseInt(forcedUpdateVersionCode.replace(".", ""));
            if (netForcedUpdateVersionCode > ApkUtil.getVersionCode(getContext())) {
                forcedUpgrade = true;
            }
        }
        UpdateConfiguration configuration = new UpdateConfiguration()
                //输出错误日志
                .setEnableLog(true)
                //设置自定义的下载
                //.setHttpManager()
                //下载完成自动跳动安装页面
                .setJumpInstallPage(true)
                //设置按钮的颜色
                //.setDialogButtonColor(Color.parseColor("#E743DA"))
                //设置对话框强制更新时进度条和文字的颜色
                //.setDialogProgressBarColor(Color.parseColor("#E743DA"))
                //设置按钮的文字颜色
                .setDialogButtonTextColor(Color.WHITE)
                //设置是否显示通知栏进度
                .setShowNotification(true)
                //设置是否提示后台下载toast
                .setShowBgdToast(false)
                //设置强制更新
                .setForcedUpgrade(forcedUpgrade);
        //设置对话框按钮的点击监听
//                .setButtonClickListener(this);
//                //设置下载过程的监听
//                .setOnDownloadListener(listenerAdapter);

        DownloadManager manager = DownloadManager.getInstance(getContext());
        manager.setApkName("yijiagou.apk")
                .setApkUrl(url)
                .setSmallIcon(R.mipmap.app_icon)
                .setConfiguration(configuration)
                .setApkVersionCode(netVersion)
                .setApkVersionName("100.0.0")
                .setApkDescription(describe)
                .download();
    }

    /**
     * 判断GPS是否开启，GPS或者AGPS开启一个就认为是开启的
     *
     * @param context
     * @return true 表示开启
     */
    public boolean isGpsOPen(Context context) {
        try {
            android.location.LocationManager locationManager
                    = (android.location.LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            LogUtil.e("isGpsOPen", e.toString());
        }
        return false;
    }

//    public void showAddressSelectPop() {
//        SelectAddressPopup selectAddressPopup = new SelectAddressPopup(getContext());
//        selectAddressPopup.setOnSelectAddressListener(() -> {
//            //定位成功，再次加载，同时让recycleView显示出来
//            getWidgetsInfo(true);
//        });
//        selectAddressPopup.showPopupWindow();
//    }

    public void startLocationByEnable() {
        //定位权限开启后,重新获取地址
        if (ShareInfo.getInstance().hasAddress() && !ShareInfo.getInstance().isDefaultLocation()) {
            //有非默认地址
            LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
                @Override
                public Fragment getFragment() {
                    return null;
                }
            });
            return;
        }
        homePageLocation(false);
    }

    public void homePageLocation(boolean reqAddress) {
        city_name_style_A.setText("获取地址中...");
        showLoading();
//        DialogUtil.showYJGLoadingDialog(getContext());
//        LocationManager.getInstance().addLocationHandler(mLocationHandler = getLocationHandlerListener());
//        if (reqAddress) {
        mLocationEnable = true;
        mAddressViewModel.initAddress(this, LocationManager.getInstance().locationAndGpsEnable());
//        } else {
//            LocationManager.getInstance().fetchAddress(() -> {
//                return PlatformHomeFragment.this;
//            });
//        }
    }

    /**
     * 申请定位权限
     */
    private void doApplyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        //Manifest.permission.INTERNET,
                        //Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                            permissionExplainPopup.dismiss();
                        }
                        if (report.areAllPermissionsGranted()) {
                            if (isGpsOPen(getContext())) {
                                startLocationByEnable();
                                positioning_failed.setVisibility(View.GONE);
                                ly_positioning_instructions.setVisibility(View.GONE);
                            } else {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                                goToLocation = true;
                            }
                        } else {
                            if (!isGpsOPen(getContext())) {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                                goToLocation = true;
                            } else {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + getContext().getPackageName()));
                                startActivity(intent);
                                goToLocation = true;
                            }
                        }
                    }
                })
                .check();
    }

    //判断是否可以定位
    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(getContext(), necessaryPermissions());
    }

    //定位所需权限
    public String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    //视频挂件所需权限
    public String[] readPhoneStatePermissions() {
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }

    public boolean readPhoneStateEnable() {
        return EasyPermissions.hasPermissions(getContext(), readPhoneStatePermissions());
    }

//    private LocationManager.LocationHandler getLocationHandlerListener() {
//        return new LocationManager.LocationHandler() {
//            @Override
//            public void onLocationManagerAddressChange() {
//                Log.v("sdaa", "0001onLocationManagerAddressChange==");
////                city_name.setText(R.string.str_locating);
////                city_name_style_A.setText(R.string.str_locating);
////
////                ShareInfo info = ShareInfo.getInstance();
////                if (info.getLocationError() == LocationManager.ERROR_NOT) {
////                    /*city_name.setText(info.getCity());
////                    city_name_style_A.setText(info.getCity());*/
////                    //定位成功，再次加载，同时让recycleView显示出来
////                    //getWidgetsInfo(true);
////                } else {
////                    city_name.setText(R.string.str_locate_fail);
////                    city_name_style_A.setText(R.string.str_locate_fail);
////                }
////                if (city_name_style_A != null) {
////                    city_name_style_A.setText(ShareInfo.getInstance().getAddress());
////                }
////                setRlNewLocationVisible();
////
////                getPositioner();
//            }
//
//            @Override
//            public void onLocationManagerStart() {
//                if (LocationManager.getInstance().shouldCallAddressChange()) {
//                    //city_name.setText(R.string.str_locating);
//                    //city_name_style_A.setText(R.string.str_locating);
//                }
//            }
//
//            @Override
//            public void onLocationManagerFinish() {
//                if (AccountHelper.getInstance().isLogin()) {
//                    collectAreaInfo();
//                }
//            }
//        };
//    }

    /**
     * 开启定位是否显示
     */
    private void setRlNewLocationVisible() {
        rl_new_location.setVisibility(manualCloseLocationTip || (locationEnable() && isGpsOPen(getContext())) ? View.GONE : View.VISIBLE);
    }

//    private void collectAreaInfo() {
//        if (closeApi) {
//            return;
//        }
//        Map<String, Object> map = new HashMap<>();
//        LatLng latLng = ShareInfo.getInstance().getLatLng();
//        if (latLng != null) {
//            map.put("longitude", latLng.longitude);
//            map.put("latitude", latLng.latitude);
//        }
//        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        map.put("areaName", ShareInfo.getInstance().getAreaName());
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .collectAreaInfo(map)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                }, throwable -> {
//                });
//    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        LocationManager.getInstance().removeHandler(mLocationHandler);
        EventBus.getDefault().unregister(this);
    }

    /**
     * 过滤出当前展示的广告素材
     */
    private HomePopupADListBean.AdInfo.AdMaterial filterAdMaterialBySort(HomePopupADListBean.AdInfo adInfo) {
        HomePopupADListBean.AdInfo.AdMaterial adMaterial = null;
        if (adInfo != null && adInfo.getAdMaterialList() != null && adInfo.getAdMaterialList().size() > 0) {
            int curSort = -1;
            for (int i = 0; i < adInfo.getAdMaterialList().size(); i++) {
                HomePopupADListBean.AdInfo.AdMaterial curMaterial = adInfo.getAdMaterialList().get(i);
                //素材类型：1-图片，2-视频，3-优惠券
                if (curMaterial != null && 1 == curMaterial.getType()) {//广告弹窗只支持图片类型素材
                    if (curMaterial.getSort() > curSort && curMaterial.getMaterialContent() != null &&
                            curMaterial.getMaterialContent().getPicture() != null &&
                            !TextUtils.isEmpty(curMaterial.getMaterialContent().getPicture().getImg())) {
                        adMaterial = curMaterial;
                        curSort = curMaterial.getSort();
                    }
                }
            }
        }
        return adMaterial;
    }

    //首页广告
    @SuppressLint("CheckResult")
    private void getAdPopWidgetsInfo() {
        String storeIds = null;
        String deliveryTypes = "1,2,3";
//        List<String> storeList = new ArrayList<>();
//        List<String> deliveryTypesList = new ArrayList<>();
//        List<StoreIdTypeBean> storeIdTypeList = ShareInfo.getInstance().getStoreIdTypeList();
//        if (storeIdTypeList != null && storeIdTypeList.size() > 0) {
//            for (int i = 0; i < storeIdTypeList.size(); i++) {
//                StoreIdTypeBean storeIdTypeBean = storeIdTypeList.get(i);
//                String tempDeliveryType = storeIdTypeBean.getDeliveryType() + "";
//                String tmpStoreId = storeIdTypeBean.getStoreId() + "";
//                if (!storeList.contains(tmpStoreId)) {
//                    storeList.add(tmpStoreId);
//                }
//                if (!storeList.contains(tempDeliveryType)) {
//                    storeList.add(tempDeliveryType);
//                }
//            }
//
//        }
//        if (storeList != null && storeList.size() > 0) {
//            storeIds = String.join(",", storeList);
//        }

//        if (deliveryTypesList != null && deliveryTypesList.size() > 0) {
//            positioner = String.join(",", deliveryTypesList);
//        }
        String positioner = ShareInfo.getInstance().getPositioner();
//        if(!TextUtils.isEmpty(positioner)){
//                int lastIndex = positioner.lastIndexOf("-");
//                if (lastIndex != -1) {
//                    positioner=positioner.substring(0, lastIndex);
//                }
//        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getHomePopupADList(1, 1, 204, positioner, "3000")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(widgetsList -> {
                    HomePopupADListBean.AdInfo adInfo = null;
                    HomePopupADListBean.AdInfo.AdMaterial adMaterial = null;
                    HomePopupADListBean.AdInfo.AdMaterial.MaterialContent materialContent = null;
                    HomePopupADListBean.AdInfo.AdMaterial.MaterialContent.Picture picture = null;

                    if (widgetsList != null && widgetsList.getData() != null
                            && widgetsList.getData().getAdInfos() != null &&
                            widgetsList.getData().getAdInfos().size() > 0) {

                        adInfo = widgetsList.getData().getAdInfos().get(0);
                        adMaterial = filterAdMaterialBySort(adInfo);
                        if ((materialContent = adMaterial.getMaterialContent()) != null &&
                                adMaterial.getMaterialContent().getPicture() != null) {
                            picture = adMaterial.getMaterialContent().getPicture();
                        }
                    }
                    if (null == picture || TextUtils.isEmpty(picture.getImg())) {
                        return;
                    }

                    final String imageUrl = picture.getImg();
                    String linkUrl = picture.getLinkUrl();

                    HomeAdPopup homeAdPopup = new HomeAdPopup(getContext(), materialContent.getButtonPosition());
                    homeAdPopup.setPopupFadeEnable(true);
                    homeAdPopup.setBackgroundColor(Color.parseColor("#af000000"));
                    homeAdPopup.setImg(imageUrl, v -> {
                        if (v.getId() == R.id.iv_image) {
                            LinkJumpHelper linkJumpHelper = new LinkJumpHelper((BaseFragment) getParentFragment());
                            if (!TextUtils.isEmpty(linkUrl)) {
                                linkJumpHelper.linkJump(linkUrl);
                                if (homeAdPopup != null) {
                                    homeAdPopup.dismiss();
                                }
                            }
                        }
                    });
                    if (!homeAdPopup.isShowing()) {
                        homeAdPopup.showPopupWindow();
                        PreferenceUtil.putLong(getContext(), PreferenceUtil.KEY_AD_LATEST_SHOW, System.currentTimeMillis());
                    }
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }

    private boolean isNeedShowADPop() {
        long latestTimeStamp = PreferenceUtil.getLong(getContext(), PreferenceUtil.KEY_AD_LATEST_SHOW, -1);
        if (latestTimeStamp > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String latestDate = sdf.format(new Date(latestTimeStamp));
            String todayDate = sdf.format(new Date());
            if (latestDate != null && latestDate.equals(todayDate)) {
                return false;
            }
        }
        return true;
    }

    private void hoverWindow() {
        if (closeApi) {
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .hoverWindow()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result == null || result.getData() == null
                            || result.getData().size() == 0) {
                        return;
                    }

                    HoverWindowBean.Data linkData = result.getData().get(0);
                    String imageUrl = linkData.getImgUrl();
                    String linkUrl = linkData.getJumpLink();
                    long id = linkData.getId();

                    final boolean[] isClosePopup = new boolean[1];
                    ImagePopup adImagePopup = new ImagePopup(getContext());
                    adImagePopup.setImg(imageUrl, v -> {
                        if (v.getId() == R.id.iv_image) {
                            closeHoverWindow(id);
                            isClosePopup[0] = true;
                            WidgetPopupHelper widgetPopupHelper = new WidgetPopupHelper((BaseFragment) getParentFragment());
                            widgetPopupHelper.linkJump(linkUrl);
                            if (adImagePopup != null) {
                                adImagePopup.dismiss();
                            }
                        }
                    });
                    Glide.with(getContext()).load(imageUrl).into(iv_hover_Window_small_picture);
                    adImagePopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                        @Override
                        public void onDismiss() {
                            if (!isClosePopup[0]) {
                                if (iv_hover_Window_small_picture.getVisibility() != View.VISIBLE) {
                                    iv_hover_Window_small_picture.setVisibility(View.VISIBLE);
                                }
                            } else {
                                if (iv_hover_Window_small_picture.getVisibility() != View.VISIBLE) {
                                    iv_hover_Window_small_picture.setVisibility(View.GONE);
                                }
                            }
                        }
                    });
                    iv_hover_Window_small_picture.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            iv_hover_Window_small_picture.setVisibility(View.GONE);
                            adImagePopup.showPopupWindow();
                        }
                    });
                    if (!adImagePopup.isShowing()) {
                        adImagePopup.showPopupWindow();
                    }
                }, throwable -> {
                });
    }

    private void closeHoverWindow(long id) {
        if (closeApi) {
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .closeHoverWindow(id)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                }, throwable -> {
                });
    }


    /**
     * 接口请求 - 首页悬浮活动按钮弹窗查询数据
     */
    @SuppressLint("CheckResult")
    private void promotionQueryPromotionPackageInfo() {
        if (closeApi) {
            return;
        }

        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");

        RetrofitClient.getInstance()
                .getNewApiService()
                .promotionQueryPromotionPackageInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result != null
                            && !TextUtils.isEmpty(result.getSmallImageUrl())
                            && !TextUtils.isEmpty(result.getBigImageUrl())) {

                        mActiveSmallIV.setVisibility(View.GONE);


                        imagePopup.setImg(result.getBigImageUrl(), v -> {
                            if (v.getId() == R.id.iv_image) {

                                if (!AccountHelper.getInstance().isLogin()) {
                                    // 未登录则跳转登录
                                    AccountHelper.getInstance().doLoginIfNeed(PlatformHomeFragment.this, (currentFragment) -> {
                                        // 首页悬浮活动按钮弹窗 - 点击领券
                                        PromotionPackageInfoForLogin();
                                    });
                                } else {
                                    promotionReceiveCouponPackage(result.getId());
                                }

                            } else if (v.getId() == R.id.ll_all) {

                            }
                        });

                        if (!imagePopup.isShowing()) {
                            imagePopup.showPopupWindow();
                        }

                        imagePopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                            @Override
                            public void onDismiss() {
                                if (mActiveSmallIV.getVisibility() != View.VISIBLE) {
                                    ShareInfo info = ShareInfo.getInstance();
                                    info.setClickCouponPopup(true);
                                    mActiveSmallIV.setVisibility(View.VISIBLE);
                                }
                            }
                        });


                        Glide.with(getContext()).load(result.getSmallImageUrl()).into(mActiveSmallIV);
                        mActiveSmallIV.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
//                                imagePopup = new ImagePopup(getContext())
//                                        .setImg(result.getBigImageUrl(), v -> {
//                                            // 未登录则跳转登录
//                                            if (v.getId() == R.id.iv_image) {
//                                                if (mActiveSmallIV.getVisibility() != View.VISIBLE) {
//                                                    mActiveSmallIV.setVisibility(View.VISIBLE);
//                                                }
//
//                                                if (!AccountHelper.getInstance().isLogin()) {
//                                                    // 未登录则跳转登录
//                                                    AccountHelper.getInstance().doLoginIfNeed(PlatformHomeFragment.this, (currentFragment) -> {
//                                                        // 首页悬浮活动按钮弹窗 - 点击领券
//                                                        PromotionPackageInfoForLogin();
//                                                    });
//                                                }else {
//                                                    promotionReceiveCouponPackage(result.getId());
//                                                }
//                                            } else if (v.getId() == R.id.ll_all) {
//                                                if (mActiveSmallIV.getVisibility() != View.VISIBLE) {
//                                                    mActiveSmallIV.setVisibility(View.VISIBLE);
//                                                }
//                                            }
//                                        });
//
                                mActiveSmallIV.setVisibility(View.GONE);
                                imagePopup.showPopupWindow();


                            }
                        });
                    } else {
                        mActiveSmallIV.setVisibility(View.GONE);
                    }

                }, throwable -> {
                    mActiveSmallIV.setVisibility(View.GONE);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void listJoinTheme() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .listJoinTheme()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    String imageUrl = "";
                    int themeId = 0;
                    if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                        imageUrl = result.getData().get(0).getBigImgurl();
                        themeId = result.getData().get(0).getThemeId();
                    }
                    if (StringUtil.isEmpty(imageUrl)) {
                        return;
                    }

                    ImagePopup joinImagePopup = new ImagePopup(getContext());
                    int finalThemeId = themeId;
                    joinImagePopup.setImg(imageUrl, v -> {
                        if (v.getId() == R.id.iv_image) {
                            mktCustomRecevie(finalThemeId);
                            if (joinImagePopup != null) {
                                joinImagePopup.dismiss();
                            }
                        }
                    });

                    if (!joinImagePopup.isShowing()) {
                        joinImagePopup.showPopupWindow();
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void mktCustomRecevie(int themeId) {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        List themeIds = new ArrayList<>();
        themeIds.add(0, themeId);
        option.put("themeIds", themeIds);
        RetrofitClient.getInstance().getNewApiService()
                .mktCustomRecevie(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if (result != null && "0".equals(result.getCode())) {
                        ToastUtil.alert(getContext(), result.getData());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    /**
     * 接口请求 - 首页悬浮活动按钮弹窗查询数据
     */
    @SuppressLint("CheckResult")
    private void PromotionPackageInfoForLogin() {
        if (closeApi) {
            return;
        }

        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");

        RetrofitClient.getInstance()
                .getNewApiService()
                .promotionQueryPromotionPackageInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result.getId() != 0) {
                        promotionReceiveCouponPackage(result.getId());
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 接口请求 - 首页悬浮活动按钮弹窗 - 点击领券
     */
    @SuppressLint("CheckResult")
    private void promotionReceiveCouponPackage(long id) {
        if (closeApi) {
            return;
        }

        Map<String, Object> options = new HashMap<>();
        options.put("couponPackageId", id);

        RetrofitClient.getInstance()
                .getNewApiService()
                .promotionReceiveCouponPackage(id)
//                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (imagePopup != null) {
                        imagePopup.dismiss();
                    }
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(getContext(), "领取成功，请至券包查看");
                        if (mActiveSmallIV != null) {
                            mActiveSmallIV.setVisibility(View.GONE);
                        }
                    } else {
                        ToastUtil.alertCenter(getContext(), "领取失败，请稍后重试");
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getWidgetsInfo(boolean loading) {
        mRefreshLy.setEnableRefresh(true);
        if (!loading) {
            mRefreshLy.setVisibility(View.GONE);
        }

        //检测一下是否是团长，挂件分享赚要用到
        getCheckCaptain();
        //默认深圳北站
        double longitude = 114.0295;
        double latitude = 22.609875;
        String areaCode = "440309";
        String cityCode = ShareInfo.getInstance().getCityCode();
        if (cityCode == null) {
            cityCode = "";
        }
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
        RetrofitClient.getInstance().getNewApiService()
                .getPageWidget("zh_CN", "1", areaCode, cityCode, latitude, longitude, positioner, null, null, null)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    if (loading) {
                        DialogUtil.dismissYJGLoadingDialog();
                        mRefreshLy.setVisibility(View.VISIBLE);
                        positioning_failed.setVisibility(View.GONE);
                    }
                    mRefreshLy.finishRefresh();
                    //背景颜色
                    String bgColor = ReleasePageBeans.getBgColor();
                    if (!StringUtil.isEmpty(bgColor)) {
                        rl_home_bg.setBackgroundColor(Color.parseColor(bgColor));
                        ((HomeRefreshHeader) mRefreshLy.getRefreshHeader()).setBgColor(bgColor);
                        mRefreshLy.setBackgroundColor(Color.parseColor(bgColor));
                    }
                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext()));
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();
                }, throwable -> {
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    mRefreshLy.finishRefresh();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    String pageBgColor;

    /**
     * 数据结构转换，非常重要，全部数据模型，并在 adapter 中区分对应数据
     *
     * @return
     */
    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        pageBgColor = "#0787F3";
        String bgColor = releasePageBean.getBgColor();
        if (bgColor != null && !bgColor.isEmpty()) {
            pageBgColor = bgColor;
        }
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();
        itemIds.clear();

        if (releasePageBean.getModuleList().size() != 0) {
            lastCmsType = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getTemplateCode();
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
            int i = 0;
            for (ReleasePageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                if (!StringUtil.isEmpty(bgColor)) {
                    module.setPageBgColor(bgColor);
                }
                itemIds.add(module.getId());
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==5" + widgets_type);
                //功能导航(金刚区)img-text-nav, 橱窗组件 showcase, 商品推荐组件 goods-recommend, 商品模块组件 goods,
                // 商品分栏组件 tabs, 热区图组件 img-map, 优惠券组件 coupon
                if ("img-text-nav".equals(widgets_type)) {// 功能导航
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_FUNC_BANNER, module));
                } else if ("tabs".equals(widgets_type)) {//页签
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TABS, module);
                    if (id == module.getId()) {
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_TABS;
                    }
                    multiItems.add(platformPageMultiItem);
                    tabTVB = module.getTemplateVariable();
                } else if ("goods".equals(widgets_type)) {//商品模块组件 一行两列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C2;
                        multiItems.add(platformPageMultiItem);
                    }
/*                    else {
//                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2_FIX_NUM, module);
//                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    *//*multiItems.add(platformPageMultiItem);*/
                    if (module.getTemplateVariable() != null) {
                        if (null != module.getTemplateVariable().getTitleText()) {
                            if (!"".equals(module.getTemplateVariable().getTitleText())) {
                                if ("新人尝鲜价".equals(module.getTemplateVariable().getTitleText())) {
                                    //新人尝鲜价
                                    platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY, module);
                                    platformPageMultiItem.setIsLastWidgets(true);
                                    lastCmsTypeNum = CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY;
                                    multiItems.add(platformPageMultiItem);
                                }
                            }
                        }
                    }
                } else if ("img-map".equals(widgets_type)) {//热区图组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_HEAT_MAP, module));
                } else if ("showcase".equals(widgets_type)) {//橱窗组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DISPLAY_WINDOW, module));
                } else if ("goods-recommend".equals(widgets_type)) {//商品推荐组件

                } else if ("coupon".equals(widgets_type)) {//优惠券组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
                }
                i++;
                /*else if ("slider".equals(widgets_type)) { // banner
                    if (module.getTemplateVariable().getPictureList() != null
                            && module.getTemplateVariable().getPictureList().size() != 0
                            && !"".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())) {
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BANNER, module));
                    }
                } else if ("bulletin".equals(widgets_type)) {// 跑马灯消息
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BULLETIN, module));
                } else if ("title".equals(widgets_type)) {// 标题挂件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TITLE, module));
                } else if ("video".equals(widgets_type)) {// 视频挂件
                    if(readPhoneStateEnable()){
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_VIDEO, module));
                    }
                } else if ("h5-multipic".equals(widgets_type)) {// 单列多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_MULTI_PIC, module));
                } else if ("cube".equals(widgets_type)) {// 魔方
                    final int type = module.getTemplateVariable().getLayout();
                    Log.v("acc22", "type==" + type);
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_CDATA_0 + type, module));
                } else if ("slide-show".equals(widgets_type)) {//单行多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_SLIDE_SHOW, module));
                } else if ("goods-r1c3".equals(widgets_type)) {//一行三列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"goods-r1c3".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C3;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                }  else if ("shop-r1cn".equals(widgets_type)) {//单行滚动店铺
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_SHOP, module));
                } else if ("shop-r1c2".equals(widgets_type)) {//矩形店铺
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"shop-r1c2".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.RECTANGLE_SHOP;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1c1s".equals(widgets_type)) {//店铺列表
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"shop-r1c1s".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SHOP_LIST;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("count-down".equals(widgets_type)) {//倒计时
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.COUNT_DOWN, module));
                } else if ("goods-r1cn".equals(widgets_type)) {//单行滚动商品
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_GOODS, module));
                } else if ("goods-r1c1b".equals(widgets_type)) {//单行大图
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"goods-r1c1b".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_LARGE;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("goods-r1c1s".equals(widgets_type)) {//单行小图
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"goods-r1c1s".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_SMALL;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("multi-coupons".equals(widgets_type)) {//优惠劵
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
                } else if ("groupon".equals(widgets_type)) {//联盛团
                    PlatformPageMultiItem platformPageMultiItem;
                    if (*//*"goods-r1c1b".equals(lastCmsType)*//*id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                }  else if ("seckill".equals(widgets_type)) {//秒杀
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SEC_KILL, module));
                } else if ("header".equals(widgets_type)) {//导航搜索
                    TemplateVariableBean templateVariable = module.getTemplateVariable();
                    setStatusBarStyle(templateVariable.getManner(), module.getTemplateVariable());
                    //multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.NAV_SEARCH_1, module));
                } else if ("header".equals(widgets_type) && templateVariable.getStyle() == 2) {//导航搜索2
                    //multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.NAV_SEARCH_2, module));
                } else if ("shop-single-carousel".equals(widgets_type)) {//店铺轮播
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SHOP_BANNER, module));
                } else if ("spacing".equals(widgets_type)) {//辅助空白
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.BLANK_SPACE, module));
                } else if ("rich-text".equals(widgets_type)) {//富文本
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
                } else {
                    //默认
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DEFAULT_TYPE, module));
                }*/
            }
            if (lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C3 || lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS
                    || lastCmsTypeNum == CmsHomeAdapter.RECTANGLE_SHOP || lastCmsTypeNum == CmsHomeAdapter.SHOP_LIST
                    || lastCmsTypeNum == CmsHomeAdapter.SINGLE_LARGE || lastCmsTypeNum == CmsHomeAdapter.SINGLE_SMALL
                    || lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C2 || lastCmsTypeNum == CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING
                    || lastCmsTypeNum == CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY) {

            } else {
                //当不是这些分页在最后一页，显示没有更多了。。
                mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
                mCmsHomeAdapter.setOnLoadMoreListener(() -> {
                });
            }
        }

        return multiItems;
    }

    public void setStatusBarStyle(int style, TemplateVariableBean templateVariable) {
        //背景图
        BackgroundBean backgroundBean = templateVariable.getBackground();
        //搜索按钮
        String searchIcon = templateVariable.getSearchIcon();
        //扫码按钮
        String scanIcon = templateVariable.getScanIcon();
        //定位图片
        String locationIcon = templateVariable.getPositionIcon();
        //下标图片
        String downIcon = templateVariable.getDownIcon();
        //消息图片
        String newsIcon = templateVariable.getNewsIcon();
        //搜索提示文字
        String searchTxt = templateVariable.getSearchTxt();
        //按钮显示方案
        //BtnShowBean btnShow = templateVariable.getBtnShow();
        //右侧按钮
        String rightIcon = templateVariable.getRightIcon();
        List<RightIcon> rightIconList = new ArrayList<>();
        if (rightIcon != null) {
            JSONArray jsonArray = JSON.parseArray(rightIcon);
            for (Object obj : jsonArray) {
                RightIcon bean = JSON.parseObject(obj.toString(), RightIcon.class);
                rightIconList.add(bean);
            }
        }
        if (style == 1) {
            mSearchBarLy_style_A.setVisibility(View.VISIBLE);
            mSearchBarLy.setVisibility(View.GONE);

            boolean hasBackgroundImg = false;
            String backgroundImg = templateVariable.getBackgroundImg();
            if (!StringUtil.isEmpty(backgroundImg)) {
                hasBackgroundImg = true;
                Glide.with(this).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        //当大于248px时，截取下面248的图片
                        //248是导航栏高度（48+32+8）dp再加上状态栏96px（转化是36dp）加起来124dp
                        if (height > 248) {
                            resource = zoomImg(resource, width, height);
                        }
                        Drawable drawable = new BitmapDrawable(resource);
                        mSearchBarLy_style_A.setBackground(drawable);
                    }
                });
                statusBarStyle = style;
                ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).init();
            }

            if (backgroundBean != null && !hasBackgroundImg) {
                //这个颜色值设置全局onSupportVisible里用
                String color = backgroundBean.getColor();
                if (!StringUtil.isEmpty(color)) {
                    statusBarColor = color;
                    ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).statusBarColor(color).init();
                    mSearchBarLy_style_A.setBackgroundColor(Color.parseColor(color));
                } else {
                    ImmersionBar.with(this).titleBar(R.id.ly_search_bar_style_A).statusBarColor("#ffffff").init();
                }
            }

            if (!StringUtil.isEmpty(searchIcon)) {
                //Glide.with(getContext()).load(urlSwitch(searchIcon)).into(tv_search_icon_style_A);
            }
            if (!StringUtil.isEmpty(scanIcon)) {
                Glide.with(getContext()).load(urlSwitch(scanIcon)).into(iv_scan_style_A);
            }
            if (!StringUtil.isEmpty(locationIcon)) {
                Glide.with(getContext()).load(urlSwitch(locationIcon)).into(iv_location_icon_style_A);
            }
            if (!StringUtil.isEmpty(downIcon)) {
                Glide.with(getContext()).load(urlSwitch(downIcon)).into(iv_down_icon_style_A);
            }
            /*if (!StringUtil.isEmpty(newsIcon)) {
                Glide.with(getContext()).load(urlSwitch(newsIcon)).into(iv_message_style_A);
            }*/
            if (rightIconList != null && rightIconList.size() > 0) {
                Glide.with(getContext()).load(urlSwitch(rightIconList.get(0).getImg())).into(iv_message_style_A);
            }

            if (!StringUtil.isEmpty(searchTxt)) {
                search_tips_style_A.setText(searchTxt);
            }
            //ly_message_style_A.setVisibility(btnShow.getDisplayNews() ? View.VISIBLE : View.GONE);
            iv_scan_style_A.setVisibility(View.GONE);
            //ly_location_style_A.setVisibility(btnShow.getDisplayLocation() ? View.VISIBLE : View.GONE);

        } else if (style == 2) {
            mSearchBarLy.setVisibility(View.VISIBLE);
            mSearchBarLy_style_A.setVisibility(View.VISIBLE);

            boolean hasBackgroundImg = false;
            String backgroundImg = templateVariable.getBackgroundImg();
            if (!StringUtil.isEmpty(backgroundImg)) {
                hasBackgroundImg = true;
                Glide.with(this).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Drawable drawable = new BitmapDrawable(resource);
                        mSearchBarLy.setBackground(drawable);
                    }
                });
                statusBarStyle = style;
                ImmersionBar.with(this).titleBar(R.id.ly_search_bar).init();
            }

            if (backgroundBean != null && !hasBackgroundImg) {
                String color = backgroundBean.getColor();
                if (!StringUtil.isEmpty(color)) {
                    statusBarColor = color;
                    ImmersionBar.with(this).titleBar(R.id.ly_search_bar).statusBarColor(color).init();
                    mSearchBarLy.setBackgroundColor(Color.parseColor(color));
                } else {
                    ImmersionBar.with(this).titleBar(R.id.ly_search_bar).statusBarColor("#ffffff").init();
                }
            }

            if (!StringUtil.isEmpty(searchIcon)) {
                Glide.with(getContext()).load(urlSwitch(searchIcon)).into(tv_search_icon);
            }

            if (!StringUtil.isEmpty(scanIcon)) {
                Glide.with(getContext()).load(urlSwitch(scanIcon)).into(iv_scan);
            }

            if (!StringUtil.isEmpty(locationIcon)) {
                Glide.with(getContext()).load(urlSwitch(locationIcon)).into(iv_location_icon);
            }
            if (!StringUtil.isEmpty(downIcon)) {
                Glide.with(getContext()).load(urlSwitch(downIcon)).into(iv_down_icon);
            }
            if (!StringUtil.isEmpty(newsIcon)) {
                Glide.with(getContext()).load(urlSwitch(newsIcon)).into(iv_message);
            }

            if (!StringUtil.isEmpty(searchTxt)) {
                search_tips.setText(searchTxt);
            }

            /*ly_message.setVisibility(btnShow.getDisplayNews() ? View.VISIBLE : View.GONE);
            iv_scan.setVisibility(btnShow.getDisplayScan() ? View.VISIBLE : View.GONE);
            ly_location.setVisibility(btnShow.getDisplayLocation() ? View.VISIBLE : View.GONE);*/
        }
    }

    public String urlSwitch(String url) {
        if (!url.startsWith("https:")) {
            url = "https://" + url;
        }
        return url;
    }

    /**
     * 返回顶部
     */
    public void rollBackTop() {
        if (mContainerRV != null) {
            //nested_scrollview.fullScroll(View.FOCUS_UP);
            mContainerRV.smoothScrollToPosition(0);
        }
    }

    /**
     * set搜索栏
     */
    public void setSearchStyle(TemplateVariableBean templateVariable) {
        Log.v("dsfdsdss", "templateVariable==" + templateVariable);
        Log.v("dsfdsdss", "templateVariable==" + templateVariable.getTitle());
        setStatusBarStyle(/*templateVariable.getManner()*/1, templateVariable);
    }

    /**
     * tab锚点定位
     */
    public void scrollToPosition(long tabId, long id) {
        //用了nested_scrollview，这里应该有问题了，待处理
        int position = 0;
        int navPosition = 1;//需要减去导航栏的一个位置
        int tabOnTop = 0;//如果tab先查询到，说明是锚点到tab下面的挂件，计算位置需要减去tab的一个位置
        for (int i = 0; i < itemIds.size(); i++) {
            if (itemIds.get(i) == tabId) {
                tabOnTop = 1;
            }
            if (itemIds.get(i) == id) {
                position = i - tabOnTop - navPosition;
            }
        }
        if (linearLayoutManager != null) {
            linearLayoutManager.scrollToPositionWithOffset(position, 0);
        }
    }

    private SimpleMultiPurposeListener getRefreshListener() {
        return new SimpleMultiPurposeListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                super.onRefresh(refreshLayout);
                getWidgetsInfo(true);
            }

            @Override
            public void onStateChanged(@NonNull RefreshLayout refreshLayout, @NonNull RefreshState oldState, @NonNull RefreshState newState) {
                super.onStateChanged(refreshLayout, oldState, newState);
                switch (newState) {
                    case PullDownToRefresh:
                        //mSearchBarLy.setVisibility(View.GONE);
                        break;
                    case PullDownCanceled:
                    case RefreshFinish:
                        //mSearchBarLy.setVisibility(View.VISIBLE);
                        break;
                }
            }
        };
    }

    private void smoothMoveToPosition(RecyclerView recyclerView, int postion) {
        int firstItem = recyclerView.getChildLayoutPosition(recyclerView.getChildAt(0));
        int lastItem = recyclerView.getChildLayoutPosition(recyclerView.getChildAt(recyclerView.getChildCount() - 1));
        if (postion < firstItem) {
            recyclerView.smoothScrollToPosition(postion);
        } else if (postion <= lastItem) {
            int movePostion = postion - firstItem;
            if (movePostion >= 0 && movePostion < recyclerView.getChildCount()) {
                int top = recyclerView.getChildAt(movePostion).getTop();
                recyclerView.smoothScrollBy(0, top);
            }
        } else {
            recyclerView.smoothScrollToPosition(postion);
            mShouldScroll = true;
            mToPostion = postion;
        }
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int bannerHeight = ScreenUtil.dp2px(240);
            final int screenHeight = ScreenUtil.getDisplayHeight();
            int totalDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (mShouldScroll && RecyclerView.SCROLL_STATE_IDLE == newState) {
                    LogUtil.d("PlatformHome", "onScrollStateChanged  SCROLL_STATE_IDLE and ShouldScroll");
                    mShouldScroll = false;
                    smoothMoveToPosition(recyclerView, mToPostion);
                }
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (dy == 0) {
                    totalDy = 0;
                } else {
                    totalDy = Math.max(0, totalDy + dy);
                }
                // 搜索栏渐变
                float alpha = Math.max(0f, Math.min(1f, (float) totalDy / bannerHeight));

                Timber.d("Dy: %d - ScrollY：%d", dy, totalDy);

                // TabBar 回到顶部
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_HOLDER)
                        .setHolderStatus(totalDy > screenHeight));

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() - 1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
                    //滑动到底部,通知去加载
                    mCmsHomeAdapter.load(lastCmsTypeNum);
                }

                final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                final int firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
                if (firstVisibleItemPosition == recyclerView.getLayoutManager().getItemCount() - 1 && lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS) {
                    if (layoutCategoryFilter != null) {
                        showTab();
                        layoutCategoryFilter.setVisibility(View.VISIBLE);
                    }
                } else {
                    if (layoutCategoryFilter != null) layoutCategoryFilter.setVisibility(View.GONE);
                }

            }
        };
    }

    public void showTab() {
        List<TabsBean> tabs = tabTVB.getTabs();
        if (mAllCateS.isEmpty()) {
            //默认选中的tab项
            int defaultTabItem = defaultTab == 0 ? tabTVB.getDefaultTab() : defaultTab;
            for (int i = 0; i < tabs.size(); i++) {
                mAllCateS.add(new ThreeColumnsTitle(tabs.get(i).getTitle(), tabs.get(i).getSubtitle(), i == defaultTabItem));
            }
        }

        mTabAdapter = new TabAdapterStyle2(mAllCateS);
        if (rv_category_filter.getItemDecorationCount() == 0) {
            rv_category_filter.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                    .colorResId(R.color.color_transparent)
                    .sizeResId(R.dimen.dp_3)
                    .build());
        }
        String tabBackColor = tabTVB.getBackgroundColor();
        if (StringUtil.isEmpty(tabBackColor)) {
            tabBackColor = "#ffffffff";
        }
        rv_category_filter.setBackgroundColor(Color.parseColor(tabBackColor));
        rv_category_filter.setAdapter(mTabAdapter);
    }

    public class TabAdapterStyle2 extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt> {
//        List<ThreeColumnsTitle> allCate = new ArrayList<>();

        public TabAdapterStyle2(@Nullable List<ThreeColumnsTitle> data) {
            super(R.layout.fragment_new_home_goods_two_columns_item, data);
//            allCate = data;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle cate) {
            List<TabsBean> tabs = tabTVB.getTabs();
            //主标题默认  背景颜色，字体颜色
            /*DefaultColorBean defaultColorBean = tabTVB.getDefaultColor();
            //主标题选中  背景颜色，字体颜色
            //ActiveColorBean activeColorBean = tabTVB.getActiveColor();
            //副标题默认  背景颜色，字体颜色
            SubDefaultColorBean subDefaultColorBean = tabTVB.getSubDefaultColor();
            //副标题选中  背景颜色，自提颜色
            SubActiveColorBean subActiveColorBean = tabTVB.getSubActiveColor();*/
            //背景图
            String backgroundImg = tabTVB.getBackgroundImg();
            ImageView tabIcon = helper.getView(R.id.iv_tab_icon);
            TextView tvTitle = helper.getView(R.id.tv_category_title);
            if (StringUtil.isEmpty(cate.getPic())) {
                tabIcon.setVisibility(View.GONE);
                tvTitle.setVisibility(View.VISIBLE);
            } else {
                tabIcon.setVisibility(View.VISIBLE);
                Glide.with(mContext).load(cate.getPic()).into(tabIcon);
                tvTitle.setVisibility(View.GONE);
            }
            try {
                helper.setText(R.id.tv_category_title, cate.getTitle())
                        .setText(R.id.tv_category_name, cate.getName())
                        .setChecked(R.id.tv_category_name, cate.getCheck())
                        /*.setTextColor(R.id.tv_category_name, cate.getCheck() ?
                                Color.parseColor(subActiveColorBean.getActiveSubFontColor())
                                : Color.parseColor(subDefaultColorBean.getSubFontColor()))
                        .setTextColor(R.id.tv_category_title, *//*cate.getCheck() ?
                                Color.parseColor(activeColorBean.getActiveFontColor())
                                : *//*Color.parseColor(defaultColorBean.getFontColor()))*/
                        .setOnClickListener(R.id.ly_cate, v -> {
                            refreshThreeColumns(cate);
                            mCmsHomeAdapter.checkItem(cate);  //  通知下面tab 刷新最新选中效果
                        });


                TextView tv_category_name = helper.getView(R.id.tv_category_name);
                RelativeLayout ly_cate = helper.getView(R.id.ly_cate);
                ly_cate.setBackgroundColor(getResources().getColor(R.color.white));
                ly_cate.setGravity(Gravity.CENTER_VERTICAL);
                ImageView ivSelectFire = helper.getView(R.id.iv_select_fire);
                if (cate.getCheck()) {
                    LogUtils.d(TAG, cate.getTitle() + " is checked");
                    tvTitle.setTextSize(16);
                    tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    ivSelectFire.setVisibility(View.VISIBLE);
                    helper.setGone(R.id.view_select_indicates, true);
                    /*if (!StringUtil.isEmpty(subActiveColorBean.getActiveSubBgColor())) {
                        CornerBorderDrawable.setDrawable(tv_category_name,
                                SizeUtil.pxFormDip(10, mContext),
                                Color.parseColor(subActiveColorBean.getActiveSubBgColor()));
                    }*/
                    /*if (!StringUtil.isEmpty(activeColorBean.getActiveBgColor())) {
                        ly_cate.setBackgroundColor(Color.parseColor(activeColorBean.getActiveBgColor()));
                    }*/
                } else {
                    LogUtils.d(TAG, cate.getTitle() + " is unchecked");
                    ivSelectFire.setVisibility(View.INVISIBLE);
                    tvTitle.setTextSize(14);
                    tvTitle.setTypeface(Typeface.DEFAULT);
                    helper.setGone(R.id.view_select_indicates, false);
                    //CornerBorderDrawable.setDrawable(tv_category_name,
                    //     SizeUtil.pxFormDip(10, mContext),
                    //    Color.parseColor(StringUtil.isEmpty(subDefaultColorBean.getSubBgColor()) ? "#00000000" : subDefaultColorBean.getSubBgColor()));//没选中，子标题背景色设置为透明
//                    ly_cate.setBackgroundColor(Color.parseColor("#00000000"));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!StringUtil.isEmpty(backgroundImg)) {
                Glide.with(getContext()).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Drawable drawable = new BitmapDrawable(resource);
                        rv_category_filter.setBackground(drawable);
                    }
                });
            } else {
                /*if (!StringUtil.isEmpty(defaultColorBean.getBgColor())) {
                    rv_category_filter.setBackgroundColor(Color.parseColor(defaultColorBean.getBgColor()));
                }*/
            }
        }
    }

    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        if (mAllCateS != null && !mAllCateS.isEmpty()) {
            for (int i = 0; i < mAllCateS.size(); i++) {
                final ThreeColumnsTitle cateInfo = mAllCateS.get(i);
                String title = cateInfo.getTitle();
                cateInfo.setCheck(cate.getTitle().equals(title));
            }
            mTabAdapter.notifyDataSetChanged();
        }
    }

    public void setDefaultTab(int defaultTab) {
        this.defaultTab = defaultTab;
    }

    /**
     * 点击页签，页签位置回到顶部
     */
    public void scrollToTab(int position) {
        if (linearLayoutManager != null) {
            linearLayoutManager.scrollToPositionWithOffset(position, 0);
        }
    }

    private void startMessageIfLogin() {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(new MessageCenterFragment());
        });
    }

    //登录登出需要刷新首页，更新团长状态
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(LoginSuccessEvent loginSuccessEvent) {
        getWidgetsInfo(true);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLogoutSuccess(UserEvent userEvent) {
//        if (locationEnable() && isGpsOPen(getContext())) {
//            getWidgetsInfo(true);
//        }
        if (mAddressViewModel != null) {
            mAddressViewModel.initAddress(this, LocationManager.getInstance().locationAndGpsEnable());
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserInfoSaved(UserInfoSavedEvent event) {
        mPushViewModel.bindUser(this);
    }

    /**
     * 接收tab展开弹窗、切换tab等事件
     *
     * @param event
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onShowAllKindTabsWindow(TabSelectEvent event) {
        if (event.getType() == TabSelectEvent.EVENT_SHOW_TAB_WINDOW) {
            showAllKindTabsWindow(event.getAllCates());
        } else if (event.getType() == TabSelectEvent.EVENT_TYPE_CHANGED) {
            refreshThreeColumns(mAllCateS.get(event.getPos()));
        }
    }

    private void showAllKindTabsWindow(List<ThreeColumnsTitle> allCates) {
        if (!AllkindTabsPopuWinsow.isShowing() && allCates != null && !allCates.isEmpty()) {
            AllkindTabsPopuWinsow.createPopupWindow(getActivity(), allCates, getActivity().getWindow());
            AllkindTabsPopuWinsow.showPopupWindowAsDropDown(mSearchBarLy_style_A);
        }
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 得到新的图片
        Bitmap newBm = Bitmap.createBitmap(bm, 0, newHeight - 248, newWidth, 248);
        return newBm;
    }

    private void getQrCodeConfig() {
        if (closeApi) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getQrCodeConfig("4")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null) {
                        if (!AccountHelper.getInstance().isLogin() && "1".equals(result.getActivityCode())) {
                            Gson gson = new Gson();
                            ActivityCodeMessageBean activityCodeMessageBean = gson.fromJson(result.getUrl(), ActivityCodeMessageBean.class);
                            loginMessage.setText(activityCodeMessageBean.getDesc());
                            tvCategoryName.setText(activityCodeMessageBean.getButton());
                            rl_new_user_login.setVisibility(View.VISIBLE);
                        } else {
                            rl_new_user_login.setVisibility(View.GONE);
                        }
                    } else {
                        rl_new_user_login.setVisibility(View.GONE);
                    }
                }, throwable -> {
                });
    }


    /**
     * 获取获取预计送达时间
     */
    @SuppressLint("CheckResult")
    public void getDeliveryTime() {
        String positioner = ShareInfo.getInstance().getPositioner();
        List<StoreIdTypeBean> storeType = ShareInfo.getInstance().getStoreIdTypeList();
        if (storeType == null || storeType.size() == 0) {//没有店铺不显示预计时间
            tvDeliveryTime.setVisibility(View.GONE);
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getDeliveryTime(positioner, "")
                .map(new ResultCodeTransformFunction<>())
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(GetDeliveryTimeBean -> {
                    int day = GetDeliveryTimeBean.getDeliveryday();//0：当天 1：明天 2：后天
                    int type = GetDeliveryTimeBean.getDeliveryType();//1: 极速达 2: 半日达 3: 全城配 4: 全球购
                    StringBuilder sb = new StringBuilder();
                    if (type == 4) {
                        sb.append("24小时内发货");
                    } else {
                        sb.append("最快");
                        if (type == 2 || type == 3) {
                            if (day == 0) {
                                sb.append("今天");
                            } else if (type == 1) {
                                sb.append("明天");
                            } else if (type == 2) {
                                sb.append("后天天");
                            } else {
                                String date = DateUtil.getAfterTime(type, "MM月dd日");
                                sb.append(date);
                            }
                        }
                        String time = GetDeliveryTimeBean.getDeliveryStartTime();
                        if (time != null || !time.isEmpty()) {
                            sb.append(time);
                        }
                        sb.append("送达");
                    }
                    tvDeliveryTime.setVisibility(View.VISIBLE);
                    tvDeliveryTime.setText(sb.toString());
                }, throwable -> {
                });
    }

}
