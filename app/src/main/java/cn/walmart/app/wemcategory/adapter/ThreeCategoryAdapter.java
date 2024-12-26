package cn.walmart.app.wemcategory.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.SecondaryCategoryEntity;


public class ThreeCategoryAdapter extends BaseQuickAdapter<SecondaryCategoryEntity, BaseViewHolder> {
    public ThreeCategoryAdapter() {
        super(R.layout.item_three_category);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, SecondaryCategoryEntity item) {
        holder.setText(R.id.tv_content, item.getName());
        holder.setChecked(R.id.tv_content, item.isSelected());
    }
}
