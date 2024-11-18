package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.content.Context;
import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：张海清
 * 店铺搜索结果页分类
 */
public class YunShopSearchClassificationAdapter extends BaseQuickAdapter<GoodsSearchBean.NavCategoryTreeResult, BaseViewHolderExt> {
    //默认为0，选中全部
    private int mKeyWorkPos = 0;

    Context mContext;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public YunShopSearchClassificationAdapter(@Nullable List<GoodsSearchBean.NavCategoryTreeResult> data, Context context) {
        super(R.layout.item_hot_work_recommend_icon, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.NavCategoryTreeResult item) {
        TextView tvName = helper.getView(R.id.tv_name);
        RoundedImageView iv_goods_cover = helper.getView(R.id.iv_goods_cover);
        tvName.setText(item.getName());
        if(StringUtil.isEmpty(item.getPictureUrl())){
            iv_goods_cover.setImageResource(R.mipmap.cate_all_pic);
        }else {
            Glide.with(mContext).load(item.getPictureUrl()).into(iv_goods_cover);
        }
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            //tvName.setBackgroundResource(R.drawable.bg_hot_recommend_fff0f1);
            iv_goods_cover.setBorderColor(Color.parseColor("#FF4050"));
            tvName.setTextColor(Color.parseColor("#FF4050"));
            tvName.getPaint().setFakeBoldText(true);
        } else {
            tvName.setTextColor(Color.parseColor("#666666"));
            //tvName.setBackgroundResource(R.drawable.bg_hot_recommend_f5f5f5);
            iv_goods_cover.setBorderColor(Color.parseColor("#00000000"));
            tvName.getPaint().setFakeBoldText(false);
        }
        helper.addOnClickListener(R.id.ll_root);
    }

}
