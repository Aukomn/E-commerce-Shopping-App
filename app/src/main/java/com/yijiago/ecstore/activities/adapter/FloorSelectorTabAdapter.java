package com.yijiago.ecstore.activities.adapter;

import android.content.Context;
import android.graphics.Color;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.FloorSelectorBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 楼层选择器横板
 */
public class FloorSelectorTabAdapter extends BaseQuickAdapter<FloorSelectorBean.Data, BaseViewHolderExt> {
    private Context mContext;
    private int mKeyWorkPos = -1;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public FloorSelectorTabAdapter(Context context, ArrayList<FloorSelectorBean.Data> data) {
        super(R.layout.floor_nav_selector_tab, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, FloorSelectorBean.Data item) {
        TextView floorItem = helper.getView(R.id.tv_category_name);
        ImageView iv_select_icon = helper.getView(R.id.iv_select_icon);
        floorItem.setText(item.getCode()+item.getName());
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            iv_select_icon.setBackgroundResource(R.mipmap.floor_nav_selector_icon);
            floorItem.setTextColor(Color.parseColor("#FF2942"));
        } else {
            iv_select_icon.setBackgroundResource(R.drawable.bg_transparent);
            floorItem.setTextColor(Color.parseColor("#000000"));
        }
    }

    public void setSelectPos(int pos) {
        this.mKeyWorkPos = pos;
        notifyDataSetChanged();
    }
}
