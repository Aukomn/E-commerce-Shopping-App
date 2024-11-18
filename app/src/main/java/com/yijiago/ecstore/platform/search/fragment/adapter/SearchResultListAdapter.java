package com.yijiago.ecstore.platform.search.fragment.adapter;


import com.chad.library.adapter.base.MultipleItemRvAdapter;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.search.bean.SearchMultiItem;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchCountryProvider;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchGlobalProvider;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchGroupDiscountProvider;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchGroupProvider;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchHomeProvider;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;


/**
 * 作者：lichao
 * 索结果页分类
 */
public class SearchResultListAdapter extends MultipleItemRvAdapter<SearchMultiItem, BaseViewHolderExt> {

    public static final int ITEM_HOME = 1;// 到家
    public static final int ITEM_LIAN_SHEN_TUAN = 2;// 联盛团
    public static final int ITEM_TUAN_YOU_HUI = 3;// 团购优惠
    public static final int ITEM_GLOBAL = 4;// 跨境好物
    public static final int ITEM_COUNTRY = 5;// 全国配送

    private BaseFragment mFragment;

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
        //到家
        mProviderDelegate.registerProvider(new SearchHomeProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchGroupProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchGroupDiscountProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchGlobalProvider(mFragment));
        mProviderDelegate.registerProvider(new SearchCountryProvider(mFragment));
    }
}
