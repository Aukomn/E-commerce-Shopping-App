package cn.walmart.app.wemother.messagecenter.adapter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.allorder.bean.OrderListBean;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: OrderListIAdapter
 * Description:
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.adapter
 * @date 2021/7/17 10:35 PM
 */
public class MyOrderListAdapter extends BaseQuickAdapter<OrderListBean.Data, BaseViewHolderExt> {
    private final Context mContext;

    public MyOrderListAdapter(Context context, List<OrderListBean.Data> data) {
        super(R.layout.fragment_order_list_item_1, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, OrderListBean.Data item) {
        holder.setText(R.id.tv_order_code, "订单号：" + item.getOrderCode());
        holder.setText(R.id.tv_order_time, item.getOrderCreateTimeStr());
        holder.setText(R.id.tv_order_price, "￥" + item.getPaymentAmount());

        final List<OrderListBean.Orders> ordersBeanList = item.getOrders();
        //不知道为啥要有一个orders数组，取第一个吧
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        if (ordersBean == null) {
            return;
        }
        holder.setText(R.id.tv_order_status, ordersBean.getOrderStatusStr());
        List<OrderListBean.Items> goodsBeanList = ordersBean.getItems();
        if (goodsBeanList == null || goodsBeanList.isEmpty()) {
            return;
        }
        final OrderListBean.Items goodsInfo = goodsBeanList.get(0);
        holder.setText(R.id.tv_order_title, goodsInfo.getProductCname());
        final List<OrderListBean.Items> targetImgList = goodsBeanList.subList(0, Math.min(3, goodsBeanList.size()));
        if (targetImgList != null && !targetImgList.isEmpty()) {
            holder.loadImage(R.id.rv_goods_cover, mContext, targetImgList.get(0).getProductPicPath());
        }
    }
}
