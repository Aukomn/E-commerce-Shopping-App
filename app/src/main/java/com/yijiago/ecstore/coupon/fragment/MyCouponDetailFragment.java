package com.yijiago.ecstore.coupon.fragment;

import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.google.zxing.WriterException;
import com.gyf.immersionbar.ImmersionBar;
import com.sobot.chat.camera.util.DeviceUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.CouponUseRecordBean;
import com.yijiago.ecstore.coupon.bean.MyCouponDetailBean;
import com.yijiago.ecstore.coupon.bean.MyCouponListBean;
import com.yijiago.ecstore.platform.search.fragment.classify.CouponGoodsFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.PromotionGoodsFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ZxingUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * 作者：张海清
 * 优惠券详情页
 */
public class MyCouponDetailFragment extends BaseFragment {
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
    @BindView(R.id.ll_use_detail_holder)
    LinearLayout llUseDetailHolder;
    @BindView(R.id.card_use_detail_holder)
    CardView cardUseDetailHolder;
    @BindView(R.id.tv_qrcode_title)
    TextView tvQrcodeTitle;
    @BindView(R.id.iv_qrcode_image)
    ImageView ivQrcodeImage;
    @BindView(R.id.tv_qrcode_des)
    TextView tvQrcodeDes;
    @BindView(R.id.coupon_qrcode_holder)
    CardView couponQrcodeHolder;
    private CouponItemBean mCouponBean;
    private String mCouponType;

    public static MyCouponDetailFragment getInstance(CouponItemBean listObj, String couponType) {
        MyCouponDetailFragment detailFragment = new MyCouponDetailFragment();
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
    }

    /**
     * 设置公共信息部分
     */
    private void setOtherInfo() {
        if (!TextUtils.isEmpty(mCouponBean.getStoreNames())){
            tvCouponsUse.setText(mCouponBean.getStoreNames());
        }
        if (!TextUtils.isEmpty(mCouponBean.getThemeDesc())) {
            tvCouponsRule.setText(mCouponBean.getThemeDesc());
        }
        if (!mCouponType.equals("1")) {//通用券或者线下券
            getMyCouponsDetail();
        }
    }

