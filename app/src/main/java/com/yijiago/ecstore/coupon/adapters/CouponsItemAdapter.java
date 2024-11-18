package com.yijiago.ecstore.coupon.adapters;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 适配器 - 优惠券
 */
public class CouponsItemAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {

    private String mCouponType;

    public CouponsItemAdapter(@Nullable List<CouponItemBean> data, String mCouponType) {
        super(mCouponType.equals("3") ? R.layout.my_coupons_list_offline_item : R.layout.get_coupons_list_item, data);
        this.mCouponType = mCouponType;
    }


    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
        final String startDate = DateUtil.formatTime(item.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(item.getEndTime(), DateUtil.DateFormatYMdPoint);
        if (mCouponType.equals("3")) {
            setOfflineData(helper, item, startDate, endDate);
        } else {
            if (item.getCouponDeductionType() == 1) {
                setFreightData(helper, item, startDate, endDate);
                return;
            }
            helper.setGone(R.id.ll_normal_coupons_holder, true);
            helper.setGone(R.id.ll_freight_holder, false);
            StateButton get_coupon = helper.getView(R.id.get_coupon);
            get_coupon.setNormalBackgroundColor(item.getCouponColor());
            helper.setVisible(R.id.tv_more_info, true);
            helper.setText(R.id.tv_coupons_name, item.getThemeTitle());
            helper.setVisible(R.id.tv_yue_num, false);
            String storeNames = item.getStoreNames();
            if (null != storeNames && storeNames.split("、").length == 1) {
                helper.setText(R.id.tv_coupons_bounds, storeNames);
            } else {
                helper.setText(R.id.tv_coupons_bounds, "限部分店铺可用");
            }
            if (TextUtils.isEmpty(item.getCouponThreshold())) {
                helper.setVisible(R.id.tv_coupons_num_des, false);
            } else {
                helper.setVisible(R.id.tv_coupons_num_des, true);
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
            helper.setVisible(R.id.deduct_money_unit, true);
            if (item.getHasRandom() == 1) {//随机立减券
                helper.setGone(R.id.deduct_money, false);
                helper.setGone(R.id.deduct_money_unit, false);
            } else {
                if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
                    helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()));
                    helper.setText(R.id.deduct_money_unit, "元");
                } else {
                    helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue() * 10) + "");
                    helper.setText(R.id.deduct_money_unit, "折");
                }
            }
            helper.setText(R.id.get_coupon, item.getCouponGetState());
            helper.addOnClickListener(R.id.tv_more_info, R.id.get_coupon);
        }
    }

    private void setFreightData(BaseViewHolderExt helper, CouponItemBean item, String startDate, String endDate){
        helper.setVisible(R.id.ll_normal_coupons_holder, false);
        helper.setVisible(R.id.ll_freight_holder, true);
        helper.setText(R.id.tv_freight_name, item.getThemeTitle());
        String storeNames = item.getStoreNames();
        if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
            helper.setText(R.id.tv_freight_use_shop, storeNames);
        } else {
            helper.setText(R.id.tv_freight_use_shop, "限部分店铺可用");
        }
        helper.setText(R.id.tv_freight_expair, String.format("%s - %s", startDate, endDate));
        helper.setText(R.id.tv_freight_num, doubleTrans(item.getCouponValue()));
        helper.setText(R.id.tv_freight_unit, "元");
        helper.setText(R.id.get_coupon_yufei, item.getCouponGetState());
        StateButton get_coupon = helper.getView(R.id.get_coupon_yufei);
        get_coupon.setNormalBackgroundColor(item.getCouponColor());
        helper.addOnClickListener(R.id.get_coupon_yufei);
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

    private void setOfflineData(BaseViewHolderExt helper, CouponItemBean item, String startDate, String endDate) {
        StateButton get_coupon = helper.getView(R.id.get_coupon);
        get_coupon.setNormalBackgroundColor(item.getOfflineCouponColor());
        helper.setGone(R.id.tv_coupons_type, false);
        helper.setVisible(R.id.tv_coupons_bounds, false);
        helper.setVisible(R.id.tv_more_info, true);
        helper.setText(R.id.tv_coupons_name, item.getThemeTitle());
        if (TextUtils.isEmpty(item.getEffDays())) {
            helper.setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
        } else {
            helper.setText(R.id.tv_coupons_validity, item.getEffDays() + "天内有效");
        }
        helper.setVisible(R.id.deduct_money, true);
        helper.setVisible(R.id.deduct_money_unit, true);
        if (item.getHasRandom() == 1) {//随机立减券
            helper.setGone(R.id.deduct_money, false);
            helper.setGone(R.id.deduct_money_unit, false);
        } else {
            if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
                helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()));
                helper.setText(R.id.deduct_money_unit, "元");
            } else {
                helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue() * 10) + "");
                helper.setText(R.id.deduct_money_unit, "折");
            }
        }
        if (TextUtils.isEmpty(item.getCouponThreshold())) {
            helper.setVisible(R.id.tv_coupons_num_des, false);
        } else {
            helper.setVisible(R.id.tv_coupons_num_des, true);
            helper.setText(R.id.tv_coupons_num_des, item.getCouponThreshold());
        }

        helper.setText(R.id.get_coupon, item.getCouponGetState());
        helper.addOnClickListener(R.id.get_coupon);
    }
}
