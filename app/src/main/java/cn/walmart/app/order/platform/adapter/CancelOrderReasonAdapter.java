package cn.walmart.app.order.platform.adapter;

import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.walmart.app.R;
import cn.walmart.app.order.myorder.OrderAdapter;
import cn.walmart.app.order.myorder.bean.OrderListEntity;
import cn.walmart.app.order.platform.bean.CancelOrderReason;

public class CancelOrderReasonAdapter extends BaseQuickAdapter<CancelOrderReason, BaseViewHolder> {
    public CancelOrderReasonAdapter() {
        super(R.layout.item_cancel_order_reason);
    }
    @Override
    protected void convert(@NonNull BaseViewHolder holder, CancelOrderReason item) {
        holder.setText(R.id.tv_content, item.value);
        holder.setChecked(R.id.checkbox, item.isCheck);
    }

}
