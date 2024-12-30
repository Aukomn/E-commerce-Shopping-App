package cn.walmart.app.wemother.goods.detail.utils;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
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
import cn.walmart.app.wemother.goods.detail.fragment.GoodsImageFragment;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.wemutil.StringUtil;
import me.yokeyword.fragmentation.SupportFragment;

public class ReviewsUtil {

    public static void reviewMapping(SupportFragment fragment, LayoutReviewsItemBinding binding, ReviewsData data, boolean isDetail) {
        binding.viewReviewLine.setVisibility(View.VISIBLE);
        binding.tvReviewsBody.setText(StringUtil.isEmpty(data.getContent()) ? "该用户未填写评价内容" : data.getContent());
        if (isDetail) {
            binding.tvReviewsBody.setMaxLines(3);
            binding.tvReviewsBody.setEllipsize(TextUtils.TruncateAt.END);
        } else {
            binding.tvReviewsBody.setMaxLines(Integer.MAX_VALUE);
        }
        binding.tvReviewsUser.setText(data.getMobile());

        binding.tvReviewsGood.setVisibility(data.getUp() != null ? View.VISIBLE : View.GONE);
        binding.viewReviewLine.setVisibility(data.getUp() != null ? View.VISIBLE : View.GONE);
        if (data.getUp() != null) {
            boolean good = "true".equals(data.getUp());
            binding.tvReviewsGood.setText(good ? "赞了该商品" : "踩了该商品");
            binding.tvReviewsGood.setTextColor(good ? 0xffffb025 : 0xffc9cdcf);
            binding.tvReviewsGood.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(binding.tvReviewsGood.getContext(), good ? R.drawable.ic_goods_reviews_good : R.drawable.ic_goods_comment_down), null, null, null);
        }
        if (!isDetail && !TextUtils.isEmpty(data.getMpAttr())) {
            binding.tvReviewsBuy.setVisibility(View.VISIBLE);
            binding.tvReviewsBuy.setText(String.format(Locale.getDefault(), "已购 %s", data.getMpAttr()));
        } else {
            binding.tvReviewsBuy.setVisibility(View.GONE);
            binding.viewReviewLine.setVisibility(View.GONE);
        }
        binding.clMiddleLayout.setVisibility(binding.tvReviewsBuy.getVisibility() == View.GONE && binding.tvReviewsGood.getVisibility() == View.GONE ? View.GONE : View.VISIBLE);

        binding.tvReviewsDateLocation.setText(String.format(Locale.getDefault(), "%s 发布于 %s", data.getCommentTimeStr() == null ? "" : data.getCommentTimeStr(), TextUtils.isEmpty(data.getProvinceName()) ? "***" : data.getProvinceName()));

        if (binding.recycler.getItemDecorationCount() == 0) {
            binding.recycler.addItemDecoration(new GridSpacingItemDecoration(4, binding.recycler.getContext().getResources().getDimensionPixelSize(R.dimen.dp_6), false));
        }
        binding.recycler.setLayoutManager(new GridLayoutManager(binding.recycler.getContext(), 4));
        List<String> picUrlList;
        if (isDetail) {
            picUrlList = getUrlList(data).stream().limit(4).collect(Collectors.toList());
        } else {
            picUrlList = getUrlList(data);
        }
        BaseQuickAdapter<String, BaseViewHolder> adapter = new BaseQuickAdapter<>(R.layout.layout_reviews_image_item, picUrlList) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, String s) {
                ImageView view = baseViewHolder.getView(R.id.iv_image);
                Glide.with(view)
                        .load(s)
                        .placeholder(R.drawable.ic_goods_commit_default)
                        .error(R.drawable.ic_goods_commit_default)
                        .into(view);
            }
        };
        binding.recycler.setAdapter(adapter);
        adapter.setOnItemClickListener((baseQuickAdapter, view, position) -> {
            fragment.start(GoodsImageFragment.newInstance(isDetail ? new ArrayList<>(getUrlList(data)) : new ArrayList<>(adapter.getData()), position));
        });
    }


    public static void reviewMapping(SupportFragment fragment, LayoutReviewsItemBinding binding, ReviewsData data) {
        reviewMapping(fragment, binding, data, false);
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
