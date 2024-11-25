package cn.walmart.app.platform.search.fragment;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;

import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.ObjectUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.category.SortType;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.globalshop.GlobalShopFragment;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceNewBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.cart.model.CartListBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.ShareMoneyBean;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.goods.fragment.GoodsDetailsViewModel;
import cn.walmart.app.platform.home.bean.GoodsDistanceBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.search.adapter.GridGoodsAdapter;
import cn.walmart.app.platform.search.adapter.LinearGoodsAdapter;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.event.RefreshSearchResultEvent;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.CustomDrawerPopupView;
import cn.walmart.app.platform.search.widget.SortPop;
import cn.walmart.app.service.shopdetails.fragment.NewServiceShopDetailFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.YJGEmptyView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * 搜索结果全部展示fragment  全球购商铺搜索结果页复用该页面
 */
public class SearchAllFragment extends BaseFragment implements OnRefreshLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_ISGLOBAL = "isGlobal";
    private static final String EXTRA_ISJINXUAN = "isJinXuan";
    private static final String STOREID = "storeId";

    @BindView(R.id.et_key)
    EditText et_key;
    @BindView(R.id.tv_cart_badge)
    BadgeValueTextView tv_cart_badge;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    @BindView(R.id.tv_recommend_title)
    TextView tv_recommend_title;
    @BindView(R.id.rv_recommend)
    RecyclerView rv_recommend;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.sort_container)
    LinearLayout sort_container;
    @BindView(R.id.tv_delivery)
    TextView tv_delivery;
    @BindView(R.id.tv_sale_num)
    TextView tv_sale_num;

    @BindView(R.id.tv_price)
    TextView tv_price;
    @BindView(R.id.cb_price)
    CheckBox cb_price;
    @BindView(R.id.sort_screen)
    TextView sort_screen;

//    @BindView(R.id.iv_cart)
//    ImageView iv_cart;

//    @BindView(R.id.screen_container)
//    FrameLayout screen_container;

    //    LinearGoodsAdapter linearGoodsAdapter;//列表布局
