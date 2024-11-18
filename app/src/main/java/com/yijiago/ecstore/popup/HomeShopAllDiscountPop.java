package com.yijiago.ecstore.popup;

import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.adapters.CouponChildAdapter;
import com.yijiago.ecstore.coupon.adapters.MyCouponAdapter;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopBaseFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailCouponsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.comment.fragment.AddToCommentFragment;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.platform.usercenter.UserCenterFragment;
import com.yijiago.ecstore.service.shopdetails.bean.StorePayCouponBean;
import com.yijiago.ecstore.utils.DateUtil;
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
import io.reactivex.schedulers.TestScheduler;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;

/**
 * 店铺首页所有优惠券弹框
 */
public class HomeShopAllDiscountPop extends BasePopupWindow implements View.OnClickListener {
    private ArrayList<HomeShopCouponsTagsBean.DataBean> mShopCouponsData;
    private StorePayCouponBean.DataBean mPlatformData;
    private BaseFragment mFragment;
    private RecyclerView mRcPlatformDiscountList, mRcShopDiscountList;
    private PlatformCouponsItemAdapter mPlatformAdapter;
    private ShopCouponsItemAdapter mShopAdapter;
    private int mShopCouponsSize, mPlatformSize;
    private TextView mTvTitle;
    private String mShopId;
    private String mPhoneNum;

    public HomeShopAllDiscountPop(BaseFragment fragment, String shopId, String phoneNum, ArrayList<HomeShopCouponsTagsBean.DataBean> mShopCouponsData, StorePayCouponBean.DataBean mPlatformData) {
        super(fragment);
        this.mFragment = fragment;
        this.mPhoneNum = phoneNum;
        setPopupGravity(Gravity.BOTTOM);
        setOutSideDismiss(true);
        this.mShopId = shopId;
        this.mPlatformData = mPlatformData;
        this.mShopCouponsData = mShopCouponsData;
        mShopCouponsSize = mShopCouponsData.size();
        mPlatformSize = mPlatformData.getTotal();
        initView();
    }

