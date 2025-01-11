package cn.walmart.app.wemother.search.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.ObjectUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemcategory.data.CategoryProductReq;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemhome.bean.GoodsDistanceBean;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.ShareMoneyBean;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemmodel.viewmodel.GoodsDetailsViewModel;
import cn.walmart.app.wemother.globalshop.GlobalShopFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.group.GroupFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemother.search.event.RefreshSearchResultEvent;
import cn.walmart.app.wemother.search.helper.IGoodsCallback;
import cn.walmart.app.wemother.search.model.CartListBean;
import cn.walmart.app.wemother.search.widget.CustomDrawerPopupView;
import cn.walmart.app.wemother.search.widget.FilterView;
import cn.walmart.app.wemother.search.widget.SortPop;
import cn.walmart.app.wemother.shop.bean.DetailPriceNewBean;
import cn.walmart.app.wemother.shop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.wemother.shop.shopdetails.bean.PromotionIcon;
import cn.walmart.app.wemother.shop.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.wemutil.AddToCartAnimator;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.Constants;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemwidget.BadgeValueTextView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 搜索结果全部展示fragment  全球购商铺搜索结果页复用该页面
 */
public class SearchAllFragment extends BaseFragment implements OnLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_ISGLOBAL = "isGlobal";
    private static final String EXTRA_ISJINXUAN = "isJinXuan";
    private static final String STOREID = "storeId";

    @BindView(R.id.et_key)
    TextView et_key;
    @BindView(R.id.btn_cart)
    ImageView btn_cart;
    @BindView(R.id.tv_cart_badge)
    BadgeValueTextView tv_cart_badge;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.noDataLayout)
    RelativeLayout noDataLayout;
    @BindView(R.id.networkErrorLayout)
    RelativeLayout networkErrorLayout;
    @BindView(R.id.retry)
    TextView retry;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.filter_deliverType_name)
    ImageView tv_delivery;
    @BindView(R.id.sort_saleNum_name)
    TextView tv_sale_num;
    @BindView(R.id.filter_price_name)
    TextView tv_price;

    @BindView(R.id.filter_price_name_checkBox)
    CheckBox cb_price;
    @BindView(R.id.sort_saleNum_name_checkBox)
    CheckBox cb_sort_saleNum;
    @BindView(R.id.filterView)
    FilterView filterView;
    @BindView(R.id.overall_choice_title_search)
    View overall_choice_title_search;
    @BindView(R.id.overall_choice_title_guess_like)
    View overall_choice_title_guess_like;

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

    private final int page = 1;
    private LinearLayoutManager linearLayoutManager;
    private StaggeredGridLayoutManager gridLayoutManager;
    private SortPop sortPop;
    private int searchResultCount;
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
    private final String sortType = "10";
    private CustomDrawerPopupView drawerPopupView;
    private final Map<String, String> filterMap = new HashMap<>();
    private boolean isGlobal;//是否是全球购
    private String storeId;
    private boolean isJinXuan;

    private final SearchAdapter mAdapter = new SearchAdapter(new ArrayList<>());

    private SearchViewModel viewModel;
    private GoodsDetailsViewModel detailsViewModel;
    private final CategoryProductReq params = new CategoryProductReq();
    private boolean searchMode = true;//搜索模式，见底后转为，推荐模式
    private boolean isStartReadyLoad = false;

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

        ParamExt paramExt = new ParamExt();
        paramExt.setKeyword(mKeyword);
        Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");

        BuriedPointUtil.getInstance().addPageViewPoint(true, path, paramExt);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        tv_sale_num.setText("综合");
        tv_price.setText("筛选");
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


    public static final String RESULT_CLEAR_KEYWORD = "RESULT_CLEAR_KEYWORD";

    @OnClick({R.id.btn_back, R.id.retry, R.id.ll_key, R.id.ll_clear, R.id.goto_cart_layout, R.id.et_key, R.id.filter_deliverType, R.id.sort_saleNum, R.id.filter_price})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_clear:
                Bundle bundle = new Bundle();
                bundle.putBoolean(RESULT_CLEAR_KEYWORD, true);
                setFragmentResult(RESULT_OK, bundle);
                pop();
                break;
            case R.id.btn_back:
            case R.id.ll_key:
            case R.id.et_key:
                pop();
                break;
            case R.id.retry:
                resetDataAndMode();
                params.firstPage();
                search(true);
                break;
            case R.id.goto_cart_layout:
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_CART));

                });
                break;
            case R.id.filter_deliverType:
                filterView.clear();
                cb_sort_saleNum.setChecked(false);
                cb_price.setChecked(false);
                int defaultDeliverCode;
                if (viewModel.defaultDelivery.getValue() == null) {
                    defaultDeliverCode = 1;
                } else {
                    defaultDeliverCode = viewModel.defaultDelivery.getValue().deliveryCode;
                }
                if (params.getDeliveryCode() != defaultDeliverCode) {
                    params.setDeliveryCode(defaultDeliverCode);
                    refreshDeliverImageText(defaultDeliverCode, true);
                } else {
                    params.setDeliveryCode(0);
                    refreshDeliverImageText(defaultDeliverCode, false);
                }
                resetDataAndMode();
                params.firstPage();
                search(true);
                break;
            case R.id.sort_saleNum:
                cb_sort_saleNum.setChecked(true);
                cb_price.setChecked(false);
                String text = tv_sale_num.getText().toString();
                if (text.equals("综合")) {
                    text = FilterView.SORT_DEFAULT;
                }
                filterView.showImproveSortView(FilterView.FROM_SEARCH, true, text, (closeClick, name, fieldType, sortType) -> {
                    cb_sort_saleNum.setChecked(false);
                    if (closeClick) {
                        return;
                    }
                    if (name.equals(FilterView.SORT_DEFAULT)) {
                        tv_sale_num.setText("综合");
                    } else {
                        tv_sale_num.setText(name);
                    }
                    if (fieldType == null) {
                        tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    } else {
                        tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    }

                    params.setField(fieldType);
                    params.setSortBy(sortType);
                    resetDataAndMode();
                    params.firstPage();
                    search(true);
                });
                break;
            case R.id.filter_price:
                cb_sort_saleNum.setChecked(false);
                cb_price.setChecked(true);
                filterView.showImprovePriceView(FilterView.FROM_SEARCH, params.getPriceRange(), (closeClick, name, priceRange) -> {
                    cb_price.setChecked(false);
                    if (closeClick) {
                        return;
                    }
                    params.setPriceRange(priceRange);
                    if (name.equals("全部")) {
                        name = "价格区间";
                        tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    } else {
                        tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    }
//                    tv_price.setText(name);

                    resetDataAndMode();
                    params.firstPage();
                    params.setPriceRange(priceRange);
                    search(true);
                });
                break;
            default:
                break;
        }
    }

    private void refreshDeliverImageText(int defaultDeliverCode, boolean selected) {
        switch (defaultDeliverCode) {
            case 1:
                if (selected) {
                    tv_delivery.setImageResource(R.drawable.text_jisuda_selected);
                } else {
                    tv_delivery.setImageResource(R.drawable.text_jisuda_unselected);
                }
                break;
            case 2:
                if (selected) {
                    tv_delivery.setImageResource(R.drawable.text_zhunshida_selected);
                } else {
                    tv_delivery.setImageResource(R.drawable.text_zhunshida_unselected);
                }
                break;
            case 3:
                if (selected) {
                    tv_delivery.setImageResource(R.drawable.text_quanchengpei_selected);
                } else {
                    tv_delivery.setImageResource(R.drawable.text_quanchengpei_unselected);
                }
                break;
        }
    }

