package cn.walmart.app.coupon.adapters;


import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.widget.ImageView;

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
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;


public class CouponListAdapter extends BaseQuickAdapter<MyCouponItemBean.DataDTO, BaseViewHolderExt> {

    private String couponType = "";

    public CouponListAdapter(@Nullable List<MyCouponItemBean.DataDTO> data, String couponType) {
        super(R.layout.coupons_list_item, data);
        this.couponType = couponType;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MyCouponItemBean.DataDTO item) {

        SpannableString spannableString = new SpannableString(item.getTitle());
        Drawable drawable = mContext.getResources().getDrawable(R.mipmap.coupon_saving);
        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
        spannableString.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

        helper.setText(R.id.tv_coupons_title, spannableString);
        helper.setText(R.id.tv_coupons_time, formatData(item));
        helper.setText(R.id.tv_coupons_face, item.getFaceValue() + "");
        if (item.getUseLimit() != 0) {
            helper.setText(R.id.tv_coupons_rule, String.format("满%s可用", item.getUseLimit()));
            helper.setVisible(R.id.tv_coupons_rule, false);
        } else {
            helper.setVisible(R.id.tv_coupons_rule, true);
        }
        if (item.getAppCanUse() == 0 && item.getStoreCanUse() == 0) {
            helper.setText(R.id.tv_coupons_use, "APP可用 | 门店可用");
        } else if (item.getAppCanUse() == 0) {
            helper.setText(R.id.tv_coupons_use, "APP可用");
        } else if (item.getStoreCanUse() == 0) {
            helper.setText(R.id.tv_coupons_use, "门店可用");
        } else {
            helper.setText(R.id.tv_coupons_use, "");
        }
        if (item.getCouponScope() == 2) {
            helper.setText(R.id.tv_coupons_type, "全场券");
        } else if (item.getCouponScope() == 21) {
            helper.setText(R.id.tv_coupons_type, "商品券");
        }



        if (couponType.equals("-1")) {
            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_guoqi);
            helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_three);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_afb4b6);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_afb4b6);
            helper.setGone(R.id.tv_shiyong,false);
            helper.setGone(R.id.lila_guize,false);
        } else {
            helper.setGone(R.id.tv_shiyong,true);
            helper.setGone(R.id.lila_guize,true);

            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_888E91);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_5c6163);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_111314);

            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_def);

            if (item.getCouponScope() == 2) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_two);
            } else if (item.getCouponScope() == 21) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_one);
            }
            //省钱卡显示
            ImageView iv = helper.getView(R.id.iv_coupons_over);
            boolean savingCard = false;
            if (savingCard) {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                Glide.with(mContext).load(R.mipmap.bg_coupon_saving).apply(options).into(iv);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_014680);
            } else {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                Glide.with(mContext).load(R.mipmap.bg_coupon_def).apply(options).into(iv);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_ed220b);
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
        now.setTime(DateUtil.parseTime(item.getStartTime(), "yyyy-MM-dd HH:mm:ss"));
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
        return "仅剩";
    }


}
