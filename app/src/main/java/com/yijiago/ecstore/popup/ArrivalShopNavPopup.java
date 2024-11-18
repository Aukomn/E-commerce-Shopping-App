package com.yijiago.ecstore.popup;

import android.Manifest;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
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
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.messagecenter.activity.CustomerServiceActivity;
import com.yijiago.ecstore.messagecenter.bean.MessageNotifyBean;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;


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
public class ArrivalShopNavPopup extends BasePopupWindow {

    View mMessageLy;
    View mCustomerServiceLy;
    View mStoreQualification;
    String mShopId;
    BadgeValueTextView mMessageBadgeTV;

    private List<ConnectBean> connectBeans = new ArrayList<>();//联系商家弹窗需要的数据，包括电话号码、客服id
    /**
     * 第一个电话
     */
    private String telPhone1;

    View.OnClickListener mListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_message:
                    doGoMessageCenter();
                    break;
                case R.id.ly_customer_service:
                    doContactCustomerService();
                    break;
                case R.id.ly_store_qualification:
                    doStoreQualification();
                    break;
            }
            dismiss();
        }
    };

    BaseFragment mFragment;

    public ArrivalShopNavPopup(Context context, BaseFragment fragment,String mShopId) {
        super(context);
        setOutSideDismiss(true);
        setOutSideTouchable(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);

        this.mFragment = fragment;
        this.mShopId = mShopId;

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_arrival_shop_nav);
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
        mMessageLy = findViewById(R.id.ly_message);
        mMessageLy.setOnClickListener(mListener);

        mCustomerServiceLy = findViewById(R.id.ly_customer_service);
        mCustomerServiceLy.setOnClickListener(mListener);

        mStoreQualification = findViewById(R.id.ly_store_qualification);
        mStoreQualification.setOnClickListener(mListener);

        mMessageBadgeTV = findViewById(R.id.tv_message_badge);

        getMsgCount();
        getShopInfo();
    }

    private void getMsgCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    if(MsgCountBean.getUnReadMsgCount() > 0){
                        mMessageBadgeTV.setText(MsgCountBean.getUnReadMsgCount()+"");
                        if(MsgCountBean.getUnReadMsgCount() > 99){
                            mMessageBadgeTV.setText("99+");
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取页面数据
     */
    private void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {

                    if (restut.getData() != null) {
                        String s1 = restut.getData().getTelPhone1();
                        telPhone1 = s1;
                        if (!TextUtils.isEmpty(s1)) {
                            connectBeans.add(new ConnectBean(s1, ""));
                        }
                        String s2 = restut.getData().getTelPhone2();
                        if (!TextUtils.isEmpty(s2)) {
                            connectBeans.add(new ConnectBean(s2, ""));
                        }
                        String s3 = restut.getData().getTelPhone3();
                        if (!TextUtils.isEmpty(s3)) {
                            connectBeans.add(new ConnectBean(s3, ""));
                        }
                        String groupId = restut.getData().getCsTekGroupId();
                        if (!TextUtils.isEmpty(groupId)) {
                            connectBeans.add(new ConnectBean("", groupId));
                        }
                    }
                }, throwable -> {
                });
    }

    private void doGoMessageCenter() {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            mFragment.start(new MessageCenterFragment());
        });
    }

    private void doContactCustomerService() {
        //mFragment.getActivity().startActivity(CustomerServiceActivity.newInstance(mFragment.getActivity()));
        //联系商家tab点击
        if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
            doContractMerchant(telPhone1);
        } else if (connectBeans.size() > 1) {
            ConnectPop connectPop = new ConnectPop(mFragment);
            connectPop.setData(connectBeans);
            connectPop.showPopupWindow();
        }
    }

    private void doStoreQualification() {
        RequestBody requestBody = RequestBody.create(MediaType.parse("text/plain"), mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getShopInfo(requestBody)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    ArrayList<String> pics = new ArrayList<>();
                    try {
                        if(result.getData().getListObj() != null && !result.getData().getListObj().isEmpty()){
                            for(ServiceShopInfoBean.DataBean.Item item : result.getData().getListObj()){
                                pics.add(item.getFileUrl());
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    mFragment.start(ServiceShopQualificationsFragment.getInstance(pics));
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    /**
     * 拨打商家电话
     *
     * @param mobile
     */
    protected void doContractMerchant(String mobile) {
        if (TextUtils.isEmpty(mobile)) {
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打" + mobile);
        promptPopup.setConfirmText("确定");
        promptPopup.withConfirmClick(new View.OnClickListener() {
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

                                AppUtil.makeSafePhoneCall(getContext(), mobile);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        }, true);
        promptPopup.showPopupWindow();
    }


}
