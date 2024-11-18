package com.yijiago.ecstore.order.platform.adapter;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: GoodsListAdapter
 * Description:  商品类表适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.platform.adapter
 * @date 2021/8/9 11:03 AM
 */
public class GoodsListAdapter extends BaseQuickAdapter<CheckoutBean.ProductList, BaseViewHolderExt> {
    private Context mContext;

    public GoodsListAdapter(Context context, @Nullable List<CheckoutBean.ProductList> data) {
        super(R.layout.platform_checkout_goods_item, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.ProductList item) {
        //商品图片
        helper.loadImage(R.id.iv_goods_picture, mContext, item.getPicUrl());

        //原价
        helper.setText(R.id.tv_price, "￥" + item.getPrice());

        //划线价
        helper.setVisible(R.id.tv_price2, item.getOriginalPrice() > item.getPrice());
        helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getOriginalPrice());

        //商品名
        helper.setText(R.id.tv_goods_title, item.getName());

        //数量
        helper.setText(R.id.tv_count, String.format("x%d", item.getNum()));

        //规格
        StringBuilder builderTag = new StringBuilder();
        for (CheckoutBean.PropertyTagBean tag : item.getPropertyTags()) {
            builderTag.append(tag.getName()).append(":").append(tag.getValue()).append(" ");
        }

        if (!TextUtils.isEmpty(item.getCheckProductAttr())) {
            helper.setText(R.id.tv_standards, builderTag.toString() + "," + item.getCheckProductAttr());
        } else {
            helper.setText(R.id.tv_standards, builderTag.toString());
        }

    }
}