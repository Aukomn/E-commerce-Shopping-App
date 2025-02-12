package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.AppCommonValueUtils.setTextPriceNoUnit;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.GoodsListItemBean;

/**
 * 新人尝鲜价的子adapter--商品列表
 */
public class CustomerNewTryBuyGoodsAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
    public CustomerNewTryBuyGoodsAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
        super(R.layout.home_new_customer_adapter_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, GoodModuleDataBean.ListObj item) {
        CardView itemView = holder.getView(R.id.cv_new_customer_card);
        if (item.getItemRadius() > 0) {
            itemView.setRadius(ScreenUtils.dp2px(item.getItemRadius()));
        }
        ImageView imageView = holder.getView(R.id.ivPicture);
        int width = DisplayUtil.dip2px(mContext, 104);
        String goodsUrl = "";
        if (!TextUtils.isEmpty(item.getUrl300())){
            goodsUrl = item.getUrl300();
        }else if (!TextUtils.isEmpty(item.getUrl600())){
            goodsUrl = item.getUrl600();
        }else if (!TextUtils.isEmpty(item.getUrl1300())){
            goodsUrl = item.getUrl1300();
        }else {
            goodsUrl = item.getPicUrl();
        }

        if (item.getPicRadius() > 0) {
            RequestOptions options = new RequestOptions().transform(new RoundedCorners(item.getPicRadius()));
            Glide.with(mContext).applyDefaultRequestOptions(options).load(AppCommonValueUtils.smallImageUrl(goodsUrl)).placeholder(R.drawable.wem_image_product_placeholder).into(imageView);
        } else {
            Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(goodsUrl)).placeholder(R.drawable.wem_image_product_placeholder).into(imageView);
        }
        ImageView ivAddCart = holder.getView(R.id.ivAddBack);
        if (!TextUtils.isEmpty(item.getAddButtonColor())) {
            ivAddCart.setColorFilter(Color.parseColor(item.getAddButtonColor()), PorterDuff.Mode.SRC_IN);
        }
        TextView tv_goods_count = holder.getView(R.id.tv_goods_count);
        if (item.getQuantityInCart() > 0) {
            int count = item.getQuantityInCart();
            if (count > 99) {
                tv_goods_count.setText("99+");
                tv_goods_count.setVisibility(View.VISIBLE);
            } else if (count > 0) {
                tv_goods_count.setText(String.valueOf(count));
                tv_goods_count.setVisibility(View.VISIBLE);
            } else {
                tv_goods_count.setVisibility(View.GONE);
            }
        } else {
            tv_goods_count.setVisibility(View.GONE);
        }
        if (TextUtils.isEmpty(item.getStockNum()) || Double.parseDouble(item.getStockNum()) <= 0) {
            holder.getView(R.id.rlAdd).setEnabled(false);
            holder.getView(R.id.rlAdd).setAlpha(0.4f);
            holder.getView(R.id.noStockView).setVisibility(View.VISIBLE);
            holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.VISIBLE);
        } else {
            holder.getView(R.id.rlAdd).setEnabled(true);
            holder.getView(R.id.rlAdd).setAlpha(1f);
            holder.getView(R.id.noStockView).setVisibility(View.GONE);
            holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.GONE);
        }


        String mpName = "";
        if (!TextUtils.isEmpty(item.getMpName())) {
            mpName = item.getMpName();
        }
        //角标
        String nameHeadTag = "";
        ImageView ivLeftTop = holder.getView(R.id.ivIconTL);
        ImageView ivRightTop = holder.getView(R.id.ivIconTR);
        ImageView priceTag = holder.getView(R.id.iv_icon_price);
        List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
        if (scriptBeans != null && !scriptBeans.isEmpty()) {
            for (GoodModuleDataBean.ListObj.ScriptBean beans : scriptBeans) {
                switch (beans.getDisplayType()) {
                    case 1://左上
                        setImageUri(ivLeftTop, beans.getScriptIconUrl(),item.isShowCorner());
                        break;
                    case 2://右上
                        setImageUri(ivRightTop, beans.getScriptIconUrl(),item.isShowCorner());
                        break;
                    case 4://价格前,此组件不显示
                        //setImageUri(priceTag, beans.getScriptIconUrl(),true);
                        break;
                    case 3://名称前
                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                            nameHeadTag = beans.getScriptIconUrl();
                        }
                        break;
                }
            }
        } else {
            ivLeftTop.setVisibility(View.GONE);
            ivRightTop.setVisibility(View.GONE);
            priceTag.setVisibility(View.GONE);
        }
        TextView tvName = holder.getView(R.id.tvGoodsName);
        if ("1400".equals(item.getHermesType())) {//是否有新人价标签
            String spaceStr = "";
            if (TextUtils.isEmpty(nameHeadTag)) {
                spaceStr = "  ";
            } else {
                spaceStr = "   ";
            }
            SpannableString sb = new SpannableString(spaceStr + mpName);
            Drawable drawable = Objects.requireNonNull(ContextCompat.getDrawable(mContext,
                    R.mipmap.icon_home_new_customer_notice));
            drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
            //imageSpan使用drawable
            ImageSpan imageSpan = new ImageSpan(drawable);
            sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            if (!TextUtils.isEmpty(nameHeadTag)) {
                Glide.with(mContext)
                        .asBitmap()
                        .load(nameHeadTag)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_26);
                                int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_14);
                                drawable.setBounds(0, 0, flagWidth, flagHeight);
                                //imageSpan使用drawable
                                ImageSpan imageSpan2 = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                sb.setSpan(imageSpan2, 1, 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                tvName.setText(sb);
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                            }
                        });
            } else {
                tvName.setText(sb);
            }
        } else {
            if (TextUtils.isEmpty(nameHeadTag)) {
                tvName.setText(mpName);
            } else {
                // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                Glide.with(mContext)
                        .asBitmap()
                        .load(nameHeadTag)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                //drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
                                int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_26);
                                int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_14);
                                drawable.setBounds(0, 0, flagWidth, flagHeight);
                                SpannableString sb = new SpannableString("  " + item.getMpName());
                                //imageSpan使用drawable
                                ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                tvName.setText(sb);
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                            }
                        });
            }
        }
        //标签
        if (item.isShowHermesLabel()) {
            setDeliveryAndCouponLayout(holder,item);
        }
        //新人尝鲜价没有，极速达业态标签
            /*ImageView tv_send_type_new = holder.getView(R.id.tv_send_type_new);
            if (0 != item.getDeliveryType()) {
                holder.setGone(R.id.llOptionTag, true);
                AppCommonValueUtils.setDeliveryLabel(tv_send_type_new, item.getDeliveryType());
            }else {
                holder.setGone(R.id.llOptionTag, false);
            }*/
        TextView tvPrice = holder.getView(R.id.tv_new_customer_go_shopping_real_price);
        tvPrice.setTypeface(OtfUtil.getBogleBold());
        if (item.getTextSize() > 0) {
            //tvPrice.setTextSize(ScreenUtil.px2dp(item.getTextSize()));
        }
        double realPrice = 0;
        if (null != item.getPrice() && !"".equals(item.getPrice())) {
            realPrice = Double.parseDouble(item.getPrice());
        }
        setTextPriceNoUnit(mContext, tvPrice, realPrice, 18, 13);

        /*holder.setOnClickListener(R.id.ll_new_customer_item, v -> {
            *//*WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
            widgetsGoodsCommonsHelper.clickItem(item.getMpId());*//*
        }).setOnClickListener(R.id.rlAdd, v -> {
            *//*if (!AccountHelper.getInstance().isLogin()) {
                // 登录/注册
                AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
            } else {
                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                int[] location = new int[2];
                holder.getView(R.id.rlAdd).getLocationOnScreen(location);
                //增加加购动效需点击位置
                widgetsGoodsCommonsHelper.addCartNew(item.getMpId(), location, item.getHermesType());
            }*//*
        });*/
        TextView tvPrice2 = holder.getView(R.id.tv_new_customer_go_shopping_target_price);
        if (item.isShowLinePrice() && item.getStrikeThroughPrice() != null && !item.getStrikeThroughPrice().isEmpty()) {
            tvPrice2.setVisibility(View.VISIBLE);
            holder.setTextStrickout(R.id.tv_new_customer_go_shopping_target_price, "￥" + item.getStrikeThroughPrice());
        } else {
            tvPrice2.setVisibility(View.GONE);
        }
        holder.addOnClickListener(R.id.rlAdd,R.id.ll_new_customer_item);
    }

    private void setImageUri(ImageView iv, String uri,boolean isShow) {
        if (isShow) {
            if (!StringUtil.isEmpty(uri)) {
                iv.setVisibility(View.VISIBLE);
                Glide.with(mContext).load(uri).into(iv);
            } else {
                iv.setVisibility(View.GONE);
            }
        } else {
            iv.setVisibility(View.GONE);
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
        tvCouponName.setText(bean.getDesc());
        llCoupon.setVisibility(View.VISIBLE);
        return w;
    }


    private void setDeliveryAndCouponLayout(BaseViewHolder holder, GoodModuleDataBean.ListObj item) {
        int itemWidth = ScreenUtils.dp2px(104);
        ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = fixCouponData(item);
        float w1 = 0;
        if (couponList.size() > 0) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(0);
            w1 = setCouponView(coupon, holder.getView(R.id.llCoupon1), holder.getView(R.id.tvCouponHead1), holder.getView(R.id.tvCouponName1));
        }
        float w2 = 0;
        if (couponList.size() > 1) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(1);
            w2 = setCouponView(coupon, holder.getView(R.id.llCoupon2), holder.getView(R.id.tvCouponHead2), holder.getView(R.id.tvCouponName2));
        }
        if ( w1 + w2 > itemWidth- ScreenUtils.dp2px(10)) {
            holder.getView(R.id.llCoupon2).setVisibility(View.GONE);
        }
        if ( w1 > itemWidth- ScreenUtils.dp2px(10)) {
            holder.getView(R.id.llCoupon1).setVisibility(View.GONE);
        }

    }
    private ArrayList<GoodsListItemBean.GoodsCouponItemBean> fixCouponData(GoodModuleDataBean.ListObj data) {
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
                    couponList.add(option);
                    count++;
                } else {
                    break;
                }
            }
        }
        return couponList;
    }


}

