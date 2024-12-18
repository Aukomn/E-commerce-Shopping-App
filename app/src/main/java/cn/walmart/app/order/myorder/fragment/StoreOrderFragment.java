package cn.walmart.app.order.myorder.fragment;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Objects;

import cn.walmart.app.flutter.StoreOrderFlutterActivity;
import cn.walmart.app.login.AccountHelper;
import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.android.FlutterFragment;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.dart.DartExecutor;
import io.flutter.plugin.common.MethodChannel;

/**
 * @author j0d0pdy
 */
public class StoreOrderFragment extends FlutterFragment {
    @Nullable
    @Override
    public FlutterEngine provideFlutterEngine(@NonNull Context context) {
        FlutterEngine engine = super.provideFlutterEngine(context);

        if (engine == null) {
            return null;
        }

        final String mobile = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getMobile();
        final String uid = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        final String token = AccountHelper.getInstance().getToken();
        engine.getNavigationChannel().setInitialRoute("/sgo/order?uid=" + uid + "&mobile="
                + mobile + "&token=" + token);
        engine.getDartExecutor()
                .executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault(), Collections.singletonList("order"));

        MethodChannel orderChannel = new MethodChannel(engine.getDartExecutor(), "cn.walmart.app/order_channel");

        orderChannel.setMethodCallHandler((call, result) -> {
            if ("newPage".equals(call.method)) {
                String route = Objects.requireNonNull(call.argument("route"));
                String fullRoute = route +
                        "&uid=" + uid +
                        "&mobile=" + mobile +
                        "&token=" + token;
                startActivity(new FlutterActivity.NewEngineIntentBuilder(StoreOrderFlutterActivity.class)
                        .dartEntrypointArgs(Collections.singletonList("order"))
                        .initialRoute(fullRoute)
                        .build(Objects.requireNonNull(getActivity())));
            }
        });

        return engine;
    }
}
