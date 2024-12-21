package cn.walmart.app.order.myorder.fragment;

import android.os.Bundle;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.model.LatLng;
import com.chinapay.mobilepayment.utils.Utils;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.flutter.StoreOrderFlutterActivity;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.login.AccountHelper;
import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.android.FlutterFragment;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.plugins.util.GeneratedPluginRegister;
import io.flutter.plugin.common.MethodChannel;

/**
 * @author j0d0pdy
 */
public class StoreOrderFragment extends FlutterFragment {
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.setPackageName(Objects.requireNonNull(getContext()).getPackageName());
    }

    @Override
    public void configureFlutterEngine(@NonNull FlutterEngine flutterEngine) {
        super.configureFlutterEngine(flutterEngine);
        GeneratedPluginRegister.registerGeneratedPlugins(flutterEngine);
        registerMethodChannel(flutterEngine);
    }

    private void registerMethodChannel(FlutterEngine engine) {
        MethodChannel orderChannel = new MethodChannel(engine.getDartExecutor(), "cn.walmart.app/order_channel");
        final String uid = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        final String token = AccountHelper.getInstance().getToken();


        orderChannel.setMethodCallHandler((call, result) -> {
            String route = Objects.requireNonNull(call.argument("route"));
            String entryPoint = Objects.requireNonNull(call.argument("entryPoint"));
            LatLng lat = ShareInfo.getInstance().getLatLng();
            if (lat == null) {
                lat = LocationAddressInfo.buildDefault().latLng;
            }

            String fullRoute = null;
            if ("newPage".equals(call.method)) {
                fullRoute = route +
                        getConnectSymbol(route) + "uid=" + uid +
                        "&token=" + token +
                        "&latitude=" + lat.latitude +
                        "&longitude=" + lat.longitude;


            } else if ("newPageWithObject".equals(call.method)) {
                byte[] data = ((String) Objects.requireNonNull(call.argument("data"))).getBytes(StandardCharsets.UTF_8);
                final String base64 = Base64.encodeToString(data, Base64.NO_WRAP);

                Log.d("scan order", "base64:====>" + base64);

                fullRoute = route +
                        "?uid=" + uid +
                        "&token=" + token +
                        "&latitude=" + lat.latitude +
                        "&longitude=" + lat.longitude +
                        "&extraObjectParam=" + base64;
            }

            if (fullRoute == null) {
                result.success("");
                return;
            }

            startActivity(new FlutterActivity.NewEngineIntentBuilder(StoreOrderFlutterActivity.class)
                    .dartEntrypointArgs(Collections.singletonList(entryPoint))
                    .initialRoute(fullRoute)
                    .build(Objects.requireNonNull(getActivity())));

            result.success("");
        });
    }

    private String getConnectSymbol(String route) {
        if (route.contains("?")) {
            return "&";
        }

        return "?";
    }

}
