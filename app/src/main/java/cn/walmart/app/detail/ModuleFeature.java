package cn.walmart.app.detail;

import android.view.View;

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
        viewModel.goodsFeature.observe(activity, it -> {
            if (it == null || it.isEmpty()) {
                binding.webFeature.setVisibility(View.GONE);
                return;
            }
            binding.webFeature.setVisibility(View.VISIBLE);
            StringBuilder builder = new StringBuilder("<head><style>img{max-width: 100%; width:auto; height: auto;}</style></head>");
            for (String content : it) {
                builder.append(content.replaceAll("<p>", "").replaceAll("</p>", ""));
                builder.append("<br/>");
            }
            binding.webFeature.loadDataWithBaseURL(null, builder.toString(), "text/html", "UTF-8", null);
        });
    }

    private void initListener() {

    }

}
