package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.sobot.chat.camera.util.DeviceUtil;
import com.sobot.chat.notchlib.utils.ScreenUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HomeShopPosterAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.PlatformCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PosterListBean;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.goods.view.ShopCartView;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.HomeQuickNavPopup;
import com.yijiago.ecstore.popup.HomeShopAllDiscountPop;
import com.yijiago.ecstore.popup.HomeShopDetailInfoPop;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.bean.StorePayCouponBean;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * 到家店铺页
 */
public class HomeShopDetailsFragment extends HomeShopBaseFragment implements LocationManager.LocationHandler{

    public static final String TAG = HomeShopDetailsFragment.class.getSimpleName();

    @BindView(R.id.iv_top_bg)
    ImageView ivTopBg;
    @BindView(R.id.iv_top_bg_mask)
    ImageView iv_top_bg_mask;
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    @BindView(R.id.tv_distance)
    TextView tvDistance;
    @BindView(R.id.tv_num_sale)
    TextView tvNumSale;
    @BindView(R.id.ly_notice)
    LinearLayout ly_notice;
    @BindView(R.id.notice)
    TextView notice;
    @BindView(R.id.tv_shop_desc)
    TextView tvShopDesc;
    @BindView(R.id.ly_shop_name)
    LinearLayout lyShopName;
    @BindView(R.id.small_icon)
    ImageView smallIcon;
    @BindView(R.id.ll_collection)
    LinearLayout ll_collection;
    @BindView(R.id.tv_collection)
    ImageView tvCollection;
    @BindView(R.id.tv_share)
    TextView tvShare;
    @BindView(R.id.ll_share)
    LinearLayout llShare;
    @BindView(R.id.rc_coupons)
    RecyclerView rcShopCoupons;
    @BindView(R.id.rc_bottom_coupon)
    RecyclerView rcPlatformCoupon;
    @BindView(R.id.iv_back)
    ImageView ivBack;
    @BindView(R.id.ly_search)
    LinearLayout lySearch;
    @BindView(R.id.ll_person_service)
    LinearLayout llPersonService;
    @BindView(R.id.ly_message)
    RelativeLayout lyMessage;
    @BindView(R.id.ly_search_bar)
    LinearLayout lySearchBar;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.collapsingToolbar)
    CollapsingToolbarLayout collapsingToolbar;
    @BindView(R.id.ly_tab_bar)
    SlidingTabLayout lyTabBar;
    /*@BindView(R.id.ly_banner)
    Banner lyBanner;
    @BindView(R.id.fl_poster_holder)
    FrameLayout flPosterHolder;*/
    @BindView(R.id.appBar)
    AppBarLayout appBar;
    @BindView(R.id.vp_page)
    ViewPager vpPage;
    @BindView(R.id.coordinator_root)
    CoordinatorLayout coordinatorRoot;
    @BindView(R.id.sw_refresh)
    SmartRefreshLayout swRefresh;
    @BindView(R.id.iv_service)
    ImageView ivService;
    @BindView(R.id.iv_more)
    ImageView ivMore;
    @BindView(R.id.ll_all_discount_holder)
    LinearLayout llAllDiscount;
    @BindView(R.id.fl_rc_coupons)
    FrameLayout fl_rc_coupons;
    @BindView(R.id.ll_top_holder)
    RelativeLayout rlTopHolder;
    @BindView(R.id.ll_top_bg_holder)
    LinearLayout llTopBgHolder;
    @BindView(R.id.support_reservation)
    LinearLayout support_reservation;
    @BindView(R.id.tv_support_time)
    TextView tv_support_time;
    //平台优惠券,下面展示的
    private StorePayCouponBean.DataBean mPlatformData;
    //店铺营销标签，上面展示的
    private ArrayList<HomeShopCouponsTagsBean.DataBean> mShopCouponsData;
    private PlatformCouponsAdapter mPlatformCouponsAdapter;

    private int mIsCollectShop;
    private ShopDetailBean mShopDetailBean;
    private ArrayList<Fragment> fragments = new ArrayList<>();

    private List<ConnectBean> connectBeans = new ArrayList<>();//联系商家弹窗需要的数据，包括电话号码、客服id
    /**
     * 第一个电话
     */
    private String telPhone1;

    //是否配置了首页
    private boolean hasHomePage;

    //是否收藏
    private boolean collect;

    private int height;

    private boolean mNeedClose = false;

    //商品id
    private String mpId;
    //搜索keyWord
    private String keyWord;

    private String firstGoodsPic;
    private String shopNameString;
    private String shopLogo;


    public static HomeShopDetailsFragment getInstance(String shopId) {
        HomeShopDetailsFragment homeShopDetailsFragment = new HomeShopDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        homeShopDetailsFragment.setArguments(bundle);
        return homeShopDetailsFragment;
    }

    public static HomeShopDetailsFragment getInstance(String shopId,String mpId) {
        HomeShopDetailsFragment homeShopDetailsFragment = new HomeShopDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("mpId", mpId);
        homeShopDetailsFragment.setArguments(bundle);
        return homeShopDetailsFragment;
    }

    public static HomeShopDetailsFragment getInstance(String shopId,String keyWord,boolean search) {
        HomeShopDetailsFragment homeShopDetailsFragment = new HomeShopDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("keyWord", keyWord);
        homeShopDetailsFragment.setArguments(bundle);
        return homeShopDetailsFragment;
    }

    public static HomeShopDetailsFragment getInstance(String shopId,String mpId, GoodsSearchBean.ProductList productList) {
        HomeShopDetailsFragment homeShopDetailsFragment = new HomeShopDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("mpId", mpId);
        bundle.putParcelable("producteData", productList);
        homeShopDetailsFragment.setArguments(bundle);
        return homeShopDetailsFragment;
    }

    public static HomeShopDetailsFragment getInstance(String shopId, GoodsSearchBean.ProductList productList) {
        HomeShopDetailsFragment homeShopDetailsFragment = new HomeShopDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putParcelable("producteData", productList);
        homeShopDetailsFragment.setArguments(bundle);
        return homeShopDetailsFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_shop_details_new_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this).titleBar(R.id.ly_search_bar).init();
        if (!TextUtils.isEmpty(mShopId)) {
            getShopcarInfo();
        }


    }

    NewHomeShopDetailChildShopFragment instance;
    private List<Fragment> getFragments() {
        instance = NewHomeShopDetailChildShopFragment.getInstance(mShopId);
        instance.setParentFragment(this);
        fragments.add(instance);
        fragments.add(HomeShopDetailChildCommentFragment.getInstance(mShopId));
        return fragments;
    }

    private List<Fragment> getHasHomePageFragments() {
        instance = NewHomeShopDetailChildShopFragment.getInstance(mShopId);
        instance.setParentFragment(this);
        fragments.add(HomeShopDetailsWidgetFragment.getInstance(mShopId));
        fragments.add(instance);
        fragments.add(HomeShopDetailChildCommentFragment.getInstance(mShopId));
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"全部商品", "评价"};
    }

    private String[] getHasHomePageTitles() {
        return new String[]{"首页", "全部商品", "评价"};
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mShopId = getArguments().getString("data");
        productList = getArguments().getParcelable("producteData");
        mpId = getArguments().getString("mpId");
        keyWord = getArguments().getString("keyWord");
        LocationManager.getInstance().addLocationHandler(this);
        //判断是否配置首页
        isSetHomePage();
        //initView();
        //配送信息优先显示促销标签里面的
        queryStorePromotionTags();
        getShopInfo();
        //getPosterData();
        swRefresh.setEnableRefresh(false);
    }

    /**
     * 获取页面所有数据
     */
    private void getPageAllData() {
        getShopMoreInfo();
        getCollectedState();
        getCouponsList();
        getStoreSoCount();
    }

    /**
     * 获取页面数据
     */
    private void getShopInfo() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    mShopDetailBean = restut;
                    setPeiSongInfo(restut.getData());
                    getPageAllData();
                    setAcceptReservation(restut);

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
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    private void setAcceptReservation(ShopDetailBean result) {
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = result.getData().getStoreCalendarVOList();
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean> effectiveTime = new ArrayList<>();
        if(null != storeCalendarVOList && storeCalendarVOList.size() > 0){
            ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
            effectiveTime = storeCalendarVOListBean.getEffectiveTimeList();
        }
        //是否支持预定
        boolean isAcceptReservation = result.getData().getBusinessState() == 1;
        long nowTime = result.getData().getNowTime();
        boolean isBusinessHours = false;
        String beginTimeStr = "";
        if(isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()){
            for(ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime){
                String beginTime = businessTime.getBeginTime();
                //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                String endTime = businessTime.getEndTime();
                String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                String endHour = endTime.substring(0,endTime.indexOf(":"));
                String endMin = endTime.substring(endTime.indexOf(":")+1,endTime.indexOf(":",endTime.indexOf(":")+1));
                isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime,Integer.parseInt(beginHour)
                        ,Integer.parseInt(beginMin),Integer.parseInt(endHour),Integer.parseInt(endMin));
                if(isBusinessHours){
                    break;
                }
            }
            if(!isBusinessHours){
                boolean isBeforeBusinessHours = false;
                for(ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime){
                    String beginTime = businessTime.getBeginTime();
                    String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                    isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime,Integer.parseInt(beginHour)
                            ,Integer.parseInt(beginMin));
                    if(isBeforeBusinessHours){
                        beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                        break;
                    }
                }
                //说明今天的时间段，都不在当前时间后面，那只有等明天了
                if(!isBeforeBusinessHours){
                    String beginTime = effectiveTime.get(0).getBeginTime();
                    beginTimeStr = "明天"+beginTime.substring(0,beginTime.lastIndexOf(":"));
                }
            }
            support_reservation.setVisibility((isAcceptReservation && !isBusinessHours) ? View.VISIBLE : View.GONE);
            tv_support_time.setText("预定配送，"+beginTimeStr+"后开始配送");
        }else {
            support_reservation.setVisibility(View.GONE);
        }
    }


    /**
     * 查询店铺营销标签
     */
    private void queryStorePromotionTags() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setStorePromotionTags(result.getData());
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }


    /**
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        this.mShopCouponsData = data;
        if (null != data && data.size() > 0) {
            llAllDiscount.setVisibility(View.VISIBLE);
            rcShopCoupons.setVisibility(View.VISIBLE);
            rcShopCoupons.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
            if (data.size() > 3) {
                ArrayList<HomeShopCouponsTagsBean.DataBean> result = new ArrayList<>();
                result.addAll(data.subList(0, 3));
                rcShopCoupons.setAdapter(new ShopCouponsAdapter(result));
            } else {
                rcShopCoupons.setAdapter(new ShopCouponsAdapter(data));
            }
            for (HomeShopCouponsTagsBean.DataBean dataBean : data) {
                if (dataBean.getPromType() == 9) {
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        } else {
            fl_rc_coupons.setVisibility(View.GONE);
        }
    }

    /**
     * 获取优惠列表信息
     */
    private void getCouponsList() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        options.put("limitFlag", "1");
        options.put("platformId", "3");
        options.put("pageNo", "1");
        options.put("pageSize", "99");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCouponThemeList(mShopId, "2100001", "t1628407521280")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setCouponsData(result.getData());
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }


    /**
     * 获取店铺信息
     */
    private void getShopMoreInfo() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> map = new HashMap<>();
        map.put("platformId", 3);//商家id
        map.put("pageNo", 1);
        map.put("pageSize", 10);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        } else {
            map.put("longitude", "0");
            map.put("latitude", "0");
        }
        map.put("modeType", 1);
        map.put("showProduct", 1);
        map.put("ignoreDelivery", 1);
        map.put("channelCode", -1);
        map.put("storeId", mShopId);
        map.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (searchResult.getDataList().size() > 0) {
                        setTopPageData(searchResult.getDataList().get(0));
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                    swRefresh.finishRefresh(false);
                });
    }

    /**
     * 获取店铺销量
     */
    private void getStoreSoCount() {
        List<String> option = new ArrayList<>();
        option.add(mShopId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreSoCount(option)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && !result.isEmpty()){
                        int monthCount = result.get(0).getMonthCount();
                        tvNumSale.setText("月销 " + (/*monthCount < 100 ? "小于100" : */monthCount));
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 设置店铺信息
     *
     * @param restut
     */
    private void setTopPageData(ShopBean restut) {
        if (null != productList) {
            addCart(productList);
        }
        llShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                shareShop(restut);
            }
        });
        ll_collection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AccountHelper.getInstance().doLoginIfNeed(HomeShopDetailsFragment.this, (currentFragment) -> {
                    changeCollectionState();
                });
            }
        });
        lyMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firstGoodsPic = instance.getFirstGoods();
                showQuickNavPop(lyMessage);
            }
        });
        rlTopHolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showShopInfoPop(restut);
            }
        });
        llPersonService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //联系商家tab点击
                if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
                    doContractMerchant(telPhone1);
                } else if (connectBeans.size() > 1) {
                    ConnectPop connectPop = new ConnectPop(HomeShopDetailsFragment.this);
                    connectPop.setData(connectBeans);
                    connectPop.showPopupWindow();
                }
            }
        });
        tvShopName.setText(restut.getStoreName());
        shopNameString = restut.getStoreName();
        tvDistance.setText("距您" + restut.getAwayFrom());
        //tvNumSale.setText("月销" + restut.getMonthSalesOrderNum());
        if (StringUtil.isEmpty(mShopDetailBean.getData().getShortDesc())) {
            ly_notice.setVisibility(View.GONE);
        } else {
            notice.setText("公告：");
            tvShopDesc.setText(mShopDetailBean.getData().getShortDesc());
        }
        if (TextUtils.isEmpty(mShopDetailBean.getData().getStoreSign())) {
            ivTopBg.setBackgroundResource(R.mipmap.icon_home_top_bg_default);
        } else {
            ImageLoaderUtil.displayImage(ivTopBg, mShopDetailBean.getData().getStoreSign());
        }
        iv_top_bg_mask.setVisibility(View.VISIBLE);
        ImageLoaderUtil.displayImage(smallIcon, restut.getLogo());
        shopLogo = restut.getLogo();
        swRefresh.finishRefresh(true);
    }

    /**
     * 设置优惠券信息
     *
     * @param data
     */
    private void setCouponsData(StorePayCouponBean.DataBean data) {
        this.mPlatformData = data;
        ArrayList<CouponItemBean> listObj = data.getListObj();
        if (null != listObj && listObj.size() > 0) {
            llAllDiscount.setVisibility(View.VISIBLE);
            rcPlatformCoupon.setVisibility(View.VISIBLE);
            if (null == mPlatformCouponsAdapter) {
                rcPlatformCoupon.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                mPlatformCouponsAdapter = new PlatformCouponsAdapter(listObj);
                rcPlatformCoupon.setAdapter(mPlatformCouponsAdapter);
                mPlatformCouponsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        switch (view.getId()) {
                            case R.id.ly_right_bg:
                                AccountHelper.getInstance().doLoginIfNeed(HomeShopDetailsFragment.this, (currentFragment) -> {
                                    CouponItemBean item = mPlatformCouponsAdapter.getData().get(i);
                                    getCoupon(item);
                                });
                                break;
                        }
                    }
                });
            } else {
                mPlatformCouponsAdapter.setNewData(listObj);
            }

        } else {
            rcPlatformCoupon.setVisibility(View.GONE);
        }
    }

    /**
     * 领取优惠券
     *
     * @param item
     * @param item
     */
    private void getCoupon(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("couponThemeId", item.getCouponThemeId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    ToastUtil.alertCenter(getContext(), result.getMessage());
                }, throwable -> {
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState() {
        RetrofitClient.getInstance().getNewApiService()
                .queryShopFavorite(mShopId, "3", "3", "2100001", "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        setCollectIcon(true);
                    } else {
                        setCollectIcon(false);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    Log.e("TAG111", "getCollectedState: " + throwable.getMessage());
                });
    }

    /**
     * 设置是否已收藏图标
     *
     * @param collect
     */
    private void setCollectIcon(boolean collect) {
        this.collect = collect;
        Drawable drawable = getResources().getDrawable(!collect ? R.mipmap.ic_is_fav : R.mipmap.no_collection_icon_transparent);
        tvCollection.setImageDrawable(drawable);
    }


    private void isSetHomePage() {
        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN", "1", "0", "11", mShopId, "3")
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

    //初始化view
    private void initView(boolean hasHomePage) {
        this.hasHomePage = hasHomePage;
        llAllDiscount.setVisibility(View.GONE);
        rcPlatformCoupon.setVisibility(View.GONE);
        //rcShopCoupons.setVisibility(View.INVISIBLE);
        vpPage.setOffscreenPageLimit(5);
        vpPage.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), hasHomePage ? getHasHomePageFragments() : getFragments()));
        lyTabBar.setViewPager(vpPage, hasHomePage ? getHasHomePageTitles() : getTitles());
        lyTabBar.setCurrentTab(0);
        vpPage.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        appBar.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            if (Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange() - 2) {//折叠
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.WHITE);
                ImmersionBar.with(this)
                        .titleBarMarginTop(R.id.ly_title_bar)
                        .autoDarkModeEnable(true)
                        .statusBarColor(R.color.color_white)
                        .init();
                setTint(ivBack, R.mipmap.back_icon, R.color.color_black);
                setTint(ivService, R.mipmap.headset_icon, R.color.color_black);
                if (collect) {
                    Drawable drawable = getResources().getDrawable(R.mipmap.no_collection_icon_black);
                    tvCollection.setImageDrawable(drawable);
                }
                //setTint(tvCollection, R.mipmap.no_collection_icon_transparent, R.color.color_black);
                setTint(ivMore, R.mipmap.more_white_icon, R.color.color_black);
            } else {
                ImmersionBar.with(this)
                        .titleBarMarginTop(R.id.ly_title_bar)
                        .autoDarkModeEnable(true)
                        .statusBarColor(R.color.color_transparent)
                        .init();
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.TRANSPARENT);
                setTint(ivBack, R.mipmap.back_icon, R.color.white);
                setTint(ivService, R.mipmap.headset_icon, R.color.white);
                if (collect) {
                    Drawable drawable = getResources().getDrawable(R.mipmap.no_collection_icon_transparent);
                    tvCollection.setImageDrawable(drawable);
                }
                //setTint(tvCollection, R.mipmap.no_collection_icon_transparent, R.color.white);
                setTint(ivMore, R.mipmap.more_white_icon, R.color.white);
            }
        });

        swRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                getShopInfo();
                if (hasHomePage) {
                    ((HomeShopDetailsWidgetFragment) fragments.get(0)).refreshWidgetsData();
                    ((NewHomeShopDetailChildShopFragment) fragments.get(1)).queryStorePromotionTags();
                    ((HomeShopDetailChildCommentFragment) fragments.get(2)).refreshCommentData();
                } else {
                    ((NewHomeShopDetailChildShopFragment) fragments.get(0)).queryStorePromotionTags();
                    ((HomeShopDetailChildCommentFragment) fragments.get(1)).refreshCommentData();
                }
            }
        });

        if(mpId != null){
            intoCateGoods(mpId);
        }
        if(keyWord != null){
            intoCateGoodsKeyWord(keyWord);
        }
    }

    /**
     * 获取购物车数据
     *
     * @param cartList
     */
    @Override
    public void onGetCartData(List<CartListBean.ProductList> cartList) {
        super.onGetCartData(cartList);
        if (hasHomePage) {
            ((NewHomeShopDetailChildShopFragment) fragments.get(1)).onRestGoodData(cartList);
        } else {
            ((NewHomeShopDetailChildShopFragment) fragments.get(0)).onRestGoodData(cartList);
        }
    }

    /**
     * 设置顶部吸顶状态图标颜色值
     *
     * @param view
     * @param resId
     * @param color
     */
    public void setTint(ImageView view, int resId, int color) {
        //获得相关的Drawable
        Drawable drawable = ContextCompat.getDrawable(getContext(), resId);
        view.setImageDrawable(drawable);

        //获得ConstantState状态
        Drawable.ConstantState state = drawable.getConstantState();
        Drawable test_drawable = DrawableCompat.wrap((state == null ? drawable : state.newDrawable()).mutate());

        test_drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());

        //DrawableCompat向下兼容设置tint
        DrawableCompat.setTint(test_drawable, ContextCompat.getColor(getContext(), color));

        view.setImageDrawable(test_drawable);

    }

    @OnClick({R.id.iv_back, R.id.ly_search, R.id.view_coupons, R.id.ll_all_discount_holder, R.id.small_icon})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
                pop();
                break;
            case R.id.view_coupons://显示所有优惠券列表
            case R.id.ll_all_discount_holder://显示所有优惠券列表
                AccountHelper.getInstance().doLoginIfNeed(HomeShopDetailsFragment.this, (currentFragment) -> {
                    showAllDiscountPop();
                });
                break;
            case R.id.ly_search:
                // 搜索 - 跳转 预搜索页
                start(PlatformSearchFragment.newInstance(TAG, mShopId));
                break;
        }
    }

    /**
     * 显示店铺信息弹框
     *
     * @param shopBean
     */
    private void showShopInfoPop(ShopBean shopBean) {
        DialogUtil.showYJGLoadingDialog(getContext());
        RequestBody requestBody = RequestBody.create(MediaType.parse("text/plain"), mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getShopInfo(requestBody)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    HomeShopDetailInfoPop quickNavPopup = new HomeShopDetailInfoPop(HomeShopDetailsFragment.this, mShopDetailBean, shopBean, result,mShopId);
                    quickNavPopup.showPopupWindow();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 显示所有优惠券列表弹框
     */
    private void showAllDiscountPop() {
        if (null == mShopCouponsData || null == mPlatformData || null == mShopDetailBean) return;
        HomeShopAllDiscountPop shopAllDiscountPop = new HomeShopAllDiscountPop(this, mShopId, mShopDetailBean.getData().getMobileNo(), mShopCouponsData, mPlatformData);
        shopAllDiscountPop.showPopupWindow();
        shopAllDiscountPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                if (null != rcPlatformCoupon.getAdapter())
                    rcPlatformCoupon.getAdapter().notifyDataSetChanged();
                if (null != rcShopCoupons.getAdapter())
                    rcShopCoupons.getAdapter().notifyDataSetChanged();
            }
        });
    }


    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            RetrofitClient.getInstance().getNewApiService()
                    .addShopFavorite(mShopId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            RetrofitClient.getInstance().getNewApiService()
                    .deleteShopFavorite(mShopId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }

    }

    /**
     * 获取海报信息
     */
    /*private void getPosterData() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("pageNum", 1);
        options.put("pageSize", 99);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPosterList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setPosterData(result.getData().getPosters());
                }, throwable -> {
                    hideLoading();
                });
    }*/

    /**
     * 设置海报数据
     *
     * @param
     */
    /*private void setPosterData(List<PosterListBean.DataBean.PostersBean> posters) {
        if (null != posters && posters.size() > 0) {
            flPosterHolder.setVisibility(View.VISIBLE);
            HomeShopPosterAdapter mBannerAdapter = new HomeShopPosterAdapter(this, posters, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PosterListBean.DataBean.PostersBean data = (PosterListBean.DataBean.PostersBean) v.getTag();
                    //start(CmsFormatFragment.newInstance("" + data.getId()));
                    //((SupportFragment) getParentFragment()).start(HomeShopProjectActivitiesFragment.newInstance(data.getName(), data.getId()));
                }
            });
            lyBanner.setIndicator(new CircleIndicator(getContext()));
            lyBanner.setAdapter(mBannerAdapter);
        } else {
            flPosterHolder.setVisibility(View.GONE);
        }
    }*/
    public String getShopId() {
        return mShopId;
    }

    public void intoAllCate(String navCategoryIds) {
        if (hasHomePage) {
            lyTabBar.setCurrentTab(1);
            ((NewHomeShopDetailChildShopFragment) fragments.get(1)).setNavCategoryIds(navCategoryIds);
        } else {
            ((NewHomeShopDetailChildShopFragment) fragments.get(0)).setNavCategoryIds(navCategoryIds);
        }
    }

    public void intoCateGoods(String mpId) {
        if (hasHomePage) {
            lyTabBar.setCurrentTab(1);
            ((NewHomeShopDetailChildShopFragment) fragments.get(1)).setMpId(mpId);
        } else {
            ((NewHomeShopDetailChildShopFragment) fragments.get(0)).setMpId(mpId);
        }
    }

    public void intoCateGoodsKeyWord(String keyWord) {
        if (hasHomePage) {
            lyTabBar.setCurrentTab(1);
            ((NewHomeShopDetailChildShopFragment) fragments.get(1)).setKeyWord(keyWord);
        } else {
            ((NewHomeShopDetailChildShopFragment) fragments.get(0)).setKeyWord(keyWord);
        }
    }

    public void refreshCarInfo() {
        if (!TextUtils.isEmpty(mShopId)) {
            getShopcarInfo();
        }
    }

    public void setGuiProductList(GoodsSearchBean.ProductList productList) {
        addCart(productList);
    }


    //进入下个页面时监听
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden && hasHomePage) {
            ((HomeShopDetailsWidgetFragment) fragments.get(0)).stopVideo();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        getShopInfo();
        if (hasHomePage) {
            ((HomeShopDetailsWidgetFragment) fragments.get(0)).refreshWidgetsData();
            ((NewHomeShopDetailChildShopFragment) fragments.get(1)).queryStorePromotionTags();
            ((HomeShopDetailChildCommentFragment) fragments.get(2)).refreshCommentData();
        } else {
            ((NewHomeShopDetailChildShopFragment) fragments.get(0)).queryStorePromotionTags();
            ((HomeShopDetailChildCommentFragment) fragments.get(1)).refreshCommentData();
        }

    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {

    }

    /**
     * 显示更多信息
     */
    public void showQuickNavPop(View view) {
        HomeQuickNavPopup quickNavPopup = new HomeQuickNavPopup(getContext(), HomeShopDetailsFragment.this);
        quickNavPopup.setOnQuickNavListener(new HomeQuickNavPopup.OnQuickNavListener() {
            @Override
            public void doShare() {
                AccountHelper.getInstance().doLoginIfNeed(HomeShopDetailsFragment.this, (currentFragment) -> {
                    if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                        getShareInfo();
                    } else {
                        getPlaybillBitmap();
                    }
                });
            }
        });
        quickNavPopup.showPopupWindow(view);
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
                        getPlaybillBitmap();
                    }
                });
    }

    Bitmap playbillBitmap;
    private void getPlaybillBitmap() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("path", "pages/shopHome/pages/daojiaStore/index/index");
        options.put("scene", GroupHomeFragment.getShareCode() + "," + mShopId);
        options.put("storeName", shopNameString);
        options.put("storeLogo", shopLogo);
        options.put("storeUrl", firstGoodsPic);
        RetrofitClient.getInstance().getNewApiService()
                .getStorePosterShare(options)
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

    /**
     * 分享弹窗
     */
    private ShareNavPopup mShareNavPopup;//分享弹窗
    private void showShare() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }

        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        mShareNavPopup.setSharedImageURL(firstGoodsPic);
        mShareNavPopup.setSharedTitle(shopNameString);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_DAO_JIA_HOME_ACTIVE, mShopId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }
}
