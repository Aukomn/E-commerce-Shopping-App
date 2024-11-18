package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * 作者：张海清
 * 平台优惠券
 */
public class PlatformCouponsAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {

    private boolean hiddenAmount;

    public void setHiddenAmount(boolean hiddenAmount){
        this.hiddenAmount = hiddenAmount;
    }

    public PlatformCouponsAdapter(@Nullable ArrayList<CouponItemBean> data) {
        super(R.layout.item_home_shop_platform_coupon, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
        if(TextUtils.isEmpty(item.getUseRule())){
            helper.setGone(R.id.tv_coupons_des,false);
        }else {
            helper.setGone(R.id.tv_coupons_des,true);
        }
        if (item.getCouponDeductionType() == 1) {//运费券
            helper.setGone(R.id.tv_left,true);
            helper.setText(R.id.tv_coupons_num, doubleTrans(item.getCouponValue()));
            helper.setText(R.id.tv_coupons_des, "运费券");
            helper.setBackgroundRes(R.id.ly_left_bg, R.mipmap.shop_coupon_left_yellow);
            helper.setBackgroundRes(R.id.ly_right_bg, R.mipmap.shop_coupon_right_yellow);
        }else {
            if (item.getHasRandom() == 1) {
                helper.setGone(R.id.tv_sui_ji,true);
                helper.setText(R.id.tv_sui_ji, "随机券");
                helper.setGone(R.id.tv_coupons_num,false);
                helper.setText(R.id.tv_coupons_des, item.getUseRule());
            } else {
                switch (item.getCouponDiscountType()) {//0：金额 1：折扣
                    case 0:
                        helper.setGone(R.id.tv_left,true);
                        helper.setText(R.id.tv_coupons_num, doubleTrans(item.getCouponValue()));
                        helper.setText(R.id.tv_coupons_des, item.getUseRule());
                        break;
                    case 1:
                        helper.setText(R.id.tv_coupons_num, item.getCouponAmount() + "折");
                        helper.setText(R.id.tv_coupons_des, item.getUseRule());
                        break;
                }
            }
        }
        if(hiddenAmount){
            helper.setGone(R.id.tv_left,false);
            helper.setGone(R.id.tv_coupons_num,false);
        }

//        switch (item.getReceiveStatus()) {//领取状态（1. 可领取 2.已领完 3 4.已领取）
//            case 1:
//        helper.setImageResource(R.id.iv_coupon_state, R.mipmap.icon_get_conpous);
//                break;
//            case 3:
//                helper.setImageResource(R.id.iv_coupon_state, R.mipmap.coupones_geted);
//                break;
//            default:
//                helper.setImageResource(R.id.iv_coupon_state, R.mipmap.coupones_no);
//                break;
//        }
        helper.addOnClickListener(R.id.ly_right_bg);
    }

    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }
}

