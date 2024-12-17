package cn.walmart.app.detail.widget;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ImageSpan;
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
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.coupon.fragment.MyCouponDetail2Fragment;
import cn.walmart.app.databinding.LayoutCouponBottomSheetBinding;
import cn.walmart.app.databinding.LayoutGoodsCouponItemBinding;
import cn.walmart.app.detail.entity.CouponTag;
import cn.walmart.app.detail.entity.RespCouponTag;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.platform.improveorder.ImproveOrderFragment;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import me.yokeyword.fragmentation.SupportFragment;

public class CouponBottomSheet extends BottomSheetDialogFragment {

    private LayoutCouponBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;
    private BaseQuickAdapter<CouponTag, BaseViewHolder> adapter;

    public CouponBottomSheet(GoodsDetailViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = LayoutCouponBottomSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getContext() == null) return;

        binding.ivGoodsCouponClose.setOnClickListener(v -> dismiss());

        binding.recyclerview.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        binding.recyclerview.addItemDecoration(
                new HorizontalDividerItemDecoration.Builder(getContext())
                        .color(Color.parseColor("#00000000"))
                        .size(getResources().getDimensionPixelSize(R.dimen.dp_12))
                        .build()
        );

        viewModel.receiveCoupon.observe(this, it -> {
            if (it != null) {
                CouponTag couponTag = Objects.requireNonNull(viewModel.couponTag.getValue()).get(0).getCouponTagList().get(it);
                couponTag.setCouponStatus(2);
                viewModel.couponTag.setValue(viewModel.couponTag.getValue());
                adapter.notifyItemChanged(it);
            }
        });

        viewModel.couponTag.observe(this, it -> {

            if (it == null || it.isEmpty()) return;

            RespCouponTag respCouponTag = it.get(0);

            if (respCouponTag.getSingleTagList() != null
                    && !respCouponTag.getSingleTagList().isEmpty()
                    && respCouponTag.getSingleTagList().get(0).getType() != null
                    && respCouponTag.getSingleTagList().get(0).getType() == 1400
            ) {
                binding.groupPromotionsTag1.setVisibility(View.VISIBLE);
                CouponTag couponTag = respCouponTag.getSingleTagList().get(0);
                String title = couponTag.getTitle();
                binding.tvGoodsCouponPromotionsBody1.setText(title);
            } else {
                binding.groupPromotionsTag1.setVisibility(View.GONE);
            }

            if (respCouponTag.getOptionTagList() != null && !respCouponTag.getOptionTagList().isEmpty()) {
                binding.groupPromotionsTag2.setVisibility(View.VISIBLE);
                CouponTag couponTag = respCouponTag.getOptionTagList().get(0);
                String bodyDesc = couponTag.getTagDesc();
                binding.tvGoodsCouponPromotionsBody2.setText(bodyDesc);
                binding.tvGoodsCouponPromotionsBody2.setOnClickListener(v -> {
                    if (getParentFragment() != null) {
                        dismiss();
                        ((SupportFragment) getParentFragment())
                                .start(ImproveOrderFragment.newInstancePromotion(
                                                String.valueOf(couponTag.getId()),
                                                String.valueOf(couponTag.getType())
                                        )
                                );
                    }
                });
            } else {
                binding.groupPromotionsTag2.setVisibility(View.GONE);
            }

            if (binding.groupPromotionsTag1.getVisibility() == View.GONE && binding.groupPromotionsTag2.getVisibility() == View.GONE) {
                binding.groupLayoutPromotions.setVisibility(View.GONE);
            }

            if (respCouponTag.getCouponTagList() != null && !respCouponTag.getCouponTagList().isEmpty()) {
                adapter = new BaseQuickAdapter<>(R.layout.layout_goods_coupon_item, respCouponTag.getCouponTagList()) {

                    @Override
                    protected void convert(@NonNull BaseViewHolder baseViewHolder, CouponTag couponTag) {
                        LayoutGoodsCouponItemBinding itemBinding = LayoutGoodsCouponItemBinding.bind(baseViewHolder.itemView);
                        if (couponTag.getCouponScope() == 2) {
                            itemBinding.tvCouponTagAll.setVisibility(View.VISIBLE);
                            itemBinding.tvCouponTagGoods.setVisibility(View.GONE);
                        } else {
                            itemBinding.tvCouponTagGoods.setVisibility(View.VISIBLE);
                            itemBinding.tvCouponTagAll.setVisibility(View.GONE);
                        }
                        AmountUtil.formatCouponAmount(itemBinding.tvCouponPrice, couponTag.getDiscountAmount());
                        itemBinding.tvCouponDesc.setText(couponTag.getTagDesc());
                        itemBinding.tvCouponDate.setText(formatDate(couponTag));
                        itemBinding.tvCouponDate.setVisibility(couponTag.getStartTime() != null && couponTag.getEndTime() != null ? View.VISIBLE : View.GONE);
                        if (couponTag.getIsInterestCard() != null && couponTag.getIsInterestCard() == 1) {

                            final SpannableString spannableString = new SpannableString("  " + couponTag.getTitle());
                            Glide.with(Objects.requireNonNull(getContext()))
                                    .load(R.drawable.ic_goods_coupon_card_tag)
                                    .into(new CustomTarget<Drawable>() {
                                        @Override
                                        public void onResourceReady(@NonNull Drawable drawable, @Nullable Transition<? super Drawable> transition) {
                                            float aspectRatio = (float) drawable.getIntrinsicWidth() / (float) drawable.getIntrinsicHeight();
                                            int calculatedWidth = (int) (itemBinding.tvCouponTitle.getLineHeight() * aspectRatio);
                                            drawable.setBounds(0, 0, calculatedWidth, itemBinding.tvCouponTitle.getLineHeight());
                                            ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM);
                                            spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                                            itemBinding.tvCouponTitle.setText(spannableString);
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                        }
                                    });

                            itemBinding.ivCouponStartBg.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(getContext()), R.drawable.ic_goods_coupon_card_bg));
                            itemBinding.tvCouponPrice.setTextColor(0xff014680);
                            itemBinding.tvCouponDesc.setTextColor(0xff014680);
                            itemBinding.tvCouponSymbol.setTextColor(0xff014680);
                        } else {
                            itemBinding.tvCouponTitle.setText(couponTag.getTitle());
                            itemBinding.ivCouponStartBg.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(getContext()), R.drawable.ic_goods_coupon_normal_bg));
                            itemBinding.tvCouponPrice.setTextColor(0xffed220b);
                            itemBinding.tvCouponDesc.setTextColor(0xffed220b);
                            itemBinding.tvCouponSymbol.setTextColor(0xffed220b);
                        }
                        if (couponTag.getAppCanUse() != null && couponTag.getAppCanUse() == 1 && couponTag.getStoreCanUse() != null && couponTag.getStoreCanUse() == 1) {
                            itemBinding.tvCouponOnlyApp.setText("APP可用 | 门店可用");
                        } else if (couponTag.getAppCanUse() != null && couponTag.getAppCanUse() == 1) {
                            itemBinding.tvCouponOnlyApp.setText("仅APP可用");
                        } else if (couponTag.getStoreCanUse() != null && couponTag.getStoreCanUse() == 1) {
                            itemBinding.tvCouponOnlyApp.setText("仅门店可用");
                        } else {
                            itemBinding.tvCouponOnlyApp.setText("");
                        }

