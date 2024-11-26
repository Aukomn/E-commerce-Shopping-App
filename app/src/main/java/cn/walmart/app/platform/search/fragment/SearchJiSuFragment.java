package cn.walmart.app.platform.search.fragment;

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
import androidx.fragment.app.Fragment;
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
import cn.walmart.app.R;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.globalshop.GlobalShopFragment;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceNewBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.goods.bean.ShareMoneyBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.home.bean.StorePromotionBean;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.search.adapter.GridGoodsAdapter;
import cn.walmart.app.platform.search.adapter.LinearShopAdapter;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.platform.search.event.RefreshSearchResultEvent;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.CustomDrawerPopupView;
import cn.walmart.app.platform.search.widget.ShopDrawerPopupView;
import cn.walmart.app.platform.search.widget.ShopFenLeiPop;
import cn.walmart.app.platform.search.widget.SortPop;
import cn.walmart.app.service.shopdetails.fragment.NewServiceShopDetailFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.YJGEmptyView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * 搜索结果极速购展示fragment
 */
public class SearchJiSuFragment extends BaseFragment implements IGoodsCallback, OnRefreshListener, OnLoadMoreListener, LocationManager.LocationHandler {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";

    @BindView(R.id.tv_merge)
    TextView tv_merge;
    @BindView(R.id.iv_merge)
    ImageView iv_merge;
    @BindView(R.id.tv_distance)
    TextView tv_distance;
    @BindView(R.id.tv_shop)
    TextView tv_shop;
    @BindView(R.id.iv_shop)
    ImageView iv_shop;
    @BindView(R.id.ll_filter)
    LinearLayout ll_filter;
    @BindView(R.id.tv_fenlei)
    TextView tv_fenlei;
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
    GridGoodsAdapter gridGoodsAdapter;//商品列表
    LinearShopAdapter linearShopAdapter;//店铺列表

    private LinearLayoutManager linearLayoutManager;
    private StaggeredGridLayoutManager gridLayoutManager;

    public static Map<String, String> sortMap = new HashMap<>();

    static {
        sortMap.put("10", "interation");
        sortMap.put("12", "interation");
        sortMap.put("15", "volume4sale_desc");
        sortMap.put("16", "positive_rate_desc");
        sortMap.put("14", "per_consume_desc");
        sortMap.put("23", "per_consume_asc");
    }

    /**
     * 排序方式
     * "10","综合",
     * "12", "最新发布",
     * "13","价格从低到高",
     * "14", "价格从高到低",
     * "15", "销量从高到低",
     * "16", "评分从高到低",
     * "17","评论数量从高到低",
     * "23","积分价格从低到高",
     * "24", "积分价格从高到低"
     */
    private String sortType = "10";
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
    private String shopSortType = "interation";

    private int page = 1;

    private SortPop sortPop;
    private LatLng latLng;

    private CustomDrawerPopupView drawerPopupView;
    private ShopDrawerPopupView shopDrawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();
    private String distributionCodes;
    private String customFieldCompares;
    private ShopFenLeiPop shopFenLeiPop;
    private List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult;
    private long classifyId;

    // 搜索类型
    private String navCategoryIds = "";
    // 搜索字段
    private String mKeyword = "";

    @OnClick({R.id.ll_merge, R.id.tv_distance, R.id.ll_shop, R.id.ll_filter, R.id.tv_fenlei,R.id.iv_top,R.id.iv_cart})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_top:
                //回到顶部
                recyclerView.scrollToPosition(0);
                break;
            case R.id.iv_cart:
                //进入购物车
                ((SupportFragment)getParentFragment()).start(CartContainerFragment.newInstance());
                break;
            case R.id.ll_merge:
                //综合
                showPop();
                break;
            case R.id.tv_fenlei:
                //显示分类弹窗
                showFenLeiPop();
                break;
            case R.id.tv_distance:
                //距离
                LocationManager.getInstance().fetchAddress(new LocationManager.LocationPermissionHandler() {
                    @Override
                    public Fragment getFragment() {
                        return SearchJiSuFragment.this;
                    }
                });