    private void initView() {
        findViewById(R.id.space).setOnClickListener(this);
        findViewById(R.id.iv_close).setOnClickListener(this);
        mRcPlatformDiscountList = findViewById(R.id.rc_platform_list);
        mRcPlatformDiscountList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        mRcPlatformDiscountList.setHasFixedSize(true);
        mPlatformAdapter = new PlatformCouponsItemAdapter(mPlatformData.getListObj());
        mRcPlatformDiscountList.setAdapter(mPlatformAdapter);
        mRcPlatformDiscountList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_8)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());

        mTvTitle = findViewById(R.id.tv_title);
        mRcShopDiscountList = findViewById(R.id.rc_shop_coupons_list);
        mRcShopDiscountList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        mRcShopDiscountList.setHasFixedSize(true);
        mShopAdapter = new ShopCouponsItemAdapter(mShopCouponsData);
        mRcShopDiscountList.setAdapter(mShopAdapter);
        mRcShopDiscountList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_16)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_home_show_all_discount);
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

    class PlatformCouponsItemAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {
        public PlatformCouponsItemAdapter(@Nullable List<CouponItemBean> data) {
            super(R.layout.get_coupons_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
            final String startDate = DateUtil.formatTime(item.getStartTime(), DateUtil.DateFormatYMdPoint);
            final String endDate = DateUtil.formatTime(item.getEndTime(), DateUtil.DateFormatYMdPoint);
            helper.setVisible(R.id.tv_coupons_type, true);
            if (item.getCouponDeductionType() == 1) {
                helper.setBackgroundRes(R.id.ll_normal_coupons_holder, R.mipmap.icon_bg_freight_coupons);
                helper.setTextColor(R.id.tv_coupons_bounds, Color.parseColor("#FF5F15"));
                helper.setTextColor(R.id.tv_coupons_validity, Color.parseColor("#FF5F15"));
                helper.setVisible(R.id.tv_coupons_type, false);
                helper.setTextColor(R.id.tv_coupons_name, Color.parseColor("#FF5F15"));
                helper.setTextColor(R.id.deduct_money, Color.parseColor("#FF5F15"));
                helper.setTextColor(R.id.deduct_money_unit, Color.parseColor("#FF5F15"));
            }
            //类型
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
            helper.setGone(R.id.deduct_money, true);
            helper.setGone(R.id.deduct_money_unit, true);
            if(item.getHasRandom()==1){//随机立减券
                helper.setGone(R.id.deduct_money, false);
                helper.setGone(R.id.deduct_money_unit, false);
            }else {
                if (item.getCouponDiscountType() == 0 || item.getCouponDiscountType() == 99) {//余额券
                    helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue()) + "");
                    helper.setText(R.id.deduct_money_unit, "元");
                } else {
                    helper.setText(R.id.deduct_money, doubleTrans(item.getCouponValue() * 10) + "");
                    helper.setText(R.id.deduct_money_unit, "折");
                }
            }
            //设置使用规则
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

            StateButton get_coupon = helper.getView(R.id.get_coupon);
            if (item.getCouponDeductionType() == 1) {
                get_coupon.setNormalBackgroundColor(Color.parseColor("#FF5F15"));
                helper.setVisible(R.id.tv_coupons_num_des, false);
            }else {
                get_coupon.setNormalBackgroundColor(item.getCouponColor());
            }
            //名称
            helper.setText(R.id.tv_coupons_name, helper.getView(R.id.tv_coupons_type).getVisibility() == View.VISIBLE ? "             " + item.getThemeTitle() : item.getThemeTitle());
            //时效
            if (TextUtils.isEmpty(item.getEffDays())) {
                helper.setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));
            } else {
                helper.setText(R.id.tv_coupons_validity, item.getEffDays() + "天内有效");
            }
            //余额显示
            if (item.getHasLast() == 1) {//余额券
                helper.setVisible(R.id.tv_yue_num, true);
                helper.setText(R.id.tv_yue_num, "余额:" + doubleTrans(item.getCouponValue()));
            } else {
                helper.setVisible(R.id.tv_yue_num, false);
            }
            //使用范围
            if (TextUtils.isEmpty(item.getStoreNames())) {
                helper.setVisible(R.id.tv_coupons_bounds, false);
            } else {
                helper.setVisible(R.id.tv_coupons_bounds, true);
                String[] split = item.getStoreNames().split("、");
                if (split.length == 1) {
                    helper.setText(R.id.tv_coupons_bounds, item.getStoreNames());
                } else {
                    helper.setText(R.id.tv_coupons_bounds, "限部分店铺可用");
                }
            }

            helper.setText(R.id.get_coupon, item.getCouponGetState())
                    .setOnClickListener(R.id.get_coupon, v -> {
                        if (item.getReceiveStatus() == 1) {
                            AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                                Map<String, Object> options = new HashMap<>();
                                options.put("eventId", item.getEventId());
                                options.put("couponThemeId", item.getCouponThemeId());

                                RetrofitClient.getInstance()
                                        .getNewApiService()
                                        .receiveCoupon(options)
                                        .observeOn(AndroidSchedulers.mainThread())
                                        .subscribeOn(Schedulers.io())
                                        .subscribe(result -> {
                                            if (result.isSuccessful()) {
                                                if (item.getHasRandom() == 1) {//随机立减券
                                                    ToastUtil.alert(getContext(), "已领取成功，具体金额请至券包查看");
                                                } else {
                                                    ToastUtil.alert(getContext(), "领取成功");
                                                }
                                            } else {
                                                ToastUtil.alert(getContext(), result.getErrorMessage());
                                            }
                                            Map<String, Object> detailoptions = new HashMap<>();
                                            detailoptions.put("companyId", "2100001");
                                            detailoptions.put("eventId", "");
                                            detailoptions.put("limitFlag", 0);
                                            detailoptions.put("couponThemeId", item.getCouponThemeId());
                                            RetrofitClient.getInstance()
                                                    .getNewApiService()
                                                    .couponThemeInfo(options)
                                                    .observeOn(AndroidSchedulers.mainThread())
                                                    .subscribeOn(Schedulers.io())
                                                    .subscribe(result1 -> {
                                                        item.setReceiveStatus(result1.getData().getReceiveStatus());
                                                        notifyDataSetChanged();
                                                    }, throwable -> {
                                                    });
                                        }, throwable -> {
                                            ToastUtil.alert(getContext(), throwable.getMessage());
                                        });
                            });
                        } else if (item.getReceiveStatus() == 3) {
                            HomeShopDetailCouponsFragment instance = HomeShopDetailCouponsFragment.getInstance(mShopId, mPhoneNum, item);
                            ((SupportFragment) HomeShopAllDiscountPop.this.mFragment).start(instance);
                            dismiss();
                        }

                    });
        }
    }

    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }


    class ShopCouponsItemAdapter extends BaseQuickAdapter<HomeShopCouponsTagsBean.DataBean, BaseViewHolderExt> {
        public ShopCouponsItemAdapter(@Nullable ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
            super(R.layout.home_shop_coupons_shop_pop_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, HomeShopCouponsTagsBean.DataBean item) {
            CouponView view = helper.getView(R.id.couponview1);
            view.setLeftText(item.getIconText())
                    .setPromotionType(item.getPromotionType())
                    .setRigthText(item.getDescription());
            if(StringUtil.isEmpty(item.getRuleDesc())){
                helper.setGone(R.id.tv_des,false);
            }else {
                helper.setText(R.id.tv_des, item.getRuleDesc());
            }
        }
    }
}
