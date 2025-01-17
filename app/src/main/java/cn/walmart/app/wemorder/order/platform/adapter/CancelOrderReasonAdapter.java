package cn.walmart.app.wemorder.order.platform.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.platform.bean.CancelOrderReason;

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
