package cn.walmart.app.platform.search.fragment;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.category.CategoryProductAdapter;
import cn.walmart.app.category.CategoryProductEntity;

public class SearchAdapter extends CategoryProductAdapter {

    public SearchAdapter(List<CategoryProductEntity> data) {
        super(data);
    }

    @Override
    protected void initItemType() {
        addItemType(0, R.layout.search_item_guess_like);
        addItemType(1, R.layout.item_category_product);
    }
}
