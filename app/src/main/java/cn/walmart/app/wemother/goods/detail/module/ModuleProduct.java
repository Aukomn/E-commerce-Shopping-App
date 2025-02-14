package cn.walmart.app.wemother.goods.detail.module;

import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.NetworkUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexboxLayout;
import com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack;
import com.youth.banner.Banner;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.LayoutStandardImageItemBinding;
import cn.walmart.app.databinding.ModuleProductBinding;
import cn.walmart.app.wemhome.PlatformHomeFragment;
import cn.walmart.app.wemmodel.GoodsBannerBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.goods.detail.adapter.BannerMultipleTypesAdapter;
import cn.walmart.app.wemother.goods.detail.adapter.BannerVideoHolder;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsFullFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsImageFragment;
import cn.walmart.app.wemother.goods.detail.interfaces.VideoNumIndicatorCallBack;
import cn.walmart.app.wemother.goods.detail.model.RespCouponTag;
import cn.walmart.app.wemother.goods.detail.model.Standard;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemother.goods.detail.widget.CouponBottomSheet;
import cn.walmart.app.wemother.goods.detail.widget.GoodsControlVideo;
import cn.walmart.app.wemother.goods.detail.widget.ImageNumIndicator;
import cn.walmart.app.wemother.goods.detail.widget.StandardBottomSheet;
import cn.walmart.app.wemother.goods.detail.widget.VideoNumIndicator;
import cn.walmart.app.wemother.shop.bean.MerchantProductBean;
import cn.walmart.app.wemusercenter.UserCenterFragment;
import cn.walmart.app.wemutil.AmountUtil;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.MoneyTextUtils;
import cn.walmart.app.wemutil.PriceTextUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ThreadUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.listener.OnSimplePageChangeListener;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;
import me.yokeyword.fragmentation.ISupportFragment;

public class ModuleProduct {

    private final ModuleProductBinding binding;
    private final HyperBaseFragment fragment;
    private final GoodsDetailViewModel viewModel;

