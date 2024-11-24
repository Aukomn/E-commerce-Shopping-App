package cn.walmart.app.detail;

import androidx.appcompat.app.AppCompatActivity;

import cn.walmart.app.databinding.ModuleReviewsBinding;

public class ModuleReviews {

    private ModuleReviewsBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleReviews(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleReviewsBinding binding) {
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
