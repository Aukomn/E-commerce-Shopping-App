package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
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
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class TitleServerView extends IGoodItemView {

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_TITLE_SERVER);
    private BaseViewHolderExt holder;
    private SupportFragment fragment;
    private GoodsDetailCallback callback;

    public TitleServerView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public TitleServerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TitleServerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.goods_title_server, null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        List<PromotionBean> promotionBeans = new ArrayList<>();
        try {
            long currTime = System.currentTimeMillis();
            boolean isStart = true;//活动是否开始
            boolean isMiaoSha = false;
            for (PromotionBean promotionIcon : bean.promotionIcons) {
                if (promotionIcon.promotionType != 2900 && promotionIcon.promotionType != 1012 && promotionIcon.promType != 9) {
                    promotionBeans.add(promotionIcon);
                }
                if (promotionIcon.promotionType == 1012) {
                    isMiaoSha = true;
                    if (currTime >= promotionIcon.startTime) {//活动已经开始
//                        holder.setGone(R.id.tv_youxiaoqi, false);
                        isStart = true;
                        bean.countdownTime = promotionIcon.endTime - Math.max(promotionIcon.startTime, currTime);

                    } else {//活动未开始
//                        holder.setGone(R.id.tv_youxiaoqi, true);
                        holder.setText(R.id.tv_youxiaoqi, DateUtil.getTime(promotionIcon.startTime, 2, true) + "开抢");
                        isStart = false;
                        bean.countdownTime = promotionIcon.startTime - currTime;
                    }
//                bean.countdownTime = promotionIcon.endTime - promotionIcon.startTime;
                }
            }
            if (isStart) {
                holder.setBackgroundRes(R.id.rl_count_down, R.mipmap.bg_miaosha);
                holder.setTextColor(R.id.tv_price1, Color.parseColor("#ff4050"));
                holder.setTextColor(R.id.tv_origin_price1, Color.parseColor("#ff4050"));
                holder.setText(R.id.tv_promotion_status, "秒杀倒计时");
            } else {
                holder.setBackgroundRes(R.id.rl_count_down, R.mipmap.bg_action_nostart);
                holder.setTextColor(R.id.tv_price1, Color.parseColor("#FF9140"));
                holder.setTextColor(R.id.tv_origin_price1, Color.parseColor("#FF9140"));
                holder.setText(R.id.tv_promotion_status, "距秒杀开始");
            }
            holder.setText(R.id.tv_price1, getPrice("¥ " + StringUtil.getPrice(bean.price)));
            holder.setText(R.id.tv_origin_price1, "¥ " + StringUtil.getPrice(bean.originPrice));
            TextView originPrice4 = holder.getView(R.id.tv_origin_price1);
            originPrice4.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            holder.setGone(R.id.tv_origin_price1, bean.price < bean.originPrice);

//            holder.setGone(R.id.rl_count_down, isMiaoSha);

            if (isMiaoSha) {
                TimerWidget lyActiveTimer1 = holder.getView(R.id.ly_active_timer);
                lyActiveTimer1.start(bean.countdownTime);
                lyActiveTimer1.dynamicShow(new TimerWidget.DynamicConfig.Builder()
//                        .setShowDay(bean.countdownTime > 24 * 60 * 60 * 1000)
                        .setShowDay(true)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .setDayTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
                        .setTimeTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
                        .build());
                lyActiveTimer1.setOnCountdownEndListener(cv -> {
                    Timber.i("活动结束了");
                    if (callback != null) callback.refreshPage();
                });
            }

            if (bean.isCouponGoods) {
                SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), "卡券", "#FFFF6929", "#FFFFFFFF", bean.goodsTitle);
            } else {
                if (bean.typeOfOperation != null && !TextUtils.isEmpty(bean.typeOfOperation.getIconText())) {
                    SpanUtils.setGoodsName1(getContext(), holder.getView(R.id.tv_title), bean.typeOfOperation.getIconText(), bean.typeOfOperation.getBgColor(), bean.typeOfOperation.getFontColor(), bean.goodsTitle);
                } else {
                    holder.setText(R.id.tv_title, bean.goodsTitle);
                }
            }


