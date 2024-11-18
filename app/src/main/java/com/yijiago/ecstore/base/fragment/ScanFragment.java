package com.yijiago.ecstore.base.fragment;

import android.graphics.SurfaceTexture;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.ViewUtil;
import com.yijiago.ecstore.widget.scan.CameraManager;

import java.util.List;

import pub.devrel.easypermissions.EasyPermissions;

//扫码结果待处理
//二维码，条形码扫描
public abstract class ScanFragment extends AppBaseFragment implements TextureView.SurfaceTextureListener,
        CameraManager.CameraManagerHandler {

    //相机管理
    private CameraManager mCameraManager;

    //相机预览
    private TextureView mTextureView;

    //是否正在暂停
    private boolean mPausing;

    //是否正在预览
    private boolean mPreviewing;

    @Override
    protected void initialize(LayoutInflater inflater, ViewGroup container, Bundle saveInstanceState) {

        setContentView(R.layout.scan_fragment);
        FrameLayout frameLayout = (FrameLayout) getContentView();
        View view = getContentView(inflater, frameLayout);
        if (view.getParent() == null || view.getParent() != frameLayout) {
            ViewUtil.removeFromParent(view);
            frameLayout.addView(view);
        }

        mCameraManager = new CameraManager(mContext, this);
        mCameraManager.setCameraManagerHandler(this);

        mTextureView = findViewById(R.id.texture);
        mTextureView.setSurfaceTextureListener(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mCameraManager.onDestroy();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        resumeCamera();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();

        pauseCamera();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, mCameraManager);
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        mCameraManager.setPreviewSize(width, height);
        mCameraManager.setSurfaceTexture(surface);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mCameraManager.openCamera();
            }
        }, 300);
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {

    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {


    }

    //暂停相机
    protected void pauseCamera() {
        if (mCameraManager.isCameraInit()) {
            mPausing = true;
            mCameraManager.onPause();
        }
    }

    //重启相机
    protected void resumeCamera() {
        if (mPausing) {
            mCameraManager.onResume();
            mPausing = false;
        }
    }

    //设置开灯状态
    protected String setOpenLamp(boolean open) {
        return mCameraManager.setOpenLamp(open);
    }

    //没有权限 返回true 说明自己提示权限信息
    @Override
    public boolean onPermissionsDenied(@NonNull List<String> permissions) {
        return false;
    }

    //获取内容视图
    public abstract View getContentView(LayoutInflater inflater, FrameLayout container);
}
