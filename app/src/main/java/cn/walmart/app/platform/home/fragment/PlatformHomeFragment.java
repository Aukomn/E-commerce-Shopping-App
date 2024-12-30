package cn.walmart.app.platform.home.fragment;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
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
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.address.viewmodel.AddressViewModel;
import cn.walmart.app.base.RecyclerViewItemHeightDecoration;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.AddressChangeSuccessEvent;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.HomeContainerEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.event.UserInfoSavedEvent;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.messagecenter.fragment.MessageCenterFragment;
import cn.walmart.app.messagecenter.fragment.MsgCentreFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.ActivityCodeMessageBean;
import cn.walmart.app.platform.home.bean.BackgroundBean;
import cn.walmart.app.platform.home.bean.HomePopupADListBean;
import cn.walmart.app.platform.home.bean.HoverWindowBean;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.RightIcon;
import cn.walmart.app.platform.home.bean.StoreIdTypeBean;
import cn.walmart.app.platform.home.bean.TabsBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.home.view.AnimationNestedScrollView;
import cn.walmart.app.platform.search.fragment.PlatformSearchFragment;
import cn.walmart.app.popup.CommonPopup;
import cn.walmart.app.popup.HomeAdPopup;
import cn.walmart.app.popup.ImagePopup;
import cn.walmart.app.popup.PermissionExplainPopup;
import cn.walmart.app.push.PushViewModel;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.ContextUtil;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PreferenceUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetPopupHelper;
import cn.walmart.app.widget.AllkindTabsPopuWinsow;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.CenterSmoothScroller;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.dialog.YJGLoadingDialog;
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
    /**
     * 手动点击关闭定位提醒
     */
    private static final String MANUAL_CLOSE_LOCATION_KEY = "manualCloseLocation";

    private PushViewModel mPushViewModel;


    @BindView(R.id.ly_search_bar)
    View mSearchBarLy;

    @BindView(R.id.searchLayoutBg)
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
    @BindView(R.id.bgHomeTop)
    ImageView bgHomeTop;
    @BindView(R.id.ly_search_style_A)
    LinearLayout ly_search_style_A;
    @BindView(R.id.llLocationAddress)
    LinearLayout llLocationAddress;

    @BindView(R.id.tv_message_badge_style_A)
    BadgeValueTextView badgeValueTextView;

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
    @BindView(R.id.clPlatformHomeTop)
    ConstraintLayout clPlatformHomeTop;

    //先关掉无关的接口
    boolean closeApi = true;

    boolean mLocationEnable;
    boolean goToLocation;

    private AddressViewModel mAddressViewModel;
    private boolean mShouldScroll;
    private int mToPostion;
    private List<ThreeColumnsTitle> mAllCateS = new ArrayList<>();
    private String TAG = "PlatformHomeFragment";
    private YJGEmptyView emptyView = null;

    private boolean isHomeModel = true;
    private String type = "1";
    private String id = null;
    private boolean isChangeAddressNoRefresh = false;

    public static PlatformHomeFragment newInstance(String id) {
        Bundle args = new Bundle();
        PlatformHomeFragment fragment = new PlatformHomeFragment();
        args.putString("id", id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getIntentId() != null) {
            isHomeModel = false;
            type = "2";
            id = getIntentId();
        }
    }

    private String getIntentId() {
        if (getArguments() != null && !TextUtils.isEmpty(getArguments().getString("id"))) {
            return getArguments().getString("id");
        }
        return null;
    }

    @SuppressLint("WrongConstant")
    @OnClick({R.id.iv_scan, R.id.ly_search, R.id.ly_search_style_A, R.id.vSearch, R.id.ivLocation,
            R.id.ly_message, R.id.ly_message_style_A, R.id.tv_location_open,
            R.id.city_name, R.id.city_name_style_A, R.id.location_view_close,
            R.id.iv_location_icon_style_A, R.id.tvDeliveryTime,
            R.id.tv_select_location, R.id.tv_open_positioning, R.id.rl_new_user_login, R.id.iv_tab_arrow})
    public void onClick(View view) {
        switch (view.getId()) {
            /*case R.id.iv_scan:
            case R.id.iv_scan_style_A:
                ((SupportFragment) getParentFragment()).start(QRCodeScanFragment.newInstance(TYPE_UNKNOWN).setBaseFragment(this));
                break;*/
            case R.id.ly_search:
            case R.id.ly_search_style_A:
            case R.id.vSearch:
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("platformHome"));
                break;
            case R.id.ly_message:
            case R.id.ly_message_style_A:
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
            case R.id.ivLocation:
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
                    PreferenceUtil.putLong(getContext(), MANUAL_CLOSE_LOCATION_KEY, System.currentTimeMillis());
                }
                break;
            case R.id.iv_tab_arrow:
                showAllKindTabsWindow(mAllCateS);
                break;
        }
    }

    PermissionExplainPopup permissionExplainPopup;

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
        if (isHomeModel) {
            mPushViewModel = new ViewModelProvider(this).get(PushViewModel.class);
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this).titleBar(R.id.titleBar).statusBarColor("#ffffff").init();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.titleBar).init();
        if (isHomeModel) {
            setStatusBarColor();
            // 首页悬浮活动按钮弹窗查询
            ShareInfo info = ShareInfo.getInstance();

            if (!info.isClickCouponPopup & AccountHelper.getInstance().isLogin()) {
                promotionQueryPromotionPackageInfo();
            }
            if (!AccountHelper.getInstance().isLogin() && mActiveSmallIV != null && mActiveSmallIV.getVisibility() == View.VISIBLE) {
                mActiveSmallIV.setVisibility(View.GONE);
            }

            if (city_name_style_A != null && !StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
                city_name_style_A.setText(ShareInfo.getInstance().getAddress());
            }

            if (!mLocationEnable && goToLocation && locationEnable()) {
                goToLocation = false;
                LogUtils.i(TAG, "onSupportVisible startLocationByEnable mLocationEnable:" + mLocationEnable + ",goToLocation:" + goToLocation);
                startLocationByEnable();
//            getPositioner();
            }
            setRlNewLocationVisible();
        }else {
            getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//黑色
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                getActivity().getWindow().setStatusBarColor(getActivity().getResources().getColor(R.color.color_ffffff));
            }
        }

        if (ShareInfo.getInstance().isPositionerInited()) {
            if (mCmsHomeAdapter == null || mCmsHomeAdapter.getData().isEmpty() || isChangeAddressNoRefresh) {
                requestHomeData();
                isChangeAddressNoRefresh = false;
            }
        }
        if (isHomeModel) {//每次都要刷新一下送达时间
            getDeliveryTime();
            getUnreadMsg();
        }

    }

    private void setStatusBarColor() {
        if (clPlatformHomeTop.getVisibility() == View.VISIBLE) {
            ImmersionBar.with(this).titleBar(R.id.titleBar).statusBarColor("#ffffff").init();
        } else {
            if (!StringUtil.isEmpty(statusBarColor)) {
                ImmersionBar.with(this).titleBar(R.id.titleBar).statusBarColor(statusBarColor).init();
                mSearchBarLy_style_A.setBackgroundColor(Color.parseColor(statusBarColor));
            } else {
                //ImmersionBar.with(this).titleBar(R.id.titleBar).statusBarColor("#0787F3").init();
                StatusTopBar(true);
            }
        }

    }

    /**
     * 获取/切换地址后，才可以请求首页组件和送达时间
     */
    private void requestHomeData() {
        getWidgetsInfo(true, type, id);
    }

    /**
     * 更改店铺事件触发
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        if (!isHomeModel) return;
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
                if (isVisible()) {
                    requestHomeData();
                } else {
                    isChangeAddressNoRefresh = true;
                }
                break;
        }
    }

    @BindView(R.id.search_sv_view)
    AnimationNestedScrollView search_sv_view;
    @BindView(R.id.rl_addresstop)
    RelativeLayout rl_addresstop;
    //页签吸顶定义的相关参数
    private int tabsIndex = -1;//页签（需要吸顶的item，position）
    private int tabsTopHeight = 0;//页签顶部item总高度
    List<Integer> positionList = new ArrayList<>();//已计算过的item，position集合
    private RecyclerViewItemHeightDecoration decorationRecy = null;

    // 顶部条的y
    private int categoryFilterY = 0;
    // tabsIndex的y
    private int tabsIndexY = 1;

    // 列表的长度
    private int recyclerCount = 0;

    //搜索框平滑动效
    private void adimationShow() {
        ViewGroup.MarginLayoutParams searchLayoutParams = (ViewGroup.MarginLayoutParams) ly_search_style_A.getLayoutParams();

        int LL_SEARCH_MIN_TOP_MARGIN = dp2px(getActivity(), 4.5f);//布局关闭时顶部距离
        int LL_SEARCH_MAX_TOP_MARGIN = dp2px(getActivity(), 49f);//布局默认展开时顶部距离
        int LL_SEARCH_MAX_WIDTH = getScreenWidth(getActivity()) - dp2px(getActivity(), 30f);//布局默认展开时的宽度
//       val LL_SEARCH_MIN_WIDTH = getScreenWidth(this) - dp2px(this, 82f);//布局关闭时的宽度  安 居客的效果的代码
        int LL_SEARCH_MIN_WIDTH = getScreenWidth(getActivity()) - dp2px(getActivity(), 50f);//布局关闭时的宽度  京东效果
        int TV_TITLE_MAX_TOP_MARGIN = dp2px(getActivity(), 11.5f);
        final int screenHeight = ScreenUtil.getDisplayHeight();
        int categoryHeight = dp2px(getActivity(), 40f);
        search_sv_view.setOnAnimationScrollListener(dy -> {
            /*EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_HOLDER)
                    .setHolderStatus(dy > screenHeight));*/
            if (isHomeModel) {
                float searchLayoutNewTopMargin = LL_SEARCH_MAX_TOP_MARGIN - dy;
//                var searchLayoutNewWidth: Float =
//                    LL_SEARCH_MAX_WIDTH - dy * 0.5f //此处 * 1.3f 可以设置搜索框宽度缩放的速率  安 居客的效果的代码
                float searchLayoutNewWidth = LL_SEARCH_MAX_WIDTH - dy * 1.3f; //此处 * 1.3f 可以设置搜索框宽度缩放的速率  京东效果
                float titleNewTopMargin = (float) (TV_TITLE_MAX_TOP_MARGIN - dy * 0.25);
                //处理布局的边界问题
                if (searchLayoutNewWidth < LL_SEARCH_MIN_WIDTH) {
                    searchLayoutNewWidth = LL_SEARCH_MIN_WIDTH;
                }
                if (searchLayoutNewTopMargin < LL_SEARCH_MIN_TOP_MARGIN) {//到顶部,滑动停止
                    searchLayoutNewTopMargin = LL_SEARCH_MIN_TOP_MARGIN;
                    clPlatformHomeTop.setVisibility(View.VISIBLE);
                    ly_search_style_A.setVisibility(View.GONE);
                } else {
                    clPlatformHomeTop.setVisibility(View.GONE);
                    ly_search_style_A.setVisibility(View.VISIBLE);
                    if (dy == 0) {
                        setStatusBarColor();
                        mSearchBarLy_style_A.setBackgroundColor(getResources().getColor(R.color.color_transparent));
                        iv_location_icon_style_A.setColorFilter(Color.parseColor("#ffffff"), PorterDuff.Mode.SRC_IN);
                    } else {
                        setTittle(true);
                        mSearchBarLy_style_A.setBackgroundColor(getResources().getColor(R.color.white));
                        iv_location_icon_style_A.setColorFilter(Color.parseColor("#000000"), PorterDuff.Mode.SRC_IN);
                    }
                }

                Float titleAlpha = titleNewTopMargin / TV_TITLE_MAX_TOP_MARGIN;
                if (titleAlpha < 0) {
                    titleAlpha = 0f;
                }
                llLocationAddress.setAlpha(titleAlpha);
                mSearchBarLy_style_A.setAlpha(1f - titleAlpha);
                searchLayoutParams.topMargin = (int) searchLayoutNewTopMargin;
                searchLayoutParams.width = (int) searchLayoutNewWidth;
                ly_search_style_A.setLayoutParams(searchLayoutParams);
            }


            if (categoryFilterY <= 0) {
                int[] location = new int[2];
                layoutCategoryFilter.getLocationOnScreen(location);
                categoryFilterY = location[1] - layoutCategoryFilter.getHeight();
                tabsIndexY = categoryFilterY + 1;
            }


            //判断页签组件导航是否滚动到顶部
            if (dy > 500) {
//                addRVItemDecorationToMeasure();

                if (mCmsHomeAdapter != null
                        && mCmsHomeAdapter.getData() != null
                        && !mCmsHomeAdapter.getData().isEmpty()
                        && (recyclerCount != mCmsHomeAdapter.getData().size() || recyclerCount == 0 || tabsIndex == -1)) {
                    List<PlatformPageMultiItem> multiItems = mCmsHomeAdapter.getData();
                    recyclerCount = multiItems.size();
                    for (int i = 0; i < multiItems.size(); i++) {
                        Log.e("plaframHome", "position--" + i + "--type" + multiItems.get(i).getItemType());
                        if (multiItems.get(i).getItemType() == CmsHomeAdapter.ITEM_TABS) {
                            tabsIndex = i;
                        }
                    }
                }

                if (mContainerRV != null){
                    LinearLayoutManager layoutManager = (LinearLayoutManager) mContainerRV.getLayoutManager();
                    View tabsIndexView = layoutManager.getChildAt(tabsIndex);
                    if (tabsIndexView != null) {
                        int[] location = new int[2];
                        tabsIndexView.getLocationOnScreen(location);
                        tabsIndexY = location[1];
                    } else {
                        tabsIndexY = categoryFilterY + 1;
                    }
                }
            }
