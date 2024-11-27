package cn.walmart.app.category;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;

public class ThreeCategoryPopupAdapter extends BaseQuickAdapter<SecondaryCategoryEntity, BaseViewHolder> {
    public ThreeCategoryPopupAdapter() {
        super(R.layout.item_three_category_poppup);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, SecondaryCategoryEntity item) {
        holder.setText(R.id.tv_content, item.getName());
        holder.setChecked(R.id.tv_content, item.isSelected());
    }
}
