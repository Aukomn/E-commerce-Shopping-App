package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * 作者：张海清
 * 左侧类目
 */
public class CategoryAdapter extends BaseQuickAdapter<ChildCategoryBean.DataBean, BaseViewHolderExt> {

    private int mLeftTagSelectPos = 0;

    public CategoryAdapter(@Nullable ArrayList<ChildCategoryBean.DataBean> data) {
        super(R.layout.item_home_category_small, data);
    }

    public int getLeftTagSelectPos() {
        return mLeftTagSelectPos;
    }

    public void setLeftTagSelectPos(int mLeftTagSelectPos) {
        this.mLeftTagSelectPos = mLeftTagSelectPos;
        notifyDataSetChanged();
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ChildCategoryBean.DataBean item) {
        int count = getItemCount();
        if (helper.getLayoutPosition() == mLeftTagSelectPos) {
            helper.setVisible(R.id.select, true)
                    .setTextColor(R.id.tv_name, ContextCompat.getColor(mContext, R.color.color_0787f3));
            if (helper.getLayoutPosition() == 6 || helper.getLayoutPosition() == 0) {
                helper.getView(R.id.ll_root).setBackgroundResource(R.drawable.shape_bg_white_left_top_co_12);
            } else {
                helper.getView(R.id.ll_root).setBackgroundResource(R.color.white);
            }

        } else {
            helper.setVisible(R.id.select, false)
                    .setTextColor(R.id.tv_name, ContextCompat.getColor(mContext, R.color.color_323638));
            helper.getView(R.id.ll_root).setBackgroundColor(Color.TRANSPARENT);
        }

        ImageView iv_mark = helper.getView(R.id.iv_mark);
        if ("特价".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_te_jia_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else if ("直降".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_zhi_jiang_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else if ("折扣".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_zhe_kou_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else if ("满减".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_man_jian_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else if ("推荐".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_tui_jian_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else if ("搜索".equals(item.getName())) {
            iv_mark.setImageResource(R.mipmap.shop_search_icon);
            iv_mark.setVisibility(View.VISIBLE);
        } else {
            helper.setGone(R.id.iv_mark, false);
        }
        helper.setText(R.id.tv_name, item.getName());
    }
}


