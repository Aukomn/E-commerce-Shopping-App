package cn.walmart.app.wemcategory.adapter;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.blankj.utilcode.util.CollectionUtils;
import com.blankj.utilcode.util.SizeUtils;
import com.blankj.utilcode.util.SpanUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.MoneyTextUtils;
import cn.walmart.app.wemutil.PriceTextUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import cn.walmart.app.wemwidget.view.textview.FixedImageTextHelper;


public class CategoryProductAdapter extends BaseMultiItemQuickAdapter<CategoryProductEntity, BaseViewHolder> {
    //  item.hermesType 1400 新人价，1500 秒杀价
    private static final Map<Integer, Integer> mPriceTagMap = new HashMap<>();
    private final Typeface mPriceTypeface;

    @ColorInt
    private static final int TEXT_GRAY = Color.parseColor("#AFB4B6");
    @ColorInt
    private static final int TEXT_RED = Color.parseColor("#ED220B");
    private int type = 0;
    private int itemWidth = 0;
    private String format;

    static {
        mPriceTagMap.put(1400, R.drawable.ic_new_price);
        mPriceTagMap.put(1500, R.drawable.ic_instant_price);
    }

    public CategoryProductAdapter(List<CategoryProductEntity> data, int type) {
        super(data);
        addItemType(0, R.layout.item_category_product2);
        if (type == 1) {// 分类页面
            addItemType(1, R.layout.item_category_product);
        } else {// 搜索/凑单页面
            addItemType(1, R.layout.item_category_product_big);// big 指的是图片大一点
        }
        this.type = type;
        int screenWidth = ScreenUtils.getScreenWidthNew();
        itemWidth = (screenWidth - ScreenUtils.dp2px(type == 1 ? 198 : 126));
        mPriceTypeface = Typeface.createFromAsset(App.getInstance().getAssets(), "fonts/Bogle-Bold_576244641.otf");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            format = "AVIF";
        } else {
            format = "webp";
        }
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CategoryProductEntity item) {
        final int type = item.getItemType();

        if (type > 0) {
            setProductImage(holder, item);

            setProductName(holder.getView(R.id.tv_title), item.mpName, item.scripts);

            setSubTitle(holder, item);

            // 配送和活动
            //setDeliveryAndCoupon(holder, item);
            setDeliveryAndCouponLayout(holder, item);

            // 价格相关 View
            setPriceViews(holder, item);

            // 加购物车
            setAddCart(holder, item);
        } else if (type == 0) {
            holder.setText(R.id.tv_title, item.categoryName);
        }
    }

    private void setSubTitle(BaseViewHolder holder, CategoryProductEntity item) {
        View deliverySalesLayout = holder.getView(R.id.llTags);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) deliverySalesLayout.getLayoutParams();
