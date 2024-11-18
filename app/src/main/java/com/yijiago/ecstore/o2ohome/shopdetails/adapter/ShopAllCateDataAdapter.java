package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：张海清
 * 商品列表数据
 */
public class ShopAllCateDataAdapter extends BaseMultiItemQuickAdapter<MultiItemEntity, BaseViewHolderExt> {
    private int roundCornerSize;
    private String mShopOpenState;

    public ShopAllCateDataAdapter(String shopId, @Nullable List<MultiItemEntity> data) {
        super(data);
        addItemType(0, R.layout.item_home_shop_shop);
        addItemType(1, R.layout.layout_shop_sort);
        roundCornerSize = ScreenUtil.dp2px(5);
        mShopOpenState = CacheUtil.getObject(App.getInstance(), Constants.SHOP_STATE + shopId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MultiItemEntity data) {
        switch (data.getItemType()) {
            case 1:
                ChildCategoryBean.DataBean dataBean = (ChildCategoryBean.DataBean) data;
                helper.setText(R.id.tv_kind_name, dataBean.getName());
                helper.setTextColor(R.id.tv_sort_all, Color.parseColor("#666666"));
                helper.setTextColor(R.id.tv_sort_price, Color.parseColor("#666666"));
                helper.setTextColor(R.id.tv_sort_sold, Color.parseColor("#666666"));
                helper.setImageResource(R.id.iv_sort_price, R.mipmap.price_normal);
                switch (dataBean.getSortType()) {
                    case 0:
                        helper.setTextColor(R.id.tv_sort_all, Color.parseColor("#FF4050"));
                        break;
                    case 1:
                        helper.setTextColor(R.id.tv_sort_sold, Color.parseColor("#FF4050"));
                        break;
                    case 2:
                        helper.setTextColor(R.id.tv_sort_price, Color.parseColor("#FF4050"));
                        helper.setImageResource(R.id.iv_sort_price, R.mipmap.price_asc);
                        break;
                    case 3:
                        helper.setImageResource(R.id.iv_sort_price, R.mipmap.price_desc);
                        helper.setTextColor(R.id.tv_sort_price, Color.parseColor("#FF4050"));
                        break;
                }
                helper.addOnClickListener(R.id.tv_sort_all, R.id.tv_sort_sold, R.id.ll_sort_price);
                break;
            case 0:
                GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) data;
                ImageLoaderUtil.displayRoundImage(helper.getView(R.id.iv_cover), item.getPicUrl(), roundCornerSize);
                helper.setText(R.id.tv_good_title, item.getName());
                helper.setGone(R.id.tv_good_sub_title, !StringUtil.isEmpty(item.getSubtitle()));
                helper.setText(R.id.tv_good_sub_title, !StringUtil.isEmpty(item.getSubtitle()) ? item.getSubtitle() : "");
                helper.setText(R.id.tv_real_price, getPrice("¥" + item.getPrice()));
                TextView textView = helper.getView(R.id.tv_real_price);
                textView.setMovementMethod(LinkMovementMethod.getInstance());
                if (item.getOriginalPrice() > 0 && item.getOriginalPrice() > item.getPrice()) {
                    helper.setVisible(R.id.tv_price, true);
                    helper.setText(R.id.tv_price, "￥" + item.getOriginalPrice());
                } else {
                    helper.setVisible(R.id.tv_price, false);
                }
                ((TextView) helper.getView(R.id.tv_price)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                //促销标签
                List<PromotionIcon> promotionIcon = item.getPromotionIcon();
                CouponView cv_promotion_type1 = helper.getView(R.id.couponview1);
                CouponView cv_promotion_type2 = helper.getView(R.id.couponview2);
                cv_promotion_type1.setVisibility(View.GONE);
                cv_promotion_type2.setVisibility(View.GONE);
                if (null == promotionIcon || promotionIcon.size() == 0) {

                } else {
                    //去掉包邮的标签
                    for (PromotionIcon promotion : promotionIcon) {
                        if (promotion.getPromotionType() == 1014) {
                            promotionIcon.remove(promotion);
                            break;
                        }
                    }
                    if (promotionIcon.size() >= 1) {
                        cv_promotion_type1.setVisibility(View.VISIBLE);
                        PromotionIcon promotionIcon1 = promotionIcon.get(0);
                        cv_promotion_type1.setPromotionType(promotionIcon1.getPromotionType())
                                .setLeftText(promotionIcon1.getIconText())
                                .setRigthText(promotionIcon1.getDescription());
                    }
                }
                helper.setGone(R.id.iv_plus, true);
                helper.setGone(R.id.tv_more_guige, false);
                helper.setGone(R.id.tv_num, true);
                helper.setGone(R.id.iv_reduce, true);
                helper.setGone(R.id.tv_guige_num, false);
                if (!"0".equals(mShopOpenState)) {
                    /*if(item.getName().contains("益达")){//模拟数据（单机）
                        item.setMultiple(1);
                        item.setMinPurchaseQty(2);
                        item.setMinPurchaserTurn(1);
                    }*/
                    if (item != null && item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1 && item.getCartNum() == 0) {
                        if ("2".equals(mShopOpenState)) {
                            helper.setBackgroundRes(R.id.ll_min_pay, R.drawable.bg_filter_gray);
                        } else {
                            helper.setBackgroundRes(R.id.ll_min_pay, R.drawable.bg_filter_certain);
                        }
                        helper.setVisible(R.id.tv_more_guige, false);
                        helper.setVisible(R.id.iv_plus, false);
                        helper.setVisible(R.id.tv_num, false);
                        helper.setVisible(R.id.iv_reduce, false);
                        helper.setVisible(R.id.tv_guige_num, false);
                        helper.setVisible(R.id.ll_min_pay, true);
                        helper.setText(R.id.tv_min_pay, item.getMinPurchaseQty() + "份起购");
                    } else {
                        helper.setVisible(R.id.ll_min_pay, false);
                        if (item.getTypeOfProduct() > 0 || "30".equals(item.getExtField5())) {//多规格
                            if ("2".equals(mShopOpenState)) {
                                helper.setBackgroundRes(R.id.tv_more_guige, R.drawable.bg_filter_gray);
                            } else {
                                helper.setBackgroundRes(R.id.tv_more_guige, R.drawable.bg_filter_certain);
                            }
                            helper.setVisible(R.id.tv_more_guige, true);
                            helper.setVisible(R.id.iv_plus, false);
                            helper.setVisible(R.id.tv_num, false);
                            helper.setVisible(R.id.iv_reduce, false);
                            if (0 != item.getCartNum()) {
                                helper.setGone(R.id.tv_guige_num, true);
                                helper.setText(R.id.tv_guige_num, item.getCartNum() + "");
                            }
                        } else {
                            if ("2".equals(mShopOpenState)) {
                                helper.setImageResource(R.id.iv_plus, R.mipmap.icon_plus_gray);
                            } else {
                                helper.setImageResource(R.id.iv_plus, R.mipmap.icon_plus);
                            }
                            helper.setVisible(R.id.tv_more_guige, false);
                            helper.setVisible(R.id.iv_plus, true);
                            if (item.getCartNum() == 0) {
                                helper.setGone(R.id.tv_num, false);
                                helper.setGone(R.id.iv_reduce, false);
                            } else {
                                helper.setText(R.id.tv_num, item.getCartNum() + "");
                            }
                        }
                    }
                    helper.addOnClickListener(R.id.iv_reduce, R.id.iv_plus, R.id.tv_more_guige, R.id.ll_min_pay);
                } else {
                    helper.setGone(R.id.iv_plus, false);
                    helper.setGone(R.id.tv_more_guige, false);
                    helper.setGone(R.id.tv_num, false);
                    helper.setGone(R.id.iv_reduce, false);
                }

                //售罄状态
                FrameLayout fy_goods_item = helper.getView(R.id.fy_goods_item);
                if (item.getStockNum() > 0) {
                    helper.setBackgroundRes(R.id.tv_more_guige, R.drawable.bg_filter_certain);
                    helper.setImageResource(R.id.iv_plus, R.mipmap.icon_plus);
                    fy_goods_item.setAlpha(1f);
                    helper.setGone(R.id.tv_failure_state, false);
                } else {
                    helper.setBackgroundRes(R.id.tv_more_guige, R.drawable.bg_filter_gray);
                    helper.setImageResource(R.id.iv_plus, R.mipmap.icon_plus_gray);
                    fy_goods_item.setAlpha(0.5f);
                    helper.setGone(R.id.tv_failure_state, true);
                }

                if ("2".equals(mShopOpenState)) {
                    helper.setImageResource(R.id.iv_plus, R.mipmap.icon_plus_gray);
                    helper.setBackgroundRes(R.id.tv_more_guige, R.drawable.bg_filter_gray);
                }
                break;
        }
    }

    private SpannableString getPrice(String price) {
        Log.e("lg", "price----" + price);
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 1, price.indexOf("."), Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        return spanColor;
    }
}