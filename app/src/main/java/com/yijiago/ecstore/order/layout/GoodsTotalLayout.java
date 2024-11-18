package com.yijiago.ecstore.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.WalmartCheckoutBean;
import com.yijiago.ecstore.utils.PriceUtils;

import androidx.annotation.Nullable;

/**
 * ClassName: GoodsTotalLayout
 * Description:商品总额
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class GoodsTotalLayout extends LinearLayout {
    private TextView tvGoodsTotalCount;
    private TextView tvGoodsTotalPrice;
    private LinearLayout llGoodsTotal;

    public GoodsTotalLayout(Context context) {
        super(context);
        initView(context);
    }

    public GoodsTotalLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public GoodsTotalLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_goods_total, this);
        tvGoodsTotalCount = findViewById(R.id.tv_goods_total_count);
        tvGoodsTotalPrice = findViewById(R.id.tv_goods_total_price);
        llGoodsTotal = findViewById(R.id.ll_goods_total);
    }

    /**
     * 设置商品总额数据
     */
    @SuppressLint("DefaultLocale")
    public void setGoodsTotalData(WalmartCheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        //商家支持发票的状态。0：不支持 1:支持
        tvGoodsTotalPrice.setText(PriceUtils.formatPrice(checkoutBean.getTotalAmount()));

        int totalNum = checkoutBean.getTotalNum();
        if (totalNum > 0) {
            //tvGoodsTotalCount.setText(String.format("共计%d件商品", totalNum));
            //tvGoodsTotalCount.setVisibility(VISIBLE);
        } else {
            tvGoodsTotalCount.setVisibility(GONE);
        }
//        if (checkoutBean.getMerchantList() != null && !checkoutBean.getMerchantList().isEmpty()) {
//            int totalNum = checkoutBean.getMerchantList().get(0).getTotalNum();
//            if (totalNum > 0) {
//                tvGoodsTotalCount.setText(String.format("共计%d件商品", totalNum));
//                tvGoodsTotalCount.setVisibility(VISIBLE);
//            } else {
//                tvGoodsTotalCount.setVisibility(GONE);
//            }
//        } else {
//            tvGoodsTotalCount.setVisibility(View.GONE);
//        }
    }
}