//
//    GridGoodsAdapter gridGoodsAdapter;//橱窗布局
    // 搜索类型
    private String navCategoryIds = "";
    // 搜索字段
    private String mKeyword = "";

    private int page = 1;
    private LinearLayoutManager linearLayoutManager;
    private StaggeredGridLayoutManager gridLayoutManager;
    private SortPop sortPop;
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
    private CustomDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();
    private boolean isGlobal;//是否是全球购
    private String storeId;
    private boolean isJinXuan;

    private CategoryProductAdapter mAdapter = new CategoryProductAdapter(new ArrayList<>());
    private CategoryProductAdapter recommendedAdapter = new CategoryProductAdapter(new ArrayList<>());

    private SearchViewModel viewModel;
    private GoodsDetailsViewModel detailsViewModel;
    private CategoryProductReq params = new CategoryProductReq();
    private boolean searchMode = true;//搜索模式，见底后转为，推荐模式

    public static SearchAllFragment newInstance(String keyword) {
        return newInstance("", keyword);
    }

    public static SearchAllFragment newInstance(String navCategoryIds, String keyword) {
        SearchAllFragment fragment = new SearchAllFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SearchAllFragment newInstance(String navCategoryIds, String keyword, boolean isGlobal, boolean isJinXuan) {
        SearchAllFragment fragment = new SearchAllFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putBoolean(EXTRA_ISGLOBAL, isGlobal);
        bundle.putBoolean(EXTRA_ISJINXUAN, isJinXuan);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SearchAllFragment newInstanceStore(String storeId, String keyword, boolean isGlobal) {
        SearchAllFragment fragment = new SearchAllFragment();
        Bundle bundle = new Bundle();
        bundle.putString(STOREID, storeId);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putBoolean(EXTRA_ISGLOBAL, isGlobal);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_all;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);

        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
        mKeyword = getArguments().getString(EXTRA_KEY_WORD);
        isGlobal = getArguments().getBoolean(EXTRA_ISGLOBAL);
        isJinXuan = getArguments().getBoolean(EXTRA_ISJINXUAN);
        storeId = getArguments().getString(STOREID);
        searchMode = true;
        params.firstPage();
        params.setKeyword(mKeyword);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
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

    @OnClick({R.id.btn_back, R.id.tv_delivery, R.id.tv_sale_num, R.id.ll_price, R.id.screen_container})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_back:
                pop();
                break;
            case R.id.tv_delivery:
                //极速达
                updateTab(0);
                params.setDeliveryCode(1);
                setSearchMode();
                params.firstPage();
                search(true);
                break;
            case R.id.tv_sale_num:
                //销量
                updateTab(1);
                params.setSortBy(SortType.ASC);
                params.setField(FieldType.SALE_NUM);
//                params.setSortType(15);
                setSearchMode();
                params.firstPage();
                search(true);
                break;
//            case R.id.iv_cart:
//                ((SupportFragment) getParentFragment()).start(CartContainerFragment.newInstance());
//                break;
            case R.id.ll_price:
                //价格
                updateTab(2);
                CategoryPopup.showPriceSort(requireContext(), sort_container, (type, low, high) -> {
                    cb_price.setSelected(false);
                    if (low != 0 || high != 0) {
                        params.setPriceRange(low + "," + high);
                    }
                    setSearchMode();
                    params.firstPage();
                    params.setSortBy(type);
                    params.setField(FieldType.PRICE);
                    //  params.setSortType(type);
                    search(true);
                });
                break;
            case R.id.screen_container:
                //筛选
                updateTab(3);
                CategoryPopup.showFilter(requireContext(), sort_container, filterList, (item, position) -> {
                    for (int i = 0; i < filterList.size(); i++) {
                        if (position > 0) {
                            filterList.get(i).isSelected = i == position;
                        } else {
                            filterList.get(i).isSelected = false;
                        }
                    }
                    setSearchMode();
                    params.firstPage();
                    params.setDeliveryCode(filterList.get(position).deliveryCode);
                    search(true);
                });
//                new XPopup.Builder(getContext())
//                        .popupPosition(PopupPosition.Right)//右边
//                        .hasStatusBarShadow(false) //启用状态栏阴影
//                        .asCustom(drawerPopupView)
//                        .show();
                break;
            default:
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
//        updateCartCount();
//        getShopcarInfo();
    }

    private void updateTab(int index) {
        switch (index) {
            case 0:
                tv_delivery.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                break;
            case 1:
                tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                tv_delivery.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                cb_price.setSelected(true);
                break;
            case 2:
                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                tv_delivery.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                break;
            case 3:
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
            RetrofitClient.getInstance().getNewApiService().getCartCount(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(o -> {

                AccountHelper.getInstance().getShopcart().setCount(o.getData());
//                        tv_cart_badge.setText(String.valueOf(o.getData()));

            }, throwable -> {
                Timber.i(throwable, throwable.getMessage());
            });
        } else {
//            tv_cart_badge.setText("");
        }
    }

    private List<FilterEntity.DeliveryDTO> filterList = new ArrayList<>();

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        et_key.setText(mKeyword);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        detailsViewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            long id = Objects.requireNonNull(mAdapter.getItem(i)).mpId;
            start(GoodsDetailFragment.newInstance(String.valueOf(id)));
        });
        mAdapter.setOnAddShoppingListener((item, position) -> {
            AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(0, 1, item.mpId.toString());
            AddCartReq params = AddCartReq.getParams();
            params.detail = req;
            detailsViewModel.addCart(SearchAllFragment.this, params);
        });

        rv_recommend.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv_recommend.setAdapter(recommendedAdapter);
        recommendedAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            long id = Objects.requireNonNull(mAdapter.getItem(i)).mpId;
            start(GoodsDetailFragment.newInstance(String.valueOf(id)));
        });
        recommendedAdapter.setOnAddShoppingListener((item, position) -> {
            AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(0, 1, item.mpId.toString());
            AddCartReq params = AddCartReq.getParams();
            params.detail = req;
            detailsViewModel.addCart(SearchAllFragment.this, params);
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                // 根据滚动的偏移量，来滚动第二个RecyclerView
                rv_recommend.scrollBy(dx, dy);
            }
        });

        rv_recommend.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                // 根据滚动的偏移量，来滚动第一个RecyclerView
                recyclerView.scrollBy(dx, dy);
            }
        });

        refreshLayout.setOnRefreshLoadMoreListener(this);

        //监听滑动的距离，判断"滑动到顶部"的按钮是否显示
        //列表布局和橱窗布局的判断方法不同
