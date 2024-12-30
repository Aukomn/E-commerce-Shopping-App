package cn.walmart.app.wemorder.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.wemother.checkout.bean.CheckoutBean;

/**
 * ClassName: FreightFeeTotalLayout
 * Description: 运费总计
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class FreightFeeTotalLayout extends LinearLayout {
    private TextView tvFreightCount;

    public FreightFeeTotalLayout(Context context) {
        super(context);
        initView(context);
    }

    public FreightFeeTotalLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public FreightFeeTotalLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_freight_count, this);
        tvFreightCount = findViewById(R.id.tv_freight_count);
    }

    /**
     * 设置运费总计数据
     */
    @SuppressLint("SetTextI18n")
    public void setFreightTotalData(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            this.setVisibility(GONE);
            return;
        }
        this.setVisibility(View.VISIBLE);
        if (checkoutBean.getTotalDeliveryFee() > 0) {
            tvFreightCount.setText("+￥" + checkoutBean.getTotalDeliveryFee());
        } else {
            tvFreightCount.setText("+￥0.00");
        }
    }
}
