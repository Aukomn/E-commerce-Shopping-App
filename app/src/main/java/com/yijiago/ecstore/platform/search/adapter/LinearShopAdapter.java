package com.yijiago.ecstore.platform.search.adapter;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.TypeOfOperationBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.home.provider.ShopListProvider;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LinearShopAdapter extends BaseQuickAdapter<ShopBean, BaseViewHolderExt> {

    private IGoodsCallback iGoodsCallback;

    public LinearShopAdapter(@Nullable @org.jetbrains.annotations.Nullable List<ShopBean> data) {
        super(R.layout.shop_item, data);
    }

    public LinearShopAdapter setGoodsCallback(IGoodsCallback iGoodsCallback) {
        this.iGoodsCallback = iGoodsCallback;
        return this;
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, ShopBean bean) {
        holder.loadImage(R.id.iv_cover,holder.itemView.getContext(), bean.getLogo());
        holder.setText(R.id.tv_name, bean.getMerchantShopName());
        holder.setText(R.id.tv_star, bean.getMerchantRate());
        if ("3".equals(bean.getOperateType())) {
            if(!StringUtil.isEmpty(bean.getConsumptionPerPerson())) {
                holder.setText(R.id.tv_sale_count, "¥" + StringUtil.getPrice2(bean.getConsumptionPerPerson()) + "/人");
            }
        }else {
            holder.setText(R.id.tv_sale_count, "月售 " + (/*bean.getMonthSalesOrderNum() < 100 ? "小于100" : */bean.getMonthSalesOrderNum()));
        }

        //休息状态
        holder.setGone(R.id.view_reset,bean.getStoreStatus() != 1);
        holder.setGone(R.id.tv_reset,bean.getStoreStatus() != 1);

        StringBuilder sb = new StringBuilder();
        if (bean.getMinPrice() != 0){
            sb.append("起送 ¥ " + StringUtil.getPrice(bean.getMinPrice())+"  ");
        }
        if (bean.getDistributionPrice() != 0){
            sb.append("配送 ¥"+StringUtil.getPrice3(bean.getDistributionPrice()));
        }
        holder.setText(R.id.tv_start_price, sb.toString());
        holder.setGone(R.id.tv_start_price, bean.getMinPrice() != 0);
        holder.setText(R.id.tv_distance, "" + bean.getAwayFrom());
        //商品
        RecyclerView recycleView = holder.getView(R.id.recyclerView);
        recycleView.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext(), RecyclerView.HORIZONTAL, false));
        GoodsAdapter goodsAdapter = new GoodsAdapter(null);
        recycleView.setAdapter(goodsAdapter);
        goodsAdapter.setNewData(bean.getProductList());
        goodsAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (iGoodsCallback != null) iGoodsCallback.goToGoodsDetail(bean.getProductList().get(i));
            }
        });

        RecyclerView rv_promotion = holder.getView(R.id.rv_promotion);
        LinearLayout ll_promotion = holder.getView(R.id.ll_promotion);
        if (bean.getPromotionIconList() != null && !bean.getPromotionIconList().isEmpty()) {
            List<PromotionIcon> tempList = new ArrayList<>();
            //表格视图 只取一个
            for (PromotionIcon icon : bean.getPromotionIconList()) {
                if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                    tempList.add(icon);
                }
            }
            if (tempList.size() > 0) {
                ll_promotion.setVisibility(View.VISIBLE);
                CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                rv_promotion.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                rv_promotion.setAdapter(adapter);
            } else {
                ll_promotion.setVisibility(View.GONE);
            }
        } else {
            ll_promotion.setVisibility(View.GONE);
        }


        RecyclerView rv_coupon = holder.getView(R.id.rv_coupon);
        LinearLayout ll_coupon = holder.getView(R.id.ll_coupon);

        List<CouponItemBean> couponItemList = bean.getCouponItemList();

        //去掉useRule为空的券，不去掉显示有问题
        if(couponItemList != null && couponItemList.size() > 0){
            Iterator<CouponItemBean> it = couponItemList.iterator();
            while (it.hasNext()){
                CouponItemBean couponItem = it.next();
                if(StringUtil.isEmpty(couponItem.getUseRule())){
                    it.remove();
                }
            }
//            for(CouponItemBean couponItem : couponItemList){
//                if(StringUtil.isEmpty(couponItem.getUseRule())){
//                    couponItemList.remove(couponItem);
//                }
//            }
        }

        final BaseQuickAdapter couponAdapter = new BaseQuickAdapter<CouponItemBean, BaseViewHolderExt>(
                R.layout.provider_widgets_shop_list_coupon_item, couponItemList) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
                if(!StringUtil.isEmpty(item.getUseRule())) {
                    helper.setText(R.id.tv_coupon, item.getUseRule());
                }
            }
        };
        if (couponItemList !=null && couponItemList.size() > 0) {
            rv_coupon.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
            rv_coupon.setAdapter(couponAdapter);
            ll_coupon.setVisibility(View.VISIBLE);
        } else {
            ll_coupon.setVisibility(View.GONE);
        }

        if(ll_promotion.getVisibility() == View.GONE && ll_coupon.getVisibility() == View.GONE){
            holder.setGone(R.id.expand_all,false);
            holder.setGone(R.id.rl_action,false);
        }else {
            holder.setGone(R.id.expand_all,true);
            holder.setGone(R.id.rl_action,true);
        }

        LinearLayout ly_promotion_coupon = holder.getView(R.id.rl_action);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if(bean.isExpandAll){
            holder.setImageResource(R.id.expand_all,R.mipmap.shrink_all_icon);
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }else {
            holder.setImageResource(R.id.expand_all,R.mipmap.expand_all_icon);
            params.height = DensityUtils.dip2px(holder.itemView.getContext(),28);
        }
        ly_promotion_coupon.setLayoutParams(params);
        holder.setOnClickListener(R.id.expand_all, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changePreView(holder,bean);
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GoodsSearchBean.ProductList data = new GoodsSearchBean.ProductList();
                data.setMpId(bean.getOrgId());
                TypeOfOperationBean typeOfOperationBean = new TypeOfOperationBean();
                try {
                    typeOfOperationBean.setOperateType(Integer.parseInt(bean.getOperateType()));
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
                data.setNewTypeOfOperation(typeOfOperationBean);
                data.setStoreId(bean.getStoreId());
                data.setInStoreFlag(bean.getInStoreFlag());
                data.setMerchantId(bean.getParentId());
                if (iGoodsCallback != null) iGoodsCallback.goToShopDetail(data);
            }
        });
    }


    public class CouponViewAdapter extends BaseQuickAdapter<PromotionIcon, BaseViewHolderExt> {

        public CouponViewAdapter(@Nullable List<PromotionIcon> data) {
            super(R.layout.provider_widgets_shop_promotion_tag_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionIcon item) {
            CouponView couponView = holder.getView(R.id.cv_tag);
            couponView.setPromotionType(item.getPromotionType());
            couponView.setLeftText(item.getIconText());
            couponView.setRigthText(item.getDescription());
        }
    }


    private void changePreView(BaseViewHolderExt helper, ShopBean bean) {
        bean.isExpandAll = !bean.isExpandAll;
        LinearLayout ly_promotion_coupon = helper.getView(R.id.rl_action);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if(bean.isExpandAll){
            helper.setImageResource(R.id.expand_all,R.mipmap.shrink_all_icon);
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }else {
            helper.setImageResource(R.id.expand_all,R.mipmap.expand_all_icon);
            params.height = DensityUtils.dip2px(helper.itemView.getContext(),28);;
        }
        ly_promotion_coupon.setLayoutParams(params);

    }
}
