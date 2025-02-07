package cn.walmart.app.home.decoration.adapter;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

/**
 * 优惠券组件的的子adapter--一行单个的优惠券adapter
 */
public class CouponWidget1Adapter extends BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt>  {
    public CouponWidget1Adapter(@Nullable List<CouponInfo.CouponItem> data) {
        super(R.layout.fragment_new_user_single_coupon_item,data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt baseViewHolderExt, CouponInfo.CouponItem listObj) {
        if (listObj.getCouponStatus() == 1) {  //  未领取
            baseViewHolderExt.setText(R.id.tv_coupon_receive, "立即领取");
        } else if (listObj.getCouponStatus() == 2) {
            baseViewHolderExt.setText(R.id.tv_coupon_receive, "去使用");
        }
        TextView tvFaceValue = baseViewHolderExt.getView(R.id.tv_coupons_amount);
        tvFaceValue.setTypeface(OtfUtil.getBogleBold());
        baseViewHolderExt.setText(R.id.tv_coupons_amount, getPrice("¥" + PriceUtils.zHuan2String(listObj.getFaceValue())))
                //.setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title),listObj.getUseLimit()))
                .setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title), listObj.getUseLimit()))
                .setText(R.id.tv_sub_title, listObj.getCustomSubTitle())
                .setVisible(R.id.tv_sub_title, !StringUtil.isEmpty(listObj.getCustomSubTitle()))
                .setText(R.id.tv_coupon_tag, listObj.getCustomTitle())
                .setGone(R.id.tv_coupon_tag, !StringUtil.isEmpty(listObj.getCustomTitle()))
                .setText(R.id.tv_start_end_date, DateUtil.timestampToDate(listObj.getStartTime())
                        + "-" + DateUtil.timestampToDate(listObj.getEndTime()))
                .setOnClickListener(R.id.tv_coupon_receive, v -> {
                    // TODO: 2025/1/16 点击
                    /*if (listObj.getCouponStatus() == 1) {  //  去领取
                        getCouponIfLogin1(String.valueOf(listObj.getId()), rowCouponNum, this);
                    } else if (listObj.getCouponStatus() == 2) {  //  去使用
                        toCouponGoods(listObj.getId() + "", listObj.getType() + "",
                                listObj.getTitle(), listObj.getDescZh());
                    }*/
                });
    }
    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains("¥")) {
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("¥"), price.indexOf("¥") + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("."), price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }
}
