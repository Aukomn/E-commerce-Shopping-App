package cn.walmart.app.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.shuyu.gsyvideoplayer.GSYVideoManager;

import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityGoodsVideoBinding;

public class GoodsVideoActivity extends HyperBaseActivity {

    private ActivityGoodsVideoBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGoodsVideoBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ImmersionBar.with(this)
                .titleBar(binding.toolbar)
                .statusBarDarkFont(false)
                .init();
        initIntent();
        initView();
        initListener();
    }

    private void initListener() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initIntent() {
        if (getIntentData() == null) {
            showToast("缺少 videoUrl 参数");
            finish();
        }
    }

    private String getIntentData() {
        return getIntent().getStringExtra("videoUrl");
    }

    private void initView() {
        binding.player.setUp(getIntentData(), true, null);
        binding.player.getBackButton().setVisibility(View.GONE);
        binding.player.getFullscreenButton().setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.player.onVideoResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.player.onVideoPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        GSYVideoManager.releaseAllVideos();
    }

}
