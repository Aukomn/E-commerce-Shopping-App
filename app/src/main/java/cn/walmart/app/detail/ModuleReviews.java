package cn.walmart.app.detail;

import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import cn.walmart.app.R;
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
        viewModel.statisticsList.observe(activity, it -> {
            if (it != null && !it.isEmpty()) {
                binding.llReviewsLayout.setVisibility(View.VISIBLE);
                for (EvaluateTag evaluateTag : it) {
                    if (evaluateTag.getKey() != null && evaluateTag.getKey() == 4) {
                        TextView tag = (TextView) activity.getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.llReviewsLayout, false);
                        tag.setText(String.format(Locale.getDefault(), "%s(%d)", evaluateTag.getEvaluateTagName(), evaluateTag.getCount()));
                    }
                }
            } else {
                binding.llReviewsLayout.setVisibility(View.GONE);
            }
        });
    }

    private void initListener() {

    }

}
