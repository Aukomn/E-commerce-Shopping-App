package cn.walmart.app.wemcategory.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.FilterEntity;

public class FilterAdapter extends BaseQuickAdapter<FilterEntity.DeliveryDTO, BaseViewHolder> {
    public FilterAdapter() {
        super(R.layout.item_three_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, FilterEntity.DeliveryDTO item) {
        holder.setText(R.id.tv_content, item.deliveryName);
        holder.setChecked(R.id.tv_content, item.isSelected);
    }
}
