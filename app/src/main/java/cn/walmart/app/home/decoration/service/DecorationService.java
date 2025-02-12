package cn.walmart.app.home.decoration.service;


import com.chad.library.adapter4.BaseQuickAdapter;
import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.adapter.CategoryTabHandler;
import cn.walmart.app.home.decoration.adapter.CouponWidgetHandler;
import cn.walmart.app.home.decoration.adapter.CustomerNewTryBuyHandler;
import cn.walmart.app.home.decoration.adapter.DisplayWindowHandler;
import cn.walmart.app.home.decoration.adapter.HotPictureHandler;
import cn.walmart.app.home.decoration.adapter.MainNavigationHandler;
import cn.walmart.app.home.decoration.adapter.TwoColumnHandler;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;
import cn.walmart.app.home.decoration.DecorationViewModel;

public class DecorationService {

    private BaseQuickAdapter<?, ?> serviceAdapter;
    private ServiceType serviceType;

    public DecorationService(HyperBaseFragment fragment, DecorationViewModel viewModel) {
        BaseFragment mFragment = fragment;
        if (fragment.getClass().getName().contains("HomeDcFragment")) {
            mFragment = (BaseFragment) fragment.getParentFragment();
        }
        serviceAdapter = new TwoColumnHandler(mFragment, viewModel, this).build();
    }

    public DecorationService(ServiceType type, List<? extends EngineEntity> list, HyperBaseFragment fragment, DecorationViewModel viewModel) {
        serviceType = type;
        BaseFragment mFragment = fragment;
        if (fragment.getClass().getName().contains("HomeDcFragment")) {
            mFragment = (BaseFragment) fragment.getParentFragment();
        }
        switch (type) {
            case SERVICE_BANNER:
                serviceAdapter = new MainNavigationHandler(mFragment, viewModel).build();
                break;
            case SERVICE_HEAT:
                serviceAdapter = new HotPictureHandler(mFragment, viewModel).build();
                break;
            case SERVICE_TABS:
                serviceAdapter = new CategoryTabHandler(mFragment, viewModel).build();
                break;
            case SERVICE_COUPON:
                serviceAdapter = new CouponWidgetHandler(mFragment, viewModel, this).build();
                break;
            case SERVICE_WINDOW:
                serviceAdapter = new DisplayWindowHandler(mFragment, viewModel).build();
                break;
            case SERVICE_NEW_TRY:
                serviceAdapter = new CustomerNewTryBuyHandler(mFragment, viewModel).build();
                break;
            case SERVICE_TWO_COLUMN:
                serviceAdapter = new TwoColumnHandler(mFragment, viewModel, this).build();
                break;
        }
        initServiceData(list);
    }

    public void initServiceData(List<? extends EngineEntity> list) {
        submitListSafely(list);
    }

    public void loadServiceData(List<? extends EngineEntity> list) {
        addAllListSafely(list);
    }

    // 添加一个安全的提交列表方法
    @SuppressWarnings("unchecked")
    private void submitListSafely(List<? extends EngineEntity> list) {
        if (list == null) list = new ArrayList<>();
        if (serviceAdapter == null) return;
        if (serviceAdapter instanceof DecorationSingleAdapter) {
            if (list.isEmpty()) return;
            ((BaseSingleItemAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).setItem(list.stream().findFirst().get());
        } else {
//            int size = ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).getItems().size();
//            if (size > 0) {
//                ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).getItems().clear();
//                serviceAdapter.notifyItemRangeRemoved(0, size);
//            }
//            ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).setItems(list);
//            serviceAdapter.notifyItemRangeInserted(0, list.size());
            ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).submitList(list);
        }
    }

    @SuppressWarnings("unchecked")
    private void addAllListSafely(List<? extends EngineEntity> list) {
        if (list == null) return;
        if (list.isEmpty()) return;
        if (serviceAdapter == null) return;
        ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).addAll(list);
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public BaseQuickAdapter<?, ?> getAdapter() {
        return serviceAdapter;
    }


}
