package com.yijiago.ecstore.platform.search.fragment;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartContainerFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StoreModuleDataBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.search.adapter.LinearShopAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.event.RefreshSearchResultEvent;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.platform.search.widget.ShopFenLeiPop;
import com.yijiago.ecstore.platform.search.widget.ShopLocationPop;
import com.yijiago.ecstore.platform.search.widget.SortPop;
import com.yijiago.ecstore.platform.search.widget.YouXuanDrawerPopupView;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * 搜索结果极速购展示fragment
 */
public class SearchYouXuanFragment extends BaseFragment implements IGoodsCallback, OnRefreshListener, OnLoadMoreListener {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";

    @BindView(R.id.tv_merge)
    TextView tv_merge;
    @BindView(R.id.iv_merge)
    ImageView iv_merge;
    @BindView(R.id.tv_fenlei)
    TextView tv_fenlei;
    @BindView(R.id.tv_near)
    TextView tv_near;
    @BindView(R.id.ll_filter)
    LinearLayout ll_filter;
    @BindView(R.id.ll_shop)
    LinearLayout ll_shop;
    @BindView(R.id.iv_cart)
    ImageView iv_cart;
    @BindView(R.id.tv_cart_badge)
    BadgeValueTextView tv_cart_badge;
    @BindView(R.id.iv_top)
    ImageView iv_top;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.rv_goods_list)
    RecyclerView recyclerView;
    LinearShopAdapter linearGoodsAdapter;//商铺列表

    private LinearLayoutManager linearLayoutManager;

    /**
     * 排序条件，
     * interation默认，
     * volume4sale_desc销量从高到低，
     * positive_rate_desc评分从高到低，
     * distance距离，
     * min_price_asc起送价从低到高，
     * per_consume_desc人均消费从高到低，
     * per_consume_asc人均消费从低到高，
     * distribution_price_asc 配送费从低到高
     */
    private String sortType = "interation";
    private int page = 1;

    private SortPop sortPop;

    private YouXuanDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();
    private long classifyId;
    private ShopFenLeiPop shopFenLeiPop;
    private ShopLocationPop shopLocationPop;
    private List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult;
    private List<GoodsSearchBean.NavCategoryTreeResult> districTreeResule;
    private String areaRange;
    private long districtId;

    // 搜索类型
    private String navCategoryIds = "";
    // 搜索字段
    private String mKeyword = "";

    @OnClick({R.id.ll_merge, R.id.tv_fenlei, R.id.ll_shop, R.id.ll_filter,R.id.iv_top,R.id.iv_cart})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_top:
                //滑动到顶部
                recyclerView.scrollToPosition(0);
                break;
            case R.id.iv_cart:
                //购物车
                ((SupportFragment)getParentFragment()).start(CartContainerFragment.newInstance());
                break;
            case R.id.ll_merge:
                //综合
                showPop();
                break;
            case R.id.tv_fenlei:
                //分类
                showFenLeiPop();
                break;
            case R.id.ll_shop:
                //附近
                showLocationPop();
                break;
            case R.id.ll_filter:
                //筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(drawerPopupView)
                        .show();
                break;
            default:
                break;
        }
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        updateCartCount();
//        getShopcarInfo();
    }

    /**
     * 接口请求 - 购物车列表
     */
