package cn.walmart.app.order.layout;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.utils.PriceUtils;

import java.util.List;

/**
 * ClassName: PromotionLayout
 * Description: 促销优惠
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class PromotionLayout extends LinearLayout {
    private TextView tvPromotionPrice;
    private LinearLayout llPromotion;

    public PromotionLayout(Context context) {
        super(context);
        initView(context);
    }

    public PromotionLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public PromotionLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_promotion, this);
        tvPromotionPrice = findViewById(R.id.tv_promotion_price);
        llPromotion = findViewById(R.id.ll_promotion);
    }

    /**
     * 设置数据
     */
    public void setData(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        if (checkoutBean.getPromotionSavedAmount() > 0) {
            this.setVisibility(VISIBLE);
            tvPromotionPrice.setText("-￥" + checkoutBean.getPromotionSavedAmount());
        } else {
            tvPromotionPrice.setText("-￥0.00");
            this.setVisibility(GONE);
        }
    }

    /**
     * 设置数据
     */
    public void setData(WalmartCheckoutBean walmartCheckoutBean) {
        if (walmartCheckoutBean == null) {
            return;
        }
        if (walmartCheckoutBean.getHermesAmount() > 0) {
            this.setVisibility(VISIBLE);
            tvPromotionPrice.setText("-￥" + PriceUtils.zHuan22(walmartCheckoutBean.getHermesAmount()));
        } else {
            tvPromotionPrice.setText("-￥0.00");
            this.setVisibility(VISIBLE);
        }
    }
}
