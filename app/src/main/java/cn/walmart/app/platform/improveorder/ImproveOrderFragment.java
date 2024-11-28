package cn.walmart.app.platform.improveorder;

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

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.category.SortType;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.fragment.SearchViewModel;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.FilterView;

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
}