//        TextView tv_title = holder.getView(R.id.tv_title);//根据产品要求，bug 3368 要求无论是否有副标题，主标题最多显示2行。
        if (!TextUtils.isEmpty(item.subtitle)) {
            holder.setGone(R.id.tv_dec, true);
            holder.setText(R.id.tv_dec, item.subtitle);
            layoutParams.topMargin = mContext.getResources().getDimensionPixelSize(R.dimen.dp_4);
//            tv_title.setMaxLines(1);
        } else {
//            tv_title.setMaxLines(2);
            holder.setGone(R.id.tv_dec, false);
            layoutParams.topMargin = mContext.getResources().getDimensionPixelSize(R.dimen.dp_16);
        }
    }

    private ArrayList<GoodsListItemBean.GoodsCouponItemBean> fixCouponData(CategoryProductEntity data) {
        ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = new ArrayList<>();
        int count = 2;//最多显示2张券
        if (data.couponTagList != null) {
            if (data.optionTagList != null && data.optionTagList.size() > 0) {
                count--;
            }
            for (CategoryProductsPriceEntity.CouponTag coupon : data.couponTagList) {
                if (count > 0) {
                    GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                    if (coupon.isInterestCard == 1) {
                        option.setType(1);
                    } else {
                        option.setType(2);
                    }
                    option.setId(coupon.id);
                    option.setDesc(coupon.tagDesc);
                    option.setName(coupon.tagName);
                    option.setFirstLevelTagDesc(coupon.firstLevelTagDesc);
                    couponList.add(option);
                    count--;
                } else {
                    break;
                }
            }
        }
        if (data.optionTagList != null) {
            count = 2 - couponList.size();
            for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                if (count > 0) {
                    GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                    option.setType(3);
                    option.setId(optionTag.id);
                    option.setDesc(optionTag.tagDesc);
                    option.setName(optionTag.tagName);
                    option.setFirstLevelTagDesc(optionTag.firstLevelTagDesc);
                    couponList.add(option);
                    count++;
                } else {
                    break;
                }
            }
        }
        return couponList;
    }

    private void setDeliveryAndCouponLayout(BaseViewHolder holder, CategoryProductEntity item) {

        int deW = 0;
        ImageView ivSendType = holder.getView(R.id.ivSendType);
        if (item.deliveryTags != null && item.deliveryTags.size() > 0) {
            AppCommonValueUtils.setDeliveryLabel(ivSendType, item.deliveryTags.get(0));
            deW = ScreenUtils.dp2px(42);
            ivSendType.setVisibility(View.VISIBLE);
        } else {
            ivSendType.setVisibility(View.GONE);
        }
        ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = fixCouponData(item);
        float w1 = 0;
        if (couponList.size() > 0) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(0);
            w1 = setCouponView(coupon, holder.getView(R.id.llCoupon1), holder.getView(R.id.tvCouponHead1), holder.getView(R.id.tvCouponName1));
        } else {
            holder.setGone(R.id.llCoupon1, false);
        }
        float w2 = 0;
        if (couponList.size() > 1) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(1);
            w2 = setCouponView(coupon, holder.getView(R.id.llCoupon2), holder.getView(R.id.tvCouponHead2), holder.getView(R.id.tvCouponName2));
        } else {
            holder.setGone(R.id.llCoupon2, false);
        }
        /*float w3 = 0;
        if (couponList.size() > 2) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(2);
            w3 = setCouponView(coupon, holder.getView(R.id.llCoupon3), holder.getView(R.id.tvCouponHead3), holder.getView(R.id.tvCouponName3));
        }*/

        /*if (deW + w1 + w2 + w3 > itemWidth) {
            holder.getView(R.id.llCoupon3).setVisibility(View.GONE);
        }*/
        if (deW + w1 + w2 > itemWidth) {
            holder.getView(R.id.llCoupon2).setVisibility(View.GONE);
        }
        if (deW + w1 > itemWidth) {
            holder.getView(R.id.llCoupon1).setVisibility(View.GONE);
        }

    }

    private float setCouponView(GoodsListItemBean.GoodsCouponItemBean bean, LinearLayout llCoupon, TextView tvCouponHead, TextView tvCouponName) {
        float w = tvCouponName.getPaint().measureText(StringUtil.isEmpty(bean.getFirstLevelTagDesc())? bean.getDesc():bean.getFirstLevelTagDesc());
        if (bean.getType() == 1) {
            w += ScreenUtils.dp2px(51);
            tvCouponHead.setText("");
            llCoupon.setBackgroundResource(R.drawable.wem_bg_goods_coupon_info);
            tvCouponHead.setBackgroundResource(R.drawable.wem_ic_saving_card);
            tvCouponName.setPadding(0, 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#0a3c66"));
            tvCouponHead.setVisibility(View.VISIBLE);
        } else if (bean.getType() == 2) {
            w += ScreenUtils.dp2px(23);
            llCoupon.setBackgroundResource(R.drawable.bg_goods_discout_info);
            tvCouponHead.setBackgroundResource(R.drawable.wem_bg_coupon_pre_tag);
            tvCouponName.setPadding(ScreenUtils.dp2px(2), 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#ed220b"));
            tvCouponHead.setText("券");
            tvCouponHead.setVisibility(View.VISIBLE);
        } else {
            w += ScreenUtils.dp2px(8);
            llCoupon.setBackgroundResource(R.drawable.bg_goods_discout_info);
            tvCouponName.setPadding(ScreenUtils.dp2px(2), 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#ed220b"));
            tvCouponHead.setVisibility(View.GONE);
        }
        Log.e("firstLevelTagDesc", "firstLevelTagDesc=" + bean.getFirstLevelTagDesc() + " desc=" + bean.getDesc());
        if (StringUtil.isEmpty(bean.getFirstLevelTagDesc())) {
            tvCouponName.setText(bean.getDesc());
        } else {
            tvCouponName.setText(bean.getFirstLevelTagDesc());
        }
        llCoupon.setVisibility(View.VISIBLE);
        return w;
    }

    private void setDeliveryAndCoupon(BaseViewHolder holder, CategoryProductEntity item) {
        setDeliveryLabel(holder.getView(R.id.iv_label_delivery), item.deliveryTags);

        // 优惠券和省钱卡
        if (CollectionUtils.isNotEmpty(item.couponTagList)) {
            CategoryProductsPriceEntity.CouponTag couponTag = item.couponTagList.get(0);

            if (couponTag.isInterestCard == 1 && !TextUtils.isEmpty(couponTag.tagDesc)) {
                // 省钱卡
                holder.setGone(R.id.saving_card_layout, true);
                holder.setGone(R.id.coupon_layout, false);
                holder.setGone(R.id.spend_save_tv, false);
                holder.setText(R.id.saving_card_tv, couponTag.tagDesc);
                //return;

            } else if (couponTag.isInterestCard == 0 && !TextUtils.isEmpty(couponTag.tagDesc)) {
                // 优惠券
                holder.setGone(R.id.saving_card_layout, false);
                holder.setGone(R.id.coupon_layout, true);
                holder.setGone(R.id.spend_save_tv, false);

                holder.setText(R.id.coupon_tv, couponTag.tagDesc);
                //return;
            }

        } else {
            holder.setGone(R.id.saving_card_layout, false);
            holder.setGone(R.id.coupon_layout, false);
        }


        // 满减
        if (CollectionUtils.isNotEmpty(item.optionTagList)) {
            CategoryProductsPriceEntity.OptionTag optionTag = item.optionTagList.get(0);
            holder.setText(R.id.spend_save_tv, optionTag.tagDesc);
            holder.setGone(R.id.spend_save_tv, true);

        } else {
            holder.setGone(R.id.spend_save_tv, false);
        }


        LinearLayout saving_card_layout = holder.getView(R.id.saving_card_layout);
//        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams)saving_card_layout.getLayoutParams();
//        layoutParams.width = 0;
//        saving_card_layout.setLayoutParams(layoutParams);
        LinearLayout coupon_layout = holder.getView(R.id.coupon_layout);
        if (saving_card_layout.getVisibility() == View.VISIBLE) {
            if (((TextView) holder.getView(R.id.saving_card_tv)).getText().length() == 4) {
                holder.setGone(R.id.spend_save_tv, CollectionUtils.isNotEmpty(item.optionTagList) && !TextUtils.isEmpty(item.optionTagList.get(0).tagDesc) && item.optionTagList.get(0).tagDesc.length() == 4);
            } else {
                holder.setGone(R.id.spend_save_tv, false);

            }
        } else if (coupon_layout.getVisibility() == View.VISIBLE) {
            if (((TextView) holder.getView(R.id.saving_card_tv)).getText().length() == 4) {
                holder.setGone(R.id.spend_save_tv, CollectionUtils.isNotEmpty(item.optionTagList) && !TextUtils.isEmpty(item.optionTagList.get(0).tagDesc) && item.optionTagList.get(0).tagDesc.length() == 4);
            } else {
                holder.setGone(R.id.spend_save_tv, false);

            }
        } else {
            holder.setGone(R.id.spend_save_tv, item.optionTagList != null && !TextUtils.isEmpty(item.optionTagList.get(0).tagDesc) && item.optionTagList.get(0).tagDesc.length() < 10);

        }
    }

    /**
     * 配送方式  eg：极速达、准时达、全城送...
     */
    private boolean setDeliveryLabel(TextView textView, List<String> deliveryTags) {
        if (CollectionUtils.isEmpty(deliveryTags)) {
            textView.setVisibility(View.GONE);
            return false;
        }

        textView.setVisibility(View.VISIBLE);

        switch (deliveryTags.get(0)) {
            case "极速达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagFastDelivery);
                textView.setText(R.string.fast_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f0071dc_r3));
                break;
            case "准时达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagHalfDayDelivery);
                textView.setText(R.string.half_day_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f54b92a_r3));
                break;
            case "全城配":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagCityWideDelivery);
                textView.setText(R.string.city_wide_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f8e360d_r3));
                break;
            case "沃选购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagWalCertificated);
                textView.setText(R.string.wal_certificated);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7ff16e0d_r3));
                break;
            case "全球购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagGlobalPurchasing);
                textView.setText(R.string.global_purchasing);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f6a00b4_r3));
                break;
        }
        return true;
    }

    private void setProductImage(BaseViewHolder holder, CategoryProductEntity item) {
        ImageView imageView = holder.getView(R.id.iv_picture);
        Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
        if (item.stockNum != null && item.stockNum > 0) {
            holder.setGone(R.id.shortage_flag_iv, false);
            holder.setGone(R.id.shortage_cover_iv, false);

//            transformation = new RoundedCorners(SizeUtils.dp2px(4));

        } else {
            holder.setGone(R.id.shortage_flag_iv, true);
            holder.setGone(R.id.shortage_cover_iv, true);

//            transformation = new MultiTransformation<>(
//                    new OverlayTransformation(Color.WHITE, 0.6f),
//                    new RoundedCorners(SizeUtils.dp2px(4))
//            );
        }

        int width = imageView.getWidth() > 0 ? imageView.getWidth() : type == 1 ? ScreenUtils.dp2px(80) : ScreenUtils.dp2px(96);
        Glide.with(mContext).load(StringUtil.isEmpty(item.url300) ? AppCommonValueUtils.smallWebpImageUrl(item.picUrl) : item.url300)
                .apply(new RequestOptions()
                        .transform(transformation)
                        .error(R.drawable.wem_image_product_placeholder)
                        .placeholder(R.drawable.wem_image_product_placeholder))
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        if (resourceReadyListener != null && (getItemCount() - holder.getLayoutPosition() == 3)) {
                            resourceReadyListener.onResourceReady(holder.getLayoutPosition());
                        }
                        return false;
                    }
                })
                .into(imageView);

        List<CategoryProductEntity.ScriptsDTO> scripts = item.scripts;
        if (CollectionUtils.isEmpty(scripts)) {
            holder.setGone(R.id.iv_tag_right, false);
            holder.setGone(R.id.iv_tag_left, false);

        } else {
            setProductImageTag(holder, scripts, R.id.iv_tag_left, 1);
            setProductImageTag(holder, scripts, R.id.iv_tag_right, 2);
        }

        holder.setGone(R.id.iv_multi_choice, item.spuFlag);
    }

    private void setProductImageTag(BaseViewHolder holder,
                                    List<CategoryProductEntity.ScriptsDTO> scripts,
                                    @IdRes int imageViewId, int tagType) {
        CategoryProductEntity.ScriptsDTO leftTag = findTag(scripts, tagType);
        ImageView imageView = holder.getView(imageViewId);
        if (leftTag != null && leftTag.scriptIconUrl != null) {
            imageView.setVisibility(View.VISIBLE);
            int width = imageView.getWidth() > 0 ? imageView.getWidth() : ScreenUtils.dp2px(36);
            Glide.with(mContext).load(AppCommonValueUtils.smallWebpImageUrl(leftTag.scriptIconUrl)).centerInside().into(imageView);
        } else {
            imageView.setVisibility(View.GONE);
        }
    }

    /**
     * 商品标签及商品名称
     */
    private void setProductName(TextView textView, String
            name, List<CategoryProductEntity.ScriptsDTO> scriptsDTOList) {
        CategoryProductEntity.ScriptsDTO tag = findTag(scriptsDTOList, 3);
        if (tag == null || TextUtils.isEmpty(tag.scriptIconUrl)) {
            textView.setText(name);
        } else {
            new FixedImageTextHelper(textView, ScreenUtils.dp2px(30)).insertNetworkImage(tag.scriptIconUrl, name);
        }
    }

    @Nullable
    private CategoryProductEntity.ScriptsDTO findTag
            (List<CategoryProductEntity.ScriptsDTO> scriptsDTOList, int type) {
        if (CollectionUtils.isEmpty(scriptsDTOList)) {
            return null;
        }

        for (CategoryProductEntity.ScriptsDTO scriptsDTO : scriptsDTOList) {
            if (scriptsDTO.displayType == type && !TextUtils.isEmpty(scriptsDTO.scriptName)) {
                return scriptsDTO;
            }
        }

        return null;
    }

    private void setPriceViews(BaseViewHolder holder, CategoryProductEntity item) {
        // 价格标签
        setPriceLabel(holder.getView(R.id.iv_label_price), item);

        // 售价和售卖单元
        TextView tvPrice = holder.getView(R.id.tv_price);
        setPrice(tvPrice, item);
    }

    /**
     * 价格标签，秒杀价/新人价格，真香低价
     */
    private void setPriceLabel(ImageView imageView, CategoryProductEntity item) {
        if (item.hermesType != null && mPriceTagMap.containsKey(item.hermesType)) {
            final Integer imageRes = mPriceTagMap.get(item.hermesType);
            if (imageRes != null) {
                imageView.setVisibility(View.VISIBLE);
                imageView.setImageResource(imageRes);
                return;
            }
        }
        CategoryProductEntity.ScriptsDTO tag = findTag(item.scripts, 4);
        if (tag != null && tag.scriptIconUrl != null) {
            Glide.with(mContext).load(tag.scriptIconUrl).apply(RequestOptions.fitCenterTransform()).into(imageView);
            imageView.setVisibility(View.VISIBLE);
            return;
        }
        imageView.setVisibility(View.GONE);
    }

    /**
     * 价格
     */
    private void setPrice(TextView textView, CategoryProductEntity item) {
        Double firstPriceDouble = item.hermesPrice != null && item.hermesPrice > 0
                ? item.hermesPrice
                : item.salePriceWithTax;

        if (firstPriceDouble == null) {
            textView.setVisibility(View.INVISIBLE);
            return;
        } else {
            textView.setVisibility(View.VISIBLE);
        }

        SpanUtils spanUtils = SpanUtils.with(textView);

        spanUtils.append(mContext.getString(R.string.price_unit))
                .setFontSize(ScreenUtils.dp2px(12))
                .setTypeface(mPriceTypeface)
                .setForegroundColor(TEXT_RED)
                .setBold();

        String firstPrice = String.valueOf(firstPriceDouble);
        String[] prices = firstPrice.split("\\.");
        spanUtils.append(prices[0])
                .setFontSize(ScreenUtils.dp2px(20))
                .setTypeface(mPriceTypeface)
                .setForegroundColor(TEXT_RED)
                .setBold();

        if (prices.length == 2) {
            if (!"0".equals(prices[1]) && !"00".equals(prices[1])) {
                spanUtils.append(".")
                        .setFontSize(ScreenUtils.dp2px(12))
                        .setTypeface(mPriceTypeface)
                        .setForegroundColor(TEXT_RED)
                        .setBold()
                        .append(prices[1])
                        .setFontSize(ScreenUtils.dp2px(12))
                        .setTypeface(mPriceTypeface)
                        .setForegroundColor(TEXT_RED)
                        .setBold();
            }
        }

        if (item.unit != null) {
            spanUtils.appendSpace(ScreenUtils.dp2px(2))
                    .append("/")
                    .setFontSize(ScreenUtils.dp2px(12))
                    .setForegroundColor(TEXT_GRAY)
                    .appendSpace(ScreenUtils.dp2px(2))
                    .append(item.unit)
                    .setFontSize(ScreenUtils.dp2px(10))
                    .setForegroundColor(TEXT_GRAY);
        }
        if (item.strikeThroughPrice != null) {
            spanUtils.appendSpace(ScreenUtils.dp2px(2))
                    .append(mContext.getString(R.string.price_unit))
                    .setFontSize(ScreenUtils.dp2px(12))
                    .setForegroundColor(TEXT_GRAY)
                    .setStrikethrough()
                    .append(PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(item.strikeThroughPrice), true))
                    .setFontSize(ScreenUtils.dp2px(12))
                    .setForegroundColor(TEXT_GRAY)
                    .setStrikethrough();
        }

        spanUtils.create();
    }

    private void setAddCart(BaseViewHolder holder, CategoryProductEntity item) {
        TextView quantityInCart = holder.getView(R.id.tv_count);
        if (item.quantityInCart != null && item.quantityInCart > 0) {
            quantityInCart.setText(String.valueOf(item.quantityInCart));
            quantityInCart.setVisibility(View.VISIBLE);
            if (item.showAddAnimation) {
                playScaleAnimation(quantityInCart, item);
            }

        } else {
            quantityInCart.setText("");
            quantityInCart.setVisibility(View.GONE);
        }

        if (item.stockNum != null && item.stockNum > 0) {
            holder.setEnabled(R.id.add_cart_layout, true);
            holder.setImageResource(R.id.btn_add, R.drawable.icon_add_cart);

            holder.getView(R.id.add_cart_layout).setOnClickListener(view -> {
                if (shoppingListener != null) {
                    shoppingListener.onClick(item, holder.getLayoutPosition());
                }
            });
        } else {
            holder.setEnabled(R.id.add_cart_layout, false);
            holder.setImageResource(R.id.btn_add, R.drawable.icon_add_cart_disabled);
        }
    }

    private static void playScaleAnimation(View view, CategoryProductEntity item) {
        // 缩放从 0 到 1.3
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0f, 1.3f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0f, 1.3f);
        scaleUpX.setDuration(200);
        scaleUpX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleUpY.setDuration(200);
        scaleUpY.setInterpolator(new AccelerateDecelerateInterpolator());

        // 缩放从 1.3 到 1
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1.3f, 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1.3f, 1f);
        scaleDownX.setDuration(200);
        scaleDownX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleDownY.setDuration(200);
        scaleDownY.setInterpolator(new AccelerateDecelerateInterpolator());

        // 将动画组合起来
        AnimatorSet animatorSet = new AnimatorSet();
        // 同时执行放大动画
        animatorSet.play(scaleUpX).with(scaleUpY);
        // 缩小动画在放大后执行
        animatorSet.play(scaleDownX).with(scaleDownY).after(scaleUpX);
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                item.showAddAnimation = false;
            }
        });
        animatorSet.start();
    }

    private OnAddShoppingListener shoppingListener;

    public interface OnAddShoppingListener {
        void onClick(CategoryProductEntity item, int position);
    }

    public void setOnAddShoppingListener(OnAddShoppingListener listener) {
        this.shoppingListener = listener;
    }

    private OnResourceReadyListener resourceReadyListener;

    public interface OnResourceReadyListener {
        void onResourceReady(int position);
    }

    public void setOnResourceReadyListener(OnResourceReadyListener listener) {
        this.resourceReadyListener = listener;
    }
}
