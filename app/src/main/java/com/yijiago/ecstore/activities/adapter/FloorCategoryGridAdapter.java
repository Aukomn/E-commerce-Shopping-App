package com.yijiago.ecstore.activities.adapter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.FloorStoreListBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 楼层分类店铺表格展示
 */
public class FloorCategoryGridAdapter extends BaseQuickAdapter<FloorStoreListBean.Data, BaseViewHolderExt> {
    private Context mContext;

    public FloorCategoryGridAdapter(Context context, ArrayList<FloorStoreListBean.Data> data) {
        super(R.layout.item_floor_nav_grid, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, FloorStoreListBean.Data item) {
        helper.loadGoodsImageWithDefault(R.id.iv_goods_cover, mContext, item.getBrandImgUrl());
        helper.setText(R.id.tv_name, item.getBrandName());
    }
}
