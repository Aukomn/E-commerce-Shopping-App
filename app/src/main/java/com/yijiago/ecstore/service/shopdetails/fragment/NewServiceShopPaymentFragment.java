package com.yijiago.ecstore.service.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Parcel;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.OrderCodeBean;
import com.yijiago.ecstore.pay.bean.DeductInfo;
import com.yijiago.ecstore.pay.bean.InternalAmountInfo;
import com.yijiago.ecstore.pay.fragment.PaymentFragment;
import com.yijiago.ecstore.pay.fragment.PaymentResultFragment;
import com.yijiago.ecstore.popup.PaymentKeyboardPopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.service.shopdetails.bean.OfflineCouponListItemBean;
import com.yijiago.ecstore.service.shopdetails.bean.OfflineInitOrderBean;
import com.yijiago.ecstore.service.shopdetails.bean.PaymentBillDiscountBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.dialog.NewStorePayCouponDialog;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import androidx.annotation.Nullable;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : ZhangHaiQing
 * @version : 1.0
 * @date : 2021/7/26 3:02
 * @description : 向商家付款
 */
public class NewServiceShopPaymentFragment extends BaseFragment implements NewStorePayCouponDialog.OnConpouSelect {

    public static final String EXTRA_SHOP_ID = "shopId";

    @BindView(R.id.iv_picture)
    ImageView mStorePictureIV;

    @BindView(R.id.tv_name)
    TextView mStoreNameTV;

    @BindView(R.id.tv_desc)
    TextView mStoreDescTV;

    @BindView(R.id.et_amount)
    EditText edOriginAmount;

    @BindView(R.id.tv_tips)
    TextView mPaymentTipsTV;

    @BindView(R.id.btn_payment)
    StateButton mPaymentBtn;

    @BindView(R.id.ly_coupons)
    View mCouponsLy;

    @BindView(R.id.tv_expanded)
    TextView mExpandedCouponsTV;

    @BindView(R.id.tv_discount_amount)
    TextView tvCouponsAmount;

    @BindView(R.id.coupon_count)
    TextView tvCouponsCount;

    @BindView(R.id.tv_payment_amount)
    TextView tvRealPayAmount;

    @BindView(R.id.offline_discount_view)
    View mReduiceAmountHolder;

    @BindView(R.id.offline_discount)
    TextView tvReduiceAmount;

    @BindView(R.id.tv_quick_tips)
    TextView mOfflineTagTextView;

    @BindView(R.id.discount_desc)
    TextView mOfflineDescTextView;

    PaymentKeyboardPopup mPaymentKeyboardPopup;

    NewStorePayCouponDialog mDialog;

    String shopId;
    String shopName;
    // 用户输入的金额
    private double mOriginPayMoney = 0.0d;

    // 满减金额
    public double mReduiceAmount = 0.0d;

    public double mCouponsAmount = 0.0f;

    //选中的优惠券
    public List<CouponItemBean> selectDataList = new ArrayList<>();


    // 可用优惠券数据
    List<CouponItemBean> mCouponDataList = new ArrayList<>();
    // 不可用优惠券数据
    List<CouponItemBean> mNoCouponDataList = new ArrayList<>();
    private OfflineInitOrderBean.DataBean allCouponData;

    //单店铺的店铺信息，支付成功页面用
    private CheckoutBean.MerchantList mMerchantList;
    private PaymentBillDiscountBean.DataBean mPromotionData;

    public static SupportFragment newInstance(String shopId) {
        NewServiceShopPaymentFragment fragment = new NewServiceShopPaymentFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_SHOP_ID, shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.service_shop_payment;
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

    private boolean mNeedLogin = false;

    @Override
    public void onResume() {
        super.onResume();
        if (mNeedLogin && !AccountHelper.getInstance().isLogin()) {
            pop();
            return;
        }
        if (!AccountHelper.getInstance().isLogin()) {
            mNeedLogin = true;
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            });
        }
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        shopId = getArguments().getString(EXTRA_SHOP_ID);
        tvCouponsCount.setText("");
        tvCouponsCount.setVisibility(View.GONE);

