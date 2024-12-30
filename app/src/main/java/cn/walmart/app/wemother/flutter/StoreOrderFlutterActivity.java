package cn.walmart.app.wemother.flutter;

import androidx.annotation.NonNull;

import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.plugin.common.MethodChannel;

/**
 * @author j0d0pdy
 */
public class StoreOrderFlutterActivity extends FlutterActivity {

    @Override
    public void configureFlutterEngine(@NonNull FlutterEngine flutterEngine) {
        super.configureFlutterEngine(flutterEngine);
        MethodChannel orderChannel = new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(),
                "cn.walmart.app/order_channel");
        orderChannel.setMethodCallHandler((call, result) -> {
            if ("back".equals(call.method)) {
                finish();
            }
        });
    }
}
