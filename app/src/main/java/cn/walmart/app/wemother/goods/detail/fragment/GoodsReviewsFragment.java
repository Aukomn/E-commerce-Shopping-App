package cn.walmart.app.wemother.goods.detail.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentReviewsBinding;
import cn.walmart.app.databinding.LayoutReviewsItemBinding;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddCartEvent;
import cn.walmart.app.wemmodel.event.AddCartSuccessEvent;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemother.goods.detail.model.EvaluateTag;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.wemother.goods.detail.utils.ReviewsUtil;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsReviewsViewModel;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsReviewsFragment extends HyperBaseFragment {

    public static SupportFragment newInstance(String goodsId, ArrayList<EvaluateTag> tags,Integer canSale,Double stockNum,String name) {
        GoodsReviewsFragment fragment = new GoodsReviewsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("goodsId", goodsId);
        bundle.putParcelableArrayList("tags", tags);
        bundle.putInt("canSale",canSale);
        bundle.putDouble("stockNum",stockNum);
        bundle.putString("name",name);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentReviewsBinding binding;
    private GoodsReviewsViewModel viewModel;
    private BaseQuickAdapter<ReviewsData, BaseViewHolder> adapter;
    private final int limit = 20;
    private int sortBy = 0;
    private int key = 0;
    private int page = 1;
    private Long tagId;
    private String tagName;

    boolean isFirst=true;

    ParamExt paramExt;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReviewsBinding.inflate(inflater, container, false);
        binding.appBar.setBackgroundColor(Color.TRANSPARENT);
        binding.appBar.setOutlineProvider(null);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initArguments();
        initViewModel();
        initView();
        initListener();
        initData();
    }


    private void initArguments() {
        if (getGoodsId() == null) {
            showToast("缺少 goodsId 参数");
            pop();
        }
        if (getTagList() == null || getTagList().isEmpty()) {
            showToast("缺少 tags 参数");
            pop();
        }
    }

    private String getGoodsId() {
        if (getArguments() == null) return null;
        return getArguments().getString("goodsId", null);
    }

    private String getGoodNme() {
        if (getArguments() == null) return null;
        return getArguments().getString("name", null);
    }

    private ArrayList<EvaluateTag> getTagList() {
        if (getArguments() == null) return null;
        return getArguments().getParcelableArrayList("tags");
    }

    private Integer getCanSale(){
        if (getArguments() == null) return null;
        return getArguments().getInt("canSale");
    }
    private Double getStockNum(){
        if (getArguments() == null) return null;
        return getArguments().getDouble("stockNum");
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(GoodsReviewsViewModel.class);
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
        viewModel.cartCount.observe(this, it -> binding.viewCartIcon.setBadgeCount(it));
    }

    private void initView() {
        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        binding.recycler.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext()).color(Color.parseColor("#ffffffff")).size(getResources().getDimensionPixelSize(R.dimen.dp_12)).build());
        adapter = new BaseQuickAdapter<>(R.layout.layout_reviews_item, null) {
            @Override
            protected void convert(@NonNull BaseViewHolder baseViewHolder, ReviewsData reviewsData) {
                ReviewsUtil.reviewMapping(GoodsReviewsFragment.this, LayoutReviewsItemBinding.bind(baseViewHolder.itemView), reviewsData);
            }
        };
        binding.recycler.setAdapter(adapter);

        if (getCanSale() != null && getCanSale()  == 0) {
            binding.btnAddCart.setEnabled(false);
            binding.btnAddCart.setText("商品已下架");
        } else if (getStockNum() != null && getStockNum() == 0) {
            binding.btnAddCart.setEnabled(false);
            binding.btnAddCart.setText("商品补货中");
        } else {
            binding.btnAddCart.setEnabled(true);
            binding.btnAddCart.setText("加入购物车");
        }
    }

    private void initData() {
        ArrayList<EvaluateTag> it = getTagList();
        assert it != null;
        if (!it.isEmpty()) {
            binding.flex.setMoreView(createMore());
            it.stream().filter(obj -> obj.getKey() == 0).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "全部")));
            it.stream().filter(obj -> obj.getKey() == 2).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "图片")));
            it.stream().filter(obj -> obj.getKey() == 3).findFirst().ifPresent(obj -> binding.flex.addView(createTag(obj, "好评")));
            it.stream().filter(obj -> obj.getKey() == 4).collect(Collectors.toList()).forEach(obj -> binding.flex.addView(createTag(obj, obj.getEvaluateTagName())));
            setStyle(it.get(0));
        }
        viewModel.getScreenCartCount(getGoodsId());
    }


    private void setStyle(EvaluateTag tag) {
        for (int i = 0; i < binding.flex.getChildCount(); i++) {
            if (binding.flex.getChildAt(i) instanceof ImageView) continue;
            TextView childAt = (TextView) binding.flex.getChildAt(i);
            if (i == tag.getPosition()) {
                childAt.setTextColor(0xff0787F3);
                childAt.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.shape_reviews_tag_bg));
            } else {
                childAt.setTextColor(0xff323638);
                childAt.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(getContext()), R.drawable.shape_reviews_tag_normal_bg));
            }
        }
        tagId = null;
        tagName = null;
        Log.d("===getPosition==",tag.getPosition()+"==="+tag.getKey());
        key=Integer.parseInt(String.valueOf(tag.getKey()));
