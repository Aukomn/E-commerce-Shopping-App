package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class TitleMiaoShaView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_TITLE_MIAOSHA);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public TitleMiaoShaView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public TitleMiaoShaView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TitleMiaoShaView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.goods_title_miaosha,null);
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
        for (PromotionBean promotionIcon : bean.promotionIcons) {
            if (promotionIcon.promotionType == 1012) {
                if (currTime >= promotionIcon.startTime){//活动已经开始
                    holder.setGone(R.id.tv_youxiaoqi,false);
                    isStart = true;
                    bean.countdownTime = promotionIcon.endTime - Math.max(promotionIcon.startTime,currTime);

                }else {//活动未开始
                    holder.setGone(R.id.tv_youxiaoqi,true);
                    holder.setText(R.id.tv_youxiaoqi, DateUtil.getTime(promotionIcon.startTime,2,true)+"开抢");
                    isStart = false;
                    bean.countdownTime = promotionIcon.startTime - currTime;
                }
//                bean.countdownTime = promotionIcon.endTime - promotionIcon.startTime;
            }
        }
        if (isStart){
            holder.setBackgroundRes(R.id.rl_count_down,R.mipmap.bg_miaosha);
            holder.setTextColor(R.id.tv_price, Color.parseColor("#ff4050"));
            holder.setTextColor(R.id.tv_origin_price, Color.parseColor("#ff4050"));
            holder.setText(R.id.tv_promotion_status,"秒杀倒计时");
        }else {
            holder.setBackgroundRes(R.id.rl_count_down,R.mipmap.bg_action_nostart);
            holder.setTextColor(R.id.tv_price, Color.parseColor("#FF9140"));
            holder.setTextColor(R.id.tv_origin_price, Color.parseColor("#FF9140"));
            holder.setText(R.id.tv_promotion_status,"距秒杀开始");
        }

        holder.setText(R.id.tv_title, bean.goodsTitle);
        holder.setText(R.id.tv_desc, bean.goodsDesc);
        holder.setGone(R.id.tv_action, bean.isPoint);
        holder.setText(R.id.tv_sale_count, bean.saleNum);
        holder.setText(R.id.tv_price, getPrice("¥ " + StringUtil.getPrice(bean.price)));
        holder.setText(R.id.tv_origin_price, "¥ " + StringUtil.getPrice(bean.originPrice));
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
                .setDayTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
                .setTimeTextColor(isStart ? Color.parseColor("#FF4050") : Color.parseColor("#FF9140"))
                .build());
        lyActiveTimer1.setOnCountdownEndListener(cv -> {
            Timber.i("活动结束了");
            if (callback != null)callback.refreshPage();
        });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(19)), price.indexOf("¥ ") + 1, price.indexOf("."), 0);
        return spanColor;
    }
}
