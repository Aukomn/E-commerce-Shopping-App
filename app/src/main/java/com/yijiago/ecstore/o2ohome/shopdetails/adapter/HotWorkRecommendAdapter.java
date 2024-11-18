package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * 作者：张海清
 * 商品列表三级类目
 */
public class HotWorkRecommendAdapter extends BaseQuickAdapter<ChildCategoryBean.DataBean, BaseViewHolderExt> {
    //三级类目id选中位置，默认为-1
    private int mKeyWorkPos = -1;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public HotWorkRecommendAdapter(boolean cuXiao, @Nullable ArrayList<ChildCategoryBean.DataBean> data) {
        super(R.layout.item_hot_work_recommend, data);
        if (cuXiao) mKeyWorkPos = 0;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ChildCategoryBean.DataBean item) {
        TextView tvName = helper.getView(R.id.tv_name);
        tvName.setText(item.getName());
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            tvName.setBackgroundResource(R.drawable.bg_hot_recommend_fff0f1);
            tvName.setTextColor(Color.parseColor("#FF4050"));
            tvName.getPaint().setFakeBoldText(true);
        } else {
            tvName.setBackgroundResource(R.drawable.bg_hot_recommend_f5f5f5);
            tvName.setTextColor(Color.parseColor("#333333"));
            tvName.getPaint().setFakeBoldText(false);
        }
        helper.addOnClickListener(R.id.tv_name);
    }

    public void resetData(boolean cuXiao, ArrayList<ChildCategoryBean.DataBean> data) {
        if (cuXiao) mKeyWorkPos = 0;
        setNewData(data);
    }

    public void setSelectPos(int pos) {
        this.mKeyWorkPos = pos;
        notifyDataSetChanged();
    }
}
