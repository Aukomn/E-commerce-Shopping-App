package com.yijiago.ecstore.group.adapter;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * 作者：张海清
 * 左侧类目
 */
public class GoodsCategoryAdapter extends BaseQuickAdapter<GoodsSearchBean.NavCategoryTreeResult, BaseViewHolderExt> {

    private int mLeftTagSelectPos = 0;

    public GoodsCategoryAdapter(@Nullable List<GoodsSearchBean.NavCategoryTreeResult> data) {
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
    protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.NavCategoryTreeResult item) {
        int count = getItemCount();
        if (helper.getAdapterPosition() == mLeftTagSelectPos) {
            helper.setVisible(R.id.select, true)
                    .setTextColor(R.id.tv_name, Color.parseColor("#FF4050"));
            helper.getView(R.id.ll_root).setBackgroundResource(R.drawable.bg_ffffff_r8);
        } else {
            helper.setVisible(R.id.select, false)
                    .setTextColor(R.id.tv_name, Color.parseColor("#cc222222"));
            helper.getView(R.id.ll_root).setBackgroundColor(Color.TRANSPARENT);
        }
        helper.setText(R.id.tv_name, item.getName());
    }
}


