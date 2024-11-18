package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class LinearGoodsAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private IGoodsCallback iGoodsCallback;
    private boolean isFromOneShop = true;
    //是否是团长
    boolean isTuanZhang;

    public LinearGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data) {
        super(R.layout.goods_item, data);
    }

    public LinearGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data, boolean isFromOneShop) {
        super(R.layout.goods_item, data);
        this.isFromOneShop = isFromOneShop;
    }

    public LinearGoodsAdapter setGoodsCallback(IGoodsCallback iGoodsCallback) {
        this.iGoodsCallback = iGoodsCallback;
        return this;
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        holder.loadGoodsImageWithDefault(R.id.iv_cover, holder.itemView.getContext(), bean.getUrl800x800());

        TextView tvTitle = holder.getView(R.id.tv_title);
        TextView tvLabel = holder.getView(R.id.tv_lable);
        //商品名称
        //方法一
//        if (bean.getTypeOfOperation() != null) {
//            tvLabel.setVisibility(View.VISIBLE);
//
//            CornerBorderDrawable.setDrawable(tvLabel,
//                    SizeUtil.pxFormDip(3, mContext),
//                    Color.parseColor(bean.getTypeOfOperation().getBgColor()));
//            tvLabel.setTextColor(Color.parseColor(bean.getTypeOfOperation().getFontColor()));
//            tvLabel.setText(bean.getTypeOfOperation().getIconText());
//            tvLabel.post(new Runnable() {
//                @Override
//                public void run() {
//                    int margin = tvLabel.getMeasuredWidth() + ScreenUtil.dp2px(6);
//                    tvTitle.setText(SpannableStringUtil.getSpannableString(margin, bean.getName()));
//                }
//            });
//        } else {
//            tvLabel.setVisibility(View.GONE);
//            tvTitle.setText(bean.getName());
//        }

        //休息状态
        holder.setGone(R.id.view_reset, !"1".equals(bean.getStoreStatus()));
        holder.setGone(R.id.tv_reset, !"1".equals(bean.getStoreStatus()));

        boolean showDistance = false;
        //方法二  目前后台标签背景都是同一个色值，测试提bug，就先不取接口的色值
        if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
            //设置对应商品名称标签
//            SpanUtils.setGoodsName(mContext, tvTitle, bean.getNewTypeOfOperation().getIconText(), bean.getName());
            SpanUtils.setGoodsName1(mContext, tvTitle, bean.getNewTypeOfOperation().getIconText(), bean.getNewTypeOfOperation().getBgColor(), bean.getNewTypeOfOperation().getFontColor(), bean.getName());

            tvLabel.setVisibility(View.GONE);
            holder.setGone(R.id.iv_add, bean.getNewTypeOfOperation().getOperateType() != 3);
            showDistance = bean.getNewTypeOfOperation().getOperateType() == 3 /*|| bean.getNewTypeOfOperation().getOperateType() == 0*/;
        } else {
            tvLabel.setVisibility(View.GONE);
            tvTitle.setText(bean.getName());
        }

        holder.setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(bean.getSubtitle()))
                .setText(R.id.tv_goods_sub_title, bean.getSubtitle());

        if (bean.getNewTypeOfOperation() != null && bean.getNewTypeOfOperation().getOperateType() == 0) {
            holder.setVisible(R.id.rl_bottom_shop, true);
            holder.setGone(R.id.tv_shop_name, false);
            String dis = getDistance2(holder, bean);
            holder.setText(R.id.tv_distance, dis);
            holder.setVisible(R.id.tv_distance, !TextUtils.isEmpty(dis));
        } else {
            holder.setGone(R.id.rl_bottom_shop, false);
            holder.setGone(R.id.tv_shop_name, true);
        }

        //价格
        if (bean.getPrice() != 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.tv_price, spanColor);

            holder.setText(R.id.tv_qisong, "起送 ¥" + bean.getMinPrice());

            holder.loadImage(R.id.iv_shop_cover, holder.itemView.getContext(), bean.getLogoUrl());
            holder.setGone(R.id.iv_shop_cover, !TextUtils.isEmpty(bean.getLogoUrl()));
        } else {
            holder.setText(R.id.tv_price, "");
        }

        //原价
        TextView originPrice = holder.getView(R.id.tv_origin_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setVisible(R.id.tv_origin_price, true);
           // holder.setText(R.id.tv_origin_price, "￥" + bean.getOriginalPrice());
            holder.setTextFormatPriceStrickout(R.id.tv_origin_price, bean.getOriginalPrice());

        } else {
            holder.setVisible(R.id.tv_origin_price, false);
        }

        //店铺名称
        holder.setText(R.id.tv_shop_name, bean.getStoreName());
        holder.setText(R.id.tv_shop_name_b, bean.getStoreName());
        holder.setGone(R.id.tv_shop_name, isFromOneShop);
