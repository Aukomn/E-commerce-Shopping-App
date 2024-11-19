package com.yijiago.ecstore.flutter;

import android.content.Context;

import java.util.Collections;

import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.FlutterEngineCache;
import io.flutter.embedding.engine.dart.DartExecutor;

/**
 * @author j0d0pdy
 */
public final class FlutterEngineHandler {
    public static final String KEY_ENGINE = "engineId";

    public static final String ENGINE_ID_SGO = "ScanFlutterEngine";
    public static final String ENGINE_ID_ORDER = "OrderFlutterEngine";

    private FlutterEngineHandler() {
    }

    public static FlutterEngineHandler instance() {
        return InstanceHolder.INSTANCE;
    }

    private static class InstanceHolder {
        private static final FlutterEngineHandler INSTANCE = new FlutterEngineHandler();
    }

    public void init(Context context) {
        initSgoFlutterEngine(context);
        initOrderFlutterEngine(context);
    }

    private void initSgoFlutterEngine(Context context) {
        FlutterEngine sgoFlutterEngine = new FlutterEngine(context);
        sgoFlutterEngine.getDartExecutor()
                .executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault(), Collections.singletonList("main"));
        FlutterEngineCache
                .getInstance()
                .put(ENGINE_ID_SGO, sgoFlutterEngine);
    }

    private void initOrderFlutterEngine(Context context) {
        FlutterEngine orderFlutterEngine = new FlutterEngine(context);
        orderFlutterEngine.getDartExecutor()
                .executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault(), Collections.singletonList("order"));
        FlutterEngineCache
                .getInstance()
                .put(ENGINE_ID_ORDER, orderFlutterEngine);
    }

    public FlutterEngine getEngine(String engineId) {
        return FlutterEngineCache.getInstance().get(engineId);
    }
}
