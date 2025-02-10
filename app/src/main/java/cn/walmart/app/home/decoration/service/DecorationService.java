package cn.walmart.app.home.decoration.service;


import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_COUPON;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_NEW_TRY;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TABS;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TWO_COLUMN;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_WINDOW;

import com.chad.library.adapter4.BaseQuickAdapter;
import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.home.decoration.adapter.CategoryTabAdapter;
import cn.walmart.app.home.decoration.adapter.CouponWidgetAdapter;
import cn.walmart.app.home.decoration.adapter.CustomerNewTryBuyAdapter;
import cn.walmart.app.home.decoration.adapter.DisplayWindowAdapter;
import cn.walmart.app.home.decoration.adapter.HotPictureAdapter;
import cn.walmart.app.home.decoration.adapter.MainNavigationAdapter;
import cn.walmart.app.home.decoration.adapter.MainNavigationHandler;
import cn.walmart.app.home.decoration.adapter.TwoColumnAdapter;
import cn.walmart.app.home.decoration.base.DecorationHandler;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;

public class DecorationService {

    private BaseQuickAdapter<?, ?> serviceAdapter;
    private DecorationHandler<?> serviceHandler;
    private ServiceType serviceType;

    public DecorationService() {
        serviceAdapter = new TwoColumnAdapter(SERVICE_TWO_COLUMN.getItemType());
    }

    public DecorationService(ServiceType type, List<? extends EngineEntity> list) {
        switch (type) {
            case SERVICE_BANNER:
                serviceType = ServiceType.SERVICE_BANNER;
                serviceAdapter = new MainNavigationAdapter(ServiceType.SERVICE_BANNER.getItemType());
                serviceHandler = new MainNavigationHandler((BaseQuickAdapter<PlatformPageMultiItem, ?>) serviceAdapter);
                break;
            case SERVICE_HEAT:
                serviceType = ServiceType.SERVICE_HEAT;
                serviceAdapter = new HotPictureAdapter(ServiceType.SERVICE_HEAT.getItemType());
                break;
            case SERVICE_TABS:
                serviceType = SERVICE_TABS;
                serviceAdapter = new CategoryTabAdapter(SERVICE_TABS.getItemType());
                break;
            case SERVICE_COUPON:
                serviceType = SERVICE_COUPON;
                serviceAdapter = new CouponWidgetAdapter(SERVICE_COUPON.getItemType());
                break;
            case SERVICE_WINDOW:
                serviceType = SERVICE_WINDOW;
                serviceAdapter = new DisplayWindowAdapter(SERVICE_WINDOW.getItemType());
                break;
            case SERVICE_NEW_TRY:
                serviceType = SERVICE_NEW_TRY;
                serviceAdapter = new CustomerNewTryBuyAdapter(SERVICE_NEW_TRY.getItemType());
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
    public void setTabsAdapterData(String title){
        if (serviceType == SERVICE_TABS){
            ((CategoryTabAdapter)serviceAdapter).setSelectTab(title);
        }
    }
    public void setCouponAdapterData(List<CouponInfo.CouponItem> dataList){
        if (serviceType == SERVICE_COUPON){
            ((CouponWidgetAdapter)serviceAdapter).setGoodsData(dataList);
        }
    }
    public void setWindowAdapterData(List<GoodModuleDataBean.ListObj> goodsList){
        if (serviceType == SERVICE_WINDOW){
            ((DisplayWindowAdapter)serviceAdapter).setGoodsData(goodsList);
        }
    }
    public void setNewTryAdapterData(List<GoodModuleDataBean.ListObj> goodsList){
        if (serviceType == SERVICE_NEW_TRY){
            ((CustomerNewTryBuyAdapter)serviceAdapter).setGoodsData(goodsList);
        }
    }
    public void setGoodsNewData(List<? extends EngineEntity> list){
        if (serviceType == SERVICE_TWO_COLUMN){
            initServiceData(list);
        }
    }

}