//    @SuppressLint("CheckResult")
//    private void getShopcarInfo() {
//
//        Map<String, Object> options = new HashMap<>();
//        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        options.put("v", "1.2");
//        options.put("platformId", "3");
//        options.put("companyId", "2100001");
//
//        LatLng latLng = ShareInfo.getInstance().getLatLng();
//        if (latLng != null) {
//            options.put("longitude", latLng.longitude);
//            options.put("latitude", latLng.latitude);
//        }
//
//        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
//        if (!TextUtils.isEmpty(sessionId)) {
//            options.put("sessionId", sessionId);
//        }
//
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .cartList(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    // 设置数据
//                    int count = 0;
//                    try {
//                        //购物车总数
//                        count = result.getSummary().getTotalNum();
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
////                    for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
////                        for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
////                            for (CartListBean.ProductList productList : productGroup.getProductList()) {
////                                count += productList.getNum();
////                            }
////                        }
////                    }
//                    tv_cart_badge.setText(String.valueOf(count));
//                }, throwable -> {
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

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
                        tv_cart_badge.setText(String.valueOf(o.getData()));

                    }, throwable -> {
                        Timber.i(throwable, throwable.getMessage());
                    });
        } else {
            tv_cart_badge.setText("");
        }
    }

    /**
     * 距离分类弹窗
     */
    private void showLocationPop() {
        if (shopLocationPop == null) {
            shopLocationPop = new ShopLocationPop(getContext());
            shopLocationPop.setAlignBackground(true);
            shopLocationPop.setListener(new ShopLocationPop.OnSelectListener() {
                @Override
                public void onSelect(GoodsSearchBean.Children bean) {
                    page = 1;
                    if (bean.getId() == 0) {
                        areaRange = bean.getName();
                        districtId = 0;
                    } else {
                        areaRange = "";
                        districtId = bean.getId();
                    }
//                classifyId = bean.getId();
                    getShopList();
                }
            });
            shopLocationPop.setData(districTreeResule);
        }
        shopLocationPop.showPopupWindow(ll_shop);
    }

    /**
     * 分类弹窗
     */
    private void showFenLeiPop() {
        if (shopFenLeiPop == null) {
            shopFenLeiPop = new ShopFenLeiPop(getContext());
            shopFenLeiPop.setAlignBackground(true);
            shopFenLeiPop.setListener(new ShopFenLeiPop.OnSelectListener() {
                @Override
                public void onSelect(GoodsSearchBean.Children bean) {
                    page = 1;
                    classifyId = bean.getId();
                    getShopList();
                }
            });
            shopFenLeiPop.setData(navCategoryTreeResult);
        }
        shopFenLeiPop.showPopupWindow(tv_fenlei);
    }

    public static SearchYouXuanFragment newInstance(String keyword) {
        return newInstance("", keyword);
    }

    public static SearchYouXuanFragment newInstance(String navCategoryIds, String keyword) {
        SearchYouXuanFragment fragment = new SearchYouXuanFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
        mKeyword = getArguments().getString(EXTRA_KEY_WORD);

        linearGoodsAdapter = new LinearShopAdapter(null);
        linearGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        linearGoodsAdapter.setGoodsCallback(this);

        initPop();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_youxuan;
    }

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        linearLayoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(linearGoodsAdapter);
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);
        drawerPopupView = new YouXuanDrawerPopupView(getContext());
        drawerPopupView.setOnConfirmListener(new YouXuanDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(String min, String max) {
                // TODO: 2021/6/30 价格区间
            }
        });

        //滑动监听
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            private int firstVisibleItemPosition;

            @Override
            public void onScrollStateChanged(@NonNull @NotNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull @NotNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                try {
                    RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
                    if (layoutManager instanceof LinearLayoutManager) {
                        firstVisibleItemPosition = ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition();
                    } else if (layoutManager instanceof GridLayoutManager) {
                        firstVisibleItemPosition = ((GridLayoutManager) layoutManager).findFirstVisibleItemPosition();
                    } else if (layoutManager instanceof StaggeredGridLayoutManager) {
                        StaggeredGridLayoutManager staggeredGridLayoutManager = (StaggeredGridLayoutManager) layoutManager;
                        int[] count = new int[staggeredGridLayoutManager.getSpanCount()];
                        count = staggeredGridLayoutManager.findFirstVisibleItemPositions(count);
                        firstVisibleItemPosition = findMax(count);
                    }

                    Log.e("cccc","firstVisibleItemPosition:"+firstVisibleItemPosition);
                    if (firstVisibleItemPosition >= 2){
                        iv_top.setVisibility(View.VISIBLE);
                    }else {
                        iv_top.setVisibility(View.GONE);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });


        getShopList();
    }

    /**
     * 取数组中最大值
     *
     * @param lastPositions
     * @return
     */
    private int findMax(int[] lastPositions) {
        int max = lastPositions[0];
        for (int value : lastPositions) {
            if (value > max) {
                max = value;
            }
        }

        return max;
    }

    /**
     * 综合排序弹窗
     */
    private void showPop() {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(tv_merge);
        /*ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                .setDuration(400)
                .start();*/
    }

    /**
     * 搜索商铺列表
     */
    private void getShopList() {
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("modeType", "1");
        map.put("pageNum", page);
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        map.put("channelCode", "-1");
        map.put("showProduct", "1");
        map.put("queryCustomFields[operateType]", "3");
        map.put("keyword", mKeyword);
        map.put("guid", userId);
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        if (!TextUtils.isEmpty(areaRange)) {
            map.put("areaRange", areaRange);
        }
        if (districtId > 0) {
            map.put("districtId", districtId);
        }
        if (classifyId > 0) {
            map.put("navCategoryIds", classifyId);
        }
//        if (!TextUtils.isEmpty(distributionCodes)) {
//            map.put("distributionCodes", distributionCodes);
//        }
//        if (!TextUtils.isEmpty(customFieldCompares)) {
//            map.put("customFieldCompares", customFieldCompares);
//        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    refreshLayout.finishRefresh();//完成刷新

                    List<ShopBean> itemList = searchResult.getDataList();

                    if (itemList == null || itemList.isEmpty()) {
                        refreshLayout.setEnableLoadMore(false);
                    } else {
                        refreshLayout.setEnableLoadMore(true);
                    }
                    if (page == 1) {
                        if (navCategoryTreeResult == null || navCategoryTreeResult.isEmpty()) {
                            navCategoryTreeResult = searchResult.getNavCategoryTreeResult();
                        }
                        if (districTreeResule == null || districTreeResule.isEmpty()) {
                            districTreeResule = searchResult.getDistricTreeResule();
                        }
                        linearGoodsAdapter.setNewData(itemList);
                    } else {
                        linearGoodsAdapter.addData(itemList);
                    }

                    for (ShopBean shopBean : itemList) {
                        getPriceList(shopBean.getProductList());
                    }
//                    drawerPopupView.setData(searchResult,false);
                    queryStorePromotionTagsMap(itemList);
                    couponThemeListMap(itemList);
                    getStoreState1(itemList);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取商铺状态
     * @param productList
     */
    private void getStoreState1(List<ShopBean> productList) {

        ArrayList<String> storeList = new ArrayList<>();
        Map<String, Object> options = new HashMap<>();
        for (ShopBean list : productList) {
            storeList.add(String.valueOf(list.getStoreId()));
        }
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .checkStoreTime(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (ShopBean proList : productList) {
                        for (ShopStateBean shopStateBean : result) {
                            if (shopStateBean.getStoreId() == proList.getStoreId()) {
                                proList.setStoreStatus(shopStateBean.getStoreState() ? 1 : 0);
                            }
                        }
                    }
                    linearGoodsAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 通过id获取价格相关
     *
     * @param itemList
     */
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {

        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    for (GoodsSearchBean.ProductList product : itemList) {
                        long mpId = product.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                //市场价
                                product.setMarketPrice(price.getMarketPrice());
                                product.setOriginalPrice(price.getOriginalPrice());
                                //原价
                                product.setPrice(price.getAvailablePrice());
                                //售罄状态
//                                product.setStockNum(price.getStockNum());
//                                if (price.getPromotionIcon() != null) {
//                                    for (PromotionIcon icon : price.getPromotionIcon()) {
//                                        if (icon.getPromotionType() == 2900) {
//                                            product.setLianSheng(true);
//                                            getCheckCaptain(icon.getPromotionId(), product.getCode(), mpId, itemList);
//                                        }
//                                    }
//                                    product.setPromotionIcon(price.getPromotionIcon());
//                                }
                                if (price.getTypeOfOperation() != null) {
                                    //标签
                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
                                }
                            }
                        }
                    }
                    linearGoodsAdapter.notifyDataSetChanged();
//                    getDistanceList(itemList);
                }, throwable -> {
                    hideLoading();
//                    getDistanceList(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取券标签
     * @param listObj
     */
    public void couponThemeListMap(List<ShopBean> listObj){
        ArrayList<String> storeList = new ArrayList<>();
        for (ShopBean obj : listObj) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .couponThemeListMap(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    JSONObject jsonObject = new JSONObject(result);
                    JSONObject dataJSON = jsonObject.getJSONObject("data");

                    Iterator<String> iterator = dataJSON.keys();
                    while (iterator.hasNext()) {
                        String key = iterator.next();
                        String keyJSON = dataJSON.getString(key);
                        final List<CouponItemBean> couponItemList = JsonHelper.parseJson2List(keyJSON, CouponItemBean.class);
                        for (ShopBean obj : listObj) {
                            if ((obj.getStoreId()+"").equals(key)) {
                                //优惠券
                                obj.setCouponItemList(couponItemList);
                            }
                        }
                    }
                    linearGoodsAdapter.notifyDataSetChanged();
//                    setMultiItem(helper, listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取促销标签
    public void queryStorePromotionTagsMap( List<ShopBean> listObj){
        ArrayList<String> storeList = new ArrayList<>();
        Log.v("dsdfas","storeList=="+listObj.size());
        for (ShopBean obj : listObj) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Log.v("dsdfas","storeList=="+storeList);
        Map<String, Object> options = new HashMap<>();
        options.put("storeList", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .queryStorePromotionTagsMap(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    JSONObject jsonObject = new JSONObject(result);
                    JSONObject dataJSON = jsonObject.getJSONObject("data");

                    Iterator<String> iterator = dataJSON.keys();
                    while (iterator.hasNext()) {
                        String key = iterator.next();
                        String keyJSON = dataJSON.getString(key);
                        final StorePromotionBean storePromotionBean = JsonHelper.parseJson2Obj(keyJSON, StorePromotionBean.class);
                        List<PromotionIcon> tagList = storePromotionBean.getTagList();
                        for (ShopBean obj : listObj) {
                            if ((obj.getStoreId()+"").equals(key)) {
                                //促销数据
                                obj.setPromotionIconList(tagList);
                            }
                        }
                    }
                    //setMultiItem(helper, listObj);
                    //还要查一下券
//                    couponThemeListMap(helper, listObj);
                    linearGoodsAdapter.notifyDataSetChanged();
                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 排序条件，
     * * interation默认，
     * * volume4sale_desc销量从高到低，
     * * positive_rate_desc评分从高到低，
     * * distance距离，
     * * min_price_asc起送价从低到高，
     * * per_consume_desc人均消费从高到低，
     * * per_consume_asc人均消费从低到高，
     * * distribution_price_asc 配送费从低到高
     */
    private void initPop() {
        sortPop = new SortPop(getContext());
        sortPop.setAlignBackground(true);
        sortPop.setCurType(sortType);
        List<GoodsSearchBean.SortByList> sort = new ArrayList<>();
        sort.add(new GoodsSearchBean.SortByList("interation", "综合排序"));
        sort.add(new GoodsSearchBean.SortByList("distance", "附近优先"));
        sort.add(new GoodsSearchBean.SortByList("per_consume_asc", "价格从低到高"));
        sort.add(new GoodsSearchBean.SortByList("per_consume_desc", "价格从高到低"));
        sort.add(new GoodsSearchBean.SortByList("positive_rate_desc", "评价从高到低"));
        sort.add(new GoodsSearchBean.SortByList("volume4sale_desc", "销量从高到低"));
        sortPop.setData(sort);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    String sortTypeCode = ((GoodsSearchBean.SortByList) item).getSortTypeCode();
                    if (!TextUtils.isEmpty(sortTypeCode) && !sortType.equals(sortTypeCode)) {
                        sortType = sortTypeCode;
                        onRefresh(null);
                        sortPop.setCurType(sortType);
                        changeSortUI(true);
                        setMergeUI();
                    }
                }
                sortPop.dismiss();
            }
        });
        sortPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
//                ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
//                        .setDuration(400)
//                        .start();
            }
        });
    }

    /**
     * 排序条件，
     * interation默认，
     * volume4sale_desc销量从高到低，
     * positive_rate_desc评分从高到低，
     * distance距离，
     * min_price_asc起送价从低到高，
     * per_consume_desc人均消费从高到低，
     * per_consume_asc人均消费从低到高，
     * distribution_price_asc 配送费从低到高
     */
    private void setMergeUI() {
        if ("interation".equals(sortType)){
            tv_merge.setText("综合");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("volume4sale_desc".equals(sortType)){
            tv_merge.setText("销量");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("positive_rate_desc".equals(sortType)){
            tv_merge.setText("评价");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                    .setDuration(400)
                    .start();
        }else if ("distance".equals(sortType)){
            tv_merge.setText("距离");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("per_consume_desc".equals(sortType)){
            tv_merge.setText("价格");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("per_consume_asc".equals(sortType)){
            tv_merge.setText("价格");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                    .setDuration(400)
                    .start();
        }else if ("distribution_price_asc".equals(sortType)){
            tv_merge.setText("配送");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                    .setDuration(400)
                    .start();
        }
    }

    private void changeSortUI(boolean isAll) {
        if (isAll) {
            tv_merge.setTextColor(Color.parseColor("#333333"));
            tv_merge.getPaint().setFakeBoldText(true);
            tv_fenlei.setText("分类");
            tv_fenlei.setTextColor(Color.parseColor("#666666"));
            tv_fenlei.getPaint().setFakeBoldText(false);
        } else {
            tv_merge.setTextColor(Color.parseColor("#666666"));
            tv_merge.getPaint().setFakeBoldText(false);
            tv_fenlei.setText("分类");
            tv_fenlei.setTextColor(Color.parseColor("#333333"));
            tv_fenlei.getPaint().setFakeBoldText(true);
        }
    }

    /**
     * 下拉刷新
     * @param refreshLayout
     */
    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        page = 1;
        getShopList();
    }

    /**
     * 上拉加载
     * @param refreshLayout
     */
    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        page++;
        getShopList();
    }

    /**
     * 进入详情页
     *
     * @param
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
    }

    /**
     * 加入购物车并进入详情
     *
     * @param data
     */
    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
//        ToastUtil.alert(getContext(),"加入购物车并进入详情");
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    addCart(this, String.valueOf(data.getMpId()));
                } else {
                    // 多规格则进入商品详情页
                    ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                }
            }
        });
    }

    /**
     * 进入店铺
     *
     * @param
     */
    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
        if (data != null && data.getNewTypeOfOperation() != null) {
            switch (data.getNewTypeOfOperation().getOperateType()) {
                case 0: // 到家商家
                    ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                    break;
                case 3: // 服务类商家
                    ((SupportFragment) getParentFragment()).start(NewServiceShopDetailFragment.getInstance(String.valueOf(data.getStoreId())));
                    break;
                case 1: // 实物类商家
                case 2: // 跨境购商家
                case 4: // 全平台
                    ((SupportFragment) getParentFragment()).start(GlobalShopFragment.newInstance(String.valueOf(data.getStoreId())));
                    break;
                case 5: // 联盛团
                    ((SupportFragment) getParentFragment()).start(new GroupFragment());
                    break;
                default:
                    ToastUtil.alertCenter(getContext(), "未找到对应店铺类型");
                    break;
            }
        }
    }

    /**
     * 加入购物车：
     *
     * @param fragment
     * @param mapId
     */
    @SuppressLint("CheckResult")
    public void addCart(BaseFragment fragment, String mapId) {
        fragment.showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mapId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    fragment.hideLoading();
                    if (result.getCode() == 0) {
                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
                        updateCartCount();
//                        getShopcarInfo();
//                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(mapId)));
                    } else {
                        ToastUtil.alert(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    fragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 父frgment重新执行搜索事件
     * @param event
     */
    @Subscribe
    public void refreshSearchResultEvent(RefreshSearchResultEvent event){
        this.mKeyword = event.key;
        getShopList();
    }
}
