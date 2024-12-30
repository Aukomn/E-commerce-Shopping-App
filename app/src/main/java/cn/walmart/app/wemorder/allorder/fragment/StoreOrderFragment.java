package cn.walmart.app.wemorder.allorder.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.model.LatLng;
import com.chinapay.mobilepayment.utils.Utils;

import java.util.Collections;
import java.util.Objects;

import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemother.flutter.StoreOrderFlutterActivity;
import cn.walmart.app.wemother.login.AccountHelper;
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


            } else if ("newPageWithData".equals(call.method)) {
                fullRoute = route +
                        "?uid=" + uid +
                        "&token=" + token +
                        "&latitude=" + lat.latitude +
                        "&longitude=" + lat.longitude +
                        "&extraObjectParam=" + call.argument("data");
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
