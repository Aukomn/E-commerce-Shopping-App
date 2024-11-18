package com.yijiago.ecstore.order.myorder;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.SizeUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.OrderListEntity;
import com.yijiago.ecstore.utils.StringUtil;

public class OrderAdapter extends BaseQuickAdapter<OrderListEntity, BaseViewHolder> {
    public OrderAdapter() {
        super(R.layout.item_order);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, OrderListEntity item) {
        ImageView deliveryLabel = holder.getView(R.id.iv_delivery_type);
        setDeliveryLabel(deliveryLabel, 0);
        setOrderState(holder.getView(R.id.tv_order_state), item.orderStatus);

        RecyclerView recyclerView = holder.getView(R.id.rv_picture);
        OrderImageAdapter imageAdapter = new OrderImageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(mContext);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(imageAdapter);
        imageAdapter.setNewData(item.allItems);

        holder.setText(R.id.tv_count, String.format("共%s件", item.getItemsTotalCount()));
        holder.setText(R.id.tv_freight, "");


        TextView tvPrice = holder.getView(R.id.tv_price);
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder("￥");
        stringBuilder.append(StringUtil.getPrice(item.paymentAmount));
        stringBuilder.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(16)), 1, stringBuilder.toString().indexOf("."), Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        tvPrice.setText(stringBuilder);
        tvPrice.setMovementMethod(LinkMovementMethod.getInstance());

        holder.setText(R.id.tv_order_time, "下单时间：" + "");

    }

    private void setDeliveryLabel(ImageView imageView, int type) {
        switch (type) {
            case 1:
                imageView.setImageResource(R.drawable.ic_order_global_shopping);
                break;
            case 2:
                imageView.setImageResource(R.drawable.ic_citywide_delivery);
                break;
            default:
                imageView.setImageResource(R.drawable.ic_order_fast_access);
                break;
        }
    }

    private void setOrderState(TextView textView, int state) {
        switch (state) {
            case 1010: // 待支付
                textView.setText("待付款");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_ed220b));
                break;
            case 1050://待发货
                textView.setText("待发货");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));
                break;
            case 1060: //待收货
                textView.setText("待收货");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));
                break;
            case 1999://已完成
                textView.setText("已完成");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_111314));
                break;
            case 9999:
                textView.setText("已取消");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_111314));
                break;
            default:
                break;
        }
    }

    private OnActionListener onActionListener;

    public void setOnActionListener(OnActionListener onActionListener){
        this.onActionListener = onActionListener;
    }

    interface OnActionListener {
        /**
         * 去支付
         */
        void goPay(OrderListEntity item, int position);

        /**
         * 开票或查看发票
         */
        void goMakeInvoice(OrderListEntity item, int position);

        /**
         * 再次购买
         */
        void buyAgain(OrderListEntity item, int position);

        /**
         * 去评价
         */
        void onCommon(OrderListEntity item, int position);

        /**
         * 取消
         */
        void onCancel(OrderListEntity item, int position);

        void onMore();
    }
}
