package cn.walmart.app.detail;

import androidx.appcompat.app.AppCompatActivity;

import cn.walmart.app.databinding.ModuleFeatureBinding;

public class ModuleFeature {

    private ModuleFeatureBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleFeature(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleFeatureBinding binding) {
        this.binding = binding;
        this.activity = activity;
        this.viewModel = viewModel;
        initViewModel();
        initListener();
    }

    private void initViewModel() {

    }

    private void initListener() {

    }

}
