package com.yijiago.ecstore.platform.search.fragment.adapter;

import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.SearchResultTypeBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：张海清
 * 店铺搜索结果页分类
 */
public class SearchResultCateAdapter extends BaseQuickAdapter<SearchResultTypeBean, BaseViewHolderExt> {
    //默认为0，选中全部
    private int mKeyWorkPos = 0;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public SearchResultCateAdapter(@Nullable List<SearchResultTypeBean> data) {
        super(R.layout.item_hot_work_recommend, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, SearchResultTypeBean item) {
        TextView tvName = helper.getView(R.id.tv_name);
        tvName.setText(item.getName());
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            tvName.setBackgroundResource(R.drawable.bg_hot_recommend_fff0f1);
            tvName.setTextColor(Color.parseColor("#FF4050"));
            tvName.getPaint().setFakeBoldText(true);
        } else {
            tvName.setTextColor(Color.parseColor("#666666"));
            tvName.setBackgroundResource(R.drawable.bg_hot_recommend_f5f5f5);
            tvName.getPaint().setFakeBoldText(false);
        }
        helper.addOnClickListener(R.id.tv_name);
    }

}
