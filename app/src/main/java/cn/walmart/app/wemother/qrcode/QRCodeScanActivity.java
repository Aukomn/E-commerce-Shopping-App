package cn.walmart.app.wemother.qrcode;

import android.annotation.SuppressLint;
import android.view.View;

import cn.walmart.app.R;
import cn.walmart.app.base.activity.BaseActivity;
import cn.walmart.app.wemother.qrcode.fragment.QRCodeScanFragment;


/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/17 21:01
 * @description : 扫一扫
 */
public class QRCodeScanActivity extends BaseActivity {
    @Override
    protected int getLayoutId() {
        return R.layout.activity_scan;
    }

    @SuppressLint("WrongConstant")
    @Override
    protected void init(View view) {

        getSupportFragmentManager()    //
                .beginTransaction()
                .add(R.id.fragment_container, QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_WULIU))
                .commit();

    }
}

