package cn.walmart.app.detail.widget;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Arrays;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutStandardAttrItemBinding;
import cn.walmart.app.databinding.LayoutStandardBottomSheetBinding;
import cn.walmart.app.databinding.LayoutStandardItemBinding;
import cn.walmart.app.detail.GoodsDetailViewModel;
import cn.walmart.app.detail.entity.Standard;
import cn.walmart.app.detail.entity.StandardUI;
import cn.walmart.app.detail.entity.StandardView;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.utils.ThreadUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

public class StandardBottomSheet extends BottomSheetDialogFragment {

    private LayoutStandardBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;

    public StandardBottomSheet(GoodsDetailViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = LayoutStandardBottomSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getContext() == null) return;

        binding.ivClose.setOnClickListener(v -> dismiss());

        viewModel.productInfoVO.observe(this, it -> {
            binding.tvTitle.setText(it.chineseName);
        });

        binding.btnAddCart.setOnClickListener(v -> {
            if (viewModel.standardUI.getValue() != null) {
                dismiss();
                viewModel.addCart(viewModel.standardUI.getValue().getCheckItemMpId(), 1);
            }
        });

        viewModel.productVO.observe(this, it -> {
            if (it.canSale != null && it.canSale == 0) {
                binding.btnAddCart.setEnabled(false);
                binding.btnAddCart.setText("商品已下架");
            } else if (it.stockNum != null && it.stockNum == 0) {
                binding.btnAddCart.setEnabled(false);
                binding.btnAddCart.setText("商品补货中");
            } else {
                binding.btnAddCart.setEnabled(true);
                binding.btnAddCart.setText("加入购物车");
            }
        });

        viewModel.standardUI.observe(this, it -> {
            if (it == null) return;

            updateView(it);

            binding.recycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            binding.recycler.addItemDecoration(
                    new HorizontalDividerItemDecoration.Builder(getActivity())
                            .color(Color.parseColor("#ffffffff"))
                            .size(getResources().getDimensionPixelSize(R.dimen.dp_12))
                            .build()
            );


            binding.recycler.setAdapter(new BaseQuickAdapter<>(R.layout.layout_standard_item, Arrays.asList(it.main, it.secondary)) {
                @SuppressLint("NotifyDataSetChanged")
                @Override
                protected void convert(@NonNull BaseViewHolder baseViewHolder, StandardView view) {
                    LayoutStandardItemBinding itemBinding = LayoutStandardItemBinding.bind(baseViewHolder.itemView);
                    itemBinding.tvStandardTitle.setText(view.getTitle());
                    itemBinding.recyclerStandard.setLayoutManager(new FlexboxLayoutManager(itemBinding.getRoot().getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                    BaseQuickAdapter<Standard, BaseViewHolder> adapter = new BaseQuickAdapter<>(R.layout.layout_standard_attr_item, view.getList().stream().filter(Standard::isEnable).collect(Collectors.toList())) {
                        @Override
                        protected void convert(@NonNull BaseViewHolder baseAttrViewHolder, Standard item) {
                            LayoutStandardAttrItemBinding attrItemBinding = LayoutStandardAttrItemBinding.bind(baseAttrViewHolder.itemView);
                            attrItemBinding.ivStandard.setVisibility(TextUtils.isEmpty(item.getImage()) ? View.GONE : View.VISIBLE);
                            if (!TextUtils.isEmpty(item.getImage())) {
                                Glide.with(StandardBottomSheet.this)
                                        .load(item.getImage())
                                        .centerCrop()
                                        .apply(RequestOptions.circleCropTransform())
                                        .into(attrItemBinding.ivStandard);
                                attrItemBinding.clMainLayout.setPadding(
                                        getResources().getDimensionPixelSize(R.dimen.dp_4),
                                        getResources().getDimensionPixelSize(R.dimen.dp_4),
                                        getResources().getDimensionPixelSize(R.dimen.dp_8),
                                        getResources().getDimensionPixelSize(R.dimen.dp_4)
                                );
                            } else {
                                attrItemBinding.clMainLayout.setPadding(
                                        getResources().getDimensionPixelSize(R.dimen.dp_4),
                                        getResources().getDimensionPixelSize(R.dimen.dp_4),
                                        getResources().getDimensionPixelSize(R.dimen.dp_4),
                                        getResources().getDimensionPixelSize(R.dimen.dp_4)
                                );
                            }
                            attrItemBinding.ivZero.setVisibility(item.isStockZero() ? View.VISIBLE : View.INVISIBLE);
                            attrItemBinding.tvStandard.setText(item.getAttrValueName());
                            if (item.isStockZero() || !item.isEnable()) {
                                attrItemBinding.tvStandard.setTextColor(0xff888e91);
                                attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_gray_99dp));
                            } else if (item.isCheck()) {
                                attrItemBinding.tvStandard.setTextColor(0xff0787f3);
                                attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_check_select));
                            } else {
                                attrItemBinding.tvStandard.setTextColor(0xff111314);
                                attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_gray_99dp));
                            }
                        }
                    };
                    itemBinding.recyclerStandard.setAdapter(adapter);
                    adapter.setOnItemClickListener((baseQuickAdapter, v, p) -> {
                        Standard item = ((Standard) baseQuickAdapter.getData().get(p));
                        String errorToast = it.showErrorToast(item);
                        if (errorToast != null) {
                            ToastUtil.alertCenter(getActivity(), errorToast);
                        }
                        if (item.isCheck()) return;
                        if (item.isStockZero()) return;
                        if (!item.isEnable()) return;
                        it.setCheck(item);
                        if (baseViewHolder.getBindingAdapter() != null) {
                            baseViewHolder.getBindingAdapter().notifyDataSetChanged();
                        }
                        adapter.notifyDataSetChanged();
                        updateView(it);
                        ThreadUtil.getMainHandler().post(() -> viewModel.refresh.setValue(it.getCheckItemMpId()));
                    });
                }
            });

        });

    }

    private void updateView(StandardUI it) {
        Glide.with(this)
                .load(it.getBindingImage())
                .centerCrop()
                .apply(RequestOptions.bitmapTransform(new RoundedCorners((int) (12 * getResources().getDisplayMetrics().density))))
                .into(binding.ivImageView);

        binding.tvStandard.setText(it.getStandardBuild());
        viewModel.standardTitle.setValue(it.getStandardBuild());

        AmountUtil.formatAmount(binding.tvPrice, it.hermesPrice != null && it.hermesPrice > 0 ? it.hermesPrice : it.price);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            FrameLayout bottomSheet = getDialog().findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) bottomSheet.getLayoutParams();
                params.width = FrameLayout.LayoutParams.MATCH_PARENT;
                params.height = getResources().getDimensionPixelSize(R.dimen.dp_730);
                bottomSheet.setLayoutParams(params);
                BottomSheetBehavior<FrameLayout> bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                bottomSheetBehavior.setPeekHeight(getResources().getDimensionPixelSize(R.dimen.dp_730));
                bottomSheet.setBackgroundResource(R.drawable.bg_ffffff_top_r12);
            }
            if (getDialog().getWindow() != null) {
                getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}
