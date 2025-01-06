package cn.walmart.app.wemother.coupon.adapter;


import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.MyCouponItemBean;
import cn.walmart.app.wemutil.AmountUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;


public class CouponListAdapter extends BaseQuickAdapter<MyCouponItemBean.DataDTO, BaseViewHolderExt> {

    private String couponType = "";

    public CouponListAdapter(@Nullable List<MyCouponItemBean.DataDTO> data, String couponType) {
        super(R.layout.wem_coupons_list_item, data);
        this.couponType = couponType;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MyCouponItemBean.DataDTO item) {

        if (item.getIsInterestCard() == 1) {
            helper.setGone(R.id.llCoupon1, true);
            helper.setGone(R.id.tvCouponHead1, true);
            if (TextUtils.isEmpty(item.getInterestCardTag())) {
                helper.setGone(R.id.tvCouponName1, false);
                helper.setBackgroundRes(R.id.tvCouponHead1, couponType.equals("-1") ? R.mipmap.coupon_saving_h : R.mipmap.coupon_saving_b);
            } else {
                helper.setGone(R.id.tvCouponName1, true);
                helper.setBackgroundRes(R.id.tvCouponHead1, couponType.equals("-1") ? R.mipmap.coupon_saving_xianshi_h : R.mipmap.coupon_saving_xianshi);
                helper.setText(R.id.tvCouponName1, item.getInterestCardTag());
            }
        } else {
            helper.setGone(R.id.llCoupon1, false);
        }
        helper.setText(R.id.tv_coupons_title, item.getTitle());
        helper.addOnClickListener(R.id.viewclick12);

        TextView tv_coupons_face = helper.getView(R.id.tv_coupons_face);
        tv_coupons_face.setTypeface(OtfUtil.getBogleBold());
        AmountUtil.formatCouponAmount(tv_coupons_face, Double.valueOf(item.getFaceValue()));
        if (!TextUtils.isEmpty(item.getUseLimit()) && !item.getUseLimit().equals("0")) {
            helper.setText(R.id.tv_coupons_rule, String.format("满%s可用", item.getUseLimit()));
            helper.setVisible(R.id.tv_coupons_rule, true);
        } else {
            helper.setVisible(R.id.tv_coupons_rule, false);
        }
        if (item.getAppCanUse() == 1 && item.getStoreCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "APP可用 | 门店可用");
        } else if (item.getAppCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "仅APP可用");
        } else if (item.getStoreCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "仅门店可用");
        } else {
            helper.setText(R.id.tv_coupons_use, "");
        }
        if (item.getCouponScope() == 2) {
            helper.setText(R.id.tv_coupons_type, "全场券");
        } else if (item.getCouponScope() == 21) {
            helper.setText(R.id.tv_coupons_type, "商品券");
        }

        if (couponType.equals("-1")) {
            helper.setBackgroundRes(R.id.llCoupon1, R.drawable.bg_goods_coupon_info_f3f5f6);
            helper.setText(R.id.tv_coupons_time, DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd"));
//            helper.setImageDrawable(R.id.iv_coupons_over, ContextCompat.getDrawable(Objects.requireNonNull(mContext), R.drawable.ic_goods_coupon_card_bg));
            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_guoqi);
            helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_three);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_title, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tvCouponName1, R.color.color_afb4b6);
            helper.setVisible(R.id.tv_shiyong, false);
            helper.setGone(R.id.lila_guize, false);
            if (item.getCouponUsageStatus() == 20) {
                helper.setGone(R.id.iv_stat, true);
                helper.setImageResource(R.id.iv_stat, R.mipmap.coupon_used_logo);
            } else if (item.getCouponUsageStatus() == 40) {
                helper.setGone(R.id.iv_stat, true);
                helper.setImageResource(R.id.iv_stat, R.mipmap.coupon_guoqi_logo);
            } else {
                helper.setGone(R.id.iv_stat, false);
            }
        } else {
            helper.setBackgroundRes(R.id.llCoupon1, R.drawable.wem_bg_goods_coupon_info);
            helper.setText(R.id.tv_coupons_time, DateUtil.formatData(item.getStartTime(), item.getEndTime()));
            helper.setGone(R.id.lila_guize, true);

            helper.setVisible(R.id.tv_shiyong, true);
            helper.setGone(R.id.lila_guize, true);
            helper.setGone(R.id.iv_stat, false);

            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_888E91);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_5c6163);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_111314);

            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.wem_bg_coupon_def);

            helper.setBackgroundRes(R.id.tv_shiyong, R.drawable.wem_shape_border_red_co_34);
            helper.setTextColorRes(R.id.tv_shiyong, R.color.color_ed220b);
            if (DateUtil.isEffective(item.getStartTime())) {
                helper.setGone(R.id.tv_tishi1, true);
                helper.setText(R.id.tv_tishi1, "未到生效日期");
                helper.setText(R.id.tv_shiyong, "适用商品");
                helper.setImageResource(R.id.iv_middle, R.mipmap.icon_coupon_cut_line);
            } else {
                helper.setGone(R.id.tv_tishi1, true);
                helper.setImageResource(R.id.iv_middle, R.mipmap.icon_coupon_cut_line);
                if (item.getUnusableReasons() != null && item.getUnusableReasons().size() > 0) {
                    helper.setText(R.id.tv_shiyong, "适用商品");

                    String unusableReasons = "";
                    for (String str : item.getUnusableReasons()) {
                        unusableReasons += str + ",";
                    }
                    if (!TextUtils.isEmpty(unusableReasons)) {
                        unusableReasons = unusableReasons.substring(0, unusableReasons.length() - 1);
                    }
                    helper.setText(R.id.tv_tishi1, unusableReasons);
                } else {
                    helper.setGone(R.id.tv_tishi1, false);
                    helper.setImageResource(R.id.iv_middle, R.mipmap.icon_coupon_cut_line_bottom);
                    helper.setText(R.id.tv_shiyong, "去使用");
                }
            }
            helper.addOnClickListener(R.id.viewclick13);
            helper.addOnClickListener(R.id.viewclick1);

            if (item.getCouponScope() == 2) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_two);
            } else if (item.getCouponScope() == 21) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.wem_bg_coupon_type_one);
            }
            //省钱卡显示
            if (item.getIsInterestCard() == 1) {
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_014680);

                helper.setImageDrawable(R.id.iv_coupons_over, ContextCompat.getDrawable(Objects.requireNonNull(mContext), R.drawable.ic_goods_coupon_card_bg));
            } else {
                helper.setImageDrawable(R.id.iv_coupons_over, ContextCompat.getDrawable(Objects.requireNonNull(mContext), R.drawable.ic_goods_coupon_normal_bg));
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_ed220b);
            }
        }
    }
}