//        holder.setGone(R.id.tv_shop_name_b, !TextUtils.isEmpty(bean.getStoreName()) && !isFromOneShop);

        //商品是否充足
        holder.setVisible(R.id.ll_over, bean.getStockNum() <= 0);
        if (bean.getStockNum() <= 0) {
            holder.setGone(R.id.iv_add, false);
        }

        //联盛团
//        holder.setVisible(R.id.iv_type, bean.isLianSheng());
//        holder.setVisible(R.id.tv_share,bean.getSharePrice() > 0);
//        holder.setText(R.id.tv_share,"分享赚"+bean.getSharePrice()+"元");


        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }


       // holder.setGone(R.id.ly_share_view, isTuanZhang && bean.isLianSheng());


        /*LinearLayout ly_share_view=holder.getView(R.id.ly_share_view);
        if (isTuanZhang && bean.isLianSheng()){
            ly_share_view.setVisibility(View.VISIBLE);
        }else {
            ly_share_view.setVisibility(View.GONE);
        }*/


        Log.e("szfdzf", "getSharePrice:" + bean.getSharePrice());
       // holder.setText(R.id.tv_left, "¥" + bean.getSharePrice());
        holder.setText(R.id.tv_left, "¥" + bean.getAmount());

        ImageView iv_recommend_goods_picture_button = holder.getView(R.id.iv_recommend_goods_picture_button);
        FrameLayout iv_recommend_goods_fragment = holder.getView(R.id.iv_recommend_goods_fragment);
        TextView shareTitle = holder.getView(R.id.tv_share_title);
        TextView sharePrice = holder.getView(R.id.tv_share_price);
        LinearLayout share_price_linear = holder.getView(R.id.tv_share_linear);


        if (bean.isLianSheng()) {
            iv_recommend_goods_picture_button.setImageResource(R.mipmap.shop_liansheng_group_bg);
            iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
            iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
            share_price_linear.setVisibility(View.VISIBLE);
            shareTitle.setText("团购价 ¥");
            sharePrice.setText(PriceUtils.zHuan2(bean.getPrice()));

        } else if (bean.isMiaoSha()) {

            iv_recommend_goods_picture_button.setImageResource(R.mipmap.shop_kills_bg);
            iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
            iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
            share_price_linear.setVisibility(View.VISIBLE);
            shareTitle.setText("秒杀价 ¥");

            sharePrice.setText(PriceUtils.zHuan2(bean.getPrice()));

        } else {
            iv_recommend_goods_fragment.setBackgroundResource(R.color.transparent);
            iv_recommend_goods_picture_button.setVisibility(View.GONE);
            share_price_linear.setVisibility(View.GONE);
        }


        //秒杀
