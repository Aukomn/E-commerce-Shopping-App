package cn.walmart.app.home.decoration;

import android.graphics.Color;
import android.os.Handler;
import android.util.Pair;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.github.panpf.recycler.sticky.StickyItemDecorationExtensionsKt;

import org.greenrobot.eventbus.EventBus;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.DecorationWidgetLayoutBinding;
import cn.walmart.app.home.decoration.adapter.CategoryTabItemAdapter;
import cn.walmart.app.home.decoration.base.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.engine.DecorationEngine;
import cn.walmart.app.home.decoration.entity.HomeTabSelectEvent;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.shop.shopdetails.adapter.AllKindsTabAdapter;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.recyclerview.CenterLinearLayoutManager;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;
import kotlin.Unit;

public class DecorationWidget {

    private HyperBaseFragment fragment;
    private DecorationWidgetLayoutBinding binding;
    private DecorationViewModel viewModel;

    private DecorationEngine engine;
    private int tabIndex = -1;

    public DecorationWidget(HyperBaseFragment fragment, DecorationWidgetLayoutBinding binding) {
        this.fragment = fragment;
        this.binding = binding;
        this.viewModel = new ViewModelProvider(fragment).get(DecorationViewModel.class);
        fragment.initBaseViewModel(viewModel);
    }

    public void onCreatedView() {
        initArguments();
        initViewModel();
        initView();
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

        viewModel.engineMainListPagination.observe(fragment, pagination -> {
            if (viewModel.engineDecorationList.getValue() == null) return;
            if (pagination.throwable != null) {
                if (binding.refreshLayout.isRefreshing()) {
                    binding.refreshLayout.finishRefresh();
                }
                engine.setLoadState(new LoadState.Error(pagination.throwable));
            } else {
                engine.setLoadState(new LoadState.NotLoading(!pagination.hasMore));
            }
        });

        viewModel.decorationTabBgColor.observe(fragment, bgColor -> {
            binding.mainStickyContainerLayout.setBackgroundColor(Color.parseColor(bgColor));
        });

        viewModel.engineDecorationList.observe(fragment, decoration -> {
            if (decoration.isEmpty()) return;
            if (binding.refreshLayout.isRefreshing()) {
                binding.refreshLayout.finishRefresh();
            }
            if (!engine.getDecorationList().isEmpty()) {
                engine.clearAllService();
                engine.getMainService().initServiceData(Collections.emptyList());
            }
            engine.registerDecorationService(decoration.stream()
                    .map(it -> {
                        boolean isTowColumn = it.getServiceType() == ServiceType.SERVICE_TWO_COLUMN;
                        if (it.getServiceType() == ServiceType.SERVICE_TABS) {
                            tabIndex = it.getEngineIndex();
                        }
                        return new DecorationService(it.getServiceType(), isTowColumn ? it.getEngineList() : List.of(it), fragment, viewModel);
                    })
                    .collect(Collectors.toList())
            );
        });
        viewModel.engineTabsList.observe(fragment, tabs -> {
            setAllKindTabsWindow(tabs);
        });
        viewModel.engineTabsTop.observe(fragment, tabs -> {
            setAllKindTopTabs(tabs);
        });
    }