        edOriginAmount.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                if (tvCouponsCount != null) {
                    tvCouponsCount.setVisibility(View.GONE);
                }
                tvRealPayAmount.setText("");
                tvReduiceAmount.setText("￥0.00");
                tvCouponsAmount.setTextColor(Color.parseColor("#cccccc"));
                tvCouponsAmount.setText("请选择使用优惠券");
                //mReduiceAmountHolder.setVisibility(View.GONE);
                mPaymentBtn.setEnabled(!TextUtils.isEmpty(s));
                mOriginPayMoney = 0.0d;
                mCouponsAmount = 0.0d;
                mReduiceAmount = 0.0d;
            }
        });

        getStoreInfo(shopId);

//        initOrder(shopId);

        mCouponsLy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(edOriginAmount.getText().toString().trim())) {
                    ToastUtil.alert(getContext(), "请输入消费金额");
                }
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.et_amount, R.id.btn_payment})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.btn_payment:
                // 和店员已确认，立即买单
                if (mPaymentKeyboardPopup != null) {
                    mPaymentKeyboardPopup.dismiss();
                }
                startPaymentPage();
                break;
            case R.id.et_amount:
                if (mPaymentKeyboardPopup == null) {
                    mPaymentKeyboardPopup = new PaymentKeyboardPopup(getContext());
                    mPaymentKeyboardPopup.withEditText(edOriginAmount);
                    mPaymentKeyboardPopup.mCallBack = new PaymentKeyboardPopup.ConfirmCallBack() {
                        @Override
                        public void confirm() {
                            mDialog = null;//每次输完金额，优惠券弹框刷新
                            String num = edOriginAmount.getText().toString().replace("￥", "").trim();
                            if (!TextUtils.isEmpty(num)) {
                                mOriginPayMoney = Double.parseDouble(num);
                                tvRealPayAmount.setText(PriceUtils.formatPrice(num, true));
                                updateOfflineDiscount(mOriginPayMoney);
                            }
                        }
                    };
                }

                mPaymentKeyboardPopup.showPopupWindow();
                break;
        }
    }