    private String mRestricDesc;
    int maxPictureCount = 8;
    int videoStart = -1;
    int pictureStart = -1;
    boolean isFirst = true;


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
        binding.recycler.setLayoutManager(new LinearLayoutManager(fragment.getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.recycler.addItemDecoration(
                new VerticalDividerItemDecoration.Builder(fragment.getContext())
                        .color(Color.parseColor("#ffffffff"))
                        .size(fragment.getResources().getDimensionPixelSize(R.dimen.dp_8))
                        .build()
        );
    }

    private void initListener() {
        binding.tvGoodsStandardSelect.setOnClickListener(v -> {
            StandardBottomSheet bottomSheet = new StandardBottomSheet(viewModel);
            bottomSheet.show(fragment.getChildFragmentManager(), "bottom_sheet");
        });
        binding.tvGoodsLook.setOnClickListener(v -> {
            showCouponBottomSheet();
        });
        binding.tvGoodsLimit.setOnClickListener(v -> {
            ShowCallDialog(mRestricDesc);
        });

        binding.ivGoodsLimitFlag.setOnClickListener(v -> {
            ShowCallDialog(mRestricDesc);
        });


    }

    public void showCouponBottomSheet() {
        CouponBottomSheet bottomSheet = new CouponBottomSheet(viewModel);
        bottomSheet.show(fragment.getChildFragmentManager(), "coupon_sheet");
    }


    /**
     * 限购说明弹框
     */
    private PopupWindow popupWindowCall;

    private void ShowCallDialog(String desc) {
        if (popupWindowCall != null) {
            if (popupWindowCall.isShowing()) {
                return;
            }
        }
        View inflateCard = View.inflate(fragment.getActivity(), R.layout.show_bottom_limit_desc, null);
//        inflateCard.setMinimumHeight(ScreenUtil.getDisplayHeight()/3);
        popupWindowCall = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        Log.d("===ScreenUtil==", "==" + ScreenUtil.getDisplayHeight());
        popupWindowCall.setHeight(ScreenUtil.getDisplayHeight() / 2);
        popupWindowCall.setFocusable(true);
        popupWindowCall.setOutsideTouchable(true);
        popupWindowCall.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = fragment.getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        fragment.getActivity().getWindow().setAttributes(lp);
        TextView tv_titlevalue = inflateCard.findViewById(R.id.tv_titlevalue);
        tv_titlevalue.setText(desc);
        popupWindowCall.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = fragment.getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                fragment.getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.ivCancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowCall.dismiss();
            }
        });
        popupWindowCall.showAtLocation(fragment.getActivity().findViewById(R.id.rootContainer),
                Gravity.BOTTOM, 0, 0);
    }

    public void initViewModel() {
        viewModel.bannerList.observe(fragment, list -> {
            int videoCount = 0;

            list= new ArrayList<>(list.stream().filter(it -> it.type != 8).collect(Collectors.toList()));

            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).type == 7 || list.get(i).type == 4) {
                    videoCount++;
                    if (videoStart < 0) {
                        videoStart = i;
                    }
                } else {
                    if (pictureStart < 0) {
                        pictureStart = i;
                    }
                }

                if (i - videoCount == maxPictureCount) {
                    break;
                }
            }

            maxPictureCount += videoCount;
            ISupportFragment iSupportFragment = fragment.getPreFragment();
            boolean isMiddle = false;
            if (iSupportFragment instanceof PlatformHomeFragment || iSupportFragment instanceof UserCenterFragment) {
                isMiddle = true;
            }
            Banner<GoodsBannerBean, BannerMultipleTypesAdapter> banner = binding.banner;
            List<GoodsBannerBean> goodsBannerBeanList = list.stream().limit(maxPictureCount).collect(Collectors.toList());
            BannerMultipleTypesAdapter adapter = new BannerMultipleTypesAdapter(fragment.getContext(), list, this::videoFullWindows, isMiddle);
            banner.setAdapter(adapter);

            for (GoodsBannerBean goodsBannerBean : goodsBannerBeanList) {
                if (goodsBannerBean.type != 7 && goodsBannerBean.type != 4) {
                    Glide.with(fragment.getContext())
                            .load(isMiddle ? goodsBannerBean.url600 : goodsBannerBean.url300)
                            .preload();
                }
            }

            for (GoodsBannerBean goodsBannerBean : goodsBannerBeanList) {
                if (goodsBannerBean.type != 7 && goodsBannerBean.type != 4) {
                    Glide.with(fragment.getContext())
                            .load(TextUtils.isEmpty(goodsBannerBean.url1300)?goodsBannerBean.pictureUrl:goodsBannerBean.url1300)
                            .preload();
                }
            }


            banner.removeIndicator();
            if (videoCount > 0) {
                VideoNumIndicator videoNumIndicator = new VideoNumIndicator(fragment.getContext());
                videoNumIndicator.setList(new ArrayList<>(Objects.requireNonNull(viewModel.bannerList.getValue()).stream().limit(maxPictureCount).collect(Collectors.toList())));
                banner.setIndicator(videoNumIndicator);
                videoNumIndicator.setCallBack(new VideoNumIndicatorCallBack() {
                    @Override
                    public void click(int index) {
                        if (index == 0) {
                            banner.setCurrentItem(videoStart + 1);
                        } else {
                            banner.setCurrentItem(pictureStart + 1);
                        }
                    }
                });
                banner.setOnBannerListener((data, position) -> {
                    ArrayList<GoodsBannerBean> newList = new ArrayList<>(viewModel.bannerList.getValue());
                    startToImageActivity(new ArrayList<>(newList.stream().limit(maxPictureCount).filter(it -> it.type != 7).collect(Collectors.toList())), position - pictureStart);
                });
                banner.addOnPageChangeListener(new OnSimplePageChangeListener() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);
                        resetPlayer(adapter, position);
                    }

                    @Override
                    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                        super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                        if (isFirst && position == 0) {
                            resetPlayer(adapter, position);
                        }

                    }
                });
            } else {
                banner.setIndicator(new ImageNumIndicator(fragment.getContext()));
                banner.setOnBannerListener((data, position) -> {
                    if (viewModel.bannerList.getValue() == null) return;
                    startToImageActivity(viewModel.bannerList.getValue(), position);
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

        viewModel.superscriptVO.observe(fragment, it -> {
            if (it != null && !it.isEmpty()) {
                for (MerchantProductBean.SuperscriptVO superscriptVO : it) {
                    if ("4".equals(superscriptVO.displayType)) {
                        binding.ivGoodsGoodFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.ivGoodsGoodFlag).load(superscriptVO.iconUrl).into(binding.ivGoodsGoodFlag);
                    }
                    if ("3".equals(superscriptVO.displayType)) {
                        if (viewModel.productInfoVO.getValue() == null) break;
                        Glide.with(fragment)
                                .load(superscriptVO.iconUrl)
                                .into(new CustomTarget<Drawable>() {
                                    @Override
                                    public void onResourceReady(@NonNull Drawable drawable, @Nullable Transition<? super Drawable> transition) {
                                        int flagWidth = binding.tvGoodsName.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                        int flagHeight = binding.tvGoodsName.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                        drawable.setBounds(0, 0, flagWidth, flagHeight);
                                        SpannableString spannableString = new SpannableString("  " + viewModel.productInfoVO.getValue().chineseName);
                                        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                        spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                                        binding.tvGoodsName.setText(spannableString);
                                    }

                                    @Override
                                    public void onLoadCleared(@Nullable Drawable placeholder) {
                                    }
                                });
                    }
                }
            } else {
                binding.ivGoodsGoodFlag.setVisibility(View.GONE);
            }
        });

        viewModel.productVO.observe(fragment, it -> {

            AmountUtil.formatAmount(binding.tvGoodsPrice, it.hermesPrice != null && it.hermesPrice > 0 ? it.hermesPrice : it.price);

            binding.tvGoodsLinePrice.setVisibility(View.GONE);
            if (it.strikeThroughPrice != null && it.strikeThroughPrice > 0) {
                binding.tvGoodsLinePrice.setVisibility(View.VISIBLE);
                binding.tvGoodsLinePrice.setText(PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(it.strikeThroughPrice), true));
                binding.tvGoodsLinePrice.setPaintFlags(binding.tvGoodsLinePrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }

            if (it.hermesType != null && it.hermesType == 1400) {
                binding.groupNewPrice.setVisibility(View.VISIBLE);
            } else {
                binding.groupNewPrice.setVisibility(View.GONE);
            }

            if (it.deliveryTypes != null && !TextUtils.isEmpty(it.deliveryTypes)) {
                binding.tvGoodsDeliveryType.setVisibility(View.VISIBLE);
                int type;
                try {
//                    type = Integer.parseInt(it.deliveryTypes.split(",")[0]);
                    type = Integer.parseInt(it.deliveryTypes);
                } catch (Exception e) {
                    binding.tvGoodsDeliveryType.setVisibility(View.GONE);
                    return;
                }
                switch (type) {
                    case 1:
                        binding.tvGoodsDeliveryType.setText("极速达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagFastDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f0071dc_r3));
                        break;
                    case 2:
                        binding.tvGoodsDeliveryType.setText("准时达");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagHalfDayDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f54b92a_r3));
                        break;
                    case 3:
                        binding.tvGoodsDeliveryType.setText("全城配");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagCityWideDelivery);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f8e360d_r3));
                        break;
                    case 4:
                        binding.tvGoodsDeliveryType.setText("全球购");
                        TextViewCompat.setTextAppearance(binding.tvGoodsDeliveryType, R.style.ProductItemSalesTagGlobalPurchasing);
                        binding.tvGoodsDeliveryType.setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_line_7f6a00b4_r3));
                        break;
                }
            } else {
                binding.tvGoodsDeliveryType.setVisibility(View.GONE);
            }

        });
        viewModel.mpRestrictVO.observe(fragment, it -> {
            binding.groupGoodsLimit.setVisibility(it == null || it.restrictType == null ? View.GONE : View.VISIBLE);
            if (it != null && it.restrictType != null && it.restrictType != 0) {
                binding.tvGoodsLimit.setText(String.format(Locale.getDefault(), "限购%d件", it.restrictNum));
                mRestricDesc = it.restrictDesc;
            }
        });
        viewModel.couponTag.observe(fragment, it -> {
            binding.flCouponLayout.removeAllViews();
            if (it != null && !it.isEmpty()) {
                binding.groupGoodsCoupon.setVisibility(View.VISIBLE);
                for (RespCouponTag respCouponTag : it) {
                    if (respCouponTag.getCouponTagList() != null && !respCouponTag.getCouponTagList().isEmpty()) {
                        for (int i = 0; i < respCouponTag.getCouponTagList().size(); i++) {
                            if (binding.flCouponLayout.getChildCount() > 0) {
                                if (respCouponTag.getOptionTagList() != null && !respCouponTag.getOptionTagList().isEmpty()) {
                                    break;
                                }
                            }
                            if (binding.flCouponLayout.getChildCount() > 1) break;
                            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                            params.setFlexShrink(0);
                            boolean isCard = respCouponTag.getCouponTagList().get(i).getIsInterestCard() != null && respCouponTag.getCouponTagList().get(i).getIsInterestCard() == 1;
                            View view = fragment.getLayoutInflater().inflate(isCard ? R.layout.coupon_card_view : R.layout.coupon_tag_view, binding.flCouponLayout, false);
                            TextView text = view.findViewById(R.id.coupon_text);
                            text.setText(respCouponTag.getCouponTagList().get(i).getTagDesc());
                            if (binding.flCouponLayout.getChildCount() > 0) {
                                params.setMarginStart(Objects.requireNonNull(fragment.getContext()).getResources().getDimensionPixelSize(R.dimen.dp_6));
                            }
                            view.setLayoutParams(params);
                            binding.flCouponLayout.addView(view);
                        }
                    }
                    if (respCouponTag.getOptionTagList() != null && !respCouponTag.getOptionTagList().isEmpty()) {
                        for (int i = 0; i < respCouponTag.getOptionTagList().size(); i++) {
                            if (binding.flCouponLayout.getChildCount() > 1) break;
                            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
                            params.setFlexShrink(0);
                            View view = fragment.getLayoutInflater().inflate(R.layout.promotions_tag_view, binding.flCouponLayout, false);
                            TextView text = view.findViewById(R.id.promotions_text);
                            text.setText(respCouponTag.getOptionTagList().get(i).getFirstLevelTagDesc());
                            if (binding.flCouponLayout.getChildCount() > 0) {
                                params.setMarginStart(Objects.requireNonNull(fragment.getContext()).getResources().getDimensionPixelSize(R.dimen.dp_6));
                            }
                            view.setLayoutParams(params);
                            binding.flCouponLayout.addView(view);
                        }
                    }
                }
            } else {
                binding.groupGoodsCoupon.setVisibility(View.GONE);
            }
        });

        viewModel.standardTitle.observe(fragment, it -> {
            if (it != null) {
                binding.tvGoodsStandard.setText(it);
            }
        });

        viewModel.standardUI.observe(fragment, it -> {
            if (it == null) return;
            binding.groupStandard.setVisibility(View.VISIBLE);
            binding.tvGoodsStandardSelect.setText(String.format(Locale.getDefault(), "%d款可选", it.main.getList().size()));

            LinearLayoutManager linearLayoutManager= (LinearLayoutManager) binding.recycler.getLayoutManager();
            int firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
            View firstVisibleView = linearLayoutManager.findViewByPosition(firstVisibleItemPosition);
            int topOffset;
            if (firstVisibleView != null) {
                topOffset = firstVisibleView.getTop();
            } else {
                topOffset = 0;
            }

            int width = 0;
            Paint paint = new Paint();
            paint.setTextSize(binding.tvGoodsStandardTips.getTextSize());
            float textWidth = paint.measureText(binding.tvGoodsStandardTips.getText().toString());
            width = (int) ((ScreenUtil.getDisplayWidth() - ScreenUtil.dp2px(22 + 8 + 8 + 5 * 8 + 5 * 2)-textWidth) / 5.8f);


            binding.recycler.getLayoutParams().height = width;

            int finalWidth = width;
            BaseQuickAdapter<Standard, BaseViewHolder> adapter = new BaseQuickAdapter<>(R.layout.layout_standard_image_item, it.main.getList()) {
                @Override
                protected void convert(@NonNull BaseViewHolder baseViewHolder, Standard item) {
                    LayoutStandardImageItemBinding binding = LayoutStandardImageItemBinding.bind(baseViewHolder.itemView);
                    if (item.isCheck()) {
                        binding.getRoot().setBackground(ContextCompat.getDrawable(Objects.requireNonNull(fragment.getContext()), R.drawable.bg_0787f3_round_r4));
                    } else {
                        binding.getRoot().setBackground(null);
                    }

                    binding.ivImage.getLayoutParams().width = finalWidth;
                    binding.ivImage.getLayoutParams().height = finalWidth;


                    Glide.with(binding.ivImage)
                            .load(AppCommonValueUtils.smallWebpImageUrl(item.getImage()))
                            .placeholder(R.drawable.ic_goods_detail_default_svg)
                            .error(R.drawable.ic_goods_detail_default_svg)
                            .transform(new RoundedCorners((int) (4 * binding.ivImage.getResources().getDisplayMetrics().density)))
                            .into(binding.ivImage);
                }
            };
            binding.recycler.setAdapter(adapter);

            binding.recycler.post(() -> linearLayoutManager.scrollToPositionWithOffset(firstVisibleItemPosition, topOffset));

            adapter.setOnItemClickListener((baseQuickAdapter, view, position) -> {
                if (viewModel.standardUI.getValue() == null) return;
                Standard item = ((Standard) baseQuickAdapter.getData().get(position));
                String errorToast = viewModel.standardUI.getValue().showErrorToast(item);
                if (errorToast != null) {
                    ToastUtil.alertCenter(view.getContext(), errorToast);
                }
                if (item.isCheck()) return;
//                if (item.isStockZero()) return;
                if (!item.isEnable()) return;
                viewModel.standardUI.getValue().setCheck(item);
                adapter.notifyDataSetChanged();
                ThreadUtil.getMainHandler().post(() -> viewModel.refresh.setValue(viewModel.standardUI.getValue().getCheckItemMpId()));
                viewModel.standardUI.setValue(viewModel.standardUI.getValue());
                viewModel.standardTitle.setValue(viewModel.standardUI.getValue().getStandardBuild());
            });
        });

        binding.tvGoodsAddress.setText(ShareInfo.getInstance().getAddress(true));
        viewModel.goodsDelivery.observe(fragment, it -> {

            if (it != null && it.getDeliveryday() != null) {
                try {
                    String cutOffTime = it.getCutOffTime();

                    String dateFormat = "yyyy-MM-dd";
                    String timeFormat = "HH:mm";

                    String givenDateTimeStr = changeCutOffTime(cutOffTime, dateFormat);
                    String timeString = changeCutOffTime(cutOffTime, timeFormat);

                    int day = getDay(givenDateTimeStr, dateFormat);
                    if (day < 0) {
                        if (isAfterTime(timeString, timeFormat)) {
                            cutOffTime = "明天" + timeString;
                        } else {
                            cutOffTime = timeString;
                        }
                    } else if (day < 3) {
                        givenDateTimeStr = getDayString(givenDateTimeStr, dateFormat);
                        cutOffTime = givenDateTimeStr + timeString;
                    } else {
                        givenDateTimeStr = getDayString(givenDateTimeStr, dateFormat);
                        cutOffTime = givenDateTimeStr + " " + timeString;
                    }


                    if (it.getDeliveryday() == 0) {
                        binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "%s前下单，预计最快%s前送达(大家电除外)",
                                cutOffTime, it.getDeliveryStartTime()));
                    } else if (it.getDeliveryday() == 1) {
                        binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "%s前下单，预计最快明天%s送达(大家电除外)",
                                cutOffTime, it.getDeliveryStartTime()
                        ));
                    } else if (it.getDeliveryday() == 2) {
                        binding.tvGoodsTimeTips.setText(String.format(Locale.getDefault(), "%s前下单，预计最快后天%s送达(大家电除外)",
                                cutOffTime, it.getDeliveryStartTime()
                        ));
                    } else {
                        binding.tvGoodsTimeTips.setText(
                                String.format(Locale.getDefault(),
                                        "%s前下单，预计最快%s送达(大家电除外)",
                                        cutOffTime, givenDateTimeStr
                                )
                        );
                    }
                } catch (ParseException e) {

                }
            } else {
                binding.tvGoodsTimeTips.setText("");
                binding.tvGoodsTimeTips.setVisibility(View.GONE);
            }
        });
    }

    private void videoFullWindows(String videoUrl) {
        if (viewModel.bannerList.getValue() == null) return;
        ArrayList<String> smallImages = new ArrayList<>(viewModel.bannerList.getValue().stream().limit(maxPictureCount).filter(it -> it.type != 7).map(it -> it.url300).collect(Collectors.toList()));

        ArrayList<String> images = new ArrayList<>(viewModel.bannerList.getValue().stream().limit(maxPictureCount).filter(it -> it.type != 7).map(it -> TextUtils.isEmpty(it.url1300)?it.pictureUrl:it.url1300).collect(Collectors.toList()));
        fragment.start(GoodsFullFragment.newInstance(videoUrl, smallImages,images, 0, 0));
    }

    private void startToImageActivity(ArrayList<GoodsBannerBean> list, int index) {
        ArrayList<String> smallImages =new ArrayList<>(list.stream().map(it -> it.url300).limit(maxPictureCount).collect(Collectors.toList()));
        ArrayList<String> images =new ArrayList<>(list.stream().map(it -> TextUtils.isEmpty(it.url1300)?it.pictureUrl:it.url1300).limit(maxPictureCount).collect(Collectors.toList()));
        fragment.start(GoodsImageFragment.newInstance(smallImages,images, index));
    }


    private boolean isAfter(String cutOffTime, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        LocalDateTime targetTime = LocalDateTime.parse(cutOffTime, formatter);
        LocalDateTime currentTime = LocalDateTime.now();
        return currentTime.isAfter(targetTime);
    }

    private boolean isAfterTime(String cutOffTime, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        LocalTime targetTime = LocalTime.parse(cutOffTime, formatter);
        LocalTime currentTime = LocalTime.now();
        return currentTime.isAfter(targetTime);
    }

    private String changeCutOffTime(String cutOffTime, String format) throws ParseException {
//        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm");
        SimpleDateFormat outputFormat = new SimpleDateFormat(format);

        // 解析日期时间字符串为Date对象
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = dateFormat.parse(cutOffTime);
        // 格式化Date对象为仅包含时间部分的字符串
        return outputFormat.format(date);
    }


    private int getDay(String givenDateTimeStr, String format) throws ParseException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        LocalDate givenDateTime = LocalDate.parse(givenDateTimeStr, formatter);
        LocalDate currentDateTime = LocalDate.now();
        return (int) ChronoUnit.DAYS.between(currentDateTime, givenDateTime);

    }


    private String getDayString(String givenDateTimeStr, String format) throws ParseException {

        int day = getDay(givenDateTimeStr, format);
        switch (day) {
            case 0:
                return "";
            case 1:
                return "明天";
            case 2:
                return "后天";
            default:
                return convertDateFormat(givenDateTimeStr, format);
        }
    }

    public static String convertDateFormat(String originalDateString, String format) {
        // 定义原始日期格式
        SimpleDateFormat originalDateFormat = new SimpleDateFormat(format);

        // 定义目标日期格式
        SimpleDateFormat targetDateFormat = new SimpleDateFormat("MM-dd");

        Date date = null;
        try {
            // 解析原始日期字符串
            date = originalDateFormat.parse(originalDateString);
        } catch (ParseException e) {

        }

        // 格式化日期为目标格式
        return targetDateFormat.format(date);
    }


    private void resetPlayer(BannerMultipleTypesAdapter adapter, int position) {
        RecyclerView.ViewHolder viewHolder = adapter.getVHMap().get(position);
        if (viewHolder instanceof BannerVideoHolder) {
            isFirst = false;

            BannerVideoHolder videoHolder = (BannerVideoHolder) viewHolder;
            videoHolder.player.setmIfCurrentIsFullscreen(false);
            if (NetworkUtils.isWifiConnected()) {
                if (videoHolder.player.isNeedMute) {
                    videoHolder.player.stop();
                } else {
                    videoHolder.player.startPlayLogic();
                }
                binding.banner.stop();
                binding.banner.isAutoLoop(false);
            } else {
                binding.banner.isAutoLoop(true);
                binding.banner.start();
            }
            videoHolder.player.setVideoAllCallBack(new GSYSampleCallBack() {

                @Override
                public void onAutoComplete(String url, Object... objects) {
                    super.onAutoComplete(url, objects);
                    if (NetworkUtils.isWifiConnected()) {
                        if (videoHolder.player.isNeedMute) {
                            videoHolder.player.stop();
                        } else {
                            videoHolder.player.startPlayLogic();
                        }
                        binding.banner.stop();
                        binding.banner.isAutoLoop(false);
                    } else {
                        binding.banner.isAutoLoop(true);
                        binding.banner.start();
                    }
                }

                @Override
                public void onClickBlank(String url, Object... objects) {
                    super.onClickBlank(url, objects);
                    if (objects.length > 1 && objects[1] instanceof GoodsControlVideo) {
                        videoFullWindows(url);
                    }
                }
            });
        }
    }

}