//        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
//
//            private int firstVisibleItemPosition;
//
//            @Override
//            public void onScrollStateChanged(@NonNull @NotNull RecyclerView recyclerView, int newState) {
//                super.onScrollStateChanged(recyclerView, newState);
//            }
//
//            @Override
//            public void onScrolled(@NonNull @NotNull RecyclerView recyclerView, int dx, int dy) {
//                super.onScrolled(recyclerView, dx, dy);
//                try {
//                    RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
//                    if (layoutManager instanceof LinearLayoutManager) {
//                        firstVisibleItemPosition = ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition();
//                    } else if (layoutManager instanceof GridLayoutManager) {
//                        firstVisibleItemPosition = ((GridLayoutManager) layoutManager).findFirstVisibleItemPosition();
//                    } else if (layoutManager instanceof StaggeredGridLayoutManager) {
//                        StaggeredGridLayoutManager staggeredGridLayoutManager = (StaggeredGridLayoutManager) layoutManager;
//                        int[] count = new int[staggeredGridLayoutManager.getSpanCount()];
//                        count = staggeredGridLayoutManager.findFirstVisibleItemPositions(count);
//                        firstVisibleItemPosition = findMax(count);
//                    }
//
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//            }
//        });

        search(true);
        detailsViewModel.getCartCount(this);
        viewModel.getFilter(SearchAllFragment.this);

        viewModel.searchData.observe(getViewLifecycleOwner(), data -> {
            if (!ObjectUtils.isEmpty(data)) {
                if (params.getPageNum() == 1) {
                    mAdapter.setNewData(data);
                } else {
                    mAdapter.addData(data);
                }
                if (data.size() < 10) {
                    setRecommendMode();
                    params.firstPage();
                    // search数据到底了，开始推荐
                    getRecommendedData();
                }
            }
        });

        viewModel.recommendedData.observe(getViewLifecycleOwner(), data -> {
            if (!ObjectUtils.isEmpty(data)) {
                tv_recommend_title.setVisibility(View.VISIBLE);
                rv_recommend.setVisibility(View.VISIBLE);
                recommendedAdapter.setNewData(data);
            }
        });

        viewModel.filterData.observe(getViewLifecycleOwner(), data -> {
            this.filterList = data;
        });

        detailsViewModel.addCartSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                showToast("已加入购物车");
                detailsViewModel.getCartCount(SearchAllFragment.this);
            } else {
                showToast("操作失败，请再次尝试");
            }
        });
        detailsViewModel.cartCount.observe(getViewLifecycleOwner(), count -> {
            if (count > 0) {
                tv_cart_badge.setVisibility(View.VISIBLE);
                if (count < 100) {
                    tv_cart_badge.setText(String.valueOf(count));
                } else {
                    tv_cart_badge.setText("99+");
                }
                return;
            }
            tv_cart_badge.setVisibility(View.GONE);
        });
    }

    private void search(boolean isLoading) {
        viewModel.search(SearchAllFragment.this, params, isLoading, false);
    }

    private void getRecommendedData() {
        viewModel.search(SearchAllFragment.this, params, false, true);
    }

    /**
     * 获取搜索结果
     */
    @SuppressLint("CheckResult")
    private void getList() {
        showLoading();
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("pageNo", page);
        map.put("pageSize", 20);
        map.put("platformId", 3);
        if (!TextUtils.isEmpty(storeId)) {
            map.put("storeId", storeId);
        }
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        map.put("guid", "38400000-8cf0-11bd-b23e-10b96e4ef00d");
        map.put("isAllChannel", 1);
        map.put("keyword", mKeyword);
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        // queryCustomFields[operateType]: 0到家 3优选 2全球购
        if (isGlobal) {
            map.put("queryCustomFields[operateType]", "2");
        } else if (isJinXuan) {
            map.put("queryCustomFields[operateType]", "1");
        }
        //筛选相关参数
        for (String key : filterMap.keySet()) {
            String value = filterMap.get(key);
            if (!TextUtils.isEmpty(value)) {
                map.put(key, value);
            }
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance().getNewApiService().getSearchList(map).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(searchResult -> {

            List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
            sortPop.setData(searchResult.getSortByList());

            if (itemList == null || itemList.isEmpty()) {
                hideLoading();
                if (page == 1) {
//                            linearGoodsAdapter.replaceData(new ArrayList<>());
//                            gridGoodsAdapter.replaceData(new ArrayList<>());

                }
                refreshLayout.setEnableLoadMore(false);
                refreshLayout.finishLoadMore();
                refreshLayout.finishRefresh();
            } else {
                refreshLayout.setEnableLoadMore(true);
                getPriceList(searchResult.getProductList());
                getStoreState(searchResult.getProductList());
            }

            getFilterBean(searchResult);

        }, throwable -> {
            hideLoading();
            Log.e("szfdzf", throwable.toString());
            Timber.e(throwable, throwable.getMessage());
            showToast(throwable.getMessage());
        });
    }

    /**
     * 获取商铺状态
     *
     * @param productList
     */
    private void getStoreState(List<GoodsSearchBean.ProductList> productList) {

        ArrayList<String> storeList = new ArrayList<>();
        Map<String, Object> options = new HashMap<>();
        for (GoodsSearchBean.ProductList list : productList) {
            storeList.add(String.valueOf(list.getStoreId()));
        }
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService().checkStoreTime(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            for (GoodsSearchBean.ProductList proList : productList) {
                for (ShopStateBean shopStateBean : result) {
                    if (shopStateBean.getStoreId() == proList.getStoreId()) {
                        proList.setStoreStatus(shopStateBean.getStoreState() ? "1" : "0");
                    }
                }
            }
            recyclerView.getAdapter().notifyDataSetChanged();
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    private void getFilterBean(GoodsSearchBean searchResult) {
        drawerPopupView.setData(searchResult, false);
    }

    /**
     * 通过id获取商品详情价格
     */
    @SuppressLint("CheckResult")
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance().getNewApiService().getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode()).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {

            for (GoodsSearchBean.ProductList product : itemList) {
                long mpId = product.getMpId();
                for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
//                            Log.e("szfdzf","price.getPrice():"+price.getPrice());
                    if (price.getMpId() == mpId) {
                        //市场价
                        product.setMarketPrice(price.getMarketPrice());
                        product.setOriginalPrice(price.getOriginalPrice());
//                                Log.e("szfdzf","price.getPrice():"+price.getAvailablePrice());
                        //原价
                        product.setPrice(price.getAvailablePrice());
                        //售罄状态
                        product.setStockNum(price.getStockNum());
                        product.setSelfCommissionAmount(price.getSelfCommissionAmount());
                        product.setCommissionAmount(price.getCommissionAmount());
                        //参加的活动
                        if (price.getPromotionIcon() != null) {
                            for (PromotionIcon icon : price.getPromotionIcon()) {

                                if (icon.getPromotionType() == 2900) {
                                    //联盛团活动
                                    product.setLianSheng(true);
//                                            getCheckCaptain(icon.getPromotionId(), product.getCode(), mpId, itemList);
                                    product.setAmount(icon.getCaptainCommission());
                                    product.setCommissionAmount(icon.getCaptainCommission());
                                    product.setSelfCommissionAmount(icon.getSelfCommission());
                                } else if (icon.getPromotionType() == 1012) {
                                    //秒杀活动
                                    product.setMiaoSha(true);
                                    product.setStartTime(icon.getStartTime());
                                    product.setEndTime(icon.getEndTime());
                                }
                            }
                            //所有活动
                            product.setPromotionIcon(price.getPromotionIcon());
                        }
                        if (price.getTypeOfOperation() != null) {
                            //标签
                            product.setNewTypeOfOperation(price.getTypeOfOperation());
                        }
                    }
                }
            }
//                    getDistanceList(itemList);
        }, throwable -> {
            hideLoading();
            Log.e("szfdzf111", throwable.toString());
//                    getDistanceList(itemList);
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 检查是否是团长
     */
    private void getCheckCaptain(String promotionId, String codes, long mpId, List<GoodsSearchBean.ProductList> itemList) {

        RetrofitClient.getInstance().getNewApiService().checkCaptain().compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(checkCaptainBean -> {
            hideLoading();
//                    Log.v("adsdaa", "==" + checkCaptainBean.getData());
            CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
            if (!TextUtils.isEmpty(checkCaptainBean.getData().getId())) {
                //是团长
//                        getShareMoney(promotionId, codes, mpId, itemList);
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

        RetrofitClient.getInstance().getNewApiService().getShareMoney(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(action -> {
            if (action != null && !action.isEmpty()) {
                ShareMoneyBean moneyBean = action.get(0);
                if (moneyBean != null && moneyBean.amount > 0) {
//                            int m = (int) moneyBean.amount;
                    for (GoodsSearchBean.ProductList productList : itemList) {
                        if (productList.getCode().equals(moneyBean.code)) {
                            productList.setSharePrice(moneyBean.amount);
                        }
                    }
//                            gridGoodsAdapter.notifyDataSetChanged();
//                            linearGoodsAdapter.notifyDataSetChanged();
                }
            }

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取距离
     */
    @SuppressLint("CheckResult")
    private void getDistanceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);

        Map<String, Object> options = new HashMap<>();

        options.put("mpIds", itemIds);
        options.put("companyId", "2100001");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("customerLongitude", latLng.longitude);
            options.put("customerLatitude", latLng.latitude);
        }
        options.put("guid", "t1624675607801");
        RetrofitClient.getInstance().getNewApiService().getCmsGoodsDistanceList(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            for (GoodsSearchBean.ProductList product : itemList) {
                for (GoodsDistanceBean bean : result) {
                    if (product.getMpId() == bean.getMpId()) {
                        product.setDistance(bean.getDistance() + "");
                    }
                }
            }
            hideLoading();
            setdata(itemList);
        }, throwable -> {
            hideLoading();
            setdata(itemList);
            Log.e("szfdzf222", throwable.toString());
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 刷新数据
     *
     * @param itemList
     */
    private void setdata(List<GoodsSearchBean.ProductList> itemList) {
        if (refreshLayout != null) {
            refreshLayout.finishRefresh();//完成刷新
            refreshLayout.finishLoadMore();
            if (itemList == null || itemList.isEmpty()) {
                refreshLayout.setEnableLoadMore(false);
            } else {
                refreshLayout.setEnableLoadMore(true);
            }
        }
        if (page == 1) {
            ((BaseQuickAdapter) recyclerView.getAdapter()).setNewData(itemList);
//            linearGoodsAdapter.setNewData(itemList);
//            gridGoodsAdapter.setNewData(itemList);
        } else {
            ((BaseQuickAdapter) recyclerView.getAdapter()).addData(itemList);
//            linearGoodsAdapter.addData(itemList);
//            gridGoodsAdapter.addData(itemList);
        }
    }

    /**
     * 下拉刷新
     */
    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        setSearchMode();
        params.firstPage();
        search(false);
        refreshLayout.finishRefresh();
    }

    private void setSearchMode() {
        searchMode = true;
        viewModel.recommendedData.setValue(new ArrayList<>());
        tv_recommend_title.setVisibility(View.GONE);
        rv_recommend.setVisibility(View.GONE);
    }

    private void setRecommendMode() {
        searchMode = false;
    }

    /**
     * 上拉加载
     */
    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        params.nextPage();
        if (searchMode) {
            search(false);
        } else {
            getRecommendedData();
        }
        refreshLayout.finishLoadMore();
    }

    /**
     * 进入详情页
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
    }

    /**
     * 加入购物车
     */
    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    int num = 1;
                    if (data.getMinPurchaseQty() > 1 && data.getMinPurchaserTurn() == 1) {
                        getShopcarInfo(String.valueOf(data.getMpId()), data.getMinPurchaseQty(), data.getMinPurchaserTurn(), data.getMultiple(), data);
                        return;
                    }
                    addCart(this, String.valueOf(data.getMpId()), data, num);
                } else {
                    // 多规格则进入商品详情页
                    if (data != null && data.getNewTypeOfOperation() != null) {
                        switch (data.getNewTypeOfOperation().getOperateType()) {
                            case 0: // 到家商家
                                if (data.getInStoreFlag() == 0) {
                                    ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId()), data));
                                } else if (data.getInStoreFlag() == 1) {
                                    ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(), data.getStoreId(), data));
                                }
                                break;
                            default:
                                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                                break;
                        }
                    } else {
                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                    }
                }
            }
        });
    }

    private List<CartListBean.ProductList> cartList = new ArrayList<>();

    protected void getShopcarInfo(String mpId, int minPurchaseQty, int minPurchaserTurn, int multiple, GoodsSearchBean.ProductList productData) {
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("receiverId", "");
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            options.put("sessionId", sessionId);
        }
        RetrofitClient.getInstance().getNewApiService().cartList(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            int cartNum = 0;
            int size = result.getMerchantList().get(0).getProductGroups().size();
            for (int i = 0; i < size; i++) {
                cartList.addAll(result.getMerchantList().get(0).getProductGroups().get(i).getProductList());
            }
            for (CartListBean.ProductList data : cartList) {
                if (data.getMpId() == Long.parseLong(mpId)) {
                    cartNum = data.getNum();
                }
            }

            int num = 1;
            if (cartNum < minPurchaseQty) {
                //num = data.getMinPurchaseQty();
                //补全
                num = minPurchaseQty - cartNum;
            } else {
                if (multiple == 1) {
                    if (cartNum % minPurchaseQty != 0) {
                        num = minPurchaseQty - cartNum % minPurchaseQty;
                    } else {
                        num = minPurchaseQty;
                    }
                } else {
                    num = 1;
                }
            }

            addCart(this, mpId, productData, num);
        }, throwable -> {
            addCart(this, mpId, productData, minPurchaseQty);
            Timber.e(throwable, throwable.getMessage());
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
                    if (data.getInStoreFlag() == 0) {
                        ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                    } else if (data.getInStoreFlag() == 1) {
                        ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(), data.getStoreId()));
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
     */
    @SuppressLint("CheckResult")
    public void addCart(BaseFragment fragment, String mapId, GoodsSearchBean.ProductList data, int num) {
        fragment.showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mapId);

        RetrofitClient.getInstance().getNewApiService().addCart(options).compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            fragment.hideLoading();
            if (result.getCode() == 0) {
                ToastUtil.alertCenter(getContext(), "加入购物车成功");
                if (data != null && data.getNewTypeOfOperation() != null) {
                    switch (data.getNewTypeOfOperation().getOperateType()) {
                        case 0: // 到家商家
                            if (data.getInStoreFlag() == 0) {
                                ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                            } else if (data.getInStoreFlag() == 1) {
                                ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(), data.getStoreId()));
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

    /**
     * 上层父fragment重新输入关键字进行搜索
     *
     * @param event
     */
    @Subscribe
    public void refreshSearchResultEvent(RefreshSearchResultEvent event) {
        this.mKeyword = event.key;
//        getList();
    }
}
