package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListBean;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;


/**
 * 创建时间：2022/3/28
 * 作者：lichao
 */
public class ZiTiNewOrderGoodAdapter extends BaseQuickAdapter<ZiTiOrderListBean.Data, BaseViewHolderExt> {
    int round;

    public ZiTiNewOrderGoodAdapter(Context context, int layoutResId, @Nullable List<ZiTiOrderListBean.Data> data) {
        super(layoutResId, data);
        round = DisplayUtil.dip2px(context, 5);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ZiTiOrderListBean.Data item) {
        helper.setVisible(R.id.iv_select, true);
        ImageLoaderUtil.displayPartialRoundImage(helper.getView(R.id.iv_cover), item.getProductPicPath(), new ImageLoaderUtil.PartialRound(round, round, round, round));
        helper.setText(R.id.tv_good_title, item.getProductCname());
        if (TextUtils.isEmpty(item.getStandard())) {
            helper.setVisible(R.id.tv_good_guige, false);
        } else {
            helper.setVisible(R.id.tv_good_guige, true)
                    .setText(R.id.tv_good_guige,item.getStandard());
        }



        helper.setText(R.id.tv_real_price, PriceUtils.formatPrice(item.getProductPriceSale(), false));
        if (0 == item.getProductPriceOriginal() || item.getProductPriceOriginal() <= item.getProductPriceSale()) {
            helper.setGone(R.id.tv_price, false);
        } else {
            helper.setGone(R.id.tv_price, true);
            helper.setText(R.id.tv_price, PriceUtils.formatPrice(item.getProductPriceOriginal(), true));
            ((TextView) helper.getView(R.id.tv_price)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
        }


        if (TextUtils.isEmpty(item.getArtNo())) {
            helper.setVisible(R.id.tv_good_bianma, false);
        } else {
            helper.setVisible(R.id.tv_good_bianma, true)
                    .setText(R.id.tv_good_bianma,item.getArtNo());
        }

        helper.setText(R.id.tv_good_num, "购买：" + item.getProductItemNum());
        helper.setText(R.id.tv_num, "购买：" + item.getProductItemNum());
        helper.setVisible(R.id.iv_plus, true);
        helper.setVisible(R.id.iv_reduce, true);
        helper.setText(R.id.tv_num, item.getAfterSaleNum() + "");
        helper.setVisible(R.id.iv_select, true);
        helper.setVisible(R.id.tv_good_num, true);
        helper.setGone(R.id.tv_reciver_num, false);
        helper.setGone(R.id.rl_add_view, true);
        if (0 == item.getVerifiedNum()) {
            helper.setText(R.id.tv_tihuo, "提货");
        } else {
            if (item.getProductItemNum() - item.getVerifiedNum() == 0) {
                helper.setGone(R.id.rl_add_view, false);
                helper.setText(R.id.tv_num, "");
                helper.setVisible(R.id.iv_plus, false);
                helper.setVisible(R.id.iv_reduce, false);
                helper.setText(R.id.tv_tihuo, "");
                helper.setGone(R.id.tv_good_num, false);
                helper.setGone(R.id.tv_reciver_num, true);
                helper.setText(R.id.tv_reciver_num, "已全部提货：" + item.getVerifiedNum());
                helper.setVisible(R.id.iv_select, false);
            } else {
                helper.setText(R.id.tv_good_num, "已提：" + item.getVerifiedNum());
                helper.setText(R.id.tv_tihuo, "可提货");
            }
        }
        if (item.getRefundingNum() > 0) {
            helper.setText(R.id.tv_refunding, "售后中：" + item.getRefundingNum())
                    .setGone(R.id.tv_refunding, true);
        } else {
            helper.setGone(R.id.tv_refunding, false);
        }
        if (item.getRefundedNum() > 0) {
            helper.setText(R.id.tv_refunded, "已售后：" + item.getRefundedNum())
                    .setGone(R.id.tv_refunded, true);
        } else {
            helper.setGone(R.id.tv_refunded, false);
        }
        if (item.getChecked()) {
            helper.setImageResource(R.id.iv_select, R.mipmap.icon_ziti_selected);
        } else {
            helper.setImageResource(R.id.iv_select, R.mipmap.icon_ziti_unselected);
        }
        helper.setVisible(R.id.iv_select, item.getAfterSaleNum() != 0);
        if (item.getCanVerifyNum() == item.getAfterSaleNum()) {
            helper.setImageResource(R.id.iv_plus, R.mipmap.ic_cart_add_gray);
        } else {
            helper.setImageResource(R.id.iv_plus, R.mipmap.ic_cart_add_red);
        }
        helper.addOnClickListener(R.id.iv_select, R.id.iv_plus, R.id.iv_reduce);
    }
}
