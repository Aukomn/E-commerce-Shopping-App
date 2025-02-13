package cn.walmart.app.home.decoration.engine;

import androidx.recyclerview.widget.ConcatAdapter;

import com.chad.library.adapter4.QuickAdapterHelper;
import com.chad.library.adapter4.loadState.LoadState;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.home.decoration.base.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.service.DecorationService;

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

    public void setPreloadSize(int size) {
        if (engineHelper.getTrailingLoadStateAdapter() == null) return;
        engineHelper.getTrailingLoadStateAdapter().setPreloadSize(size);
    }

    public void setAutoLoadMore(boolean autoLoadMore) {
        if (engineHelper.getTrailingLoadStateAdapter() == null) return;
        engineHelper.getTrailingLoadStateAdapter().setAutoLoadMore(autoLoadMore);
    }

    public DecorationService findItemServiceByIndex(int index) {
        return itemService.get(index);
    }

    public void setLoadState(LoadState loadState) {
        engineHelper.setTrailingLoadState(loadState);
    }

    public void clearAllService() {
        itemService.clear();
        engineHelper.clearBeforeAdapters();
    }

    public ConcatAdapter getDecorationEngine() {
        return engineHelper.getAdapter();
    }

    public List<DecorationService> getDecorationList() {
        return itemService;
    }

    public DecorationService getMainService() {
        return mainService;
    }

}
