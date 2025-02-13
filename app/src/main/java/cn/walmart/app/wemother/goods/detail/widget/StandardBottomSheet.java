package cn.walmart.app.wemother.goods.detail.widget;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Arrays;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutStandardBottomSheetBinding;
import cn.walmart.app.wemmodel.event.AddCartEvent;
import cn.walmart.app.wemother.goods.detail.adapter.StandardAdapter;
import cn.walmart.app.wemother.goods.detail.model.StandardStepView;
import cn.walmart.app.wemother.goods.detail.model.StandardUI;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemutil.AmountUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;

public class StandardBottomSheet extends BottomSheetDialogFragment {

    private LayoutStandardBottomSheetBinding binding;
    private final GoodsDetailViewModel viewModel;

    private StandardAdapter adapter;
    private int stepValue=1;

    private int defaultHeight=0;

    public StandardBottomSheet(GoodsDetailViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = LayoutStandardBottomSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    private float startY = 0f;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EventBus.getDefault().register(this);
        if (getContext() == null) return;

        binding.ivClose.setOnClickListener(v -> dismiss());

        viewModel.productInfoVO.observe(this, it -> {
            binding.tvTitle.setText(it.chineseName);
        });

        binding.btnAddCart.setOnClickListener(v -> {
            if (viewModel.standardUI.getValue() != null) {
                StandardUI mStandardUI = viewModel.standardUI.getValue();
                mStandardUI.step.setValue(stepValue);
                viewModel.standardUI.setValue(mStandardUI);

                dismiss();
                EventBus.getDefault().post(new AddCartEvent().setType(1));
            }
        });

        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false){
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        });
        binding.recycler.addItemDecoration(
                new HorizontalDividerItemDecoration.Builder(getActivity())
                        .color(Color.parseColor("#ffffffff"))
                        .size(getResources().getDimensionPixelSize(R.dimen.dp_24))
                        .build()
        );

        binding.ivImageView.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom>defaultHeight){
                defaultHeight=bottom;
            }
            if (binding.view.getLayoutParams().height<200){
                binding.view.getLayoutParams().height=bottom+binding.constraintLayoutTop.getMeasuredHeight();
                binding.view.requestLayout();
            }
            int moveHeight=0;
            if (bottom!=defaultHeight){
                moveHeight=bottom-defaultHeight+binding.constraintLayoutTop.getMeasuredHeight();
            }
            binding.recycler.setTranslationY(moveHeight);

        });

        binding.view.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom<=0){
                binding.view.getLayoutParams().height=100;
                binding.view.requestLayout();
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

        adapter = new StandardAdapter(null, viewModel);

        binding.recycler.setAdapter(adapter);

        viewModel.standardUI.observe(this, it -> {
            if (it == null) return;
            Glide.with(this)
                    .load(it.getBindingImage())
                    .transform(new RoundedCorners((int) (12 * getResources().getDisplayMetrics().density)))
                    .into(binding.ivImageView);

            binding.tvStandard.setText(it.getStandardBuild());

            AmountUtil.formatAmount(binding.tvPrice, it.hermesPrice != null && it.hermesPrice > 0 ? it.hermesPrice : it.price);

            try {
                if (it.secondary == null) {
                    adapter.setNewData(Arrays.asList(it.main, it.step));
                } else {
                    adapter.setNewData(Arrays.asList(it.main, it.secondary, it.step));
                }
            } catch (Exception e) {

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
                //params.height = getResources().getDimensionPixelSize(R.dimen.dp_730);
                int height = ScreenUtils.getScreenHeight() / 8 * 7;
                params.height = height;
                bottomSheet.setLayoutParams(params);
                BottomSheetBehavior<FrameLayout> bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                bottomSheetBehavior.setPeekHeight(height);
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


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddCartEvent(StandardStepView stepView) {
        stepValue=stepView.getValue();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
        viewModel.standardTitle.setValue(viewModel.standardUI.getValue().getStandardBuild());
        binding = null;
    }

}