    /**
     * 获取我的优惠券详情接口
     */
    private void getMyCouponsDetail() {
        Map<String, Object> map = new HashMap<>();
        map.put("myCouponType", mCouponType);
        map.put("couponCode", mCouponBean.getCouponCode());
        RetrofitClient.getInstance()
                .getNewApiService()
                .myCouponDetail(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    setMyCouponExtraInfo(resultBean);

                    MyCouponDetailBean.DataBean dataBean = resultBean.getData();
                    if (!TextUtils.isEmpty(dataBean.getStoreNames())){
                        tvCouponsUse.setText(updateContent(dataBean.getStoreNames()));
                    }
                    if (!TextUtils.isEmpty(dataBean.getThemeDesc())) {
                        tvCouponsRule.setText(dataBean.getThemeDesc());
                    }

                    String storeNames = dataBean.getStoreNames();
                    if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
                        ((TextView) findViewById(R.id.tv_coupons_bounds)).setText(storeNames);
                    } else {
                        ((TextView) findViewById(R.id.tv_coupons_bounds)).setText("限部分店铺可用");
                    }
                    if (TextUtils.isEmpty(dataBean.getCouponThreshold())) {//
                        findViewById(R.id.tv_coupons_num_des).setVisibility(View.GONE);
                    } else {
                        findViewById(R.id.tv_coupons_num_des).setVisibility(View.VISIBLE);
                        if ("满0.00元可用".equals(dataBean.getCouponThreshold())) {
                            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText("无门槛");
                        } else {
                            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText(dataBean.getCouponThreshold());
                        }
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 设置二维码等信息
     *
     * @param resultBean
     */
    private void setMyCouponExtraInfo(MyCouponDetailBean resultBean) {
        couponQrcodeHolder.setVisibility(View.VISIBLE);
        tvQrcodeTitle.setText("Card No:" + resultBean.getData().getQrCode());
        tvQrcodeDes.setText("使用时请向收银员出示此二维码");
        ivQrcodeImage.setImageBitmap(GetBitmapUtil.createQrCode(resultBean.getData().getQrCode(), ScreenUtil.dp2px(148), ScreenUtil.dp2px(148)));
//            ivQrcodeImage.setImageBitmap(ZxingUtils.createQRCode(resultBean.getData().getQrCode(), ScreenUtil.dp2px(148)));
        if (mCouponType.equals("2")) {//通用券
            tvCouponsRule.setText(resultBean.getData().getThemeDesc());
            final String startDate = DateUtil.formatTime(resultBean.getData().getStartTime(), DateUtil.DateFormatYMdPoint);
            final String endDate = DateUtil.formatTime(resultBean.getData().getEndTime(), DateUtil.DateFormatYMdPoint);
            ((TextView) findViewById(R.id.tv_coupons_validity)).setText(String.format("%s - %s", startDate, endDate));
        }
    }

    /**
     * 设置普通优惠券信息
     */
    private void setCouponsData() {
        final String startDate = DateUtil.formatTime(mCouponBean.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(mCouponBean.getEndTime(), DateUtil.DateFormatYMdPoint);
        llRoot.addView(LayoutInflater.from(getContext()).inflate(R.layout.my_coupons_list_item, llRoot, false), 0);
        findViewById(R.id.ll_normal_coupons_holder).setVisibility(View.VISIBLE);
        findViewById(R.id.ll_freight_holder).setVisibility(View.GONE);
        findViewById(R.id.ll_freight_holder).setVisibility(View.GONE);
        findViewById(R.id.tv_more_info).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.tv_coupons_name)).setText("             " +mCouponBean.getThemeTitle());
        ((TextView) findViewById(R.id.tv_coupons_validity)).setText(String.format("%s - %s", startDate, endDate));
        findViewById(R.id.tv_yue_num).setVisibility(View.GONE);
        findViewById(R.id.tv_coupons_type).setVisibility(View.VISIBLE);
        if (mCouponBean.getThemeType() == 0) {//0.平台券、11.店铺券
            findViewById(R.id.tv_coupons_type).setBackgroundResource(R.drawable.bg_ff4050_r20);
            ((TextView) findViewById(R.id.tv_coupons_type)).setText("平台券");
            if (mCouponBean.getPayForVirtual() == 1) {//买单券
                ((TextView) findViewById(R.id.tv_coupons_type)).setText("买单券");
                findViewById(R.id.tv_coupons_type).setBackgroundResource(R.drawable.bg_ae5da1_r20);
                findViewById(R.id.get_coupon).setVisibility(View.GONE);
            }
            if (mCouponBean.getHasLast() == 1) {//余额券
                findViewById(R.id.tv_yue_num).setVisibility(View.VISIBLE);
                ((TextView) findViewById(R.id.tv_yue_num)).setText("余额:" + mCouponBean.getCouponValueNow() + "元");
                getYueUseDetail();
            }
        } else {
            findViewById(R.id.tv_coupons_type).setBackgroundResource(R.drawable.bg_29baae_r20);
            ((TextView) findViewById(R.id.tv_coupons_type)).setText("店铺券");
        }
        if (mCouponType.equals("2")) {//通用券
            findViewById(R.id.tv_coupons_type).setBackgroundResource(R.drawable.bg_ff4050_r20);
            ((TextView) findViewById(R.id.tv_coupons_type)).setText("通用券");
        }
        String storeNames = mCouponBean.getStoreNames();
        if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
            ((TextView) findViewById(R.id.tv_coupons_bounds)).setText(storeNames);
        } else {
            ((TextView) findViewById(R.id.tv_coupons_bounds)).setText("限部分店铺可用");
        }
        //couponDiscountType 0：金额 1：折扣  折扣券展示几折
        if (mCouponBean.getCouponDiscountType() == 0 || mCouponBean.getCouponDiscountType() == 99) {
            ((TextView) findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue()) + "");
            ((TextView) findViewById(R.id.deduct_money_unit)).setText("元");
        } else {
            ((TextView) findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue() * 10) + "");
            ((TextView) findViewById(R.id.deduct_money_unit)).setText("折");
        }
        if (TextUtils.isEmpty(mCouponBean.getCouponThreshold())) {//
            findViewById(R.id.tv_coupons_num_des).setVisibility(View.GONE);
        } else {
            findViewById(R.id.tv_coupons_num_des).setVisibility(View.VISIBLE);
            if ("满0.00元可用".equals(mCouponBean.getCouponThreshold())) {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText("无门槛");
            } else {
                ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText(mCouponBean.getCouponThreshold());
            }
        }
        //判断是否快过期，如果截止日期小于24小时则显示
        long time = mCouponBean.getEndTime() - System.currentTimeMillis();
        if (time > 24 * 60 * 60 * 1000) {
            findViewById(R.id.iv_will_expire).setVisibility(View.GONE);
        } else {
            findViewById(R.id.iv_will_expire).setVisibility(View.VISIBLE);
        }
        findViewById(R.id.get_coupon).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               start(CouponGoodsFragment.newInstance(mCouponBean.getThemeId() + "", String.valueOf(mCouponBean.getCouponId())));

            }
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_my_coupons_detail;
    }

    @OnClick(R.id.iv_goback)
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    /**
     * 获取余额券使用记录
     */
    private void getYueUseDetail() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderByCouponCode(mCouponBean.getCouponCode(), "2100001")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    setCouponsUseRecord(resultBean.getData());
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 余额券使用记录
     *
     * @param data
     */
    private void setCouponsUseRecord(List<CouponUseRecordBean.DataBean> data) {
        if (null == data || data.size() == 0) {
            return;
        }
        cardUseDetailHolder.setVisibility(View.VISIBLE);
        llUseDetailHolder.removeAllViews();
        for (int i = 0; i < data.size(); i++) {
            View inflate = LayoutInflater.from(getContext()).inflate(R.layout.item_coupon_use_record, llUseDetailHolder, false);
            ((TextView) inflate.findViewById(R.id.tv_use_order_code)).setText("订单号:" + data.get(i).getOrderCode());
            ((TextView) inflate.findViewById(R.id.tv_use_time)).setText("消费时间:" + data.get(i).getOrderCreateTimeStr());
            ((TextView) inflate.findViewById(R.id.tv_num)).setText("" + data.get(i).getCouponAmount());
            llUseDetailHolder.addView(inflate);
        }
    }

    /**
     * 设置线下优惠券信息
     */
    private void setOfflineCouponsData() {
        final String startDate = DateUtil.formatTime(mCouponBean.getStartTime(), DateUtil.DateFormatYMdPoint);
        final String endDate = DateUtil.formatTime(mCouponBean.getEndTime(), DateUtil.DateFormatYMdPoint);
        llRoot.addView(LayoutInflater.from(getContext()).inflate(R.layout.my_coupons_list_offline_item, llRoot, false), 1);
        ((TextView) llRoot.findViewById(R.id.tv_coupons_name)).setText("             " +mCouponBean.getThemeTitle());
        ((TextView) llRoot.findViewById(R.id.tv_more_info)).setVisibility(View.GONE);
        ((TextView) llRoot.findViewById(R.id.tv_coupons_validity)).setText(String.format("%s - %s", startDate, endDate));

        if (mCouponBean.getCouponDiscountType() == 0 || mCouponBean.getCouponDiscountType() == 99) {
            ((TextView) findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue()) + "");
            ((TextView) findViewById(R.id.deduct_money_unit)).setText("元");
        } else {
            ((TextView) findViewById(R.id.deduct_money)).setText(doubleTrans(mCouponBean.getCouponValue() * 10) + "");
            ((TextView) findViewById(R.id.deduct_money_unit)).setText("折");
        }
        if (TextUtils.isEmpty(mCouponBean.getCouponThreshold())) {//
            findViewById(R.id.tv_coupons_num_des).setVisibility(View.GONE);
        } else {
            findViewById(R.id.tv_coupons_num_des).setVisibility(View.GONE);
            //findViewById(R.id.tv_coupons_num_des).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tv_coupons_num_des)).setText(mCouponBean.getCouponThreshold());
        }
        ((TextView) llRoot.findViewById(R.id.get_coupon)).setVisibility(View.GONE);
    }

    /**
     * 格式化价格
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

    /**
     * 修改数据
     */
    private String updateContent(String content) {
        if (!TextUtils.isEmpty(content)) {
            if (content.contains("<br/>")) {
                content = content.replaceAll("<br/>", "\n");
            }
        }
        return content;
    }


}