//        holder.setText(R.id.tv_title, "        "+bean.goodsTitle);
            holder.setText(R.id.tv_youxiaoqi, bean.youxiaoqi);
            holder.setGone(R.id.tv_desc, !StringUtil.isEmpty(bean.goodsDesc));
            holder.setText(R.id.tv_desc, bean.goodsDesc);
            holder.setText(R.id.tv_sale_count, bean.saleNum);
            //holder.setGone(R.id.tv_action, bean.isPoint);
            TextView tv_action = holder.getView(R.id.tv_action);
            StringBuilder sb = new StringBuilder();
            if (bean.isPoint) {
                sb.append("购买得积分");
            }
            holder.setGone(R.id.tv_coupon, !bean.coupons.isEmpty());
            if (promotionBeans.size() > 0) {
                for (PromotionBean promotionBean : promotionBeans) {
                    sb.append(StringUtil.isEmpty(sb) ? promotionBean.iconText : " · " + promotionBean.iconText);
                }
            }
            holder.setGone(R.id.tv_action, !StringUtil.isEmpty(sb));
            holder.setGone(R.id.iv_pop_more, promotionBeans.size() > 0 || !bean.coupons.isEmpty());
            if (!StringUtil.isEmpty(sb)) {
                tv_action.setText(sb);
            }
//            holder.setGone(R.id.ll_action_all, !StringUtil.isEmpty(sb) || !bean.coupons.isEmpty());
            holder.setGone(R.id.ll_ticket, !StringUtil.isEmpty(sb) || !bean.coupons.isEmpty());

            SpannableStringBuilder spannable = new SpannableStringBuilder("¥");
            spannable.append(StringUtil.getPrice(bean.price));
            spannable.setSpan(new AbsoluteSizeSpan(16), 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
            spannable.setSpan(new AbsoluteSizeSpan(1), 1, spannable.toString().indexOf("."), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView tvPrice = holder.getView(R.id.tv_price);
            tvPrice.setText(spannable);
            tvPrice.setMovementMethod(LinkMovementMethod.getInstance());

            holder.setText(R.id.tv_origin_price, "¥ " + StringUtil.getPrice(bean.marketPrice));
            TextView originPrice2 = holder.getView(R.id.tv_origin_price);
            originPrice2.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            holder.setGone(R.id.tv_origin_price, bean.price < bean.marketPrice);
            holder.setImageResource(R.id.iv_fav, bean.isFav ? R.mipmap.ic_is_fav : R.mipmap.ic_no_fav);
            holder.setText(R.id.tv_fav, bean.isFav ? "已收藏" : "收藏");
            //holder.setText(R.id.tv_share, bean.sharePrice);
            //holder.setVisible(R.id.tv_share, !TextUtils.isEmpty(bean.sharePrice));
            holder.setOnClickListener(R.id.ll_fav, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (callback != null) callback.fav(bean);
                }
            });

            // 服务于配送
            final List<ServiceBean> promise_info = bean.serviceBeans;
            if (promise_info != null && !promise_info.isEmpty()) {
                RecyclerView mPromiseListRV = holder.getView(R.id.tv_promise_list);
                final ServiceAdapter promiseItemAdapter = new ServiceAdapter(promise_info);
                mPromiseListRV.setLayoutManager(new FlexboxLayoutManager(holder.itemView.getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                mPromiseListRV.setAdapter(promiseItemAdapter);

                holder.setGone(R.id.tv_promise_list, true);
            } else {
                holder.setGone(R.id.tv_promise_list, false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("szfzf--------", e.toString());
        }

        if (promotionBeans.size() > 0) {
            /*RecyclerView mPromotionRV = holder.getView(R.id.rv_promotion);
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
            });*/
        }

        /*if(bean.isCaptain){
            holder.setGone(R.id.fl_share_item, false);
            holder.setGone(R.id.ll_add_and_share, true);
        } else {
            holder.setGone(R.id.fl_share_item, true);
            holder.setGone(R.id.ll_add_and_share, false);
        }*/

        if (!TextUtils.isEmpty(bean.sharePrice)) {
//            holder.setText(R.id.tv_share_price, bean.sharePrice);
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
        if (promotionBeans.size() > 0 || !bean.coupons.isEmpty()) {
            holder.setOnClickListener(R.id.tv_coupon_more, new View.OnClickListener() {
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
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(22)), price.indexOf("¥ ") + 1, price.indexOf("."), 0);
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
