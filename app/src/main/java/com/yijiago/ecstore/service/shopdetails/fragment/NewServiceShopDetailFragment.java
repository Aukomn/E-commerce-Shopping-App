package com.yijiago.ecstore.service.shopdetails.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.globalshop.adapter.GlobalCouponsItemAdapter;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.NewServiceShopGoodBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsEvaluateFragment;
import com.yijiago.ecstore.platform.goods.fragment.LookBigImgFragment;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.search.bean.BusinessBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.bean.ShopSearchBean;
import com.yijiago.ecstore.platform.usercenter.fragment.H5MapFragment;
import com.yijiago.ecstore.popup.PeriodCouponPop;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.ServiceShopDetailPop;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.adapters.NewServiceShopDetailAdapter;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

/**
 * (新版)服务商店首页
 */
public class NewServiceShopDetailFragment extends BaseFragment implements View.OnClickListener {

    private static final String SHOP_ID = "shopid";
    @BindView(R.id.ly_tab_bar)
    CommonTabLayout mInnerTabLy;
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.tv_title)
    TextView tvTitle;
    TextView tvChildTitle;
    @BindView(R.id.iv_right_more)
    ImageView ivRightMore;
    @BindView(R.id.ly_title_bar)
    LinearLayout lyTitleBar;
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    @BindView(R.id.tv_collection)
    TextView tvCollection;
    @BindView(R.id.iv_shop_logo)
    ImageView ivShopLogo;
    @BindView(R.id.ly_rating)
    ScaleRatingBar lyRating;
    @BindView(R.id.tv_score)
    TextView tvScore;
    /*@BindView(R.id.tv_average_price)
    TextView tvAveragePrice;*/
    /*@BindView(R.id.tv_area)
    TextView tvArea;*/
    @BindView(R.id.tv_share)
    TextView tvShare;
    @BindView(R.id.ly_share)
    LinearLayout lyShare;
    @BindView(R.id.tv_business_hours)
    TextView tvBusinessHours;
    @BindView(R.id.tv_shop_address)
    TextView tvShopAddress;
    @BindView(R.id.tv_contract_service)
    TextView tvContractService;
    @BindView(R.id.tv_quick_tips)
    TextView tvQuickTips;
    @BindView(R.id.ly_payment_bill)
    LinearLayout lyPaymentBill;
    @BindView(R.id.discount_desc)
    TextView discountDesc;
    @BindView(R.id.ly_sum)
    CardView lySum;
    @BindView(R.id.collapsingToolbar)
    CollapsingToolbarLayout collapsingToolbar;
    TextView tvSeeAll;
    @BindView(R.id.appBar)
    AppBarLayout appBar;
    @BindView(R.id.rc_list)
    RecyclerView rcList;
    @BindView(R.id.fl_need_deal_holder)
    FrameLayout flNeedDealHolder;
    @BindView(R.id.ly_empty_view)
    LinearLayout ly_empty_view;
    @BindView(R.id.coordinator_root)
    CoordinatorLayout coordinatorRoot;
    @BindView(R.id.sw_refresh)
    SmartRefreshLayout swRefresh;
    @BindView(R.id.ll_headview)
    LinearLayout llHeadVIew;
    @BindView(R.id.iv_collection)
    ImageView ivCollecton;
    @BindView(R.id.ll_top_holder)
    LinearLayout llTopHolder;
    @BindView(R.id.ll_coupon)
    LinearLayout ll_coupon;
    @BindView(R.id.rv_coupons)
    RecyclerView rv_coupons;

    @BindView(R.id.rv_label)
    RecyclerView rv_label;
    @BindView(R.id.ll_rating)
    LinearLayout ll_rating;
    @BindView(R.id.tv_shop_guide_title)
    TextView tv_shop_guide_title;
    @BindView(R.id.tv_shop_guide)
    TextView tv_shop_guide;
    @BindView(R.id.ll_shop_guide)
    LinearLayout ll_shop_guide;
    @BindView(R.id.rl_more_detail)
    RelativeLayout rl_more_detail;

    LabelItemAdapter labelItemAdapter;

    @BindView(R.id.tv_time_title)
    TextView tv_time_title;
    @BindView(R.id.tv_address_title)
    TextView tv_address_title;

    @BindView(R.id.iv_time)
    ImageView iv_time;
    @BindView(R.id.iv_shop_address)
    ImageView iv_shop_address;
    @BindView(R.id.iv_guide)
    ImageView iv_guide;
    @BindView(R.id.more_detail)
    ImageView more_detail;


    private String mStoreId;
    //更多店铺信息
    private ShopSearchBean mShopMoreInfo;

    private boolean mLoadingMore = false;
    private int mCurNum = 1;
    private int mIsCollectShop;
    private ShopSearchBean mShopGoodsData;
    private NewServiceShopDetailAdapter mAdapter;

    private List<ConnectBean> connectBeans = new ArrayList<>();//联系商家弹窗需要的数据，包括电话号码、客服id
    /**
     * 第一个电话
     */
    private String telPhone1;
    /**
     * 上拉加载更多
     */
    private final RecyclerView.OnScrollListener mOnRecycleViewScrollListener = new RecyclerView.OnScrollListener() {
        private int mLastVisibileItemPosition;

        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
            mLastVisibileItemPosition = layoutManager.findLastVisibleItemPosition();

        }

        @Override
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            if (null != mAdapter && newState == RecyclerView.SCROLL_STATE_IDLE && mLastVisibileItemPosition + 1 == mAdapter.getItemCount()) {//加在更多
                if (mLoadingMore) {
                    return;
                }
                mLoadingMore = true;
                mCurNum++;
                getCommentList(null, true);
            }
        }
    };

    public static NewServiceShopDetailFragment getInstance(String shopId) {
        NewServiceShopDetailFragment fragment = new NewServiceShopDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString(SHOP_ID, shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice(String price) {

        if (StringUtil.isEmpty(price))
            return "";

        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);
        return builder;
    }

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
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mStoreId = getArguments().getString(SHOP_ID);
        ivCollecton.setOnClickListener(this);
        tvCollection.setOnClickListener(this);
        ll_coupon.setOnClickListener(this);
        rl_more_detail.setOnClickListener(this);
        tvChildTitle = findViewById(R.id.tv_child_title);
        tvSeeAll = findViewById(R.id.tv_see_all_title);
        tvSeeAll.setOnClickListener(NewServiceShopDetailFragment.this::onClick);
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                if (null != mAdapter) {
                    if (position == 0) {
                        rcList.scrollToPosition(0);
                        tvChildTitle.setText("到店优惠");
                        tvSeeAll.setVisibility(View.GONE);
                    } else {
                        appBar.setExpanded(false, true);
                        ((LinearLayoutManager) rcList.getLayoutManager()).scrollToPositionWithOffset(mAdapter.getShopCount() + 1, 0);
//                        if (((LinearLayoutManager) rcList.getLayoutManager()).findFirstVisibleItemPosition() == mAdapter.getShopCount()) {
//                            tvChildTitle.setText("评价(" + mAdapter.getTotalComment() + ")");
//                            tvSeeAll.setVisibility(View.VISIBLE);
//                        }
                    }
                }
            }
        });
        mInnerTabLy.setTabData(getTabEntities());
        ivGoback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pop();
            }
        });
        ivRightMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                QuickNavPopup quickNavPopup = new QuickNavPopup(getContext(), NewServiceShopDetailFragment.this);
                quickNavPopup.hideView(0);
                quickNavPopup.showPopupWindow(ivRightMore);
            }
        });
        getPageData();
        getCoupon();

        labelItemAdapter = new LabelItemAdapter(null);
        rv_label.setAdapter(labelItemAdapter);
    }

    /**
     * 获取页面数据
     */
    private void getPageData() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mStoreId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    setPageTopData(restut);
                    getShopMoreInfo();
                    getCollectedState();
                    getShopList(restut);
                    //searchList();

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

    /**
     * 获取商品列表
     */
    private void searchList() {
        Map<String, Object> map = new HashMap<>();
        map.put("platformId", 3);//商家id
        map.put("coverProvinceIds", "");
        map.put("sortType", "");
        map.put("filterType", "");
        map.put("priceRange", "");
        map.put("pageNo", 1);
        map.put("pageSize", 99);
        map.put("areaCode", "310101");
        map.put("isAllChannel", 1);
        map.put("storeId", mStoreId);
        map.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .searchList(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    if (searchResult.getData() == null || searchResult.getData().getProductList() == null || searchResult.getData().getProductList().size() == 0) {
                        ly_empty_view.setVisibility(View.VISIBLE);
                        defaultExpand();
                        rl_more_detail.setVisibility(View.GONE);
                        return;
                    }
                    ly_empty_view.setVisibility(View.GONE);
                    List<GoodsSearchBean.ProductList> productList = searchResult.getData().getProductList();
                    allProductList = productList;
                    getShopPriceMore(productList);
                    if(allProductList != null && !allProductList.isEmpty()){
                        storeUrl = allProductList.get(0).getPicUrl();
                    }
                    //getShopPrice(searchResult);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取店铺信息
     */
    @SuppressLint("CheckResult")
    private void getShopMoreInfo() {
        showLoading();
        Map<String, Object> map = new HashMap<>();
        map.put("platformId", 3);//商家id
        map.put("pageNo", 1);
        map.put("pageSize", 10);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        } else {
            map.put("longitude", 0);
            map.put("latitude", 0);
        }
        map.put("modeType", 1);
        map.put("showProduct", 1);
        map.put("ignoreDelivery", 1);
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate");
        map.put("channelCode", -1);
        map.put("storeId", mStoreId);
        map.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    mShopMoreInfo = searchResult;
                    if (searchResult.getDataList().size() > 0) {
                        if(searchResult.getDataList().get(0).getBusinessDistricts() != null && searchResult.getDataList().get(0).getBusinessDistricts().size() > 0){
                            BusinessBean businessBean = searchResult.getDataList().get(0).getBusinessDistricts().get(0);
                            //tvArea.setText(businessBean.getRegionName() + " " + businessBean.getName());
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                    swRefresh.finishRefresh(false);
                });
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState() {
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        RetrofitClient.getInstance().getNewApiService()
                .queryShopFavorite(mStoreId, "3", "3", "2100001", userId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollection.setText("收藏");
                        ivCollecton.setImageResource(R.mipmap.no_collection_icon);
                    } else {
                        tvCollection.setText("已收藏");
                        ivCollecton.setImageResource(R.mipmap.ic_is_fav);

                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取店铺信息
     *
     * @param restut
     */
    private void getShopList(ShopDetailBean restut) {
        Map<String, Object> map = new HashMap<>();
        map.put("platformId", 3);//商家id
        map.put("pageNo", 1);
        map.put("pageSize", 1);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        } else {
            map.put("longitude", 0);
            map.put("latitude", 0);
        }
        map.put("modeType", 1);
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate");
        map.put("showProduct", 1);
        map.put("ignoreDelivery", 1);
        map.put("channelCode", -1);
        map.put("storeId", mStoreId);
        map.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    searchList();
                    getCommentList(searchResult, false);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取商品的价格
     *
     * @param searchResult
     */
    @SuppressLint("CheckResult")
    private void getShopPrice(NewServiceShopGoodBean searchResult) {
        if (searchResult.getData() == null || searchResult.getData().getProductList() == null || searchResult.getData().getProductList().size() == 0) {
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        try {
            List<GoodsSearchBean.ProductList> productList = searchResult.getData().getProductList();
            int size = productList.size();
            for (int i = 0; i < size; i++) {
                stringBuilder.append(productList.get(i).getMpId());
                if (i != size - 1) {
                    stringBuilder.append(",");
                }
            }
        } catch (Exception e) {
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(stringBuilder.toString(), "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodsSearchBean.ProductList> productList = searchResult.getData().getProductList();
                    int size = productList.size();
                    for (int i = 0; i < size; i++) {
                        GoodsSearchBean.ProductList productList1 = productList.get(i);
                        for (int n = 0; n < size; n++) {
                            DetailPriceBean.Plist plist1 = result.getPlist().get(n);
                            if (plist1.getMpId() == productList1.getMpId()) {
                                productList1.setPrice(plist1.getAvailablePrice());
                                productList1.setMarketPrice(plist1.getMarketPrice());
                                productList1.setOriginalPrice(plist1.getOriginalPrice());
                                productList1.setPromotionIcon(plist1.getPromotionIcon());
                                break;
                            }
                        }
                    }
                    if (null != searchResult.getData().getProductList() && searchResult.getData().getProductList().size() > 0) {
                        mAdapter.notifyShopData(searchResult.getData().getProductList());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    List<GoodsSearchBean.ProductList> allProductList;//全部商品
    List<GoodsSearchBean.ProductList> surplusProductList;//剩余商品（超过50个商品，分批查价格）
    /**
     * 获取商品的价格
     */
    @SuppressLint("CheckResult")
    private void getShopPriceMore(List<GoodsSearchBean.ProductList> productList) {
        final boolean isMoreThan50;
        if (productList == null || productList.isEmpty()) {
            return;
        }
        List<GoodsSearchBean.ProductList> currentRequestProductList = new ArrayList<>();
        StringBuilder stringBuilder = new StringBuilder();
        try {
            int size = productList.size();
            if(size > 50){
                currentRequestProductList = productList.subList(0,50);
                surplusProductList = productList.subList(50,productList.size());
                size = 50;
                isMoreThan50 = true;
            }else {
                currentRequestProductList = productList;
                size = productList.size();
                isMoreThan50 = false;
            }
            for (int i = 0; i < size; i++) {
                stringBuilder.append(currentRequestProductList.get(i).getMpId());
                if (i != size - 1) {
                    stringBuilder.append(",");
                }
            }
        } catch (Exception e) {
            return;
        }
        List<GoodsSearchBean.ProductList> finalCurrentRequestProductList = currentRequestProductList;
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(stringBuilder.toString(), "3",SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    int size = finalCurrentRequestProductList.size();
                    for (int i = 0; i < size; i++) {
                        GoodsSearchBean.ProductList productList1 = finalCurrentRequestProductList.get(i);
                        for (int n = 0; n < size; n++) {
                            DetailPriceBean.Plist plist1 = result.getPlist().get(n);
                            if (plist1.getMpId() == productList1.getMpId()) {
                                productList1.setPrice(plist1.getAvailablePrice());
                                productList1.setMarketPrice(plist1.getMarketPrice());
                                productList1.setOriginalPrice(plist1.getOriginalPrice());
                                productList1.setPromotionIcon(plist1.getPromotionIcon());
                                break;
                            }
                        }
                    }
                    if(isMoreThan50){
                        getShopPriceMore(surplusProductList);
                    }else {
                        if (null != allProductList && allProductList.size() > 0) {
                            mAdapter.notifyShopData(allProductList);
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取评论列表
     *
     * @param searchResult
     */
    private void getCommentList(ShopSearchBean searchResult, boolean loadMore) {
        if (!loadMore) mShopGoodsData = searchResult;
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getServiceShopComment("2100001", mCurNum + "", "3", "0", "0", userId, "3", "4", mStoreId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    mLoadingMore = false;
                    setBottomData(searchResult, result);
                }, throwable -> {
                    hideLoading();
                    mLoadingMore = false;
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setBottomData(ShopSearchBean searchResult, ShopCommentBean result) {
        try {
            if (null != searchResult) {
                ShopBean shopBean = searchResult.getDataList().get(0);
                tvShopAddress.setText(shopBean.getAddress());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (null == mAdapter) {
            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
            rcList.setLayoutManager(linearLayoutManager);
            rcList.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (NewServiceShopDetailFragment.this.isDetached() || NewServiceShopDetailFragment.this.isRemoving())
                        return;
                    NewServiceShopDetailAdapter adapter = (NewServiceShopDetailAdapter) recyclerView.getAdapter();
                    int count = adapter.getShopCount();
                    if (linearLayoutManager.findFirstVisibleItemPosition() > count) {
                        tvChildTitle.setText("评价(" + adapter.getTotalComment() + ")");
                        tvSeeAll.setVisibility(View.VISIBLE);
                        mInnerTabLy.setCurrentTab(1);
                    } else {
                        tvChildTitle.setText("到店优惠");
                        tvSeeAll.setVisibility(View.GONE);
                        mInnerTabLy.setCurrentTab(0);
                    }
                }
            });
            mAdapter = new NewServiceShopDetailAdapter(this);
            rcList.setAdapter(mAdapter);

            mAdapter.setGotoOnClick(new NewServiceShopDetailAdapter.GotoOnClick() {
                @Override
                public void gotoOnClick(String url) {
                    start(LookBigImgFragment.newInstance(url));
                }
            });
            //需要上拉加载更多就把这行打开
//            rcList.setOnScrollListener(mOnRecycleViewScrollListener);
        }
        if (mCurNum == 1) {
            if (null != result.getData() && null != result.getData().getMpcList() && null != result.getData().getMpcList().getListObj()) {
                mAdapter.notifyCommentData(result.getData().getMpcList().getListObj(), result.getData().getRatingUserCount());
            }
        } else {
            if (null != result.getData() && null != result.getData().getMpcList() && null != result.getData().getMpcList().getListObj()) {
                mAdapter.addCommentData(result.getData().getMpcList().getListObj(), result.getData().getRatingUserCount());
            }
        }

    }

    /**
     * 设置页面数据
     *
     * @param restut
     */
    private void setPageTopData(ShopDetailBean restut) {
        tvTitle.setText(restut.getData().getDepartmentName());

        if (!TextUtils.isEmpty(restut.getData().getDetailAddress())) {
            tvShopAddress.setText(restut.getData().getDetailAddress());
        }
        ShopDetailBean.DataBean data = restut.getData();
        tvContractService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //联系商家tab点击
                if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
                    doContractMerchant(telPhone1);
                } else if (connectBeans.size() > 1) {
                    ConnectPop connectPop = new ConnectPop(NewServiceShopDetailFragment.this);
                    connectPop.setData(connectBeans);
                    connectPop.showPopupWindow();
                }
            }
        });
        tvShopAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startMapNav(data.getDetailAddress(), data.getLatitude(), data.getLongitude());
            }
        });
        lyShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AccountHelper.getInstance().doLoginIfNeed(NewServiceShopDetailFragment.this, (currentFragment) -> {
                    if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                        getShareInfo();
                    } else {
                        getPlaybillBitmap();
                    }
                });
            }
        });
        ImageLoaderUtil.displayImage(ivShopLogo, data.getLogoUrl());
        storeLogo = data.getLogoUrl();
        llTopHolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getShopInfo(restut);
            }
        });
        lyRating.setRating(TextUtils.isEmpty(data.getMerchantRate()) ? 0.0f : Float.parseFloat(data.getMerchantRate()));
        tvShopName.setText(data.getDepartmentName());
        storeName = data.getDepartmentName();
        tvScore.setText(TextUtils.isEmpty(data.getMerchantRate()) ? "0.0分" : data.getMerchantRate() + "分");

        String[] tags = data.getTags();
        String shopGuideTitle = data.getShopGuideTitle();
        String shopGuideContent = data.getShopGuideContent();
        if(tags == null || tags.length == 0){
            rv_label.setVisibility(View.GONE);
        }else {
            ll_rating.setVisibility(View.GONE);
            List<String> labels = new ArrayList<>();
            labels = Arrays.asList(tags);
            labelItemAdapter.setNewData(labels);
        }
        if(!StringUtil.isEmpty(shopGuideTitle)){
            tv_shop_guide_title.setText(shopGuideTitle);
        }
        if(!StringUtil.isEmpty(shopGuideContent)){
            tv_shop_guide.setText(shopGuideContent);
        }
        if(!StringUtil.isEmpty(shopGuideTitle) || !StringUtil.isEmpty(shopGuideContent)){
            ll_shop_guide.setVisibility(View.VISIBLE);
        }


        /*if (TextUtils.isEmpty(data.getConsumptionPerPerson())) {
            tvAveragePrice.setVisibility(View.GONE);
        } else {
            tvAveragePrice.setText("¥" + formatPrice(data.getConsumptionPerPerson()) + " /人");
        }*/
//        设置营业时间
        setShopOpenTime(restut);

        if (data.getOfflineSwitch() == 0) {
            lyPaymentBill.setVisibility(View.GONE);
            discountDesc.setVisibility(View.GONE);
        } else {
            lyPaymentBill.setVisibility(View.VISIBLE);
            lyPaymentBill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AccountHelper.getInstance().doLoginIfNeed(NewServiceShopDetailFragment.this, (currentFragment) -> {
                        start(NewServiceShopPaymentFragment.newInstance(mStoreId));
                    });
                }
            });
            discountDesc.setVisibility(View.VISIBLE);
            if (TextUtils.isEmpty(data.getPromTag())) {
                discountDesc.setVisibility(View.GONE);
            } else {
                discountDesc.setVisibility(View.VISIBLE);
                discountDesc.setText(data.getPromTag());
            }
        }
    }

    /**
     * 设置店铺营业时间
     *
     * @param restut
     */
    private void setShopOpenTime(ShopDetailBean restut) {
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = restut.getData().getStoreCalendarVOList();
        if (null != storeCalendarVOList && storeCalendarVOList.size() > 0) {
            if (storeCalendarVOList.size() == 1) {
                ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
                StringBuilder time = new StringBuilder();
                String beginTime = storeCalendarVOListBean.getEffectiveTimeList().get(0).getBeginTime();
                String endTime = storeCalendarVOListBean.getEffectiveTimeList().get(0).getEndTime();
                time.append("每日 ").append(beginTime.substring(0,beginTime.lastIndexOf(":"))).append("-").append(endTime.substring(0,beginTime.lastIndexOf(":")));
                if (storeCalendarVOListBean.getEffectiveTimeList().size() == 2) {
                    String beginTime2 = storeCalendarVOListBean.getEffectiveTimeList().get(1).getBeginTime();
                    String endTime2 = storeCalendarVOListBean.getEffectiveTimeList().get(1).getEndTime();
                    time.append("\n        ").append(beginTime2.substring(0,beginTime.lastIndexOf(":"))).append("-").append(endTime2.substring(0,beginTime.lastIndexOf(":")));
                }
                tvBusinessHours.setText(time.toString());
            } else {
                StringBuilder time1 = new StringBuilder();
                if (storeCalendarVOList.get(0).getType() == 3 || storeCalendarVOList.get(0).getEffectiveTimeList().get(0) == null) {
                    time1.append("周一 ").append("歇业");
                } else {
                    time1.append("周一 ").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(0).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(1).getType() == 3 || storeCalendarVOList.get(1).getEffectiveTimeList().get(0) == null) {
                    time1.append("周二 ").append("歇业");
                } else {
                    time1.append("周二 ").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(1).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(2).getType() == 3 || storeCalendarVOList.get(2).getEffectiveTimeList().get(0) == null) {
                    time1.append("周三 ").append("歇业");
                } else {
                    time1.append("周三 ").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(2).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(3).getType() == 3 || storeCalendarVOList.get(3).getEffectiveTimeList().get(0) == null) {
                    time1.append("周四 ").append("歇业");
                } else {
                    time1.append("周四 ").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(3).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(4).getType() == 3 || storeCalendarVOList.get(4).getEffectiveTimeList().get(0) == null) {
                    time1.append("周五 ").append("歇业");
                } else {
                    time1.append("周五 ").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(4).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(5).getType() == 3 || storeCalendarVOList.get(5).getEffectiveTimeList().get(0) == null) {
                    time1.append("周六 ").append("歇业");
                } else {
                    time1.append("周六 ").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(5).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(6).getType() == 3 || storeCalendarVOList.get(6).getEffectiveTimeList().get(0) == null) {
                    time1.append("周日 ").append("歇业");
                } else {
                    time1.append("周日 ").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(0).getEndTime());
                    if (storeCalendarVOList.get(6).getEffectiveTimeList().size() == 2) {
                        time1.append("\n        ").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(1).getBeginTime()).append("-").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(1).getEndTime());
                    }
                }
                tvBusinessHours.setText(time1.toString());
            }
        } else {
            tvBusinessHours.setText("未营业");
        }
    }

    /**
     * 显示店铺详情
     *
     * @param shopDetailBean
     */
    private void getShopInfo(ShopDetailBean shopDetailBean) {
        showLoading();
        RequestBody requestBody = RequestBody.create(MediaType.parse("text/plain"), mStoreId);
        RetrofitClient.getInstance().getNewApiService()
                .getShopInfo(requestBody)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    showShopInfoPop(result, shopDetailBean);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });


    }

    /**
     * 显示店铺信息
     *
     * @param result
     * @param shopDetailBean
     */
    private void showShopInfoPop(ServiceShopInfoBean result, ShopDetailBean shopDetailBean) {
        ServiceShopDetailPop quickNavPopup = new ServiceShopDetailPop(NewServiceShopDetailFragment.this, result, shopDetailBean, mShopGoodsData);
        quickNavPopup.showPopupWindow();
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

    private void getPlaybillBitmap() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("path", "pages/shopHome/pages/fuwuStore/index/index");
        options.put("scene", GroupHomeFragment.getShareCode() + "," + mStoreId);
        options.put("storeName", storeName);
        options.put("storeLogo", storeLogo);
        options.put("storeUrl", storeUrl);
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
        mShareNavPopup.setSharedImageURL(storeUrl);
        mShareNavPopup.setSharedTitle(storeName);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_SERVICE_HOME_ACTIVE, mStoreId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }

    String storeUrl;
    String storeLogo;
    String storeName;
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

    /**
     * 分享店铺
     *
     * @param shopVO
     */
    private void shareShop(ShopDetailBean.DataBean shopVO) {
        final ShareNavPopup shareNavPopup = new ShareNavPopup(getContext());

        shareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        shareNavPopup.setSharedTitle(shopVO.getMerchantName());
        shareNavPopup.setSharedContent(shopVO.getDepartmentName());
        shareNavPopup.setSharedURL(Constant.web.URL_SHOP_HOME + shopVO.getStoreId());
        shareNavPopup.setSharedImageURL(shopVO.getLogoUrl());

        shareNavPopup.showPopupWindow();
    }

    private void startMapNav(String address, float shop_latitude, float shop_longitude) {
        if (TextUtils.isEmpty(address)) {
            showToast("店铺地址不存在");
            return;
        }

        if (shop_latitude == 0 && shop_longitude == 0) {
            showToast("店铺经纬度不存在");
            return;
        }
        if (!AppUtil.openGaoDeMap(getContext(), shop_latitude, shop_longitude, address)) {
            start(H5MapFragment.getInstance(shop_latitude, shop_longitude, address));
        }
    }

    /**
     * 联系商家
     *
     * @param mobile
     */
    private void doContractMerchant(String mobile) {
        if (TextUtils.isEmpty(mobile)) {
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打" + mobile);
        promptPopup.setConfirmText("确定");
        promptPopup.withConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();

                Dexter.withActivity(getActivity())
                        .withPermission(Manifest.permission.CALL_PHONE)
                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                super.onPermissionGranted(response);

                                AppUtil.makeSafePhoneCall(getContext(), mobile);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        }, true);
        promptPopup.showPopupWindow();
    }


    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("优惠"));
        tabEntityList.add(new TabEntity("评论"));
        return tabEntityList;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_new_service_shop_detail;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_collection:
            case R.id.iv_collection:
                AccountHelper.getInstance().doLoginIfNeed(NewServiceShopDetailFragment.this, (currentFragment) -> {
                    changeCollectionState();
                });
                break;
            case R.id.tv_see_all:
            case R.id.tv_see_all_title:
                start(GoodsEvaluateFragment.newInstance("", mStoreId, ""));
                break;
            case R.id.fl_root:
                GoodsSearchBean.ProductList bean = (GoodsSearchBean.ProductList) v.getTag();
                start(GoodsDetailFragment.newInstance(bean.getMpId() + ""));
                break;
            case R.id.ll_coupon:
                showCouponList(couponsBeans);
                break;
            case R.id.rl_more_detail:
                defaultExpand();
                break;
        }
    }

    boolean isShowExpand = true;
    private void defaultExpand() {
        if (isShowExpand) {
            isExpand();
        } else {
            isNoExpand();
        }
        isShowExpand = !isShowExpand;
    }

    private void isExpand(){
        tv_time_title.setVisibility(View.VISIBLE);
        tv_address_title.setVisibility(View.VISIBLE);
        tv_shop_guide_title.setVisibility(View.VISIBLE);
        iv_time.setImageResource(R.mipmap.service_time_black_icon);
        iv_shop_address.setImageResource(R.mipmap.service_address_black_icon);
        iv_guide.setImageResource(R.mipmap.service_guide_black_icon);
        more_detail.setImageResource(R.mipmap.ic_shop_up);
        tv_shop_guide.setMaxLines(100);
    }

    private void isNoExpand(){
        tv_time_title.setVisibility(View.GONE);
        tv_address_title.setVisibility(View.GONE);
        tv_shop_guide_title.setVisibility(View.GONE);
        iv_time.setImageResource(R.mipmap.service_time_tint_icon);
        iv_shop_address.setImageResource(R.mipmap.service_address_tint_icon);
        iv_guide.setImageResource(R.mipmap.service_guide_tint_icon);
        more_detail.setImageResource(R.mipmap.ic_shop_down);
        tv_shop_guide.setMaxLines(1);
    }

    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            RetrofitClient.getInstance().getNewApiService()
                    .addShopFavorite(mStoreId, "3", "3", "2100001")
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
                    .deleteShopFavorite(mStoreId, "3", "3", "2100001")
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

    List<CouponBean> couponsBeans = new ArrayList<>();
    private void getCoupon() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreCouponThemeList(mStoreId, "2100001")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    couponsBeans = result.listObj;
                    if(couponsBeans.isEmpty()){
                        ll_coupon.setVisibility(View.GONE);
                    }else {
                        ll_coupon.setVisibility(View.VISIBLE);
                        if (couponsBeans.size() > 3) {
                            couponsBeans = couponsBeans.subList(0, 3);
                        }
                        rv_coupons.setAdapter(new GlobalCouponsItemAdapter(couponsBeans));
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 显示优惠券弹窗
     *
     * @param couponsBeanList
     */
    private PeriodCouponPop couponPop;//优惠券弹窗
    private void showCouponList(List<CouponBean> couponsBeanList) {
        if (couponPop == null) {
            couponPop = new PeriodCouponPop(this, couponsBeanList);
        }
        couponPop.showPopupWindow();
    }

    class LabelItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public LabelItemAdapter(@Nullable List<String> data) {
            super(R.layout.global_header_label2, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.tv_label, item);
        }
    }
}
