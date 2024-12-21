package cn.walmart.app.order.layout;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.order.platform.bean2.CheckoutBean;

/**
 * ClassName: OrderNotesLayout
 * Description: 订单备注
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class OrderRemarksLayout extends LinearLayout {

    public OrderRemarksLayout(Context context) {
        super(context);
        initView(context);
    }

    public OrderRemarksLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public OrderRemarksLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_order_notes, this);
    }
}
