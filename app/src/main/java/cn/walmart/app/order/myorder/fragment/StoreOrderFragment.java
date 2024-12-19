package cn.walmart.app.order.myorder.fragment;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.model.LatLng;

import java.util.Collections;
import java.util.Objects;

import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.flutter.StoreOrderFlutterActivity;
import cn.walmart.app.location.LocationAddressInfo;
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
        FlutterEngine engine = new FlutterEngine(context);

        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng == null) {
            latLng = LocationAddressInfo.buildDefault().latLng;
        }

        final String uid = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        final String token = AccountHelper.getInstance().getToken();
        engine.getNavigationChannel().setInitialRoute("/sgo/order?uid=" + uid + "&token=" + token
                + "&latitude=" + latLng.latitude
                + "&longitude=" + latLng.longitude);
        engine.getDartExecutor()
                .executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault(), Collections.singletonList("orderList"));

        registerMethodChannel(engine);

        return engine;
    }

    private void registerMethodChannel(FlutterEngine engine) {
        MethodChannel orderChannel = new MethodChannel(engine.getDartExecutor(), "cn.walmart.app/order_channel");
        final String uid = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        final String token = AccountHelper.getInstance().getToken();

        orderChannel.setMethodCallHandler((call, result) -> {
            if ("newPage".equals(call.method)) {
                String route = Objects.requireNonNull(call.argument("route"));
                String entryPoint = Objects.requireNonNull(call.argument("entryPoint"));
                LatLng lat = ShareInfo.getInstance().getLatLng();
                if (lat == null) {
                    lat = LocationAddressInfo.buildDefault().latLng;
                }
                String fullRoute = route +
                        "&uid=" + uid +
                        "&token=" + token +
                        "&latitude=" + lat.latitude +
                        "&longitude=" + lat.longitude;

                startActivity(new FlutterActivity.NewEngineIntentBuilder(StoreOrderFlutterActivity.class)
                        .dartEntrypointArgs(Collections.singletonList(entryPoint))
                        .initialRoute(fullRoute)
                        .build(Objects.requireNonNull(getActivity())));
            }
        });
    }
}
