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

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutCouponBottomSheetBinding;
import cn.walmart.app.detail.GoodsDetailViewModel;
import cn.walmart.app.detail.entity.CouponTag;
import cn.walmart.app.detail.entity.RespCouponTag;

public class CouponBottomSheet extends BottomSheetDialogFragment {

    private LayoutCouponBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;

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

            if(binding.groupPromotionsTag1.getVisibility()==View.GONE && binding.groupPromotionsTag2.getVisibility()==View.GONE){
                binding.groupLayoutPromotions.setVisibility(View.GONE);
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
