package cn.walmart.app.wemcategory.adapter;

import android.graphics.Typeface;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.FilterEntity;

public class FilterDeliverAdapter extends BaseQuickAdapter<FilterEntity.DeliveryDTO, BaseViewHolder> {

    public FilterDeliverAdapter() {
        super(R.layout.item_filter_deliver_item);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, FilterEntity.DeliveryDTO item) {
        holder.setText(R.id.tv_content, item.deliveryName);
        holder.setChecked(R.id.tv_content, item.isSelected);
        if (item.isSelected) {
            ((TextView) holder.getView(R.id.tv_content)).setTypeface(null, Typeface.BOLD);
        } else {
            ((TextView) holder.getView(R.id.tv_content)).setTypeface(null, Typeface.NORMAL);
        }
    }
}
