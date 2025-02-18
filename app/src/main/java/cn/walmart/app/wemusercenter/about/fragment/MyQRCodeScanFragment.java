package cn.walmart.app.wemusercenter.about.fragment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentScanBinding;


/**
 * 扫描页面
 */
public class MyQRCodeScanFragment extends HyperBaseFragment {
    private FragmentScanBinding binding;
    private int REQUEST_CAMERA_PERMISSION = 100;

    public static MyQRCodeScanFragment newInstance() {
        MyQRCodeScanFragment fragment = new MyQRCodeScanFragment();
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentScanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initView();
        initData();
    }

    private void initView() {

    }

    private void initData() {
        // 检查并请求相机权限
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            startScan();
        }
    }

    private void startScan() {
        /*IntentIntegrator integrator = new IntentIntegrator(getActivity());
        // 设置扫描格式，例如：仅扫描QR Code和Data Matrix。
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        // 设置图像处理质量，范围是0到10，这里设置为6。
        integrator.setBarcodeImageEnabled(true);
        // 设置扫描提示信息
        integrator.setPrompt("Scan a barcode");
        // 设置扫描等待时间，单位是毫秒，这里设置为5000毫秒。
        integrator.setCameraId(5000);
        // 设置横竖屏方向是否锁定
        integrator.setOrientationLocked(false);
        // 启动扫描
        integrator.initiateScan();*/
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startScan();
            } else {
                showToast("请开启相机权限，用于扫描二维码");
            }
        }
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        showToast("扫描返回F"+data);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        //showToast("扫描返回A"+result);
    }
}
