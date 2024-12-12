package cn.walmart.app.detail;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexboxLayout;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.Locale;
import java.util.stream.Collectors;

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
    private int sortBy = 0;
    private int key = 0;
    private int page = 1;
    private Long tagId;
    private String tagName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewsBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();
        binding.appBar.setBackgroundColor(Color.TRANSPARENT);
        binding.appBar.setOutlineProvider(null);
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
            if (it.size() != limit) {
                binding.srlRefresh.setEnableLoadMore(false);
            }
            binding.srlRefresh.finishLoadMore();
            if (page != 1 && it.isEmpty()) return;
            binding.recycler.setVisibility(it.isEmpty() ? View.GONE : View.VISIBLE);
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
            it.stream().filter(obj -> obj.getKey() == 0).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "全部")));
            it.stream().filter(obj -> obj.getKey() == 2).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "图片")));
            it.stream().filter(obj -> obj.getKey() == 3).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "好评")));
            it.stream().filter(obj -> obj.getKey() == 4).collect(Collectors.toList()).forEach(obj -> binding.flex.addView(createTag(obj, obj.getEvaluateTagName())));
            binding.flex.notifyLayoutChanged();
//            setStyle(it.get(0));
        }
    }


    private void setStyle(EvaluateTag tag) {
        for (int i = 0; i < binding.flex.getChildCount(); i++) {
            if (binding.flex.getChildAt(i) instanceof ImageView) continue;
            TextView childAt = (TextView) binding.flex.getChildAt(i);
            if (i == tag.getPosition()) {
                childAt.setTextColor(0xff0787F3);
                childAt.setBackground(ContextCompat.getDrawable(this, R.drawable.shape_reviews_tag_bg));
            } else {
                childAt.setTextColor(0xff323638);
                childAt.setBackground(ContextCompat.getDrawable(this, R.drawable.shape_reviews_tag_normal_bg));
            }
        }
        tagId = null;
        tagName = null;
        switch (tag.getPosition()) {
            case 0:
                key = 0;
                break;
            case 1:
                key = 2;
                break;
            case 2:
                key = 3;
                break;
            default:
                key = 4;
                tagId = tag.getEvaluateTagId();
                tagName = tag.getEvaluateTagName();
                break;
        }
        binding.srlRefresh.setEnableLoadMore(true);
        fetch();
    }

    private View createTag(EvaluateTag it, String tagName) {
        int position = binding.flex.getChildCount();
        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
        TextView tag = (TextView) getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.flex, false);
        tag.setText(String.format(Locale.getDefault(), "%s(%d)", tagName.trim(), it.getCount()));
        params.bottomMargin = getResources().getDimensionPixelSize(R.dimen.dp_12);
        params.setMarginEnd(getResources().getDimensionPixelSize(R.dimen.dp_12));
        tag.setLayoutParams(params);
        it.setPosition(position);
        tag.setOnClickListener(v -> setStyle(((EvaluateTag) v.getTag())));
        tag.setTag(it);
        return tag;
    }

    private void initListener() {
        binding.ivBack.setOnClickListener(v -> finish());
        binding.srlRefresh.setEnableRefresh(false);
        binding.srlRefresh.setOnLoadMoreListener(refreshLayout -> viewModel.fetchCommonList(getGoodsId(), key, limit, page, tagId, tagName, sortBy));
        binding.tvSortDefault.setOnClickListener(v -> {
            if (sortBy == 0) return;
            binding.srlRefresh.setEnableLoadMore(true);
            binding.tvSortDefault.setTextColor(0xff111314);
            binding.tvSortTime.setTextColor(0xff888e91);
            sortBy = 0;
            fetch();
        });
        binding.tvSortTime.setOnClickListener(v -> {
            if (sortBy == 1) return;
            binding.srlRefresh.setEnableLoadMore(true);
            binding.tvSortDefault.setTextColor(0xff888e91);
            binding.tvSortTime.setTextColor(0xff111314);
            sortBy = 1;
            fetch();
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetch() {
        page = 1;
        adapter.getData().clear();
        adapter.notifyDataSetChanged();
        viewModel.fetchCommonList(getGoodsId(), key, limit, page, tagId, tagName, sortBy);
    }

}
