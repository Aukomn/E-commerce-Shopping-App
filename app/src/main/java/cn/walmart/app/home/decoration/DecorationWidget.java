package cn.walmart.app.home.decoration;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.github.panpf.recycler.sticky.StickyItemDecorationExtensionsKt;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.DecorationWidgetLayoutBinding;
import cn.walmart.app.home.decoration.base.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.engine.DecorationEngine;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import kotlin.Unit;

public class DecorationWidget {

    private HyperBaseFragment fragment;
    private DecorationWidgetLayoutBinding binding;
    private DecorationViewModel viewModel;

    private DecorationEngine engine;

    public DecorationWidget(HyperBaseFragment fragment, DecorationWidgetLayoutBinding binding) {
        this.fragment = fragment;
        this.binding = binding;
        this.viewModel = new ViewModelProvider(fragment).get(DecorationViewModel.class);
    }

    public void onCreatedView() {
        initArguments();
        initViewModel();
        initView();
        initData();
    }

    private void initArguments() {
        if (getTypeParams() == null) {
            fragment.showToast("参数传递错误,缺少type!");
        }
    }

    private String getTypeParams() {
        if (fragment.getArguments() == null) return null;
        return fragment.getArguments().getString("type", null);
    }

    private String getIdParams() {
        if (fragment.getArguments() == null) return null;
        return fragment.getArguments().getString("id", null);
    }

    private void initViewModel() {

        viewModel.engineMainListInit.observe(fragment, mainList -> {
            engine.getMainService().initServiceData(mainList);
        });

        viewModel.engineMainListLoad.observe(fragment, loadList -> {
            engine.getMainService().loadServiceData(loadList);
        });

        viewModel.engineMainListAddCart.observe(fragment, pair -> {
            List<GoodsListItemBean> items = (List<GoodsListItemBean>) engine.getMainService().getAdapter().getItems();
            GoodsListItemBean goodsListItemBean = items.get(pair.first);
            goodsListItemBean.setAddNum(Integer.parseInt(pair.second));
            engine.getMainService().getAdapter().notifyItemChanged(pair.first);
        });

        viewModel.engineMainListPagination.observe(fragment, pagination -> {
            if (pagination.throwable != null) {
                engine.setLoadState(new LoadState.Error(pagination.throwable));
            } else {
                engine.setLoadState(new LoadState.NotLoading(!pagination.hasMore));
            }
        });

        viewModel.engineDecorationList.observe(fragment, decoration -> {
            if (decoration.isEmpty()) return;
            if (binding.refreshLayout.isRefreshing()) {
                binding.refreshLayout.finishRefresh();
            }
            engine.registerDecorationService(decoration.stream()
                    .map(it -> {
                        if (it.getServiceType() == ServiceType.SERVICE_TWO_COLUMN) {
                            return new DecorationService(it.getServiceType(), it.getEngineList(), fragment, viewModel);
                        }
                        return new DecorationService(it.getServiceType(), List.of(it), fragment, viewModel);
                    })
                    .collect(Collectors.toList())
            );
        });
    }

    private void initView() {
        engine = new DecorationEngine(new DecorationService(fragment, viewModel), getHyperLoadMoreAdapter());
        binding.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, OrientationHelper.VERTICAL));
        binding.recyclerView.setAdapter(engine.getDecorationEngine());
        binding.recyclerView.addItemDecoration(new StaggeredDividerItemDecoration(8, Color.TRANSPARENT));
        StickyItemDecorationExtensionsKt.addStickyItemDecorationWithItemType(binding.recyclerView, new int[]{ServiceType.SERVICE_TABS.getItemType()},
                builder -> {
                    builder.showInContainer(binding.mainStickyContainerLayout);
                    return Unit.INSTANCE;
                }
        );
        binding.refreshLayout.setOnRefreshListener(refreshLayout -> {
            onRefreshView();
        });
    }

    @NonNull
    private HyperLoadMoreAdapter getHyperLoadMoreAdapter() {
        HyperLoadMoreAdapter loadMoreAdapter = new HyperLoadMoreAdapter();
        loadMoreAdapter.setOnLoadMoreListener(new TrailingLoadStateAdapter.OnTrailingListener() {
            @Override
            public void onLoad() {
                viewModel.loadMainListData(ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner());
            }

            @Override
            public void onFailRetry() {
                viewModel.fetchPagination().throwable = null;
                viewModel.loadMainListData(ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner());
            }
        });
        loadMoreAdapter.setAutoLoadMore(true);
        loadMoreAdapter.setPreloadSize(20);
        return loadMoreAdapter;
    }

    private void initData() {
        engine.setLoadState(LoadState.None.INSTANCE);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double longitude = 114.012133;
        double latitude = 22.544656;
        if (latLng != null) {
            longitude = latLng.longitude;
            latitude = latLng.latitude;
        }
        viewModel.initDecorationPage(
                getTypeParams(),
                getIdParams(),
                ShareInfo.getInstance().getCityCode(),
                ShareInfo.getInstance().getAreaCode(),
                longitude, latitude,
                ShareInfo.getInstance().getPositioner()
        );
    }

    public void onRefreshView() {
        engine.clearAllService();
        engine.getMainService().initServiceData(Collections.emptyList());
        viewModel.fetchPagination().init();
        initData();
    }

    public DecorationViewModel getViewModel() {
        return viewModel;
    }

    public void onDestroyView() {
        fragment = null;
        viewModel = null;
        binding = null;
    }

}
