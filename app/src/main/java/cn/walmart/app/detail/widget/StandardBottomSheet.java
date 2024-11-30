package cn.walmart.app.detail.widget;

import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.motion.widget.MotionLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutStandardAttrItemBinding;
import cn.walmart.app.databinding.LayoutStandardBottomSheetBinding;
import cn.walmart.app.databinding.LayoutStandardItemBinding;
import cn.walmart.app.detail.GoodsDetailViewModel;
import cn.walmart.app.detail.entity.Standard;
import cn.walmart.app.detail.entity.StandardAttr;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;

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

        binding.tvStandard.setText("芋头粉");

        viewModel.productVO.observe(this, it -> {
            if (it.hermesPrice != null) {
                AmountUtil.formatAmount(binding.tvPrice, Math.max(it.price, it.marketPrice));
            } else {
                AmountUtil.formatAmount(binding.tvPrice, it.price);
            }
        });

        viewModel.productInfoVO.observe(this, it -> {
            binding.tvTitle.setText(it.chineseName);
        });


        viewModel.goodsSerial.observe(this, it -> {
            if (it == null || it.isEmpty()) return;
            MerchantProductBean.GoodsSerial goodsSerial = it.get(0);
            Glide.with(this)
                    .load(goodsSerial.merchantProdMedia.pictureUrl)
                    .centerCrop()
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners((int) (8 * getResources().getDisplayMetrics().density))))
                    .into(binding.ivImageView);

            List<Standard> list = new ArrayList<>();

            StandardAttr attr1 = new StandardAttr("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg", "芋头粉");
            StandardAttr attr2 = new StandardAttr("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg", "蓝色");
            StandardAttr attr3 = new StandardAttr("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg", "绿色");
            StandardAttr attr4 = new StandardAttr("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg", "红色");
            StandardAttr attr5 = new StandardAttr("https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/bktdev-mdsezhongtai-8487831373961052160.jpeg", "黑色");
            Standard item1 = new Standard("颜色", Arrays.asList(
                    attr1, attr2, attr3, attr4, attr5
            ));
            list.add(item1);


            StandardAttr attr11 = new StandardAttr(null, "M");
            StandardAttr attr21 = new StandardAttr(null, "S");
            StandardAttr attr31 = new StandardAttr(null, "L");
            StandardAttr attr41 = new StandardAttr(null, "XL");
            StandardAttr attr51 = new StandardAttr(null, "XXL");
            StandardAttr attr61 = new StandardAttr(null, "XXXL");
            Standard item2 = new Standard("尺码", Arrays.asList(
                    attr11, attr21, attr31, attr41, attr51, attr61
            ));
            list.add(item2);


            binding.recycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            binding.recycler.addItemDecoration(
                    new HorizontalDividerItemDecoration.Builder(getActivity())
                            .color(Color.parseColor("#ffffffff"))
                            .size(getResources().getDimensionPixelSize(R.dimen.dp_12))
                            .build()
            );
            binding.recycler.setAdapter(new BaseQuickAdapter<>(R.layout.layout_standard_item, list) {
                @Override
                protected void convert(@NonNull BaseViewHolder baseViewHolder, Standard standard) {
                    LayoutStandardItemBinding itemBinding = LayoutStandardItemBinding.bind(baseViewHolder.itemView);
                    itemBinding.tvStandardTitle.setText(standard.getStandardName());
                    itemBinding.recyclerStandard.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                    itemBinding.recyclerStandard.addItemDecoration(
                            new FlexboxItemDecoration(getResources().getDimensionPixelSize(R.dimen.dp_12),0xffffffff)
                    );
                    itemBinding.recyclerStandard.setAdapter(new BaseQuickAdapter<>(R.layout.layout_standard_attr_item, standard.getStandardList()) {
                        @Override
                        protected void convert(@NonNull BaseViewHolder baseViewHolder, StandardAttr standardAttr) {
                            LayoutStandardAttrItemBinding attrItemBinding = LayoutStandardAttrItemBinding.bind(baseViewHolder.itemView);
                            attrItemBinding.ivStandard.setVisibility(TextUtils.isEmpty(standardAttr.getImage()) ? View.GONE : View.VISIBLE);
                            if (!TextUtils.isEmpty(standardAttr.getImage())) {
                                Glide.with(StandardBottomSheet.this)
                                        .load(standardAttr.getImage())
                                        .centerCrop()
                                        .apply(RequestOptions.circleCropTransform())
                                        .into(attrItemBinding.ivStandard);
                            }
                            attrItemBinding.tvStandard.setText(standardAttr.getBody());
                        }
                    });
                }
            });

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
                params.height = (int) (700 * getResources().getDisplayMetrics().density);
                bottomSheet.setLayoutParams(params);
                BottomSheetBehavior<FrameLayout> bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                bottomSheetBehavior.setPeekHeight((int) (700 * getResources().getDisplayMetrics().density));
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
