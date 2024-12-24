package cn.walmart.app.order.fragment;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.amap.api.maps2d.model.LatLng;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.ErrorCode;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.RemarkEvent;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.order.o2ohome.model.Ext;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.OrderCodeBean;
import cn.walmart.app.order.platform.dialog.CouponListDialog;
import cn.walmart.app.pay.fragment.PaymentFragment;
import cn.walmart.app.pay.fragment.PaymentResultFragment;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ToastUtil;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 订单确认页基类
 * <p>
 * 该类为四个订单确认的基类
 * 统一处理了一下功能：
 * 1、选择发票
 * 2、处理返回或物理返回键的提示弹框
 * 3、提交订单接口
 * 4、initOrder接口异常的提示框
 *
 * 子类：
 * 1、HomeCheckoutFragment
 * 2、GroupBuyCheckoutFragment
 * 3、PlatformCheckoutFragment
 * 4、ServiceCheckoutFragment
 */

@SuppressLint("CheckResult")
public abstract class CheckoutBaseFragment extends BaseFragment {
    public static final String TAG="Checkout_";
    protected static final String EXTRA_CART_IDS = "cartIds";
    protected static final String EXTRA_GROUPON_ID = "communityGrouponId";
    public static final String EXTRA_CART_SKUS_VALUE = "skus_value";
    public static final String EXTRA_BUSINESS_TYPE = "extra_business_type";
    public static final String EXTRA_RECEIVER_ID_TYPE = "extra_receiver_id_type";

    /**
     * 是否取消了所有的优惠券
     */
    public int defalutCoupons = 1;

    /**
     * 当前优惠券
     */
    public static CheckoutBean.AllCoupon mCurAllCoupon;

    /**
     * 当前类页面数据
     */
    protected CheckoutBean mCurrentBean;

    /**
     * 单店铺的店铺信息，支付成功页面用
     */
    protected CheckoutBean.MerchantList mMerchantList;

    /**
     * 联盛团活动促销id
     */
    protected long mCommunityGrouponId;

    /**
     * 立即购买的标识
     */
    protected int mBusinessType;

    /**
     * skusVlaue 值
     */
    protected String mSkusVlaue;

    /**
     * 选择店铺优惠券
     */
    protected CouponListDialog couponListDialog;

    protected void showCouponsListPopup() {
        /*//数据装换
        if (mCurrentBean != null) {
            if (defalutCoupons == 1) {
                mCurAllCoupon = getAllCoupon();
            }
        }
        couponListDialog = new CouponListDialog(getContext(), this, mCurAllCoupon);
        couponListDialog.setOnKeyLister(new CouponListDialog.OnKeyLister() {
            @Override
            public void onCallBack() {

            }
        });
        if (!couponListDialog.isVisible()) {
            couponListDialog.showDialog(getChildFragmentManager());
        }*/
    }

    /**
     * 获取所有的优惠券数据
     */
   /* public CheckoutBean.AllCoupon getAllCoupon() {
        String jsonString = "";
        if (mCurrentBean != null) {
            jsonString = JSON.toJSONString(mCurrentBean.getAllCoupon());
        }
        CheckoutBean.AllCoupon allCoupon = null;
        if (!TextUtils.isEmpty(jsonString)) {
            allCoupon = JSON.parseObject(jsonString, CheckoutBean.AllCoupon.class);
        }
        return allCoupon;
    }*/

    /**
     * 子类接口请求公用参数
     */
    protected Map<String, Object> getOptions() {
        Map<String, Object> options = new HashMap<>();

        /*options.put("platformId", "3");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }*/
        return options;
    }

    /**
     * 刷新订单确认页信息
     */
    protected void refreshOrderSureInfo() {
        refreshOrderSureInfo(true, true);
    }

    /**
     * 刷新订单确认页信息
     *
     * @param isRefreshData 是需要刷新页面数据 true 刷新   false不刷新
     */
    protected void refreshOrderSureInfo(boolean isRefreshData) {
        refreshOrderSureInfo(true, isRefreshData);
    }

    public boolean refreshExt;
    /**
     * 刷新订单确认页信息
     *
     * @param isShowLoading 是否显示loading true 显示loading false 不显示loading
     * @param isRefreshData 是需要刷新页面数据 true 刷新   false不刷新
     */
    protected void refreshOrderSureInfo(boolean isShowLoading, boolean isRefreshData) {
        refreshExt = true;
        if (isShowLoading) {
            DialogUtil.showYJGLoadingDialog(getContext());
        }
        Map<String, Object> options = getOptions();
        RetrofitClient.getInstance().getNewApiService()
                .refreshOrderSureInfo(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<CheckoutBean>(_mActivity) {

                    @Override
                    public void onSuccess(CheckoutBean checkoutBean) {
                        DialogUtil.dismissYJGLoadingDialog();
                        if (isRefreshData) {
                            refreshOrderSuccess(checkoutBean);
                        }
                        setCommitButton(true);
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                        DialogUtil.dismissYJGLoadingDialog();
                        setCommitButton(false);
                    }
                });
    }

