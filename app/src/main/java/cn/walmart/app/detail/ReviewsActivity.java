package cn.walmart.app.detail;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexboxLayout;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.databinding.ActivityReviewsBinding;
import cn.walmart.app.databinding.LayoutReviewsItemBinding;
import cn.walmart.app.detail.entity.EvaluateTag;
import cn.walmart.app.detail.entity.ReviewsData;
import cn.walmart.app.detail.utils.ReviewsUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

public class ReviewsActivity extends HyperBaseActivity {

    private ActivityReviewsBinding binding;
    private ReviewsViewModel viewModel;
    private BaseQuickAdapter<ReviewsData, BaseViewHolder> adapter;
    private final int limit = 20;
    private int page = 1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewsBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();
        initIntent();
        initViewModel();
        initView();
        initListener();
        initData();
    }


    private void initIntent() {
        if (getGoodsId() == null) {
            showToast("缺少 goodsId 参数");
            finish();
        }
    }

    private String getGoodsId() {
        return getIntent().getStringExtra("goodsId");
    }

    private ArrayList<EvaluateTag> getIntentData2() {
        ArrayList<EvaluateTag> tags = getIntent().getParcelableArrayListExtra("tags");
        return (tags != null && !tags.isEmpty()) ? tags : new ArrayList<>();
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(ReviewsViewModel.class);
        viewModel.reviewsList.observe(this, it -> {
            if (it.isEmpty() || it.size() != limit) {
                binding.srlRefresh.setEnableLoadMore(false);
            }
            binding.srlRefresh.finishLoadMore();
            int position = adapter.getData().size();
            adapter.addData(it);
            adapter.notifyItemRangeChanged(position, it.size());
            page++;
        });
    }

    private void initView() {
        binding.recycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        binding.recycler.addItemDecoration(new HorizontalDividerItemDecoration.Builder(this).color(Color.parseColor("#ffffffff")).size(getResources().getDimensionPixelSize(R.dimen.dp_12)).build());
        adapter = new BaseQuickAdapter<>(R.layout.layout_reviews_item, null) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, ReviewsData reviewsData) {
                ReviewsUtil.reviewMapping(LayoutReviewsItemBinding.bind(baseViewHolder.itemView), reviewsData);
            }
        };
        binding.recycler.setAdapter(adapter);
    }

    private void initData() {
        ArrayList<EvaluateTag> it = getIntentData2();
        if (!it.isEmpty()) {
            for (int i = 0; i < it.size(); i++) {
                if (it.get(i).getKey() != null && it.get(i).getKey() == 4) {
                    FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                    TextView tag = (TextView) getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.flex, false);
                    tag.setText(String.format(Locale.getDefault(), "%s(%d+)", it.get(i).getEvaluateTagName().trim(), it.get(i).getCount()));
                    params.bottomMargin = dpToPx();
                    params.setMarginEnd(dpToPx());
                    tag.setLayoutParams(params);
                    binding.flex.addView(tag);
                }
            }
        }
        viewModel.fetchCommonList(getGoodsId(), limit, page);
    }

    private void initListener() {
        binding.ivBack.setOnClickListener(v -> finish());
        binding.srlRefresh.setEnableRefresh(false);
        binding.srlRefresh.setOnLoadMoreListener(refreshLayout -> viewModel.fetchCommonList(getGoodsId(), limit, page));
    }

    private int dpToPx() {
        return (int) (12 * getResources().getDisplayMetrics().density + 0.5f);
    }

}