//    void updateCoupon(String money) {
//        int count = 0;
//        for (CouponItemBean couponVO : mCouponDataList) {
//            couponVO.setSelected(0);
//            if (couponVO.isCouponsEnable(money)) {
//                count += 1;
//            }
//        }
//        tvCouponsCount.setVisibility(View.VISIBLE);
//        tvCouponsCount.setText("可用" + count + "张");
//    }

    @SuppressLint("CheckResult")
    void updateOfflineDiscount(double num) {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("orderMoney", num);
        option.put("companyId", "2100001");
        option.put("storeId", shopId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPaymentBillDiscountInfo(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    if (restut.getData() != null && restut.getData().getSubMoney() != 0) {
                        mReduiceAmountHolder.setVisibility(View.VISIBLE);
                        mOfflineTagTextView.setText(restut.getData().getActName());
                        tvReduiceAmount.setText("-￥" + PriceUtils.formatPrice(restut.getData().getSubMoney(), false));
                        mReduiceAmount = restut.getData().getSubMoney();
                        mPromotionData = restut.getData();
                        double amont = mOriginPayMoney - restut.getData().getSubMoney();
                        amont = amont <= 0 ? 0.00d : amont;
                        tvRealPayAmount.setText(PriceUtils.formatPrice(amont, true));
                    }
                    initOrder(shopId);
                }, throwable -> {
                    hideLoading();
                });
    }


    @SuppressLint("CheckResult")
    private void getStoreInfo(String shopId) {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", shopId);

        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setShopInfoData(restut);
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 设置店铺基本信息
     *
     * @param restut
     */
    private void setShopInfoData(ShopDetailBean restut) {
        if (restut != null) {
            Glide.with(getContext())
                    .load(restut.getData().getLogoUrl())
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(mStorePictureIV);

            shopName = restut.getData().getDepartmentName();
            mStoreNameTV.setText(shopName);
            mStoreDescTV.setText(restut.getData().getDesc());
            if (TextUtils.isEmpty(restut.getData().getPromTag())) {
                mOfflineDescTextView.setVisibility(View.GONE);
            } else {
                mOfflineDescTextView.setVisibility(View.VISIBLE);
                mOfflineDescTextView.setText(restut.getData().getPromTag());
            }
            //单店铺时把店铺信息传递到支付成功页面
            mMerchantList = new CheckoutBean.MerchantList();
            mMerchantList.setOperateType(restut.getData().getOperateType());

            if (!TextUtils.isEmpty(restut.getData().getOfflineRuleDesc())) {
                mReduiceAmountHolder.setVisibility(View.VISIBLE);
                mOfflineDescTextView.setText(restut.getData().getOfflineRuleDesc());
                if (!TextUtils.isEmpty(restut.getData().getPromTag())) {
                    mOfflineTagTextView.setText(restut.getData().getPromTag());
                }
            } else {
                mReduiceAmountHolder.setVisibility(View.GONE);
                mPaymentTipsTV.setVisibility(View.GONE);
            }
        }
    }

    @SuppressLint("CheckResult")
    private void initOrder(String shopId) {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 0);
        options.put("pageNo", 1);
        options.put("pageSize", 15);
        options.put("companyId", "2100001");
        options.put("merchantId", "2107110000017220");
        options.put("productTotalAmount", mOriginPayMoney);
        options.put("storeId", shopId);
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance().getNewApiService()
                .offlineCouponList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    allCouponData = result.getData();
                    mCouponDataList = result.getData().getAvailable().getOrderCoupons();
                    mNoCouponDataList = result.getData().getNoavailable().getOrderCoupons();
                    bindPaybillCoupons(result.getData());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void userCoupon(String shopId,List<String> couponCodes) {
        Map<String, Object> options = new HashMap<>();
        options.put("channel", 123);
        options.put("couponCodes", couponCodes);
        options.put("modeType", 0);
        options.put("pageNo", 1);
        options.put("pageSize", 15);
        options.put("companyId", "2100001");
        options.put("merchantId", "2107110000017220");
        options.put("productTotalAmount", mOriginPayMoney);
        options.put("storeId", shopId);
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance().getNewApiService()
                .offlineCouponList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindPaybillCoupons(OfflineInitOrderBean.DataBean data) {
        CornerBorderDrawable corner = new CornerBorderDrawable();
        corner.setBorderWidth(SizeUtil.pxFormDip(1, getContext()));
        corner.setBorderColor(getContext().getResources().getColor(R.color.color_ff101b));
        corner.setCornerRadius(SizeUtil.pxFormDip(3, getContext()));
        corner.attachView(tvCouponsCount);
        if (0.0d != mOriginPayMoney) {
            tvCouponsCount.setVisibility(View.VISIBLE);
            tvCouponsCount.setText("可用" + data.getAvailableCount() + "张");
        } else {
            tvCouponsCount.setVisibility(View.GONE);
        }

        mCouponsLy.setVisibility(data.getAvailableCount() == 0 ? View.GONE : View.VISIBLE);
        onConpouSelected(mCouponDataList);
        mCouponsLy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(edOriginAmount.getText().toString().trim())) {
                    ToastUtil.alert(getContext(), "请输入消费金额");
                    return;
                }
                if(mDialog == null){
                    mDialog = new NewStorePayCouponDialog(getContext(), allCouponData, NewServiceShopPaymentFragment.this, new QRCodeScanFragment.OnScanResultListener() {
                        @Override
                        public void onScanResult(int type, String result) {
                            mDialog.show();
                            mDialog.setScanResult(result);
                        }

                        @Override
                        public int describeContents() {
                            return 0;
                        }

                        @Override
                        public void writeToParcel(Parcel dest, int flags) {

                        }
                    }, NewServiceShopPaymentFragment.this, mOriginPayMoney,shopId);
                }
                mDialog.show();
            }
        });
    }


    /**
     * 提交订单
     */
    @SuppressLint("CheckResult")
    private void startPaymentPage() {
        if (mOriginPayMoney <= 0) {
            showToast("请输入大于0的金额");
            return;
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("orderSysSource", 110001);
        options.put("channel", 2);
        double couponsAmount = 0.0d;

        ArrayList<Long> coupons = new ArrayList<>();
        ArrayList<OfflineCouponListItemBean> offlineCouponList = new ArrayList<>();
        for (CouponItemBean couponItemBean : selectDataList){
            coupons.add(couponItemBean.getCouponId());
            offlineCouponList.add(new OfflineCouponListItemBean(couponItemBean.getfTypeId(),couponItemBean.getCouponCode(),couponItemBean.getCouponId()));
            if(couponItemBean.getCouponDiscountType() == 1){
                couponsAmount = mOriginPayMoney * (1 - couponItemBean.getCouponValue());
            }else {
                couponsAmount += couponItemBean.getCouponValue();
            }
        }
        if (couponsAmount > mOriginPayMoney - mReduiceAmount) {
            couponsAmount = mOriginPayMoney - mReduiceAmount;
        }
        options.put("couponAmount", couponsAmount);
        options.put("couponIds", coupons);
        options.put("offlineCouponList", offlineCouponList);
        options.put("productTotalAmount", mOriginPayMoney);
        options.put("promotionId", mPromotionData == null ? "" : mPromotionData.getPromotionId());
        options.put("promotionAmount", mReduiceAmount);
        options.put("promotionName", mOfflineDescTextView.getText().toString());
        options.put("promotionType", mPromotionData == null ? "" : mPromotionData.getPromotionType());

        options.put("storeId", shopId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .offlineCreateOrder(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && !result.isSuccessful()) {
                        showToast(result.getMessage());
                        return;
                    }
                    OrderCodeBean orderCodeBean = result.getData();
                    if (null == orderCodeBean || null == orderCodeBean.getOrderCode()) {
                        ToastUtil.alert(getActivity(), "下单失败");
                        return;
                    }
                    if (mOriginPayMoney - mReduiceAmount - mCouponsAmount > 0) {
                        startWithPop(PaymentFragment.newInstance(orderCodeBean.getOrderCode(), mMerchantList));
                    } else {
                        //如果金额为0则不应该跳转到收银台，直接显示支付成功
                        getInnerInfo(orderCodeBean);
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    //当前需要支付的金额相关
    InternalAmountInfo amountInfo;

    @SuppressLint("CheckResult")
    private void getInnerInfo(OrderCodeBean orderCodeBean) {
        showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("tid", orderCodeBean.getOrderCode());
        options.put("amount", 0);
        options.put("needPayAmount", 0);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPaymentDetailSec(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
//                    amountInfo = result;
//                    getPaymentInfoByChannel(orderCodeBean);
                    showToast("支付成功");
                    startWithPop(PaymentResultFragment.newInstance(orderCodeBean.getOrderCode(), mMerchantList, "0.0"));
                }, throwable -> {
                    showToast(throwable.getMessage());
                    hideLoading();
                });
    }


    @Override
    public void onConpouSelected(List<CouponItemBean> dataList) {
        mCouponsAmount = 0.0d;
        selectDataList.clear();
        int selectNum = 0;
        List<String> couponCodes = new ArrayList<>();
        for(CouponItemBean couponItemBean : dataList){
            if(couponItemBean.getSelected() == 1){
                selectNum++;
                if(couponItemBean.getCouponDiscountType() == 1){
                    mCouponsAmount = mOriginPayMoney * (1 - couponItemBean.getCouponValue());
                }else {
                    mCouponsAmount += couponItemBean.getCouponValue();
                }
                couponCodes.add(couponItemBean.getCouponCode());
                selectDataList.add(couponItemBean);
            }
        }
        if (selectNum == 0) {
            double amount = mOriginPayMoney - mReduiceAmount;
            tvRealPayAmount.setText("￥ " + (amount <= 0 ? 0.00 : PriceUtils.formatPrice(amount, false)));
            tvCouponsAmount.setText("请选择使用优惠券");
            tvCouponsAmount.setTextColor(Color.parseColor("#cccccc"));
            tvCouponsCount.setText("可用" + allCouponData.getAvailable().getNumber() + "张");
        } else {
            /*int selectNum = 0;
            List<String> couponCodes = new ArrayList<>();
            if (null != platformCoupon) {
                mCouponsAmount += platformCoupon.getCouponValue();
                selectNum++;
                couponCodes.add(platformCoupon.getCouponCode());
            }
            if (null != storeCoupon) {
                mCouponsAmount += storeCoupon.getCouponValue();
                selectNum++;
                couponCodes.add(storeCoupon.getCouponCode());
            }
            if (null != payOrderCoupon) {
                mCouponsAmount += payOrderCoupon.getCouponValue();
                selectNum++;
                couponCodes.add(payOrderCoupon.getCouponCode());
            }*/
            tvCouponsCount.setText("已选" + selectNum + "张");
            tvCouponsAmount.setText("-￥" + mCouponsAmount);
            tvCouponsAmount.setTextColor(Color.parseColor("#ff101b"));
            double amount = mOriginPayMoney - mReduiceAmount - mCouponsAmount;
            if (amount < 0) {
                mCouponsAmount = mOriginPayMoney - mReduiceAmount;
            }
            tvRealPayAmount.setText("￥ " + (amount <= 0 ? 0.00 : PriceUtils.formatPrice(amount, false)));

            userCoupon(shopId,couponCodes);
        }
    }
}
