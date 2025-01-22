package cn.walmart.app.wemother.improveorder;

import android.os.Bundle;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;

import org.greenrobot.eventbus.EventBus;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemcategory.data.CategoryProductReq;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemmodel.viewmodel.GoodsDetailsViewModel;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemother.search.fragment.SearchAdapter;
import cn.walmart.app.wemother.search.fragment.SearchViewModel;
import cn.walmart.app.wemother.search.helper.IGoodsCallback;
import cn.walmart.app.wemother.search.widget.FilterView;
import cn.walmart.app.wemutil.AddToCartAnimator;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.dialog.BaseBottomSheetDialog;

public class ImproveOrderFragment extends BaseFragment implements OnLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_TYPE = "EXTRA_TYPE";//11运费推荐，8满减+优惠
    private static final String EXTRA_STORE_ID = "EXTRA_STORE_ID";
    private static final String EXTRA_STORE_LIST = "EXTRA_STORE_LIST";//11必传
    private static final String EXTRA_THIRD_FRONT_CATE_IDS = "EXTRA_THIRD_FRONT_CATE_IDS";//11必传
    private static final String EXTRA_PROMOTION_ID = "EXTRA_PROMOTION_ID";//8必传
    private static final String EXTRA_PROMOTION_TYPE = "EXTRA_PROMOTION_TYPE";//8必传
    private static final String EXTRA_PROMOTION_NAME = "EXTRA_PROMOTION_NAME";//8必传
    private static final String EXTRA_PARAMEXTCOUPONS = "EXTRA_PARAMEXTCOUPONS";//8必传
    private static final String EXTRA_PROMOTION_FREIGHT_ID = "EXTRA_PROMOTION_FREIGHT_ID";//8必传

    // start(ImproveOrderFragment.newInstanceDeliverFee("storeId", "运费凑单标签", "运费凑单描述", long[]三级CateIds));
    // start(ImproveOrderFragment.newInstancePromotion("promotionId", "promotionType", "优惠标签", "优惠描述"));
    public static ImproveOrderFragment newInstanceTest() {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();

        // 运费凑单
//        bundle.putString(EXTRA_TYPE, "11");
//        bundle.putString(EXTRA_STORE_ID, "");
//        bundle.putString(EXTRA_STORE_LIST, "");
//        bundle.putString(EXTRA_THIRD_FRONT_CATE_IDS, "2411130000000571");

        // 活动凑单
        bundle.putString(EXTRA_TYPE, "8");
        bundle.putString(EXTRA_PROMOTION_ID, "903002241207005");
        bundle.putString(EXTRA_PROMOTION_TYPE, "4600");

        fragment.setArguments(bundle);
        return fragment;
    }

    /**
     * 运费凑单
     */
    public static ImproveOrderFragment newInstanceDeliverFee(String storeId, long[] thirdCateIds, String freight_id) {
        StringBuilder thirdCateId = new StringBuilder();
        if (thirdCateIds != null && thirdCateIds.length > 0) {
            for (long cateId : thirdCateIds) {
                thirdCateId.append(cateId);
                thirdCateId.append(",");
            }
        } else {
            LogUtils.e("Alex", "cateIds参数有误");
        }
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TYPE, "11");
        bundle.putString(EXTRA_STORE_ID, storeId);
        bundle.putString(EXTRA_STORE_LIST, "");
        bundle.putString(EXTRA_THIRD_FRONT_CATE_IDS, thirdCateId.toString());
        bundle.putString(EXTRA_PROMOTION_FREIGHT_ID, freight_id);
        fragment.setArguments(bundle);
        return fragment;
    }


    public static ImproveOrderFragment newInstancePromotion(String promotionId, String promotionType, String promotionName, String paramExtCoupons) {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TYPE, "8");
        bundle.putString(EXTRA_PROMOTION_ID, promotionId);
        bundle.putString(EXTRA_PROMOTION_TYPE, promotionType);
        bundle.putString(EXTRA_PROMOTION_NAME, promotionName);
        bundle.putString(EXTRA_PARAMEXTCOUPONS, paramExtCoupons);

        fragment.setArguments(bundle);
        return fragment;
    }

    public static ImproveOrderFragment newInstancePromotionWithStoreId(String promotionId, String promotionType, String storeId, String promotionName) {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TYPE, "8");
        bundle.putString(EXTRA_STORE_ID, storeId);
        bundle.putString(EXTRA_PROMOTION_ID, promotionId);
        bundle.putString(EXTRA_PROMOTION_TYPE, promotionType);
        bundle.putString(EXTRA_PROMOTION_NAME, promotionName);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_improve_order;
    }

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.filter_deliverType_name)
    ImageView filter_deliverType_name;
    @BindView(R.id.sort_saleNum_name)
    TextView sort_saleNum_name;
    @BindView(R.id.filter_price_name)
    TextView filter_price_name;
    @BindView(R.id.filter_price_name_checkBox)
    CheckBox cb_price;
    @BindView(R.id.sort_saleNum_name_checkBox)
    CheckBox cb_sort_saleNum;
    @BindView(R.id.filterView)
    FilterView filterView;
    @BindView(R.id.btn_cart)
    ImageView btn_cart;
    @BindView(R.id.tv_cart_badge)
    TextView tv_cart_badge;
    @BindView(R.id.noDataLayout)
    RelativeLayout noDataLayout;
    @BindView(R.id.networkErrorLayout)
    RelativeLayout networkErrorLayout;
    @BindView(R.id.retry)
    TextView retry;
    @BindView(R.id.improve_type)
    TextView improve_type;
    @BindView(R.id.improve_desc)
    TextView improve_desc;

    private ImproveViewModel improveViewModel;
    private SearchViewModel searchViewModel;
    private GoodsDetailsViewModel detailsViewModel;
    private final CategoryProductReq params = new CategoryProductReq();
    private final SearchAdapter mAdapter = new SearchAdapter(new ArrayList<>());
    private String improveType;
    private String promotionId;
    private String promotionType;
    private String promotionName;
    private String storeId;
    private String paramExtCoupons;
    private String freight_id;
    private List<ParamExtCoupon> paramExtCouponList = new ArrayList<>();
    private List<ActivityInfo> activityInfoList = new ArrayList<>();
    private long startTime = 0;
    private LinearLayoutManager linearLayoutManager;
    private boolean isStartReadyLoad = false;

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle
                                 savedInstanceState) {
        super.onCreate(savedInstanceState);

        improveType = getArguments().getString(EXTRA_TYPE);
        switch (improveType) {
            case "11":
                String storeList = getArguments().getString(EXTRA_STORE_LIST);
                String frontCate3Ids = getArguments().getString(EXTRA_THIRD_FRONT_CATE_IDS);
                freight_id = getArguments().getString(EXTRA_PROMOTION_FREIGHT_ID);
                params.setSearchRequestType(11);
                storeId = getArguments().getString(EXTRA_STORE_ID);
                params.setStoreList(storeList);
                params.setThirdFrontCateIds(frontCate3Ids.split(","));
                break;
            case "8":
                params.setSearchRequestType(8);
                promotionId = getArguments().getString(EXTRA_PROMOTION_ID);
                promotionType = getArguments().getString(EXTRA_PROMOTION_TYPE);
                promotionName = getArguments().getString(EXTRA_PROMOTION_NAME);
                storeId = getArguments().getString(EXTRA_STORE_ID);
                paramExtCoupons = getArguments().getString(EXTRA_PARAMEXTCOUPONS);
                params.setPromotionId(promotionId);
                params.setPromotionType(promotionType);
                if (!StringUtil.isEmpty(paramExtCoupons)) {
                    if (paramExtCouponList != null && !paramExtCouponList.isEmpty()) {
                        paramExtCouponList.clear();
                    }
                    paramExtCouponList.addAll(new Gson().fromJson(paramExtCoupons, new TypeToken<List<ParamExtCoupon>>() {
                    }.getType()));
                }
//                if (promotionType.equals("1000")) {
//                    if (paramExtCouponList == null || paramExtCouponList.isEmpty()) {
//                        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
//                        paramExtCoupon.setCoupon_id(promotionId);
//                        paramExtCoupon.setCoupon_name(promotionName);
//                        paramExtCoupon.setStatus(promotionType);
//                        paramExtCouponList.add(paramExtCoupon);
//                    }
//                } else {
                    ActivityInfo activityInfo = new ActivityInfo();
                    activityInfo.setActivity_id(promotionId);
                    activityInfo.setActivity_name(promotionName);
                    activityInfo.setActivity_type(promotionType);
                    activityInfoList.add(activityInfo);
//                }
                break;
        }


//        ParamExt paramExt = new ParamExt();
//        paramExt.setCoupon(paramExtCouponList);
//        if (paramExtCouponList==null || paramExtCouponList.isEmpty()){
//            paramExt.setActivity_info(activityInfoList);
//        }
//        paramExt.setFreight_id(freight_id);
//        BuriedPointUtil.getInstance().addPageViewPoint(true, getPath(), paramExt);

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ll_query)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
        if (mAdapter != null && detailsViewModel != null && searchViewModel != null && mAdapter.getData() != null && !mAdapter.getData().isEmpty()) {
            detailsViewModel.getCartCount(ImproveOrderFragment.this);
            searchViewModel.refreshCartItemsTagCount(this, mAdapter.getData());
        }

        ParamExt paramExt = new ParamExt();
        if (paramExtCouponList==null || paramExtCouponList.isEmpty()){
            paramExt.setActivity_info(activityInfoList);
        }else {
            paramExt.setCoupon(paramExtCouponList);
        }
