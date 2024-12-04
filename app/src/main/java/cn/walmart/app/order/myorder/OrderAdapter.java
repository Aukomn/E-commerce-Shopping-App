package cn.walmart.app.order.myorder;

import android.content.Context;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.R;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.event.OrderEvent;
import cn.walmart.app.order.myorder.bean.OrderListEntity;
import cn.walmart.app.platform.usercenter.fragment.Invoicing.InvoicingNewFragment;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.timber.TimerWidget;

public class OrderAdapter extends BaseQuickAdapter<OrderListEntity, BaseViewHolder> {
    boolean isshowMore=false;

    public OrderAdapter() {
        super(R.layout.item_order);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, OrderListEntity item) {
        ImageView deliveryLabel = holder.getView(R.id.iv_delivery_type);
        setDeliveryLabel(deliveryLabel, item.extField1+"");
        setOrderState(holder.getView(R.id.tv_order_state), item.orderStatus);
        TextView tv_order_state=holder.getView(R.id.tv_order_state);
        tv_order_state.setText(item.orderStatusStr);
        TimerWidget tw_active_timer=holder.getView(R.id.tw_active_timer);
        TextView btn_LookFP=holder.getView(R.id.btn_LookFP);
        TextView tv_OrderTime=holder.getView(R.id.tv_OrderTime);
        TextView tv_peisongText=holder.getView(R.id.tv_peisongText);
        if(item.orders.size()>0&&!TextUtils.isEmpty(item.orders.get(0).extField2)){
            tv_peisongText.setText("配送单"+item.orders.get(0).extField2);
            tv_peisongText.setVisibility(View.VISIBLE);

        }else {
            tv_peisongText.setVisibility(View.GONE);
        }
        if(item.orderStatus==1010){
            String endTime = item.countDownEndTimeStr+"";
            if (!TextUtils.isEmpty(endTime)) {
                long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);
                Log.d("====EndTimeStr=","=="+longEndTime);
                if(longEndTime - System.currentTimeMillis()<=0){
                    tw_active_timer.setVisibility(View.GONE);

                }else {
                    tw_active_timer.setVisibility(View.VISIBLE);

                }

                tw_active_timer.start(longEndTime - System.currentTimeMillis());

                tw_active_timer.setOnCountdownEndListener(new TimerWidget.OnCountdownEndListener() {
                    @Override
                    public void onEnd(TimerWidget cv) {
                        tw_active_timer.setVisibility(View.GONE);
                        Log.d("====EndTimeStr=","=="+longEndTime);
//                        onActionListener.onCancel(item,holder.getLayoutPosition());
                        EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, item.orderCode));
                    }
                });

            }
        }else {
            tw_active_timer.setVisibility(View.GONE);
        }
        RecyclerView recyclerView = holder.getView(R.id.rv_picture);
