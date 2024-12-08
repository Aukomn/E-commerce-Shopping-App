package cn.walmart.app.detail;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexboxLayout;
import com.youth.banner.Banner;

import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.databinding.ModuleProductBinding;
import cn.walmart.app.detail.adapter.BannerMultipleTypesAdapter;
import cn.walmart.app.detail.entity.RespCouponTag;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.detail.widget.CouponBottomSheet;
import cn.walmart.app.detail.widget.ImageNumIndicator;
import cn.walmart.app.detail.widget.StandardBottomSheet;
import cn.walmart.app.detail.widget.VideoNumIndicator;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;

public class ModuleProduct {

    private ModuleProductBinding binding;
    private final HyperBaseFragment fragment;
    private final GoodsDetailViewModel viewModel;

    public ModuleProduct(HyperBaseFragment fragment, GoodsDetailViewModel viewModel, ModuleProductBinding binding) {
        this.binding = binding;
        this.fragment = fragment;
        this.viewModel = viewModel;
        initView();
        initViewModel();
        initListener();
    }

    private void initView() {
        Banner<GoodsBannerBean, BannerMultipleTypesAdapter> banner = binding.banner;
        banner.addBannerLifecycleObserver(fragment);
    }

    private void initListener() {
        binding.tvGoodsStandardSelect.setOnClickListener(v -> {
            StandardBottomSheet bottomSheet = new StandardBottomSheet(viewModel);
            bottomSheet.show(fragment.getChildFragmentManager(), "bottom_sheet");
        });
        binding.tvGoodsLook.setOnClickListener(v -> {
            CouponBottomSheet bottomSheet = new CouponBottomSheet(viewModel);
            bottomSheet.show(fragment.getChildFragmentManager(), "coupon_sheet");
        });
    }

