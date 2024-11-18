package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blankj.utilcode.util.SizeUtils;
import com.yijiago.ecstore.databinding.GoodsTitleNormalNewBinding;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodDetailsCouponAdapter;
import com.yijiago.ecstore.utils.StringUtil;

public class TitleNormalView extends IGoodItemView {

    private GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_TITLE_NORMAL);
    private final GoodsTitleNormalNewBinding binding = GoodsTitleNormalNewBinding.inflate(LayoutInflater.from(getContext()));

    public TitleNormalView(Context context) {
        super(context);
        init(context);
    }

    public TitleNormalView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TitleNormalView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        addView(binding.getRoot());
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        this.data = bean;
        binding.tvPrice.setText(getPrice(bean.price));

        setOriginPrice(bean.originPrice);

        if (!bean.coupons.isEmpty()) {
            binding.llTicket.setVisibility(View.VISIBLE);
            GoodDetailsCouponAdapter mAdapter = new GoodDetailsCouponAdapter();
            LinearLayoutManager manager = new LinearLayoutManager(getContext());
            manager.setOrientation(LinearLayoutManager.HORIZONTAL);
            binding.rvCoupon.setLayoutManager(manager);
            binding.rvCoupon.setAdapter(mAdapter);
            mAdapter.setNewData(bean.coupons);
        }

        binding.tvTitle.setText(bean.branchName);
        binding.tvDesc.setText(bean.goodsDesc);

        binding.tvTax.setOnClickListener(view -> {
            // 查看税收
            CommonDialog.newInstance(getContext())
                    .setTitle("税费")
                    .setContent("税费税费税费税费税费税费税费税费")
                    .show();
        });
        binding.tvCouponMore.setOnClickListener(view -> {
            // 更多优惠券
            CouponDialog.newInstance(getContext())
                    .setData(null)
                    .show();
        });


    }

    private SpannableStringBuilder getPrice(double price) {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder("￥");
        spannableStringBuilder.append(StringUtil.getPrice(price));
        spannableStringBuilder.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(16)), 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        spannableStringBuilder.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(28)), 1, spannableStringBuilder.toString().indexOf("."), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableStringBuilder;
    }

    private void setOriginPrice(double price) {
        binding.tvOriginPrice.setVisibility(price > 0 ? View.VISIBLE : View.GONE);
        StringBuilder builder = new StringBuilder("￥");
        builder.append(StringUtil.getPrice(price));
        binding.tvOriginPrice.setText(builder.toString());
        binding.tvOriginPrice.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG); //下划线
        binding.tvOriginPrice.getPaint().setAntiAlias(true);//抗锯齿
    }

}
