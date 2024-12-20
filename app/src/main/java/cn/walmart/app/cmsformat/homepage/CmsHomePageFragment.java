package cn.walmart.app.cmsformat.homepage;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.base.network.transform.ResultTransformFunction;
import cn.walmart.app.bean.ShareInfoBean;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.globalshop.GlobalShopFragment;
import cn.walmart.app.group.bean.GroupGoodsListBean;
import cn.walmart.app.group.bean.ShareRequestItem;
import cn.walmart.app.group.fragment.GroupHomeFragment;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.login.onekey.utils.DensityUtils;
import cn.walmart.app.messagecenter.activity.CustomerServiceActivity;
import cn.walmart.app.messagecenter.fragment.MessageCenterFragment;
import cn.walmart.app.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopBaseFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.platform.goods.event.RefreshCartInfo;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.BackTopBean;
import cn.walmart.app.platform.home.bean.BackgroundBean;
import cn.walmart.app.platform.home.bean.BtnShowBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.search.fragment.PlatformSearchFragment;
import cn.walmart.app.popup.MallListPopup;
import cn.walmart.app.popup.PermissionExplainPopup;
import cn.walmart.app.popup.ShareNavPopup;
import cn.walmart.app.qrcode.fragment.QRCodeScanFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.GetBitmapUtil;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.ShareWXHelper;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadColorMoreView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.refresh.HomeRefreshHeader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

import static com.google.android.material.appbar.AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_CHOICE;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_CONSULTATION_DETAILS;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_DRUG;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_FOOD;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_GLOBAL;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_MALL;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_MARKETING;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_SHOP_MARKETING;
import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_SUPERMARKETS;

/**
 * 各业态cms首页
 */
public class CmsHomePageFragment extends HomeShopBaseFragment implements LocationManager.LocationHandler {

    public static final String EXTRA_PAGE_ID = "pageId";
    public static final String EXTRA_STORE_ID = "storeId";
    String pageId;
    public static final String EXTRA_HIDE_BACK = "hideBack";
    boolean hideBack;
    public static final String EXTRA_SHOW_YUN = "showYun";
    private boolean showYun;

    //状态栏颜色
    String statusBarColor;
    //营销页状态栏颜色
    String statusBarColorMarketing;
    //状态栏背景图
    String backgroundImg;

    //页面类型
    int pageType;

    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    //记录挂件id,tab锚点时跳转
    List<Long> itemIds = new ArrayList<>();
    private int cmsType;

    //置顶图片
    String backTopIcon;

    //手动切换商圈时，不必再计算距离最近的商圈
    boolean switchingMall;
    boolean goneLoadEnd;//是否隐藏最下面加载更多

    //搜索提示文字
    String searchTxt;


    public static SupportFragment newInstance(String pageId) {
        CmsHomePageFragment fragment = new CmsHomePageFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String pageId , boolean hideBackIcon , boolean showYun) {
        CmsHomePageFragment fragment = new CmsHomePageFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        bundle.putBoolean(EXTRA_SHOW_YUN, showYun);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String pageId, String storeId) {
        CmsHomePageFragment fragment = new CmsHomePageFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        bundle.putString(EXTRA_STORE_ID, storeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String pageId, boolean hideBackIcon) {
        CmsHomePageFragment fragment = new CmsHomePageFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PAGE_ID, pageId);
        bundle.putBoolean(EXTRA_HIDE_BACK, hideBackIcon);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.ly_search_bar)
    View mSearchBarLy;

