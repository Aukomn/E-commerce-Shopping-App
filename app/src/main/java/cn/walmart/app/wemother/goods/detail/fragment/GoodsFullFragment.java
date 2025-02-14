package cn.walmart.app.wemother.goods.detail.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.tabs.TabLayoutMediator;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentGoodsFullBinding;
import cn.walmart.app.wemother.goods.detail.adapter.GoodsFullAdapter;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsFullFragment extends HyperBaseFragment {

    public static SupportFragment newInstance(String videoUrl, ArrayList<String> smallImages,ArrayList<String> images, int type, int index) {
        GoodsFullFragment fragment = new GoodsFullFragment();
        Bundle bundle = new Bundle();
        bundle.putString("videoUrl", videoUrl);
        bundle.putStringArrayList("smallImages", smallImages);
        bundle.putStringArrayList("images", images);
        bundle.putInt("type", type);
        bundle.putInt("index", index);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentGoodsFullBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGoodsFullBinding.inflate(inflater, container, false);
        binding.appBar.setBackgroundColor(Color.TRANSPARENT);
        binding.appBar.setOutlineProvider(null);
        return binding.getRoot();
    }

    private String getVideoUrl() {
        if (getArguments() == null) return null;
        return getArguments().getString("videoUrl", null);
    }

    private ArrayList<String> getSmallImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("smallImages");
    }

    private ArrayList<String> getImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("images");
    }

    private int getType() {
        if (getArguments() == null) return 0;
        return getArguments().getInt("type", 0);
    }

    private int getIndex() {
        if (getArguments() == null) return 0;
        return getArguments().getInt("index", 0);
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initArguments();
        initView();
        initListener();
    }

    private void initArguments() {
        if (getVideoUrl() == null || getImages() == null || getImages().isEmpty()) {
            showToast("缺少重要参数");
            pop();
        }
    }

    private void initView() {
        binding.viewPager.setAdapter(new GoodsFullAdapter(this, getVideoUrl(), getSmallImages(),getImages(), getIndex()));
        binding.viewPager.setUserInputEnabled(false);
        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("视频");
                            break;
                        case 1:
                            tab.setText("图片");
                            break;
                    }
                }
        ).attach();
    }

    private void initListener() {
        binding.ivBack.setOnClickListener(v -> pop());
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(binding.tabLayout).statusBarDarkFont(false).init();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
