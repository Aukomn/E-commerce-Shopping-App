package cn.walmart.app.wemother.search.fragment.adapter;


import com.chad.library.adapter.base.MultipleItemRvAdapter;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemother.search.bean.SearchMultiItem;
import cn.walmart.app.wemother.search.fragment.provider.SearchCountryProvider;
import cn.walmart.app.wemother.search.fragment.provider.SearchGlobalProvider;
import cn.walmart.app.wemother.search.fragment.provider.SearchGroupDiscountProvider;
import cn.walmart.app.wemwidget.BaseViewHolderExt;


/**
 * 作者：lichao
 * 索结果页分类
 */
public class SearchResultListAdapter extends MultipleItemRvAdapter<SearchMultiItem, BaseViewHolderExt> {

    public static final int ITEM_TUAN_YOU_HUI = 3;// 团购优惠
    public static final int ITEM_GLOBAL = 4;// 跨境好物
    public static final int ITEM_COUNTRY = 5;// 全国配送

    private final BaseFragment mFragment;

    public SearchResultListAdapter(BaseFragment mFragment) {
        super(null);
        this.mFragment = mFragment;
        finishInitialize();
    }

    @Override
    protected int getViewType(SearchMultiItem searchMultiItem) {
        int type = searchMultiItem.getItemType();
        return type;
    }

    @Override
    public void registerItemProvider() {
        mProviderDelegate.registerProvider(new SearchGroupDiscountProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchGlobalProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchCountryProvider(mFragment));
    }
}