//            if (!positionList.isEmpty() && tabsTopHeight > 0 && (dy / 0.65f - categoryHeight) > tabsTopHeight) {
            if (categoryFilterY > 0 && categoryFilterY > tabsIndexY) {
//                Log.e("==position--", dy + "-----" + tabsIndex + "----height---------" + tabsTopHeight + "----" + categoryHeight);
                if (layoutCategoryFilter != null) {
                    showTab();
                    mSearchBarLy_style_A.setAlpha(1f);
                    layoutCategoryFilter.setVisibility(View.VISIBLE);
                }
            } else {
                if (layoutCategoryFilter != null) layoutCategoryFilter.setVisibility(View.GONE);
            }
        });
    }

    /**
     * 添加itemDecoration,测量分栏所在的位置，需要滚动的高度
     */
    private void addRVItemDecorationToMeasure() {
        if (decorationRecy == null && mCmsHomeAdapter != null) {
            if (mCmsHomeAdapter != null && mCmsHomeAdapter.getData() != null && mCmsHomeAdapter.getData().size() > 0) {
                List<PlatformPageMultiItem> multiItems = mCmsHomeAdapter.getData();
                for (int i = 0; i < mCmsHomeAdapter.getData().size(); i++) {
//                    Log.e("plaframHome", "position--" + i + "--type" + multiItems.get(i).getItemType());
                    if (multiItems.get(i).getItemType() == CmsHomeAdapter.ITEM_TABS) {
                        tabsIndex = i;
                    }
                }
            }
            decorationRecy = new RecyclerViewItemHeightDecoration(new RecyclerViewItemHeightDecoration.OnItemHeightListener() {
                @Override
                public void onItemHeight(int position, int height) {
                    // 使用position和height变量
                    if (tabsIndex != -1 && tabsIndex > position && !positionList.contains(position)) {
                        positionList.add(position);
                        tabsTopHeight += height;
                    }
                }
            });
            mContainerRV.addItemDecoration(decorationRecy);
        }
    }


    private int dp2px(Context context, Float dpValue) {
        if (context == null) {
            return 0;
        } else {
            Float scale = context.getResources().getDisplayMetrics().density;
            float scale2 = dpValue * scale + 0.5f;
            return (int) scale2;
        }

    }

    private YJGLoadingDialog homeLoading;

    private void showLoadingDialog(Context context) {
        if (homeLoading != null && homeLoading.isShowing())
            return;
        homeLoading = new YJGLoadingDialog(context);
        homeLoading.setCancelable(false);
        homeLoading.setCanceledOnTouchOutside(false);
        homeLoading.show();
    }

    private void dismissHomeDialog() {
        if (homeLoading != null) {
            if (homeLoading.isShowing()) {
                Context context = homeLoading.getContext();
                Activity activity = ContextUtil.getActivity(context);
                if (activity != null) {
                    if (activity.isFinishing())
                        return;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())
                        return;
                }
                homeLoading.dismiss();
            }
            homeLoading = null;
        }
    }

    private int getScreenWidth(Context context) {
        if (context == null) {
            return 0;
        } else {
            return context.getResources().getDisplayMetrics().widthPixels;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);
        if (isHomeModel) {
            getView().findViewById(R.id.rlPageTitle).setVisibility(View.GONE);
            mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
            mAddressViewModel.addressInfosLiveData.observe(this, new Observer<List<AddressListItem>>() {
                @Override
                public void onChanged(List<AddressListItem> infos) {
                    LogUtils.i(TAG, "addressInfosLiveData addressInfoSize:" + (infos == null ? "null" : infos.size()));
                    if (AccountHelper.getInstance().isLogin()) {
                        if (infos != null && infos.isEmpty()) {//地址为空
                            showNoAddressLocationPopup(1, LocationManager.getInstance().locationAndGpsEnable());
                        }
                    }
                }
            });
            mAddressViewModel.callAddressChangeLiveData.observe(this, new Observer<Boolean>() {
                @Override
                public void onChanged(Boolean success) {
                    LogUtils.i(TAG, "callAddressChangeLiveData success:" + success);
                    mLocationEnable = false;
                    ShareInfo.getInstance().setPositionerInited(true);
                    if (success == null) return;
                    if (!success) {
                        showToast("更换地址失败，请稍后再试");
                        city_name_style_A.setText("地址获取失败");
                        return;
                    }
                    if (AccountHelper.getInstance().isLogin()) {
                        EventBus.getDefault().post(new CartNumberEvent());
//                        if (!mAddressViewModel.hasAddress()) {
//                            showNoAddressLocationPopup(2, LocationManager.getInstance().locationAndGpsEnable());
//                        }
                    }
                }
            });

            //根据定位获取店铺，positioner
            if (locationEnable() && isGpsOPen(getContext())) {
//                rl_new_location.setVisibility(View.GONE);
                homePageLocation(true);
            } else {
//                rl_new_location.setVisibility(View.VISIBLE);
                //自动弹位置授权
                boolean isFirstCome = PreferenceUtil.getBoolean(getContext(), "first_come", true);
                if (isFirstCome) {
                    rl_new_location.findViewById(R.id.tv_location_open).performClick();
                    PreferenceUtil.putBoolean(getContext(), "first_come", false);
                }
                homePageLocation(true);
            }
            // 接口请求 - 站内更新
            updataAPKData();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isNeedShowADPop()) {
                        getAdPopWidgetsInfo();
                    }
                }
            }, 3000);

            if (AccountHelper.getInstance().isLogin()) {
                //hoverWindow();
                mPushViewModel.bindUser(this);
                getUnreadMsg();
            }
            //adimationShow();
        } else {
            if (getView() == null) return;
            getView().findViewById(R.id.ly_search_bar).setVisibility(View.GONE);
            getView().findViewById(R.id.ly_search_style_A).setVisibility(View.GONE);
            getView().findViewById(R.id.ly_location_style_A).setVisibility(View.GONE);
            getView().findViewById(R.id.ly_message_style_A).setVisibility(View.GONE);
            getView().findViewById(R.id.iv_not_home_back).setOnClickListener(v -> {
                EventBus.getDefault().post(new HomeContainerEvent());
            });
            getView().findViewById(R.id.rlPageTitle).setVisibility(View.VISIBLE);
        }

        imagePopup = new ImagePopup(getContext());
        initRecyclerView();