//        switch (tag.getPosition()) {
//            case 0:
//                key = 0;
//                break;
//            case 1:
//                key = 2;
//                break;
//            case 2:
//                key = 3;
//                break;
//            default:
//                key = 4;
                tagId = tag.getEvaluateTagId();
                tagName = tag.getEvaluateTagName();
//                break;
//        }
        binding.srlRefresh.setEnableLoadMore(true);
        fetch();
    }

    private View createTag(EvaluateTag it, String tagName) {
        int position = binding.flex.getChildCount();
        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
        TextView tag = (TextView) getLayoutInflater().inflate(R.layout.layout_reviews_tag_item, binding.flex, false);
        tag.setText(String.format(Locale.getDefault(), "%s(%d)", tagName.trim(), it.getCount()));
        params.bottomMargin = getResources().getDimensionPixelSize(R.dimen.dp_12);
        params.setMarginEnd(getResources().getDimensionPixelSize(R.dimen.dp_8));
        tag.setLayoutParams(params);
        it.setPosition(position);
        tag.setOnClickListener(v -> setStyle(((EvaluateTag) v.getTag())));
        tag.setTag(it);
        return tag;
    }

    private View createMore() {
        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
        ImageView image = new ImageView(getContext());
        params.bottomMargin = getResources().getDimensionPixelSize(R.dimen.dp_12);
        params.setMarginEnd(getResources().getDimensionPixelSize(R.dimen.dp_12));
        image.setPadding(getResources().getDimensionPixelSize(R.dimen.dp_12),
                getResources().getDimensionPixelSize(R.dimen.dp_4),
                getResources().getDimensionPixelSize(R.dimen.dp_12),
                getResources().getDimensionPixelSize(R.dimen.dp_4));
        image.setLayoutParams(params);
        image.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(getContext()), R.drawable.shape_reviews_tag_normal_bg));
        image.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.ic_arrow_down));
        image.setOnClickListener(v -> {
            binding.flex.clickMore();
            if (binding.flex.isOpen()){
                image.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.ic_arrow_up));
            }else{
                image.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.ic_arrow_down));

            }
        });
        return image;
    }


    private void initListener() {
        binding.ivBack.setOnClickListener(v -> pop());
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
        binding.btnAddCart.setOnClickListener(v -> {
            EventBus.getDefault().post(new AddCartEvent());
        });
        binding.viewCartIcon.setOnClickListener(v -> {
            popTo(MainFragment.class, false);
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_CART));
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetch() {
        page = 1;
        adapter.getData().clear();
        adapter.notifyDataSetChanged();
        viewModel.fetchCommonList(getGoodsId(), key, limit, page, tagId, tagName, sortBy);
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();

        BuriedPointUtil.getInstance().addPageViewPoint(isFirst,getPath(),getParamExt());

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddCartEvent(AddCartSuccessEvent event) {
        if (binding != null) {
            viewModel.getScreenCartCount(getGoodsId());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
        binding = null;
    }

    @Override
    public Path getPath() {
        Path path=super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.evaluation;
        path.pageId = getGoodsId();
        path.pageName = "全部评价";

        return path;

    }

    public ParamExt getParamExt() {
        if (paramExt == null) {
            paramExt = new ParamExt();
            paramExt.setUpc(getGoodsId());
            paramExt.setSpu_name(getGoodNme());
        }
        return paramExt;
    }


    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isFirst=false;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(),getParamExt());
    }
}
