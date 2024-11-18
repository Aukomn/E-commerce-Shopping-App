package com.yijiago.ecstore.messagecenter.adapter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: OrderListIAdapter
 * Description: 我的售后适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.adapter
 * @date 2021/7/17 10:35 PM
 */
public class MyAfterSalesAdapter extends BaseQuickAdapter<AfterSalesBean.Data, BaseViewHolderExt> {
    private Context mContext;

    public MyAfterSalesAdapter(Context context, List<AfterSalesBean.Data> data) {
        super(R.layout.fragment_order_list_item_1, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, AfterSalesBean.Data item) {
        holder.setText(R.id.tv_order_code, "售后单号：" + item.getOrderCode());
        holder.setText(R.id.tv_order_time, item.getCreateTime());

        List<AfterSalesBean.ReturnProduct> returnProduct = item.getReturnProduct();
        if (returnProduct != null && !returnProduct.isEmpty()) {
            AfterSalesBean.ReturnProduct product = returnProduct.get(0);
            holder.loadImage(R.id.rv_goods_cover, mContext, product.getProductPicPath());
            holder.setText(R.id.tv_order_title, product.getProductCname());
            holder.setText(R.id.tv_order_price, "￥" + product.getProductPriceSale());
        }
        holder.setText(R.id.tv_order_status, item.getReturnStatusStr());
    }
}
