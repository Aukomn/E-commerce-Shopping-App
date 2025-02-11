package cn.walmart.app.home.decoration.engine;

import androidx.recyclerview.widget.ConcatAdapter;

import com.chad.library.adapter4.QuickAdapterHelper;
import com.chad.library.adapter4.loadState.LoadState;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.home.decoration.base.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;

public class DecorationEngine {

    private QuickAdapterHelper engineHelper;

    private final DecorationService mainService;
    private final List<DecorationService> itemService;

    public DecorationEngine(DecorationService service, HyperLoadMoreAdapter hyperLoadMoreAdapter) {
        mainService = service;
        itemService = new ArrayList<>();
        initDecorationEngine(hyperLoadMoreAdapter);
    }

    private void initDecorationEngine(HyperLoadMoreAdapter hyperLoadMoreAdapter) {
        engineHelper = new QuickAdapterHelper.Builder(mainService.getAdapter())
                .setTrailingLoadStateAdapter(hyperLoadMoreAdapter)
                .setConfig(new ConcatAdapter.Config.Builder()
                        .setIsolateViewTypes(false)
                        .setStableIdMode(ConcatAdapter.Config.StableIdMode.ISOLATED_STABLE_IDS)
                        .build()
                )
                .build();
    }

    public void registerDecorationService(List<DecorationService> service) {
        service.stream().filter(it -> it.getAdapter() != null)
                .forEach(it -> {
                    itemService.add(it);
                    engineHelper.addBeforeAdapter(it.getAdapter());
                });
    }

    public void unregisterDecorationService(List<DecorationService> service) {
        service.stream().filter(it -> it.getAdapter() != null)
                .forEach(it -> {
                    itemService.remove(it);
                    engineHelper.removeAdapter(it.getAdapter());
                });
    }

    public void setPreloadSize(int size) {
        if (engineHelper.getTrailingLoadStateAdapter() != null) {
            engineHelper.getTrailingLoadStateAdapter().setPreloadSize(size);
        }
    }

    public DecorationService getMainService() {
        return mainService;
    }

    public List<DecorationService> findItemService(ServiceType serviceType) {
        return itemService.stream().filter(it -> it.getServiceType() == serviceType).collect(Collectors.toList());
    }

    public DecorationService findItemService(int index) {
        return itemService.get(index);
    }

    public void setLoadState(LoadState loadState) {
        engineHelper.setTrailingLoadState(loadState);
    }

    public ConcatAdapter getDecorationEngine() {
        return engineHelper.getAdapter();
    }

    public void clearAllService() {
        engineHelper.clearBeforeAdapters();
    }

}
