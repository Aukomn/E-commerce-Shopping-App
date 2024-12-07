package cn.walmart.app.detail;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.youth.banner.Banner;
import com.youth.banner.listener.OnPageChangeListener;

import java.util.ArrayList;
import java.util.Locale;

import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityGoodsImageBinding;
import cn.walmart.app.detail.adapter.BannerMultipleTypesAdapter;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;

public class GoodsImageActivity extends HyperBaseActivity {

    private ActivityGoodsImageBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGoodsImageBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ImmersionBar.with(this)
                .titleBar(binding.toolbar)
                .statusBarDarkFont(false)
                .init();
        initIntent();
        initView();
        initListener();
    }

    private void initIntent() {
        if (getIntentData().isEmpty()) {
            showToast("缺少 images 参数");
            finish();
        }
    }

    private ArrayList<GoodsBannerBean> getIntentData() {
        ArrayList<GoodsBannerBean> images = getIntent().getParcelableArrayListExtra("images");
        return (images != null && !images.isEmpty()) ? images : new ArrayList<>();
    }

    private void initView() {
        binding.tvToolbarTitle.setText(String.format(Locale.getDefault(), "1 / %d", getIntentData().size()));
        Banner<GoodsBannerBean, BannerMultipleTypesAdapter> banner = binding.banner;
        banner.addBannerLifecycleObserver(this);
        banner.setAdapter(new BannerMultipleTypesAdapter(this, getIntentData()));
    }

    private void initListener() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.banner.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                binding.tvToolbarTitle.setText(String.format(Locale.getDefault(), "%d / %d", (position + 1), getIntentData().size()));
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

}