//        OrderImageAdapter imageAdapter = new OrderImageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(mContext);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(layoutManager);
//        NoScrollLayoutManager layoutManager = new NoScrollLayoutManager(mContext);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
//        recyclerView.setLayoutManager(layoutManager);
//        recyclerView.setNestedScrollingEnabled(false);
//        recyclerView.setAdapter(imageAdapter);
//        imageAdapter.setNewData(item.allItems);

        TextView tv_yujiTime=holder.getView(R.id.tv_yujiTime);
        if(!TextUtils.isEmpty(item.expectArrivalEndTime)){
            tv_yujiTime.setText("预计 "+item.expectArrivalEndTime+" 送达");
            if(item.orderStatus==1010){
                tv_yujiTime.setVisibility(View.GONE);
            }else {
                tv_yujiTime.setVisibility(View.VISIBLE);
            }
        }else {
            tv_yujiTime.setVisibility(View.GONE);
        }
        TextView tv_ShopNameText=holder.getView(R.id.tv_ShopNameText);
        if(item.allItems.size()==1){
            tv_ShopNameText.setText(""+item.allItems.get(0).productCname);
            tv_ShopNameText.setVisibility(View.VISIBLE);
        }else {
            tv_ShopNameText.setVisibility(View.GONE);

        }
        recyclerView.setAdapter(new BaseRVAdapter(mContext,item.allItems) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.item_order_image;
            }

            @Override
            public void onBind(cn.walmart.app.baseadapter.BaseViewHolder holder2, int position) {
                ImageView imageView = holder2.getView(R.id.imageView);

                if(item.orderSource==19){
                    imageView.setImageResource(R.mipmap.shengqianka_image);
                }else {
                    Glide.with(mContext)
                            .load(item.allItems.get(position).productPicPath)
                            .apply(GlideUtils.circleCrop(8))
                            .into(imageView);
                }
                imageView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onActionListener.onImageClick(holder.getLayoutPosition());
                    }
                });
            }
        });
        holder.setText(R.id.tv_count, String.format("共%s件", item.getItemsTotalCount()));
        holder.setText(R.id.tv_freight, "");

        TextView tvPrice = holder.getView(R.id.tv_price);
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder("￥");
        stringBuilder.append(StringUtil.getPrice(item.paymentAmount));
        stringBuilder.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(16)), 1, stringBuilder.toString().indexOf("."), Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        tvPrice.setText(stringBuilder);
        tvPrice.setMovementMethod(LinkMovementMethod.getInstance());

        holder.setText(R.id.tv_order_time, "下单时间：" +item.orderCreateTimeStr);
        btn_LookFP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onLookInvoiceClick(item);

            }
        });
        //查看发票
        holder.getView(R.id.btn_lookInvoice).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onLookInvoiceClick(item);
            }
        });
        //删除订单
        holder.getView(R.id.btn_remove_order).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onRemoveOrder(item,holder.getLayoutPosition());
            }
        });
        //再次购买
        holder.getView(R.id.btn_buy_again).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.buyAgain(item,holder.getLayoutPosition());
            }
        });

        //开发票
        holder.getView(R.id.btn_make_invoice).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.goMakeInvoice(item,holder.getLayoutPosition());

            }
        });
        //去评价
        holder.getView(R.id.btn_evaluate).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onCommon(item,holder.getLayoutPosition());
            }
        });
        //取消订单
        holder.getView(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onCancel(item,holder.getLayoutPosition());
            }
        });
        //去支付
        holder.getView(R.id.btn_go_pay).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.goPay(item,holder.getLayoutPosition());

            }
        });
        CardView cardview_more=holder.getView(R.id.cardview_more);
        if(item.isSelectMore()){
            cardview_more.setVisibility(View.VISIBLE);
        }else {
            cardview_more.setVisibility(View.GONE);

        }
        holder.getView(R.id.btn_more).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(item.isSelectMore()){
                    item.setSelectMore(false);
                }else {
                    item.setSelectMore(true);
                }
                notifyItemChanged(holder.getLayoutPosition());
            }
        });

        //删除订单
        holder.getView(R.id.tv_shanchudingdan).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onRemoveOrder(item,holder.getLayoutPosition());
            }
        });
        //申请售后
        holder.getView(R.id.tv_shenqingshou).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onSHOrder(item,holder.getLayoutPosition());

            }
        });
        holder.getView(R.id.btn_ShenQSH).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onSHOrder(item,holder.getLayoutPosition());

            }
        });
        //再次开票
        holder.getView(R.id.btn_zaicOpenInvoice).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onOpenInvoiceClick(item);
            }
        });
        holder.getView(R.id.tv_ZaiCiOpen).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onActionListener.onOpenInvoiceClick(item);
            }
        });