//        holder.setVisible(R.id.ll_miaosha, bean.isMiaoSha());
        if (bean.isMiaoSha()) {
            Log.e("szfdzf", "miaosha");
            TimerWidget view = holder.getView(R.id.ly_active_timer);
            long currentTimeMillis = System.currentTimeMillis();

            if (currentTimeMillis >= bean.getEndTime()) {
                holder.setGone(R.id.ll_miaosha, false);
                holder.setGone(R.id.iv_miaosha, false);
            } else {
                Log.e("szfdzf", "miaosha111");
                holder.setGone(R.id.ll_miaosha, true);
                holder.setGone(R.id.iv_miaosha, true);
                long start = Math.max(currentTimeMillis, bean.getStartTime());
                long gap = bean.getEndTime() - start;
                Log.e("szfdzf", "miaosha gap:" + gap);
                view.stop();
                view.start(gap);
                view.dynamicShow(new TimerWidget.DynamicConfig.Builder()
//                        .setShowDay(bean.countdownTime > 24 * 60 * 60 * 1000)
                        .setShowDay(false)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
//            view.setOnCountdownEndListener(cv -> {
//                Timber.i("活动结束了");
//                if (callback != null)callback.refreshPage();
//            });
            }
        } else {
            holder.setGone(R.id.ll_miaosha, false);
            holder.setGone(R.id.iv_miaosha, false);
        }

        LinearLayout ll_partner_share=holder.getView(R.id.ll_partner_share);
        RelativeLayout rl_share_profit=holder.getView(R.id.rl_share_profit);
        RelativeLayout rl_self_purchase_profit=holder.getView(R.id.rl_self_purchase_profit);
        if((bean.getCommissionAmount() > 0 || bean.getSelfCommissionAmount() > 0) && isTuanZhang){
            ll_partner_share.setVisibility(View.VISIBLE);
            if(bean.getCommissionAmount() > 0){
                rl_share_profit.setVisibility(View.VISIBLE);
                holder.setText(R.id.tv_share_profit, "￥"+bean.getCommissionAmount());
            } else {
                rl_share_profit.setVisibility(View.GONE);
            }
            if(bean.getSelfCommissionAmount() > 0){
                rl_self_purchase_profit.setVisibility(View.VISIBLE);
                holder.setText(R.id.tv_self_purchase_profit, "￥"+bean.getSelfCommissionAmount());
            } else {
                rl_self_purchase_profit.setVisibility(View.GONE);
            }
        } else {
            ll_partner_share.setVisibility(View.GONE);
        }

        if (showDistance) {
            //距离
            double distance = 0;
            String dis = "距离 " + bean.getDistance() + "km";
            try {
                if (!TextUtils.isEmpty(bean.getDistance())) {
                    distance = Double.parseDouble(bean.getDistance());
                    holder.setVisible(R.id.tv_distance, true);
                    holder.setVisible(R.id.tv_top_distance, true);
                } else {
                    holder.setVisible(R.id.tv_distance, false);
                    holder.setVisible(R.id.tv_top_distance, false);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (distance >= 1000) {
                dis = "距离 " + distance / 1000 + "km";
            } else {
                dis = "距离 " + distance + "m";
            }
//            if (distance >= 1) {
//                dis = "距离 "+ distance+ "km";
//            }else {
//                dis = "距离 "+ (distance*1000) +"m";
//            }
            holder.setText(R.id.tv_top_distance, dis);

//            holder.setText(R.id.tv_distance, dis);
//            holder.setVisible(R.id.tv_distance, !TextUtils.isEmpty(bean.getDistance()));

            holder.setText(R.id.tv_top_distance, dis);
            holder.setVisible(R.id.tv_top_distance, !TextUtils.isEmpty(bean.getDistance()));
        } else {
//            holder.setVisible(R.id.tv_distance, false);
            holder.setVisible(R.id.tv_top_distance, false);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) {
                    if (bean.getNewTypeOfOperation() != null && bean.getNewTypeOfOperation().getOperateType() == 0) {
                        iGoodsCallback.goToShopDetail(bean);
                    } else {
                        iGoodsCallback.goToGoodsDetail(bean);
                    }
                }
            }
        });

        holder.getView(R.id.iv_add).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.addAndGoToGoodsDetail(bean);
            }
        });

        holder.getView(R.id.tv_shop_name).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToShopDetail(bean);
            }
        });
        holder.getView(R.id.rl_bottom_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToShopDetail(bean);
            }
        });

        //标签
        RecyclerView recyclerView = holder.getView(R.id.rv_cv);
        if (bean.getPromotionIcon() != null && !bean.getPromotionIcon().isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            // 联盛团的商品和秒杀的商品不需要展示活动标签
            // 洗数据
            List<PromotionIcon> tempList = new ArrayList<>();
            for (PromotionIcon icon : bean.getPromotionIcon()) {
                if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                    tempList.add(icon);
                }
            }
            if (tempList.size() > 0) {
                recyclerView.setVisibility(View.VISIBLE);
                CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                recyclerView.setAdapter(adapter);
            } else {
                recyclerView.setVisibility(View.GONE);
            }
        } else {
            recyclerView.setVisibility(View.GONE);
        }
    }

    @NotNull
    private String getDistance2(@NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        double distance = 0;
        String dis = "距离 " + bean.getDistance() + "km";
        try {
            if (!TextUtils.isEmpty(bean.getDistance())) {
                distance = Double.parseDouble(bean.getDistance());
                holder.setVisible(R.id.tv_top_distance, true);
            } else {
                holder.setVisible(R.id.tv_top_distance, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (distance >= 1000) {
            dis = "距离 " + distance / 1000 + "km";
        } else {
            dis = "距离 " + distance + "m";
        }
//        if (distance >= 1) {
//            dis = distance + "km";
//        } else {
//            dis = (distance * 1000) + "m";
//        }
        return dis;
    }
}
