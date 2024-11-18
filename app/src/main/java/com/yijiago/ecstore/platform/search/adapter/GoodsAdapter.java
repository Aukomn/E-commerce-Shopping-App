package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GoodsAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {


    public GoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data) {
        super(R.layout.simple_goods_item);

    }


    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getPicUrl());
        holder.setText(R.id.tv_name, bean.getMpName());
        Log.e("rrrrr","bean.getPrice():"+bean.getPrice());
        //价格
        if (bean.getPrice() != 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.tv_price, spanColor.toString());
        } else {
            holder.setText(R.id.tv_price, "");
        }

        //原价
        TextView originPrice = holder.getView(R.id.tv_origin_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setVisible(R.id.tv_origin_price, true);
            holder.setText(R.id.tv_origin_price, "￥" + bean.getOriginalPrice());
        } else {
            holder.setVisible(R.id.tv_origin_price, false);
        }

    }

}
