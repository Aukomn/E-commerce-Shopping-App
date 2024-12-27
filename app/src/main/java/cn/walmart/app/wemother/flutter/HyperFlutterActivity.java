package cn.walmart.app.wemother.flutter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chinapay.mobilepayment.global.ResultInfo;
import com.chinapay.mobilepayment.utils.Utils;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.event.RealBackEvent;
import cn.walmart.flutter.plugin_chinapay.ChinaPayPlugin;
import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.plugin.common.MethodChannel;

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
            ResultInfo resultInfo = (ResultInfo) data.getSerializableExtra("resultInfo");
            if (resultInfo != null) {
                String respCode = resultInfo.getRespCode();
                Toast.makeText(this, "应答码：" + respCode, Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void configureFlutterEngine(@NonNull FlutterEngine flutterEngine) {
        super.configureFlutterEngine(flutterEngine);
        registerRealBackPlugin(flutterEngine);
    }

    private void registerRealBackPlugin(FlutterEngine flutterEngine){
        MethodChannel orderChannel = new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(),
                "cn.walmart.app/real_back_channel");
        orderChannel.setMethodCallHandler((call, result) -> {
            if ("back".equals(call.method)) {
                EventBus.getDefault().post(new RealBackEvent());
                finish();
            }
        });
    }

}
