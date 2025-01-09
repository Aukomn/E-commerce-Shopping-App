package cn.walmart.app.wemusercenter.usercenter.callback;

import androidx.recyclerview.widget.DiffUtil;

import java.util.List;

import cn.walmart.app.wemcategory.model.CategoryProductEntity;

public class MyDiffCallback extends DiffUtil.Callback{
    private final List<CategoryProductEntity> oldItems;
    private final List<CategoryProductEntity> newItems;

    public MyDiffCallback(List<CategoryProductEntity> oldItems, List<CategoryProductEntity> newItems) {
        this.oldItems = oldItems;
        this.newItems = newItems;
    }

    @Override
    public int getOldListSize() {
        return oldItems.size();
    }

    @Override
    public int getNewListSize() {
        return newItems.size();
    }

    @Override
    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
        return oldItems.get(oldItemPosition).mpId.equals(newItems.get(newItemPosition).mpId)&&String.valueOf(oldItems.get(oldItemPosition).quantityInCart).equals(String.valueOf(newItems.get(newItemPosition).quantityInCart));

    }

    @Override
    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
        return oldItems.get(oldItemPosition).mpId.equals(newItems.get(newItemPosition).mpId)&&String.valueOf(oldItems.get(oldItemPosition).quantityInCart).equals(String.valueOf(newItems.get(newItemPosition).quantityInCart));
    }
}
