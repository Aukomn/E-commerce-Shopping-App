package cn.walmart.app.home.decoration.service;


import com.chad.library.adapter4.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.home.decoration.adapter.CategoryTabAdapter;
import cn.walmart.app.home.decoration.adapter.MainNavigationAdapter;
import cn.walmart.app.home.decoration.adapter.TwoColumnWaterfallAdapter;
import cn.walmart.app.home.decoration.engine.inf.EngineEntity;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;

public class DecorationService {

    private BaseQuickAdapter<?, ?> serviceAdapter;

    public DecorationService(ServiceType type, List<? extends EngineEntity> list) {
        switch (type) {
            case SERVICE_BANNER:
                serviceAdapter = new MainNavigationAdapter(ServiceType.SERVICE_BANNER.getItemType());
                break;
            case SERVICE_TABS:
                serviceAdapter = new CategoryTabAdapter(ServiceType.SERVICE_TABS.getItemType());
                break;
            case SERVICE_TWO_COLUMN:
                serviceAdapter = new TwoColumnWaterfallAdapter(ServiceType.SERVICE_TWO_COLUMN.getItemType());
                break;
        }
        submitListSafely(list);
    }

    public void loadMoreData(List<? extends EngineEntity> list) {
        addAllListSafely(list);
    }

    // 添加一个安全的提交列表方法
    @SuppressWarnings("unchecked")
    private void submitListSafely(List<? extends EngineEntity> list) {
        ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).submitList(list);
    }

    @SuppressWarnings("unchecked")
    private void addAllListSafely(List<? extends EngineEntity> list) {
        ((BaseQuickAdapter<EngineEntity, EngineViewHolder>) serviceAdapter).addAll(list);
    }

    public BaseQuickAdapter<?, ?> getAdapter() {
        return serviceAdapter;
    }

}
