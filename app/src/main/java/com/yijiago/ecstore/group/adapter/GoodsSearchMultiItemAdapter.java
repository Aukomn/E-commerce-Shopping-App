package com.yijiago.ecstore.group.adapter;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.bean.ProductListBean;
import com.yijiago.ecstore.messagecenter.bean.MessageNotifyBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 主要逻辑：
 * 1、通过判断类型区分加载的item布局
 *    推荐商品 SELECTION_GOODS
 *    搜索商品 SEARCH_GOODS
 *
 */
public class GoodsSearchMultiItemAdapter extends BaseMultiItemQuickAdapter<ProductListBean, BaseViewHolderExt> {
    public static final int SELECTION_GOODS = 0;
    public static final int SEARCH_GOODS = 1;
    private Context mContext;
    private BaseFragment mFragment;

    public GoodsSearchMultiItemAdapter(Context context, BaseFragment mFragment) {
        super(null);
        this.mContext = context;
        this.mFragment = mFragment;
        addItemType(SELECTION_GOODS, R.layout.period_selection_goods);
        addItemType(SEARCH_GOODS, R.layout.period_search_goods);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ProductListBean item) {
        switch (item.getItemType()) {
            case SELECTION_GOODS:
                List<GoodsSearchBean.ProductList> selectionProductList = item.getProductList();
                RecyclerView rv_selection_goods = helper.getView(R.id.rv_selection_goods);
                rv_selection_goods.setLayoutManager(new LinearLayoutManager(mContext));
                GoodSearchNewAdapter mSelectionGoodsAdapter = new GoodSearchNewAdapter(mContext, selectionProductList, mFragment);
                if (rv_selection_goods.getItemDecorationCount() == 0) {
                    rv_selection_goods.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                            .sizeResId(R.dimen.dp_15)
                            .colorResId(R.color.color_transparent)
                            .build());
                }
                rv_selection_goods.setAdapter(mSelectionGoodsAdapter);

                break;

            case SEARCH_GOODS:
                List<GoodsSearchBean.ProductList> searchProductList = item.getProductList();
                RecyclerView mContainerRV = helper.getView(R.id.rv_container);
                mContainerRV.setLayoutManager(new LinearLayoutManager(mContext));
                GoodSearchNewAdapter mGoodsAdapter = new GoodSearchNewAdapter(mContext, searchProductList, mFragment);
                if (mContainerRV.getItemDecorationCount() == 0) {
                    mContainerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                            .sizeResId(R.dimen.dp_15)
                            .colorResId(R.color.color_transparent)
                            .build());
                }
                mContainerRV.setAdapter(mGoodsAdapter);

                break;

        }
    }

}
