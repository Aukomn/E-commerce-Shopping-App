package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.AppCommonValueUtils.getNearestEven;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;

import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.home.decoration.base.DecorationQuickAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemwidget.GoodsListItemBean;

/**
 * 商品瀑布流组件
 */
public class TwoColumnAdapter extends DecorationQuickAdapter<GoodsListItemBean, EngineViewHolder> {

    private int itemWidth;
    private boolean isShowConner = true;
    private boolean isShowHer = true;
    private boolean isShowLinePrice = true;
    private boolean isShowWindow = true;
    private String btnColor;
    private int layoutIndex;
    private String layoutName;
    private int tabIndex;
    private String tabTitle;
    private Path mPath;

    public TwoColumnAdapter(int viewType) {
        super(viewType);
        int screenWidth = ScreenUtils.getScreenWidthNew();
        itemWidth = (screenWidth - DisplayUtil.dip2px(App.getInstance(), 24)) / 2;
    }

    public void setItemStyle(boolean isShowConner, boolean isShowHer, boolean isShowLinePrice, String btnColor) {
        this.isShowConner = isShowConner;
        this.isShowHer = isShowHer;
        this.isShowLinePrice = isShowLinePrice;
        this.btnColor = btnColor;
    }

    public void setBuriedPointData(int layoutIndex, String layoutName, int tabIndex, String tabTitle, Path mPath, boolean isShowWindow) {
        this.layoutIndex = layoutIndex;
        this.layoutName = layoutName;
        this.tabIndex = tabIndex;
        this.tabTitle = tabTitle;
        this.mPath = mPath;
        this.isShowWindow = isShowWindow;
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, int position, @Nullable GoodsListItemBean item) {
        TextView tvTitle = holder.getView(R.id.tvTitle);
        TextView tvSecondTitle = holder.getView(R.id.tvSecondTitle);
        ImageView ivPic = holder.getView(R.id.ivPicture);
        ImageView ivIconTL = holder.getView(R.id.ivIconTL);
        ImageView ivIconTR = holder.getView(R.id.ivIconTR);
        ImageView ivIconBL = holder.getView(R.id.ivIconBL);
        ImageView ivSendType = holder.getView(R.id.ivSendType);
        LinearLayout llCoupon1 = holder.getView(R.id.llCoupon1);
        TextView tvCouponHead1 = holder.getView(R.id.tvCouponHead1);
        TextView tvCouponName1 = holder.getView(R.id.tvCouponName1);
        LinearLayout llCoupon2 = holder.getView(R.id.llCoupon2);
        TextView tvCouponHead2 = holder.getView(R.id.tvCouponHead2);
        TextView tvCouponName2 = holder.getView(R.id.tvCouponName2);
        TextView tvPrice = holder.getView(R.id.tvPrice);
        ImageView ivAddBtn = holder.getView(R.id.ivAddBtn);
        Glide.with(getContext()).load(item.getPictureUrl() + getImageUrl() + getNearestEven(itemWidth))
                .centerCrop()
                .placeholder(R.drawable.wem_image_product_placeholder)
                .error(R.drawable.wem_image_product_placeholder).into(ivPic);
        setImage2(ivIconTL, item.getIconTL());//左上角标
        setImage2(ivIconTR, item.getIconTR());//右上角标
        ivIconBL.setVisibility(item.isMoreStyle() ? View.VISIBLE : View.GONE);//左下，多款可选
        setGoodsTitle(tvTitle, item);//名称
        setText(tvSecondTitle, item.getSellingPoints());//描述
        int resId = AppCommonValueUtils.getResID(item.getDeliveryType());
        int deW = 0;
        if (resId != -1) {
            deW = ScreenUtils.dp2px(40);
            ivSendType.setImageResource(resId);
            ivSendType.setVisibility(View.VISIBLE);
        } else {
            ivSendType.setVisibility(View.GONE);
        }
        if (isShowHer && item.getGoodsCoupons() != null) {
            float w1 = 0;
            if (!item.getGoodsCoupons().isEmpty()) {
                GoodsListItemBean.GoodsCouponItemBean coupon = item.getGoodsCoupons().get(0);
                w1 = setCouponView(coupon, llCoupon1, tvCouponHead1, tvCouponName1);
            } else {
                llCoupon1.setVisibility(View.GONE);
            }
            float w2 = 0;
            if (item.getGoodsCoupons().size() > 1) {
                GoodsListItemBean.GoodsCouponItemBean coupon = item.getGoodsCoupons().get(1);
                if (coupon.getType() == 1) {
                    llCoupon2.setVisibility(View.GONE);
                } else {
                    w2 = setCouponView(coupon, llCoupon2, tvCouponHead2, tvCouponName2);
                }
            } else {
                llCoupon2.setVisibility(View.GONE);
            }
            if (deW + w1 + w2 > itemWidth - ScreenUtils.dp2px(16)) {
                llCoupon2.setVisibility(View.GONE);
            }
            if (deW + w1 > itemWidth - ScreenUtils.dp2px(16)) {
                llCoupon1.setVisibility(View.GONE);
            }
        } else {
            llCoupon1.setVisibility(View.GONE);
            llCoupon2.setVisibility(View.GONE);
        }
        createPriceSpan(item,tvPrice);
        /*if (item.getPriceTags() != null && !item.getPriceTags().isEmpty()) {
            setImage(ivPriceTag, item.getPriceTags().get(0));
        } else {
            ivPriceTag.setVisibility(View.GONE);
        }
        String price = PriceUtils.zHuan2(item.getPrice());
        MySpannableString mySpan = new MySpannableString(getContext(), price);
        if (price.contains(".")) {
            mySpan.first(price.substring(price.indexOf("."))).size(16);
        }
        tvPrice.setTypeface(OtfUtil.getBogleBold());
        tvPrice.setText(mySpan);
        if (!TextUtils.isEmpty(item.getGoodsUnit())) {
            setText(tvGoodsUnit, "/" + item.getGoodsUnit());
            setText(tvGoodsUnit2, "/" + item.getGoodsUnit());
        } else {
            setText(tvGoodsUnit, "");
            setText(tvGoodsUnit2, "");
        }
        if (0 < item.getStrikePrice()) {
            setText(tvStickPrice, "￥" + PriceUtils.zHuan2(item.getStrikePrice()));
            setText(tvStickPrice2, "￥" + PriceUtils.zHuan2(item.getStrikePrice()));
        } else {
            setText(tvStickPrice, "");
            setText(tvStickPrice2, "");
        }
        tvStickPrice.setPaintFlags(tvStickPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        tvStickPrice2.setPaintFlags(tvStickPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        if (!TextUtils.isEmpty(price)) {
            float priceW = tvPrice.getPaint().measureText(price);
            if (ivPriceTag.getVisibility() == View.VISIBLE) {
                if (priceW > (float) itemWidth / 2) {
                    tvStickPrice.setVisibility(View.GONE);
                    tvStickPrice2.setVisibility(View.VISIBLE);
                    tvGoodsUnit.setVisibility(View.GONE);
                    tvGoodsUnit2.setVisibility(View.VISIBLE);
                } else {
                    tvStickPrice2.setVisibility(View.GONE);
                    tvGoodsUnit2.setVisibility(View.GONE);
                }
            } else {
                if (priceW > (float) itemWidth / 4 * 3) {
                    tvStickPrice.setVisibility(View.GONE);
                    tvStickPrice2.setVisibility(View.VISIBLE);
                    tvGoodsUnit.setVisibility(View.GONE);
                    tvGoodsUnit2.setVisibility(View.VISIBLE);
                } else {
                    tvStickPrice2.setVisibility(View.GONE);
                    tvGoodsUnit2.setVisibility(View.GONE);
                }
            }
        } else {
            tvStickPrice2.setVisibility(View.GONE);
            tvGoodsUnit2.setVisibility(View.GONE);
        }*/
        if (item.getStockNum() > 0) {
            ivAddBtn.setAlpha(1f);
            holder.setGone(R.id.tvNoStock, true);
            holder.setGone(R.id.noStockView, true);
        } else {
            ivAddBtn.setAlpha(0.4f);
            holder.setGone(R.id.tvNoStock, false);
            holder.setGone(R.id.noStockView, false);
        }
        if (!TextUtils.isEmpty(btnColor)) {
            ivAddBtn.setImageResource(R.drawable.wem_bg_text_good_count);
            ivAddBtn.setColorFilter(Color.parseColor(btnColor), PorterDuff.Mode.SRC_IN);
            holder.setGone(R.id.ivAddCart, false);
        } else {
            ivAddBtn.setImageResource(R.mipmap.wem_add_cart);
            holder.setGone(R.id.ivAddCart, true);
        }
        setText(holder.getView(R.id.tvAddCount), item.getAddNum() > 0 ? String.valueOf(item.getAddNum()) : "");
        //holder.addOnClickListener(R.id.llGoodsItemView, R.id.ivAddBtn);

        //曝光埋点
        if (isShowWindow) {
            // TODO DC HOME
            IOThreadUtil.runIOThread(() -> addPoint(holder.getLayoutPosition(), item));
        }
    }

