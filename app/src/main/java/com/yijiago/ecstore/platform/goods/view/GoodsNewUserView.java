package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.databinding.ViewGoodsNewUserBinding;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.utils.StringUtil;


public class GoodsNewUserView extends IGoodItemView {
    private ViewGoodsNewUserBinding binding;
    private GoodsDetailBean bean = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_NEW_USER);

    public GoodsNewUserView(Context context) {
        super(context);
        init(context);
    }

    public GoodsNewUserView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsNewUserView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = ViewGoodsNewUserBinding.inflate(LayoutInflater.from(context));
        addView(binding.getRoot());
    }

    @Override
    public GoodsDetailBean getData() {
        return bean;
    }

    @Override
    public void setData(GoodsDetailBean data) {
        this.bean = data;
        SpannableStringBuilder spannable = new SpannableStringBuilder("¥");
        spannable.append(StringUtil.getPrice(bean.price));
        spannable.setSpan(new AbsoluteSizeSpan(16), 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        spannable.setSpan(new AbsoluteSizeSpan(28), 1, spannable.toString().indexOf("."), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.tvPrice.setText(spannable);
        binding.tvPrice.setMovementMethod(LinkMovementMethod.getInstance());
        StringBuilder originSB = new StringBuilder("¥");
        originSB.append(StringUtil.getPrice(bean.originPrice));
        binding.tvOldPrice.setText(originSB);
        binding.tvName.setText(bean.branchName);
        binding.tvDec.setText(bean.goodsDesc);
    }
}
