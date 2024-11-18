package com.yijiago.ecstore.platform.goods.adapter;

import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.group.widget.BannerRelativeLayoutView;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionRule;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 商品详情页适配器
 */
public class GoodsDetailAdapter extends BaseMultiItemQuickAdapter<GoodsDetailBean, BaseViewHolderExt> {

    private final SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsDetailAdapter setCallback(GoodsDetailCallback callback) {
        this.callback = callback;
        return this;
    }

    public GoodsDetailAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsDetailBean> data, SupportFragment fragment, GoodsDetailCallback callback) {
        super(data);
        this.fragment = fragment;
        this.callback = callback;
        addItemType(GoodsDetailBean.TYPE_BANNER, R.layout.goods_banner_layout);

        addItemType(GoodsDetailBean.TYPE_GOODS_TITLE_DAOJIA, R.layout.goods_title_daojia);
        addItemType(GoodsDetailBean.TYPE_GOODS_TITLE_NORMAL, R.layout.goods_title_normal);
        addItemType(GoodsDetailBean.TYPE_GOODS_TITLE_SERVER, R.layout.goods_title_server);
        addItemType(GoodsDetailBean.TYPE_GOODS_TITLE_LIANSHENG, R.layout.goods_title_liansheng);
        addItemType(GoodsDetailBean.TYPE_GOODS_TITLE_MIAOSHA, R.layout.goods_title_miaosha);

        addItemType(GoodsDetailBean.TYPE_GOODS_COUPON, R.layout.platform_goods_detail_promotions_coupon);

        addItemType(GoodsDetailBean.TYPE_GOODS_SERVICE, R.layout.platform_goods_detail_service_delivery);

        addItemType(GoodsDetailBean.TYPE_GOODS_SHOP, R.layout.platform_goods_shop);

        addItemType(GoodsDetailBean.TYPE_GOODS_DETAIL, R.layout.platform_goods_detail_info);

        addItemType(GoodsDetailBean.TYPE_GOODS_COMMENT, R.layout.goods_detail_comment_item);

        addItemType(GoodsDetailBean.TYPE_GOODS_INDECATE, R.layout.platform_goods_detail_indicate);

        addItemType(GoodsDetailBean.TYPE_COMMENT_TITLE, R.layout.comment_title);


    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsDetailBean bean) {
        switch (holder.getItemViewType()) {
            case GoodsDetailBean.TYPE_BANNER:
                BannerRelativeLayoutView view = holder.getView(R.id.banner);
                //view.setMultiItem(holder, bean.bannerBeans, fragment);
                break;
            case GoodsDetailBean.TYPE_GOODS_TITLE_DAOJIA:
                holder.setText(R.id.tv_title, bean.goodsTitle);
                holder.setText(R.id.tv_desc, bean.goodsDesc);
                holder.setText(R.id.tv_peisong_fee, bean.peisongFee);
                holder.setText(R.id.tv_sale_count, bean.saleNum);
                holder.setText(R.id.tv_price, getPrice("¥ " + bean.price));
                holder.setText(R.id.tv_origin_price, "¥ " + bean.originPrice);
                TextView originPrice = holder.getView(R.id.tv_origin_price);
                originPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
                holder.setText(R.id.tv_cart_num, String.valueOf(bean.cartNum));
                holder.setGone(R.id.tv_cart_num, bean.cartNum > 0);
                if (bean.isXiaJia) {
//                    holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_ff4050_r100);
                    holder.setGone(R.id.iv_add, false);
                    holder.setText(R.id.tv_add, "已下架");
                } else if (!bean.canSale) {
                    holder.setGone(R.id.iv_add, false);
                    holder.setText(R.id.tv_add, "售罄");
                } else if (!bean.result.isEmpty()) {
                    holder.setGone(R.id.iv_add, false);
                    holder.setText(R.id.tv_add, "选规格");
                } else {
                    holder.setGone(R.id.iv_add, true);
                    holder.setText(R.id.tv_add, "加入购物车");
                }
                holder.setOnClickListener(R.id.ll_add, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (bean.isXiaJia || !bean.canSale || callback == null) return;
                        if (!bean.result.isEmpty()) {
                            callback.choiceGuiGe(bean);
                        } else {
                            callback.addCard(bean);
                        }
                    }
                });
                break;
            case GoodsDetailBean.TYPE_GOODS_TITLE_NORMAL:
                holder.setText(R.id.tv_title, bean.goodsTitle);
                holder.setText(R.id.tv_desc, bean.goodsDesc);
                holder.setText(R.id.tv_sale_count, bean.saleNum);
                holder.setText(R.id.tv_price, getPrice("¥ " + bean.price));
                holder.setText(R.id.tv_origin_price, "¥ " + bean.originPrice);
                TextView originPrice1 = holder.getView(R.id.tv_origin_price);
                originPrice1.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
                holder.setImageResource(R.id.iv_fav, bean.isFav ? R.mipmap.ic_is_fav : R.mipmap.ic_no_fav);
                holder.setText(R.id.tv_fav, bean.isFav ? "已收藏" : "收藏");
                holder.setOnClickListener(R.id.ll_fav, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (callback != null) callback.fav(bean);
                    }
                });
                break;
            case GoodsDetailBean.TYPE_GOODS_TITLE_SERVER:
                holder.setText(R.id.tv_title, bean.goodsTitle);
                holder.setText(R.id.tv_youxiaoqi, bean.youxiaoqi);
                holder.setText(R.id.tv_sale_count, bean.saleNum);
                holder.setText(R.id.tv_price, getPrice("¥ " + bean.price));
                holder.setText(R.id.tv_origin_price, "¥ " + bean.originPrice);
                TextView originPrice2 = holder.getView(R.id.tv_origin_price);
                originPrice2.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
                holder.setImageResource(R.id.iv_fav, bean.isFav ? R.mipmap.ic_is_fav : R.mipmap.ic_no_fav);
                holder.setText(R.id.tv_fav, bean.isFav ? "已收藏" : "收藏");
                holder.setText(R.id.tv_share, bean.sharePrice);
                holder.setVisible(R.id.tv_share, !TextUtils.isEmpty(bean.sharePrice));
                holder.setOnClickListener(R.id.ll_fav, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (callback != null) callback.fav(bean);
                    }
                });
                break;
            case GoodsDetailBean.TYPE_GOODS_TITLE_LIANSHENG:

                for (PromotionBean promotionIcon : bean.promotionIcons) {
                    Log.e("szfdzf","promotionIcon:"+promotionIcon.promotionType);
                    if (promotionIcon.promotionType == 2900) {
                        Log.e("szfdzf","promotionIcon.startTime:"+promotionIcon.startTime+"  promotionIcon.endTime:"+promotionIcon.endTime);
                        bean.countdownTime = promotionIcon.endTime - promotionIcon.startTime;
                    }
                }
                Log.e("szfdzf","bean.countdownTime:"+bean.countdownTime);
                holder.setText(R.id.tv_title, bean.goodsTitle);
                holder.setText(R.id.tv_desc, bean.goodsDesc);
                holder.setText(R.id.tv_youxiaoqi, bean.youxiaoqi);
                holder.setText(R.id.tv_sale_count, bean.saleNum);
                holder.setText(R.id.tv_price, getPrice("团购价:¥ " + bean.price));
                holder.setText(R.id.tv_origin_price, "零售价：¥ " + bean.originPrice);
                TextView originPrice3 = holder.getView(R.id.tv_origin_price);
                originPrice3.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
                holder.setImageResource(R.id.iv_fav, bean.isFav ? R.mipmap.ic_is_fav : R.mipmap.ic_no_fav);
                holder.setText(R.id.tv_fav, bean.isFav ? "已收藏" : "收藏");
                holder.setText(R.id.tv_share, bean.sharePrice);
                holder.setVisible(R.id.tv_share, !TextUtils.isEmpty(bean.sharePrice));
                TimerWidget lyActiveTimer = holder.getView(R.id.ly_active_timer);

                lyActiveTimer.start(bean.countdownTime);
                lyActiveTimer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                        .setShowDay(true)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
                lyActiveTimer.setOnCountdownIntervalListener(bean.countdownTime, new TimerWidget.OnCountdownIntervalListener() {
                    @Override
                    public void onInterval(TimerWidget cv, long remainTime) {
                        Log.e("szfdzf","remainTime:"+remainTime);
                        bean.countdownTime = remainTime;
                    }
                });
                lyActiveTimer.setOnCountdownEndListener(cv -> {
                    Timber.i("活动结束了");
                });
                if (bean.promotionIcons != null && bean.promotionIcons.size() > 0) {
                    holder.setGone(R.id.ll_action, true);
                    PromotionBean icon = bean.promotionIcons.get(0);
                    if (icon != null) {
                        holder.setText(R.id.tv_action_name, icon.promotionName);
                    } else {
                        holder.setGone(R.id.ll_action, false);
                    }
                } else {
                    holder.setGone(R.id.ll_action, false);
                }
                holder.setOnClickListener(R.id.ll_fav, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (callback != null) callback.fav(bean);
                    }
                });
                break;
            case GoodsDetailBean.TYPE_GOODS_TITLE_MIAOSHA:
                for (PromotionBean promotionIcon : bean.promotionIcons) {
                    if (promotionIcon.promotionType == 7) {
                        bean.countdownTime = promotionIcon.endTime - promotionIcon.startTime;
                    }
                }
                holder.setText(R.id.tv_title, bean.goodsTitle);
                holder.setText(R.id.tv_desc, bean.goodsDesc);
                holder.setText(R.id.tv_sale_count, bean.saleNum);
                holder.setText(R.id.tv_price, getPrice("¥ " + bean.price));
                holder.setText(R.id.tv_origin_price, "¥ " + bean.originPrice);
                holder.setText(R.id.tv_share, bean.sharePrice);
                TextView originPrice4 = holder.getView(R.id.tv_origin_price);
                originPrice4.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
                holder.setVisible(R.id.tv_share, !TextUtils.isEmpty(bean.sharePrice));
                TimerWidget lyActiveTimer1 = holder.getView(R.id.ly_active_timer);
                lyActiveTimer1.start(bean.countdownTime);
                lyActiveTimer1.dynamicShow(new TimerWidget.DynamicConfig.Builder()
//                        .setShowDay(bean.countdownTime > 24 * 60 * 60 * 1000)
                        .setShowDay(true)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
                lyActiveTimer1.setOnCountdownEndListener(cv -> {
                    Timber.i("活动结束了");
                });
//                holder.setVisible(R.id.ll_action,bean.)
                break;
            case GoodsDetailBean.TYPE_GOODS_COUPON:

                // 领券
                Log.e("szfdzf", "coupons:" + bean.coupons.toString());
                holder.setGone(R.id.ly_coupons, !bean.coupons.isEmpty());
                holder.setGone(R.id.ly_coupons_promotions, !bean.coupons.isEmpty());
                List<CouponBean> couponsBeans = bean.coupons.subList(0, Math.min(3, bean.coupons.size()));

                RecyclerView mCouponsRV = holder.getView(R.id.rv_coupons);
                mCouponsRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.NOWRAP));
                mCouponsRV.setAdapter(new CouponsItemAdapter(couponsBeans));

                holder.setOnClickListener(R.id.ly_coupons, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (callback != null) callback.showCouponList(bean);
                    }
                });

                holder.setGone(R.id.ly_promotions, false);

                // 促销信息
                if (bean.getPromotionRules().size() > 0) {
                    final PromotionRule promotionTag = bean.getPromotionRules().get(0);
                    if (promotionTag != null) {
//                        StringBuilder sb1 = new StringBuilder();
//                        if (promotionTag.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : promotionTag.promotionRuleList) {
//                                sb1.append(promotionRule.description + " ");
//                            }
//                        }
                        CouponView coupon1 = holder.getView(R.id.tv_promotions_offer);
                        coupon1.setLeftText(promotionTag.iconText).setRigthText(promotionTag.description);
                        holder.setGone(R.id.ly_coupons_promotions, true)
                                .setGone(R.id.ly_promotions, true)
                                .setGone(R.id.ly_offer, true)
                                .setText(R.id.tv_promotions_offer_spannable, "")
                                .setOnClickListener(R.id.ly_offer, new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
//                                        ToastUtil.alert(view.getContext(), "促销列表");
                                        if (callback != null) callback.shoPromotionPop(bean);
                                    }
                                });
                    }
                }
