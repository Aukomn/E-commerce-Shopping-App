package cn.walmart.app.wemother.search.adapter;

import android.graphics.Color;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SortAdapter extends BaseQuickAdapter<GoodsSearchBean.SortByList, BaseViewHolderExt> {


    private String sortType;

    public SortAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.SortByList> data) {
        super(R.layout.sort_item);

    }


    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.SortByList bean) {
        if (!TextUtils.isEmpty(sortType) && sortType.equals(bean.getSortTypeCode())) {
            holder.setTextColor(R.id.tv_sort_name, Color.parseColor("#FF4050"));
        } else {
            holder.setTextColor(R.id.tv_sort_name, Color.parseColor("#333333"));
        }
        holder.setText(R.id.tv_sort_name, bean.getSortTypeDesc());
    }

    public void setCurType(String sortType) {
        this.sortType = sortType;
    }
}
