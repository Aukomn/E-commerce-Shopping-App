package cn.walmart.app.detail;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.bumptech.glide.Glide;
import com.youth.banner.Banner;

import cn.walmart.app.R;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.databinding.ModuleProductBinding;
import cn.walmart.app.detail.adapter.BannerImageAdapter;
import cn.walmart.app.detail.adapter.BannerImageHolder;
import cn.walmart.app.detail.entity.RespCouponTag;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.detail.widget.NumIndicator;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;

public class ModuleProduct {

    private final ModuleProductBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleProduct(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleProductBinding binding) {
        this.binding = binding;
        this.activity = activity;
        this.viewModel = viewModel;
        initViewModel();
    }

    public void initViewModel() {
        viewModel.bannerList.observe(activity, list -> {
            Banner<GoodsBannerBean, BannerImageAdapter<GoodsBannerBean>> banner = binding.banner;
            banner.setAdapter(new BannerImageAdapter<GoodsBannerBean>(list) {
                @Override
                public void onBindView(BannerImageHolder holder, GoodsBannerBean data, int position, int size) {
                    Glide.with(holder.itemView).load(data.pictureUrl).centerCrop().into(holder.imageView);
                }
            });
            banner.addBannerLifecycleObserver(activity);
            banner.setIndicator(new NumIndicator(activity));
        });
        viewModel.productInfoVO.observe(activity, it -> {
            binding.tvGoodsName.setText(it.chineseName);
            binding.tvGoodsDesc.setText(it.subtitle == null ? "" : it.subtitle);
            binding.tvGoodsDesc.setVisibility(it.subtitle == null ? View.GONE : View.VISIBLE);
            binding.tvGoodsUnit.setText(it.unit == null ? "" : "/" + it.unit);
            binding.tvGoodsUnit.setVisibility(it.unit == null ? View.GONE : View.VISIBLE);
        });
        viewModel.productVO.observe(activity, it -> {
            AmountUtil.formatAmount(binding.tvGoodsPrice, it.price);
            binding.tvGoodsDeliveryType.setVisibility(TextUtils.isEmpty(it.deliveryTypes) ? View.GONE : View.VISIBLE);
            if (!TextUtils.isEmpty(it.deliveryTypes)) {
                switch (it.deliveryTypes.split(",")[0]) {
                    case "1":
                        binding.tvGoodsDeliveryType.setText("极速达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagFastDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(activity,R.drawable.bg_line_7f0071dc_r3));
                        break;
                    case "2":
                        binding.tvGoodsDeliveryType.setText("半日达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagHalfDayDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(activity,R.drawable.bg_line_7f54b92a_r3));
                        break;
                    case "3":
                        binding.tvGoodsDeliveryType.setText("次日达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagHalfDayDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(activity,R.drawable.bg_line_7f54b92a_r3));
                        break;
                    case "4":
                        binding.tvGoodsDeliveryType.setText("全球购");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagGlobalPurchasing);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(activity,R.drawable.bg_line_7f6a00b4_r3));
                        break;
                }
            }
        });
        viewModel.couponTag.observe(activity, it -> {
            binding.llCouponLayout.removeAllViews();
            if (it != null && !it.isEmpty()) {
                for (RespCouponTag respCouponTag : it) {
                    if (respCouponTag.getCouponTagList() != null && !respCouponTag.getCouponTagList().isEmpty()) {
                        for (int i = 0; i < respCouponTag.getCouponTagList().size(); i++) {
                            if (binding.llCouponLayout.getChildCount() > 1) break;
                            View view = activity.getLayoutInflater().inflate(R.layout.coupon_tag_view, binding.llCouponLayout, false);
                            TextView text = view.findViewById(R.id.coupon_text);
                            text.setText(respCouponTag.getCouponTagList().get(i).getTagDesc());
                            if (binding.llCouponLayout.getChildCount() > 0) {
                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                                params.setMarginStart(dpToPx(activity));
                                view.setLayoutParams(params);
                            }
                            binding.llCouponLayout.addView(view);
                        }
                    }
                }
            } else {
                binding.llCouponLayout.setVisibility(View.GONE);
            }
        });
        viewModel.superscriptVO.observe(activity, it -> {
            if (it != null && !it.isEmpty()) {
                for (MerchantProductBean.SuperscriptVO superscriptVO : it) {
                    if ("1".equals(superscriptVO.intervalType) && "4".equals(superscriptVO.displayType)) {
                        binding.ivGoodsGoodFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.ivGoodsGoodFlag).load(superscriptVO.iconUrl).into(binding.ivGoodsGoodFlag);
                    }
                    if ("1".equals(superscriptVO.intervalType) && "3".equals(superscriptVO.displayType)) {
                        binding.tvGoodsNameFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.tvGoodsNameFlag).load(superscriptVO.iconUrl).into(binding.tvGoodsNameFlag);
                    }
                }
            } else {
                binding.ivGoodsGoodFlag.setVisibility(View.GONE);
                binding.tvGoodsNameFlag.setVisibility(View.GONE);
            }
        });
        binding.tvGoodsAddress.setText(ShareInfo.getInstance().getAddress());
    }


    private int dpToPx(Context context) {
        return (int) (12 * context.getResources().getDisplayMetrics().density + 0.5f);
    }

}