    private void initView() {
        engine = new DecorationEngine(new DecorationService(fragment, viewModel), getHyperLoadMoreAdapter());
        engine.setAutoLoadMore(true);
        engine.setPreloadSize(viewModel.fetchPagination().pageSize);
        binding.recyclerView.setAdapter(engine.getDecorationEngine());
        binding.recyclerView.setItemAnimator(null);
        binding.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, OrientationHelper.VERTICAL));
        binding.recyclerView.addItemDecoration(new StaggeredDividerItemDecoration(8, Color.TRANSPARENT));
        binding.refreshLayout.setOnRefreshListener(refreshLayout -> onRefreshView());
        //addStickyItemDecorationWithItemType();
        binding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (binding.recyclerView == null) return;
                StaggeredGridLayoutManager staggeredGridLayoutManager = (StaggeredGridLayoutManager) binding.recyclerView.getLayoutManager();
                int[] position = staggeredGridLayoutManager.findFirstVisibleItemPositions(null);
                if (tabIndex != -1 && position[0] >= tabIndex) {
                    binding.allKindTabsTop.llTabs.setVisibility(View.VISIBLE);
                } else {
                    binding.allKindTabsTop.llTabs.setVisibility(View.GONE);
                }
            }
        });
    }

    private void addStickyItemDecorationWithItemType() {
        StickyItemDecorationExtensionsKt.addStickyItemDecorationWithItemType(binding.recyclerView, new int[]{ServiceType.SERVICE_TABS.getItemType()},
                builder -> {
                    builder.showInContainer(binding.mainStickyContainerLayout);
                    return Unit.INSTANCE;
                }
        );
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
        return loadMoreAdapter;
    }

    public void initData() {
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

    private AllKindsTabAdapter mAllKindsAdapter;
    private CategoryTabItemAdapter mAllKindsTopAdapter;
    private CenterLinearLayoutManager topTabsLayoutManager;

    private void setAllKindTabsWindow(List<ThreeColumnsTitle> allCate) {
        if (mAllKindsAdapter == null) {
            binding.allKindTabs.rvAllTabs.setLayoutManager(new GridLayoutManager(fragment.getContext(), 3));
            mAllKindsAdapter = new AllKindsTabAdapter(allCate);
            binding.allKindTabs.rvAllTabs.setAdapter(mAllKindsAdapter);
            mAllKindsAdapter.setOnItemClickListener((baseQuickAdapter, view, selectPos) -> {
                ThreeColumnsTitle bean = mAllKindsAdapter.getData().get(selectPos);
                if (bean.getCheck()) {
                    return;
                }
                mAllKindsAdapter.getData().forEach(item -> item.setCheck(false));
                bean.setCheck(true);
                mAllKindsAdapter.notifyDataSetChanged();
                if (mAllKindsTopAdapter != null) {
                    mAllKindsTopAdapter.notifyDataSetChanged();
                }
                viewModel.engineGoodsStyle.put(bean.getModuleId(), bean.getTemplateVariableBean());
                EventBus.getDefault().post(new HomeTabSelectEvent(selectPos, 1));
                viewModel.loadNewMainListData(String.valueOf(bean.getModuleId()), ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner());
                EventBus.getDefault().post(new HomeTabSelectEvent(0, 2));
                binding.allKindTabs.layoutAllKinds.setVisibility(View.GONE);
            });
            binding.allKindTabs.ivClose.setOnClickListener(v -> binding.allKindTabs.layoutAllKinds.setVisibility(View.GONE));
            binding.allKindTabs.emptyArea.setOnClickListener(v -> binding.allKindTabs.layoutAllKinds.setVisibility(View.GONE));
        } else {
            mAllKindsAdapter.setNewData(allCate);
        }
        binding.allKindTabs.layoutAllKinds.setVisibility(View.VISIBLE);
    }

    private void setAllKindTopTabs(Pair<List<ThreeColumnsTitle>, String> data) {
        List<ThreeColumnsTitle> allCate = data.first;
        if (allCate == null || allCate.size() == 0) {
            binding.allKindTabsTop.llTabs.setVisibility(View.GONE);
            return;
        }
        String backColor = data.second;
        if (!StringUtil.isEmpty(backColor)) {
            binding.allKindTabsTop.llTabs.setBackgroundColor(Color.parseColor(backColor));
        }
        if (mAllKindsTopAdapter == null) {
            mAllKindsTopAdapter = new CategoryTabItemAdapter(allCate);
            mAllKindsTopAdapter.setOnItemClickListener((baseQuickAdapter, view, selectPos) -> {
                ThreeColumnsTitle bean = mAllKindsTopAdapter.getData().get(selectPos);
                if (bean.getCheck()) {
                    return;
                }
                mAllKindsTopAdapter.getData().forEach(item -> item.setCheck(false));
                bean.setCheck(true);
                mAllKindsTopAdapter.notifyDataSetChanged();
                viewModel.engineGoodsStyle.put(bean.getModuleId(), bean.getTemplateVariableBean());
                EventBus.getDefault().post(new HomeTabSelectEvent(selectPos, 1));
                if (allCate.size() > 4){
                    smoothScrollToPos(selectPos);
                }
                viewModel.loadNewMainListData(String.valueOf(bean.getModuleId()), ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner());
            });
            if (allCate.size() > 4) {
                binding.allKindTabsTop.ivTabArrow.setVisibility(View.VISIBLE);
                binding.allKindTabsTop.ivTabArrow.setOnClickListener(v -> {
                    setAllKindTabsWindow(mAllKindsTopAdapter.getData());
                });
                topTabsLayoutManager = new CenterLinearLayoutManager(fragment.getContext(), RecyclerView.HORIZONTAL, false);
                binding.allKindTabsTop.rvCategoryFilter.setLayoutManager(topTabsLayoutManager);
                if (binding.allKindTabsTop.rvCategoryFilter.getItemDecorationCount() == 0) {
                    binding.allKindTabsTop.rvCategoryFilter.addItemDecoration(new VerticalDividerItemDecoration.Builder(fragment.getContext())
                            .colorResId(R.color.color_transparent)
                            .sizeResId(R.dimen.dp_3)
                            .build());
                }
            } else {
                binding.allKindTabsTop.ivTabArrow.setVisibility(View.GONE);
                binding.allKindTabsTop.rvCategoryFilter.setLayoutManager(new GridLayoutManager(fragment.getContext(), allCate.size()));
            }
            binding.allKindTabsTop.rvCategoryFilter.setAdapter(mAllKindsTopAdapter);
        } else {
            mAllKindsTopAdapter.setNewData(allCate);
        }
        if (allCate.size() > 4) {
            for (int i = 0; i < allCate.size(); i++) {
                if (allCate.get(i).getCheck()) {
                    smoothScrollToPos(i);
                }
            }
        }
    }

    private void smoothScrollToPos(int pos) {
        if (binding.allKindTabsTop.rvCategoryFilter != null && pos != RecyclerView.NO_POSITION && topTabsLayoutManager != null) {
            new Handler().postDelayed(
                    () -> topTabsLayoutManager.smoothScrollToPosition(binding.allKindTabsTop.rvCategoryFilter, new RecyclerView.State(), pos),
                    500);
        }
    }

    public void refreshTopTabs() {
        if (mAllKindsTopAdapter != null) {
            mAllKindsTopAdapter.notifyDataSetChanged();
            if (mAllKindsTopAdapter.getData()!= null && mAllKindsTopAdapter.getData().size() > 4){
                for (int i = 0; i < mAllKindsTopAdapter.getData().size(); i++) {
                    if (mAllKindsTopAdapter.getData().get(i).getCheck()) {
                        smoothScrollToPos(i);
                    }
                }
            }
        }
        if (binding.allKindTabsTop.llTabs.getVisibility() == View.GONE) {
            if (binding.recyclerView == null) {
                return;
            }
            StaggeredGridLayoutManager staggeredGridLayoutManager = (StaggeredGridLayoutManager) binding.recyclerView.getLayoutManager();
            int[] position = staggeredGridLayoutManager.findFirstVisibleItemPositions(null);
            View view1 = staggeredGridLayoutManager.getChildAt(tabIndex - position[0]);
            binding.recyclerView.smoothScrollBy(0, view1.getTop());
        }
    }

}
