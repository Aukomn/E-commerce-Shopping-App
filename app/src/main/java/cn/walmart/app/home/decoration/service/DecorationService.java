package cn.walmart.app.home.decoration.service;


import com.chad.library.adapter4.BaseQuickAdapter;
import com.chad.library.adapter4.BaseSingleItemAdapter;

import java.util.List;

import cn.walmart.app.home.decoration.adapter.MainNavigationAdapter;
import cn.walmart.app.home.decoration.adapter.TwoColumnWaterfallAdapter;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

public class DecorationService {

    private BaseQuickAdapter<?, ?> serviceAdapter;

    public DecorationService(ServiceType type) {
        switch (type) {
            case SERVICE_BANNER:
                serviceAdapter = new MainNavigationAdapter(ServiceType.SERVICE_BANNER.getItemType());
                break;
            case SERVICE_TWO_COLUMN:
                serviceAdapter = new TwoColumnWaterfallAdapter(ServiceType.SERVICE_TWO_COLUMN.getItemType());
                break;
        }
    }

    public void initServiceData(List<? extends EngineEntity> list){
        submitListSafely(list);
    }

    public void loadServiceData(List<? extends EngineEntity> list) {
        addAllListSafely(list);
    }

    // 添加一个安全的提交列表方法
    @SuppressWarnings("unchecked")
    private void submitListSafely(List<? extends EngineEntity> list) {
        if(serviceAdapter instanceof DecorationSingleAdapter){
            ((BaseSingleItemAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).setItem(list.stream().findFirst().get());
        }else{
            ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).submitList(list);
        }

    }

    @SuppressWarnings("unchecked")
    private void addAllListSafely(List<? extends EngineEntity> list) {
        ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).addAll(list);
    }

    public BaseQuickAdapter<?, ?> getAdapter() {
        return serviceAdapter;
    }

}
