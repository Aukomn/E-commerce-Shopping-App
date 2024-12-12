package cn.walmart.app.detail;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.Locale;

import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityGoodsImageBinding;
import cn.walmart.app.detail.adapter.ImageAdapter;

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

    private ArrayList<String> getIntentData() {
        ArrayList<String> images = getIntent().getStringArrayListExtra("images");
        return (images != null && !images.isEmpty()) ? images : new ArrayList<>();
    }

    private void initView() {
        binding.viewPager.setAdapter(new ImageAdapter(getIntentData()));
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                binding.tvToolbarTitle.setText(String.format(Locale.getDefault(), "%d / %d", position + 1, getIntentData().size()));
            }
        });
    }

    private void initListener() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

}
