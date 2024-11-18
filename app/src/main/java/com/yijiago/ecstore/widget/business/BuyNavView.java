package com.yijiago.ecstore.widget.business;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;
import com.yijiago.ecstore.platform.home.bean.PreSaleVO;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.greenrobot.eventbus.EventBus;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class BuyNavView extends FrameLayout {

    View mServiceLy;

    View mShopCartLy;

    View mSoldOutLy;

    ImageView mHomeIV;

    BadgeValueTextView mCartBadgeTV;

    StateButton mAddCartBtn;

    StateButton mBuyNowBtn;

    View mActiveLy;

    TextView mActiveStateTV;

    TimerWidget mActiveTimerLy;

    BaseFragment mFragment;

    GoodsDetail mGoodsDetail;

    //GoodsStandardsPopup mStandardsPopup;

    OnUpdateStandards mUpdateStandards;

    OnClickListener onClickListener = new OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_home:

                    doGoHome();
                    break;
                case R.id.ly_service:

                    doCallService();
                    break;
                case R.id.ly_cart:

                    doGoCart();
                    break;
                case R.id.btn_add_cart:

                    addGoodsToCart(false);
                    break;

                case R.id.btn_buying_now:

                    addGoodsToCart(true);
                    break;
            }
        }
    };

    public BuyNavView(@NonNull Context context) {
        this(context, null);
    }

    public BuyNavView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BuyNavView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        View.inflate(getContext(), R.layout.layout_buying, this);

        findViewById(R.id.ly_home).setOnClickListener(onClickListener);

        mSoldOutLy = findViewById(R.id.btn_sold_out);

        mServiceLy = findViewById(R.id.ly_service);
        mServiceLy.setOnClickListener(onClickListener);

        mShopCartLy = findViewById(R.id.ly_cart);
        mShopCartLy.setOnClickListener(onClickListener);

        mCartBadgeTV = findViewById(R.id.tv_cart_badge);

        mAddCartBtn = findViewById(R.id.btn_add_cart);
        mAddCartBtn.setOnClickListener(onClickListener);

        mBuyNowBtn = findViewById(R.id.btn_buying_now);
        mBuyNowBtn.setOnClickListener(onClickListener);

        mActiveLy = findViewById(R.id.ly_active);
        mActiveStateTV = findViewById(R.id.tv_active_state);
        mActiveTimerLy = findViewById(R.id.ly_active_timer);

        mCartBadgeTV.setText(String.valueOf(AccountHelper.getInstance().getShopcart().getCount()));

        mHomeIV = findViewById(R.id.iv_home);
    }

    private void doCallService() {
        final String phone = mGoodsDetail.getShop().getMobile();
        if (TextUtils.isEmpty(phone)) {
            ToastUtil.alert(getContext(), "");
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打" + phone);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(new OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(mFragment.getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();

                Dexter.withActivity(mFragment.getActivity())
                        .withPermission(Manifest.permission.CALL_PHONE)
                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                super.onPermissionGranted(response);

                                AppUtil.makeSafePhoneCall(getContext(), phone);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        }, true);
        promptPopup.showPopupWindow();
    }

    public void setFragment(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void setGoodsDetail(GoodsDetail goodsDetail) {
        this.mGoodsDetail = goodsDetail;

        updateState();
    }

    public void setUpdateStandards(OnUpdateStandards updateStandards) {
        this.mUpdateStandards = updateStandards;
    }

    /**
     * @param isImmediately 是否立即购买
     * @param isBuying
     */
    public void showStandardPopup(boolean isImmediately, boolean isBuying) {
        /*if (mStandardsPopup == null) {
            mStandardsPopup = new GoodsStandardsPopup(getContext());
            mStandardsPopup.setGoodsDetail(mGoodsDetail);
            mStandardsPopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                @Override
                public void onDismiss() {
                    mUpdateStandards.onUpdateStandards(mStandardsPopup.getSelectedSpannable());
                }
            });
        }
        String confirmDesc;
        if (isImmediately) {
            confirmDesc = "立即购买";
        } else if (isBuying) {
            confirmDesc = "加入购物车";
        } else {
            confirmDesc = "确定";
        }

        mStandardsPopup.showPopupWindow();
        mStandardsPopup.setConfirmDescription(confirmDesc);
        mStandardsPopup.setOnConfirmClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mStandardsPopup.isCompletionStandards()) {
                    mStandardsPopup.dismiss();

                    doAddGoodsToCart(isImmediately, mStandardsPopup.getSkuId(), mStandardsPopup.getBuyNumber());
                } else {
                    Run.alert(getContext(), "请选择完整规格信息");
                }
            }
        });*/
    }

    private void updateState() {
        final int goodsType = getGoodsType();

        final boolean isService = GoodsDetail.ItemBean.TYPE_SERVICE == goodsType;

        mShopCartLy.setVisibility(GoodsDetail.ItemBean.TYPE_SERVICE == goodsType ? View.GONE : View.VISIBLE);
        mAddCartBtn.setVisibility(GoodsDetail.ItemBean.TYPE_SERVICE == goodsType ? View.GONE : View.VISIBLE);
        mBuyNowBtn.setVisibility(GoodsDetail.ItemBean.TYPE_RUSH == goodsType ? View.GONE : View.VISIBLE);
        mActiveLy.setVisibility(GoodsDetail.ItemBean.TYPE_RUSH == goodsType ? View.VISIBLE : View.GONE);

        setActiveInfo(mGoodsDetail);

        final boolean isSoldOut = mGoodsDetail.getItem().getRealStore() == 0;
        mSoldOutLy.setVisibility(isSoldOut ? View.VISIBLE : View.GONE);
    }

    private void setActiveInfo(GoodsDetail goodsDetail) {
        final PreSaleVO preshellDetail = goodsDetail.getPreshellDetail();
        if (preshellDetail != null) {
            final long start_time = preshellDetail.getStart_time() * 1000;
            final long end_time = preshellDetail.getEnd_time() * 1000;
            final long currentTimeMillis = System.currentTimeMillis();

            final boolean isStarted = currentTimeMillis >= start_time;
            final boolean isEnded = currentTimeMillis > end_time;

            mShopCartLy.setVisibility(View.GONE);
            mAddCartBtn.setVisibility(View.GONE);
            mBuyNowBtn.setVisibility(isStarted && !isEnded ? View.VISIBLE : View.GONE);
            mActiveLy.setVisibility(isStarted && !isEnded ? View.GONE : View.VISIBLE);

            if (isEnded) {
                mActiveStateTV.setText("活动已结束");
                mActiveLy.setBackgroundResource(R.color.color_b1b1b1);
                mActiveTimerLy.setVisibility(View.GONE);
            } else if (isStarted) {
                final long countdownTime = currentTimeMillis - start_time;
                mActiveStateTV.setText("距结束还有");
                mActiveTimerLy.start(countdownTime);
                mActiveTimerLy.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                        .setShowDay(countdownTime > 24 * 60 * 60 * 1000)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
                mActiveTimerLy.setOnCountdownEndListener(cv -> {
                    Timber.i("活动结束了");

                    setActiveInfo(mGoodsDetail);
                });
            } else {
                final long countdownTime = start_time - currentTimeMillis;
                mActiveStateTV.setText("距开始还有");
                mActiveTimerLy.start(countdownTime);
                mActiveTimerLy.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                        .setShowDay(countdownTime > 24 * 60 * 60 * 1000)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
                mActiveTimerLy.setOnCountdownEndListener(cv -> {
                    Timber.i("活动开始了");

                    setActiveInfo(mGoodsDetail);
                });
            }
        }
    }

    private int getGoodsType() {
        int goodsType = GoodsDetail.ItemBean.TYPE_NORMAL;
        if (mGoodsDetail != null) {
            goodsType = mGoodsDetail.getItem().getGoodsType();
        }
        return goodsType;
    }

    private void doGoHome() {
        final int goodsType = getGoodsType();

        if (goodsType == GoodsDetail.ItemBean.TYPE_MARKETS) {
            mFragment.popTo(CmsFormatFragment.class, false);

            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_MARKETS)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(CmsFormatFragment.TAB_INDEX_HOME));
        } else {
            mFragment.popTo(MainFragment.class, false);

            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_HOME));
        }
    }

    private void doGoCart() {
        //mFragment.start(YJGShopcartFragment.newInstance(true));
    }

    private void addGoodsToCart(boolean isImmediately) {
        AccountHelper.getInstance().doLoginIfNeed(mFragment,currentFragment -> {
            if (mGoodsDetail.getItem().hasStandardsInfo()) {
                showStandardPopup(isImmediately, true);
            } else {
                doAddGoodsToCart(isImmediately, mGoodsDetail.getItem().getDefault_sku_id(), 1);
            }
        });
    }

    @SuppressLint("CheckResult")
    private void doAddGoodsToCart(boolean isImmediately, String skuId, int count) {
        /*DialogUtil.showLoadingDialog(getContext());

        final String mode = isImmediately ? CartMode.MODE_FASTBUY : CartMode.MODE_CART;

        RetrofitClient.getInstance()
                .getApiService()
                .addGoodsToCart(mode, skuId, count)
                .map(new ResultTransformFunction<>())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(addGoods -> {
                    DialogUtil.dismissLoadingDialog();

                    if (!isImmediately) {
                        Run.alert(getContext(), "加入购物车成功");

                        Shopcart shopcartInfo = AccountHelper.getInstance().getShopcart();

                        shopcartInfo.add(skuId, count);

                        mCartBadgeTV.setText(String.valueOf(shopcartInfo.getCount()));
                    } else {
                        if (mGoodsDetail.getShop().isService()) {
                            mFragment.start(new ServiceCheckoutFragment());
                        } else if (mGoodsDetail.getShop().isOversea()) {
                            mFragment.start(CheckoutFragment.newInstance(mode, Trade.TYPE_OVERSEA, null));
                        } else {
                            mFragment.start(CheckoutFragment.newInstance(mode, Trade.TYPE_NORMAL, null));
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());

                    Run.alert(getContext(), throwable.getMessage());
                });*/
    }

    public interface OnUpdateStandards {
        void onUpdateStandards(String spannable);
    }

}