//        switch (item.orderStatus) {
//            case 1010: // 待支付
//                holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
//                holder.getView(R.id.btn_buy_again).setVisibility(View.GONE);
//                holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
//                holder.getView(R.id.btn_evaluate).setVisibility(View.GONE);
//                holder.getView(R.id.btn_cancel).setVisibility(View.VISIBLE);
//                holder.getView(R.id.btn_go_pay).setVisibility(View.VISIBLE);
//                break;
//            case 1050://待发货
//                holder.getView(R.id.btn_go_pay).setVisibility(View.GONE);
//                holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
//                holder.getView(R.id.btn_buy_again).setVisibility(View.GONE);
//                holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
//                holder.getView(R.id.btn_evaluate).setVisibility(View.GONE);
//                holder.getView(R.id.btn_cancel).setVisibility(View.VISIBLE);
//                break;
//            case 1060: //待收货
//                holder.getView(R.id.btn_cancel).setVisibility(View.GONE);
//                holder.getView(R.id.btn_go_pay).setVisibility(View.GONE);
//                holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
//                holder.getView(R.id.btn_buy_again).setVisibility(View.GONE);
//                holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
//                holder.getView(R.id.btn_evaluate).setVisibility(View.GONE);
//                break;
//            case 1999://已完成
//                holder.getView(R.id.btn_cancel).setVisibility(View.GONE);
//                holder.getView(R.id.btn_go_pay).setVisibility(View.GONE);
//                holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
//                holder.getView(R.id.btn_evaluate).setVisibility(View.VISIBLE);
//                holder.getView(R.id.btn_make_invoice).setVisibility(View.VISIBLE);
//                holder.getView(R.id.btn_buy_again).setVisibility(View.VISIBLE);
//                holder.getView(R.id.btn_more).setVisibility(View.VISIBLE);
//                break;
//            case 9000://已取消
//                holder.getView(R.id.btn_go_pay).setVisibility(View.GONE);
//                holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
//                holder.getView(R.id.btn_evaluate).setVisibility(View.GONE);
//                holder.getView(R.id.btn_cancel).setVisibility(View.GONE);
//                holder.getView(R.id.btn_remove_order).setVisibility(View.VISIBLE);
//                holder.getView(R.id.btn_buy_again).setVisibility(View.VISIBLE);
//                break;
//            default:
//                break;
//        }

        if(item.operations.canPay.display){
            holder.getView(R.id.btn_go_pay).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_go_pay).setVisibility(View.GONE);
        }
        if(item.orderSource==19){
            tv_OrderTime.setText(item.orderCreateTimeStr);
            tv_OrderTime.setVisibility(View.VISIBLE);
            deliveryLabel.setVisibility(View.INVISIBLE);
            holder.getView(R.id.tv_order_time).setVisibility(View.GONE);
            if(item.orderStatus==1010){
                holder.getView(R.id.btn_go_pay).setVisibility(View.VISIBLE);
            }

        }else {
            tv_OrderTime.setVisibility(View.GONE);
            deliveryLabel.setVisibility(View.VISIBLE);
            holder.getView(R.id.tv_order_time).setVisibility(View.VISIBLE);

        }
        if(item.operations.canCancel.display){
            holder.getView(R.id.btn_cancel).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_cancel).setVisibility(View.GONE);
        }
        if(item.operations.canDelete.display){
            holder.getView(R.id.btn_remove_order).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
        }
        if(item.operations.canRecart.display){
            holder.getView(R.id.btn_buy_again).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_buy_again).setVisibility(View.GONE);
        }
        if(item.operations.canShowInvoice.display){

            holder.getView(R.id.btn_lookInvoice).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_lookInvoice).setVisibility(View.GONE);
        }

        if(item.operations.canImmediatelyEvaluate.display){
            holder.getView(R.id.btn_evaluate).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_evaluate).setVisibility(View.GONE);
        }
