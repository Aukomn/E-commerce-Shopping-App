package com.yijiago.ecstore.coupon.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.order.platform.fragment.CouponListFragment;
import com.yijiago.ecstore.utils.DateUtil;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 优惠券详情页
 */
public class CouponDetailFragment extends BaseFragment {

    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.ly_title_bar)
    RelativeLayout lyTitleBar;
    @BindView(R.id.tv_shop_num)
    TextView tvShopNum;
    @BindView(R.id.card_use_shop)
    CardView cardUseShop;
    @BindView(R.id.tv_coupons_rule)
    TextView tvCouponsRule;
    @BindView(R.id.ll_root)
    LinearLayout llRoot;
    @BindView(R.id.tv_coupons_use)
    TextView tvCouponsUse;
    @BindView(R.id.tv_get_coupon)
    TextView tvGetCoupon;

    private CouponItemBean mCouponBean;
    private String mCouponType;

    public static CouponDetailFragment getInstance(CouponItemBean listObj, String couponType) {
        CouponDetailFragment detailFragment = new CouponDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelable("data", listObj);
        bundle.putString("type", couponType);
        detailFragment.setArguments(bundle);
        return detailFragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mCouponBean = getArguments().getParcelable("data");
        mCouponType = getArguments().getString("type");
        if (mCouponType.equals("3")) {//下线券
            setOfflineCouponsData();
        } else {
            setCouponsData();
        }
        setOtherInfo();
        setGetCouponsState();
    }

    /**
     * 设置公共信息部分
     */
    private void setOtherInfo() {
        tvCouponsUse.setText(mCouponBean.getStoreNames());
        tvCouponsRule.setText(mCouponBean.getThemeDesc());
    }

    /**
     * 设置普通优惠券信息
     */
    private void setCouponsData() {
        final String startDate = DateUtil.formatTime(mCouponBean.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(mCouponBean.getEndTime(), DateUtil.DateFormatYMdPoint);
        llRoot.addView(LayoutInflater.from(getContext()).inflate(R.layout.get_coupons_list_item, llRoot, false), 1);
        ((TextView) llRoot.findViewById(R.id.tv_coupons_type)).setVisibility(View.VISIBLE);
        if (mCouponBean.getThemeType() == 0) {//0平台券，11商家券
            ((TextView) llRoot.findViewById(R.id.tv_coupons_type)).setText("平台券");
        } else {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_type)).setText("通用券");
        }
        if (TextUtils.isEmpty(mCouponBean.getStoreNames())) {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_bounds)).setVisibility(View.GONE);
        } else {
            String storeNames = mCouponBean.getStoreNames();
            if (null != storeNames && storeNames.split("、").length == 1) {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_bounds)).setText(storeNames);
            } else {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_bounds)).setText("限部分店铺可用");
            }
        }
        ((TextView) llRoot.findViewById(R.id.tv_coupons_name)).setText("            " + mCouponBean.getThemeTitle());
        //余额显示
        if (mCouponBean.getHasLast() == 1) {//余额券
            ((TextView) llRoot.findViewById(R.id.tv_yue_num)).setVisibility(View.VISIBLE);
            ((TextView) llRoot.findViewById(R.id.tv_yue_num)).setText("余额:" + doubleTrans(mCouponBean.getCouponValue()));
        }
        //显示时间
        if (TextUtils.isEmpty(mCouponBean.getEffDays())) {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_validity)).setText(String.format("%s - %s", startDate, endDate));
        } else {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_validity)).setText(mCouponBean.getEffDays() + "天内有效");
        }

        if(mCouponBean.getHasRandom() == 1){//随机立减券
            llRoot.findViewById(R.id.deduct_money_unit).setVisibility(View.GONE);
            llRoot.findViewById(R.id.deduct_money).setVisibility(View.GONE);
        }else {
            //设置金额
            if (mCouponBean.getCouponDiscountType() == 0 || mCouponBean.getCouponDiscountType() == 99) {//0：金额 1：折扣
                ((TextView) llRoot.findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue()));
                ((TextView) llRoot.findViewById(R.id.deduct_money_unit)).setText(mCouponBean.getCouponUnit());
            } else {
                ((TextView) llRoot.findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue() * 10) + "");
                ((TextView) llRoot.findViewById(R.id.deduct_money_unit)).setText("折");
            }
        }
        //设置金额描述
        if (TextUtils.isEmpty(mCouponBean.getCouponThreshold())) {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setVisibility(View.GONE);
        } else {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setVisibility(View.VISIBLE);
            if ("满0.00元可用".equals(mCouponBean.getCouponThreshold())) {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText("无门槛");
            } else {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText(mCouponBean.getCouponThreshold());
            }

        }

        ((TextView) llRoot.findViewById(R.id.tv_more_info)).setVisibility(View.GONE);
        ((TextView) llRoot.findViewById(R.id.get_coupon)).setVisibility(View.GONE);
    }

    /**
     * 设置线下优惠券信息
     */
    private void setOfflineCouponsData() {
        final String startDate = DateUtil.formatTime(mCouponBean.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(mCouponBean.getEndTime(), DateUtil.DateFormatYMdPoint);
        llRoot.addView(LayoutInflater.from(getContext()).inflate(R.layout.my_coupons_list_offline_item, llRoot, false), 1);
        ((TextView) llRoot.findViewById(R.id.tv_coupons_name)).setText("            " + mCouponBean.getThemeTitle());
        //设置时间
        if (TextUtils.isEmpty(mCouponBean.getEffDays())) {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_validity)).setText(String.format("%s - %s", startDate, endDate));
        } else {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_validity)).setText(mCouponBean.getEffDays() + "天内有效");
        }

        ((TextView) llRoot.findViewById(R.id.tv_more_info)).setVisibility(View.GONE);
        if(mCouponBean.getHasRandom() == 1){//随机立减券
            llRoot.findViewById(R.id.deduct_money_unit).setVisibility(View.GONE);
            llRoot.findViewById(R.id.deduct_money).setVisibility(View.GONE);
        }else {
            //设置金额
            if (mCouponBean.getCouponDiscountType() == 0 || mCouponBean.getCouponDiscountType() == 99) {
                ((TextView) llRoot.findViewById(R.id.deduct_money_unit)).setVisibility(View.GONE);
                ((TextView) llRoot.findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue()) + "元");
            } else {
                ((TextView) llRoot.findViewById(R.id.deduct_money_unit)).setVisibility(View.VISIBLE);
                ((TextView) llRoot.findViewById(R.id.deduct_money_unit)).setText("折");
                ((TextView) llRoot.findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue() * 10) + "");
            }
        }
        if (TextUtils.isEmpty(mCouponBean.getCouponThreshold())) {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setVisibility(View.GONE);
        } else {
            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setVisibility(View.VISIBLE);
            if ("满0.00元可用".equals(mCouponBean.getCouponThreshold())) {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText("无门槛");
            } else {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText(mCouponBean.getCouponThreshold());
            }

        }
        ((TextView) llRoot.findViewById(R.id.get_coupon)).setVisibility(View.GONE);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_coupons_detail;
    }

    @OnClick(R.id.iv_goback)
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @OnClick(R.id.tv_get_coupon)
    public void onViewClicked() {
        getConpous(mCouponBean);
    }

    /**
     * 设置优惠券领取状态
     */
    private void setGetCouponsState() {
        if (mCouponBean.getReceiveStatus() == 1) {
            tvGetCoupon.setClickable(true);
            tvGetCoupon.setText("立即领取");
            if ("3".equals(mCouponType)) {
                tvGetCoupon.setBackgroundResource(R.drawable.bg_4cb7ff_r20);
            } else {
                tvGetCoupon.setBackgroundResource(R.drawable.shape_r20_red_ff4050_null);
            }
        } else {
            tvGetCoupon.setClickable(false);
            if (mCouponBean.getReceiveStatus() == 3) {
                tvGetCoupon.setText("已领取");
            } else {
                tvGetCoupon.setText("已领完");
            }
            tvGetCoupon.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
        }
    }

    /**
     * 领取优惠券
     *
     * @param item
     */
    private void getConpous(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("couponThemeId", item.getCouponThemeId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        if (item.getHasRandom() == 1) {//随机立减券
                            showToast("已领取成功，具体金额请至券包查看");
                        } else {
                            showToast("领取成功");
                        }
                    } else {
                        showToast(result.getErrorMessage());
                    }
                    getCouponsDetail(item);

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 调用优惠券详情接口，拿到当前优惠券状态
     * @param item
     */
    private void getCouponsDetail(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        options.put("eventId", "");
        options.put("limitFlag", 0);
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponThemeInfo(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    item.setReceiveStatus(result.getData().getReceiveStatus());
                    setGetCouponsState();
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 格式化优惠券金额数字
     *
     * @param d
     * @return
     */
    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }
}