//    private void refreshTabStatus() {
//        if (params.getDeliveryCode() == 1) {
//            tv_delivery.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//        } else {
//            tv_delivery.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//        }
//
//        if (params.getField() == null) {
//            tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//            tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//        } else {
//            switch (params.getField()) {
//                case FieldType.SALE_NUM:
//                    tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//                    tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//                    break;
//                default:
//                    tv_sale_num.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//                    if (params.getSortBy() == null) {
//                        tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//                    } else {
//                        switch (params.getSortBy()) {
//                            case SortType.DEFAULT:
//                                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//                                break;
//                            case SortType.ASC:
//                                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//                                break;
//                            case SortType.DEC:
//                                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//                                break;
//                        }
//                    }
//            }
//            if (params.getPriceRange() != null && !params.getPriceRange().isEmpty()) {
//                tv_price.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//            }
//        }
//    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ll_query)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
        if (mAdapter != null && viewModel != null && mAdapter.getData() != null && !mAdapter.getData().isEmpty()) {
            detailsViewModel.getCartCount(SearchAllFragment.this);
            viewModel.refreshCartItemsTagCount(this, mAdapter.getData());
        }

        ParamExt paramExt = new ParamExt();
        paramExt.setKeyword(mKeyword);
        Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");

        BuriedPointUtil.getInstance().addPageViewPoint(false, path, paramExt);
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();

        ParamExt paramExt = new ParamExt();
        paramExt.setKeyword(mKeyword);
        Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");
        BuriedPointUtil.getInstance().addPageLeavePoint(path, paramExt);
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
            options.put("companyId", "3000");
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

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        et_key.setText(mKeyword);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        detailsViewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);
        linearLayoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(linearLayoutManager);
