package cn.walmart.app.wemother.goods.detail.module;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.flexbox.FlexboxLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.ModuleReviewsBinding;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsReviewsFragment;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.wemother.goods.detail.utils.ReviewsUtil;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;

public class ModuleReviews {

    private final ModuleReviewsBinding binding;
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
        viewModel.evaluateList.observe(fragment, it -> {
            binding.flReviewsLayout.removeAllViews();
            if (it != null && !it.isEmpty()) {
                binding.flReviewsLayout.setVisibility(View.VISIBLE);
                for (int i = 0; i < it.size(); i++) {
                    if (it.get(i).getKey() != null && it.get(i).getKey() == 4) {
                        if (binding.flReviewsLayout.getChildCount() == 3) return;
                        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                        params.setFlexShrink(0);
                        TextView tag = (TextView) fragment.getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.flReviewsLayout, false);
                        if (it.get(i).getCount() > 99){
                            tag.setText(String.format(Locale.getDefault(), "%s(%d)+", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                        }else {
                            tag.setText(String.format(Locale.getDefault(), "%s(%d)", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                        }
                        if (binding.flReviewsLayout.getChildCount() > 0) {
                            params.setMarginStart(fragment.requireContext().getResources().getDimensionPixelSize(R.dimen.dp_12));
                        }
                        tag.setLayoutParams(params);
                        binding.flReviewsLayout.addView(tag);
                    }
                }
            } else {
                binding.flReviewsLayout.setVisibility(View.GONE);
            }
        });
        viewModel.reviewsList.observe(fragment, it -> {
            if (it.getData() != null && !it.getData().isEmpty()) {
                binding.tvReviewsCount.setText(String.format(Locale.getDefault(), "(%d)", it.getTotal()));
                binding.tvReviewsImgValue.setVisibility(getUrlList(it.getData().get(0)).size() > 4 ? View.VISIBLE : View.GONE);
                binding.tvReviewsImgValue.setText(String.format(Locale.getDefault(), "共%d张", getUrlList(it.getData().get(0)).size()));
//                binding.tvReviewsImgValue.setText(String.format(Locale.getDefault(), "+%d", getUrlList(it.getData().get(0)).size()-4));
                ReviewsUtil.reviewMapping(fragment, binding.layoutReviewsItem, it.getData().get(0), true);
            }
        });
    }

    private static @NonNull List<String> getUrlList(ReviewsData data) {
        List<String> urls = new ArrayList<>();
        if (data.getSnsMerchantProductCommentShine() != null && data.getSnsMerchantProductCommentShine().getPic() != null) {
            urls = new Gson().fromJson(data.getSnsMerchantProductCommentShine().getPic(), new TypeToken<List<String>>() {
            }.getType());
        }
        return urls;
    }

    private void initListener() {
        binding.tvReviewsAllTips.setOnClickListener(v -> {
            if (viewModel.productVO.getValue() != null) {
                if (viewModel.evaluateList.getValue() == null || viewModel.evaluateList.getValue().isEmpty()) {
                    viewModel.evaluateList.setValue(new ArrayList<>());
                }


                String upcName="";
                if (viewModel.paramEXt.getValue()!=null){
                    upcName=viewModel.paramEXt.getValue().getUpc_name();
                }

                fragment.start(GoodsReviewsFragment.newInstance(
                        viewModel.productVO.getValue().id.toString(),
                        viewModel.evaluateList.getValue(),
                        viewModel.productVO.getValue().canSale,
                        viewModel.productVO.getValue().stockNum,
                        upcName
                ));
            }
        });
    }

}
