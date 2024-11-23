package cn.walmart.app.detail;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityGoodsDetailBinding;

public class GoodsDetailActivity extends HyperBaseActivity {

    private ActivityGoodsDetailBinding binding;

    private int productInfoTop, reviewsTop, featureTop;
    private int appBarHeight;
    private int statusBarHeight;
    private int dividerHeight; // 分割线高度

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGoodsDetailBinding.inflate(LayoutInflater.from(this));
        ImmersionBar.with(this)
                .titleBar(binding.tabLayout)
                .statusBarDarkFont(true)
                .init();
        setContentView(binding.getRoot());
        initView();
        initListener();
    }

    private void initView() {

        binding.appBarLayout.setOutlineProvider(null);

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("商品"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("评价"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("详情"));

        appBarHeight = binding.appBarLayout.getHeight();
        statusBarHeight = ImmersionBar.getStatusBarHeight(this);

        LinearLayoutCompat linearLayoutCompat = (LinearLayoutCompat) binding.nestedScrollView.getChildAt(0);
        if (linearLayoutCompat != null) {
            dividerHeight = linearLayoutCompat.getDividerDrawable() != null ? linearLayoutCompat.getDividerDrawable().getIntrinsicHeight() : 0;
        }

        binding.getRoot().getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                binding.getRoot().getViewTreeObserver().removeOnGlobalLayoutListener(this);
                productInfoTop = binding.moduleProductInfo.getRoot().getTop();
                reviewsTop = binding.moduleReviews.getRoot().getTop() - dividerHeight;
                featureTop = binding.moduleFeature.getRoot().getTop() - 2 * dividerHeight;
            }
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.nestedScrollView.setOnScrollChangeListener((View.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                float alpha = Math.min(1, scrollY / (300 * getResources().getDisplayMetrics().density));
                binding.tabLayout.setAlpha(alpha);
                updateTabSelection(scrollY);
            });
        } else {
            binding.nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                float alpha = Math.min(1, scrollY / (300 * getResources().getDisplayMetrics().density));
                binding.tabLayout.setAlpha(alpha);
                updateTabSelection(scrollY);
            });
        }
    }

    private void initListener() {
        binding.ivBack.setOnClickListener(v -> finish());
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                int y = 0;
                switch (position) {
                    case 0:
                        y = productInfoTop;
                        break;
                    case 1:
                        y = reviewsTop;
                        break;
                    case 2:
                        y = featureTop;
                        break;
                }
                binding.nestedScrollView.smoothScrollTo(0, y);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void updateTabSelection(int scrollY) {
        int targetScrollY = scrollY + statusBarHeight + appBarHeight;
        if (targetScrollY < reviewsTop) {
            binding.tabLayout.setScrollPosition(0, 0, true);
        } else if (targetScrollY < featureTop) {
            binding.tabLayout.setScrollPosition(1, 0, true);
        } else {
            binding.tabLayout.setScrollPosition(2, 0, true);
        }
    }

}