//        recyclerView.addItemDecoration(
//                new HorizontalDividerItemDecoration.Builder(getContext())
//                        .colorResId(R.color.color_e3e5e6)
//                        .sizeResId(R.dimen.dp_1_half)
////                        .showLastDivider()
////                        .marginResId(R.dimen.dp_100, R.dimen.dp_0)
//                        .build()
//        );
        float density = getResources().getDisplayMetrics().density;
        float marginLeft = 100 * density;
        float lineHeight = 0.5f * density;
        recyclerView.addItemDecoration(new SearchAdapter.DividerItemDecoration(mAdapter, marginLeft, lineHeight));
        recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener((baseQuickAdapter, view, position) -> {
            CategoryProductEntity item = mAdapter.getItem(position);
            if (item == null || item.mpId == null) {
                return;
            }
            GoodsDetailFragment.startFragment(this, String.valueOf(item.mpId));
            RecommendService recommendService = new RecommendService();
            if (item.recommendService != null) {
                recommendService.setAlg_id(item.recommendService.algId);
                recommendService.setRequest_id(item.recommendService.requestId);
                recommendService.setTrace_id(item.recommendService.traceId);
            }
            ParamExt data = new ParamExt();
            data.setComponent_id("search_goods_result");
            data.setComponent_name("商品搜索结果");
            data.setKeyword(mKeyword);
            data.setSearch_type("manual");
            data.setUpc(String.valueOf(item.mpId));
            data.setUpc_name(item.mpName);
            data.setUpc_index(String.valueOf(position));
            data.setUpc_type(item.deliveryType);
            data.setUpc_biztype(item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "");
            data.setSpu_id(item.spuId);
            data.setSpu_name(item.spuName);
            data.setRecommend_service(recommendService);
            data.setOriginal_price(item.strikeThroughPrice == null ? null : item.strikeThroughPrice);
            data.setCurrent_price((item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax);
//            ParamExt data = new ParamExt(, "商品搜索结果", "", String.valueOf(item.mpId), item.mpName, position, item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", "", item.strikeThroughPrice == null ? null : item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice: item.salePriceWithTax,null,recommendService,null,null,null,null,null,null);

            Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_trigger_sku_component, BuriedPointConstant.name_tap_sku_card, data, path);
        });
        mAdapter.setOnAddShoppingListener((item, position) -> {
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                final AddCartReq params = AddCartReq.getParams();
                int itemType = 0;
                if (item != null && item.hermesType != null && item.hermesType == 1400) {
                    itemType = 8;
                }
                params.detail = new AddCartReq.GoodsReq(itemType, 1, item.mpId.toString());

                // 加购物车动画
                ViewGroup rootView = (ViewGroup) getRootView();
                AddToCartAnimator addToCartAnimator = new AddToCartAnimator(getContext(), rootView, tv_cart_badge);
                addToCartAnimator.startAnimation(
                        Objects.requireNonNull(mAdapter.getViewByPosition(recyclerView, position, R.id.btn_add)),
                        R.mipmap.ic_add,
                        () -> detailsViewModel.addCart(SearchAllFragment.this, params),
                        AddToCartAnimator.TYPE_SEARCH
                );

                RecommendService recommendService = new RecommendService();
                if (item.recommendService != null) {
                    recommendService.setAlg_id(item.recommendService.algId);
                    recommendService.setRequest_id(item.recommendService.requestId);
                    recommendService.setTrace_id(item.recommendService.traceId);
                }
                ParamExt data = new ParamExt();
                data.setComponent_id("search_goods_result");
                data.setComponent_name("商品搜索结果");
                data.setKeyword(mKeyword);
                data.setSearch_type("manual");
                data.setUpc(String.valueOf(item.mpId));
                data.setUpc_name(item.mpName);
                data.setUpc_index(String.valueOf(position));
                data.setUpc_type(item.deliveryType);
                data.setUpc_biztype(item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "");
                data.setSpu_id(item.spuId);
                data.setSpu_name(item.spuName);
                data.setRecommend_service(recommendService);
                data.setOriginal_price(item.strikeThroughPrice == null ? null : item.strikeThroughPrice);
                data.setCurrent_price((item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax);
//                ParamExt data = new ParamExt("search_goods_result", "商品搜索结果", mKeyword, "search_type", String.valueOf(item.mpId), item.mpName, position, "", item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", "", item.strikeThroughPrice == null ? null : item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice: item.salePriceWithTax,null,null,null,null,null,null,null,null);
                Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");
                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_add_to_cart, BuriedPointConstant.name_add_to_cart, data, path);
            });
        });

        mAdapter.setOnResourceReadyListener(position -> {
            Log.e("index", "1PageReady= " + params.getPageNum() + "");
            if (viewModel.isHaveNext) {
                Log.e("index", "2PageReady= " + params.getPageNum() + "");
                isStartReadyLoad = true;
                params.nextPage();
                if (searchMode) {
                    search(false);
                } else {
                    getRecommendedData();
                }
            }
        });
        refreshLayout.setEnableRefresh(false);
        refreshLayout.setOnLoadMoreListener(this);

        //监听滑动的距离，判断"滑动到顶部"的按钮是否显示
        //列表布局和橱窗布局的判断方法不同
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            private int firstVisibleItemPosition;

            @Override
            public void onScrollStateChanged(@NonNull @NotNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    getVisiblePosition();
//                } else {
//                    int totalItemCount = linearLayoutManager.getItemCount();
//                    int lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();
//
//                    // 判断是否滑动到了20%的位置
//                    if (lastVisibleItem >= totalItemCount * 0.5) {
//                        params.nextPage();
//                        if (searchMode) {
//                            search(false);
//                        } else {
//                            getRecommendedData();
//                        }
//                        refreshLayout.finishLoadMore();
//                    }
                }
            }

            @Override
            public void onScrolled(@NonNull @NotNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (searchResultCount == 0) {
                    return;
                }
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
                    if (firstVisibleItemPosition < searchResultCount + 1) {
                        overall_choice_title_search.setVisibility(View.VISIBLE);
                        overall_choice_title_guess_like.setVisibility(View.GONE);
                    } else {
                        overall_choice_title_search.setVisibility(View.GONE);
                        overall_choice_title_guess_like.setVisibility(View.VISIBLE);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });

        search(true);
        detailsViewModel.getCartCount(this);
        viewModel.getFilter(SearchAllFragment.this);

        viewModel.searchDataHasMore.observe(getViewLifecycleOwner(), hasMore -> {
            if (hasMore) {
                searchResultCount = 0;
                refreshLayout.setEnableLoadMore(true);
            } else {
                searchResultCount = mAdapter.getData().size();
                if (mAdapter.getData().isEmpty()) {
                    // 无数据，不做推荐
                    noDataLayout.setVisibility(View.VISIBLE);
                    refreshLayout.setEnableLoadMore(false);
                } else {
                    setRecommendMode();
                    params.firstPage();
                    // 开始推荐
                    getRecommendedData();
                }
            }
        });
        viewModel.firstPageSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                networkErrorLayout.setVisibility(View.GONE);
            } else {
                networkErrorLayout.setVisibility(View.VISIBLE);
            }
        });
        viewModel.recommendDataHasMore.observe(getViewLifecycleOwner(), hasMore -> {
            if (hasMore) {
                refreshLayout.setEnableLoadMore(true);
            } else {
                CategoryProductEntity entity = new CategoryProductEntity();
                entity.categoryName = "NO_MORE_DATA";
                mAdapter.addData(entity);
                refreshLayout.setEnableLoadMore(false);
                refreshLayout.finishLoadMore();
            }
        });

        viewModel.searchData.observe(getViewLifecycleOwner(), data -> {
            if (!ObjectUtils.isEmpty(data)) {
                if (params.getPageNum() == 1) {
                    mAdapter.setNewData(data);
                } else {
                    mAdapter.addData(data);
                }
                getVisiblePosition();
            }
            refreshLayout.finishLoadMore();
        });

        viewModel.recommendedData.observe(getViewLifecycleOwner(), data -> {

            if (!ObjectUtils.isEmpty(data)) {
                if (params.getPageNum() == 1) {
                    CategoryProductEntity entity = new CategoryProductEntity();
                    entity.categoryName = "GUESS_LIKE";
                    mAdapter.addData(entity);
                }
                mAdapter.addData(data);
            }
            if (viewModel.isHaveNext) {
                refreshLayout.finishLoadMore();
            }
        });

        viewModel.defaultDelivery.observe(getViewLifecycleOwner(), data -> {
            refreshDeliverImageText(data.deliveryCode, false);
        });

        viewModel.needRefreshAllData.observe(getViewLifecycleOwner(), hasUpdate -> {
            if (hasUpdate) {
                mAdapter.notifyDataSetChanged();
            }
        });

        detailsViewModel.addCartGoods.observe(getViewLifecycleOwner(), result -> {
            if (result.first) {
                if (result.second == null) {
                    return;
                }
//                showToast("已加入购物车");
                List<CategoryProductEntity> itemList = mAdapter.getData();
                for (int i = 0, len = itemList.size(); i < len; i++) {
                    CategoryProductEntity entity = itemList.get(i);
                    if (entity.mpId == null) {
                        continue;
                    }
                    if (entity.mpId == Long.parseLong(result.second.storeMpId)) {
                        if (entity.quantityInCart == null) {
                            entity.quantityInCart = result.second.num;
                            entity.showAddAnimation = true;
                        } else {
                            entity.quantityInCart += result.second.num;
                        }
                        mAdapter.notifyItemChanged(i);
                        break;
                    }
                }
            } else {
                showToast("添加商品失败！");
            }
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
            tv_cart_badge.setVisibility(View.INVISIBLE);
        });
    }

    private void getVisiblePosition() {

        int firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
        int lastVisibleItemPosition = linearLayoutManager.findLastVisibleItemPosition();
        Log.e("addOnScrollListener", "firstVisibleItemPosition=" + firstVisibleItemPosition + " &lastVisibleItemPosition=" + lastVisibleItemPosition);
        if (firstVisibleItemPosition > -1 && firstVisibleItemPosition < lastVisibleItemPosition && lastVisibleItemPosition < mAdapter.getItemCount()) {
            for (int position = firstVisibleItemPosition; position < lastVisibleItemPosition; position++) {
                CategoryProductEntity item = mAdapter.getItem(position);

                RecommendService recommendService = new RecommendService();
                if (item.recommendService != null) {
                    recommendService.setAlg_id(item.recommendService.algId);
                    recommendService.setRequest_id(item.recommendService.requestId);
                    recommendService.setTrace_id(item.recommendService.traceId);
                }
                ParamExt data = new ParamExt();
                data.setComponent_id("search_goods_result");
                data.setComponent_name("商品搜索结果");
                data.setKeyword(mKeyword);
                data.setSearch_type("manual");
                data.setUpc(String.valueOf(item.mpId));
                data.setUpc_name(item.mpName);
                data.setUpc_index(String.valueOf(position));
                data.setUpc_type(item.deliveryType);
                data.setUpc_biztype(item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "");
                data.setSpu_id(item.spuId);
                data.setSpu_name(item.spuName);
                data.setRecommend_service(recommendService);
                data.setOriginal_price(item.strikeThroughPrice == null ? null : item.strikeThroughPrice);
                data.setCurrent_price((item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax);
//                ParamExt data = new ParamExt("search_goods_result", "商品搜索结果", mKeyword, "search_type", String.valueOf(item.mpId), item.mpName, position, "", item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", "", item.strikeThroughPrice == null ? null : item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice: item.salePriceWithTax,null,null,null,null,null,null,null,null);
                Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");
                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_expose_sku_component, BuriedPointConstant.name_view_sku_card, data, path);
            }
        }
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
        map.put("companyId", "3000");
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
//            showToast(throwable.getMessage());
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
/*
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
        });*/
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
        RetrofitClient.getInstance().getNewApiService().getPriceStockList2(itemIdsString, "3000", SysGlobal.getAreaCode()).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {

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
        options.put("companyId", "3000");
//        {"hermesId":"2107060000007359","codes":["tpnhsgdlyq","2106200000003682","dkhfsr","2106200000003820","2021061503"],"companyId":3000}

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
        options.put("companyId", "3000");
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
            refreshLayout.setEnableLoadMore(itemList != null && !itemList.isEmpty());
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

    private void resetDataAndMode() {
        searchMode = true;
        mAdapter.setNewData(new ArrayList<>());
        viewModel.searchData.setValue(new ArrayList<>());
        viewModel.recommendedData.setValue(new ArrayList<>());
        noDataLayout.setVisibility(View.GONE);
    }

    private void setRecommendMode() {
        searchMode = false;
    }

    /**
     * 上拉加载
     */
    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        Log.e("indexPage", "1onLoadMore=" + params.getPageNum() + "");
        if (!isStartReadyLoad && viewModel.isHaveNext) {
            Log.e("indexPage", "2onLoadMore=" + params.getPageNum() + "");
            params.nextPage();
            if (searchMode) {
                search(false);
            } else {
                getRecommendedData();
            }
//            refreshLayout.finishLoadMore();
        } else {
            isStartReadyLoad = false;
        }
    }

    /**
     * 进入详情页
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
//        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
        GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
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
                        getCartInfo(String.valueOf(data.getMpId()), data.getMinPurchaseQty(), data.getMinPurchaserTurn(), data.getMultiple(), data);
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
//                                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                                GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
                                break;
                        }
                    } else {
//                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                        GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
                    }
                }
            }
        });
    }

    private final List<CartListBean.ProductList> cartList = new ArrayList<>();

    protected void getCartInfo(String mpId, int minPurchaseQty, int minPurchaserTurn, int multiple, GoodsSearchBean.ProductList productData) {
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "3000");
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
//                        getCartInfo();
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
