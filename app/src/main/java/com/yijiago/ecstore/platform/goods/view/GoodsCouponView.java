package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.group.widget.BannerRelativeLayoutView;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionRule;
import com.yijiago.ecstore.platform.goods.adapter.CouponsItemAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

import static com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment.DAOJIA_TYPE;

public class GoodsCouponView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_COUPON);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;
    private String operateType;

    public GoodsCouponView(Context context, SupportFragment fragment, GoodsDetailCallback callback, String operateType) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        this.operateType = operateType;
        init(context);


    }

    public GoodsCouponView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsCouponView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.platform_goods_detail_promotions_coupon,null);
        holder = new BaseViewHolderExt(view);

        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        // 领券
        Log.e("szfdzf", "coupons:" + bean.coupons.toString());
        holder.setGone(R.id.ly_self_station, bean.totalCount > 0);
        holder.setGone(R.id.ly_coupons, !bean.coupons.isEmpty());
        holder.setGone(R.id.ly_coupons_promotions, !bean.coupons.isEmpty() || bean.totalCount > 0);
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

        holder.setOnClickListener(R.id.ly_self_station, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.showSelfStationList();
            }
        });

        holder.setGone(R.id.ly_promotions, false);

        List<PromotionBean> promotionBeans = new ArrayList<>();
        for (PromotionBean promotionIcon : bean.promotionIcons) {
            if (promotionIcon.promotionType != 2900 && promotionIcon.promotionType != 1012 && promotionIcon.promType != 9){
                promotionBeans.add(promotionIcon);
            }
        }
        //自提点信息
        if(bean.totalCount > 0){
            holder.setText(R.id.tv_self_station_num, bean.totalCount+"个可提货自提点");
        }
        // 促销信息
        if (promotionBeans.size() > 0) {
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
        }
        holder.setGone(R.id.ly_coupons_promotions, false);
    }
}
