package com.yijiago.ecstore.activities.adapter;

import android.content.Context;
import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.FloorSelectorBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 楼层选择器
 */
public class FloorSelectorAdapter extends BaseQuickAdapter<FloorSelectorBean.Data, BaseViewHolderExt> {
    private Context mContext;
    private int mKeyWorkPos = -1;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public FloorSelectorAdapter(Context context, ArrayList<FloorSelectorBean.Data> data) {
        super(R.layout.item_floor_selector, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, FloorSelectorBean.Data item) {
        TextView floorItem = helper.getView(R.id.floor_item);
        floorItem.setText(item.getCode());
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            floorItem.setBackgroundResource(R.mipmap.floor_nav_selector_clicked);
            floorItem.setTextColor(Color.parseColor("#FFFFFF"));
        } else {
            floorItem.setBackgroundResource(R.drawable.bg_transparent);
            floorItem.setTextColor(Color.parseColor("#222222"));
        }
    }

    public void setSelectPos(int pos) {
        this.mKeyWorkPos = pos;
        notifyDataSetChanged();
    }
}
