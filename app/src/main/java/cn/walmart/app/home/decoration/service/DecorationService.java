package cn.walmart.app.home.decoration.service;


import com.chad.library.adapter4.BaseQuickAdapter;
import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.ArrayList;
import java.util.List;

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
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;

public class DecorationService {

    private BaseQuickAdapter<?, ?> serviceAdapter;
    private ServiceType serviceType;

    public DecorationService(HyperBaseFragment fragment, DecorationViewModel viewModel) {
        serviceAdapter = new TwoColumnHandler(fragment, viewModel).build();
    }

    public DecorationService(ServiceType type, List<? extends EngineEntity> list, HyperBaseFragment fragment, DecorationViewModel viewModel) {
        serviceType = type;
        switch (type) {
            case SERVICE_BANNER:
                serviceAdapter = new MainNavigationHandler(fragment, viewModel).build();
                break;
            case SERVICE_HEAT:
                serviceAdapter = new HotPictureHandler(fragment, viewModel).build();
                break;
            case SERVICE_TABS:
                serviceAdapter = new CategoryTabHandler(fragment, viewModel).build();
                break;
            case SERVICE_COUPON:
                serviceAdapter = new CouponWidgetHandler(fragment, viewModel).build();
                break;
            case SERVICE_WINDOW:
                serviceAdapter = new DisplayWindowHandler(fragment, viewModel).build();
                break;
            case SERVICE_NEW_TRY:
                serviceAdapter = new CustomerNewTryBuyHandler(fragment, viewModel).build();
                break;
            case SERVICE_TWO_COLUMN:
                serviceAdapter = new TwoColumnHandler(fragment, viewModel).build();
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
