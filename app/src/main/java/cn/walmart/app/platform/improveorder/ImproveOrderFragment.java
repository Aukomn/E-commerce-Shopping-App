package cn.walmart.app.platform.improveorder;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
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
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.category.SortType;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.fragment.SearchViewModel;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.FilterView;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class ImproveOrderFragment extends BaseFragment implements OnLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_PROMOTION_ID = "EXTRA_PROMOTION_ID";

    public static ImproveOrderFragment newInstance(String promotionId) {
        ImproveOrderFragment fragment = new ImproveOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PROMOTION_ID, promotionId);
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

    private ImproveViewModel improveViewModel;
    private SearchViewModel searchViewModel;
    private CategoryProductReq params = new CategoryProductReq();
    private CategoryProductAdapter mAdapter = new CategoryProductAdapter(new ArrayList<>());
    private List<FilterEntity.DeliveryDTO> filterList = new ArrayList<>();
    private String promotionId;

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EventBus.getDefault().register(this);
        promotionId = getArguments().getString(EXTRA_PROMOTION_ID);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        EventBus.getDefault().unregister(this);
    }

    @OnClick({R.id.btn_back, R.id.goto_cart_layout, R.id.filter_deliverType, R.id.sort_saleNum, R.id.filter_price})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_back:
                pop();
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
                filterView.showImproveDeliverView(this.filterList, new CategoryPopup.ImproveDeliverCallback() {
                    @Override
                    public void callback(String name, int deliverCode) {
                        params.setDeliveryCode(deliverCode);
                        params.firstPage();
                        filter_deliverType_name.setText(name);
                        if (deliverCode == 0) {
                            filter_deliverType_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                        } else {
                            filter_deliverType_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                        }
                        getData();
                    }
                });
                break;
            case R.id.sort_saleNum:
                filterView.showImproveSortView(new CategoryPopup.ImproveSortCallback() {
                    @Override
                    public void callback(String name, String fieldType, int sortType) {
                        params.setField(fieldType);
                        params.setSortBy(sortType);
                        params.firstPage();

                        sort_saleNum_name.setText(name);
                        if (fieldType.equals(FieldType.SALE_NUM)) {
                            sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                        } else {
                            sort_saleNum_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                        }
                        getData();
                    }
                });
                break;
            case R.id.filter_price:
                filterView.showImprovePriceView(new CategoryPopup.ImprovePriceCallback() {
                    @Override
                    public void callback(String name, float low, float high) {
                        params.setField(FieldType.PRICE);
                        params.setSortBy(SortType.DEFAULT);
                        params.setPriceRange(low + "," + high);
                        params.firstPage();

                        filter_price_name.setText(name);
                        if (low != 0 || high != 0) {
                            filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                        } else {
                            filter_price_name.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                        }
                        getData();
                    }
                });
                break;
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
        });

        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        searchViewModel.filterData.observe(getViewLifecycleOwner(), data -> {
            this.filterList.clear();
            this.filterList.addAll(data);
            if (!this.filterList.isEmpty()) {
                filter_deliverType_name.setText(this.filterList.get(0).deliveryName);
            }
        });
        searchViewModel.getFilter(this);

        getData();
    }

    private void getData() {
        improveViewModel.getImproveData(ImproveOrderFragment.this, params, promotionId, true);
    }

    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        GoodsDetailActivity.startActivity(getContext(), String.valueOf(data.getMpId()));
    }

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

    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {

    }

    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        params.nextPage();
        improveViewModel.getImproveData(ImproveOrderFragment.this, params, promotionId, true);
        refreshLayout.finishLoadMore();
    }

    protected void getCartInfo(String mpId, int minPurchaseQty, int minPurchaserTurn, int multiple, GoodsSearchBean.ProductList productData) {
//        Map<String, Object> options = new HashMap<>();
//        options.put("areaCode", "130302");
//        options.put("v", "1.2");
//        options.put("platformId", "3");
//        options.put("companyId", "2100001");
//        options.put("receiverId", "");
//        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
//        if (latLng != null) {
//            options.put("longitude", latLng.longitude);
//            options.put("latitude", latLng.latitude);
//        } else {
//            options.put("longitude", "0");
//            options.put("latitude", "0");
//        }
//        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
//        if (!TextUtils.isEmpty(sessionId)) {
//            options.put("sessionId", sessionId);
//        }
//        RetrofitClient.getInstance().getNewApiService().cartList(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
//            int cartNum = 0;
//            int size = result.getMerchantList().get(0).getProductGroups().size();
//            for (int i = 0; i < size; i++) {
//                cartList.addAll(result.getMerchantList().get(0).getProductGroups().get(i).getProductList());
//            }
//            for (CartListBean.ProductList data : cartList) {
//                if (data.getMpId() == Long.parseLong(mpId)) {
//                    cartNum = data.getNum();
//                }
//            }
//
//            int num = 1;
//            if (cartNum < minPurchaseQty) {
//                //num = data.getMinPurchaseQty();
//                //补全
//                num = minPurchaseQty - cartNum;
//            } else {
//                if (multiple == 1) {
//                    if (cartNum % minPurchaseQty != 0) {
//                        num = minPurchaseQty - cartNum % minPurchaseQty;
//                    } else {
//                        num = minPurchaseQty;
//                    }
//                } else {
//                    num = 1;
//                }
//            }
//
//            addCart(this, mpId, productData, num);
//        }, throwable -> {
//            addCart(this, mpId, productData, minPurchaseQty);
//            Timber.e(throwable, throwable.getMessage());
//        });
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
}