//        if(item.operations.canReorderInvoice.display){
//            holder.getView(R.id.btn_zaicOpenInvoice).setVisibility(View.VISIBLE);
//        }else {
//            holder.getView(R.id.btn_zaicOpenInvoice).setVisibility(View.GONE);
//        }
        if(item.operations.canReorderInvoice.display){
            holder.getView(R.id.btn_make_invoice).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
        }
        if(item.operations.canAfterSale.display){//申请售后
            holder.getView(R.id.btn_ShenQSH).setVisibility(View.VISIBLE);
        }else {
            holder.getView(R.id.btn_ShenQSH).setVisibility(View.GONE);
        }

        if(item.orderStatus==1999){
            holder.getView(R.id.btn_ShenQSH).setVisibility(View.GONE);
            holder.getView(R.id.btn_more).setVisibility(View.VISIBLE);
            holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
            holder.getView(R.id.btn_make_invoice).setVisibility(View.VISIBLE);
            if(item.operations.canReorderInvoice.display){
                holder.getView(R.id.tv_ZaiCiOpen).setVisibility(View.VISIBLE);
            }else {
                holder.getView(R.id.tv_ZaiCiOpen).setVisibility(View.GONE);
            }

            if(item.operations.canShowInvoice.display){
                btn_LookFP.setVisibility(View.GONE);
                holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
                holder.getView(R.id.btn_lookInvoice).setVisibility(View.VISIBLE);
            }else {
                btn_LookFP.setVisibility(View.GONE);
            }
            if(item.orderSource==19){
                holder.getView(R.id.btn_more).setVisibility(View.GONE);
                if(item.operations.canDelete.display){
                    holder.getView(R.id.btn_remove_order).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);
                }
                if(item.operations.canReorderInvoice.display){
                    holder.getView(R.id.btn_make_invoice).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
                }
                if(item.operations.canAfterSale.display){//申请售后
                    holder.getView(R.id.btn_ShenQSH).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.btn_ShenQSH).setVisibility(View.GONE);
                }
                if(item.operations.canShowInvoice.display){
                    holder.getView(R.id.btn_lookInvoice).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.btn_lookInvoice).setVisibility(View.GONE);
                }

            }

        }else if(item.orderStatus==1050){
            holder.getView(R.id.btn_make_invoice).setVisibility(View.GONE);
            holder.getView(R.id.btn_ShenQSH).setVisibility(View.GONE);
            holder.getView(R.id.btn_buy_again).setVisibility(View.VISIBLE);

//            holder.getView(R.id.btn_more).setVisibility(View.VISIBLE);
//            holder.getView(R.id.btn_remove_order).setVisibility(View.GONE);

//            if(item.operations.canDelete.display){
//                holder.getView(R.id.tv_shanchudingdan).setVisibility(View.VISIBLE);
//            }else {
//                holder.getView(R.id.tv_shanchudingdan).setVisibility(View.GONE);
//            }

        }else if(item.orderStatus==1060){
            holder.getView(R.id.btn_buy_again).setVisibility(View.GONE);
            holder.getView(R.id.btn_more).setVisibility(View.GONE);
            holder.getView(R.id.btn_ShenQSH).setVisibility(View.GONE);
            if(item.operations.canReorderInvoice.display){
                holder.getView(R.id.tv_ZaiCiOpen).setVisibility(View.VISIBLE);
            }else {
                holder.getView(R.id.tv_ZaiCiOpen).setVisibility(View.GONE);
            }
        }else {

            holder.getView(R.id.btn_more).setVisibility(View.GONE);
        }
    }

    private void setDeliveryLabel(ImageView imageView, String type) {

        switch (type) {//1-极速达 2-准时达 3-全城配
            case "1":
                imageView.setImageResource(R.drawable.ic_order_fast_access);
                break;
            case "2":
                imageView.setImageResource(R.mipmap.mine_half_day_delivery);
                break;
            case "3":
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
//                textView.setText("待付款");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_ed220b));
                break;
            case 1050://待发货
//                textView.setText("待配货");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));

                break;
            case 1060: //待收货
//                textView.setText("待收货");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));
                break;
            case 1999://已完成
//                textView.setText("已完成");
                textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_111314));
                break;
            case 9000:
//                textView.setText("已取消");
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

    public interface OnActionListener {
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
        void onRemoveOrder(OrderListEntity item, int position);
        void onSHOrder(OrderListEntity item, int position);
        void onImageClick(int itempos);
        void onLookInvoiceClick(OrderListEntity item);
        void onOpenInvoiceClick(OrderListEntity item);


        void onMore();
    }
}
