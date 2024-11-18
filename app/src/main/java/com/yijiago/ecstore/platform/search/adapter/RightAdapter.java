package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Color;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.LeftBean;
import com.yijiago.ecstore.platform.search.bean.RightBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class RightAdapter extends BaseQuickAdapter<GoodsSearchBean.Children, BaseViewHolderExt> {

    OnRightSelect onRightSelect;

    public RightAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.Children> data) {
        super(R.layout.right_item,data);
    }

    public void setOnRightSelect(OnRightSelect onRightSelect) {
        this.onRightSelect = onRightSelect;
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holderExt, GoodsSearchBean.Children rightBean) {
        if (rightBean.getId() == 0){
            holderExt.setText(R.id.tv_name, rightBean.getName_lan2());
        }else {
            holderExt.setText(R.id.tv_name, rightBean.getName());
        }
        if (rightBean.isSelect()){
            holderExt.setTextColor(R.id.tv_name, Color.parseColor("#FF4050"));
        }else {
            holderExt.setTextColor(R.id.tv_name, Color.parseColor("#333333"));
        }
        holderExt.setOnClickListener(R.id.tv_name, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (GoodsSearchBean.Children datum : getData()) {
                    datum.setSelect(false);
                }
                rightBean.setSelect(true);
                if (onRightSelect != null)onRightSelect.onSelect(rightBean);
                notifyDataSetChanged();
            }
        });

    }

    public interface OnRightSelect{
        void onSelect(GoodsSearchBean.Children leftBean);
    }
}