    private void setGoodsTitle(TextView tvTitle, GoodsListItemBean item) {
        String spaceStr = "";
        if (item.isShowNewCustomer() || item.getNameTags() != null) {
            if (item.isShowNewCustomer()) {
                spaceStr = "  ";
                if (item.getNameTags() != null && !item.getNameTags().isEmpty()) {
                    spaceStr = "   ";
                }
            } else {
                if (item.getNameTags() != null && !item.getNameTags().isEmpty()) {
                    spaceStr = "  ";
                }
            }
            SpannableString sb = new SpannableString(spaceStr + item.getFirstName());
            if (item.isShowNewCustomer()) {
                Drawable drawable = Objects.requireNonNull(ContextCompat.getDrawable(getContext(),
                        R.mipmap.icon_home_new_customer_notice));
                drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
                ImageSpan imageSpan = new ImageSpan(drawable);
                sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                if (item.getNameTags() != null && !item.getNameTags().isEmpty()) {
                    Glide.with(getContext())
                            .asBitmap()
                            .load(item.getNameTags().get(0))
                            .into(new CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                    BitmapDrawable drawable = new BitmapDrawable(getContext().getResources(), resource);
                                    int flagWidth = tvTitle.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                    int flagHeight = tvTitle.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                    drawable.setBounds(0, 0, flagWidth, flagHeight);
                                    ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                    sb.setSpan(imageSpan, 1, 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                    tvTitle.setText(sb);
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {
                                }
                            });
                } else {
                    tvTitle.setText(sb);
                }
            } else {
                if (item.getNameTags() != null && !item.getNameTags().isEmpty()) {
                    Glide.with(getContext())
                            .asBitmap()
                            .load(item.getNameTags().get(0))
                            .into(new CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                    BitmapDrawable drawable = new BitmapDrawable(getContext().getResources(), resource);
                                    int flagWidth = tvTitle.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                    int flagHeight = tvTitle.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                    drawable.setBounds(0, 0, flagWidth, flagHeight);
                                    ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                    sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                    tvTitle.setText(sb);
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {
                                }
                            });
                } else {
                    tvTitle.setText(item.getFirstName());
                }
            }
        } else {
            tvTitle.setText(item.getFirstName());
        }
    }

    private float setCouponView(GoodsListItemBean.GoodsCouponItemBean bean, LinearLayout llCoupon, TextView tvCouponHead, TextView tvCouponName) {
        float w = tvCouponName.getPaint().measureText(bean.getDesc());
        if (bean.getType() == 1) {
            w += ScreenUtils.dp2px(51);
            tvCouponHead.setText("");
            llCoupon.setBackgroundResource(R.drawable.wem_bg_goods_coupon_info);
            tvCouponHead.setBackgroundResource(R.drawable.wem_ic_saving_card);
            tvCouponName.setPadding(0, 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#0a3c66"));
            tvCouponHead.setVisibility(View.VISIBLE);
        } else if (bean.getType() == 2) {
            w += ScreenUtils.dp2px(24);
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
        tvCouponName.setText(bean.getDesc());
        llCoupon.setVisibility(View.VISIBLE);
        return w;
    }

    private void setImage(ImageView iv, String str) {
        Glide.with(iv).clear(iv);
        if (TextUtils.isEmpty(str)) {
            iv.setVisibility(View.GONE);
        } else {
            Glide.with(iv).load(str).into(iv);
            iv.setVisibility(View.VISIBLE);
        }
    }
    private void setImage2(ImageView iv, String str) {
        if (TextUtils.isEmpty(str)) {
            iv.setVisibility(View.GONE);
        } else {
            Glide.with(iv).load(str).diskCacheStrategy(DiskCacheStrategy.ALL).centerInside().into(iv);
            iv.setVisibility(View.VISIBLE);
        }
        if (TextUtils.isEmpty(str)) {
            iv.setVisibility(View.GONE);
        } else {
            iv.setVisibility(View.VISIBLE);
            Glide.with(getContext()).load(str).diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder)
                    .addListener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            int width = resource.getIntrinsicWidth();
                            int height = resource.getIntrinsicHeight();
                            //Log.e(TAG, "onResourceReady: "+width+"---"+height );
                            if (width < 280){
                                width = 280;
                            }
                            if (height < 280){
                                height = 280;
                            }
                            ViewGroup.LayoutParams lp = iv.getLayoutParams();
                            lp.width = width/2;
                            lp.height = height/2;
                            iv.setLayoutParams(lp);
                            return false;
                        }
                    }).into(iv);
        }
    }

    private void setText(TextView tv, String str) {
        if (TextUtils.isEmpty(str)) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setText(str);
            tv.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 添加埋点--曝光--推荐商品
     */
    private void addPoint(int index, GoodsListItemBean bean) {
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_recommend_goods);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_recommend_goods);
        paramExt.setComponent_title(layoutName);
        if (tabIndex != -1) {//分栏下的推荐商品组件
            paramExt.setTab_1_index(tabIndex + 1);
            paramExt.setComponent_index(layoutIndex + 2);
        } else {
            paramExt.setComponent_index(layoutIndex + 1);
        }
        if (!TextUtils.isEmpty(tabTitle)) {
            paramExt.setTab_1(tabTitle);
        }
        paramExt.setUpc(bean.getId() + "");
        paramExt.setUpc_name(bean.getFirstName());
        paramExt.setUpc_index((index + 1) + "");
        int upcType = 1;//上架
        if (bean.getStockNum() == 0) {
            upcType = 3;//售罄
        } else if (bean.getStockNum() < 0) {
            upcType = 4;//超配
        }
        paramExt.setUpc_type(upcType);
        paramExt.setUpc_biztype(bean.getDeliveryType() + "");
        paramExt.setSpu_id(bean.getSpuId());
        paramExt.setSpu_name(bean.getSpuName());
        paramExt.setOriginal_price(bean.getStrikePrice());
        paramExt.setCurrent_price(bean.getPrice());
        if (bean.getRecommendService() != null) {
            RecommendService rs = new RecommendService();
            rs.setRequest_id(bean.getRecommendService().getRequestId());
            rs.setTrace_id(bean.getRecommendService().getTraceId());
            rs.setAlg_id(bean.getRecommendService().getAlgId());
            paramExt.setRecommend_service(rs);
        }

        // TODO DC HOME
