package cn.walmart.app.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexboxLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.luck.picture.lib.decoration.RecycleViewDivider;

import java.util.ArrayList;
import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityReviewsBinding;
import cn.walmart.app.databinding.LayoutReviewsItemBinding;
import cn.walmart.app.detail.entity.EvaluateTag;
import cn.walmart.app.detail.entity.ReviewsData;
import cn.walmart.app.detail.utils.ReviewsUtil;

public class ReviewsActivity extends HyperBaseActivity {

    private ActivityReviewsBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewsBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ImmersionBar.with(this)
                .titleBar(binding.toolbar)
                .statusBarDarkFont(true)
                .init();
        initIntent();
        initView();
        initListener();
        initData();
    }

    private void initIntent() {
        if (getIntentData1().isEmpty()) {
            showToast("缺少 reviews 参数");
            finish();
        }
    }

    private ArrayList<ReviewsData> getIntentData1() {
        ArrayList<ReviewsData> reviews = getIntent().getParcelableArrayListExtra("reviews", ReviewsData.class);
        return (reviews != null && !reviews.isEmpty()) ? reviews : new ArrayList<>();
    }

    private ArrayList<EvaluateTag> getIntentData2() {
        ArrayList<EvaluateTag> tags = getIntent().getParcelableArrayListExtra("tags", EvaluateTag.class);
        return (tags != null && !tags.isEmpty()) ? tags : new ArrayList<>();
    }


    private void initView() {
        binding.recycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        binding.recycler.addItemDecoration(new RecycleViewDivider(this, LinearLayoutManager.VERTICAL, dpToPx(), 0xffffffff));
        binding.recycler.setAdapter(new BaseQuickAdapter<ReviewsData, BaseViewHolder>(R.layout.layout_reviews_item, getIntentData1()) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, ReviewsData reviewsData) {
                ReviewsUtil.reviewMapping(LayoutReviewsItemBinding.bind(baseViewHolder.itemView), reviewsData);
            }
        });
    }

    private void initData() {
        ArrayList<EvaluateTag> it = getIntentData2();
        if (!it.isEmpty()) {
            for (int i = 0; i < it.size(); i++) {
                if (it.get(i).getKey() != null && it.get(i).getKey() == 4) {
                    TextView tag = (TextView) getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.flex, false);
                    tag.setText(String.format(Locale.getDefault(), "%s(%d+)", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                    if (binding.flex.getChildCount() > 0) {
                        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                        params.setMarginStart(dpToPx());
                        tag.setLayoutParams(params);
                    }
                    binding.flex.addView(tag);
                }
            }
        }
    }

    private void initListener() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private int dpToPx() {
        return (int) (12 * getResources().getDisplayMetrics().density + 0.5f);
    }

}
