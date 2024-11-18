package com.yijiago.ecstore.coupon.adapters;

import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import com.azhon.appupdate.utils.DensityUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 适配器 - 我的优惠券
 */
public class MyCouponAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {

    private String mCouponType;
    private boolean mCouponHistory = false;
    private String couponStatus;

    public MyCouponAdapter(String couponType, @Nullable List<CouponItemBean> data) {
        super(couponType.equals("3") ? R.layout.my_coupons_list_offline_item : R.layout.my_coupons_list_item, data);
        this.mCouponType = couponType;
    }

    public MyCouponAdapter(String couponStatus, String couponType, @Nullable List<CouponItemBean> data) {
        super(couponType.equals("3") ? R.layout.my_coupons_list_offline_item : R.layout.my_coupons_list_item, data);
        this.mCouponType = couponType;
        this.mCouponHistory = true;
        this.couponStatus = couponStatus;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
        final String startDate = DateUtil.formatTime(item.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(item.getEndTime(), DateUtil.DateFormatYMdPoint);
        if (mCouponType.equals("3")) {
            setOfflineData(helper, item, startDate, endDate);
        } else {
            View view = helper.getView(R.id.fl_root);
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (item.getCouponDeductionType() == 1) {//运费券
                params.height = DensityUtil.dip2px(helper.itemView.getContext(), 96);
                setFreightData(helper, item, startDate, endDate);
            } else {//普通券
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                setNormalCouponsData(helper, item, startDate, endDate);
            }
            view.setLayoutParams(params);
        }
    }

    private void setOfflineData(BaseViewHolderExt helper, CouponItemBean item, String startDate, String endDate) {
        helper.setText(R.id.tv_coupons_name, "             " + item.getThemeTitle())
                .setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
        //couponDiscountType 0：金额 1：折扣  折扣券展示几折
        if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
            helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()) + "");
            helper.setText(R.id.deduct_money_unit, "元");
        } else {
            helper.setText(R.id.deduct_money, PriceUtils.zHuan2(item.getCouponValue() * 10));
            helper.setText(R.id.deduct_money_unit, "折");
        }
        if (TextUtils.isEmpty(item.getCouponThreshold())) {//
            helper.setVisible(R.id.tv_coupons_num_des, false);
        } else {
            helper.setVisible(R.id.tv_coupons_num_des, true);
            if ("满0.00元可用".equals(item.getCouponThreshold())) {
                helper.setText(R.id.tv_coupons_num_des, "无门槛");
            } else {
                helper.setText(R.id.tv_coupons_num_des, item.getCouponThreshold());
            }
        }
        helper.setText(R.id.get_coupon, "去使用");
        if (mCouponHistory) {//历史优惠券
            helper.setVisible(R.id.iv_will_expire, true);
            helper.setVisible(R.id.iv_shade, true);
            helper.addOnClickListener(R.id.iv_shade);
            if (couponStatus.equals("2")) {//已使用
                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupons_used);
            } else {//已过期
                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupon_expair);
            }
        } else {
            //判断是否快过期，如果截止日期小于24小时则显示
            long time = item.getEndTime() - System.currentTimeMillis();
            if (time < 0 || time > 24 * 60 * 60 * 1000) {
                helper.setVisible(R.id.iv_will_expire, false);
            } else {
                helper.setVisible(R.id.iv_will_expire, true);
            }
        }
        helper.addOnClickListener(R.id.tv_more_info, R.id.get_coupon, R.id.fl_root);
    }

    //普通券
    private void setNormalCouponsData(BaseViewHolderExt helper, CouponItemBean item, String startDate, String endDate) {
        helper.setVisible(R.id.ll_normal_coupons_holder, true);
        helper.setVisible(R.id.ll_freight_holder, false);
        helper.setVisible(R.id.tv_more_info, true);
        helper.setText(R.id.tv_coupons_name, "             " + item.getThemeTitle())
                .setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
        helper.setVisible(R.id.tv_yue_num, false);
        helper.setVisible(R.id.tv_coupons_type, true);
        helper.setGone(R.id.get_coupon, false);
        if (mCouponType.equals("2")) {//通用券
            helper.setText(R.id.tv_coupons_type, "通用券");
            helper.setText(R.id.tv_more_info, "查看券码详情");
            if (item.getCouponCode().contains("BALANCE_HG")) {
                helper.setVisible(R.id.tv_yue_num, true);
                helper.setText(R.id.tv_yue_num, "余额:" + doubleTrans(item.getCouponValueNow()) + "元");
            } else {
                helper.setVisible(R.id.tv_yue_num, false);
            }
        } else {
            helper.setGone(R.id.tv_coupons_bounds, true);
            if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_ff4050_r20);
                helper.setText(R.id.tv_coupons_type, "平台券");
                if (item.getPayForVirtual() == 1) {//买单券
                    helper.setText(R.id.tv_coupons_type, "买单券");
                    helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_ae5da1_r20);
                    helper.setGone(R.id.get_coupon, false);
                    helper.setGone(R.id.tv_coupons_bounds, false);
                }
            } else {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_29baae_r20);
                helper.setText(R.id.tv_coupons_type, "店铺券");
            }
            if (item.getHasLast() == 1) {//余额券
                helper.setVisible(R.id.tv_yue_num, true);
                helper.setText(R.id.tv_yue_num, "余额:" + doubleTrans(item.getCouponValueNow()) + "元");
            } else {
                helper.setVisible(R.id.tv_yue_num, false);
            }
            String storeNames = item.getStoreNames();
            if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
                helper.setText(R.id.tv_coupons_bounds, storeNames);
            } else {
                helper.setText(R.id.tv_coupons_bounds, "限部分店铺可用");
            }
        }

        //couponDiscountType 0或99：金额 1：折扣  折扣券展示几折
        if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
            helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()) + "");
            helper.setText(R.id.deduct_money_unit, "元");
        } else {
            helper.setText(R.id.deduct_money, PriceUtils.zHuan2(item.getCouponValue() * 10));
            helper.setText(R.id.deduct_money_unit, "折");
        }
        if (TextUtils.isEmpty(item.getCouponThreshold())) {//
            helper.setVisible(R.id.tv_coupons_num_des, false);
        } else {
            helper.setVisible(R.id.tv_coupons_num_des, true);
            if ("满0.00元可用".equals(item.getCouponThreshold())) {
                helper.setText(R.id.tv_coupons_num_des, "无门槛");
            } else {
                helper.setText(R.id.tv_coupons_num_des, item.getCouponThreshold());
            }
        }
        if (mCouponHistory) {//历史优惠券
            helper.setVisible(R.id.iv_will_expire, true);
            helper.setVisible(R.id.iv_shade, true);
            helper.addOnClickListener(R.id.iv_shade);
            if (couponStatus.equals("2")) {//已使用
                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupons_used);
            } else {//已过期
                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupon_expair);
            }
        } else {
            //判断是否快过期，如果截止日期小于24小时则显示
            long time = item.getEndTime() - System.currentTimeMillis();
            if (time < 0 || time > 24 * 60 * 60 * 1000) {
                helper.setVisible(R.id.iv_will_expire, false);
            } else {
                helper.setVisible(R.id.iv_will_expire, true);
            }
        }

        helper.addOnClickListener(R.id.tv_more_info, R.id.get_coupon, R.id.fl_root);
    }

    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    private void setFreightData(BaseViewHolderExt helper, CouponItemBean item, String startDate, String endDate) {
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
        helper.setText(R.id.tv_freight_num, doubleTrans(item.getCouponValue()) + "");
        helper.setText(R.id.tv_freight_unit, "元");
        helper.addOnClickListener(R.id.get_coupon_yufei);
        helper.setGone(R.id.get_coupon_yufei, false);

        if (mCouponHistory) {//历史优惠券
            helper.setVisible(R.id.iv_will_expire_feight, true);
            helper.setVisible(R.id.iv_shade, true);
            helper.addOnClickListener(R.id.iv_shade);
            if (couponStatus.equals("2")) {//已使用
                helper.setImageResource(R.id.iv_will_expire_feight, R.mipmap.icon_coupons_used);
            } else {//已过期
                helper.setImageResource(R.id.iv_will_expire_feight, R.mipmap.icon_coupon_expair);
            }
        } else {
            //判断是否快过期，如果截止日期小于24小时则显示
            long time = item.getEndTime() - System.currentTimeMillis();
            if (time < 0 || time > 24 * 60 * 60 * 1000) {
                helper.setVisible(R.id.iv_will_expire_feight, false);
            } else {
                helper.setVisible(R.id.iv_will_expire_feight, true);
            }
        }
    }
}
