package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.widget.BannerRelativeLayoutView;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.usercenter.fragment.H5MapFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsShopView extends IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_SHOP);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;
    private boolean isService;

    public GoodsShopView(Context context, SupportFragment fragment, GoodsDetailCallback callback, boolean isService) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        this.isService = isService;
        init(context);
    }

    public GoodsShopView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsShopView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view;
        if(isService){
            view = LayoutInflater.from(context).inflate(R.layout.platform_goods_service_shop,null);
        }else {
            view = LayoutInflater.from(context).inflate(R.layout.platform_goods_shop,null);
        }
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        if (bean.shopBean != null) {
            holder.loadImage(R.id.iv_logo, holder.itemView.getContext(), bean.shopBean.getLogo());
            if(isService){
                holder.setText(R.id.tv_name, bean.shopBean.getMerchantShopName()+" >");
            } else {
                holder.setText(R.id.tv_name, bean.shopBean.getMerchantShopName());
            }
            String merchantRate = bean.shopBean.getMerchantRate();
            int star = 0;
            try {
                star = Integer.parseInt(merchantRate);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
            try {
                holder.setRatingExt(R.id.ly_comment_rating, Float.parseFloat(merchantRate));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
//            if (star == 1){
//                holder.setImageResource(R.id.iv_1,R.mipmap.star_s);
//            }else if (star ==2){
//                holder.setImageResource(R.id.iv_1,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_2,R.mipmap.star_s);
//            }else if (star ==3){
//                holder.setImageResource(R.id.iv_1,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_2,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_3,R.mipmap.star_s);
//            }else if (star ==4){
//                holder.setImageResource(R.id.iv_1,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_2,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_3,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_4,R.mipmap.star_s);
//            }else if (star ==5){
//                holder.setImageResource(R.id.iv_1,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_2,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_3,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_4,R.mipmap.star_s);
//                holder.setImageResource(R.id.iv_5,R.mipmap.star_s);
//            }

            if (!TextUtils.isEmpty(bean.shopBean.getAddress())){
                holder.setText(R.id.tv_address, bean.shopBean.getAddress());
                holder.setText(R.id.tv_away_from, "距您"+bean.shopBean.getAwayFrom());
                holder.setGone(R.id.tv_away_from,!TextUtils.isEmpty(bean.shopBean.getAwayFrom()));
                if(isService || bean.operateType == 3){
                    holder.setGone(R.id.rl_address_info, true);
                }
            }else {
                holder.setGone(R.id.rl_address_info, false);
            }
            if(bean.operateType == 3){
                RelativeLayout rl_shop = holder.getView(R.id.rl_shop);
                rl_shop.setBackgroundResource(R.mipmap.service_shop_bg);
                holder.setGone(R.id.tv_dh, true);
            }
        }
        holder.setGone(R.id.rl_shop, bean.shopBean != null && !bean.isCouponGoods);
        holder.setOnClickListener(R.id.rl_shop, new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null)callback.goToShop();
            }
        });
        holder.setOnClickListener(R.id.tv_dh, new OnClickListener() {
            @Override
            public void onClick(View view) {
                startMapNav(bean.shopBean.getAddress(), bean.latitude, bean.longitude);
            }
        });

    }

    private void startMapNav(String address, float shop_latitude, float shop_longitude) {
        if (TextUtils.isEmpty(address)) {
            if (callback != null)callback.goToShop();
            return;
        }

        if (shop_latitude == 0 && shop_longitude == 0) {
            if (callback != null)callback.goToShop();
            return;
        }
        if (!AppUtil.openGaoDeMap(getContext(), shop_latitude, shop_longitude, address)) {
            fragment.start(H5MapFragment.getInstance(shop_latitude, shop_longitude, address));
        }
    }

}