    /**
     * 刷新订单接口成功的回调
     */
    public abstract void refreshOrderSuccess(CheckoutBean checkoutBean);

    public abstract void setCommitButton(boolean enabled);

    ///最后的点击时间
    private long mLastTouchTime = 0;
    /**
     * 提交订单
     */
    protected void startPaymentPage() {
        //防止点快多次提交订单
        long time = System.currentTimeMillis();
        if(time - mLastTouchTime < 2000){
            return;
        }
        mLastTouchTime = time;

        /*DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "0");

        HttpObserver<OrderCodeBean> httpObserver = new HttpObserver<OrderCodeBean>(_mActivity) {
            @Override
            public void onSuccess(OrderCodeBean orderCodeBean) {
                DialogUtil.dismissYJGLoadingDialog();

                double amount = -1;
                int selectCouponCount = 0;
                if (mCurrentBean != null) {
                    amount = mCurrentBean.getAmount();//结算金额
                    selectCouponCount = mCurrentBean.getAllCoupon() != null ? mCurrentBean.getAllCoupon().getSelectedCount() : 0;
                }
                if (amount == 0 && selectCouponCount > 0) {
                    //如果使用优惠券支付0元，点击提交订单跳转到支付成功页
                    showToast("支付成功");
                    startWithPop(PaymentResultFragment.newInstance(orderCodeBean.getOrderCode(), mMerchantList, orderCodeBean.getAmount() + ""));
                } else if (orderCodeBean != null && orderCodeBean.getAmount() > 0) {
                    startWithPop(PaymentFragment.newInstance(orderCodeBean.getOrderCode(), mMerchantList));
                } else {
                    //如果金额为0则不应该跳转到收银台，直接显示支付成功
                    ToastUtil.alertCenter(getContext(), "支付成功");
                    pop();
                }
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                *//*if (ErrorCode.CODE_130029.equals(code) || ErrorCode.CODE_130020.equals(code) || ErrorCode.CODE_130053.equals(code)
                        || ErrorCode.CODE_10200002.equals(code) || ErrorCode.CODE_130055.equals(code)) {
                    confirmCancelCatDialog(code, message);
                }*//*
                confirmCancelCatDialog(code, message);
            }
        };
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .submitOrder(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);*/
    }

    /**
     * 返回确认弹框
     */
    protected void confirmCancelSettlement() {
        pop();
        /*new PromptNewPopup(getContext()).setImg()
                .setContent("介么多的折扣，您确定要错过吗？")
                .setLeftText("忍痛拒绝")
                .setRightText("我再瞅瞅")
                .withLeftClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        activateWalletSavings("");
                        pop();
                    }
                })
                .showPopupWindow();*/
    }

    private void activateWalletSavings(String activityCode) {
        Map<String, Object> options = getOptions();
        Ext ext = new Ext();
        ext.setActivityCode(activityCode);
        options.put("ext", ext);
        RetrofitClient.getInstance()
                .getNewApiService()
                .activateWalletSavings(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 订单中存在库存不足，已下架或超出限购数量商品，请返回查看
     */
    protected void confirmCancelCatDialog(String code, String message) {
        Log.d(TAG,"error code:"+code+" isResumed:"+this.isResumed());
        if (TextUtils.isEmpty(message)) {
            message = "订单中存在库存不足，已下架或超出限购数量商品，请返回查看";
        }
        if("130029".equals(code)){
            message = "因收货地址变更，商品信息有变化，请返回购物车重新确认";
        }
        if("130401".equals(code)||"130213".equals(code)||"130309".equals(code)){
            message = "商品信息有变化，请返回购物车重新确认";
        }
        if("280094".equals(code)){
            if(!this.isResumed()){
                return;
            }
            message = "结算页停留时间过长，请返回购物车，重新提交";
        }
        new PromptNewPopup(getContext())
                .setContent(message)
                .setRightText("返回购物车")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pop();
                    }
                })
                .setOutSideDismiss(false)
                .showPopupWindow();
    }

    /**
     * 获取团长id
     */
    protected String getCaptainId() {
        return CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }
}
