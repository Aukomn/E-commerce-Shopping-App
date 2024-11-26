package cn.walmart.app.detail.utils;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.luck.picture.lib.decoration.GridSpacingItemDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutReviewsItemBinding;
import cn.walmart.app.detail.entity.ReviewsData;

public class ReviewsUtil {

    public static void reviewMapping(LayoutReviewsItemBinding binding, ReviewsData data) {
        binding.tvReviewsBody.setText(data.getContent());
        binding.tvReviewsUser.setText(data.getMobile());
        binding.tvReviewsDateLocation.setText(String.format(Locale.getDefault(), "%s 发布于 %s", "未知时间", data.getCityName()));
        binding.recycler.setLayoutManager(new GridLayoutManager(binding.recycler.getContext(), 4));
        binding.recycler.addItemDecoration(new GridSpacingItemDecoration(4, (int) (binding.recycler.getContext().getResources().getDisplayMetrics().density * 6), false));
        binding.recycler.setAdapter(new BaseQuickAdapter<String, BaseViewHolder>(R.layout.layout_reviews_image_item, getUrlList(data)) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, String s) {
                ImageView view = baseViewHolder.getView(R.id.iv_image);
                Glide.with(view)
                        .load(s)
                        .centerCrop()
                        .apply(RequestOptions.bitmapTransform(new RoundedCorners((int) (4 * view.getResources().getDisplayMetrics().density))))
                        .into(view);
            }
        });
    }

    private static @NonNull List<String> getUrlList(ReviewsData data) {
        List<String> urls = new ArrayList<>();
        if (data.getSnsMerchantProductCommentShine() != null && data.getSnsMerchantProductCommentShine().getPic() != null) {
//            urls = new Gson().fromJson(data.getSnsMerchantProductCommentShine().getPic(), new TypeToken<List<String>>() {
//            }.getType());
            urls.add("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg");
            urls.add("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg");
            urls.add("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg");
            urls.add("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg");
        }
        return urls;
    }

}
