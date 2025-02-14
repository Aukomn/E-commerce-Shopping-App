package cn.walmart.app.wemother.goods.detail.fragment;

import android.graphics.Color;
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
import cn.walmart.app.wemother.goods.detail.adapter.ImageAdapter;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsImageFragment extends HyperBaseFragment {

    public static SupportFragment newInstance(ArrayList<String> smallImages,ArrayList<String> images, int index) {
        GoodsImageFragment fragment = new GoodsImageFragment();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("smallImages", smallImages);
        bundle.putStringArrayList("images", images);
        bundle.putInt("index", index);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentGoodsImageBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGoodsImageBinding.inflate(inflater, container, false);
        binding.appBar.setBackgroundColor(Color.TRANSPARENT);
        binding.appBar.setOutlineProvider(null);
        return binding.getRoot();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initArguments();
        initView();
        initListener();
    }

    private void initArguments() {
        if (getImages() == null || getImages().isEmpty()) {
            showToast("缺少 images 参数");
            pop();
        }
    }

    private ArrayList<String> getSmallImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("smallImages");
    }
    private ArrayList<String> getImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("images");
    }

    private int getIndex() {
        if (getArguments() == null) return 0;
        return getArguments().getInt("index", 0);
    }

    private void initView() {
        binding.viewPager.setAdapter(new ImageAdapter(getSmallImages(),getImages()));
        binding.viewPager.setCurrentItem(getIndex(), false);
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                if (binding!=null){
                    binding.tvToolbarTitle.setText(String.format(Locale.getDefault(), "%d / %d", position + 1, Objects.requireNonNull(getImages()).size()));
                }
            }
        });
    }

    private void initListener() {
        binding.ivAppBack.setOnClickListener(v -> pop());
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