//        BuriedPointUtil.getInstance().addPoint("expose_sku_component", "view_sku_card",
//                paramExt, mPath);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewAttachedToWindow(holder);
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_goods_list_item, viewGroup);
    }

    private void createPriceSpan(GoodsListItemBean item,TextView tvPrice){
        String icon = "";
        if (item.getPriceTags() != null && item.getPriceTags().size() > 0) {
            icon = item.getPriceTags().get(0);
        }
        String price = PriceUtils.zHuan2(item.getPrice());
        String unit = "";
        if (!TextUtils.isEmpty(item.getGoodsUnit())) {
            unit = "/" +item.getGoodsUnit();
        }
        String stickPrice = "";
        if (0 < item.getStrikePrice()) {
            stickPrice = PriceUtils.zHuan2(item.getStrikePrice());
        }
        SpannableStringBuilder builder = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(icon)){
            String finalUnit = unit;
            String finalStickPrice = stickPrice;
            Glide.with(getContext())
                    .asBitmap()
                    .load(icon)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                            BitmapDrawable drawable = new BitmapDrawable(getContext().getResources(), resource);
                            int h = drawable.getIntrinsicHeight();
                            int w = drawable.getIntrinsicWidth() * ( ScreenUtils.dp2px(18) / h);
                            drawable.setBounds(0, 0, w, ScreenUtils.dp2px(18));
                            ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                            SpannableString imageSpannable = new SpannableString(" ");
                            imageSpannable.setSpan(imageSpan, 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(imageSpannable);
                            createPriceTxtSpan(builder,price, finalUnit, finalStickPrice);
                            tvPrice.setText(builder);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }else {
            createPriceTxtSpan(builder,price, unit, stickPrice);
            tvPrice.setText(builder);
        }
    }
    private void createPriceTxtSpan(SpannableStringBuilder builder, String price, String unit, String stickPrice) {
        if (!TextUtils.isEmpty(price)) {
            MySpannableString mySpan = new MySpannableString(getContext(), "￥" + price);
            mySpan.size(24).bold().textColor(R.color.color_ff1621);
            mySpan.first("￥").size(16);
            if (price.contains(".")) {
                mySpan.first(price.substring(price.indexOf("."))).size(16);
            }
            mySpan.fontLocal(OtfUtil.getBogleBold());
            builder.append(mySpan);
        }
        if (!TextUtils.isEmpty(unit)) {
            MySpannableString mySpan = new MySpannableString(getContext(), " " + unit);
            mySpan.size(14).textColor(R.color.color_c9cdcf);
            builder.append(mySpan);
        }
        if (!TextUtils.isEmpty(stickPrice)) {
            MySpannableString mySpan = new MySpannableString(getContext(), " " + stickPrice);
            mySpan.size(12).textColor(R.color.color_999999).strikethrough();
            builder.append(mySpan);
        }
    }

}
