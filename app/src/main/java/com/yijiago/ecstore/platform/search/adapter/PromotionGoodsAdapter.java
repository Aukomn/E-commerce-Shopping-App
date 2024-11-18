package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.helper.IPromotionGoodsCallback;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PromotionGoodsAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private IPromotionGoodsCallback iGoodsCallback;
    private boolean isFromOneShop = false;

    public PromotionGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data) {
        super(R.layout.goods_promotion_item, data);
    }

    public PromotionGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data, boolean isFromOneShop) {
        super(R.layout.goods_promotion_item, data);
        this.isFromOneShop = isFromOneShop;
    }

    public PromotionGoodsAdapter setGoodsCallback(IPromotionGoodsCallback iGoodsCallback) {
        this.iGoodsCallback = iGoodsCallback;
        return this;
    }

    int buyWidgetNumber;

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getUrl800x800());

        TextView tvTitle = holder.getView(R.id.tv_title);
        TextView tvLabel = holder.getView(R.id.tv_lable);
        //方法二  目前后台标签背景都是同一个色值，测试提bug，就先不取接口的色值
        boolean showDistance = false;
        if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
            //设置对应商品名称标签
            SpanUtils.setGoodsName(mContext, tvTitle, bean.getNewTypeOfOperation().getIconText(), bean.getName());
            tvLabel.setVisibility(View.GONE);
            holder.setGone(R.id.iv_add, bean.getNewTypeOfOperation().getOperateType() != 3);
            showDistance = bean.getNewTypeOfOperation().getOperateType() == 3 /*|| bean.getNewTypeOfOperation().getOperateType() == 0*/;

        } else {
            tvLabel.setVisibility(View.GONE);
            tvTitle.setText(bean.getName());
        }

        //价格
        if (bean.getPrice() > 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.tv_price, spanColor);
        } else {
            holder.setText(R.id.tv_price, "");
        }


        if (bean.getTypeOfProduct() > 0 || "30".equals(bean.getExtField5())){//多规格
            holder.setGone(R.id.rl_multi,true);
            holder.setGone(R.id.rl_single,false);
            holder.setGone(R.id.tv_cart_num,bean.getCartNum() > 0);
            holder.setText(R.id.tv_cart_num,bean.getCartNum()+"");
        }else {
            holder.setGone(R.id.rl_multi,false);
            holder.setGone(R.id.rl_single,true);
            holder.setGone(R.id.tv_cart_num,false);

            BuyWidget buyWidget = holder.getView(R.id.ly_buy_widget);
            buyWidget.setBuyMin(0);
            buyWidget.setOnChangeValueListener(null);
            buyWidget.setCurrentNumber(bean.getCartNum());
            buyWidget.setOnChangeValueListener(new BuyWidget.OnChangeValueListener() {
                @Override
                public void onChangeValue(int value, int position) {
                    if (buyWidget.getNumber() == 0){
                        if (iGoodsCallback != null) {
                            iGoodsCallback.removeAndGoToGoodsDetail(bean);
                        }
                    }else {
                        if (iGoodsCallback != null) {
                            if (bean.getCartNum() == 0) {
                                iGoodsCallback.addAndGoToGoodsDetail(bean);
                            }else {
                                iGoodsCallback.updateCartNum(bean,buyWidget.getNumber());
                            }
                        }
                    }
                }
            });

            if (bean.getCartNum() == 0 ){
                holder.setVisible(R.id.iv_add,true);
                buyWidget.setVisibility(View.GONE);
            }else {
                holder.setVisible(R.id.iv_add,false);
                buyWidget.setVisibility(View.VISIBLE);
            }

        }

        //原价
        TextView originPrice = holder.getView(R.id.tv_origin_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setVisible(R.id.tv_origin_price, true);
            holder.setText(R.id.tv_origin_price, "￥" + bean.getOriginalPrice());
        } else {
            holder.setVisible(R.id.tv_origin_price, false);
        }

        //店铺名称
        holder.setText(R.id.tv_shop_name, bean.getStoreName());
        holder.setGone(R.id.tv_shop_name, !TextUtils.isEmpty(bean.getStoreName()) && !isFromOneShop);
        holder.setGone(R.id.tv_shop_name_b, !TextUtils.isEmpty(bean.getStoreName()) && !isFromOneShop);

        //商品是否充足
        holder.setVisible(R.id.ll_over, bean.getStockNum() <= 0);
        if (bean.getStockNum() <= 0){
            holder.setGone(R.id.iv_add,false);
        }

        //联盛团
        holder.setVisible(R.id.iv_type, bean.isLianSheng());
        holder.setVisible(R.id.tv_share,bean.getSharePrice() > 0);
        holder.setText(R.id.tv_share,"分享赚"+bean.getSharePrice()+"元");

        //距离
//        holder.setText(R.id.tv_distance, "距离" + bean.getDistance());
//        holder.setVisible(R.id.tv_distance, !TextUtils.isEmpty(bean.getDistance()));
        if (showDistance) {
            //距离

            double distance = 0;
            String dis = "距离 "+bean.getDistance()+"km";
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
            if (distance >= 1) {
                dis = "距离 "+ distance+ "km";
            }else {
                dis = "距离 "+ (distance*1000) +"m";
            }
            holder.setText(R.id.tv_top_distance, dis);

            holder.setText(R.id.tv_distance, dis);
            holder.setVisible(R.id.tv_distance, !TextUtils.isEmpty(bean.getDistance()));

            holder.setText(R.id.tv_top_distance, dis);
            holder.setVisible(R.id.tv_top_distance, !TextUtils.isEmpty(bean.getDistance()));
        }else {
            holder.setVisible(R.id.tv_distance, false);
            holder.setVisible(R.id.tv_top_distance, false);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToGoodsDetail(bean);
            }
        });

        holder.setOnClickListener(R.id.rl_multi, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToGoodsDetail(bean);
            }
        });

        holder.getView(R.id.iv_add).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.addAndGoToGoodsDetail(bean);
//                holder.setVisible(R.id.ly_buy_widget, true);
//                holder.setGone(R.id.iv_add, true);
//                BuyWidget buyWidget = holder.getView(R.id.ly_buy_widget);
//                buyWidget.setOnChangeValueListener(null);
//                buyWidget.setCurrentNumber(1);
//                buyWidgetNumber = buyWidget.getNumber();
//                buyWidget.setOnChangeValueListener((value, position) -> {
//                    int number = buyWidget.getNumber();
//                    if(number < buyWidgetNumber){
//                        if (iGoodsCallback != null) iGoodsCallback.removeAndGoToGoodsDetail(bean);
//                    } else {
//                        if (iGoodsCallback != null) iGoodsCallback.addAndGoToGoodsDetail(bean);
//                    }
//                    if(number == 0){
//                        holder.setGone(R.id.ly_buy_widget, true);
//                        holder.setVisible(R.id.iv_add, true);
//                    }
//                });
            }
        });

        holder.getView(R.id.tv_shop_name).setOnClickListener(new View.OnClickListener() {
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
}