//
                if (bean.promotionIcons.size() > 1) {
                    // 积分
                    final PromotionRule pointPromotion = bean.getPromotionRules().get(1);
                    if (pointPromotion != null) {
//                        StringBuilder sb2 = new StringBuilder();
//                        if (pointPromotion.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : pointPromotion.promotionRuleList) {
//                                sb2.append(promotionRule.description + " ");
//                            }
//                        }
                        CouponView coupon1 = holder.getView(R.id.tv_promotions_integral);
                        coupon1.setLeftText(pointPromotion.iconText).setRigthText(pointPromotion.description);
                        holder.setGone(R.id.ly_coupons_promotions, true)
                                .setGone(R.id.ly_integral, true)
                                .setGone(R.id.ly_promotions, true)
                                .setText(R.id.tv_promotions_integral_spannable, "");
                    }
                }
//
                if (bean.promotionIcons.size() > 2) {
                    final PromotionRule batchpriceDetail = bean.getPromotionRules().get(2);
                    if (batchpriceDetail != null) {
//                        StringBuilder sb3 = new StringBuilder();
//                        if (batchpriceDetail.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : batchpriceDetail.promotionRuleList) {
//                                sb3.append(promotionRule.description + " ");
//                            }
//                        }
                        CouponView coupon1 = holder.getView(R.id.tv_promotions_special);
                        coupon1.setLeftText(batchpriceDetail.iconText).setRigthText(batchpriceDetail.description);
                        holder.setGone(R.id.ly_coupons_promotions, true)
                                .setGone(R.id.ly_integral, true)
                                .setGone(R.id.ly_promotions, true)
                                .setText(R.id.tv_promotions_special_spannable, "");
                    }
                }
                break;
            case GoodsDetailBean.TYPE_GOODS_SERVICE:
                // 配送
                final String logistics_type = bean.logistics_type;
                holder.setGone(R.id.ly_service_promise_delivery, false);
                if (!TextUtils.isEmpty(logistics_type)) {
                    String delivery = "";
                    if (logistics_type.equals("all")) {
                        delivery = "支持门店自提、配送上门";
                    } else if (logistics_type.equals("pickup")) {
                        delivery = "支持门店自提";
                    } else {
                        delivery = "配送上门";
                    }

                    holder.setGone(R.id.ly_service_promise_delivery, true)
                            .setGone(R.id.ly_delivery, true)
                            .setText(R.id.tv_delivery, delivery);
                }

                //运费
                StringBuilder yunFei = new StringBuilder();
                for (PromotionBean promotionIcon : bean.promotionIcons) {
                    if (promotionIcon.promotionType == 9) {
                        if (promotionIcon.promotionRuleList != null) {
                            for (PromotionRule promotionRule : promotionIcon.promotionRuleList) {
                                yunFei.append(promotionRule.description + " ");
                            }
                        }
                    }
                }
                String s = yunFei.toString();
                if (!TextUtils.isEmpty(s)) {
                    holder.setGone(R.id.ly_service_promise_delivery, true)
                            .setGone(R.id.ly_freight, true)
                            .setText(R.id.tv_freight, s);
                } else {
                    holder.setGone(R.id.ly_freight, false);
                }


                // 服务于配送
                final List<ServiceBean> promise_info = bean.serviceBeans;
                if (promise_info != null && !promise_info.isEmpty()) {
                    RecyclerView mPromiseListRV = holder.getView(R.id.tv_promise_list);
                    final ServiceAdapter promiseItemAdapter = new ServiceAdapter(promise_info);
                    mPromiseListRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                    mPromiseListRV.setAdapter(promiseItemAdapter);

                    holder.setGone(R.id.ly_service_promise, true);
                    holder.setGone(R.id.ly_service_promise_delivery, true);

                }
                break;
            case GoodsDetailBean.TYPE_GOODS_SHOP:
                if (bean.shopBean != null) {
                    holder.loadImage(R.id.iv_logo, holder.itemView.getContext(), bean.shopBean.getLogo());
                    holder.setText(R.id.tv_name, bean.shopBean.getMerchantShopName());
                    holder.setRatingExt(R.id.ly_comment_rating, bean.star);
                }
                holder.setGone(R.id.rl_shop, bean.shopBean != null);

                break;
            case GoodsDetailBean.TYPE_GOODS_DETAIL:
                WebView webview = holder.getView(R.id.webview);
                String data = "<style>img{ max-width:100%; height:auto }*{margin:0;padding:0}</style>" + bean.content;
                webview.loadData(data, "text/html", "UTF-8");
                break;
            case GoodsDetailBean.TYPE_GOODS_COMMENT:
                setCommentData(holder, bean.comment);
                break;
            case GoodsDetailBean.TYPE_GOODS_INDECATE:
                CommonTabLayout mTabLy = holder.getView(R.id.ly_tab_bar);
                mTabLy.setTabData(getTabEntities());
                mTabLy.setCurrentTab(0);
                mTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
                    @Override
                    public void onTabSelect(int position) {
//                        scrollToByTabPosition(position);
                    }
                });
                break;
            case GoodsDetailBean.TYPE_COMMENT_TITLE:
                holder.setOnClickListener(R.id.tv_more, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                    }
                });
                break;

        }

    }

    private void setCommentData(BaseViewHolderExt holder, ShopCommentBean.DataBean.MpcListBean.ListObjBean bean) {

        ImageLoaderUtil.displayCircleImage(holder.getView(R.id.iv_iamge), bean.getUserImg());
        holder.setText(R.id.tv_username, bean.getUserUsername());
        holder.setText(R.id.tv_time, DateUtil.formatDate(new Date(bean.getCreateTime()), DateUtil.DateFormatYMd));
        holder.setRatingExt(R.id.ly_comment_rating, bean.getRate());
        if (TextUtils.isEmpty(bean.getContent())) {
            holder.setGone(R.id.tv_content, false);
        } else {
            holder.setGone(R.id.tv_content, true);
            holder.setText(R.id.tv_content, bean.getContent());
        }
        if (TextUtils.isEmpty(bean.getReplyContent())) {//TODO:字段不对 getAddMPCommentVOList后台说在这个字段内，需要真是数据验证
            holder.setGone(R.id.tv_additional, false);
        } else {
            holder.setGone(R.id.tv_additional, true);
            holder.setText(R.id.tv_additional, bean.getReplyContent());
        }
        if (TextUtils.isEmpty(bean.getReplyContent())) {
            holder.setGone(R.id.tv_reply, false);
        } else {
            holder.setGone(R.id.tv_reply, true);
            holder.setText(R.id.tv_reply, bean.getReplyContent());
        }
        holder.setGone(R.id.ll_comment_pic_holder, false);
        holder.setGone(R.id.ll_addcomment_pic_holder, false);
        if (null != bean.getMpShinePicList() && bean.getMpShinePicList().size() > 0) {
            holder.setGone(R.id.ll_comment_pic_holder, true);
            holder.setGone(R.id.card_add_pic_one, false);
            holder.setGone(R.id.card_addpic_two, false);
            holder.setGone(R.id.card_addpic_three, false);
            holder.setGone(R.id.card_addpic_four, false);
            switch (bean.getMpShinePicList().size()) {
                case 4:
                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_four), bean.getMpShinePicList().get(3));
                    holder.setGone(R.id.card_addpic_four, true);
                case 3:
                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_three), bean.getMpShinePicList().get(2));
                    holder.setGone(R.id.card_addpic_three, true);
                case 2:
                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_two), bean.getMpShinePicList().get(1));
                    holder.setGone(R.id.card_addpic_two, true);
                case 1:
                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_add_pic_one), bean.getMpShinePicList().get(0));
                    holder.setGone(R.id.card_add_pic_one, true);
            }
        }


        if (null != bean.getAddMPCommentVOList() && bean.getAddMPCommentVOList().size() > 0) {
            holder.setGone(R.id.ll_addcomment_pic_holder, true);
            holder.setGone(R.id.card_add_pic_one, false);
            holder.setGone(R.id.card_addpic_two, false);
            holder.setGone(R.id.card_addpic_three, false);
            holder.setGone(R.id.card_addpic_four, false);
            switch (bean.getAddMPCommentVOList().size()) {
//                case 4:
//                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_four), bean.getAddMPCommentVOList().get(3));
//                    holder.setGone(R.id.card_addpic_four, true);
//                case 3:
//                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_three), bean.getAddMPCommentVOList().get(2));
//                    holder.setGone(R.id.card_addpic_three, true);
//                case 2:
//                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_addpic_two), bean.getAddMPCommentVOList().get(1));
//                    holder.setGone(R.id.card_addpic_two, true);
//                case 1:
//                    ImageLoaderUtil.displayImage(holder.getView(R.id.card_add_pic_one), bean.getAddMPCommentVOList().get(0));
//                    holder.setGone(R.id.card_add_pic_one, true);
            }
        }

//        if (position == getItemCount() - 1) {
//            holder.llShopHolder.setBackgroundResource(R.drawable.bg_shop_detail_bottom_item);
//        } else {
//            holder.llShopHolder.setBackgroundColor(Color.WHITE);
//        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(19)), price.indexOf("¥ ") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("详情"));
        tabEntityList.add(new TabEntity("评论"));
//        tabEntityList.add(new TabEntity("搭配"));

        return tabEntityList;
    }

}
