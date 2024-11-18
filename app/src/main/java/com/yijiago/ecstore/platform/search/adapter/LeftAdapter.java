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

public class LeftAdapter extends BaseQuickAdapter<GoodsSearchBean.NavCategoryTreeResult, BaseViewHolderExt> {

    OnLeftSelect onLeftSelect;

    public LeftAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.NavCategoryTreeResult> data) {
        super(R.layout.left_item,data);
    }

    public void setOnLeftSelect(OnLeftSelect onLeftSelect) {
        this.onLeftSelect = onLeftSelect;
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holderExt, GoodsSearchBean.NavCategoryTreeResult leftBean) {
        holderExt.setText(R.id.tv_name,leftBean.getName());
        if (leftBean.isSelect()){
            holderExt.setTextColor(R.id.tv_name, Color.parseColor("#FF4050"));
            holderExt.setBackgroundColor(R.id.tv_name, Color.parseColor("#FFFFFF"));
        }else {
            holderExt.setTextColor(R.id.tv_name, Color.parseColor("#333333"));
            holderExt.setBackgroundColor(R.id.tv_name, Color.parseColor("#F1F1F1"));
        }
        holderExt.setOnClickListener(R.id.tv_name, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (GoodsSearchBean.NavCategoryTreeResult datum : getData()) {
                    datum.setSelect(false);
                }
                leftBean.setSelect(true);
                if (onLeftSelect != null)onLeftSelect.onSelect(leftBean);
                notifyDataSetChanged();
            }
        });

    }

    public interface OnLeftSelect{
        void onSelect(GoodsSearchBean.NavCategoryTreeResult leftBean);
    }
}
