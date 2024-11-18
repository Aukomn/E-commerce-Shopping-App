package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.ServicePlanBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsServicePlanView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_DETAIL);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsServicePlanView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsServicePlanView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsServicePlanView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        View view = LayoutInflater.from(context).inflate(R.layout.platform_goods_service_plan,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {

        RecyclerView rv_list = holder.getView(R.id.rv_list);
        TextView tv_title_name = holder.getView(R.id.tv_title_name);
        LinearLayout cardView = holder.getView(R.id.ll_price_view);
        if(bean.contentObject != null && bean.contentObject.getItems() != null){
            cardView.setVisibility(VISIBLE);
            tv_title_name.setText(StringUtil.isEmpty(bean.contentObject.getTitle()) ? "" : bean.contentObject.getTitle());
            PlanItemAdapter adapter = new PlanItemAdapter(bean.contentObject.getItems());
            rv_list.setAdapter(adapter);
        } else {
            cardView.setVisibility(GONE);
        }
    }

    class PlanItemAdapter extends BaseQuickAdapter<ServicePlanBean.Items, BaseViewHolderExt> {
        public PlanItemAdapter(@Nullable List<ServicePlanBean.Items> data) {
            super(R.layout.service_plan_info_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ServicePlanBean.Items item) {
            RecyclerView rv_list = helper.getView(R.id.rv_list);
            TextView tv_title = helper.getView(R.id.tv_title);
            tv_title.setText(StringUtil.isEmpty(item.getTitle()) ? "" : item.getTitle());
            if(item.getItems() != null){
                PlanItemItemAdapter adapter = new PlanItemItemAdapter(item.getItems());
                rv_list.setAdapter(adapter);
            }
        }
    }

    class PlanItemItemAdapter extends BaseQuickAdapter<ServicePlanBean.Items, BaseViewHolderExt> {
        public PlanItemItemAdapter(@Nullable List<ServicePlanBean.Items> data) {
            super(R.layout.service_plan_info_item_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ServicePlanBean.Items item) {
            TextView tv_name = helper.getView(R.id.tv_name);
            TextView tv_price = helper.getView(R.id.tv_price);
            tv_name.setText(StringUtil.isEmpty(item.getTitle()) ? "" : item.getTitle());
            tv_price.setText(StringUtil.isEmpty(item.getValue()) ? "" : "￥"+ item.getValue());
        }
    }
}