                break;
            case R.id.ll_shop:
                //切换视图
                changePreView();
                break;
            case R.id.ll_filter:
                //筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(recyclerView.getAdapter() == linearShopAdapter ? shopDrawerPopupView : drawerPopupView)
                        .show();
                break;
            default:
                break;
        }
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
//        getShopcarInfo();
        updateCartCount();
    }

    /**
     * 接口请求 - 购物车列表
     */
    /*@SuppressLint("CheckResult")
    private void getShopcarInfo() {

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "2100001");

        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }

        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            options.put("sessionId", sessionId);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    // 设置数据
                    int count = 0;
                    try {
                        count = result.getSummary().getTotalNum();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
//                    for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
//                        for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
//                            for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                count += productList.getNum();
//                            }
//                        }
//                    }
                    tv_cart_badge.setText(String.valueOf(count));
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }*/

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

    public static SearchJiSuFragment newInstance(String keyword) {
        return newInstance("", keyword);
    }

    public static SearchJiSuFragment newInstance(String navCategoryIds, String keyword) {
        SearchJiSuFragment fragment = new SearchJiSuFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[]
            grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, LocationManager.getInstance());
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
        mKeyword = getArguments().getString(EXTRA_KEY_WORD);

        linearShopAdapter = new LinearShopAdapter(null);
        linearShopAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        linearShopAdapter.setGoodsCallback(this);

        int screenWidth = ScreenUtils.getScreenWidth();
        int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
        gridGoodsAdapter = new GridGoodsAdapter(null, itemWidth);
        gridGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        gridGoodsAdapter.setGoodsCallback(this);

        initPop();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_speed;
    }

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        linearLayoutManager = new LinearLayoutManager(getContext());
        gridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(linearShopAdapter);
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);
        LocationManager.getInstance().addLocationHandler(this);
        drawerPopupView = new CustomDrawerPopupView(getContext());
        drawerPopupView.setOnConfirmListener(new CustomDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(Map<String, String> map) {
                filterMap = map;
                getList();
            }
        });
        shopDrawerPopupView = new ShopDrawerPopupView(getContext());
        shopDrawerPopupView.setOnConfirmListener(new ShopDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(boolean isDaoJia, boolean isZiTi, boolean isXiaoLiang, boolean is4Star, String min, String max) {
                distributionCodes = isDaoJia ? "23" : "";
                distributionCodes = isZiTi ? distributionCodes + ",24" : distributionCodes;
                shopSortType = isXiaoLiang ? "volume4sale_desc" : shopSortType;
                customFieldCompares = "{\"fieldName\": \"merchantRate\",\"minValue\":4}";
            }
        });

        //监听滑动的距离，判断"滑动到顶部"的按钮是否显示
        //列表布局和橱窗布局的判断方法不同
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
//        getList();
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
     * 切换视图
     */
    private void changePreView() {
        if (recyclerView.getAdapter() == gridGoodsAdapter) {
//            iv_shop.setImageResource(R.mipmap.icon_linear);
            tv_shop.setText("商品");
            recyclerView.setLayoutManager(linearLayoutManager);
            recyclerView.setAdapter(linearShopAdapter);
            getShopList();
        } else {
            tv_shop.setText("店铺");
//            iv_shop.setImageResource(R.mipmap.grid_item_icon);
            recyclerView.setLayoutManager(gridLayoutManager);
            recyclerView.setAdapter(gridGoodsAdapter);
            getList();
        }
    }

    /**
     * 综合排序弹窗
     */
    private void showPop() {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(tv_merge);
//        ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
//                .setDuration(400)
//                .start();
    }

    /**
     * 获取店铺列表
     * 入参事例：
     * http://mb2c.lsyj.branch.oudianyun.com/search/rest/searchShopList?
     * platformId=3
     * &longitude=116.00146&
     * latitude=29.70548&
     * pageNum=1&
     * pageSize=10&
     * modeType=1&
     * showProduct=1&
     * returnCustomFields=operateType,merchantFlag,operateType,typeOfOperation,merchantRate&ignoreDelivery=1&
     * channelCode=-1
     * companyId=2100001
     * keyword=%E9%80%97%E5%BD%A4
     */
    private void getShopList() {

        Map<String, Object> map = new HashMap<>();
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        map.put("companyId", "2100001");
        map.put("sortType", shopSortType);
        map.put("modeType", "1");
        map.put("pageNum", page);
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        map.put("channelCode", "-1");
        map.put("showProduct", "1");
        map.put("keyword", mKeyword);
        map.put("guid", userId);
        map.put("queryCustomFields[operateType]", "0");
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        if (!TextUtils.isEmpty(distributionCodes)) {
            map.put("distributionCodes", distributionCodes);
        }
        if (!TextUtils.isEmpty(customFieldCompares)) {
            map.put("customFieldCompares", customFieldCompares);
        }

        if (classifyId > 0) {
            if (map.containsKey("navCategoryIds")) {
                String navCategoryIds = (String) map.get("navCategoryIds");
                if (TextUtils.isEmpty(navCategoryIds)) {
                    navCategoryIds = String.valueOf(classifyId);
                } else {
                    navCategoryIds = navCategoryIds + "," + classifyId;
                }
                map.put("navCategoryIds", navCategoryIds);
            } else {
                map.put("navCategoryIds", classifyId);
            }
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    refreshLayout.finishRefresh();//完成刷新
                    refreshLayout.finishLoadMore();

                    List<ShopBean> itemList = searchResult.getDataList();
                    if (itemList == null || itemList.isEmpty()) {
                        if (page == 1) {
                            linearShopAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(false);
                    } else {
                        refreshLayout.setEnableLoadMore(true);
                    }
                    if (page == 1) {
                        linearShopAdapter.setNewData(itemList);
                    } else {
                        linearShopAdapter.addData(itemList);
                    }

                    for (ShopBean shopBean : itemList) {
                        getShopItemPriceList(shopBean.getProductList());
                    }

                    queryStorePromotionTagsMap(itemList);
                    couponThemeListMap(itemList);
                    getStoreState1(itemList);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取店铺状态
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
                                //店铺状态
                                proList.setStoreStatus(shopStateBean.getStoreState() ? 1 : 0);
                            }
                        }
                    }
                    linearShopAdapter.notifyDataSetChanged();
                }, throwable -> {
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
                    linearShopAdapter.notifyDataSetChanged();
//                    setMultiItem(helper, listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取促销标签
     * @param listObj
     */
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
                    linearShopAdapter.notifyDataSetChanged();
                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 商品搜索
     */
    private void getList() {
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("pageNo", page);
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        map.put("isAllChannel", "1");
        map.put("keyword", mKeyword);
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        // queryCustomFields[operateType]: 0到家 3优选 2全球购
        map.put("queryCustomFields[operateType]", "0");
//        map.put("navCategoryIds", navCategoryIds);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        //筛选相关参数
        for (String key : filterMap.keySet()) {
            String value = filterMap.get(key);
            if (!TextUtils.isEmpty(value)) {
                map.put(key, value);
            }
        }

        if (classifyId > 0) {
            if (map.containsKey("navCategoryIds")) {
                String navCategoryIds = (String) map.get("navCategoryIds");
                if (TextUtils.isEmpty(navCategoryIds)) {
                    navCategoryIds = String.valueOf(classifyId);
                } else {
                    navCategoryIds = navCategoryIds + "," + classifyId;
                }
                map.put("navCategoryIds", navCategoryIds);
            } else {
                map.put("navCategoryIds", classifyId);
            }
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {

                    List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
                    if (itemList == null || itemList.isEmpty()) {
                        if (page == 1) {
                            gridGoodsAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(false);
                        refreshLayout.finishRefresh();//完成刷新
                        refreshLayout.finishLoadMore();
                    } else {
                        refreshLayout.setEnableLoadMore(true);
                    }
//                    refreshLayout.finishRefresh();//完成刷新
//                    refreshLayout.finishLoadMore();
//                    if (page == 1) {
//                        gridGoodsAdapter.setNewData(itemList);
//                    } else {
//                        gridGoodsAdapter.addData(itemList);
//                    }
                    navCategoryTreeResult = searchResult.getNavCategoryTreeResult();
                    sortPop.setData(searchResult.getSortByList());
                    getPriceList(itemList);
                    getStoreState(itemList);
                    drawerPopupView.setData(searchResult, false);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });
    }

    /**
     * 商品搜索时获取店铺状态
     * @param productList
     */
    private void getStoreState(List<GoodsSearchBean.ProductList> productList) {

        ArrayList<String> storeList = new ArrayList<>();
        Map<String, Object> options = new HashMap<>();
        for (GoodsSearchBean.ProductList list : productList) {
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
                    for (GoodsSearchBean.ProductList proList : productList) {
                        for (ShopStateBean shopStateBean : result) {
                            if (shopStateBean.getStoreId() == proList.getStoreId()) {
                                //商铺状态
                                proList.setStoreStatus(shopStateBean.getStoreState() ? "1" : "0");
                            }
                        }
                    }
                    recyclerView.getAdapter().notifyDataSetChanged();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 通过id获取价格相关
     *
     * @param itemList
     */
    private void getShopItemPriceList(List<GoodsSearchBean.ProductList> itemList) {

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
                    linearShopAdapter.notifyDataSetChanged();
                }, throwable -> {
                    hideLoading();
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
                                product.setStockNum(price.getStockNum());
                                if (price.getPromotionIcon() != null) {
                                    for (PromotionIcon icon : price.getPromotionIcon()) {
                                        if (icon.getPromotionType() == 2900) {
                                            //联盛团
                                            product.setLianSheng(true);
                                            getCheckCaptain(icon.getPromotionId(), product.getCode(), mpId, itemList);
                                        }
                                    }
                                    //促销活动
                                    product.setPromotionIcon(price.getPromotionIcon());
                                }
                                if (price.getTypeOfOperation() != null) {
                                    //标签
                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
                                }
                            }
                        }
                    }
                    getDistanceList(itemList);
                }, throwable -> {
                    hideLoading();
                    getDistanceList(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 检查是否是团长
     */
    private void getCheckCaptain(String promotionId, String codes, long mpId, List<GoodsSearchBean.ProductList> itemList) {

        RetrofitClient.getInstance().getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
//                    Log.v("adsdaa", "==" + checkCaptainBean.getData());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                    if (!TextUtils.isEmpty(checkCaptainBean.getData().getId())) {
                        //是团长
                        getShareMoney(promotionId, codes, mpId, itemList);
                    } else {
                        //不是团长
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 分享赚钱
     *
     * @param promotionId
     * @param codes
     * @param mpId
     * @param itemList
     */
    private void getShareMoney(String promotionId, String codes, long mpId, List<GoodsSearchBean.ProductList> itemList) {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        List<String> codeList = new ArrayList<>();
        codeList.add(codes);
        options.put("hermesId", promotionId);
        options.put("codes", codeList);
        options.put("companyId", "2100001");
//        {"hermesId":"2107060000007359","codes":["tpnhsgdlyq","2106200000003682","dkhfsr","2106200000003820","2021061503"],"companyId":2100001}

        RetrofitClient.getInstance().getNewApiService()
                .getShareMoney(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(action -> {
                    if (action != null && !action.isEmpty()) {
                        ShareMoneyBean moneyBean = action.get(0);
                        if (moneyBean != null && moneyBean.amount > 0) {
//                            int m = (int) moneyBean.amount;
                            for (GoodsSearchBean.ProductList productList : itemList) {
                                if (productList.getCode() == moneyBean.code) {
                                    //分享赚钱
                                    productList.setSharePrice(moneyBean.amount);
                                }
                            }
                            gridGoodsAdapter.notifyDataSetChanged();
                        }
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取距离
     * @param itemList
     */
    private void getDistanceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add(String.valueOf(product.getMpId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", itemIds);
        options.put("companyId", "2100001");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("customerLongitude", latLng.longitude);
            options.put("customerLatitude", latLng.latitude);
        }
        options.put("guid", "t1624675607801");
        RetrofitClient.getInstance().getNewApiService()
                .getDistanceList(options)
//                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
//                    for (GoodsSearchBean.ProductList product : itemList) {
//                        for (DistanceBean bean : result) {
//                            if (product.getMpId() == bean.getMpId()) {
//                                product.setDistance(bean.getDistance() + "");
//                            }
//                        }
//                    }

                    setdata(itemList);
                }, throwable -> {
                    hideLoading();
                    setdata(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setdata(List<GoodsSearchBean.ProductList> itemList) {
        refreshLayout.finishRefresh();//完成刷新
        refreshLayout.finishLoadMore();
        if (page == 1) {
            gridGoodsAdapter.setNewData(itemList);
        } else {
            gridGoodsAdapter.addData(itemList);
        }
    }

    private void initPop() {
        sortPop = new SortPop(getContext());
        sortPop.setAlignBackground(true);
        sortPop.setCurType(sortType);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    String sortTypeCode = ((GoodsSearchBean.SortByList) item).getSortTypeCode();
                    if (!TextUtils.isEmpty(sortTypeCode) && !sortType.equals(sortTypeCode)) {
                        sortType = sortTypeCode;
                        if (sortMap.containsKey(sortType)) {
                            shopSortType = sortMap.get(sortType);
                        } else {
                            shopSortType = "interation";
                        }
                        latLng = null;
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
     * 排序方式
     * "10","综合",
     * "12", "最新发布",
     * "13","价格从低到高",
     * "14", "价格从高到低",
     * "15", "销量从高到低",
     * "16", "评分从高到低",
     * "17","评论数量从高到低",
     * "23","积分价格从低到高",
     * "24", "积分价格从高到低"
     */
    private void setMergeUI() {
        if ("10".equals(sortType)){
            tv_merge.setText("综合");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("12".equals(sortType)){
            tv_merge.setText("最新");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }else if ("13".equals(sortType)){
            tv_merge.setText("价格");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                    .setDuration(400)
                    .start();
        }else if ("14".equals(sortType)){
            tv_merge.setText("价格");
            ObjectAnimator.ofFloat(iv_merge, "rotation",  180f,0f)
                    .setDuration(400)
                    .start();
        }else if ("15".equals(sortType)){
            tv_merge.setText("销量");
            ObjectAnimator.ofFloat(iv_merge, "rotation",  180f,0f)
                    .setDuration(400)
                    .start();
        }else if ("16".equals(sortType)){
            tv_merge.setText("评分");
            ObjectAnimator.ofFloat(iv_merge, "rotation",  180f,0f)
                    .setDuration(400)
                    .start();
        }else{
            tv_merge.setText("综合");
            ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                    .setDuration(400)
                    .start();
        }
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

    /**
     * 下拉刷新
     * @param refreshLayout
     */
    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        page = 1;
        if (recyclerView.getAdapter() == linearShopAdapter) {
            getShopList();
        } else {
            getList();
        }

    }

    /**
     * 上拉加载
     * @param refreshLayout
     */
    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        page++;
        if (recyclerView.getAdapter() == linearShopAdapter) {
            getShopList();
        } else {
            getList();
        }
    }

    /**
     * 进入详情页
     *
     * @param
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
        ToastUtil.alert(getContext(), "进入详情页");
//        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
        GoodsDetailActivity.startActivity(getContext(), String.valueOf(data.getMpId()));
    }

    /**
     * 加入购物车并进入详情
     *
     * @param data
     */
    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
//        ToastUtil.alert(getContext(),"加入购物车并进入详情");
//        addCart(this, String.valueOf(data.getMpId()));
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    addCart(this, String.valueOf(data.getMpId()),data);
                } else {
                    // 多规格则进入商品详情页
                    if (data != null && data.getNewTypeOfOperation() != null) {
                        switch (data.getNewTypeOfOperation().getOperateType()) {
                            case 0: // 到家商家
                                if(data.getInStoreFlag() == 0){
                                    ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId()), data));
                                }else if(data.getInStoreFlag() == 1){
                                    ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(),data.getStoreId(),data));
                                }
                                break;
                            default:
//                                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                                GoodsDetailActivity.startActivity(getContext(), String.valueOf(data.getMpId()));
                                break;
                        }
                    } else {
//                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                        GoodsDetailActivity.startActivity(getContext(), String.valueOf(data.getMpId()));
                    }
                }
            }
        });
    }

    /**
     * 按类型跳转店铺详情
     */
    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {
        if (data != null && data.getNewTypeOfOperation() != null) {
            switch (data.getNewTypeOfOperation().getOperateType()) {
                case 0: // 到家商家
                    if(data.getInStoreFlag() == 0){
                        ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                    }else if(data.getInStoreFlag() == 1){
                        ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(),data.getStoreId()));
                    }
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
    public void addCart(BaseFragment fragment, String mapId, GoodsSearchBean.ProductList data) {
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
                        if (data != null && data.getNewTypeOfOperation() != null) {
                            switch (data.getNewTypeOfOperation().getOperateType()) {
                                case 0: // 到家商家
                                    if(data.getInStoreFlag() == 0){
                                        ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                                    }else if(data.getInStoreFlag() == 1){
                                        ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(),data.getStoreId()));
                                    }
                                    break;
                            }
                        }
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

    @Override
    public void onLocationManagerAddressChange() {
        latLng = ShareInfo.getInstance().getLatLng();
        sortType = "15";
        sortPop.setCurType(sortType);
        changeSortUI(false);
        onRefresh(null);
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {
        latLng = ShareInfo.getInstance().getLatLng();
        sortType = "15";
        sortPop.setCurType(sortType);
        changeSortUI(false);
        onRefresh(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
    }

    /**
     * 父fragment重新执行搜索
     * @param event
     */
    @Subscribe
    public void refreshSearchResultEvent(RefreshSearchResultEvent event){
        this.mKeyword = event.key;
        page = 1;
        if (recyclerView.getAdapter() == linearShopAdapter) {
            getShopList();
        } else {
            getList();
        }
    }
}