    @BindView(R.id.tv_message_badge)
    BadgeValueTextView mMessageBadgeTV;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.dao_jia_title)
    TextView dao_jia_title;

    @BindView(R.id.tv_location)
    TextView tv_location;

    @BindView(R.id.other_title)
    TextView other_title;

    @BindView(R.id.iv_cart)
    ImageView iv_cart;

    @BindView(R.id.iv_share)
    ImageView iv_share;

    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindView(R.id.iv_message)
    ImageView iv_message;

    @BindView(R.id.ly_shop_title)
    LinearLayout ly_shop_title;

    @BindView(R.id.marketing_back)
    ImageView marketing_back;

    @BindView(R.id.ly_near_cate)
    LinearLayout ly_near_cate;

    @BindView(R.id.tv_fenlei)
    TextView tv_fenlei;

    @BindView(R.id.tv_merge)
    TextView tv_merge;

    @BindView(R.id.tv_filter)
    TextView tv_filter;

    @BindView(R.id.tv_distance)
    TextView tv_distance;

    @BindView(R.id.appBar)
    AppBarLayout appBar;

    @BindView(R.id.collapsingToolbar)
    CollapsingToolbarLayout collapsingToolbar;

    //ShopWidgetsCartView shop_widgets_card;
    RelativeLayout rl_mini_cart;

    QuickPopup mFullScreenPlayerPopup;

    CmsHomeAdapter mCmsHomeAdapter;

    LinearLayoutManager linearLayoutManager;

    MallListPopup mMallListPopup;

    private String sharePosters;//海报图
    private String shareImg;//卡片图
    private String displayTitle;
    //private String mShopId;

    @OnClick({R.id.iv_back, R.id.ly_search, R.id.ly_message, R.id.tv_location, R.id.marketing_back,
            R.id.other_title, R.id.iv_cart, R.id.iv_return_top, R.id.iv_scan, R.id.ll_merge
            , R.id.lv_fenlei, R.id.ly_distance, R.id.ll_filter, R.id.iv_share, R.id.iv_share_icon_B, R.id.ll_share_icon,
            R.id.iv_back_B, R.id.ly_search_B, R.id.ly_message_B, R.id.ll_customer_service, R.id.ll_customer_service_B})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
            case R.id.marketing_back:
            case R.id.iv_back_B:
                ((SupportFragment) getParentFragment()).pop();
                break;
            case R.id.ly_search:
            case R.id.ly_search_B:
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("supermarketHome", cmsType, searchTxt, true));
                break;
            case R.id.ly_message:
            case R.id.ly_message_B:
                startMessageIfLogin();
                break;
            case R.id.iv_scan:
                ((SupportFragment) getParentFragment()).start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_UNKNOWN).setBaseFragment(this));
                break;
            case R.id.tv_location:
                ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                break;
            case R.id.other_title:
                if (pageType == TYPE_MALL) {
                    showMallListPopup();
                }
                break;
            case R.id.iv_cart:
                // 购物车
                ((SupportFragment) getParentFragment()).start(CartFragment.newInstance(true));
                break;
            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop();
                break;
            case R.id.ll_merge:
                mCmsHomeAdapter.checkNSMerge(tv_merge);
                break;
            case R.id.lv_fenlei:
                mCmsHomeAdapter.checkNSFenLei(tv_fenlei);
                break;
            case R.id.ly_distance:
                changeSortUI(false);
                mCmsHomeAdapter.checkNSDistance();
                break;
            case R.id.ll_filter:
                mCmsHomeAdapter.checkNSFilter(tv_filter);
                break;
            case R.id.iv_share:
                //if(!StringUtil.isEmpty(sharePosters)){
                    AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                        if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                            getShareInfo();
                        } else {
                            getPromotionPosterShare();
                        }
                    });
                //}
                break;
            case R.id.iv_share_icon_B:
            case R.id.ll_share_icon:
                /*if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                    getShareInfoPageId();
                } else {
                    setSharedImageURLPageId();
                }*/
                setSharedImageURLPageId();
                break;
            case R.id.ll_customer_service:
            case R.id.ll_customer_service_B:
                startActivity(CustomerServiceActivity.newInstance(getActivity()));
                break;
        }
    }

    private void showMallListPopup() {
        if (mMallListPopup == null) {
            mMallListPopup = new MallListPopup(getContext(), this);
            mMallListPopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                @Override
                public void onDismiss() {
                }
            });
            mMallListPopup.setOnChangedMallListener(mallVO -> {
                //点击去逛逛选择页面后，根据pageId刷新页面
                statusBarColor = "";
                switchingMall = true;
                pageId = mallVO.getPageId() + "";
                getWidgetsInfo(false);
            });
        }
        int statusBarHeight = SizeUtil.getStatusBarHeight(getContext());
        mMallListPopup.showPopupWindow(0, statusBarHeight);
    }


    @Override
    protected int getLayoutId() {
        return R.layout.cms_home_page_new;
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
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        if (!StringUtil.isEmpty(statusBarColor)) {
            ImmersionBar.with(this).titleBar(R.id.ly_nav).autoDarkModeEnable(true).statusBarColor(statusBarColor).init();
            /*final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
            helper.getView(R.id.ly_nav).setBackgroundColor(Color.parseColor(statusBarColor));
            ImmersionBar.with(this).titleBar(R.id.ly_nav).init();*/
        }
        if (!StringUtil.isEmpty(statusBarColorMarketing)) {
            ImmersionBar.with(this).titleBar(R.id.ly_title_marketing).autoDarkModeEnable(true).statusBarColor(statusBarColorMarketing).init();
        }
        if (!StringUtil.isEmpty(backgroundImg)) {
            ImmersionBar.with(this).titleBar(R.id.ly_nav).init();
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //EventBus.getDefault().register(this);
        if (StringUtil.isEmpty(pageId)) {
            pageId = getArguments().getString(EXTRA_PAGE_ID);
        }
        if (StringUtil.isEmpty(mShopId)) {
            mShopId = getArguments().getString(EXTRA_STORE_ID);
            if (!StringUtil.isEmpty(mShopId)) {
                queryStorePromotionTags();
                getShopInfo();
            }
        }
        showYun = getArguments().getBoolean(EXTRA_SHOW_YUN);
        hideBack = getArguments().getBoolean(EXTRA_HIDE_BACK, false);
        if (hideBack) marketing_back.setVisibility(View.GONE);

        linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mContainerRV.setItemViewCacheSize(20);

        //mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment());
        mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment(), this);
        mCmsHomeAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        /*mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
        mCmsHomeAdapter.setOnLoadMoreListener(() -> {
        });// 站位使用，源码层面判断是否存在监听来返回 loadviewcount*/
        mCmsHomeAdapter.setEnableLoadMore(true);
        mCmsHomeAdapter.setHeaderFooterEmpty(false, false);

        mContainerRV.setAdapter(mCmsHomeAdapter);

        mRefreshLy.setOnMultiPurposeListener(getRefreshListener());
        LocationManager.getInstance().addLocationHandler(this);
        getDistributionAddress();
        getWidgetsInfo(true);

        /*shop_widgets_card = findViewById(R.id.shop_widgets_card);
        shop_widgets_card.setFragment(this);*/
        rl_mini_cart = findViewById(R.id.rl_mini_cart);

    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    private void getDistributionAddress() {
        Map<String, Object> options = new HashMap<>();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getDistributionAddress(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    List<AddressListItem> addressList = result.getData();
                    if (addressList != null && !addressList.isEmpty()) {
                        AddressListItem addressItem = addressList.get(0);
                        String detail = "";
                        if (addressItem.getDetailAddress() != null) {
                            String[] arrs = addressItem.getDetailAddress().split(" ");
                            if (arrs.length >= 3) {
                                detail = arrs[1] + arrs[2];
                            } else if (arrs.length == 2) {
                                detail = arrs[0] + arrs[1];
                            } else if (arrs.length == 1) {
                                detail = arrs[0];
                            }
                        }
                        //附近有收货地址，需要改变位置
                        ShareInfo info = ShareInfo.getInstance();
                        LocationAddressInfo addressInfo = new LocationAddressInfo(false);
                        addressInfo.address = detail;
                        addressInfo.latLng = new LatLng(addressItem.getLatitude(), addressItem.getLongitude());
                        addressInfo.error = LocationManager.ERROR_NOT;
                        addressInfo.areaCode = addressItem.getRegionCode();
                        info.setLocationAddressInfo(addressInfo);
                    }

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });

    }

    @SuppressLint("CheckResult")
    private void getWidgetsInfo(boolean loading) {
        if (StringUtil.isEmpty(pageId)) return;
        if (loading) {
            DialogUtil.showYJGLoadingDialog(_mActivity);
        }

        RetrofitClient.getInstance().getNewApiService()
                .getTypeReleasePage("2", "zh_CN", "0", "3", pageId, "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (mRefreshLy != null) {
                        mRefreshLy.finishRefresh();
                    }
                    //置顶图片
                    String backTopIconJson = ReleasePageBeans.getBackTopJson();
                    //营销页为null
                    if (!StringUtil.isEmpty(backTopIconJson)) {
                        BackTopBean backTopBean = JsonHelper.parseJson2Obj(backTopIconJson, BackTopBean.class);
                        if (backTopBean != null) {
                            backTopIcon = backTopBean.getIcon();
                            final Fragment fragment = getParentFragment();
                            if (fragment instanceof CmsFormatFragment) {
                                ((CmsFormatFragment) fragment).setBackTopIcon(backTopIcon);
                            }
                        }
                    }

                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_STORE));
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd(goneLoadEnd);
                    mSearchBarLy.setVisibility(View.VISIBLE);
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (mRefreshLy != null) {
                        mRefreshLy.finishRefresh();
                    }
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder("");
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    //视频挂件所需权限
    public String[] readPhoneStatePermissions() {
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }

    public boolean readPhoneStateEnable() {
        return EasyPermissions.hasPermissions(getContext(), readPhoneStatePermissions());
    }

    PermissionExplainPopup permissionExplainPopup;
    private void choiceReadPhoneState() {
        permissionExplainPopup = new PermissionExplainPopup(getContext());
        permissionExplainPopup.setContent("手机信息权限使用说明：\n用于获取网络状态,加载H5信息").showPopupWindow();
        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                .with(getView(), "权限被拒绝，请授权后使用")
                .withOpenSettingsButton(R.string.str_opening)
                .build();

        Dexter.withActivity(getActivity())
                .withPermission(Manifest.permission.READ_PHONE_STATE)
                .withListener(new CompositePermissionListener(new BasePermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        super.onPermissionGranted(response);
                        if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                            permissionExplainPopup.dismiss();
                        }
                    }
                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {
                        super.onPermissionDenied(response);
                        if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                            permissionExplainPopup.dismiss();
                        }
                    }
                }, snackbarOnDeniedPermissionListener))
                .check();
    }

    String pageBgColor;
    /**
     * 数据结构转换，非常重要，全部数据模型，并在 adapter 中区分对应数据
     *
     * @return
     */
    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        String bgColor = releasePageBean.getBgColor();
        pageBgColor = bgColor;
        sharePosters = releasePageBean.getSharePosters();
        shareImg = releasePageBean.getShareImg();
        displayTitle = releasePageBean.getDisplayTitle();
        pageType = releasePageBean.getCmsType();
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();
        itemIds.clear();

        if (releasePageBean != null && releasePageBean.getModuleList().size() != 0) {
            lastCmsType = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getTemplateCode();
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
            cmsType = releasePageBean.getCmsType();
            for (ReleasePageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                if (!StringUtil.isEmpty(bgColor)) {
                    module.setPageBgColor(bgColor);
                }
                itemIds.add(module.getId());
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==3" + widgets_type);
                if ("slider".equals(widgets_type)) { // banner
                    if (module.getTemplateVariable().getPictureList() != null
                            && module.getTemplateVariable().getPictureList().size() != 0
                            && !"".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())) {
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BANNER, module));
                    }

                } else if ("channel".equals(widgets_type)) {// 功能导航
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_FUNC_BANNER, module));
                } else if ("bulletin".equals(widgets_type)) {// 跑马灯消息
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BULLETIN, module));
                } else if ("title".equals(widgets_type)) {// 标题挂件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TITLE, module));
                } else if ("video".equals(widgets_type)) {// 视频挂件
                    if(readPhoneStateEnable()){
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_VIDEO, module));
                    } else {
                        choiceReadPhoneState();
                    }
                } else if ("h5-multipic".equals(widgets_type)) {// 单列多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_MULTI_PIC, module));
                } else if ("cube".equals(widgets_type)) {// 魔方
                    final int type = module.getTemplateVariable().getLayout();
                    Log.v("acc22", "type==" + type);
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_CDATA_0 + type, module));
                } else if ("slide-show".equals(widgets_type)) {//单行多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_SLIDE_SHOW, module));
                } else if ("img-map".equals(widgets_type)) {//热图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_HEAT_MAP, module));
                } else if ("goods-r1c3".equals(widgets_type)) {//一行三列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods-r1c3".equals(lastCmsType) && */id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C3;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("tabs".equals(widgets_type)) {//页签
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TABS, module, releasePageBean.getCmsType());
                    if (/*"tabs".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_TABS;
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1cn".equals(widgets_type)) {//单行滚动店铺
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_SHOP, module));
                } else if ("shop-r1c2".equals(widgets_type)) {//矩形店铺
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"shop-r1c2".equals(lastCmsType)*/id == module.getId()) {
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
                    if (/*"shop-r1c1s".equals(lastCmsType)*/id == module.getId()) {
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
                    if (/*"goods-r1c1b".equals(lastCmsType)*/id == module.getId()) {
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
                    if (/*"goods-r1c1s".equals(lastCmsType)*/id == module.getId()) {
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
                    if (/*"goods-r1c1b".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("goods".equals(widgets_type)) {//一行两列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods".equals(lastCmsType) && */id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C2;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("seckill".equals(widgets_type)) {//秒杀
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SEC_KILL, module));
                } else if ("header".equals(widgets_type)) {//导航搜索
                    setStatusBarStyle(releasePageBean.getCmsType(), releasePageBean.getCmsTitle(), releasePageBean.getDisplayTitle(), module.getTemplateVariable(), module.getTemplateVariable().getStyle());
                } else if ("shop-single-carousel".equals(widgets_type)) {//店铺轮播
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SHOP_BANNER, module));
                } else if ("spacing".equals(widgets_type)) {//辅助空白
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.BLANK_SPACE, module));
                } else if ("shop-recommend".equals(widgets_type)) {//附近商店
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.NEAR_SHOPS, module, releasePageBean.getCmsType());
                    if ("shop-recommend".equals(lastCmsType)) {
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.NEAR_SHOPS;
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("rich-text".equals(widgets_type)) {//富文本
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
                } /*else {
                    //默认
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DEFAULT_TYPE, module));
                }*/
            }

            if (lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C3 || lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS
                    || lastCmsTypeNum == CmsHomeAdapter.RECTANGLE_SHOP || lastCmsTypeNum == CmsHomeAdapter.SHOP_LIST
                    || lastCmsTypeNum == CmsHomeAdapter.SINGLE_LARGE || lastCmsTypeNum == CmsHomeAdapter.SINGLE_SMALL
                    || lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C2 || lastCmsTypeNum == CmsHomeAdapter.NEAR_SHOPS
                    || lastCmsTypeNum == CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING) {
                goneLoadEnd = true;
            } else {
                //当不是这些分页在最后一页，显示没有更多了。。
                if(!StringUtil.isEmpty(pageBgColor)) {
                    int colorResId = Color.parseColor(pageBgColor); // 调用Color类的parseColor()函数进行转换
                    mCmsHomeAdapter.setLoadMoreView(new YJGLoadColorMoreView(colorResId));
                } else {
                    mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
                }
                mCmsHomeAdapter.setOnLoadMoreListener(() -> {
                });
                goneLoadEnd = false;
            }

            //单独判断营销页和咨询详情页，他们没有导航栏，没有"header"（再加一个店铺营销页）
            if (releasePageBean.getCmsType() == TYPE_MARKETING || releasePageBean.getCmsType() == TYPE_CONSULTATION_DETAILS || releasePageBean.getCmsType() == TYPE_SHOP_MARKETING) {
                setMarketingStyle(releasePageBean.getDisplayTitle());
            }

            if (releasePageBean.getCmsType() == TYPE_CONSULTATION_DETAILS){
                mContainerRV.setPadding(24,0,24,0);
                mContainerRV.setBackgroundColor(Color.WHITE);
            }

            //营销页显示购物车
            if (releasePageBean.getCmsType() == TYPE_MARKETING) {
                mRefreshLy.setEnableRefresh(false);
                iv_cart.setVisibility(hideBack ? View.GONE : View.VISIBLE);
                if(!StringUtil.isEmpty(sharePosters) && !StringUtil.isEmpty(shareImg)){
                    iv_share.setVisibility(View.VISIBLE);
                }
                getCartCount();
            }

            //店铺营销页显示迷你购物车
            if (releasePageBean.getCmsType() == TYPE_SHOP_MARKETING) {
                //iv_share.setVisibility(View.VISIBLE);
                mRefreshLy.setEnableRefresh(false);
                /*RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) mRefreshLy.getLayoutParams();
                layoutParams.bottomMargin = DensityUtils.dip2px(getContext(), 48);
                mRefreshLy.setLayoutParams(layoutParams);*/
                rl_mini_cart.setVisibility(View.VISIBLE);
                ISupportFragment preFragment = ((BaseFragment) getParentFragment()).getPreFragment();
                if(preFragment != null && preFragment instanceof CmsFormatFragment){
                    preFragment = ((BaseFragment) preFragment).getPreFragment();
                }
                //从店铺详情页过来的
                if (preFragment instanceof HomeShopDetailsFragment) {
                    String mShopId = ((HomeShopDetailsFragment) preFragment).getShopId();
                    this.mShopId = mShopId;
                    if (!TextUtils.isEmpty(mShopId)) {
                        //getShopcarInfo();后面的getShopInfo会去请求购物车
                        queryStorePromotionTags();
                        getShopInfo();
                        /*shop_widgets_card.setShopId(mShopId);
                        shop_widgets_card.getShopcarInfo();
                        shop_widgets_card.queryStorePromotionTags();
                        shop_widgets_card.getShopInfo();*/
                    }
                }

                //从进店页进来的（非云超）
                if (preFragment instanceof ArrivalShopCmsFragment && !showYun) {
                    String mShopId = ((ArrivalShopCmsFragment) preFragment).getShopId();
                    this.mShopId = mShopId;
                    if (!TextUtils.isEmpty(mShopId)) {
                        //getShopcarInfo();后面的getShopInfo会去请求购物车
                        queryStorePromotionTags();
                        getShopInfo();
                        /*shop_widgets_card.setShopId(mShopId);
                        shop_widgets_card.getShopcarInfo();
                        shop_widgets_card.queryStorePromotionTags();
                        shop_widgets_card.getShopInfo();*/
                    }

                    /*RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) mRefreshLy.getLayoutParams();
                    layoutParams.bottomMargin = DensityUtils.dip2px(getContext(), 48);
                    mRefreshLy.setLayoutParams(layoutParams);*/
                }
                //从实物店铺页进来的(还有云超)
                if (preFragment instanceof GlobalShopFragment || (preFragment instanceof ArrivalShopCmsFragment && showYun)) {
                    rl_mini_cart.setVisibility(View.GONE);
                    iv_cart.setVisibility(hideBack ? View.GONE : View.VISIBLE);
                    if(!StringUtil.isEmpty(sharePosters) && !StringUtil.isEmpty(shareImg)){
                        iv_share.setVisibility(View.VISIBLE);
                    }
                    getCartCount();
                }
            }else {
                rl_mini_cart.setVisibility(View.GONE);
            }
        }

        return multiItems;
    }

    /**
     * 查询店铺营销标签
     */
    public void queryStorePromotionTags() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setStorePromotionTags(result.getData());
                }, throwable -> {
                });
    }

    /**
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        if (null != data && data.size() > 0) {
            for(HomeShopCouponsTagsBean.DataBean dataBean : data){
                if(dataBean.getPromType() == 9){
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        }
    }

    /**
     * 获取页面数据
     */
    public void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    setPeiSongInfo(restut.getData());
                }, throwable -> {
                });
    }

    public void setStatusBarStyle(int cmsType, String titleName, String tradeName, TemplateVariableBean templateVariable, int style) {
        int manner = templateVariable.getManner();
        pageType = cmsType;
        //是不是到家类型
        boolean isHome = (cmsType == TYPE_SUPERMARKETS || cmsType == TYPE_FOOD || cmsType == TYPE_DRUG);
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        helper.setGone(R.id.dao_jia_title, isHome)
                .setGone(R.id.other_title, !isHome)
                .setGone(R.id.ly_shop_title, isHome);


        helper.setText(R.id.dao_jia_title, tradeName);
        if(!StringUtil.isEmpty(templateVariable.getChannelTitleImgUrl())){
            helper.loadImage(R.id.tv_other_title, getContext(), templateVariable.getChannelTitleImgUrl())
                    .setGone(R.id.tv_other_title, true)
                    .setGone(R.id.other_title, false);
        }else {
            if (!StringUtil.isEmpty(tradeName)) {
                helper.setText(R.id.other_title, tradeName);
            }
        }


        if (isHome) {
            helper.setText(R.id.tv_location, ShareInfo.getInstance().getAddress());
        }

        //是不是商圈类型，商圈要隐藏下面的tab
        boolean isMall = (cmsType == TYPE_MALL);
        final Fragment fragment = getParentFragment();
        if (fragment instanceof CmsFormatFragment) {
            ((CmsFormatFragment) fragment).hideTabLy(isMall);
            ((CmsFormatFragment) fragment).cateType(cmsType);
        }

        if (style == 1) {
            helper.setTextColor(R.id.other_title, Color.parseColor("#000000"));
            Drawable drawable = ContextCompat.getDrawable(getContext(), R.mipmap.back_icon_black);
            ((ImageView) helper.getView(R.id.iv_back)).setImageDrawable(drawable);
            ((ImageView) helper.getView(R.id.iv_back_B)).setImageDrawable(drawable);
        } else {
            helper.setTextColor(R.id.other_title, Color.parseColor("#ffffff"));
            Drawable drawable = ContextCompat.getDrawable(getContext(), R.mipmap.back_icon);
            ((ImageView) helper.getView(R.id.iv_back)).setImageDrawable(drawable);
            ((ImageView) helper.getView(R.id.iv_back_B)).setImageDrawable(drawable);
        }

        if (isMall) {
            if (!switchingMall) getMallInfo();
            Drawable drawableLeft;
            if (style == 1) {
                drawableLeft = getResources().getDrawable(R.mipmap.ic_location_black);
                helper.setTextColor(R.id.other_title, Color.parseColor("#000000"));
                Drawable drawable = ContextCompat.getDrawable(getContext(), R.mipmap.back_icon_black);
                ((ImageView) helper.getView(R.id.iv_back)).setImageDrawable(drawable);
            } else {
                drawableLeft = getResources().getDrawable(R.mipmap.ic_location_white);
                helper.setTextColor(R.id.other_title, Color.parseColor("#ffffff"));
                Drawable drawable = ContextCompat.getDrawable(getContext(), R.mipmap.back_icon);
                ((ImageView) helper.getView(R.id.iv_back)).setImageDrawable(drawable);
            }
            other_title.setCompoundDrawablesWithIntrinsicBounds(drawableLeft, null, null, null);
            other_title.setCompoundDrawablePadding(4);
            if (!StringUtil.isEmpty(tradeName)) {
                helper.setText(R.id.other_title, tradeName);
            }
            showShopPopover();
        }

        LinearLayout ly_search_bar_B = helper.getView(R.id.ly_search_bar_B);
        LinearLayout ly_nav = helper.getView(R.id.ly_nav);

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
        //分享图片
        String shareImgUrl = templateVariable.getShareImgUrl();
        //消息图片
        String kfImgUrl = templateVariable.getKfImgUrl();
        //搜索提示文字
        searchTxt = templateVariable.getSearchTxt();
        //按钮显示方案
        BtnShowBean btnShow = templateVariable.getBtnShow();

        boolean hasBackgroundImg = false;
        backgroundImg = templateVariable.getBackgroundImg();
        if (!StringUtil.isEmpty(backgroundImg)) {
            hasBackgroundImg = true;
            Glide.with(this).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    int width = resource.getWidth();
                    int height = resource.getHeight();
                    //当大于248px时，截取下面248的图片
                    //248是导航栏高度（48+32+8）dp再加上状态栏96px（转化是36dp）
                    if (height > 248) {
                        resource = zoomImg(resource, width, height);
                    }
                    Drawable drawable = new BitmapDrawable(resource);
                    ly_nav.setBackground(drawable);
                }
            });


            ImmersionBar.with(this).titleBar(R.id.ly_nav).init();


        }
        boolean hasBackgroundColor = false;
        if (backgroundBean != null && !hasBackgroundImg) {
            //这个颜色值设置全局onSupportVisible里用
            String color = backgroundBean.getColor();
            if (!StringUtil.isEmpty(color)) {
                hasBackgroundColor = true;
                statusBarColor = color;
                if (isMall && style == 1) {
//                    statusBarColor = "#ffffff";
                    statusBarColor = color;
                }
                helper.getView(R.id.ly_nav).setBackgroundColor(Color.parseColor(color));
                ImmersionBar.with(this).titleBar(R.id.ly_nav).init();
            }
        }
        if(!hasBackgroundImg && !hasBackgroundColor){
            ImmersionBar.with(this).titleBar(R.id.ly_nav).init();
            getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        if (!StringUtil.isEmpty(searchIcon)) {
            helper.loadImage(R.id.iv_search_icon, getContext(), urlSwitch(searchIcon));
        }
        if (!StringUtil.isEmpty(locationIcon)) {
            helper.loadImage(R.id.iv_location_icon, getContext(), urlSwitch(locationIcon));
        }
        if (!StringUtil.isEmpty(downIcon)) {
            helper.loadImage(R.id.iv_shops_more, getContext(), urlSwitch(downIcon));
        }
        if (!StringUtil.isEmpty(newsIcon)) {
            helper.loadImage(R.id.iv_message, getContext(), urlSwitch(newsIcon));
        }
        if (!StringUtil.isEmpty(shareImgUrl)) {
            helper.loadImage(R.id.iv_share_icon, getContext(), urlSwitch(shareImgUrl));
        }
        if (!StringUtil.isEmpty(kfImgUrl)) {
            helper.loadImage(R.id.iv_customer_service, getContext(), urlSwitch(kfImgUrl));
        }
        if (!StringUtil.isEmpty(scanIcon)) {
            helper.loadImage(R.id.iv_scan, getContext(), urlSwitch(scanIcon));
        }

        helper.setText(R.id.search_tips, searchTxt)
                .setGone(R.id.ly_message, btnShow.getDisplayNews() && !StringUtil.isEmpty(newsIcon))
                .setGone(R.id.ll_share_icon, btnShow.getDisplayShare() && !StringUtil.isEmpty(shareImgUrl))
                .setGone(R.id.ll_customer_service, btnShow.getIsKF() && !StringUtil.isEmpty(kfImgUrl))
                .setGone(R.id.ll_scan, btnShow.getDisplayScan() && isMall);
        if (isHome) {
            helper.setGone(R.id.ly_shop_title, btnShow.getDisplayLocation());
        }

        if(cmsType == TYPE_CHOICE && manner == 1){
            if (collapsingToolbar.getLayoutParams() != null) {
                AppBarLayout.LayoutParams layoutParams = (AppBarLayout.LayoutParams) collapsingToolbar.getLayoutParams();
                layoutParams.setScrollFlags(SCROLL_FLAG_SCROLL);
            }

            appBar.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
                if (Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange() - 1) {//折叠
                    helper.setGone(R.id.ly_search_bar_B, true);
                } else {
                    helper.setGone(R.id.ly_search_bar_B, false);
                }
            });
        }

        if(cmsType == TYPE_GLOBAL || cmsType == TYPE_CHOICE) {
            if (manner == 1) {
                ly_nav.setVisibility(View.VISIBLE);
                ly_search_bar_B.setVisibility(View.GONE);
            } else if (manner == 2) {
                ly_nav.setVisibility(View.GONE);
                ly_search_bar_B.setVisibility(View.VISIBLE);
            }
                if (!StringUtil.isEmpty(backgroundImg)) {
                    hasBackgroundImg = true;
                    Glide.with(this).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            int width = resource.getWidth();
                            int height = resource.getHeight();
                            //当大于248px时，截取下面248的图片
                            //248是导航栏高度（48+32+8）dp再加上状态栏96px（转化是36dp）
                            if (height > 248) {
                                resource = zoomImg(resource, width, height);
                            }
                            Drawable drawable = new BitmapDrawable(resource);
                            ly_search_bar_B.setBackground(drawable);
                        }
                    });


                    ImmersionBar.with(this).titleBar(R.id.ly_search_bar_B).init();


                }

                if (backgroundBean != null && !hasBackgroundImg) {
                    //这个颜色值设置全局onSupportVisible里用
                    String color = backgroundBean.getColor();
                    if (!StringUtil.isEmpty(color)) {
                        hasBackgroundColor = true;
                        statusBarColor = color;
                        if (isMall && style == 1) {
//                    statusBarColor = "#ffffff";
                            statusBarColor = color;
                        }
                        helper.getView(R.id.ly_search_bar_B).setBackgroundColor(Color.parseColor(color));
                        ImmersionBar.with(this).titleBar(R.id.ly_search_bar_B).autoDarkModeEnable(true)
                                .statusBarColor(color).init();
                    }
                }
                if(!hasBackgroundImg && !hasBackgroundColor){
                    if(manner == 1){
                        ImmersionBar.with(this).titleBar(R.id.ly_nav).init();
                    } else if (manner == 2){
                        ImmersionBar.with(this).titleBar(R.id.ly_search_bar_B).init();
                    }
                    if(cmsType == TYPE_CHOICE && manner == 1){
                        ImmersionBar.with(this).titleBar(R.id.ly_search_bar_B).init();
                    }
                    getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
                if (!StringUtil.isEmpty(searchIcon)) {
                    helper.loadImage(R.id.tv_search_icon, getContext(), urlSwitch(searchIcon));
                }
                if (!StringUtil.isEmpty(newsIcon)) {
                    helper.loadImage(R.id.iv_message_B, getContext(), urlSwitch(newsIcon));
                }
                if (!StringUtil.isEmpty(shareImgUrl)) {
                    helper.loadImage(R.id.iv_share_icon_B, getContext(), urlSwitch(shareImgUrl));
                }
                if (!StringUtil.isEmpty(kfImgUrl)) {
                    helper.loadImage(R.id.iv_customer_service_B, getContext(), urlSwitch(kfImgUrl));
                }

                helper.setText(R.id.search_tips_B, searchTxt)
                        .setGone(R.id.ll_customer_service_B, btnShow.getIsKF() && !StringUtil.isEmpty(kfImgUrl))
                        .setGone(R.id.iv_message_B, btnShow.getDisplayNews() && !StringUtil.isEmpty(newsIcon))
                        .setGone(R.id.ll_share_icon_B, btnShow.getDisplayShare() && !StringUtil.isEmpty(shareImgUrl));

        }

    }

    public void setMarketingStyle(String title) {
        statusBarColorMarketing = "#FFFFFF";
        ImmersionBar.with(this).titleBar(R.id.ly_title_marketing).autoDarkModeEnable(true).statusBarColor(statusBarColorMarketing).init();
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        helper.setGone(R.id.ly_nav, false)
                .setGone(R.id.ly_title_marketing, true);
        helper.setText(R.id.marketing_title, title);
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
            mContainerRV.smoothScrollToPosition(0);
        }
    }

    /**
     * tab锚点定位
     */
    public void scrollToPosition(long tabId, long id) {
        int position = 0;
        int navPosition = 1;//需要减去导航栏的一个位置
        int tabOnTop = 0;//如果tab先查询到，说明是锚点到tab下面的挂件，计算位置需要减去tab的一个位置
        for (int i = 0; i < itemIds.size(); i++) {
            if (itemIds.get(i) == tabId) {
                tabOnTop = 1;
            }
            if (itemIds.get(i) == id) {
                position = i/* - tabOnTop - navPosition*/;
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

                getWidgetsInfo(false);
            }
        };
    }


    private void startMessageIfLogin() {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(new MessageCenterFragment());
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        getWidgetsInfo(true);
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {
        //getWidgetsInfo(true);
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int screenHeight = ScreenUtil.getDisplayHeight();
            int totalDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                Log.d(CmsHomePageFragment.class.getName(),"状态:"+newState);
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                Log.d(CmsHomePageFragment.class.getName(),"状态:"+dx+":"+dy);
                totalDy = Math.max(0, totalDy + dy);

                // TabBar 回到顶部
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_HOLDER)
                        .setHolderStatus(totalDy > screenHeight));

                //营销页显示回到顶部按钮
                if (cmsType == TYPE_MARKETING || cmsType == TYPE_SHOP_MARKETING) {
                    if (ivReturnTop != null) {
                        ivReturnTop.setVisibility(totalDy > screenHeight ? View.VISIBLE : View.INVISIBLE);
                    }
                }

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
                if(firstVisibleItemPosition == recyclerView.getLayoutManager().getItemCount() - 1 && lastCmsTypeNum == CmsHomeAdapter.NEAR_SHOPS){
                    if(ly_near_cate != null){
                        if(mCmsHomeAdapter != null && mCmsHomeAdapter.getData() != null && mCmsHomeAdapter.getData().size() > 0){
                            //不能显示在ly_nav的下面了，暂时隐藏
                            ly_near_cate.setVisibility(View.GONE);
                        }
                    }
                }else {
                    if(ly_near_cate != null) ly_near_cate.setVisibility(View.GONE);
                }

            }
        };
    }

    public void setAdapterEmpty() {
        if(mCmsHomeAdapter != null){
            mCmsHomeAdapter.setNewData(null);
        }
    }

    public void setSortTypeDesc(String sortTypeDesc) {
        changeSortUI(true);
        tv_merge.setText(sortTypeDesc);
    }

    private void changeSortUI(boolean isAll) {
        if (isAll) {
            tv_merge.setTextColor(Color.parseColor("#333333"));
            tv_merge.getPaint().setFakeBoldText(true);
            tv_distance.setText("距离");
            tv_distance.setTextColor(Color.parseColor("#666666"));
            tv_distance.getPaint().setFakeBoldText(false);
        } else {
            tv_merge.setTextColor(Color.parseColor("#666666"));
            tv_merge.getPaint().setFakeBoldText(false);
            tv_distance.setText("距离");
            tv_distance.setTextColor(Color.parseColor("#333333"));
            tv_distance.getPaint().setFakeBoldText(true);
        }
    }

    //显示切换商圈气泡
    QuickPopup quickPopup;
    private void showShopPopover() {
        ShareInfo info = ShareInfo.getInstance();
        if (!isSupportVisible()) {
            return;
        }

        if (quickPopup != null && quickPopup.isShowing()) {
            return;
        }

        if (info.isClickPopup) {
            return;
        }

        quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_mall_bubble)
                .config(new QuickPopupConfig()
                        .outSideTouchable(true)
                        .withShowAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(true))
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(false))
                        .backgroundColor(getResources().getColor(R.color.color_transparent))
                        .withClick(R.id.ly_bubble, v -> {
                            info.setClickPopup(true);
                        }, true)
                        .dismissOnOutSideTouch(true)
                        .gravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL)
                ).build();
        int iv_message_y = ly_shop_title.getBottom();
        int statusBarHeight = SizeUtil.getStatusBarHeight(getContext());
        //原来弹在某个view下面的方法，位置不对，改为坐标
        quickPopup.showPopupWindow(0, iv_message_y + statusBarHeight - 20);

    }

    /**
     * 获取购物车数量
     */
    @SuppressLint("CheckResult")
    private void getCartCount() {
        //判断是否登录
        if (!AccountHelper.getInstance().isLogin()) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "3");
        options.put("companyId", "3000");
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance().getNewApiService()
                .getCartCount(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() > 0) {
                        tvCartCount.setVisibility(hideBack ? View.GONE : View.VISIBLE);
                        if (result.getData() > 99) {
                            tvCartCount.setText("99+");
                        } else {
                            tvCartCount.setText(result.getData() + "");
                        }
                    } else {
                        tvCartCount.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    /**
     * 刷新店铺营销页购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
        /*if (shop_widgets_card != null) {
            shop_widgets_card.getShopcarInfo();
        }*/
        getShopcarInfo();
        if (iv_cart != null && iv_cart.getVisibility() == View.VISIBLE) {
            getCartCount();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCmsHomeAdapter != null) {
            mCmsHomeAdapter.stopVideo();
        }
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mCmsHomeAdapter != null) {
            mCmsHomeAdapter.stopVideo();
        }
    }

    public int getPageType() {
        return pageType;
    }

    public String getDisplayTitle() {
        return displayTitle;
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 得到新的图片
        Bitmap newBm = Bitmap.createBitmap(bm, 0, newHeight - 248, newWidth, 248);
        return newBm;
    }

    private void getMallInfo() {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng == null) {
            latLng = new LatLng(0, 0);
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMallListByPosition(latLng.longitude, latLng.latitude)
                .map(new ResultTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mallList -> {
                    if (mallList != null && mallList.size() > 0) {
                        if (!pageId.equals(mallList.get(0).getPageId() + "")) {
                            pageId = mallList.get(0).getPageId() + "";
                            getWidgetsInfo(false);
                        }
                    }

                }, throwable -> {
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo() {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        GroupHomeFragment.setShareCode(shareInfoBean);
                        getPromotionPosterShare();
                    }
                });
    }

    @SuppressLint("CheckResult")
    private void getShareInfoPageId() {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        GroupHomeFragment.setShareCode(shareInfoBean);
                        setSharedImageURLPageId();
                    }
                });
    }

    public void setSharedImageURLPageId() {
        Glide.with(getContext()).asBitmap().load(shareImg).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                String shareCode = GroupHomeFragment.getShareCode();
                String mSharedURL = String.format(Constant.web.URL_PLATFORM_HOME_ACTIVE, pageId, shareCode);
                ShareWXHelper.getInstance().shareMimiProgramShopAndActive(getContext(), mSharedBitmap, displayTitle, displayTitle, mSharedURL);
            }
        });
    }

    boolean draw = true;
    private void getPromotionPosterShare() {
        if(cmsType == TYPE_SHOP_MARKETING){
            //店铺营销页，直接分享卡片
            setSharedImageURL(shareImg);
            return;
        }
        if(draw){
            showShareDraw();
            return;
        }
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("name", userinfo.getNickname());
        options.put("scene", GroupHomeFragment.getShareCode() + "," + pageId);
        options.put("path", "pages/artHome/pages/index/index");
        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        options.put("userHead", avatar);
        options.put("activityName", displayTitle);
        options.put("activityUrl", sharePosters);
        RetrofitClient.getInstance().getNewApiService()
                .getPromotionPosterShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    playbillBitmap = decodedByte;
                    showShare();
                    //showPlaybillPopup();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //分享的小程序背景图片
    Bitmap mSharedBitmap;
    public void setSharedImageURL(String sharedImageURL) {
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                String shareCode = GroupHomeFragment.getShareCode();
                String mSharedURL = String.format(Constant.web.URL_SHOP_HOME_ACTIVE, pageId, mShopId, shareCode);
                ShareWXHelper.getInstance().shareMimiProgramShopAndActive(getContext(), mSharedBitmap, displayTitle, displayTitle, mSharedURL);
            }
        });
    }

    /**
     * 分享弹窗
     */
    private ShareNavPopup mShareNavPopup;//分享弹窗
    private void showShare() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }

        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        mShareNavPopup.setSharedImageURL(shareImg);
        mShareNavPopup.setSharedTitle(displayTitle);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_PLATFORM_HOME_ACTIVE, pageId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }

    /**
     * 分享弹窗
     */
    private void showShareDraw() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setFragment(this);
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        mShareNavPopup.setSharedImageURL(shareImg);
        mShareNavPopup.setSharedTitle(displayTitle);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setPageId(pageId);
        mShareNavPopup.setSharePosters(sharePosters);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_PLATFORM_HOME_ACTIVE, pageId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }

    //海报图片bitmap
    Bitmap playbillBitmap;
    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {

                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.iv_close, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();

        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (playbillBitmap != null) {
            billPic.setImageBitmap(playbillBitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {

            Dexter.withActivity(getActivity())
                    .withPermissions(
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                    .withListener(new BaseMultiplePermissionsListener() {
                        @Override
                        public void onPermissionsChecked(MultiplePermissionsReport report) {
                            super.onPermissionsChecked(report);
                            if (report.areAllPermissionsGranted()) {
                                final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

                                playbillLy.setDrawingCacheEnabled(true);
                                playbillLy.buildDrawingCache();

                                Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
                                playbillLy.setDrawingCacheEnabled(false);

                                GetBitmapUtil.saveImageToGallery(bitmap);

                                ToastUtil.alert(getContext(), "保存到相册成功");

                                quickPopup.dismiss();
                            }
                        }
                    })
                    .check();

        });
    }

}
