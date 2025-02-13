package cn.walmart.app.home;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentFloorDcBinding;
import cn.walmart.app.home.decoration.DecorationWidget;
import cn.walmart.app.wemutil.ScreenUtils;

public class FloorDcFragment extends HyperBaseFragment {

    private FragmentFloorDcBinding binding;

    private DecorationWidget decorationWidget;

    public static FloorDcFragment newInstance(String id) {
        Bundle args = new Bundle();
        args.putString("type", "2");
        args.putString("id", id);
        FloorDcFragment fragment = new FloorDcFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFloorDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initView();
        initContainer();
        initData();
    }

    private void initView() {
        decorationWidget = new DecorationWidget(this, binding.decorationWidget);
        binding.ivBack.setOnClickListener(v -> pop());
    }

    private void initContainer() {
        decorationWidget.onCreatedView();
        decorationWidget.getViewModel().decorationModuleName.observe(this, name -> {
            binding.tvToolbarTitle.setText(name);
        });
        decorationWidget.getViewModel().decorationBackground.observe(this, bgImage -> {
            Glide.with(this).load(bgImage + getImageWebpUrl() + ScreenUtils.getScreenWidth()).into(binding.ivBackgroundTop);
        });
        decorationWidget.getViewModel().decorationBgColor.observe(this, bgColor -> {
            binding.constraintLayout.setBackgroundColor(Color.parseColor(bgColor));
        });
    }

    private void initData(){
        decorationWidget.initData();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        decorationWidget.onDestroyView();
        binding = null;
    }
}
