package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.fragment.CouponDetailFragment;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.SpannableStringUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;

/**
 * 店铺首页所有优惠券弹框
 */
public class CouponNewPop extends BasePopupWindow implements View.OnClickListener {

    //    private ArrayList<HomeShopCouponsTagsBean.DataBean> mShopCouponsData;
//    private GetCouponListBean.Data mPlatformData;
    private List<CouponBean> list = new ArrayList<>();;
    private SupportFragment mFragment;
    private RecyclerView mRcPlatformDiscountList, mRcShopDiscountList;
    private PlatformCouponsItemAdapter mPlatformAdapter;
    private ShopCouponsItemAdapter mShopAdapter;
    private List<PromotionBean> promotionBeans = new ArrayList<>();
    private LinearLayout ll_promotion , ll_coupon;

    private TextView mPromotionTitle, mCouponTitle, tv_title;

    public CouponNewPop(SupportFragment fragment, List<CouponBean> list, List<PromotionBean> promotionBeans) {
        super(fragment);
        this.mFragment = fragment;
        this.list = list;
        this.promotionBeans = promotionBeans;
        setPopupGravity(Gravity.BOTTOM);
        setOutSideDismiss(true);
        initView();
    }

    private void initView() {
        findViewById(R.id.space).setOnClickListener(this);
        findViewById(R.id.iv_close).setOnClickListener(this);
        ll_coupon = findViewById(R.id.ll_coupon);
        ll_promotion = findViewById(R.id.ll_promotion);
        mPromotionTitle = findViewById(R.id.tv_promotion_title);
        mCouponTitle = findViewById(R.id.tv_coupon_title);
        tv_title = findViewById(R.id.tv_title);
        if(list.size() > 0){
            ll_coupon.setVisibility(View.VISIBLE);
            mRcPlatformDiscountList = findViewById(R.id.rc_platform_list);
            mRcPlatformDiscountList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            mRcPlatformDiscountList.setHasFixedSize(true);
            mPlatformAdapter = new PlatformCouponsItemAdapter(list);
            mRcPlatformDiscountList.setAdapter(mPlatformAdapter);
            mRcPlatformDiscountList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_12)
                    .colorResId(R.color.color_transparent)
                    .showFirstDivider()
                    .showLastDivider()
                    .build());
        } else {
            ll_coupon.setVisibility(View.GONE);
        }

        if(promotionBeans.size() > 0){
            ll_promotion.setVisibility(View.VISIBLE);
            mRcShopDiscountList = findViewById(R.id.rc_promotion_list);
            mRcShopDiscountList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            mRcShopDiscountList.setHasFixedSize(true);
            mShopAdapter = new ShopCouponsItemAdapter(promotionBeans);
            mRcShopDiscountList.setAdapter(mShopAdapter);
            mRcShopDiscountList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_16)
                    .colorResId(R.color.color_transparent)
                    .showFirstDivider()
                    .showLastDivider()
                    .build());
        } else {
            ll_promotion.setVisibility(View.GONE);
        }

        if(list.size() > 0 && promotionBeans.size() > 0){
            tv_title.setText("促销·优惠券");
        } else if(list.size() > 0 && promotionBeans.size() == 0){
            tv_title.setText("领券");
            mCouponTitle.setVisibility(View.GONE);
        } else if(list.size() == 0 && promotionBeans.size() > 0){
            tv_title.setText("促销活动");
            mPromotionTitle.setVisibility(View.GONE);
        }
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.coupon_new_pop);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.space:
            case R.id.iv_close:
                dismiss();
                break;
        }
    }

    class PlatformCouponsItemAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolderExt> {

        public PlatformCouponsItemAdapter(@Nullable List<CouponBean> data) {
            super(R.layout.coupons_new_pop_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CouponBean item) {
            final String startDate = DateUtil.formatTime(item.getStartTime(), DateUtil.DateFormatYMd);
            final String endDate = DateUtil.formatTime(item.getEndTime(), DateUtil.DateFormatYMd);
            if (item.getCouponDeductionType() == 1) {
                // 运费券
                setFreightData(helper, item, startDate, endDate);
            } else {
                // 普通券
                setNormalCouponsData(helper, item, startDate, endDate);
            }
        }
    }

    private void setNormalCouponsData(BaseViewHolderExt helper, CouponBean item, String startDate, String endDate) {
        helper.setVisible(R.id.ll_normal_coupons_holder, true);
        helper.setVisible(R.id.ll_freight_holder, false);
        helper.setVisible(R.id.tv_more_info, true);
        helper.setText(R.id.get_coupon, item.getCouponGetState());
        View view1 = helper.getView(R.id.get_coupon);
        view1.post(new Runnable() {
            @Override
            public void run() {
                int gap = /*view1.getWidth()- */DensityUtils.dip2px(getContext(), 40);
                SpannableString spannableString = SpannableStringUtil.getSpannableString(gap, item.getThemeTitle());
                helper.setText(R.id.tv_coupons_name, spannableString);
//                        .setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
//                if (!TextUtils.isEmpty(item.getEffDays())) {
//                    helper.setText(R.id.tv_coupons_validity, item.getEffDays() + "天内有效");
//                }

            }
        });

        if (TextUtils.isEmpty(item.getEffDays())) {
            helper.setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
        } else {
            helper.setText(R.id.tv_coupons_validity, item.getEffDays() + "天内有效");
        }

        helper.setVisible(R.id.tv_yue_num, false);
        helper.setVisible(R.id.tv_coupons_type, true);
        helper.setGone(R.id.get_coupon, true);
        StateButton view = helper.getView(R.id.get_coupon);
        if (item.getIsGetCoupon()) {
            view.setClickable(true);
            view.setNormalBackgroundColor(Color.parseColor("#ff3a49"));
            view.setPressedBackgroundColor(Color.parseColor("#ff3a49"));
        } else {
            view.setClickable(false);
            view.setNormalBackgroundColor(Color.parseColor("#BABABA"));
            view.setPressedBackgroundColor(Color.parseColor("#BABABA"));
        }
//        if (mCouponType.equals("2")) {//通用券
//            helper.setText(R.id.tv_coupons_type, "通用券");
//            helper.setText(R.id.tv_more_info, "查看券码详情");
//        } else {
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
//            if (item.getHasLast() == 1) {//余额券
//                helper.setVisible(R.id.tv_yue_num, true);
//                helper.setText(R.id.tv_yue_num, "余额:" + doubleTrans(item.getCouponValueNow()) + "元");
//            }
        String storeNames = item.getStoreNames();
        if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
            helper.setText(R.id.tv_coupons_bounds, storeNames);
        } else {
            helper.setText(R.id.tv_coupons_bounds, "限部分店铺可用");
        }
//        }

        //couponDiscountType 0：金额 1：折扣  折扣券展示几折
        /*if (item.hasRandom == 1){
            helper.setText(R.id.deduct_money,  "");
            helper.setText(R.id.deduct_money_unit, "随机金额券");
        }else */
        if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {
            helper.setText(R.id.deduct_money, StringUtil.getPrice2(doubleTrans(item.getCouponValue())) + "");
            helper.setText(R.id.deduct_money_unit, "元");
            helper.setGone(R.id.deduct_money_unit, !TextUtils.isEmpty(doubleTrans(item.getCouponValue())));
            helper.setGone(R.id.deduct_money, !TextUtils.isEmpty(doubleTrans(item.getCouponValue())));
        } else {
            helper.setText(R.id.deduct_money, StringUtil.getPrice2(doubleTrans(item.getCouponValue() * 10)) + "");
            helper.setText(R.id.deduct_money_unit, "折");
            helper.setVisible(R.id.deduct_money_unit, !TextUtils.isEmpty(doubleTrans(item.getCouponValue() * 10)));
        }
        if (TextUtils.isEmpty(item.getCouponThreshold())) {//
            helper.setVisible(R.id.tv_coupons_num_des, false);
        } else {
            helper.setVisible(R.id.tv_coupons_num_des, true);
            if ("满0.00元可用".equals(item.getCouponThreshold())) {
                helper.setText(R.id.tv_coupons_num_des, "无门槛");
            } else {
                helper.setText(R.id.tv_coupons_num_des, StringUtil.getPrice2(item.getCouponThreshold()));
            }
        }
//        if (mCouponHistory) {//历史优惠券
//            helper.setVisible(R.id.iv_will_expire, true);
//            helper.setVisible(R.id.iv_shade, true);
//            helper.addOnClickListener(R.id.iv_shade);
//            if (couponStatus.equals("2")) {//已使用
//                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupons_used);
//            } else {//已过期
//                helper.setImageResource(R.id.iv_will_expire, R.mipmap.icon_coupon_expair);
//            }
//        } else {
        //判断是否快过期，如果截止日期小于24小时则显示
        long time = item.getEndTime() - System.currentTimeMillis();
        if (time < 0 || time > 24 * 60 * 60 * 1000) {
            helper.setVisible(R.id.iv_will_expire, false);
        } else {
            helper.setVisible(R.id.iv_will_expire, true);
        }
//        }

//        helper.addOnClickListener(R.id.tv_more_info, R.id.get_coupon);
        helper.setOnClickListener(R.id.tv_more_info, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CouponItemBean couponItemBean = new CouponItemBean();
                couponItemBean.init(item);
                mFragment.start(CouponDetailFragment.getInstance(couponItemBean, "2"), 0);
                dismiss();
            }
        });

        helper.setOnClickListener(R.id.get_coupon, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                    dismiss();
                getConpous(item);
//                    mFragment.start(PromotionGoodsFragment.newInstance(item.getCouponThemeId(), ""));
            }
        });
    }

    /**
     * 设置运费券数据
     */
    private void setFreightData(BaseViewHolderExt helper, CouponBean item, String startDate, String endDate) {
        helper.setVisible(R.id.ll_normal_coupons_holder, false);
        helper.setVisible(R.id.ll_freight_holder, true);
        // 名称
        helper.setText(R.id.tv_freight_name, item.getThemeTitle());
        // 限制单个或多个店铺使用文案
        String storeNames = item.getStoreNames();
        if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
            helper.setText(R.id.tv_freight_use_shop, storeNames);
        } else {
            helper.setText(R.id.tv_freight_use_shop, "限部分店铺可用");
        }
        // 时效
