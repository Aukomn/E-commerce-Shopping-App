package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StrikethroughSpan;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsOldFragment;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.adapter.ServiceAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.VerticalImageSpan;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class TitleLianShenView extends IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_TITLE_LIANSHENG);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public TitleLianShenView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public TitleLianShenView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TitleLianShenView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.goods_title_liansheng_new,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        long currTime = System.currentTimeMillis();
        boolean isStart = true;//活动是否开始
        String promotionId = "";
        List<PromotionBean> promotionBeans = new ArrayList<>();
        for (PromotionBean promotionIcon : bean.promotionIcons) {
            if (promotionIcon.promotionType != 2900 && promotionIcon.promotionType != 1012 && promotionIcon.promType != 9){
                promotionBeans.add(promotionIcon);
            }
            Log.e("szfdzf","promotionIcon:"+promotionIcon.promotionType);
            if (promotionIcon.promotionType == 2900 && StringUtil.isEmpty(promotionId)) {
                //0 自提团 1快递团 2服务
                promotionId = promotionIcon.promotionId;
//                holder.setGone(R.id.tv_lable,false);
                holder.setGone(R.id.tv_promise_list, false);
                if (promotionIcon.groupType == 0) {
//                    holder.setText(R.id.tv_title, bean.goodsTitle);
                    holder.setGone(R.id.tv_desc,!StringUtil.isEmpty(bean.goodsDesc));
                    Log.e("szfdzf","startDeliveryOrPickUpTime:"+bean.startDeliveryOrPickUpTime+"   "+bean.endDeliveryOrPickUpTime);
                    if (bean.startDeliveryOrPickUpTime > 0 && bean.endDeliveryOrPickUpTime > 0){
                        holder.setText(R.id.tv_youxiaoqi, "提货时间："+ DateUtil.getTime(bean.startDeliveryOrPickUpTime,19,true)+"-"+DateUtil.getTime(bean.endDeliveryOrPickUpTime,19,true));
                    }else {
                        holder.setText(R.id.tv_youxiaoqi, "提货时间：" + DateUtil.getTime(promotionIcon.startTime, 19, true) + "-" + DateUtil.getTime(promotionIcon.endTime, 19, true));
                    }
                }else if (promotionIcon.groupType == 1){
//                    holder.setText(R.id.tv_title, bean.goodsTitle);
                    holder.setGone(R.id.tv_desc,!StringUtil.isEmpty(bean.goodsDesc));
                    if (bean.startDeliveryOrPickUpTime > 0 && bean.endDeliveryOrPickUpTime > 0){
                        holder.setText(R.id.tv_youxiaoqi, "发货时间：" + DateUtil.getTime(bean.startDeliveryOrPickUpTime, 10, true) + "-" + DateUtil.getTime(bean.endDeliveryOrPickUpTime, 10, true));
                    }else {
                        holder.setText(R.id.tv_youxiaoqi, "发货时间：" + DateUtil.getTime(promotionIcon.startTime, 10, true) + "-" + DateUtil.getTime(promotionIcon.endTime, 10, true));
                    }
                }else if (promotionIcon.groupType == 2){
                    holder.setGone(R.id.tv_desc,!StringUtil.isEmpty(bean.goodsDesc));
                    holder.setText(R.id.tv_youxiaoqi, bean.youxiaoqi);
//                    holder.setText(R.id.tv_title, "        "+bean.goodsTitle);
//                    holder.setGone(R.id.tv_lable,true);

                    // 服务于配送
                    final List<ServiceBean> promise_info = bean.serviceBeans;
                    if (promise_info != null && !promise_info.isEmpty()) {
                        RecyclerView mPromiseListRV = holder.getView(R.id.tv_promise_list);
                        final ServiceAdapter promiseItemAdapter = new ServiceAdapter(promise_info);
                        mPromiseListRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                        mPromiseListRV.setAdapter(promiseItemAdapter);

                        holder.setGone(R.id.ly_service_promise, true);
                    }

                }else {
//                    holder.setText(R.id.tv_title, bean.goodsTitle);
                    holder.setGone(R.id.tv_desc,false);
                    holder.setText(R.id.tv_youxiaoqi, bean.youxiaoqi);
                }
                Log.e("szfdzf","promotionIcon.startTime:"+promotionIcon.startTime+"  promotionIcon.endTime:"+promotionIcon.endTime);
                if (currTime >= promotionIcon.startTime){//活动已经开始
                    isStart = true;
                    bean.countdownTime = promotionIcon.endTime - Math.max(promotionIcon.startTime,currTime);

                }else {//活动未开始
                    isStart = false;
                    bean.countdownTime = promotionIcon.startTime - currTime;
                }
            }
        }
        if(bean.isCouponGoods){
            holder.setGone(R.id.tv_youxiaoqi,false);
        }
        if (isStart){
            //holder.setBackgroundRes(R.id.rl_count_down,R.mipmap.bg_miaosha);
            //holder.setTextColor(R.id.tv_price, Color.parseColor("#ff4050"));
            //holder.setTextColor(R.id.tv_origin_price, Color.parseColor("#ff4050"));
            holder.setText(R.id.tv_promotion_status,"团期倒计时");
        }else {
            //holder.setBackgroundRes(R.id.rl_count_down,R.mipmap.bg_action_nostart);
            //holder.setTextColor(R.id.tv_price, Color.parseColor("#FF9140"));
            //holder.setTextColor(R.id.tv_origin_price, Color.parseColor("#FF9140"));
            holder.setText(R.id.tv_promotion_status,"团期未开始");
        }
        Log.e("szfdzf","bean.countdownTime:"+bean.countdownTime);
