package cn.walmart.app.detail;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.ModuleReviewsBinding;
import cn.walmart.app.detail.utils.ReviewsUtil;

public class ModuleReviews {

    private ModuleReviewsBinding binding;
    private final HyperBaseFragment fragment;
    private final GoodsDetailViewModel viewModel;

    public ModuleReviews(HyperBaseFragment fragment, GoodsDetailViewModel viewModel, ModuleReviewsBinding binding) {
        this.binding = binding;
        this.fragment = fragment;
        this.viewModel = viewModel;
        initViewModel();
        initListener();
    }

    private void initViewModel() {
        viewModel.statisticsList.observe(fragment, it -> {
            if (it != null && !it.isEmpty()) {
                binding.llReviewsLayout.setVisibility(View.VISIBLE);
                for (int i = 0; i < it.size(); i++) {
                    if (it.get(i).getKey() != null && it.get(i).getKey() == 4) {
                        if (binding.llReviewsLayout.getChildCount() > 2) break;
                        TextView tag = (TextView) fragment.getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.llReviewsLayout, false);
                        tag.setText(String.format(Locale.getDefault(), "%s(%d+)", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                        if (binding.llReviewsLayout.getChildCount() > 0) {
                            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                            params.setMarginStart(dpToPx(Objects.requireNonNull(fragment.getContext())));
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
        viewModel.reviewsList.observe(fragment, it -> {
            if (it.getData() != null && !it.getData().isEmpty()) {
                binding.tvReviewsCount.setText(String.format(Locale.getDefault(), "(%d+)", it.getTotal()));
                ReviewsUtil.reviewMapping(binding.layoutReviewsItem, it.getData().get(0));
            }
        });
    }


    private void initListener() {
        binding.tvReviewsAllTips.setOnClickListener(v -> {
            if (viewModel.reviewsList.getValue() != null && viewModel.reviewsList.getValue().isSuccess() && !viewModel.reviewsList.getValue().getData().isEmpty()) {
                if (viewModel.statisticsList.getValue() == null || viewModel.statisticsList.getValue().isEmpty()) {
                    viewModel.statisticsList.setValue(new ArrayList<>());
                }
                Intent intent = new Intent(fragment.getContext(), ReviewsActivity.class);
                intent.putExtra("reviews", viewModel.reviewsList.getValue().getData());
                intent.putExtra("tags", viewModel.statisticsList.getValue());
                fragment.startActivity(intent);
            }
        });
    }

    private int dpToPx(Context context) {
        return (int) (12 * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public void onDestroyView() {
        binding = null;
    }

}
