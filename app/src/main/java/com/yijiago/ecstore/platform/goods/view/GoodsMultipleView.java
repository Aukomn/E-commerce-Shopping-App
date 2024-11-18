package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionRule;
import com.yijiago.ecstore.platform.goods.adapter.CouponsItemAdapter;
import com.yijiago.ecstore.platform.goods.adapter.ServiceAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.popup.GoodsShuiFeiPopup;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsMultipleView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_MULTIPLE);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;
    private String operateType;

    private TextView tv_shuifei;
    private TextView tv_canshu;
    private LinearLayout rl_cansh;
    private GoodsShuiFeiPopup shuiFeiPopup;

    public GoodsMultipleView(Context context, SupportFragment fragment, GoodsDetailCallback callback, String operateType) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        this.operateType = operateType;
        init(context);
    }

    public GoodsMultipleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsMultipleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.platform_goods_detail_multiple_view,null);
        tv_canshu = view.findViewById(R.id.tv_canshu);
        tv_shuifei = view.findViewById(R.id.tv_shuifei);
        rl_cansh = view.findViewById(R.id.rl_cansh);
        tv_shuifei.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (shuiFeiPopup == null) {
                    shuiFeiPopup = new GoodsShuiFeiPopup(context);
                }
                shuiFeiPopup.showPopupWindow();
            }
        });
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        //规格
        holder.setGone(R.id.rl_root,bean.hasGuiGe);
        if (!TextUtils.isEmpty(bean.currGuiGe)){
            holder.setText(R.id.tv_desc,bean.currGuiGe);
            holder.setTextColor(R.id.tv_desc, Color.parseColor("#333333"));
        }else {
            holder.setText(R.id.tv_desc,"请选择商品规格");
            holder.setTextColor(R.id.tv_desc, Color.parseColor("#666666"));
        }
        holder.setOnClickListener(R.id.rl_root, new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null)callback.choiceGuiGe(bean);
            }
        });

        // 领券
        Log.e("szfdzf", "coupons:" + bean.coupons.toString());
        holder.setGone(R.id.ly_self_station, bean.totalCount > 0);
        holder.setGone(R.id.ly_coupons, !bean.coupons.isEmpty());
        //ly_coupons_promotions的UI，只有有券且是连胜团的时候才显示，或者有自提点（有自提点，更是连胜团）
        holder.setGone(R.id.ly_coupons_promotions, (!bean.coupons.isEmpty() && GoodsDetailFragment.LIANSHEN_TYPE.equals(operateType)) || bean.totalCount > 0);
        List<CouponBean> couponsBeans = bean.coupons.subList(0, Math.min(3, bean.coupons.size()));

        //服务团，只有有券的时候，才显示（服务团GoodsMultipleView只显示券）
        if(GoodsDetailFragment.LIANSHEN_TYPE.equals(operateType) && bean.operateType == 3 && bean.coupons.isEmpty()){
            holder.setGone(R.id.ll_multiple_view, false);
        }

        RecyclerView mCouponsRV = holder.getView(R.id.rv_coupons);
        mCouponsRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.NOWRAP));
        mCouponsRV.setAdapter(new CouponsItemAdapter(couponsBeans));

        holder.setOnClickListener(R.id.ly_coupons, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.showCouponList(bean);
            }
        });

        holder.setOnClickListener(R.id.ly_self_station, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.showSelfStationList();
            }
        });
        holder.setOnClickListener(R.id.rl_cansh, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.showParameterPop(bean);
            }
        });
        holder.setOnClickListener(R.id.rl_address_ship_to, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.goToAddressList();
            }
        });

        holder.setGone(R.id.ly_promotions, false);

        List<PromotionBean> promotionBeans = new ArrayList<>();
        for (PromotionBean promotionIcon : bean.promotionIcons) {
            if (promotionIcon.promotionType != 2900 && promotionIcon.promotionType != 1012 && promotionIcon.promType != 9){
                //促销信息展示在头部去，关闭
                //promotionBeans.add(promotionIcon);
            }
        }
        //自提点信息
        if(bean.totalCount > 0){
            holder.setText(R.id.tv_self_station_num, bean.totalCount+"个可提货自提点");
        }
        // 促销信息
        /*if (promotionBeans.size() > 0) {
            final PromotionBean promotionTag = promotionBeans.get(0);
            if (promotionTag != null) {
//                        StringBuilder sb1 = new StringBuilder();
//                        if (promotionTag.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : promotionTag.promotionRuleList) {
//                                sb1.append(promotionRule.description + " ");
//                            }
//                        }
                CouponView coupon1 = holder.getView(R.id.tv_promotions_offer);
                if(!GoodsDetailFragment.DAOJIA_TYPE.equals(operateType)){
                    if(!StringUtil.isEmpty(promotionTag.description)){
                        promotionTag.description = promotionTag.description.replace("免配送费","包邮");
                    }
                }
                coupon1.setPromotionType(promotionTag.promotionType).setLeftText(promotionTag.iconText).setRigthText(promotionTag.description);
                holder.setGone(R.id.ly_coupons_promotions, true)
                        .setGone(R.id.ly_promotions, true)
                        .setGone(R.id.ly_offer, true)
                        .setText(R.id.tv_promotions_offer_spannable, promotionTag.ruleDesc)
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
        if (promotionBeans.size() > 1) {
            // 积分
            final PromotionBean pointPromotion = promotionBeans.get(1);
            if (pointPromotion != null) {
//                        StringBuilder sb2 = new StringBuilder();
//                        if (pointPromotion.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : pointPromotion.promotionRuleList) {
//                                sb2.append(promotionRule.description + " ");
//                            }
//                        }
                CouponView coupon1 = holder.getView(R.id.tv_promotions_integral);
                coupon1.setPromotionType(pointPromotion.promotionType).setLeftText(pointPromotion.iconText).setRigthText(pointPromotion.description);
                holder.setGone(R.id.ly_coupons_promotions, true)
                        .setGone(R.id.ly_integral, true)
                        .setGone(R.id.ly_promotions, true)
                        .setText(R.id.tv_promotions_integral_spannable, pointPromotion.ruleDesc);
            }
        }
//
        if (promotionBeans.size() > 2) {
            final PromotionBean batchpriceDetail = promotionBeans.get(2);
            if (batchpriceDetail != null) {
//                        StringBuilder sb3 = new StringBuilder();
//                        if (batchpriceDetail.promotionRuleList != null) {
//                            for (PromotionRule promotionRule : batchpriceDetail.promotionRuleList) {
//                                sb3.append(promotionRule.description + " ");
//                            }
//                        }
                CouponView coupon1 = holder.getView(R.id.tv_promotions_special);
                coupon1.setPromotionType(batchpriceDetail.promotionType).setLeftText(batchpriceDetail.iconText).setRigthText(batchpriceDetail.description);
                holder.setGone(R.id.ly_coupons_promotions, true)
                        .setGone(R.id.ly_integral, true)
                        .setGone(R.id.ly_promotions, true)
                        .setText(R.id.tv_promotions_special_spannable, batchpriceDetail.ruleDesc);
            }
        }*/

        //全球购服务
        if(bean.operateType == 2){
            holder.setGone(R.id.ll_global_info, true);
        } else {
            holder.setGone(R.id.ll_global_info, false);
        }


        // 配送
        holder.setGone(R.id.ly_service_promise_delivery, false);
        if (!TextUtils.isEmpty(bean.distributionInfo) && !bean.isCouponGoods) {
            holder.setGone(R.id.ly_service_promise_delivery, true)
                    .setGone(R.id.ly_delivery, true)
                    .setGone(R.id.rl_address_ship_to, true)
                    .setText(R.id.tv_delivery, bean.distributionInfo);
            if (!TextUtils.isEmpty(bean.shipToAddress)) {
                holder.setText(R.id.tv_address_ship_to, bean.shipToAddress);
            }
        } else {
            holder.setGone(R.id.ly_delivery, false);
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

    }
}