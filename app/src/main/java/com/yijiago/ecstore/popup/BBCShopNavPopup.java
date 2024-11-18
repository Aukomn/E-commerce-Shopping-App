package com.yijiago.ecstore.popup;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.event.MainTabSelectEvent;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 进店快速功能导航弹窗
 * 1. 消息
 * 2. 客服
 * 3. 店铺资质
 */
public class BBCShopNavPopup extends BasePopupWindow {

    View mMessageLy;
    View mCustomerServiceLy;
    View mStoreQualification;
    BadgeValueTextView mMessageBadgeTV;

    View.OnClickListener mListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_home:
                    doGoHome();
                    break;
                case R.id.ly_cart:
                    doGoCart();
                    break;
                case R.id.ly_me:
                    doGoMine();
                    break;
            }
            dismiss();
        }
    };

    BaseFragment mFragment;

    public BBCShopNavPopup(Context context, BaseFragment fragment) {
        super(context);
        setOutSideDismiss(true);
        setOutSideTouchable(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);

        this.mFragment = fragment;

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_bbc_shop_nav);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getScaleAnimation(0f, 1.0f, 0f, 1.0f
                , Animation.RELATIVE_TO_SELF, 0.8f, Animation.RELATIVE_TO_SELF, 0f);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getScaleAnimation(1.0f, 0f, 1.0f, 0f
                , Animation.RELATIVE_TO_SELF, 0.8f, Animation.RELATIVE_TO_SELF, 0f);
    }

    private void initView() {
        mMessageLy = findViewById(R.id.ly_home);
        mMessageLy.setOnClickListener(mListener);

        mCustomerServiceLy = findViewById(R.id.ly_cart);
        mCustomerServiceLy.setOnClickListener(mListener);

        mStoreQualification = findViewById(R.id.ly_me);
        mStoreQualification.setOnClickListener(mListener);

        mMessageBadgeTV = findViewById(R.id.tv_message_badge);

        getCartCount();
    }

    /**
     * 获取购物车数量
     */
    @SuppressLint("CheckResult")
    private void getCartCount() {
        //判断是否登录
        if (!AccountHelper.getInstance().isLogin()) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance().getNewApiService()
                .getCartCount(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() > 0) {
                        if (result.getData() > 99) {
                            mMessageBadgeTV.setText("99+");
                        } else {
                            mMessageBadgeTV.setText(result.getData() + "");
                        }
                    }
                }, throwable -> {
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    private void doGoHome() {
        EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_HOME));
        if (mFragment != null) {
            mFragment.popTo(MainFragment.class, false);
        }
    }

    private void doGoMine() {
        EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
        if (mFragment != null) {
            mFragment.popTo(MainFragment.class, false);
        }
    }

    private void doGoCart() {
        EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_CART));
        if (mFragment != null) {
            mFragment.popTo(MainFragment.class, false);
        }
    }

}