//        paramExt.setActivity_info(activityInfoList);
        paramExt.setFreight_id(freight_id);
        BuriedPointUtil.getInstance().addPageViewPoint(false, getPath(), paramExt);

    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();

        ParamExt paramExt = new ParamExt();
        if (paramExtCouponList==null || paramExtCouponList.isEmpty()){
            paramExt.setActivity_info(activityInfoList);
        }else {
            paramExt.setCoupon(paramExtCouponList);
        }
//        paramExt.setActivity_info(activityInfoList);
        paramExt.setFreight_id(freight_id);
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), paramExt);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        linearLayoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        float density = getResources().getDisplayMetrics().density;
        float marginLeft = 100 * density;
        float lineHeight = 0.5f * density;
        recyclerView.addItemDecoration(new SearchAdapter.DividerItemDecoration(mAdapter, marginLeft, lineHeight));
        recyclerView.setAdapter(mAdapter);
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
                } else {
                    int totalItemCount = linearLayoutManager.getItemCount();
                    int lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();

                    // 判断是否滑动到了20%的位置
//                    if (lastVisibleItem >= totalItemCount * 0.5) {
//                        params.nextPage();
//                        improveViewModel.getImproveData(ImproveOrderFragment.this, params, storeId, true);
//                        refreshLayout.finishLoadMore();
//                    }
                }
            }
        });
        improveViewModel = new ViewModelProvider(this).get(ImproveViewModel.class);
        improveViewModel.improveItemList.observe(getViewLifecycleOwner(), data -> {
            if (params.getPageNum() == 1) {
                mAdapter.setNewData(data);
            } else {
                mAdapter.addData(data);
            }
            searchViewModel.refreshCartItemsTagCount(this, mAdapter.getData());
        });
        improveViewModel.loadDataHasMore.observe(getViewLifecycleOwner(), hasMore -> {
            refreshLayout.finishLoadMore();
            if (hasMore) {
                refreshLayout.setEnableLoadMore(true);
            } else {
                if (mAdapter.getData().isEmpty()) {
                    noDataLayout.setVisibility(View.VISIBLE);
                } else {
                    CategoryProductEntity entity = new CategoryProductEntity();
                    entity.categoryName = "NO_MORE_DATA";
                    mAdapter.addData(entity);
                }
                refreshLayout.setEnableLoadMore(false);

            }
        });
        improveViewModel.firstPageSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                networkErrorLayout.setVisibility(View.GONE);
            } else {
                networkErrorLayout.setVisibility(View.VISIBLE);
            }
        });

        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        searchViewModel.defaultDelivery.observe(getViewLifecycleOwner(), data -> {
            refreshDeliverImageText(data.deliveryCode, false);
        });
        searchViewModel.needRefreshAllData.observe(getViewLifecycleOwner(), hasUpdate -> {
            if (hasUpdate) {
                mAdapter.notifyDataSetChanged();
            }
        });

        detailsViewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);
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
        detailsViewModel.addCartGoods.observe(getViewLifecycleOwner(), result -> {
            if (result.first) {
                if (result.second == null) {
                    return;
                }
                showToast("已加入购物车");
                List<CategoryProductEntity> itemList = mAdapter.getData();
                for (int i = 0, len = itemList.size(); i < len; i++) {
                    CategoryProductEntity entity = itemList.get(i);
                    if (entity.mpId == null) {
                        continue;
                    }
                    if (entity.mpId == Long.parseLong(result.second.storeMpId)) {
                        if (entity.quantityInCart == null) {
                            entity.quantityInCart = result.second.num;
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
                detailsViewModel.getCartCount(ImproveOrderFragment.this);
            } else {
                showToast("操作失败，请再次尝试");
            }
        });

        mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            CategoryProductEntity entity = mAdapter.getItem(i);
            if (entity == null || entity.mpId == null) {
                return;
            }
            GoodsDetailFragment.startFragment(this, String.valueOf(entity.mpId));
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
                        () -> detailsViewModel.addCart(ImproveOrderFragment.this, params),
                        AddToCartAnimator.TYPE_IMPROVE
                );
            });
        });

        mAdapter.setOnResourceReadyListener(position -> {
            Log.e("index", "1PageReady= " + params.getPageNum() + "");
            if (improveViewModel.isHaveNext) {
                Log.e("index", "2PageReady= " + params.getPageNum() + "");
                isStartReadyLoad = true;
                params.nextPage();
                improveViewModel.getImproveData(ImproveOrderFragment.this, params, storeId, false);
            }
        });
        resetAndGetImproveData();
        searchViewModel.getFilter(this, storeId);
        detailsViewModel.getCartCount(this);

        improveViewModel.improveEntity.observe(getViewLifecycleOwner(), improveEntity -> {
            refreshPageData(improveEntity);
        });
        if (improveType.equals("8")) {
            improveViewModel.getImproveEntityPromotion(this, promotionId, promotionType, false);
        } else if (improveType.equals("11")) {
            improveViewModel.getImproveEntityDeliverFee(this, storeId, false);
        }
        sort_saleNum_name.setText(FilterView.SORT_SALE_NUM_FROM_HIGH_TO_LOW);
        //sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));

        filter_price_name.setText("筛选");
    }

    private void getVisiblePosition() {
        int firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
        int lastVisibleItemPosition = linearLayoutManager.findLastVisibleItemPosition();
        Log.e("addOnScrollListener", "firstVisibleItemPosition=" + firstVisibleItemPosition + " &lastVisibleItemPosition=" + lastVisibleItemPosition);
        if (firstVisibleItemPosition > -1 && firstVisibleItemPosition < lastVisibleItemPosition && lastVisibleItemPosition < mAdapter.getItemCount()) {
            for (int position = firstVisibleItemPosition; position < lastVisibleItemPosition; position++) {
                CategoryProductEntity item = mAdapter.getItem(position);

//                RecommendService recommendService = new RecommendService();
//                if (item.recommendService != null) {
//                    recommendService.setAlg_id(item.recommendService.algId);
//                    recommendService.setRequest_id(item.recommendService.requestId);
//                    recommendService.setTrace_id(item.recommendService.traceId);
//                }
//                ParamExt data = new ParamExt();
//                data.setComponent_id("search_goods_result");
//                data.setComponent_name("商品搜索结果");
//                data.setKeyword(mKeyword);
//                data.setSearch_type("manual");
//                data.setUpc(item.code);
//                data.setUpc_name(item.mpName);
//                data.setUpc_index(String.valueOf(position));
//                data.setUpc_type(item.deliveryType);
//                data.setUpc_biztype(item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "");
//                data.setSpu_id(item.spuId);
//                data.setSpu_name(item.spuName);
//                data.setRecommend_service(recommendService);
//                data.setOriginal_price(item.strikeThroughPrice == null ? null : item.strikeThroughPrice);
//                data.setCurrent_price((item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax);
////                ParamExt data = new ParamExt("search_goods_result", "商品搜索结果", mKeyword, "search_type", String.valueOf(item.mpId), item.mpName, position, "", item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", "", item.strikeThroughPrice == null ? null : item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice: item.salePriceWithTax,null,null,null,null,null,null,null,null);
//                Path path = new Path("", BuriedPointConstantPath.searchResult, "", "", "", BuriedPointConstantPath.homePage, "", "");
//                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_expose_sku_component, BuriedPointConstant.name_view_sku_card, data, path);
            }
        }
    }

    private String tagDialogTitle;
    private String tagDialogBold;
    private String tagDialogContent;

    private void refreshPageData(ImproveEntity data) {
        if (data.tag == null || data.tag.isEmpty()) {
            improve_type.setVisibility(View.GONE);
        } else {
            improve_type.setVisibility(View.VISIBLE);
            improve_type.setText(data.tag);
        }
        if (data.tagDesc == null || data.tagDesc.isEmpty()) {
            improve_desc.setText("");
        } else {
            improve_desc.setText(data.tagDesc);
        }
        switch (improveType) {
            case "11":
                tagDialogTitle = "运费优惠说明";
                tagDialogBold = null;
//                tagDialogBold = "运费" + data.deliverAmount + "元，" + improve_desc.getText().toString();
                tagDialogContent = "实际运费优惠，以订单结算页结果为准";
                break;
            case "8":
                int value = Integer.parseInt(promotionType);
                if (value >= 3500 && value <= 4600) {//优惠券
                    tagDialogTitle = "凑单优惠说明";
                    tagDialogBold = data.tag;
                    tagDialogContent = "实际是否满足券使用条件，以结算页结果为准";
                } else {
                    tagDialogTitle = "通用促销优惠说明";
                    tagDialogBold = data.tag;
                    tagDialogContent = "按参加促销的所有商品计算优惠";
                }
                break;
        }
    }

    @OnClick({R.id.btn_back, R.id.retry, R.id.improve_detail_icon, R.id.goto_cart_layout, R.id.filter_deliverType, R.id.sort_saleNum, R.id.filter_price})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_back:
                pop();
                break;
            case R.id.retry:
                params.firstPage();
                resetAndGetImproveData();
                break;
            case R.id.improve_detail_icon:
                ShowCallDialog();
                break;
            case R.id.goto_cart_layout:
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    start(CartContainerFragment.newInstance());//修改bug--WALMART-1975
                    popTo(MainFragment.class, false);//跳转到一级菜单的购物车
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
                if (searchViewModel.defaultDelivery.getValue() == null) {
                    defaultDeliverCode = 1;
                } else {
                    defaultDeliverCode = searchViewModel.defaultDelivery.getValue().deliveryCode;
                }
                if (params.getDeliveryCode() != defaultDeliverCode) {
                    params.setDeliveryCode(defaultDeliverCode);
                    refreshDeliverImageText(defaultDeliverCode, true);
                } else {
                    params.setDeliveryCode(0);
                    refreshDeliverImageText(defaultDeliverCode, false);
                }
                params.firstPage();
                resetAndGetImproveData();
                break;
            case R.id.sort_saleNum:
                cb_sort_saleNum.setChecked(true);
                cb_price.setChecked(false);
                String text = sort_saleNum_name.getText().toString();
                filterView.showImproveSortView(FilterView.FROM_IMPROVE, false, text, (closeClick, name, fieldType, sortType) -> {
                    cb_sort_saleNum.setChecked(false);
                    if (closeClick) {
                        return;
                    }
                    sort_saleNum_name.setText(name);
//                    if (fieldType.equals(FieldType.SALE_NUM)) {
//                        sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//                    } else {
                    sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
//                    }

                    params.setField(fieldType);
                    params.setSortBy(sortType);
                    params.firstPage();
                    resetAndGetImproveData();
                });
                break;
            case R.id.filter_price:
                cb_sort_saleNum.setChecked(false);
                cb_price.setChecked(true);
                filterView.showImprovePriceView(FilterView.FROM_IMPROVE, params.getPriceRange(), (closeClick, name, priceRange) -> {
                    cb_price.setChecked(false);
                    if (closeClick) {
                        return;
                    }
                    params.setPriceRange(priceRange);
                    params.firstPage();

                    if (name.equals("全部")) {
                        name = "价格区间";
                        filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    } else {
                        filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    }
//                    filter_price_name.setText(name);
                    resetAndGetImproveData();
                });
                break;
        }
    }

    private BaseBottomSheetDialog bottomSheetDialog;

    private void ShowCallDialog() {
        if (bottomSheetDialog != null && bottomSheetDialog.isShowing()) {
            return;
        }
        bottomSheetDialog = new BaseBottomSheetDialog(requireContext());
        View inflateCard = View.inflate(getActivity(), R.layout.dialog_improve_tip, null);
        TextView title = inflateCard.findViewById(R.id.policy_title);
        title.setText(tagDialogTitle);
        TextView bold = inflateCard.findViewById(R.id.policy_bold);
        if (tagDialogBold == null || tagDialogBold.isEmpty()) {
            bold.setVisibility(View.GONE);
        } else {
            bold.setText(tagDialogBold);
        }
        TextView content = inflateCard.findViewById(R.id.policy_content);
        content.setText(tagDialogContent);
        inflateCard.findViewById(R.id.policy_close).setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.setContentView(inflateCard);
        bottomSheetDialog.setOnDismissListener(dialog -> bottomSheetDialog = null);
        bottomSheetDialog.show();
    }

    private void refreshDeliverImageText(int defaultDeliverCode, boolean selected) {
        switch (defaultDeliverCode) {
            case 1:
                if (selected) {
                    filter_deliverType_name.setImageResource(R.drawable.text_jisuda_selected);
                } else {
                    filter_deliverType_name.setImageResource(R.drawable.text_jisuda_unselected);
                }
                break;
            case 2:
                if (selected) {
                    filter_deliverType_name.setImageResource(R.drawable.text_zhunshida_selected);
                } else {
                    filter_deliverType_name.setImageResource(R.drawable.text_zhunshida_unselected);
                }
                break;
            case 3:
                if (selected) {
                    filter_deliverType_name.setImageResource(R.drawable.text_quanchengpei_selected);
                } else {
                    filter_deliverType_name.setImageResource(R.drawable.text_quanchengpei_unselected);
                }
                break;
        }
    }

    private void resetAndGetImproveData() {
        mAdapter.setNewData(new ArrayList<>());
        noDataLayout.setVisibility(View.GONE);
        improveViewModel.getImproveData(ImproveOrderFragment.this, params, storeId, true);
    }

    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
    }

    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
    }

    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {

    }

    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        Log.e("indexPage", "1onLoadMore=" + params.getPageNum() + "");
        if (!isStartReadyLoad && improveViewModel.isHaveNext) {
            Log.e("indexPage", "2onLoadMore=" + params.getPageNum() + "");
            params.nextPage();
            improveViewModel.getImproveData(ImproveOrderFragment.this, params, storeId, false);
        }
    }


    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.couponGoods;
        path.pageId = improveType.equals("11") ? freight_id : StringUtil.isEmpty(promotionId) ? storeId : promotionId;
        path.pageName = "凑单页";
        return path;
    }
}