package cn.walmart.app.home.decoration;

import android.graphics.Color;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.chad.library.adapter4.loadState.LoadState;
import com.chad.library.adapter4.loadState.trailing.TrailingLoadStateAdapter;
import com.github.panpf.recycler.sticky.StickyItemDecorationExtensionsKt;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.DecorationWidgetLayoutBinding;
import cn.walmart.app.home.decoration.adapter.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.engine.DecorationEngine;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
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
        if (getTypeParams() == null) fragment.pop();
    }

    private String getTypeParams() {
        if (fragment.getArguments() == null) return null;
        return fragment.getArguments().getString("type", null);
    }

    private String getIdParams() {
        if (fragment.getArguments() == null) return null;
        return fragment.getArguments().getString("id", null);
    }

    private void initViewModel(){

        viewModel.engineMainListInit.observe(fragment, mainList -> {
            engine.getMainService().initServiceData(mainList);
            engine.setLoadState(new LoadState.NotLoading(false));
        });

        viewModel.engineMainListLoad.observe(fragment, mainList -> {
            engine.getMainService().loadServiceData(mainList);
            engine.setLoadState(new LoadState.NotLoading(false));
        });

        viewModel.engineDecorationList.observe(fragment, decoration -> {
            engine.registerDecorationService(decoration.stream()
                    .map(new Function<PlatformPageMultiItem, DecorationService>() {
                        @Override
                        public DecorationService apply(PlatformPageMultiItem item) {
                            DecorationService decorationService = new DecorationService(item.getServiceType(), List.of(item));
                            if (item.getServiceType() == ServiceType.SERVICE_COUPON){//优惠券
                                viewModel.requestCouponListData(decorationService,String.valueOf(item.getModuleListBean().getId()));
                            }else if (item.getServiceType() == ServiceType.SERVICE_WINDOW){//橱窗
                                viewModel.requestDisplayWindowGoodsListData(decorationService,item.getModuleListBean().getId(),item.getModuleListBean().getGroupKeys());
                            }else if (item.getServiceType() == ServiceType.SERVICE_TWO_COLUMN){//推荐商品

                            }else if (item.getServiceType() == ServiceType.SERVICE_NEW_TRY){//新人尝鲜价
                                viewModel.requestNewTryGoodsListData(decorationService,item.getModuleListBean().getId());
                            }
                            return decorationService;
                        }
                    })
                    .collect(Collectors.toList())
            );
        });
    }

    private void initView() {
        HyperLoadMoreAdapter loadMoreAdapter = new HyperLoadMoreAdapter();
        loadMoreAdapter.setOnLoadMoreListener(new TrailingLoadStateAdapter.OnTrailingListener() {
            @Override
            public void onLoad() {
                viewModel.loadMainListData("440304", "20056-1-2.37883,20270-3-10.082261");
            }

            @Override
            public void onFailRetry() {
            }
        });
        loadMoreAdapter.setAutoLoadMore(true);
        loadMoreAdapter.setPreloadSize(20);
        engine = new DecorationEngine(new DecorationService(), loadMoreAdapter);
        binding.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, OrientationHelper.VERTICAL));
        binding.recyclerView.setAdapter(engine.getDecorationEngine());
        StickyItemDecorationExtensionsKt.addStickyItemDecorationWithItemType(binding.recyclerView, new int[]{ServiceType.SERVICE_TABS.getItemType()},
                builder -> {
                    builder.showInContainer(binding.mainStickyContainerLayout);
                    return Unit.INSTANCE;
                }
        );
        binding.recyclerView.addItemDecoration(
                new StaggeredDividerItemDecoration(8, Color.TRANSPARENT)
        );
    }

    private void initData() {
        viewModel.initDecorationPage(getTypeParams(), getIdParams(), "440300", "440304", 114.012133, 22.544656, "20056-1-2.328533%2C20270-3-10.131548");
    }

    public void onDestroyView() {
        fragment = null;
        viewModel = null;
        binding = null;
    }

}
