package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.databinding.ViewGoodRecommendedBinding;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;

public class GoodRecommendedView extends IGoodItemView {
    private GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_RECOMMENDED);
    private ViewGoodRecommendedBinding binding = ViewGoodRecommendedBinding.inflate(LayoutInflater.from(getContext()));

    public GoodRecommendedView(Context context) {
        super(context);
    }

    public GoodRecommendedView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GoodRecommendedView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean data) {

    }
}
