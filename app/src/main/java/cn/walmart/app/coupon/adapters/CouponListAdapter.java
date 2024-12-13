package cn.walmart.app.coupon.adapters;


import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.Calendar;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;


public class CouponListAdapter extends BaseQuickAdapter<MyCouponItemBean.DataDTO, BaseViewHolderExt> {

    private String couponType = "";

    public CouponListAdapter(@Nullable List<MyCouponItemBean.DataDTO> data, String couponType) {
        super(R.layout.coupons_list_item, data);
        this.couponType = couponType;
    }


    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MyCouponItemBean.DataDTO item) {

        if (item.getIsInterestCard() == 1) {
            if (TextUtils.isEmpty(item.getInterestCardTag())) {
                //创建SpannableString对象
                SpannableString string = new SpannableString("  " + item.getTitle());
                //创建ImageSpan对象
                ImageSpan imageSpan2 = new ImageSpan(mContext, couponType.equals("-1") ? R.mipmap.coupon_saving_xianshi_h : R.mipmap.coupon_saving_xianshi, DynamicDrawableSpan.ALIGN_CENTER);
                //给SpannableString对象设置ImageSpan
                string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                helper.setText(R.id.tv_coupons_title, string);
                helper.setText(R.id.tv_coupons_title2, string);
            } else {
                //创建SpannableString对象
                SpannableString string = new SpannableString("  " + item.getTitle());
                //创建ImageSpan对象
                ImageSpan imageSpan2 = new ImageSpan(mContext, couponType.equals("-1") ? R.mipmap.coupon_saving_h : R.mipmap.coupon_saving, DynamicDrawableSpan.ALIGN_CENTER);
                //给SpannableString对象设置ImageSpan
                string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                helper.setText(R.id.tv_coupons_title, string);
                helper.setText(R.id.tv_coupons_title2, string);
            }
        } else {
            helper.setText(R.id.tv_coupons_title, item.getTitle());
            helper.setText(R.id.tv_coupons_title2, item.getTitle());
        }
        helper.addOnClickListener(R.id.viewclick12);
        helper.addOnClickListener(R.id.viewclick22);

        helper.setText(R.id.tv_coupons_time2, DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd"));
//        helper.setText(R.id.tv_coupons_face, item.getFaceValue() + "");
//        helper.setText(R.id.tv_coupons_face2, item.getFaceValue() + "");
        AmountUtil.formatCouponAmount(helper.getView(R.id.tv_coupons_face),Double.valueOf(item.getFaceValue()));
        AmountUtil.formatCouponAmount(helper.getView(R.id.tv_coupons_face2),Double.valueOf(item.getFaceValue()));
        if (item.getUseLimit() != 0) {
            helper.setText(R.id.tv_coupons_rule, String.format("满%s可用", item.getUseLimit()));
            helper.setText(R.id.tv_coupons_rule2, String.format("满%s可用", item.getUseLimit()));
            helper.setVisible(R.id.tv_coupons_rule, true);
            helper.setVisible(R.id.tv_coupons_rule2, true);
        } else {
            helper.setVisible(R.id.tv_coupons_rule, false);
            helper.setVisible(R.id.tv_coupons_rule2, false);
        }
        if (item.getAppCanUse() == 1 && item.getStoreCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "APP可用 | 门店可用");
            helper.setText(R.id.tv_coupons_use2, "APP可用 | 门店可用");
        } else if (item.getAppCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "仅APP可用");
            helper.setText(R.id.tv_coupons_use2, "仅APP可用");
        } else if (item.getStoreCanUse() == 1) {
            helper.setText(R.id.tv_coupons_use, "仅门店可用");
            helper.setText(R.id.tv_coupons_use2, "仅门店可用");
        } else {
            helper.setText(R.id.tv_coupons_use, "");
            helper.setText(R.id.tv_coupons_use2, "");
        }
        if (item.getCouponScope() == 2) {
            helper.setText(R.id.tv_coupons_type, "全场券");
            helper.setText(R.id.tv_coupons_type2, "全场券");
        } else if (item.getCouponScope() == 21) {
            helper.setText(R.id.tv_coupons_type, "商品券");
            helper.setText(R.id.tv_coupons_type2, "商品券");
        }


        if (couponType.equals("-1")) {

            helper.setText(R.id.tv_coupons_time, DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd"));

            helper.setGone(R.id.lila1, true);
            helper.setGone(R.id.lila2, false);
            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_guoqi);
            helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_three);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_title, R.color.color_afb4b6);
            helper.setGone(R.id.tv_shiyong, false);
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
            helper.setText(R.id.tv_coupons_time, formatData(item));
            helper.setGone(R.id.lila_guize, true);

            helper.setGone(R.id.tv_shiyong, true);
            helper.setGone(R.id.lila_guize, true);
            helper.setGone(R.id.iv_stat, false);

            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_888E91);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_5c6163);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_111314);

            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_def);


            if (isEffective(item)) {
                helper.setGone(R.id.lila1, false);
                helper.setGone(R.id.lila2, true);
                helper.setText(R.id.tv_tishi2, "未到生效日期");
                helper.setText(R.id.tv_shiyong2, "未生效");
                helper.getView(R.id.viewclick13).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                    }
                });
                helper.getView(R.id.viewclick23).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                    }
                });
                helper.getView(R.id.viewclick1).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                    }
                });
                helper.getView(R.id.viewclick2).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                    }
                });
                helper.setTextColorRes(R.id.tv_shiyong2, R.color.color_c9cdcf);
                helper.setBackgroundRes(R.id.tv_shiyong2, R.drawable.shape_border_c9cdcf2_co_34);
            } else {
                helper.setText(R.id.tv_shiyong, "去使用");
                helper.setText(R.id.tv_shiyong2, "去使用");
                if (item.getUnusableReasons() != null && item.getUnusableReasons().size() > 0) {
                    String unusableReasons = "";
                    for (String str : item.getUnusableReasons()) {
                        unusableReasons += str + ",";
                    }
                    if (!TextUtils.isEmpty(unusableReasons)) {
                        unusableReasons = unusableReasons.substring(0, unusableReasons.length() - 1);
                    }
                    helper.setGone(R.id.lila1, false);
                    helper.setGone(R.id.lila2, true);
                    helper.setText(R.id.tv_tishi2, unusableReasons);
                    helper.setTextColorRes(R.id.tv_shiyong, R.color.color_afb4b6);
                    helper.setTextColorRes(R.id.tv_shiyong2, R.color.color_afb4b6);
                    helper.setBackgroundRes(R.id.tv_shiyong, R.drawable.shape_border_c9cdcf2_co_34);
                    helper.setBackgroundRes(R.id.tv_shiyong2, R.drawable.shape_border_c9cdcf2_co_34);

                    helper.getView(R.id.viewclick13).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                        }
                    });
                    helper.getView(R.id.viewclick23).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                        }
                    });
                    helper.getView(R.id.viewclick1).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                        }
                    });
                    helper.getView(R.id.viewclick2).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                        }
                    });

                } else {
                    helper.setGone(R.id.lila1, true);
                    helper.setGone(R.id.lila2, false);

                    helper.addOnClickListener(R.id.viewclick13);
                    helper.addOnClickListener(R.id.viewclick23);
                    helper.addOnClickListener(R.id.viewclick1);
                    helper.addOnClickListener(R.id.viewclick2);
                    helper.setBackgroundRes(R.id.tv_shiyong, R.drawable.shape_border_red_co_34);
                    helper.setTextColorRes(R.id.tv_shiyong, R.color.color_ed220b);
                    helper.setTextColorRes(R.id.tv_shiyong2, R.color.color_ed220b);
                    helper.setBackgroundRes(R.id.tv_shiyong2, R.drawable.shape_border_red_co_34);
                }
            }

            if (item.getCouponScope() == 2) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_two);
                helper.setBackgroundRes(R.id.tv_coupons_type2, R.drawable.bg_coupon_type_two);
            } else if (item.getCouponScope() == 21) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_one);
                helper.setBackgroundRes(R.id.tv_coupons_type2, R.drawable.bg_coupon_type_one);
            }
            //省钱卡显示
            ImageView iv = helper.getView(R.id.iv_coupons_over);
            ImageView iv2 = helper.getView(R.id.iv_coupons_over2);
            if (item.getIsInterestCard() == 1) {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RoundedCorners roundedCorners2 = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                RequestOptions options2 = RequestOptions.bitmapTransform(roundedCorners2);
                Glide.with(mContext).load(R.mipmap.bg_coupon_saving).apply(options).into(iv);
                Glide.with(mContext).load(R.mipmap.bg_coupon_saving).apply(options2).into(iv2);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face2, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_rule2, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face_pre2, R.color.color_014680);
            } else {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RoundedCorners roundedCorners2 = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                RequestOptions options2 = RequestOptions.bitmapTransform(roundedCorners2);
                Glide.with(mContext).load(R.mipmap.bg_coupon_def).apply(options).into(iv);
                Glide.with(mContext).load(R.mipmap.bg_coupon_def).apply(options2).into(iv2);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face2, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_rule2, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face_pre2, R.color.color_ed220b);
            }
        }
    }

    /**
     * 使用时间：大于72小时显示为“yy.mm.dd-yy.mm.dd”；
     * 小于等于72小时且大于48小时显示为“yy.mm.dd到期”；
     * 小于等于48小时且大于24小时显示为“明天到期”；
     * 小于24小时显示为“仅剩hh:mm:ss”
     */
    private String formatData(MyCouponItemBean.DataDTO item) {
        Calendar now = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        end.setTime(DateUtil.parseTime(item.getEndTime(), "yyyy-MM-dd HH:mm:ss"));
        if (end.before(now)) {
            return DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd");
        }
        long diff = end.getTimeInMillis() - now.getTimeInMillis();
        if (diff > 72 * 60 * 60 * 1000) {
            return DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd");
        }
        if (diff > 48 * 60 * 60 * 1000) {
            return DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd") + "到期";
        }
        if (diff > 24 * 60 * 60 * 1000) {
            return "明天到期";
        }
        return "仅剩" + DateUtil.hasFormatSeconds((int) diff);
    }

    private boolean isEffective(MyCouponItemBean.DataDTO item) {
        Calendar now = Calendar.getInstance();
        Calendar start = Calendar.getInstance();
        if (StringUtil.isEmpty(item.getStartTime())) {
            return false;
        }
        start.setTime(DateUtil.parseTime(item.getStartTime(), "yyyy-MM-dd HH:mm:ss"));
        if (now.before(start)) {
            return true;
        } else {
            return false;
        }
    }


}
