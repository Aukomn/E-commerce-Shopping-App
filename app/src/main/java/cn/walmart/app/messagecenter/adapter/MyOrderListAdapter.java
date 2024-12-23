package cn.walmart.app.messagecenter.adapter;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chaoliu.spanlite.SpanBuilder;
import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.pay.bean.OrderVO;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;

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
