package cn.walmart.app.detail.widget;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.coupon.adapters.CouponListAdapter;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.coupon.fragment.MyCouponDetail2Fragment;
import cn.walmart.app.databinding.LayoutCouponBottomSheetBinding;
import cn.walmart.app.detail.GoodsDetailViewModel;
import cn.walmart.app.detail.entity.CouponTag;
import cn.walmart.app.detail.entity.RespCouponTag;
import cn.walmart.app.detail.utils.CouponUtil;
import cn.walmart.app.platform.improveorder.ImproveOrderFragment;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

public class CouponBottomSheet extends BottomSheetDialogFragment {

    private LayoutCouponBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;
    private final HyperBaseFragment fragment;

    public CouponBottomSheet(GoodsDetailViewModel viewModel, HyperBaseFragment fragment) {
        this.viewModel = viewModel;
        this.fragment = fragment;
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

        viewModel.couponTag.observe(this, it -> {

            if (it == null || it.isEmpty()) return;

            RespCouponTag respCouponTag = it.get(0);

            if (respCouponTag.getSingleTagList() != null && !respCouponTag.getSingleTagList().isEmpty()) {
                binding.groupPromotionsTag1.setVisibility(View.VISIBLE);
                CouponTag couponTag = respCouponTag.getSingleTagList().get(0);
                binding.tvGoodsCouponPromotionsTag1.setText(couponTag.getTagName());
                binding.tvGoodsCouponPromotionsBody1.setText(couponTag.getTagDesc());
            } else {
                binding.groupPromotionsTag1.setVisibility(View.GONE);
            }

            if (respCouponTag.getOptionTagList() != null && !respCouponTag.getOptionTagList().isEmpty()) {
                binding.groupPromotionsTag2.setVisibility(View.VISIBLE);
                String bodyDesc = String.join(",", respCouponTag.getOptionTagList().stream().map(CouponTag::getTagDesc).collect(Collectors.toList()));
                binding.tvGoodsCouponPromotionsBody2.setText(bodyDesc);
            } else {
                binding.groupPromotionsTag2.setVisibility(View.GONE);
            }

            if (binding.groupPromotionsTag1.getVisibility() == View.GONE && binding.groupPromotionsTag2.getVisibility() == View.GONE) {
                binding.groupLayoutPromotions.setVisibility(View.GONE);
            }

            if (respCouponTag.getCouponTagList() != null && !respCouponTag.getCouponTagList().isEmpty()) {
                CouponListAdapter couponsItemAdapter = new CouponListAdapter(respCouponTag.getCouponTagList().stream().map(CouponUtil::mapping).collect(Collectors.toList()), "0");
                binding.recyclerview.setAdapter(couponsItemAdapter);

                couponsItemAdapter.setOnItemChildClickListener((baseQuickAdapter, v, i) -> {
                    if (v.getId() == R.id.tv_shiyong || v.getId() == R.id.tv_shiyong2) {
                        dismiss();
                        MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);
                        fragment.start(ImproveOrderFragment.newInstancePromotion(canUseCouponList.getHermesId() + "", canUseCouponList.getSubType() + "", "满减", "满" + canUseCouponList.getUseLimit() + "可用"));
                    }
                });

                couponsItemAdapter.setOnItemClickListener((baseQuickAdapter, v, i) -> {
                    dismiss();
                    MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);
                    fragment.start(MyCouponDetail2Fragment.getInstance(canUseCouponList.getHermesId() + "", canUseCouponList.getCouponId(), "0"));
                });

            }

        });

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
