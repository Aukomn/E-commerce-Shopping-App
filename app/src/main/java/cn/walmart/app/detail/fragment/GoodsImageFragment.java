package cn.walmart.app.detail.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentGoodsImageBinding;
import cn.walmart.app.detail.adapter.ImageAdapter;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsImageFragment extends HyperBaseFragment {

    public static SupportFragment newInstance(ArrayList<String> images) {
        GoodsImageFragment fragment = new GoodsImageFragment();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("images", images);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentGoodsImageBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGoodsImageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initArguments();
        initView();
        initListener();
    }

    private void initArguments() {
        if (getIntentData() == null || getIntentData().isEmpty()) {
            showToast("缺少 images 参数");
            pop();
        }
    }

    private ArrayList<String> getIntentData() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("images");
    }

    private void initView() {
        binding.viewPager.setAdapter(new ImageAdapter(getIntentData()));
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                binding.tvToolbarTitle.setText(String.format(Locale.getDefault(), "%d / %d", position + 1, Objects.requireNonNull(getIntentData()).size()));
            }
        });
    }

    private void initListener() {
        binding.toolbar.setNavigationOnClickListener(v -> pop());
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(false).init();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
