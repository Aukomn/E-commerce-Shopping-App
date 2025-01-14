package cn.walmart.app.home.decoration.engine;

import androidx.recyclerview.widget.ConcatAdapter;

import com.chad.library.adapter4.QuickAdapterHelper;

import cn.walmart.app.home.decoration.adapter.HyperLoadMoreAdapter;
import cn.walmart.app.home.decoration.service.DecorationService;

public class DecorationEngine {

    private QuickAdapterHelper engineHelper;

    public DecorationEngine(DecorationService service) {
        initDecorationEngine(service);
    }

    private void initDecorationEngine(DecorationService service) {
        engineHelper = new QuickAdapterHelper.Builder(service.getAdapter())
                .setTrailingLoadStateAdapter(new HyperLoadMoreAdapter())
                .setConfig(new ConcatAdapter.Config.Builder().setIsolateViewTypes(false).build())
                .build();
    }

    public void registerDecorationService(DecorationService... service) {
        for (DecorationService decorationService : service) {
            engineHelper.addBeforeAdapter(decorationService.getAdapter());
        }
    }

    public void unregisterDecorationService(DecorationService... service) {
        for (DecorationService decorationService : service) {
            engineHelper.removeAdapter(decorationService.getAdapter());
        }
    }

    public void setPreloadSize(int size) {
        if (engineHelper.getTrailingLoadStateAdapter() != null) {
            engineHelper.getTrailingLoadStateAdapter().setPreloadSize(size);
        }
    }

    public ConcatAdapter getDecorationEngine() {
        return engineHelper.getAdapter();
    }

}
