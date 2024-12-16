package cn.walmart.app.flutter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.chinapay.mobilepayment.global.ResultInfo;
import com.chinapay.mobilepayment.utils.Utils;

import cn.walmart.flutter.plugin_chinapay.ChinaPayPlugin;
import io.flutter.embedding.android.FlutterActivity;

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

}