                        if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 1) {
                            itemBinding.tvCouponButton.setTextColor(0xffffffff);
                            itemBinding.tvCouponButton.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.shape_goods_coupon_button_bg_1));
                            itemBinding.tvCouponButton.setText("立即领取");
                            baseViewHolder.addOnClickListener(itemBinding.tvCouponButton.getId());
                        }
                        if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 2) {
                            itemBinding.tvCouponButton.setTextColor(0xffed220b);
                            itemBinding.tvCouponButton.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.shape_goods_coupon_button_bg_2));
                            itemBinding.tvCouponButton.setText("去使用");
                            baseViewHolder.addOnClickListener(itemBinding.tvCouponButton.getId());
                        }
                        if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 2) {
                            if (!TextUtils.isEmpty(couponTag.getStartTime()) && isEffective(couponTag.getStartTime())) {
                                itemBinding.tvCouponInvalid.setVisibility(View.VISIBLE);
                                itemBinding.ivDownSemiCircle.setVisibility(View.GONE);
                                itemBinding.tvCouponButton.setText("未生效");
                                itemBinding.tvCouponButton.setTextColor(0xff888E91);
                                itemBinding.tvCouponButton.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.shape_goods_coupon_button_bg_3));
                                itemBinding.tvCouponButton.setOnClickListener(null);
                            } else {
                                itemBinding.tvCouponInvalid.setVisibility(View.GONE);
                                itemBinding.ivDownSemiCircle.setVisibility(View.VISIBLE);
                            }
                        } else {
                            itemBinding.tvCouponInvalid.setVisibility(View.GONE);
                            itemBinding.ivDownSemiCircle.setVisibility(View.VISIBLE);
                        }
                        baseViewHolder.addOnClickListener(itemBinding.tvCouponRule.getId());
                    }
                };
                binding.recyclerview.setAdapter(adapter);
                adapter.setOnItemChildClickListener((baseQuickAdapter, v, i) -> {
                    if (v.getId() == R.id.tv_coupon_rule) {
                        if (getParentFragment() != null) {
                            dismiss();
                            CouponTag couponTag = respCouponTag.getCouponTagList().get(i);
                            ((SupportFragment) getParentFragment())
                                    .start(MyCouponDetail2Fragment.getInstance(String.valueOf(couponTag.getId()), "", "0"));
                        }
                    }
                    if (v.getId() == R.id.tv_coupon_button) {
                        if (!AccountHelper.getInstance().isLogin()) {
                            startActivity(new Intent(getActivity(), LoginActivity.class));
                            return;
                        }
                        CouponTag couponTag = respCouponTag.getCouponTagList().get(i);
                        if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 1) {
                            viewModel.getCouponById(String.valueOf(couponTag.getId()), i);
                        }
                        if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 2) {
                            if (getParentFragment() != null) {
                                dismiss();
                                ((SupportFragment) getParentFragment())
                                        .start(ImproveOrderFragment.newInstancePromotion(
                                                        String.valueOf(couponTag.getId()),
                                                        String.valueOf(couponTag.getType())
                                                )
                                        );
                            }

                        }
                    }
                });
            }

        });

    }

    private String formatDate(CouponTag couponTag) {
        String startTime = "未知时间";
        String endTime = "未知时间";
        if (!TextUtils.isEmpty(couponTag.getStartTime())) {
            startTime = DateUtil.formatTime(couponTag.getStartTime(), "yyyy.MM.dd");
        }
        if (!TextUtils.isEmpty(couponTag.getEndTime())) {
            endTime = DateUtil.formatTime(couponTag.getEndTime(), "yyyy.MM.dd");
        }
        return String.format(Locale.getDefault(), "%s-%s", startTime, endTime);
    }

    private boolean isEffective(String startTime) {
        Calendar now = Calendar.getInstance();
        Calendar start = Calendar.getInstance();
        start.setTime(DateUtil.parseTime(startTime, "yyyy-MM-dd HH:mm:ss"));
        return now.before(start);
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