    public void initViewModel() {
        viewModel.bannerList.observe(fragment, list -> {
            Banner<GoodsBannerBean, BannerMultipleTypesAdapter> banner = binding.banner;
            banner.setAdapter(new BannerMultipleTypesAdapter(fragment.getContext(), list.stream().limit(8).collect(Collectors.toList())));
            boolean hasVideo = false;
            for (int i = 0; i < list.stream().limit(8).collect(Collectors.toList()).size(); i++) {
                if (list.get(i).type == 7) {
                    hasVideo = true;
                    break;
                }
            }
            banner.removeIndicator();
            if (hasVideo) {
                VideoNumIndicator videoNumIndicator = new VideoNumIndicator(fragment.getContext());
                videoNumIndicator.setList(new ArrayList<>(Objects.requireNonNull(viewModel.bannerList.getValue()).stream().limit(8).collect(Collectors.toList())));
                banner.setIndicator(videoNumIndicator);
                banner.setOnBannerListener((data, position) -> {
                    ArrayList<GoodsBannerBean> newList = new ArrayList<>(viewModel.bannerList.getValue());
                    startToImageActivity(new ArrayList<>(newList.stream().filter(it -> it.type != 7).collect(Collectors.toList())));
                });
            } else {
                banner.setIndicator(new ImageNumIndicator(fragment.getContext()));
                banner.setOnBannerListener((data, position) -> {
                    startToImageActivity(viewModel.bannerList.getValue());
                });
            }
        });
        viewModel.productInfoVO.observe(fragment, it -> {
            binding.tvGoodsName.setText(it.chineseName);
            binding.tvGoodsDesc.setText(it.subtitle == null ? "" : it.subtitle);
            binding.tvGoodsDesc.setVisibility(it.subtitle == null ? View.GONE : View.VISIBLE);
            binding.tvGoodsUnit.setText(it.unit == null ? "" : "/" + it.unit);
            binding.tvGoodsUnit.setVisibility(it.unit == null ? View.GONE : View.VISIBLE);
            binding.groupSafe.setVisibility(it.returnPolicy != null ? View.VISIBLE : View.GONE);
            if (it.returnPolicy != null) {
                if (it.returnPolicy == 1) {
                    binding.tvGoodsSafeTips.setText("支持7天无理由退货");
                } else if (it.returnPolicy == 0) {
                    binding.tvGoodsSafeTips.setText("不支持7天无理由退货");
                } else {
                    binding.groupSafe.setVisibility(View.GONE);
                }
            } else {
                binding.groupSafe.setVisibility(View.GONE);
            }
        });

        viewModel.productVO.observe(fragment, it -> {

            AmountUtil.formatAmount(binding.tvGoodsPrice, it.hermesPrice != null && it.hermesPrice > 0 ? it.hermesPrice : it.price);

            Double secondPrice = getSecondPrice(it.price, it.marketPrice, it.hermesPrice);
            binding.tvGoodsLinePrice.setVisibility(View.GONE);
            if (secondPrice != null) {
                binding.tvGoodsLinePrice.setVisibility(View.VISIBLE);
                binding.tvGoodsLinePrice.setText(String.format(Locale.getDefault(), "¥%.2f", secondPrice));
                binding.tvGoodsLinePrice.setPaintFlags(binding.tvGoodsLinePrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }

            if (it.hermesType != null && it.hermesType == 1400) {
                binding.groupNewPrice.setVisibility(View.VISIBLE);
            } else {
                binding.groupNewPrice.setVisibility(View.GONE);
            }

            binding.tvGoodsDeliveryType.setVisibility(TextUtils.isEmpty(it.deliveryTypes) ? View.GONE : View.VISIBLE);
            if (!TextUtils.isEmpty(it.deliveryTypes)) {
                switch (it.deliveryTypes.split(",")[0]) {
                    case "1":
                        binding.tvGoodsDeliveryType.setText("极速达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagFastDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f0071dc_r3));
                        break;
                    case "2":
                        binding.tvGoodsDeliveryType.setText("全城配");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagCityWideDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f8e360d_r3));
                        break;
                    case "3":
                        binding.tvGoodsDeliveryType.setText("准时达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagHalfDayDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f54b92a_r3));
                        break;
                    case "4":
                        binding.tvGoodsDeliveryType.setText("全球购");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagGlobalPurchasing);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f6a00b4_r3));
                        break;
                }
            }
        });
        viewModel.mpRestrictVO.observe(fragment, it -> {
            binding.groupGoodsLimit.setVisibility(it == null || it.restrictType == null ? View.GONE : View.VISIBLE);
            if (it != null && it.restrictType != null && it.restrictType != 0) {
                binding.tvGoodsLimit.setText(String.format(Locale.getDefault(), "限购%d件", it.restrictNum));
            }
        });
        viewModel.couponTag.observe(fragment, it -> {
            binding.flCouponLayout.removeAllViews();
            if (it != null && !it.isEmpty()) {
                binding.groupGoodsCoupon.setVisibility(View.VISIBLE);
                for (RespCouponTag respCouponTag : it) {
                    if (respCouponTag.getCouponTagList() != null && !respCouponTag.getCouponTagList().isEmpty()) {
                        binding.tvGoodsLook.setText("去领取");
                        for (int i = 0; i < respCouponTag.getCouponTagList().size(); i++) {
                            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                            params.setFlexShrink(0);
                            boolean isCard = respCouponTag.getCouponTagList().get(i).getIsInterestCard() != null && respCouponTag.getCouponTagList().get(i).getIsInterestCard() == 1;
                            View view = fragment.getLayoutInflater().inflate(isCard ? R.layout.coupon_card_view : R.layout.coupon_tag_view, binding.flCouponLayout, false);
                            TextView text = view.findViewById(R.id.coupon_text);
                            text.setText(respCouponTag.getCouponTagList().get(i).getTagDesc());
                            if (binding.flCouponLayout.getChildCount() > 0) {
                                params.setMarginStart(Objects.requireNonNull(fragment.getContext()).getResources().getDimensionPixelSize(R.dimen.dp_12));
                            }
                            view.setLayoutParams(params);
                            binding.flCouponLayout.addView(view);
                        }
                    }
                    if (respCouponTag.getOptionTagList() != null && !respCouponTag.getOptionTagList().isEmpty()) {
                        if (binding.flCouponLayout.getChildCount() > 0) {
                            binding.tvGoodsLook.setText("去领取 / 去看看");
                        } else {
                            binding.tvGoodsLook.setText("去看看");
                        }
                        for (int i = 0; i < respCouponTag.getOptionTagList().size(); i++) {
                            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                            params.setFlexShrink(0);
                            View view = fragment.getLayoutInflater().inflate(R.layout.promotions_tag_view, binding.flCouponLayout, false);
                            TextView text = view.findViewById(R.id.promotions_text);
                            text.setText(respCouponTag.getOptionTagList().get(i).getTagDesc());
                            if (binding.flCouponLayout.getChildCount() > 0) {
                                params.setMarginStart(Objects.requireNonNull(fragment.getContext()).getResources().getDimensionPixelSize(R.dimen.dp_12));
                            }
                            view.setLayoutParams(params);
                            if (binding.flCouponLayout.getChildCount() > 1 && i == 0) {
                                binding.flCouponLayout.addView(view, 1);
                            } else if (binding.flCouponLayout.getChildCount() > 3 && i == 1) {
                                binding.flCouponLayout.addView(view, 3);
                            } else {
                                binding.flCouponLayout.addView(view);
                            }
                        }
                    }
                }
            } else {
                binding.groupGoodsCoupon.setVisibility(View.GONE);
            }
        });
        viewModel.superscriptVO.observe(fragment, it -> {
            if (it != null && !it.isEmpty()) {
                for (MerchantProductBean.SuperscriptVO superscriptVO : it) {
                    if ("4".equals(superscriptVO.displayType)) {
                        binding.ivGoodsGoodFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.ivGoodsGoodFlag).load(superscriptVO.iconUrl).into(binding.ivGoodsGoodFlag);
                    }
                    if ("3".equals(superscriptVO.displayType)) {
                        binding.tvGoodsNameFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.tvGoodsNameFlag).load(superscriptVO.iconUrl).into(binding.tvGoodsNameFlag);
                    }
                }
            } else {
                binding.ivGoodsGoodFlag.setVisibility(View.GONE);
                binding.tvGoodsNameFlag.setVisibility(View.GONE);
            }
        });

        viewModel.standardTitle.observe(fragment, it -> {
            if (it != null) {
                binding.tvGoodsStandard.setText(it);
            }
        });

        viewModel.goodsSerial.observe(fragment, it -> {
            if (it != null && !it.isEmpty()) {
                for (MerchantProductBean.GoodsSerial goodsSerial : it) {
                    if (goodsSerial.merchantProdMedia == null || TextUtils.isEmpty(goodsSerial.merchantProdMedia.pictureUrl)) {
                        goodsSerial.merchantProdMedia = new MerchantProductBean.SerialMerchantProdMedia();
                        goodsSerial.merchantProdMedia.pictureUrl = "";
                    }
                }
                binding.tvGoodsStandardSelect.setText(String.format(Locale.getDefault(), "%d款可选", it.size()));
                binding.groupStandard.setVisibility(View.VISIBLE);
                binding.recycler.setLayoutManager(new LinearLayoutManager(fragment.getContext(), LinearLayoutManager.HORIZONTAL, false));
                binding.recycler.addItemDecoration(
                        new VerticalDividerItemDecoration.Builder(fragment.getContext())
                                .color(Color.parseColor("#ffffffff"))
                                .size(fragment.getResources().getDimensionPixelSize(R.dimen.dp_8))
                                .build()
                );
                binding.recycler.setAdapter(new BaseQuickAdapter<>(R.layout.layout_standard_image_item, it) {
                    @Override
                    protected void convert(@NonNull BaseViewHolder baseViewHolder, MerchantProductBean.GoodsSerial s) {
                        ImageView view = baseViewHolder.getView(R.id.iv_image);
                        Glide.with(view)
                                .load(s.merchantProdMedia.pictureUrl)
                                .placeholder(R.drawable.ic_goods_detail_default_svg)
                                .error(R.drawable.ic_goods_detail_default_svg)
                                .transform(new RoundedCorners((int) (4 * view.getResources().getDisplayMetrics().density)))
                                .into(view);
                    }
                });
            }
        });

        binding.tvGoodsAddress.setText(ShareInfo.getInstance().getAddress());
        viewModel.goodsDelivery.observe(fragment, it -> {
            if (it != null && it.getDeliveryday() != null) {
                if (it.getDeliveryday() == 0) {
                    binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "预计最快 %s - %s 送达，具体以您在结算页选择的配送时间而定",
                            it.getDeliveryStartTime(), it.getDeliveryEndTime()
                    ));
                } else if (it.getDeliveryday() == 1) {
                    binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "预计最快 明天 %s - %s 送达，具体以您在结算页选择的配送时间而定",
                            it.getDeliveryStartTime(), it.getDeliveryEndTime()
                    ));
                } else if (it.getDeliveryday() == 2) {
                    binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "预计最快 后天 %s - %s 送达，具体以您在结算页选择的配送时间而定",
                            it.getDeliveryStartTime(), it.getDeliveryEndTime()
                    ));
                } else {
                    binding.tvGoodsTimeTips.setText(
                            String.format(Locale.getDefault(),
                                    "预计最快 %s %s - %s 送达，具体以您在结算页选择的配送时间而定",
                                    DateUtil.formatDate(new Date(System.currentTimeMillis() + it.getDeliveryday() * 1000 * 60 * 60 * 24),
                                            DateUtil.DateFormatMd),
                                    it.getDeliveryStartTime(), it.getDeliveryEndTime()
                            )
                    );
                }
            } else {
                binding.tvGoodsTimeTips.setText("");
                binding.tvGoodsTimeTips.setVisibility(View.GONE);
            }
        });
    }

    private Double getSecondPrice(Double price, Double marketPrice, Double hermesPrice) {
        if (hermesPrice != null && hermesPrice > 0) {
            if (price != null && marketPrice != null) {
                return price > marketPrice ? price : marketPrice;
            } else if (price != null) {
                return price;
            } else return marketPrice;
        } else if (price < marketPrice) {
            return marketPrice;
        }
        return null;
    }

    private void startToImageActivity(ArrayList<GoodsBannerBean> list) {
        Intent intent = new Intent(fragment.getContext(), GoodsImageActivity.class);
        intent.putExtra("images", list);
        fragment.startActivity(intent);
    }

    public void onDestroyView() {
        binding = null;
    }

}
