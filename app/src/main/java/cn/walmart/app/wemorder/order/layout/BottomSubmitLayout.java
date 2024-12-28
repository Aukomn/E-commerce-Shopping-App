package cn.walmart.app.wemorder.order.layout;

import android.content.Context;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.StringUtil;

/**
 * ClassName: BottomSubmitLayout
 * Description:订单确认页底部提交
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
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
        tvAlreadyCouponsPrice.setText(PriceUtils.zHuan22(checkoutBean.getTotalSavedAmount()));
        tvTotalAmount.setText(getPrice("¥" + PriceUtils.zHuan22(checkoutBean.getFinalAmount())));
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(24)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(24)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }
}