//        if (!TextUtils.isEmpty(item.getEffDays())) {
////            helper.setText(R.id.tv_freight_expair, String.format("%s - %s", startDate, endDate));
//            helper.setText(R.id.tv_freight_expair, item.getEffDays() + "天内有效");
//        }

        if (TextUtils.isEmpty(item.getEffDays())) {
            helper.setText(R.id.tv_freight_expair, String.format("%s - %s", startDate, endDate));
        } else {
            helper.setText(R.id.tv_freight_expair, item.getEffDays() + "天内有效");
        }
//        else {
//            helper.setText(R.id.tv_freight_expair, item.getEffDays() + "天内有效");
//        }
        // 价值
        helper.setText(R.id.tv_freight_num, doubleTrans(item.getCouponValue()) + "");
        helper.setText(R.id.tv_freight_unit, "元");
        // 设置按钮样式
        StateButton get_coupon_yufei = helper.getView(R.id.get_coupon_yufei);
//        get_coupon_yufei.setNormalBackgroundColor(item.getCouponColor());
        if (item.getIsGetCoupon()) {
            get_coupon_yufei.setClickable(true);
            get_coupon_yufei.setNormalBackgroundColor(Color.parseColor("#FF5F15"));
            get_coupon_yufei.setPressedBackgroundColor(Color.parseColor("#FF5F15"));
        } else {
            get_coupon_yufei.setClickable(false);
            get_coupon_yufei.setNormalBackgroundColor(Color.parseColor("#BABABA"));
            get_coupon_yufei.setPressedBackgroundColor(Color.parseColor("#BABABA"));
        }
        long time = item.getEndTime() - System.currentTimeMillis();
        if (time < 0 || time > 24 * 60 * 60 * 1000) {
            helper.setVisible(R.id.iv_will_expire_feight, false);
        } else {
            helper.setVisible(R.id.iv_will_expire_feight, true);
        }
        // 设置按钮文本 及 点击事件
        helper.setText(R.id.get_coupon_yufei, item.getCouponGetState())
                .setOnClickListener(R.id.get_coupon_yufei, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // 领取优惠劵
                        getConpous(item);
                    }
                });
    }

    public String doubleTrans(Double v) {
        if (v == null) return "";
        double d = v;
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    /**
     * 领取优惠劵
     */
    @SuppressLint("CheckResult")
    private void getConpous(CouponBean item) {
        if (item.getReceiveStatus() != 1) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("source", 4);
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    //每次领取成功需要调用优惠券详情接口，查询领取状态
                    if (result.isSuccessful()) {
                        if (item.getHasRandom() == 1) {//随机立减券
                            ToastUtil.alertCenter(getContext(), "已领取成功，具体金额请至券包查看");
                        } else {
                            ToastUtil.alertCenter(getContext(), "领取成功");
                        }
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getErrorMessage());
                    }
                    getCouponsDetail(item);
                }, throwable -> {
                });
    }

    /**
     * 调用优惠券详情接口，拿到当前优惠券状态
     */
    @SuppressLint("CheckResult")
    private void getCouponsDetail(CouponBean item) {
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
                    item.setReceiveStatus(result.getData().getReceiveStatus());
                    mPlatformAdapter.notifyDataSetChanged();
                }, throwable -> {
                });
    }

    class ShopCouponsItemAdapter extends BaseQuickAdapter<PromotionBean, BaseViewHolderExt> {
        public ShopCouponsItemAdapter(@Nullable List<PromotionBean> data) {
            super(R.layout.home_shop_coupons_shop_pop_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PromotionBean item) {
            CouponView view = helper.getView(R.id.couponview1);
            view.setLeftText(item.iconText)
                    .setPromotionType(item.promotionType)
                    .setRigthText(item.description);
            if(StringUtil.isEmpty(item.ruleDesc)){
                helper.setGone(R.id.tv_des,false);
            }else {
                helper.setText(R.id.tv_des, item.ruleDesc);
            }
        }
    }

}