//        holder.setText(R.id.tv_title, bean.goodsTitle);

        if(bean.operateType == 1){
            SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), "自营","#FF22ACAC","#FFFFFFFF", bean.goodsTitle);
        } else if (bean.isCouponGoods) {
            SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), "卡券","#FFFF6929","#FFFFFFFF", bean.goodsTitle);
        } else {
            if (bean.typeOfOperation != null && !TextUtils.isEmpty(bean.typeOfOperation.getIconText())) {
                SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), bean.typeOfOperation.getIconText(),bean.typeOfOperation.getBgColor(),bean.typeOfOperation.getFontColor(), bean.goodsTitle);
            }else {
                holder.setText(R.id.tv_title, bean.goodsTitle);
            }
        }
        if(bean.operateType == 2){
            TextView tv_title = holder.getView(R.id.tv_title);
            /*holder.setText(R.id.tv_title, bean.goodsTitle);
            holder.setTextBoundsDrawable(R.id.tv_title, R.mipmap.global_title_left_icon, 40, 16, BaseViewHolderExt.LEFT);
            tv_title.setCompoundDrawablePadding(8);*/

            SpannableString spannableString = new SpannableString("  " + bean.goodsTitle);
            Drawable drawable = fragment.getContext().getResources().getDrawable(R.mipmap.global_title_left_icon);
            drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
            spannableString.setSpan(new VerticalImageSpan(drawable), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tv_title.setText(spannableString);
        }

        holder.setText(R.id.tv_desc, bean.goodsDesc);
        holder.setText(R.id.tv_xian_gou, "限购"+bean.limitNum+"份");
        holder.setGone(R.id.tv_xian_gou, bean.limitNum > 0);

        holder.setText(R.id.tv_sale_count, bean.saleNum);
        holder.setGone(R.id.tv_action, bean.isPoint);
        holder.setGone(R.id.lv_action, false);
        holder.setText(R.id.tv_price, getPrice("团购价：¥ " + StringUtil.getPrice(bean.price)));
        String originPrice = "零售价：¥ " + StringUtil.getPrice(bean.originPrice);
        SpannableString spannableString = new SpannableString(originPrice);

        spannableString.setSpan(new StrikethroughSpan(), 4, originPrice.length(), 0);

        holder.setText(R.id.tv_origin_price, spannableString);
//        TextView originPrice3 = holder.getView(R.id.tv_origin_price);
//        originPrice3.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
        holder.setGone(R.id.tv_origin_price, bean.price < bean.originPrice);
        holder.setImageResource(R.id.iv_fav, bean.isFav ? R.mipmap.ic_is_fav : R.mipmap.ic_no_fav);
        holder.setText(R.id.tv_fav, bean.isFav ? "已收藏" : "收藏");
        holder.setText(R.id.tv_share, !TextUtils.isEmpty(bean.sharePrice) ? bean.sharePrice : "分享好友");
        Log.e("szfdzf","bean.sharePrice:"+bean.sharePrice);
//        if (!TextUtils.isEmpty(bean.sharePrice)) {
//            double sharePrice = 0;
//            try {
//                sharePrice = Double.parseDouble(bean.sharePrice);
//            } catch (NumberFormatException e) {
//                e.printStackTrace();
//            }
//            if (sharePrice > 0){
//                holder.setVisible(R.id.tv_share, true);
//            }else {
//                holder.setVisible(R.id.tv_share, false);
//            }
//        }else {
//            holder.setVisible(R.id.tv_share, false);
//        }
        //holder.setVisible(R.id.ll_share, !TextUtils.isEmpty(bean.sharePrice));
        TimerWidget lyActiveTimer = holder.getView(R.id.ly_active_timer);

        lyActiveTimer.start(bean.countdownTime);
        lyActiveTimer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                .setShowDay(true)
                .setShowHour(true)
                .setShowSecond(true)
                .setShowMinute(true)
                .setDayTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
                .setTimeTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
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
            if (callback != null)callback.refreshPage();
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
        String finalPromotionId = promotionId;
        boolean finalIsStart = isStart;
        holder.setOnClickListener(R.id.ll_action, new OnClickListener() {
            @Override
            public void onClick(View view) {
//                fragment.start(new GroupFragment());
                fragment.start(PeriodAllGoodsFragment.newInstance(finalPromotionId, finalIsStart ? 1 : 0));
            }
        });
        holder.setOnClickListener(R.id.ll_fav, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.fav(bean);
            }
        });
        holder.setOnClickListener(R.id.ll_share, new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.share();
            }
        });
        holder.setOnClickListener(R.id.support_share, new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.share();
            }
        });

        /*if(promotionBeans.size() > 0){
            RecyclerView mPromotionRV = holder.getView(R.id.rv_promotion);
            ImageView iv_more_promotion = holder.getView(R.id.iv_more_promotion);
            mPromotionRV.setVisibility(VISIBLE);
            iv_more_promotion.setVisibility(VISIBLE);
            mPromotionRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.NOWRAP));
            mPromotionRV.setAdapter(new CouponViewAdapter(promotionBeans));

            RecyclerView mPromotionDetailedRV = holder.getView(R.id.rv_promotion_detailed);
            mPromotionDetailedRV.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
            mPromotionDetailedRV.setAdapter(new PromotionInfoAdapter(promotionBeans));

            mPromotionDetailedRV.setVisibility(GONE);
            final boolean[] isExpand = {false};
            holder.setOnClickListener(R.id.ly_preferential, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    isExpand[0] = !isExpand[0];
                    holder.setGone(R.id.rv_promotion_detailed, isExpand[0]);
                    iv_more_promotion.setImageResource(isExpand[0] ? R.mipmap.ic_arrow_up : R.mipmap.ic_arrow_down);
                }
            });
        }*/

        /*if(bean.isCaptain){
            holder.setGone(R.id.fl_share_item, false);
            holder.setGone(R.id.ll_add_and_share, true);
        } else {
            holder.setGone(R.id.fl_share_item, true);
            holder.setGone(R.id.ll_add_and_share, false);
        }*/

        if(!TextUtils.isEmpty(bean.sharePrice)){
            holder.setText(R.id.tv_share_price, bean.sharePrice);
            holder.setText(R.id.tv_add_share_price, bean.sharePrice);
            holder.setText(R.id.tv_share_text, bean.sharePrice);
        }
        holder.setOnClickListener(R.id.fl_share_item, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.share();
            }
        });
        holder.setOnClickListener(R.id.ll_share_item, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.share();
            }
        });
        holder.setOnClickListener(R.id.ll_add_item, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null) callback.popupGoodItem();
            }
        });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(19)), price.indexOf("¥ ") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    class CouponViewAdapter extends BaseQuickAdapter<PromotionBean, BaseViewHolderExt> {

        public CouponViewAdapter(@Nullable List<PromotionBean> data) {
            super(R.layout.popup_goods_detail_promotion_tag_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionBean item) {
            CouponView couponView = holder.getView(R.id.cv_tag);
            couponView.setPromotionType(CouponView.TYPE_DETAIL);
            couponView.setLeftText(item.iconText);
            couponView.setRigthText(item.description);
        }
    }

    class PromotionInfoAdapter extends BaseQuickAdapter<PromotionBean, BaseViewHolderExt> {
        public PromotionInfoAdapter(@Nullable List<PromotionBean> data) {
            super(R.layout.goods_detail_promotion_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionBean item) {
            holder.setText(R.id.tv_promotion_left, item.iconText);
            holder.setText(R.id.tv_promotion_name, item.ruleDesc);
        }
    }
}
