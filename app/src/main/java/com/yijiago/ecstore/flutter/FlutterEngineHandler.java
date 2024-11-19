package com.yijiago.ecstore.flutter;

import android.content.Context;
import android.content.Intent;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.yijiago.ecstore.base.App;

import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.FlutterEngineCache;
import io.flutter.plugin.common.MethodChannel;
import kotlin.UninitializedPropertyAccessException;
import timber.log.Timber;

/**
 * @author j0d0pdy
 */
public final class FlutterEngineHandler {
    public static final String KEY_ENGINE = "engineId";
    public static final String KEY_ENTRY = "entry";

    public static final String ENGINE_ID_SGO = "ScanFlutterEngine";
    public static final String ENGINE_ID_ORDER = "OrderFlutterEngine";

    public static final String ENTRY_SGO = "mainSgo";
    public static final String ENTRY_ORDER = "mainOrder";

    private static final String NATIVE_TO_FLUTTER_CHANNEL = "cn.walmart.scan/routeChannel";

    private FlutterEngine flutterEngine;
    private FlutterEngine orderFlutterEngine;

    private MethodChannel methodChannel;
    private MethodChannel orderMethodChannel;

    private FlutterEngineHandler() {
    }

    public static FlutterEngineHandler instance() {
        return InstanceHolder.INSTANCE;
    }

    private static class InstanceHolder {
        private static final FlutterEngineHandler INSTANCE = new FlutterEngineHandler();
    }

    public void initFlutterEngine(Context context) {
        flutterEngine = new FlutterEngine(context);
//        flutterEngine.getDartExecutor().executeDartEntrypoint(new DartExecutor.DartEntrypoint(FlutterInjector.instance().flutterLoader().findAppBundlePath(), "mainSgo"));
        FlutterEngineCache
                .getInstance()
                .put(ENGINE_ID_SGO, flutterEngine);
        methodChannel =
                new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(), NATIVE_TO_FLUTTER_CHANNEL);

        methodChannel.setMethodCallHandler((call, result) -> {
            if ("newPage".equals(call.method)) {
                Timber.tag("FlutterEngineHandler").d("newPage:%s", call.argument("pageName"));
                LocalBroadcastManager.getInstance(App.getInstance()).
                        sendBroadcast(new Intent("startNewPage"));

                result.success("success");

            } else {
                Timber.tag("FlutterEngineHandler").w("unknown method%s", call.method);
                result.success("failed");
            }
        });
    }

    public void initOrderFlutterEngine(Context context) {
        orderFlutterEngine = new FlutterEngine(context);
//        orderFlutterEngine.getDartExecutor().executeDartEntrypoint(new DartExecutor.DartEntrypoint(FlutterInjector.instance().flutterLoader().findAppBundlePath(), "mainOrder"));
        FlutterEngineCache
                .getInstance()
                .put(ENGINE_ID_ORDER, orderFlutterEngine);
        orderMethodChannel =
                new MethodChannel(orderFlutterEngine.getDartExecutor().getBinaryMessenger(), NATIVE_TO_FLUTTER_CHANNEL);

        orderMethodChannel.setMethodCallHandler((call, result) -> {
            if ("newPage".equals(call.method)) {
                Timber.tag("FlutterEngineHandler").d("newPage:%s", call.argument("pageName"));
                LocalBroadcastManager.getInstance(App.getInstance()).
                        sendBroadcast(new Intent("startNewPage"));

                result.success("success");

            } else {
                Timber.tag("FlutterEngineHandler").w("unknown method%s", call.method);
                result.success("failed");
            }
        });
    }

    public FlutterEngine getEngine(String engineId) {
        return FlutterEngineCache.getInstance().get(engineId);
    }

    public void setSgoStartRoute(String route) {
        if (flutterEngine != null) {
            methodChannel.invokeMethod("setInitialRoute", route);
        } else {
            throw new UninitializedPropertyAccessException("Flutter engine not initialised call initFlutterEngine() first");
        }
    }

    public void setOrderStartRoute(String route) {
        if (orderFlutterEngine != null) {
            orderMethodChannel.invokeMethod("setInitialRoute", route);
        } else {
            throw new UninitializedPropertyAccessException("Flutter engine not initialised call initFlutterEngine() first");
        }
    }
}
