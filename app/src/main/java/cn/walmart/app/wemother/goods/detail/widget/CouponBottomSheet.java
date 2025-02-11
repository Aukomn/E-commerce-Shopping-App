package cn.walmart.app.wemother.goods.detail.widget;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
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
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutCouponBottomSheetBinding;
import cn.walmart.app.databinding.LayoutGoodsCouponItemBinding;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemother.coupon.MyCouponDetail2Fragment;
import cn.walmart.app.wemother.goods.detail.model.CouponTag;
import cn.walmart.app.wemother.goods.detail.model.RespCouponTag;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemutil.AmountUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.MoneyTextUtils;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import me.yokeyword.fragmentation.SupportFragment;

public class CouponBottomSheet extends BottomSheetDialogFragment {

    private LayoutCouponBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;
    private BaseQuickAdapter<CouponTag, BaseViewHolder> adapter;
    private final List<RespCouponTag> respCouponTagData = new ArrayList<>();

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
                if (adapter != null) {
                    adapter.notifyItemChanged(it);
                }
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

                        List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
                        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
                        paramExtCoupon.setStatus("2");
                        paramExtCoupon.setCoupon_id(String.valueOf(couponTag.getId()));
                        paramExtCoupon.setCoupon_name(couponTag.getTitle());
                        paramExtCoupons.add(paramExtCoupon);
                        String strParamExtCoupon = new Gson().toJson(paramExtCoupons);

                        ((SupportFragment) getParentFragment())
                                .start(ImproveOrderFragment.newInstancePromotion(
                                        String.valueOf(couponTag.getId()),
                                        String.valueOf(couponTag.getType()),
                                        couponTag.getTitle(),
                                        strParamExtCoupon, String.valueOf(couponTag.getSubType()))
                                );
                    }
                });
            } else {
                binding.groupPromotionsTag2.setVisibility(View.GONE);
            }

            if (binding.groupPromotionsTag1.getVisibility() == View.GONE && binding.groupPromotionsTag2.getVisibility() == View.GONE) {
                binding.groupLayoutPromotions.setVisibility(View.GONE);
            }

            if (!it.isEmpty() && it.get(0).getCouponTagList().isEmpty()) {
                binding.tvGoodsCouponCoupon.setVisibility(View.GONE);
            } else {
                binding.tvGoodsCouponCoupon.setVisibility(View.VISIBLE);
                height();

            }


        });
        adapter = new BaseQuickAdapter<>(R.layout.layout_goods_coupon_item, viewModel.couponTag.getValue().get(0).getCouponTagList()) {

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
                itemBinding.tvCouponDesc.setText(String.format("满%s可用", MoneyTextUtils.toMoney2(couponTag.getUseLimit())));
                itemBinding.tvCouponDate.setText(DateUtil.formatData(couponTag.getStartTime(), couponTag.getEndTime()));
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
                if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 3) {
                    itemBinding.tvCouponInvalid.setVisibility(View.VISIBLE);
                    itemBinding.ivDownSemiCircle.setVisibility(View.GONE);
                    itemBinding.tvCouponButton.setText("适用商品");
                    itemBinding.tvCouponButton.setTextColor(0xffed220b);
                    itemBinding.tvCouponButton.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.shape_goods_coupon_button_bg_2));
                    baseViewHolder.addOnClickListener(itemBinding.tvCouponButton.getId());
                }
                if (couponTag.getCouponStatus() != null && couponTag.getCouponStatus() == 2) {
                    itemBinding.tvCouponInvalid.setVisibility(View.GONE);
                    itemBinding.ivDownSemiCircle.setVisibility(View.VISIBLE);
                    itemBinding.tvCouponButton.setTextColor(0xffed220b);
                    itemBinding.tvCouponButton.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.shape_goods_coupon_button_bg_2));
                    itemBinding.tvCouponButton.setText("去使用");
                    baseViewHolder.addOnClickListener(itemBinding.tvCouponButton.getId());
                }

                baseViewHolder.addOnClickListener(itemBinding.lilaGuize.getId());
            }
        };
        binding.recyclerview.setAdapter(adapter);
        adapter.setOnItemChildClickListener((baseQuickAdapter, v, i) -> {
            if (v.getId() == R.id.lila_guize) {
                if (getParentFragment() != null) {
                    dismiss();
                    CouponTag couponTag = viewModel.couponTag.getValue().get(0).getCouponTagList().get(i);
                    ((SupportFragment) getParentFragment())
                            .start(MyCouponDetail2Fragment.getInstance(String.valueOf(couponTag.getId()), "", "0", true));
                }
            }
            if (v.getId() == R.id.tv_coupon_button) {
                if (!AccountHelper.getInstance().isLogin()) {
                    startActivity(new Intent(getActivity(), LoginActivity.class));
                    return;
                }
                CouponTag couponTag = viewModel.couponTag.getValue().get(0).getCouponTagList().get(i);

                if (couponTag.getCouponStatus() != null) {
                    if (couponTag.getCouponStatus() == 1) {
                        viewModel.getCouponById(String.valueOf(couponTag.getId()), i);
                    } else if (couponTag.getCouponStatus() == 2 || couponTag.getCouponStatus() == 3) {
                        if (getParentFragment() != null) {
                            dismiss();

                            List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
                            ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
                            paramExtCoupon.setStatus("2");
                            paramExtCoupon.setCoupon_id(couponTag.getId() + "");
                            paramExtCoupon.setCoupon_name(couponTag.getTitle());
                            paramExtCoupons.add(paramExtCoupon);
                            String strParamExtCoupon = new Gson().toJson(paramExtCoupons);

                            ((SupportFragment) getParentFragment())
                                    .start(ImproveOrderFragment.newInstancePromotion(
                                            String.valueOf(couponTag.getId()),
                                            String.valueOf(couponTag.getType()),
                                            couponTag.getTitle(),
                                            strParamExtCoupon, String.valueOf(couponTag.getSubType()))
                                    );
                        }
                    }
                }
            }
        });

    }


    @Override
    public void onStart() {
        super.onStart();

    }

    private void height() {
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
                GradientDrawable gradientDrawable = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM, // 渐变方向，从顶部到底部
                        new int[]{Color.TRANSPARENT, Color.WHITE} // 渐变颜色数组
                );
                getDialog().getWindow().setBackgroundDrawable(gradientDrawable);
//                getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

                Window window = getDialog().getWindow();

                if (window != null) {
                    // The status bar should always be transparent because of the window animation.
                    window.setStatusBarColor(0);

                    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                        // It can be transparent for API 23 and above because we will handle switching the status
                        // bar icons to light or dark as appropriate. For API 21 and API 22 we just set the
                        // translucent status bar.
                        window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                    }

                    int edgeToEdgeFlags =
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
                    window.getDecorView().setSystemUiVisibility(edgeToEdgeFlags);
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}
