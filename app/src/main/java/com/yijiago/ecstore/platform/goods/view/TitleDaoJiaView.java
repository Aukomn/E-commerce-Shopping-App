package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.group.widget.BannerRelativeLayoutView;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.business.BuyWidgetNew;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

public class TitleDaoJiaView extends IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_TITLE_DAOJIA);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public TitleDaoJiaView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public TitleDaoJiaView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TitleDaoJiaView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.goods_title_daojia_new,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        try {
            Log.e("szfdzfL>>>>>","daojia:setData:"+bean.stockNum);
            if (bean.typeOfOperation != null && !TextUtils.isEmpty(bean.typeOfOperation.getIconText())) {
                SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), bean.typeOfOperation.getIconText(),bean.typeOfOperation.getBgColor(),bean.typeOfOperation.getFontColor(), bean.goodsTitle);
            }else {
                holder.setText(R.id.tv_title, bean.goodsTitle);
            }
//            holder.setText(R.id.tv_title, "        "+bean.goodsTitle);
            holder.setText(R.id.tv_desc, bean.goodsDesc);
            //holder.setGone(R.id.tv_action, bean.isPoint);
            TextView tv_action = holder.getView(R.id.tv_action);
            StringBuilder sb = new StringBuilder();
            if(bean.isPoint){
                sb.append("购买得积分");
            }
            /*if(!bean.coupons.isEmpty()){
                for (CouponBean couponBean : bean.coupons){
                    sb.append(StringUtil.isEmpty(sb) ? couponBean.useRule : " · " + couponBean.useRule);
                }
            }*/
            holder.setGone(R.id.tv_coupon, !bean.coupons.isEmpty());
            List<PromotionBean> promotionBeans = new ArrayList<>();
            for (PromotionBean promotionIcon : bean.promotionIcons) {
                if (promotionIcon.promotionType != 2900 && promotionIcon.promotionType != 1012 && promotionIcon.promType != 9){
                    promotionBeans.add(promotionIcon);
                }
            }
            if(promotionBeans.size() > 0){
                for (PromotionBean promotionBean : promotionBeans){
                    if(!StringUtil.isEmpty(promotionBean.iconText)){
                        sb.append(StringUtil.isEmpty(sb) ? promotionBean.iconText : " · " + promotionBean.iconText);
                    }
                }
            }
            holder.setGone(R.id.tv_action, !StringUtil.isEmpty(sb));
            holder.setGone(R.id.iv_pop_more, promotionBeans.size() > 0 || !bean.coupons.isEmpty());
            if(!StringUtil.isEmpty(sb)){
                tv_action.setText(sb);
            }
            holder.setGone(R.id.ll_action_all, !StringUtil.isEmpty(sb) || !bean.coupons.isEmpty());
            holder.setText(R.id.tv_peisong_fee, "包装费：¥"+bean.packagePrice+"/份");
            holder.setGone(R.id.tv_peisong_fee, !TextUtils.isEmpty(bean.packagePrice) && !"0".equals(bean.packagePrice));
            holder.setText(R.id.tv_sale_count, bean.saleNum);
            holder.setText(R.id.tv_price, getPrice("¥ " + StringUtil.getPrice(bean.price)));
            holder.setText(R.id.tv_origin_price, "¥ " + StringUtil.getPrice(bean.originPrice));
            TextView originPrice = holder.getView(R.id.tv_origin_price);
            originPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
            holder.setText(R.id.tv_cart_num, String.valueOf(bean.currGoodsNum));

            Log.e("dzfdzf","bean.outDistance:"+bean.outDistance);
            holder.setGone(R.id.rl_add, !bean.outDistance);


            BuyWidgetNew buyWidget = holder.getView(R.id.ly_buy_widget);
            buyWidget.setBuyMin(0);
            buyWidget.setOnChangeValueListener(null);
            if (!bean.storeState){
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_bababa_r100);
                holder.setGone(R.id.iv_add, false);
                holder.setText(R.id.tv_add, "休息中");
                buyWidget.setVisibility(GONE);
                holder.setGone(R.id.tv_cart_num, false);
                holder.setGone(R.id.ll_add,true);
            }else if (bean.isXiaJia) {
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_bababa_r100);
                holder.setGone(R.id.iv_add, false);
                holder.setText(R.id.tv_add, "已下架");
                holder.setGone(R.id.tv_cart_num, false);
                buyWidget.setVisibility(GONE);
                holder.setGone(R.id.ll_add,true);
            } else if (!bean.canSale || bean.stockNum <= 0) {
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_bababa_r100);
                holder.setGone(R.id.iv_add, false);
                holder.setText(R.id.tv_add, "售罄");
                holder.setGone(R.id.tv_cart_num, false);
                buyWidget.setVisibility(GONE);
                holder.setGone(R.id.ll_add,true);
            } else if (bean.productSaleTimeLimit == 3) {
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_bababa_r100);
                holder.setGone(R.id.iv_add, false);
                holder.setText(R.id.tv_add, bean.productSaleTime);
                holder.setGone(R.id.tv_cart_num, false);
                buyWidget.setVisibility(GONE);
                holder.setGone(R.id.ll_add,true);
                LinearLayout ll_add = holder.getView(R.id.ll_add);
                ll_add.setEnabled(false);
            } else if (!bean.result.isEmpty()) {
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_ff4050_r100);
                holder.setGone(R.id.iv_add, true);
                holder.setText(R.id.tv_add, "选规格");

                if (bean.result.isEmpty()){
                    holder.setGone(R.id.tv_cart_num, false);
                    holder.setGone(R.id.ll_add,bean.currGoodsNum <= 0);
                    buyWidget.setCurrentNumber(bean.currGoodsNum);
                    buyWidget.setVisibility(bean.currGoodsNum > 0 ? VISIBLE : GONE);
                }else {
                    holder.setGone(R.id.ll_add,true);
                    buyWidget.setVisibility(GONE);
                    holder.setGone(R.id.tv_cart_num, bean.currGoodsNum > 0);
                }
            } else {
                holder.setBackgroundRes(R.id.ll_add,R.drawable.bg_ff4050_r100);
                holder.setGone(R.id.iv_add, true);
                holder.setText(R.id.tv_add, "加入购物车");

                if(bean.multipleData != null && bean.multipleData.getMinPurchaseQty() > 1 && bean.multipleData.getMinPurchaserTurn() == 1){
                    holder.setText(R.id.tv_add, bean.multipleData.getMinPurchaseQty()+"份起购");
                    holder.setGone(R.id.iv_add, false);
                    buyWidget.setMinPurchaseQty(bean.multipleData.getMinPurchaseQty());
                    if(bean.multipleData.getMultiple() == 1){
                        buyWidget.setStep(bean.multipleData.getMinPurchaseQty());
                    }
                }

                if (bean.result.isEmpty()){
                    holder.setGone(R.id.tv_cart_num, false);
                    holder.setGone(R.id.ll_add,bean.currGoodsNum <= 0);
                    buyWidget.setCurrentNumber(bean.currGoodsNum);
                    buyWidget.setVisibility(bean.currGoodsNum > 0 ? VISIBLE : GONE);
                }else {
                    holder.setGone(R.id.ll_add,true);
                    buyWidget.setVisibility(GONE);
                    holder.setGone(R.id.tv_cart_num, bean.currGoodsNum > 0);
                }
            }
            Log.e("szfdzfL>>>>>","bean.isXiaJia:"+bean.isXiaJia+"  bean.canSale:"+bean.canSale+"  bean.stockNum:"+bean.stockNum+"  bean.result:"+bean.result);
            holder.setOnClickListener(R.id.ll_add, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (bean.isXiaJia || !bean.canSale || bean.stockNum <=0 || !bean.storeState || callback == null) return;
                    if (!bean.result.isEmpty()) {
                        callback.choiceGuiGe(bean);
                    } else {
                        callback.addCard(bean);
                    }
                }
            });
            if(promotionBeans.size() > 0 || !bean.coupons.isEmpty()){
                holder.setOnClickListener(R.id.tv_coupon, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (callback != null) callback.showCouponList(bean);
                    }
                });
            }
            holder.setOnClickListener(R.id.support_share, new OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (callback != null) callback.share();
                }
            });




            buyWidget.setOnChangeValueListener(new BuyWidgetNew.OnChangeValueListener() {
                @Override
                public void onChangeValue(int value, int position) {
                    if (buyWidget.getNumber() == 0){
                        if (callback != null)callback.delCart(bean);
                    }else {
                        if (callback != null)callback.updateCart(bean,buyWidget.getNumber());
                    }

                }
            });
        }catch (Exception e){
            e.printStackTrace();
            Log.e("szfdzfL>>>>>",e.toString());
        }
    }

    public void setReservationData(ShopDetailBean.DataBean data) {
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = data.getStoreCalendarVOList();
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean> effectiveTime = new ArrayList<>();
        if(null != storeCalendarVOList && storeCalendarVOList.size() > 0){
            ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
            effectiveTime = storeCalendarVOListBean.getEffectiveTimeList();
        }
        //是否支持预定
        boolean isAcceptReservation = data.getBusinessState() == 1;
        long nowTime = data.getNowTime();
        boolean isBusinessHours = false;
        String beginTimeStr = "";
        if(isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()){
            for(ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime){
                String beginTime = businessTime.getBeginTime();
                //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                String endTime = businessTime.getEndTime();
                String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                String endHour = endTime.substring(0,endTime.indexOf(":"));
                String endMin = endTime.substring(endTime.indexOf(":")+1,endTime.indexOf(":",endTime.indexOf(":")+1));
                isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime,Integer.parseInt(beginHour)
                        ,Integer.parseInt(beginMin),Integer.parseInt(endHour),Integer.parseInt(endMin));
                if(isBusinessHours){
                    break;
                }
            }
            if(!isBusinessHours){
                boolean isBeforeBusinessHours = false;
                for(ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime){
                    String beginTime = businessTime.getBeginTime();
                    String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                    isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime,Integer.parseInt(beginHour)
                            ,Integer.parseInt(beginMin));
                    if(isBeforeBusinessHours){
                        beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                        break;
                    }
                }
                //说明今天的时间段，都不在当前时间后面，那只有等明天了
                if(!isBeforeBusinessHours){
                    String beginTime = effectiveTime.get(0).getBeginTime();
                    beginTimeStr = "明天"+beginTime.substring(0,beginTime.lastIndexOf(":"));
                }
            }
            holder.setGone(R.id.support_reservation,isAcceptReservation && !isBusinessHours);
            holder.setText(R.id.tv_support_time, "预定配送，"+beginTimeStr+"后开始配送");
        }else {
            holder.setGone(R.id.support_reservation,false);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(22)), price.indexOf("¥ ") + 1, price.length(), 0);
        return spanColor;
    }
}
