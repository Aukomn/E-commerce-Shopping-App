package cn.walmart.app.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.order.fragment.CheckoutBaseFragment;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.utils.PriceUtils;

import java.util.List;

/**
 * ClassName: CouponLayout
 * Description: 优惠券
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class CouponLayout extends LinearLayout {
    private TextView tvChoiceCoupons;
    private TextView tvCouponsPrice;
    private RelativeLayout llChoiceCoupons;
    /**
     * true 表示选择了优惠券 false表示未选择
     */
    private boolean isSelectCoupon = true;


    public CouponLayout(Context context) {
        super(context);
        initView(context);
    }

    public CouponLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public CouponLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_coupons, this);
        tvChoiceCoupons = findViewById(R.id.tv_choice_coupons);
        tvCouponsPrice = findViewById(R.id.tv_coupons_price);
        llChoiceCoupons = findViewById(R.id.ll_choice_coupons);
    }

    /**
     * 优惠券是否扩可用
     */
    private final boolean isAvailable = false;

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    public void setData(double discountAmount, boolean isBestCoupon,int bestCouponSize) {
        tvChoiceCoupons.setVisibility(isBestCoupon ? VISIBLE : GONE);
        tvChoiceCoupons.setText(bestCouponSize > 1 ? getContext().getString(R.string.already_best_coupon_group) : getContext().getString(R.string.already_best_coupon));
        if (discountAmount <= 0) {
            tvCouponsPrice.setText("暂无可用优惠券");
            tvCouponsPrice.setTextColor(Color.parseColor("#888E91"));
            tvChoiceCoupons.setVisibility(GONE);
        } else {
            tvCouponsPrice.setText("-￥" + PriceUtils.zHuan22(discountAmount));
            tvCouponsPrice.setTextColor(Color.parseColor("#FF4050"));
        }
        
        /*if (!isSelectCoupon) {
            //未选择
            tvChoiceCoupons.setVisibility(GONE);
            tvCouponsPrice.setText(allCoupon.getAvailableQuantity() + "张可用");
            tvCouponsPrice.setTextColor(getResources().getColor(R.color.card_red_color));
            return;
        }

        //订单券
        List<CheckoutBean.CouponListBean> orderCoupons = allCoupon.getOrderCoupons();
        if (orderCoupons != null && orderCoupons.size() > 0) {
            //isAvailable字段0不可用，1可用，
            for (CheckoutBean.CouponListBean bean : orderCoupons) {
                if (bean.isAvailable == 1) {
                    isAvailable = true;
                    break;
                }
            }
        }

        //运费券
        if (!isAvailable) {
            List<CheckoutBean.CouponListBean> freightCoupons = allCoupon.getFreightCoupons();
            if (freightCoupons != null && freightCoupons.size() > 0) {
                //isAvailable字段0不可用，1可用，
                for (CheckoutBean.CouponListBean bean : freightCoupons) {
                    if (bean.isAvailable == 1) {
                        isAvailable = true;
                        break;
                    }
                }
            }
        }

        //tempCoupons券
        if (!isAvailable) {
            List<CheckoutBean.CouponListBean> tempCoupons = allCoupon.getTempCoupons();
            if (tempCoupons != null && tempCoupons.size() > 0) {
                //isAvailable字段0不可用，1可用，
                for (CheckoutBean.CouponListBean bean : tempCoupons) {
                    if (bean.isAvailable == 1) {
                        isAvailable = true;
                        break;
                    }
                }
            }
        }

        if (isAvailable) {
            if (allCoupon.getPreferentialPrice() > 0) {
                tvCouponsPrice.setText("-￥" + allCoupon.getPreferentialPrice());
                tvCouponsPrice.setTextColor(getResources().getColor(R.color.card_red_color));
            } else {
                tvCouponsPrice.setText("选择优惠券");
                tvCouponsPrice.setTextColor(getResources().getColor(R.color.color_999999));
            }
        } else {
            tvCouponsPrice.setText("暂无可用");
            tvCouponsPrice.setTextColor(getResources().getColor(R.color.color_999999));
        }

        //运费券
        boolean isContainFreightCoupon = false; //是否包含运费券
        if (allCoupon.getFreightCoupons() != null && !allCoupon.getFreightCoupons().isEmpty()) {
            for (CheckoutBean.CouponListBean freightCoupon : allCoupon.getFreightCoupons()) {
                if (freightCoupon.getCouponDeductionType() == 1 && freightCoupon.getSelected() == 1) {
                    isContainFreightCoupon = true;
                    break;
                }
            }
        }

        if (allCoupon.getSelectedCount() > 0) {
            String result;
            if (isContainFreightCoupon) {
                result = "已选" + allCoupon.getSelectedCount() + "张(含运费券)";
            } else {
                result = "已选" + allCoupon.getSelectedCount() + "张";
            }
            tvChoiceCoupons.setText(result);
            tvChoiceCoupons.setVisibility(VISIBLE);
        } else {
            tvChoiceCoupons.setVisibility(GONE);
        }*/
    }

    /**
     * 设置选择了优惠券的状态
     */
    public void setSelectCouponStatus(boolean selectCoupon) {
        isSelectCoupon = selectCoupon;
    }
}
