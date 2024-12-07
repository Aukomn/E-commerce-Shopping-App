package cn.walmart.app.detail.utils;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.luck.picture.lib.decoration.GridSpacingItemDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutReviewsItemBinding;
import cn.walmart.app.detail.entity.ReviewsData;

public class ReviewsUtil {

    public static void reviewMapping(LayoutReviewsItemBinding binding, ReviewsData data, boolean isDetail) {
        binding.viewReviewLine.setVisibility(View.VISIBLE);
        binding.tvReviewsBody.setText(data.getContent());
        binding.tvReviewsUser.setText(data.getMobile());
        binding.tvReviewsGood.setVisibility(data.getUp() != null && "true".equals(data.getUp()) ? View.VISIBLE : View.GONE);
        binding.viewReviewLine.setVisibility(data.getUp() != null && "true".equals(data.getUp()) ? View.VISIBLE : View.GONE);
        binding.tvReviewsDateLocation.setText(String.format(Locale.getDefault(), "%s 发布于 %s", data.getCreateTime(), TextUtils.isEmpty(data.getCityName()) ? "***" : data.getCityName()));
        if (!isDetail && !TextUtils.isEmpty(data.getMpAttr())) {
            binding.tvReviewsBuy.setVisibility(View.VISIBLE);
            binding.tvReviewsBuy.setText(String.format(Locale.getDefault(), "已购 %s", data.getMpAttr()));
        } else {
            binding.tvReviewsBuy.setVisibility(View.GONE);
            binding.viewReviewLine.setVisibility(View.GONE);
        }
        if (binding.recycler.getItemDecorationCount() == 0) {
            binding.recycler.addItemDecoration(new GridSpacingItemDecoration(4, (int) (binding.recycler.getContext().getResources().getDisplayMetrics().density * 6), false));
        }
        binding.clMiddleLayout.setVisibility(binding.tvReviewsBuy.getVisibility() == View.GONE && binding.tvReviewsGood.getVisibility() == View.GONE ? View.GONE : View.VISIBLE);
        binding.recycler.setLayoutManager(new GridLayoutManager(binding.recycler.getContext(), 4));
        List<String> picUrlList;
        if (isDetail) {
            picUrlList = getUrlList(data).stream().limit(4).collect(Collectors.toList());
        } else {
            picUrlList = getUrlList(data);
        }
        binding.recycler.setAdapter(new BaseQuickAdapter<>(R.layout.layout_reviews_image_item, picUrlList) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, String s) {
                ImageView view = baseViewHolder.getView(R.id.iv_image);
                Glide.with(view)
                        .load(s)
                        .placeholder(R.drawable.ic_goods_detail_default_svg)
                        .error(R.drawable.ic_goods_detail_default_svg)
                        .into(view);
            }
        });
    }

    public static void reviewMapping(LayoutReviewsItemBinding binding, ReviewsData data) {
        reviewMapping(binding, data, false);
    }

    private static @NonNull List<String> getUrlList(ReviewsData data) {
        List<String> urls = new ArrayList<>();
        if (data.getSnsMerchantProductCommentShine() != null && data.getSnsMerchantProductCommentShine().getPic() != null) {
            urls = new Gson().fromJson(data.getSnsMerchantProductCommentShine().getPic(), new TypeToken<List<String>>() {
            }.getType());
        }
        return urls;
    }

}
