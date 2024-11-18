package com.yijiago.ecstore.platform.goods.adapter;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.blankj.utilcode.util.SizeUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.utils.StringUtil;

public class CouponAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolder> {
    public CouponAdapter() {
        super(R.layout.item_dialog_coupon);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CouponBean item) {
        holder.setText(R.id.tv_coupon_type, "");
        setPrice(holder.getView(R.id.tv_coupon_price), 0);
        holder.setText(R.id.tv_coupon_dec, "");
        holder.setText(R.id.tv_coupon_name, "");
        holder.setText(R.id.tv_coupon_expiry_date, "");
        holder.setText(R.id.tv_coupon_conditions, "");
        setBtnStyle(holder.getView(R.id.btn_action), -1);
        holder.getView(R.id.tv_coupon_rule).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO  优惠券使用规则
            }
        });
        holder.setText(R.id.tv_tips, "");
        holder.setGone(R.id.tv_tips, false);


    }

    private void setPrice(TextView textView, long price) {
        String str = StringUtil.getPrice(price);
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder("￥");
        stringBuilder.append(str);
        stringBuilder.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(18)), 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        textView.setText(stringBuilder);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void setBtnStyle(TextView textView, int type) {
        switch (type) {
            case 0:
                textView.setBackgroundResource(R.drawable.shape_border_red_co_34);
                textView.setText("去使用");
                break;
            case 1:
                textView.setBackgroundResource(R.drawable.shape_border_red_co_34);
                textView.setText("适用商品");
                break;

            default:
                textView.setBackgroundResource(R.drawable.shape_gradient_ed220b_f16e0d_co_34);
                textView.setText("立即领取");
                break;
        }

    }
}
