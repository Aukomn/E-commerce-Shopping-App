package cn.walmart.app.detail;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.databinding.ModuleReviewsBinding;
import cn.walmart.app.detail.utils.ReviewsUtil;

public class ModuleReviews {

    private final ModuleReviewsBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleReviews(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleReviewsBinding binding) {
        this.binding = binding;
        this.activity = activity;
        this.viewModel = viewModel;
        initViewModel();
    }

    private void initViewModel() {
        viewModel.statisticsList.observe(activity, it -> {
            if (it != null && !it.isEmpty()) {
                binding.llReviewsLayout.setVisibility(View.VISIBLE);
                for (int i = 0; i < it.size(); i++) {
                    if (it.get(i).getKey() != null && it.get(i).getKey() == 4) {
                        if (binding.llReviewsLayout.getChildCount() > 2) break;
                        TextView tag = (TextView) activity.getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.llReviewsLayout, false);
                        tag.setText(String.format(Locale.getDefault(), "%s(%d+)", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                        if (binding.llReviewsLayout.getChildCount() > 0) {
                            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                            params.setMarginStart(dpToPx(activity, 12));
                            tag.setLayoutParams(params);
                        }
                        binding.llReviewsLayout.addView(tag);
                    }
                }
            } else {
                binding.llReviewsLayout.setVisibility(View.GONE);
                binding.llReviewsLayout.removeAllViews();
            }
        });
        viewModel.reviewsList.observe(activity, it -> {
            if (it.getData() != null && !it.getData().isEmpty()) {
                binding.tvReviewsCount.setText(String.format(Locale.getDefault(), "(%d+)", it.getTotal()));
                ReviewsUtil.reviewMapping(binding.layoutReviewsItem, it.getData().get(0));
            }
        });
    }

    private int dpToPx(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

}
