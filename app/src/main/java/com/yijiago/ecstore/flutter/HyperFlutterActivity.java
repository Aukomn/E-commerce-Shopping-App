package com.yijiago.ecstore.flutter;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chinapay.mobilepayment.global.ResultInfo;
import com.chinapay.mobilepayment.utils.Utils;

import java.util.Objects;

import cn.walmart.flutter.plugin_chinapay.ChinaPayPlugin;
import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.embedding.engine.dart.DartExecutor;

/**
 * @author j0d0pdy
 */
public class HyperFlutterActivity extends FlutterActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Utils.setPackageName(getContext().getPackageName());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ChinaPayPlugin.REQ_CODE && data != null) {
            ResultInfo resultInfo = (ResultInfo)
                    data.getSerializableExtra("resultInfo");
            if (resultInfo != null) {
                String respCode = resultInfo.getRespCode();
//                String respMsg = resultInfo.getRespMsg();
//                String orderInfo = resultInfo.getOrderInfo();

                Toast.makeText(this, "应答码：" +
                        respCode, Toast.LENGTH_LONG).show();
            }
        }
    }

    @Nullable
    @Override
    public FlutterEngine provideFlutterEngine(@NonNull Context context) {
        String engineId = getIntent().getStringExtra(FlutterEngineHandler.KEY_ENGINE);
        return FlutterEngineHandler.instance().getEngine(engineId);
    }

    @Override
    public void configureFlutterEngine(@NonNull FlutterEngine flutterEngine) {
        super.configureFlutterEngine(flutterEngine);
        flutterEngine.getDartExecutor().executeDartEntrypoint(new DartExecutor.DartEntrypoint(getAppBundlePath(),
                Objects.requireNonNull(getIntent().getStringExtra(FlutterEngineHandler.KEY_ENTRY))));
    }
}
