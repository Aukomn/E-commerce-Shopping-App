package com.yijiago.ecstore.order.layout;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.WalmartCheckoutBean;
import com.yijiago.ecstore.utils.PriceUtils;

/**
 * ClassName: BottomSubmitLayout
 * Description:订单确认页底部提交
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class BottomSubmitLayout extends LinearLayout {

    private TextView tvTotalAmount;
    private TextView tvAlreadyCouponsPrice;
    private LinearLayout llAlreadyCoupons;

    public BottomSubmitLayout(Context context) {
        super(context);
        initView(context);
    }

    public BottomSubmitLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public BottomSubmitLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_bottom_submit, this);
        tvTotalAmount = findViewById(R.id.tv_total_amount);
        tvAlreadyCouponsPrice = findViewById(R.id.tv_already_coupons_price);
        llAlreadyCoupons = findViewById(R.id.ll_already_coupons);
    }

    /**
     * 设置底部总价格数据
     */
    public void setBottomPriceData(WalmartCheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        llAlreadyCoupons.setVisibility(checkoutBean.getTotalSavedAmount() > 0 ? View.VISIBLE : View.GONE);
        tvAlreadyCouponsPrice.setText("￥" + checkoutBean.getTotalSavedAmount());
        tvTotalAmount.setText(PriceUtils.formatPrice(checkoutBean.getFinalAmount())+"");
    }
}
