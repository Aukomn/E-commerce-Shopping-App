package com.yijiago.ecstore.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;

import java.util.List;

/**
 * ClassName: FreightFeeLayout
 * Description: 运费
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class FreightFeeLayout extends LinearLayout {
    private TextView tvFreight;

    public FreightFeeLayout(Context context) {
        super(context);
        initView(context);
    }

    public FreightFeeLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public FreightFeeLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_freight, this);
        tvFreight = findViewById(R.id.tv_freight);
    }

    /**
     * 设置运费数据
     */
    @SuppressLint("SetTextI18n")
    public void setFreightData(CheckoutBean.MerchantList item) {
        if (item == null) {
            this.setVisibility(GONE);
            return;
        }
        double deliveryFee = item.getDeliveryFee();
        if (deliveryFee > 0) {
            tvFreight.setText("+" + deliveryFee);
        } else {
            tvFreight.setText("包邮");
        }
    }
}
