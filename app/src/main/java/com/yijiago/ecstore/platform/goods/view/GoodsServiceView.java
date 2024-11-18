package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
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
import com.yijiago.ecstore.group.widget.BannerRelativeLayoutView;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionRule;
import com.yijiago.ecstore.platform.goods.adapter.ServiceAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsServiceView extends IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_SERVICE);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsServiceView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsServiceView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsServiceView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.platform_goods_detail_service_delivery,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        // 配送
//        final String logistics_type = bean.logistics_type;
        holder.setGone(R.id.ly_service_promise_delivery, false);
//        if (!TextUtils.isEmpty(logistics_type)) {
//            String delivery = "";
//            if (logistics_type.equals("all")) {
//                delivery = "支持门店自提、配送上门";
//            } else if (logistics_type.equals("pickup")) {
//                delivery = "支持门店自提";
//            } else {
//                delivery = "配送上门";
//            }
//
//            holder.setGone(R.id.ly_service_promise_delivery, true)
//                    .setGone(R.id.ly_delivery, true)
//                    .setText(R.id.tv_delivery, delivery);
//        }
        if (!TextUtils.isEmpty(bean.distributionInfo) && !bean.isCouponGoods) {
            holder.setGone(R.id.ly_service_promise_delivery, true)
                    .setGone(R.id.ly_delivery, true)
                    .setText(R.id.tv_delivery, bean.distributionInfo);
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
