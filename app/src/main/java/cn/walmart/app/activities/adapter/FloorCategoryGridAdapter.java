package cn.walmart.app.activities.adapter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.activities.bean.FloorStoreListBean;
import cn.walmart.app.o2ohome.shopdetails.bean.ChildCategoryBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 楼层分类店铺表格展示
 */
public class FloorCategoryGridAdapter extends BaseQuickAdapter<FloorStoreListBean.Data, BaseViewHolderExt> {
    private final Context mContext;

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
