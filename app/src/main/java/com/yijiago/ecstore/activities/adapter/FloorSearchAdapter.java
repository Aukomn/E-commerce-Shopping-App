package com.yijiago.ecstore.activities.adapter;

import android.content.Context;
import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.FloorSelectorBean;
import com.yijiago.ecstore.activities.bean.FloorStoreListBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 楼层店铺搜索结果
 */
public class FloorSearchAdapter extends BaseQuickAdapter<FloorStoreListBean.Data, BaseViewHolderExt> {
    private Context mContext;

    public FloorSearchAdapter(Context context, ArrayList<FloorStoreListBean.Data> data) {
        super(R.layout.item_floor_search, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, FloorStoreListBean.Data item) {
        helper.loadGoodsImageWithDefault(R.id.iv_store,mContext,item.getBrandImgUrl());
        helper.setText(R.id.store_name,item.getBrandName());
        helper.setText(R.id.floor_name,item.getFloorDetailCode()+item.getFloorDetailName());
    }

}