//        saveKeyStoreData();
    }

    /**
     * 初始化列表和刷新控件
     */
    private void initRecyclerView() {
        linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        //mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mContainerRV.setItemViewCacheSize(20);
        mContainerRV.setHasFixedSize(true);
        mContainerRV.setItemAnimator(null);
        mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment(), this);
        mCmsHomeAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        mCmsHomeAdapter.setEnableLoadMore(false);
//        mCmsHomeAdapter.setHeaderFooterEmpty(false, false);
        mContainerRV.setAdapter(mCmsHomeAdapter);
//        mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
//        mCmsHomeAdapter.setEnableLoadMore(true);
//        mCmsHomeAdapter.setUpFetchEnable(true);

        mRefreshLy.setEnableLoadMore(false);
        mRefreshLy.setDragRate(0.9f);

        mRefreshLy.setOnMultiPurposeListener(new SimpleMultiPurposeListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                super.onRefresh(refreshLayout);
                //上拉刷新，获取首页组件
                getWidgetsInfo(true, type, id);
                if (mRefreshLy != null){
                    mRefreshLy.finishRefresh(1500);
                }
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                super.onLoadMore(refreshLayout);
                mCmsHomeAdapter.load(lastCmsTypeNum);
                //加载更多,加载更多商品
                if (mRefreshLy != null){
                    mRefreshLy.finishLoadMore(1000);
                }
            }
        });
    }

    private void showNoAddressLocationPopup(int source, boolean isOpenLocation) {
        LogUtils.e(TAG, "showNoAddressLocationPopup source:" + source);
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
            rl_new_location.setVisibility(View.GONE);
            PreferenceUtil.putLong(getContext(), MANUAL_CLOSE_LOCATION_KEY, System.currentTimeMillis());
        } else {
            commonPopup.setTopText("新增收货地址").withTopClick(onClickListener);
        }
        commonPopup.showPopupWindow();
    }

    /**
     * 接口请求 - 站内更新
     */
    @SuppressLint("CheckResult")
    private void updataAPKData() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUpgrade2(0, "cn.walmart.o2o")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        //更新标志位(0:不更新,1:更新)
                        //result.getData().updateFlag = 1;//测试用，让它更新
                        if (result.getData().updateFlag != 0) {
                            if (AppUtil.getAppVersionName(getContext()).equals(result.getData().versionCode)) {
                                return;
                            }
                            //updateAPK(result.getData().obtainUrl, result.getData().describe, result.getData().updateType == 2, result.getData().versionCode);
                            getUpdateInfo(result.getData().obtainUrl, result.getData().describe, result.getData().updateType == 2, result.getData().versionCode);
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getUpdateInfo(String url, String describe, boolean forcedUpgrade, String versionCode) {
        getAgreeInfo(url, describe, forcedUpgrade, versionCode);
    }


    /**
     * 获取更新内容
     */
    @SuppressLint("CheckResult")
    private void getAgreeInfo(String url, String describe, boolean forcedUpgrade, String versionCode) {
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermNew("1013")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    /*if (infoBean != null) {
                        tvAgreeInfo.setText(Html.fromHtml(infoBean.content));
                    }*/
                    updateAPK(url, infoBean.content, forcedUpgrade, versionCode);
                }, throwable -> {
                    updateAPK(url, "", forcedUpgrade, versionCode);
                });
    }

    private void saveKeyStoreData() {

        // 获取 AndroidKeyStore 实例
        KeyStore keyStore = null;
        try {
            keyStore = KeyStore.getInstance("AndroidKeyStore");
            // 加载密钥库
            keyStore.load(null);  // 在此我们不需要提供输入流和密码

            // 创建一个 KeyGenerator，用于生成对称密钥
            KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                keyGenerator.init(
                        new KeyGenParameterSpec.Builder("KeyStoreAlias", KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                                .build()
                );
            }
            // 生成密钥
            SecretKey secretKey = keyGenerator.generateKey();

            // 创建 Cipher 实例
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            // 初始化 Cipher
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            // 进行加密
            byte[] encryptedData = cipher.doFinal("Hello World123".getBytes(StandardCharsets.UTF_8));
            String str = new String(encryptedData, "UTF-8"); // 指定字符编码为UTF-8

            Log.d("=====加密==", str + "");
            // 查看密钥是否存在
            if (keyStore.containsAlias("KeyStoreAlias")) {
                // 密钥存在
                System.out.println("====Key exists");

            } else {
                // 密钥不存在
                System.out.println("===Key does not exist");
            }
            // 初始化 Cipher 进行解密
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, cipher.getIV()));
            // 解密数据
            byte[] decryptedData = cipher.doFinal(encryptedData);
            String str2 = new String(decryptedData, "UTF-8"); // 指定字符编码为UTF-8

            Log.d("=====解密==", str2 + "");


        } catch (KeyStoreException e) {
            throw new RuntimeException(e);
        } catch (CertificateException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (NoSuchProviderException e) {
            throw new RuntimeException(e);
        } catch (InvalidAlgorithmParameterException e) {
            throw new RuntimeException(e);
        } catch (NoSuchPaddingException e) {
            throw new RuntimeException(e);
        } catch (IllegalBlockSizeException e) {
            throw new RuntimeException(e);
        } catch (BadPaddingException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        }

    }

    private void updateAPK(String url, String describe, boolean forcedUpgrade, String versionCode) {
        //forcedUpgrade = true;//测试用，让它强制更新
        final int netVersion = StringUtil.parseInt(versionCode.replace(".", ""));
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
        mAddressViewModel.initAddress(2, this, LocationManager.getInstance().locationAndGpsEnable());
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

    /**
     * 开启定位是否显示
     */
    private void setRlNewLocationVisible() {
        long manualCloseLocationDate = PreferenceUtil.getLong(getContext(), MANUAL_CLOSE_LOCATION_KEY, 0);
        if (DateUtil.isToday(manualCloseLocationDate)) {
            rl_new_location.setVisibility(View.GONE);
            return;
        }
        rl_new_location.setVisibility((locationEnable() && isGpsOPen(getContext())) ? View.GONE : View.VISIBLE);

    }


    @Override
    public void onDestroy() {
        super.onDestroy();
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
        String positioner = ShareInfo.getInstance().getPositioner();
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
                    if (null == picture || TextUtils.isEmpty(picture.getImg()) ||
                            !picture.getImg().startsWith("http")) {
                        return;
                    }

                    final String imageUrl = picture.getImg();
                    LinkBean linkBean = picture.getLink();

                    HomeAdPopup homeAdPopup = new HomeAdPopup(getContext(), materialContent.getButtonPosition());
                    homeAdPopup.setPopupFadeEnable(true);
                    homeAdPopup.setBackgroundColor(Color.parseColor("#af000000"));
                    homeAdPopup.setImg(imageUrl, v -> {
                        if (v.getId() == R.id.iv_image) {
                            LinkDataUtil.setLinkClick(((BaseFragment) getParentFragment()), linkBean);
                            if (homeAdPopup != null) {
                                homeAdPopup.dismiss();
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

    /**
     * 获取首页组件
     */
    @SuppressLint("CheckResult")
    private void getWidgetsInfo(boolean loading, String type, String id) {
        String cityCode = ShareInfo.getInstance().getCityCode();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
            //TODO 加载兜底图
            hideLoading();
            if (mCmsHomeAdapter != null) {
                mCmsHomeAdapter.setEmptyView(getEmptyView());
                mCmsHomeAdapter.setNewData(null);
            }
            return;
        }
        mRefreshLy.setEnableLoadMore(true);
        showLoadingDialog(getContext());
        RetrofitClient.getInstance().getNewApiService()
                .getPageWidget("zh_CN", type, cityCode, areaCode, latLng.latitude, latLng.longitude, positioner, id, null, null)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    mRefreshLy.finishRefresh();
                    if (!isHomeModel) {
                        ((TextView) getView().findViewById(R.id.tv_not_home_title)).setText(ReleasePageBeans.getDisplayTitle());
                    } else {

                    }
                    //背景颜色
                    String bgImg = ReleasePageBeans.getBgImg();
                    if (bgImg == null || bgImg.isEmpty()) {
                        bgHomeTop.setImageResource(R.color.color_transparent);
                    } else {
                        mSearchBarLy_style_A.setBackgroundColor(getResources().getColor(R.color.color_transparent));
                        Glide.with(getContext()).load(bgImg).into(bgHomeTop);
                    }
                    setTopViewStyle(false);
                    String bgColor = ReleasePageBeans.getBgColor();
                    if (!StringUtil.isEmpty(bgColor)) {
                        rl_home_bg.setBackgroundColor(Color.parseColor(bgColor));
                        ((HomeRefreshHeader) mRefreshLy.getRefreshHeader()).setBgColor(bgColor);
                        mRefreshLy.setBackgroundColor(Color.parseColor(bgColor));
                    }else {
                        rl_home_bg.setBackgroundColor(getResources().getColor(R.color.color_transparent));
                    }
                    //分析CMS组件数据
                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    if (multiItems == null || multiItems.size() == 0) {
                        mCmsHomeAdapter.setEmptyView(getEmptyView());
                        mCmsHomeAdapter.setNewData(null);
                    } else {
                        mCmsHomeAdapter.setNewData(multiItems);
                    }
                    //重置页签吸顶相关参数，便于重新计算
                    cleanTopTabsValues();
                    dismissHomeDialog();
                    mCmsHomeAdapter.loadMoreEnd();
                }, throwable -> {
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    dismissHomeDialog();
                    mRefreshLy.finishRefresh();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void cleanTopTabsValues() throws InterruptedException {
        tabsIndex = -1;//页签（需要吸顶的item，position）
        tabsTopHeight = 0;//页签顶部item总高度
        int itemDecorationCount = mContainerRV.getItemDecorationCount();
        for (int i = 0; i < itemDecorationCount; i++) {
            mContainerRV.removeItemDecorationAt(i);
        }
        positionList.clear();
        defaultTab = 0;
        adimationShow();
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
            //记录最后一个组件的id
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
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
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY, module);
                    multiItems.add(platformPageMultiItem);
                } else if ("img-map".equals(widgets_type)) {//热区图组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_HEAT_MAP, module));
                } else if ("showcase".equals(widgets_type)) {//橱窗组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DISPLAY_WINDOW, module));
                } else if ("goods-recommend".equals(widgets_type)) {//商品推荐组件
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.GOODS_TWO_CLOWN, module);
                    if (id == module.getId()) {
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.GOODS_TWO_CLOWN;
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("coupon".equals(widgets_type)) {//优惠券组件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
                }
            }
            if (lastCmsTypeNum == CmsHomeAdapter.GOODS_TWO_CLOWN || lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS) {
                mRefreshLy.setEnableLoadMore(true);
            } else {
                //当不是这些分页在最后一页，显示没有更多了。。
                mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
                mRefreshLy.setEnableLoadMore(false);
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
                //ImmersionBar.with(this).titleBar(R.id.titleBar).init();
            }

            if (backgroundBean != null && !hasBackgroundImg) {
                //这个颜色值设置全局onSupportVisible里用
                String color = backgroundBean.getColor();
                if (!StringUtil.isEmpty(color)) {
                    statusBarColor = color;
                    setStatusBarColor();
                } else {
                    StatusTopBar(true);
                }

            }
            if (!StringUtil.isEmpty(searchIcon)) {
                //Glide.with(getContext()).load(urlSwitch(searchIcon)).into(tv_search_icon_style_A);
            }
            /*if (!StringUtil.isEmpty(scanIcon)) {
                Glide.with(getContext()).load(urlSwitch(scanIcon)).into(iv_scan_style_A);
            }*/
            if (!StringUtil.isEmpty(locationIcon)) {
                Glide.with(getContext()).load(urlSwitch(locationIcon)).into(iv_location_icon_style_A);
            }
            if (!StringUtil.isEmpty(downIcon)) {
                Glide.with(getContext()).load(urlSwitch(downIcon)).into(iv_down_icon_style_A);
            }
            if (rightIconList != null && rightIconList.size() > 0) {
                Glide.with(getContext()).load(urlSwitch(rightIconList.get(0).getImg())).into(iv_message_style_A);
            }
            if (!StringUtil.isEmpty(searchTxt)) {
                search_tips_style_A.setText(searchTxt);
            }
            //iv_scan_style_A.setVisibility(View.GONE);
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
        /*if (mContainerRV != null) {
            //nested_scrollview.fullScroll(View.FOCUS_UP);
            mContainerRV.smoothScrollToPosition(0);
        }*/
        if (search_sv_view != null) {
            search_sv_view.smoothScrollTo(0, 0);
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

    /**
     * 滚动到特定item
     */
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
                //float alpha = Math.max(0f, Math.min(1f, (float) totalDy / bannerHeight));
                Timber.d("Dy: %d - ScrollY：%d", dy, totalDy);
                // TabBar 回到顶部
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_HOLDER)
                        .setHolderStatus(totalDy > screenHeight));
            }
        };
    }

    public void showTab() {
        List<TabsBean> tabs = tabTVB.getTabs();
        if (mAllCateS.isEmpty()) {
//            Log.e("plaframHome", "position--tabCate--" + mAllCateS.toString());
            //默认选中的tab项
            int defaultTabItem = defaultTab == 0 ? tabTVB.getDefaultTab() : defaultTab;
            for (int i = 0; i < tabs.size(); i++) {
                ThreeColumnsTitle threeColumnsTitle = new ThreeColumnsTitle(tabs.get(i).getTitle(), tabs.get(i).getSubtitle(), i == defaultTabItem);
                threeColumnsTitle.setPic(tabs.get(i).getPic());
                mAllCateS.add(threeColumnsTitle);
            }
        }
        Log.e("plaframHome", "position--defaultTab--" + defaultTab);
        mTabAdapter = new TabAdapterStyle2(mAllCateS);
        if (rv_category_filter.getItemDecorationCount() == 0) {
            rv_category_filter.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                    .colorResId(R.color.color_transparent)
                    .sizeResId(R.dimen.dp_3)
                    .build());
        }
        String tabBackColor = tabTVB.getBackgroundColor();
        if (!StringUtil.isEmpty(tabBackColor)) {
            layoutCategoryFilter.setBackgroundColor(Color.parseColor(tabBackColor));
        }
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

                RequestBuilder<Drawable> requestBuilder = Glide.with(mContext).load(cate.getPic());
                if (cate.getWidth() > 0) {
                    ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                    params.width = cate.getWidth() ;

                } else {
                    requestBuilder.listener(new RequestListener<>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            int width = resource.getIntrinsicWidth();
                            int height = resource.getIntrinsicHeight();
                            float aspectRatio = (float) width / height;
                            ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                            int imageViewHeight = params.height;
                            cate.setWidth((int) (imageViewHeight * aspectRatio));
//                            tabs.get(i).setWidth(cate.getWidth());
                            params.width = cate.getWidth() ;
                            return false;
                        }
                    });
                }

                requestBuilder.into(tabIcon);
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
//                ly_cate.setBackgroundColor(getResources().getColor(R.color.white));
                ly_cate.setGravity(Gravity.CENTER_VERTICAL);
                ImageView ivSelectFire = helper.getView(R.id.iv_select_fire);
                if (cate.getCheck()) {
                    LogUtils.d(TAG, cate.getTitle() + " is checked");
                    tvTitle.setTextSize(16);
                    tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    ivSelectFire.setVisibility(View.VISIBLE);
                    if (tabIcon.getVisibility()==View.VISIBLE){
                        animation(tabIcon);
                    }                    //helper.setGone(R.id.view_select_indicates, true);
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
                    //helper.setGone(R.id.view_select_indicates, false);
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

        private void animation(View view){
            ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1.1f);
            ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1.1f);
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(scaleUpX, scaleUpY);
            animatorSet.setDuration(300);
            animatorSet.start();
        }
    }

    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        if (mAllCateS != null && !mAllCateS.isEmpty()) {
            for (int i = 0; i < mAllCateS.size(); i++) {
                final ThreeColumnsTitle cateInfo = mAllCateS.get(i);
                String title = cateInfo.getTitle();
                cateInfo.setCheck(cate.getTitle().equals(title));
                if (cate.getTitle().equals(title)) {
                    smoothScrollToPos(i);
                }
            }
            mTabAdapter.notifyDataSetChanged();
        }
    }

    private void smoothScrollToPos(int pos) {
        if (pos != RecyclerView.NO_POSITION) {
            CenterSmoothScroller scroller = new CenterSmoothScroller(rv_category_filter.getContext());
            scroller.setTargetPosition(pos);
            RecyclerView.LayoutManager layoutManager = rv_category_filter.getLayoutManager();
            if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
                layoutManager.startSmoothScroll(scroller);
            }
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
    public void onLogoutSuccess(UserEvent userEvent) {
//        if (locationEnable() && isGpsOPen(getContext())) {
//            getWidgetsInfo(true);
//        }
        if (userEvent.getType() == UserEvent.TYPE_LOGIN) {//登录
            mAddressViewModel.getAddressList(this);
            //登录成功，不刷新地址，但是要刷新CMS组件
            getWidgetsInfo(true, type, id);
            getUnreadMsg();
        } else if (userEvent.getType() == UserEvent.TYPE_LOGOUT) {//登出
            //登出直接隐藏未读消息，减少接口请求
            badgeValueTextView.setVisibility(View.GONE);
            //退出登录,清除当前配送地址,
            ShareInfo.getInstance().reset();
            if (mAddressViewModel != null) {
                mAddressViewModel.initAddress(3, this, LocationManager.getInstance().locationAndGpsEnable());
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserInfoSaved(UserInfoSavedEvent event) {
        if (isHomeModel) {
            mPushViewModel.bindUser(this);
        }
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
            if (mAllCateS != null && !mAllCateS.isEmpty()) {
                refreshThreeColumns(mAllCateS.get(event.getPos()));
            }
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
                    tvDeliveryTime.setText("");
                    int type = GetDeliveryTimeBean.getDeliveryType();//1: 极速达 2: 半日达 3: 全城配 4: 全球购
                    String day = GetDeliveryTimeBean.getDeliveryday();//0：当天 1：明天 2：后天
                    String deliveryTime = GetDeliveryTimeBean.getDeliveryStartTime();
                    String time = "";
                    String data = "";
                    if (!TextUtils.isEmpty(deliveryTime)) {
                        time = deliveryTime;
                    }
                    switch (type) {
                        case 1:
                        case 2:
                            if (!TextUtils.isEmpty(day)) {
                                if ("0".equals(day)) {
                                } else if ("1".equals(day)) {
                                    data = "明天";
                                } else if ("2".equals(day)) {
                                    data = "后天";
                                } else {
                                    data = DateUtil.getAfterTime(Integer.valueOf(day), "MM月dd日");
                                }
                            }
                            if (!TextUtils.isEmpty(time) || !TextUtils.isEmpty(data)) {
                                tvDeliveryTime.setText("最快" + data + time + "送达");
                            }
                            break;
                        case 3:
                            if (!TextUtils.isEmpty(day)) {
                                if ("0".equals(day)) {
                                } else if ("1".equals(day)) {
                                    data = "明天";
                                } else if ("2".equals(day)) {
                                    data = "后天";
                                } else {
                                    data = DateUtil.getAfterTime(Integer.valueOf(day), "MM月dd日");
                                }
                            }
                            if (!TextUtils.isEmpty(data)) {
                                tvDeliveryTime.setText("最快" + data + "送达");
                            }
                            break;
                        case 4:
                            tvDeliveryTime.setText("24小时内发货");
                            break;
                    }
                    if (tvDeliveryTime.getText().toString().length() > 0) {
                        tvDeliveryTime.setVisibility(View.VISIBLE);
                    } else {
                        tvDeliveryTime.setVisibility(View.GONE);
                    }
                }, throwable -> {
                });
    }

    /**
     * 是否是空数据的顶部样式
     *
     * @param isEmpty
     */
    private void setTopViewStyle(boolean isEmpty) {
        if (!isHomeModel) return;
        if (isEmpty) {
            ly_search_style_A.setVisibility(View.GONE);
            clPlatformHomeTop.setVisibility(View.GONE);
            mSearchBarLy_style_A.setBackgroundColor(Color.parseColor("#ffffff"));
            city_name_style_A.setTextColor(Color.parseColor("#000000"));
            iv_location_icon_style_A.setColorFilter(Color.parseColor("#000000"), PorterDuff.Mode.SRC_IN);
            iv_message_style_A.setColorFilter(Color.parseColor("#000000"), PorterDuff.Mode.SRC_IN);
            setTittle(true);
        } else {
            setStatusBarColor();
            ly_search_style_A.setVisibility(View.VISIBLE);
            mSearchBarLy_style_A.setBackgroundColor(getResources().getColor(R.color.transparent));
            city_name_style_A.setTextColor(Color.parseColor("#ffffff"));
            iv_location_icon_style_A.setColorFilter(Color.parseColor("#ffffff"), PorterDuff.Mode.SRC_IN);
            iv_message_style_A.setColorFilter(Color.parseColor("#ffffff"), PorterDuff.Mode.SRC_IN);
        }
    }

    /**
     * 兜底图
     */
    private YJGEmptyView getEmptyView() {
        mRefreshLy.setEnableLoadMore(false);
        layoutCategoryFilter.setVisibility(View.GONE);
        setTopViewStyle(true);
        if (emptyView == null) {
            emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_HOME_NO_STORE);
            emptyView.setEmptyActionListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                }
            });
        }
        return emptyView;
    }

    /*----------------------无用方法（暂时）--------------------------*/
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
        options.put("companyId", "3000");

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

    /**
     * 接口请求 - 首页悬浮活动按钮弹窗查询数据
     */
    @SuppressLint("CheckResult")
    private void PromotionPackageInfoForLogin() {
        if (closeApi) {
            return;
        }

        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "3000");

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
    private void getUnreadMsg() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUnreadMsg()
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(unreadMsgBaseReq -> {
                    if (unreadMsgBaseReq.isSuccess() && unreadMsgBaseReq.getData() != null) {
                        final int count = unreadMsgBaseReq.getData().unReadMsgCount;
                        if (count > 0) {
                            badgeValueTextView.setVisibility(View.VISIBLE);
                            badgeValueTextView.setText(String.valueOf(count), TextView.BufferType.NORMAL);
                            return;
                        }
                    }

                    badgeValueTextView.setVisibility(View.GONE);
                }, throwable -> {
                });
    }
}
