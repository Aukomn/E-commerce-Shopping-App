package com.yijiago.ecstore.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.WalmartCheckoutBean;
import com.yijiago.ecstore.utils.PriceUtils;

import java.util.List;

/**
 * ClassName: DistributionFeeLayout
 * Description: 配送费
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class DistributeFeeLayout extends LinearLayout {
    private LinearLayout llDistributeFee;
    private TextView tvDistributeFee;
    private TextView tvDistributeFeeTip;


    public DistributeFeeLayout(Context context) {
        super(context);
        initView(context);
    }

    public DistributeFeeLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public DistributeFeeLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_distribute_fee, this);
        llDistributeFee = findViewById(R.id.ll_distribute_fee);
        tvDistributeFee = findViewById(R.id.tv_distribute_fee);
        tvDistributeFeeTip = findViewById(R.id.tv_distribute_fee_tip);
    }

    /**
     * 设置配送费数据
     */
    @SuppressLint("SetTextI18n")
    public void setDistributeData(WalmartCheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            this.setVisibility(GONE);
            return;
        }

        double freightAmount = checkoutBean.getFreightAmount();

        Log.v("dsddsdd","=="+freightAmount);

        if (freightAmount <= 0) {
            tvDistributeFee.setText("免配送费");
        } else {
            tvDistributeFee.setText("￥" + freightAmount);
        }

        /*List<CheckoutBean.ExpenseList> expenseList = checkoutBean.getExpenseList();
        CheckoutBean.ExpenseList tempBean = null;
        for (CheckoutBean.ExpenseList bean : expenseList) {
            if ("运费".equals(bean.getLabel())) {
                tempBean = bean;
                break;
            }
        }

        //设置运费
        if (tempBean != null) {
            if (!TextUtils.isEmpty(tempBean.getValue()) && Double.parseDouble(tempBean.getValue()) <= 0) {
                this.setVisibility(View.VISIBLE);
                tvDistributeFee.setText("免配送费");
            } else {
                this.setVisibility(View.VISIBLE);
                tvDistributeFee.setText(tempBean.getOperator() + "￥" + tempBean.getValue());
            }
        } else {
            this.setVisibility(View.GONE);
        }

        //超重克数
        double totalWeight = 0;
        List<CheckoutBean.MerchantList> merchantList = checkoutBean.getMerchantList();
        if (merchantList != null && !merchantList.isEmpty()) {
            totalWeight = checkoutBean.getMerchantList().get(0).getTotalWeight();
        }

        //超重值
        double grossWeightOutFee = 0;

        //超距值
        double distanceOutFee = 0;
        List<CheckoutBean.DeliveryModeListBean> deliveryModeList = checkoutBean.getMerchantDeliveryModeList();
        if (deliveryModeList != null && !deliveryModeList.isEmpty()) {
            for (CheckoutBean.DeliveryModeListEntity entity : deliveryModeList.get(0).getDeliveryModeList()) {
                //超重
                if (entity.getGrossWeightOutFee() > 0) {
                    grossWeightOutFee = entity.getGrossWeightOutFee();
                }

                //超距
                if (entity.getDistanceOutFee() > 0) {
                    distanceOutFee = entity.getDistanceOutFee();
                }
            }
        }

        if (grossWeightOutFee > 0 && distanceOutFee > 0) {
            //同时超重 超距
            tvDistributeFeeTip.setVisibility(View.VISIBLE);
            tvDistributeFeeTip.setText("订单商品总重" + (totalWeight / 1000) + "kg，因订单超重配送费上调"
                    + grossWeightOutFee + "元;由于商家距离较远，配送费上调" + distanceOutFee + "元");
        } else if (grossWeightOutFee > 0) {
            //超重
            tvDistributeFeeTip.setVisibility(View.VISIBLE);
            tvDistributeFeeTip.setText("订单商品总重" + (totalWeight / 1000) + "kg，因订单超重配送费上调" + grossWeightOutFee + "元");
        } else if (distanceOutFee > 0) {
            //超距
            tvDistributeFeeTip.setVisibility(View.VISIBLE);
            tvDistributeFeeTip.setText("由于商家距离较远，配送费上调" + distanceOutFee + "元");
        } else {
            tvDistributeFeeTip.setVisibility(View.GONE);
        }*/
    }
}
