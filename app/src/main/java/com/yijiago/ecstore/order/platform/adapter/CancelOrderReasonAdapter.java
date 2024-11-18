package com.yijiago.ecstore.order.platform.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean.CancelOrderReason;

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
