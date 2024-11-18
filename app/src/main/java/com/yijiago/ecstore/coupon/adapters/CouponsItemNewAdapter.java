package com.yijiago.ecstore.coupon.adapters;

import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.DecimalFormat;
import java.util.List;

/**
 * @author : 李超
 * @version : 1.0
 * @date : 2021/10/21
 * @description : 适配器 - 新优惠券
 */
public class CouponsItemNewAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {

    private String mCouponType;

    public CouponsItemNewAdapter(@Nullable List<CouponItemBean> data, String mCouponType) {
        super(R.layout.get_coupons_list_new_item, data);
        this.mCouponType = mCouponType;
    }


    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
        final String startDate = DateUtil.formatTime(item.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(item.getEndTime(), DateUtil.DateFormatYMdPoint);
        if (item.getCouponDeductionType() == 1) {
            helper.getView(R.id.ll_normal_coupons_holder).setBackgroundResource(R.mipmap.get_coupons_origin_bg);
            helper.setText(R.id.tv_coupons_name, item.getThemeTitle());
        }else {
            helper.getView(R.id.ll_normal_coupons_holder).setBackgroundResource(R.mipmap.get_coupons_red_bg);
            TextView tv_coupons_name = helper.getView(R.id.tv_coupons_name);
            String a = " "+item.getThemeTitle();
            SpannableString spanText = new SpannableString("图"+a);
            Drawable d = mContext.getResources().getDrawable(R.mipmap.coupon_discount_icon);
            //折扣券
            if(item.getCouponDiscountType() == 1){
                d = mContext.getResources().getDrawable(R.mipmap.coupon_discount_icon);
            }
            //余额券
            if(item.getHasLast() == 1){
                d = mContext.getResources().getDrawable(R.mipmap.coupon_balance_icon);
            }
            //金额券
            if(item.getCouponDiscountType() == 0){
                d = mContext.getResources().getDrawable(R.mipmap.coupon_money_icon);
            }
            d.setBounds(0, 0, DisplayUtil.dip2px(mContext, 35), DisplayUtil.dip2px(mContext, 13));
            spanText.setSpan(new ImageSpan(d), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            tv_coupons_name.setText(spanText);
        }
        String storeNames = item.getStoreNames();
        if (null != storeNames && storeNames.split("、").length == 1) {
            helper.setVisible(R.id.tv_coupons_bounds, true);
            helper.setText(R.id.tv_coupons_bounds, storeNames);
        } else {
            helper.setVisible(R.id.tv_coupons_bounds, true);
            helper.setText(R.id.tv_coupons_bounds, "限部分店铺可用");
        }
        if (TextUtils.isEmpty(item.getCouponThreshold())) {
            helper.setGone(R.id.tv_coupons_num_des, false);
        } else {
            helper.setVisible(R.id.tv_coupons_num_des, true);
            helper.setGone(R.id.tv_coupons_bounds, false);
            if ("满0.00元可用".equals(item.getCouponThreshold())) {
                helper.setText(R.id.tv_coupons_num_des, "无门槛");
            } else {
                helper.setText(R.id.tv_coupons_num_des, item.getCouponThreshold());
            }
        }
        if (TextUtils.isEmpty(item.getEffDays())) {
            helper.setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
        } else {
            helper.setText(R.id.tv_coupons_validity, item.getEffDays() + "天内有效");
        }

        helper.setVisible(R.id.deduct_money, true);
        helper.setGone(R.id.deduct_money_unit, false);
        if (item.getHasRandom() == 1) {//随机立减券
            helper.setGone(R.id.deduct_money_company, false)
                    .setGone(R.id.deduct_money, false)
                    .setGone(R.id.deduct_money_unit, false)
                    .setGone(R.id.random_coupon_tv, true)
                    .setText(R.id.random_coupon_tv, "?");
        } else {
            helper.setGone(R.id.random_coupon_tv, false)
                    .setGone(R.id.deduct_money_company, true);
            if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
                helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()))
                        .setGone(R.id.deduct_money, true);;
                //helper.setText(R.id.deduct_money_unit, "元");
            } else {
                double couponValueD = item.getCouponValue() * 10;
                if((couponValueD+"").length() > 4 ){//说明精度有问题
                    String couponValueS = zHuan(couponValueD);
                    helper.setText(R.id.deduct_money, couponValueS);
                }else {
                    helper.setText(R.id.deduct_money, couponValueD + "");
                }

                helper.setText(R.id.deduct_money_unit, "折");
                helper.setGone(R.id.deduct_money_company, false);
                helper.setVisible(R.id.deduct_money_unit, true);
            }
        }
        if ("立即领取".equals(item.getCouponGetState())) {
            helper.setImageResource(R.id.get_coupon, R.mipmap.get_coupon_button);
            helper.getView(R.id.ll_normal_coupons_holder).setAlpha(1f);
        } else if ("已领完".equals(item.getCouponGetState())) {
            helper.setImageResource(R.id.get_coupon, R.mipmap.get_coupon_collected_button);
            helper.getView(R.id.ll_normal_coupons_holder).setAlpha(0.6f);
        } else if ("已领取".equals(item.getCouponGetState())) {
            helper.setImageResource(R.id.get_coupon, R.mipmap.get_coupon_received_button);
            helper.getView(R.id.ll_normal_coupons_holder).setAlpha(0.6f);
        }
        helper.addOnClickListener(R.id.get_coupon);
    }

    /**
     * 优惠券金额保留整数
     */
    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("#.0");
        return df.format(f);

    }

}
