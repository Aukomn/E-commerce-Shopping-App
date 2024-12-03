package cn.walmart.app.platform.improveorder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.detail.GoodsDetailFragment;
import cn.walmart.app.dialog.BottomDialog;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.fragment.GoodsDetailsViewModel;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.fragment.SearchAdapter;
import cn.walmart.app.platform.search.fragment.SearchViewModel;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.FilterView;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.ToastUtil;

public class ImproveOrderFragment extends BaseFragment implements OnLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_TYPE = "EXTRA_TYPE";//11运费推荐，8满减+优惠
    private static final String EXTRA_STORE_ID = "EXTRA_STORE_ID";
    private static final String EXTRA_TAG_NAME = "EXTRA_TAG_NAME";
    private static final String EXTRA_TAG_DESC = "EXTRA_TAG_DESC";
    private static final String EXTRA_STORE_LIST = "EXTRA_STORE_LIST";//11必传
    private static final String EXTRA_FIRST_FRONT_CATE_IDS = "EXTRA_FIRST_FRONT_CATE_IDS";//11必传
    private static final String EXTRA_SECOND_FRONT_CATE_IDS = "EXTRA_SECOND_FRONT_CATE_IDS";//11必传
    private static final String EXTRA_THIRD_FRONT_CATE_IDS = "EXTRA_THIRD_FRONT_CATE_IDS";//11必传
    private static final String EXTRA_PROMOTION_ID = "EXTRA_PROMOTION_ID";//8必传
    private static final String EXTRA_PROMOTION_TYPE = "EXTRA_PROMOTION_TYPE";//8必传

    public static ImproveOrderFragment newInstanceTest() {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();

        // 运费凑单
        bundle.putString(EXTRA_TYPE, "11");
        bundle.putString(EXTRA_STORE_ID, "2410160000000308");
        bundle.putString(EXTRA_STORE_LIST, "");
        bundle.putString(EXTRA_TAG_NAME, "运费");
        bundle.putString(EXTRA_TAG_DESC, "满99元免运费");
        bundle.putString(EXTRA_FIRST_FRONT_CATE_IDS, "2410170000000197");
        bundle.putString(EXTRA_SECOND_FRONT_CATE_IDS, "");
        bundle.putString(EXTRA_THIRD_FRONT_CATE_IDS, "2411130000000571");

        // 活动凑单
//        bundle.putString(EXTRA_TYPE, "8");
//        bundle.putString(EXTRA_PROMOTION_ID, "901018017900001");
//        bundle.putString(EXTRA_PROMOTION_TYPE, "100"); //100 活动，200 商品券全场券
//        bundle.putString(EXTRA_TAG_NAME, "满减");
//        bundle.putString(EXTRA_TAG_DESC, "满99元减90元");

        // 券凑单
//        bundle.putString(EXTRA_TYPE, "8");
//        bundle.putString(EXTRA_PROMOTION_ID, "903002241128012");
//        bundle.putString(EXTRA_PROMOTION_TYPE, "200"); //100 活动，200 商品券全场券
//        bundle.putString(EXTRA_TAG_NAME, "优惠");
//        bundle.putString(EXTRA_TAG_DESC, "满100元优惠20元");

        fragment.setArguments(bundle);
        return fragment;
    }

    /**
     * 运费凑单
     */
    public static ImproveOrderFragment newInstanceDeliverFee(String storeId, String deliverName, String deliverDesc, int[] cateIds) {
        String firstCateIds = "";
        String thirdCateIds = "";
        if (cateIds != null || cateIds.length == 3) {
            firstCateIds = cateIds[0] + "";
            thirdCateIds = cateIds[2] + "";
        } else {
            LogUtils.e("Alex", "cateIds参数有误");
        }
        if (deliverName == null || deliverName.isEmpty()) {
            deliverName = "运费凑单";
        }
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TYPE, "11");
        bundle.putString(EXTRA_STORE_ID, storeId);
        bundle.putString(EXTRA_TAG_NAME, deliverName);
        bundle.putString(EXTRA_TAG_DESC, deliverDesc);
        bundle.putString(EXTRA_STORE_LIST, "");
        bundle.putString(EXTRA_FIRST_FRONT_CATE_IDS, firstCateIds);
        bundle.putString(EXTRA_SECOND_FRONT_CATE_IDS, "");
        bundle.putString(EXTRA_THIRD_FRONT_CATE_IDS, thirdCateIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    /**
     * promotionType: 100 活动，200 券
     */
    public static ImproveOrderFragment newInstancePromotion(String promotionId, String promotionType, String tagName, String tagDesc) {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TYPE, "8");
        bundle.putString(EXTRA_PROMOTION_ID, promotionId);
        bundle.putString(EXTRA_PROMOTION_TYPE, promotionType);
        bundle.putString(EXTRA_TAG_NAME, tagName);
        bundle.putString(EXTRA_TAG_DESC, tagDesc);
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
    TextView filter_deliverType_name;
    @BindView(R.id.sort_saleNum_name)
    TextView sort_saleNum_name;
    @BindView(R.id.filter_price_name)
    TextView filter_price_name;
    @BindView(R.id.filterView)
    FilterView filterView;
    @BindView(R.id.tv_cart_badge)
    TextView tv_cart_badge;
    @BindView(R.id.noDataLayout)
    RelativeLayout noDataLayout;
    @BindView(R.id.improve_type)
    TextView improve_type;
    @BindView(R.id.improve_desc)
    TextView improve_desc;

    private ImproveViewModel improveViewModel;
    private SearchViewModel searchViewModel;
    private GoodsDetailsViewModel detailsViewModel;
    private CategoryProductReq params = new CategoryProductReq();
    private SearchAdapter mAdapter = new SearchAdapter(new ArrayList<>());
    private List<FilterEntity.DeliveryDTO> filterList = new ArrayList<>();
    private Long addItemId;
    private String improveType;
    private String promotionId;
    private String promotionType;
    private String storeId;

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle
                                 savedInstanceState) {
        super.onCreate(savedInstanceState);
        improveType = getArguments().getString(EXTRA_TYPE);
        switch (improveType) {
            case "11":
                String storeList = getArguments().getString(EXTRA_STORE_LIST);
                String frontCate1Ids = getArguments().getString(EXTRA_FIRST_FRONT_CATE_IDS);
                String frontCate2Ids = getArguments().getString(EXTRA_SECOND_FRONT_CATE_IDS);
                String frontCate3Ids = getArguments().getString(EXTRA_THIRD_FRONT_CATE_IDS);
                params.setSearchRequestType(11);
                storeId = getArguments().getString(EXTRA_STORE_ID);
                params.setStoreList(storeList);
                params.setFirstFrontCateIds(frontCate1Ids);
                params.setSecondFrontCateIds(frontCate2Ids);
                params.setThirdFrontCateIds(frontCate3Ids);
                break;
            case "8":
                params.setSearchRequestType(8);
                promotionId = getArguments().getString(EXTRA_PROMOTION_ID);
                promotionType = getArguments().getString(EXTRA_PROMOTION_TYPE);
                params.setPromotionId(promotionId);
                params.setPromotionType(promotionType);
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (mAdapter != null && detailsViewModel != null && searchViewModel != null && mAdapter.getData() != null && !mAdapter.getData().isEmpty()) {
            detailsViewModel.getCartCount(ImproveOrderFragment.this);
            searchViewModel.refreshCartItemsTagCount(this, mAdapter.getData());
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(mAdapter);
        refreshLayout.setEnableRefresh(false);
        refreshLayout.setOnLoadMoreListener(this);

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

        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        searchViewModel.filterData.observe(getViewLifecycleOwner(), data -> {
            this.filterList.clear();
            this.filterList.addAll(data);
            if (!this.filterList.isEmpty()) {
                filter_deliverType_name.setText(this.filterList.get(0).deliveryName);
            }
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
        detailsViewModel.addCartSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                showToast("已加入购物车");
                List<CategoryProductEntity> itemList = mAdapter.getData();
                for (int i = 0, len = itemList.size(); i < len; i++) {
                    CategoryProductEntity entity = itemList.get(i);
                    if (entity.mpId == null) {
                        continue;
                    }
                    if (addItemId.compareTo(entity.mpId) == 0) {
                        if (entity.quantityInCart == null) {
                            entity.quantityInCart = 1;
                        } else {
                            entity.quantityInCart++;
                        }
                        mAdapter.notifyItemChanged(i);
                        break;
                    }
                }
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
            addItemId = item.mpId;
            AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(0, 1, item.mpId.toString());
            AddCartReq params = AddCartReq.getParams();
            params.detail = req;
            detailsViewModel.addCart(ImproveOrderFragment.this, params);
        });
        refreshPageData();
//        switch (improveType) {
//            case "11":
//                improve_type.setText("运费优惠");
//                break;
//            case "8":
//                switch (promotionType) {
//                    case "100":
//                        improve_type.setText("满减");
//                        break;
//                    case "200":
//                        improve_type.setText("优惠券");
//                        break;
//                }
//                break;
//        }
        resetAndGetImproveData();
        searchViewModel.getFilter(this);
        detailsViewModel.getCartCount(this);
    }

    private String tagDialogTitle;
    private String tagDialogBold;
    private String tagDialogContent;

    private void refreshPageData() {
        String tagName = getArguments().getString(EXTRA_TAG_NAME);
        String tagDesc = getArguments().getString(EXTRA_TAG_DESC);
        improve_type.setText(tagName);
        improve_desc.setText(tagDesc);
        switch (improveType) {
            case "11":
                tagDialogTitle = "运费优惠说明";
                tagDialogBold = "运费" + 0 + "元，" + tagDesc;
                tagDialogContent = "实际运费优惠，以订单结算页结果为准";
                break;
            case "8":
                switch (promotionType) {
                    case "100":
                        tagDialogTitle = "通用促销优惠说明";
                        tagDialogBold = null;
                        tagDialogContent = "按参加促销的所有商品计算优惠";
                        break;
                    case "200":
                        tagDialogTitle = "优惠券说明";
                        tagDialogBold = null;
                        tagDialogContent = "实际是否满足优惠券使用条件，已结算页结果为准";
                        break;
                }
                break;
        }
        improveViewModel.improveEntity.observe(getViewLifecycleOwner(), data -> {
            if (tagName == null || tagName.isEmpty()) {
                if (data.tag == null || data.tag.isEmpty()) {
                    improve_type.setVisibility(View.GONE);
                } else {
                    improve_type.setVisibility(View.VISIBLE);
                    improve_type.setText(data.tag);
                }
            }
            if (tagDesc == null || tagDesc.isEmpty()) {
                if (data.tag == null) {
                    improve_desc.setText("");
                } else {
                    improve_desc.setText(data.tagDesc);
                }
            }
            if (improveType.equals("11")) {
                tagDialogBold = "运费" + data.deliverAmount + "元，" + improve_desc.getText().toString();
            }
        });
        if (improveType.equals("8")) {
            if (tagName == null || tagName.isEmpty()) {
                improveViewModel.getImproveEntityPromotion(this, promotionId, promotionType, false);
            }
        } else if (improveType.equals("11")) {
            improveViewModel.getImproveEntityDeliverFee(this, storeId, false);
        }
    }

    @OnClick({R.id.btn_back, R.id.improve_detail_icon, R.id.goto_cart_layout, R.id.filter_deliverType, R.id.sort_saleNum, R.id.filter_price})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_back:
                pop();
                break;
            case R.id.improve_detail_icon:
                BottomDialog bottomDialog = new BottomDialog(getActivity()) {
                    @NonNull
                    @Override
                    protected View createContentView() {
                        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_improve_tip, null);
                        TextView title = dialogView.findViewById(R.id.policy_title);
                        title.setText(tagDialogTitle);
                        TextView bold = dialogView.findViewById(R.id.policy_bold);
                        if (tagDialogBold == null || tagDialogBold.isEmpty()) {
                            bold.setVisibility(View.GONE);
                        } else {
                            bold.setText(tagDialogBold);
                        }
                        TextView content = dialogView.findViewById(R.id.policy_content);
                        content.setText(tagDialogContent);
                        dialogView.findViewById(R.id.policy_close).setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dismiss();
                            }
                        });
                        return dialogView;
                    }
                };
                if (tagDialogContent != null && !tagDialogContent.isEmpty()) {
                    bottomDialog.show();
                }
                break;
            case R.id.goto_cart_layout:
                start(CartContainerFragment.newInstance());
                break;
            case R.id.filter_deliverType:
                int deliverCode = params.getDeliveryCode();
                for (FilterEntity.DeliveryDTO deliveryDTO : this.filterList) {
                    if (deliveryDTO.deliveryCode == deliverCode) {
                        deliveryDTO.isSelected = true;
                    } else {
                        deliveryDTO.isSelected = false;
                    }
                }
                filterView.showImproveDeliverView(this.filterList, (name, deliverCode1) -> {
                    params.setDeliveryCode(deliverCode1);
                    params.firstPage();
                    filter_deliverType_name.setText(name);
                    if (deliverCode1 == 0) {
                        filter_deliverType_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    } else {
                        filter_deliverType_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    }
                    resetAndGetImproveData();
                });
                break;
            case R.id.sort_saleNum:
                String text = sort_saleNum_name.getText().toString();
                filterView.showImproveSortView(text, (name, fieldType, sortType) -> {
                    params.setField(fieldType);
                    params.setSortBy(sortType);
                    params.firstPage();

                    sort_saleNum_name.setText(name);
                    if (fieldType.equals(FieldType.SALE_NUM)) {
                        sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    } else {
                        sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    }
                    resetAndGetImproveData();
                });
                break;
            case R.id.filter_price:
                text = filter_price_name.getText().toString();
                filterView.showImprovePriceView(text, (name, priceRange) -> {
                    params.setPriceRange(priceRange);
                    params.firstPage();

                    if (name.equals("全部")) {
                        name = "价格区间";
                    }
                    filter_price_name.setText(name);
                    if (priceRange != null) {
                        filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                    } else {
                        filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                    }
                    resetAndGetImproveData();
                });
                break;
        }
    }

    private void resetAndGetImproveData() {
        mAdapter.setNewData(new ArrayList<>());
        noDataLayout.setVisibility(View.GONE);
        improveViewModel.getImproveData(ImproveOrderFragment.this, params, true);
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
        params.nextPage();
        improveViewModel.getImproveData(ImproveOrderFragment.this, params, true);
        refreshLayout.finishLoadMore();
    }
}
