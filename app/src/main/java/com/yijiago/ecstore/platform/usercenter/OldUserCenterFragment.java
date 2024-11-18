package com.yijiago.ecstore.platform.usercenter;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.sobot.chat.activity.WebViewActivity;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.fragment.GetCouponFragment;
import com.yijiago.ecstore.coupon.fragment.MyCouponFragment;
import com.yijiago.ecstore.depositcard.fragment.DepositCardPageFragment;
import com.yijiago.ecstore.group.bean.GroupAchievementBean;
import com.yijiago.ecstore.group.fragment.CommissionManagementFragment;
import com.yijiago.ecstore.group.fragment.GroupReceivingManagementFragment;
import com.yijiago.ecstore.group.fragment.GroupSaleOrderFragment;
import com.yijiago.ecstore.group.fragment.GroupShareFragment;
import com.yijiago.ecstore.group.fragment.MyCustomerFragment;
import com.yijiago.ecstore.group.fragment.ZiTiManagementFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberCashCouponBean;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.login.fragment.PrivacyAgreementText;
import com.yijiago.ecstore.messagecenter.activity.CustomerServiceActivity;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.aftersales.fragment.AfterSalesListFragment;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.HomeCheckoutFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;
import com.yijiago.ecstore.platform.search.fragment.SearchAllFragment;
import com.yijiago.ecstore.platform.usercenter.adapters.RecommendationItemAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.UserCeneterServiceNavItemAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.UserCenterTeamToolsNavItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.UserCenterHomePageAdPager;
import com.yijiago.ecstore.platform.usercenter.fragment.CardRechargeFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.CommentCenterFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.HelpCenterFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.IntegralFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.MyCollectionFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OpenSuperVipFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.RebateCouponFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.SettingFragment;
import com.yijiago.ecstore.platform.usercenter.model.ServiceNavItem;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopPaymentFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetJumpHelper;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.dialog.IntegralDialog;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 个人中心
 */
public class OldUserCenterFragment extends BaseFragment {

    @BindView(R.id.tv_login_or_register)
    TextView mLoginWithRegisterTV;

    @BindView(R.id.tv_message_badge)
    BadgeValueTextView mMessageBadgeTV;

    @BindView(R.id.tv_pre_payment_badge)
    BadgeValueTextView mPrePaymentBadgeTV;

    @BindView(R.id.tv_pre_receive_badge)
    BadgeValueTextView mPreReceiveBadgeTV;

    @BindView(R.id.tv_distribution_badge)
    BadgeValueTextView mDistributionBadgeTV;

    @BindView(R.id.tv_pre_comment_badge)
    BadgeValueTextView mCommentOrderBadgeTV;

    @BindView(R.id.tv_refund_after_sales_badge)
    BadgeValueTextView mRefundAfterSalesBadgeTV;

    @BindView(R.id.ly_account_info)
    View mAccountInfoLy;

    @BindView(R.id.iv_avatar)
    ImageView mAvatarIV;

    @BindView(R.id.tv_username)
    TextView mUsernameTV;

    @BindView(R.id.tv_vip)
    TextView mVipLevelTV;

    @BindView(R.id.tv_gift_card_label)
    TextView mGiftCardLabelTV;

    @BindView(R.id.symbol)
    TextView mCardSymbolTV;

    @BindView(R.id.fl_recommendation)
    FrameLayout mFlRVHolder;

    @BindView(R.id.service_navigation_rv)
    RecyclerView service_navigation_rv;

    UserCeneterServiceNavItemAdapter serviceNavItemAdapter;

    @BindView(R.id.team_leader_tools_rv)
    RecyclerView team_leader_tools_rv;

    UserCenterTeamToolsNavItemAdapter teamToolsNavItemAdapter;

    @BindView(R.id.ly_tab_bar)
    CommonTabLayout mInnerTabLy;

    @BindView(R.id.ly_captain_performance)
    CardView ly_captain_performance;

    @BindView(R.id.ly_captain_tool)
    CardView ly_captain_tool;

    @BindView(R.id.sale_amount)
    TextView sale_amount;

    @BindView(R.id.deal_amount)
    TextView deal_amount;

    @BindView(R.id.ly_banner)
    Banner lyBanner;

    @BindView(R.id.expected_commission)
    TextView expected_commission;

    @BindView(R.id.collection_good_num)
    TextView collection_good_num;

    @BindView(R.id.collection_shop_num)
    TextView collection_shop_num;

    @BindView(R.id.coupon_num)
    TextView coupon_num;

    @BindView(R.id.group_tv_pre_payment_badge)
    BadgeValueTextView mGroupPrePaymentBadgeTV;

    @BindView(R.id.group_tv_pre_receive_badge)
    BadgeValueTextView mGroupPreReceiveBadgeTV;

    @BindView(R.id.group_tv_distribution_badge)
    BadgeValueTextView mGroupDistributionBadgeTV;

    @BindView(R.id.group_tv_pre_comment_badge)
    BadgeValueTextView mGroupCommentOrderBadgeTV;

    @BindView(R.id.group_tv_refund_after_sales_badge)
    BadgeValueTextView mGroupRefundAfterSalesBadgeTV;


    //服务导航
    List<ServiceNavItem> serviceNavList = new ArrayList<>();

    //团长工具导航
    List<ServiceNavItem> TeamToolsNavList = new ArrayList<>();

    int vipType;

    //是否是团长
    boolean isCaptain;
    String captainName;
    @BindView(R.id.iv_vip)
    ImageView mIvVip;
    @BindView(R.id.tv_validity)
    TextView mTvValidity;
    @BindView(R.id.ll_top_bg)
    LinearLayout mLlTopBg;
    @BindView(R.id.tv_rebate_vouchers_amount_unit)
    TextView mTvRebateVouchersAmountUnit;
    @BindView(R.id.tv_rebate_vouchers_amount)
    TextView mTvRebateVouchersAmount;
    @BindView(R.id.tv_rebate_vouchers_amount_text)
    TextView mTvRebateVouchersAmountText;
    @BindView(R.id.tv_gift_card_amount_unit)
    TextView mTvGiftCardAmountUnit;
    @BindView(R.id.tv_gift_card_amount)
    TextView mTvGiftCardAmount;
    @BindView(R.id.tv_gift_card_amount_text)
    TextView mTvGiftCardAmountText;
    @BindView(R.id.point_amount_label)
    TextView mPointAmountLabel;
    @BindView(R.id.point_amount)
    TextView mPointAmount;
    @BindView(R.id.point_amount_text)
    TextView mPointAmountText;
    @BindView(R.id.tv_integral_amount)
    TextView mTvIntegralAmount;
    @BindView(R.id.tv_integral_amount_text)
    TextView mTvIntegralAmountText;

    @BindView(R.id.card_count)
    BadgeValueTextView card_count;
    @BindView(R.id.iv_card)
    ImageView ivCard;
    @BindView(R.id.tv_text_cash_coupon_amount)
    TextView tvTextCashCouponAmount;

    @OnClick({R.id.iv_message, R.id.iv_settings, R.id.ly_rebate_vouchers_amount, R.id.ly_gift_card_amount,
            R.id.rl_point_amount, R.id.ly_integral_amount, R.id.tv_check_orders, R.id.ly_pre_payment,
            R.id.ly_pre_distribution, R.id.ly_distribution, R.id.ly_consumed_order, R.id.ly_refund_after_sales
            , R.id.coupon_ly, R.id.collection_ly, R.id.store_attention_ly, R.id.membership_code_ly, R.id.tv_section_more, R.id.tv_login_or_register
            , R.id.group_tv_check_orders, R.id.group_ly_pre_payment,
            R.id.group_ly_pre_distribution, R.id.group_ly_distribution, R.id.group_ly_consumed_order, R.id.group_ly_refund_after_sales})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_message:
                // 右上角 - 消息中心
                startMessageIfLogin();
                break;
            case R.id.iv_settings:
                // 右上角 - 设置
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new SettingFragment());
                });
                break;
            case R.id.tv_login_or_register:
                // 登录/注册
                AccountHelper.getInstance().doLoginIfNeed(this, null);
                break;
            case R.id.ly_rebate_vouchers_amount:
                ((SupportFragment) getParentFragment()).start(new RebateCouponFragment());
                break;
            case R.id.ly_gift_card_amount:
                // 电子购物卡
                startWebPageIfLogin(Constant.web.URL_GIFT_CARD);
                break;
            case R.id.rl_point_amount:
                // 积分
                /*IntegralDialog dialog = new IntegralDialog(getContext());
                dialog.show();*/
                ((SupportFragment) getParentFragment()).start(new IntegralFragment());
                break;
            case R.id.ly_integral_amount:
                // 通用储值卡
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new DepositCardPageFragment());
//                    ((SupportFragment) getParentFragment()).start(new YJGOrderRefundFragment());
                });
                // TODO 积分
                break;
            case R.id.tv_check_orders:
                // 查看全部订单 (我的订单)
                startOrdersIfLogin(OrderFragment.TYPE_ALL, false);
                break;
            case R.id.ly_pre_payment:
                // 待付款
                startOrdersIfLogin(OrderFragment.TYPE_WAITE_PAY, false);
                break;
            case R.id.ly_pre_distribution:
                // 待收货
                startOrdersIfLogin(OrderFragment.TYPE_WAITE_SHIP, false);
                break;
            case R.id.ly_distribution:
                // 待使用
                startOrdersIfLogin(OrderFragment.TYPE_SHIPPING, false);
                break;
            case R.id.ly_consumed_order:
                // 待评价
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new CommentCenterFragment());
                });
                break;
            case R.id.ly_refund_after_sales:
                // 退款/售后
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new AfterSalesListFragment());
                });
                break;
            case R.id.collection_ly:
                // 我的收藏 (我的收藏 - 商品)
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(MyCollectionFragment.newInstance(0));
                });
                break;
            case R.id.store_attention_ly:
                // 店铺关注 (我的收藏 - 店铺)
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(MyCollectionFragment.newInstance(1));
                });
                break;
            case R.id.coupon_ly:
                // 优惠劵 (我的优惠券)
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new MyCouponFragment());
                });
                break;
            case R.id.membership_code_ly:
                // 会员码
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new MemberCodeFragment());
                });
                break;
            case R.id.tv_section_more:
                // 团长业绩 - 更多
                ((SupportFragment) getParentFragment()).start(new CommissionManagementFragment());
                break;




            case R.id.group_tv_check_orders:
                // 查看全部订单 (我的订单)
                startOrdersIfLogin(OrderFragment.TYPE_ALL, true);
                break;
            case R.id.group_ly_pre_payment:
                // 待付款
                startOrdersIfLogin(OrderFragment.TYPE_WAITE_PAY, true);
                break;
            case R.id.group_ly_pre_distribution:
                // 待收货
                startOrdersIfLogin(OrderFragment.TYPE_WAITE_SHIP, true);
                break;
            case R.id.group_ly_distribution:
                // 待使用
                startOrdersIfLogin(OrderFragment.TYPE_SHIPPING, true);
                break;
            case R.id.group_ly_consumed_order:
                // 待评价
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new CommentCenterFragment());
//                });

                startCommentCenterList(true);
                break;
            case R.id.group_ly_refund_after_sales:
                // 退款/售后
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new AfterSalesListFragment());
//                });

                startSaleApplyList(true);
                break;

        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center_old;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();

        //会员信息接口，优先执行
        getUserInfo();
        //获取现金券
        loadMemberCashCoupon();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        team_leader_tools_rv.setLayoutManager(new GridLayoutManager(getContext(), 4));
        team_leader_tools_rv.addItemDecoration(new GridItemDecoration.Builder(getContext())
                .horSize(ScreenUtil.dp2px(12))
                .showLastDivider(true)
                .build());

        //广告轮播图banner广告
        getWidgetsInfo();

        //需要登录后再次调用的接口
        //needLoginRequest();
    }

    private int mCaptainSelectPos = 0;

    private void needLoginRequest() {
        //这里的方法在登录状态时都执行了2遍，需要处理一下，要不然很慢啊，待处理

        //不依赖userid的接口

        //是否是团长
        getCheckCaptain();

        //团长业绩
        initChiefAchievement();
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                mCaptainSelectPos = position;
                getCaptainResult(position);
            }
        });

        //依赖userid的接口

        if (AccountHelper.getInstance().getUserInfo() == null
                || AccountHelper.getInstance().getUserInfo().getData() == null
                || AccountHelper.getInstance().getUserInfo().getData().getUserInfo() == null
                || AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId() == null) {
            return;
        }
        String userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();

        //收藏商品数量
        getCollectionGoodsNum();

        //收藏店铺数量
        getCollectionShopsNum();

        //优惠劵数量
        getCouponNum();

        //订单状态数量
        getOrderStatusNum();

        //联盛团状态数量
        getGroupOrderStatusNum();

        //绑定会员信息
        bindAccountInfo();
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if (memberInfoBean != null && memberInfoBean.getData() != null) {
            mzkList(memberInfoBean.getData().getCid());
        }
    }

    /**
     * 获取通用卡数量
     *
     * @param cid
     */
    private void mzkList(String cid) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkList(cid, "Y", "1", "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.getCountNum() == 0) {
                        card_count.setVisibility(View.GONE);
                    } else {
                        card_count.setVisibility(View.VISIBLE);
                        card_count.setText(result.getCountNum() + "");
                    }
                }, throwable -> {
                });
    }

    /**
     * 获取订单数量
     */
    @SuppressLint("CheckResult")
    private void getOrderStatusNum() {
        Map<String, Object> options = new HashMap<>();
        options.put("orderStatus", "");
        options.put("orderType", "");
        options.put("sysSource", "");
        options.put("platformId", "3");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderStatusNum(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    mPrePaymentBadgeTV.setText(result.getUnPay() + "");
                    mPreReceiveBadgeTV.setText(result.getUnReceive() + "");
                    mDistributionBadgeTV.setText(result.getUnUse() + "");
                    mCommentOrderBadgeTV.setText(result.getUnEvaluate() + "");
                    mRefundAfterSalesBadgeTV.setText(result.getIsAfter() + "");
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 联盛团
     */
    @SuppressLint("CheckResult")
    private void getGroupOrderStatusNum() {
        Map<String, Object> options = new HashMap<>();
        options.put("orderStatus", "");
        options.put("orderType", "");
        options.put("sysSource", "");
        options.put("platformId", "3");
        options.put("orderSource", 17);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderStatusNum(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    mGroupPrePaymentBadgeTV.setText(result.getUnPay() + "");
                    mGroupPreReceiveBadgeTV.setText(result.getUnReceive() + "");
                    mGroupDistributionBadgeTV.setText(result.getUnUse() + "");
                    mGroupCommentOrderBadgeTV.setText(result.getUnEvaluate() + "");
                    mGroupRefundAfterSalesBadgeTV.setText(result.getIsAfter() + "");
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 获取优惠券数量
     */
    @SuppressLint("CheckResult")
    private void getCouponNum() {
        Map<String, Object> option = new HashMap<>();
        option.put("couponStatus", "1");
        RetrofitClient.getInstance()
                .getNewApiService()
                .myCouponCount(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    coupon_num.setText(result.getData().getTotalCount() + "");
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getCollectionShopsNum() {
        String userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        RetrofitClient.getInstance()
                .getNewApiService()
                .countFavorite("3", userId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if ("0".equals(result.getCode())) {
                        collection_shop_num.setText(result.getData() + "");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getCollectionGoodsNum() {
        String userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        RetrofitClient.getInstance()
                .getNewApiService()
                .countFavorite("1", userId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if ("0".equals(result.getCode())) {
                        collection_good_num.setText(result.getData() + "");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 检查是否是团长
     */
    @SuppressLint("CheckResult")
    private void getCheckCaptain() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_NAME, checkCaptainBean.getData().getCaptainName());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID, checkCaptainBean.getData().getSelfStationId());
                    if (!TextUtils.isEmpty(checkCaptainBean.getData().getId())) {
                        //是团长
                        isCaptain = true;
                        isCaptainUI(true);
                        //如果是团长才执行
                        getCaptainResult(mCaptainSelectPos);
                        captainName = checkCaptainBean.getData().getCaptainName();
                        //团长工具初始化
                        initTeamTools(checkCaptainBean.getData().getSelfStationId());
                    } else {
                        //不是团长
                        isCaptain = false;
                        isCaptainUI(false);
                    }
                }, throwable -> {
                    hideLoading();
                    //不是团长
                    isCaptain = false;
                    isCaptainUI(false);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getCaptainResult(int type) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCaptainResult(type, "2100001")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(groupAchievementBean -> {
                    hideLoading();
                    initGroupAchievement(groupAchievementBean);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void initGroupAchievement(GroupAchievementBean initGroupAchievement) {
        sale_amount.setText(PriceUtils.formatPrice(initGroupAchievement.getAmount(), false));
        deal_amount.setText(initGroupAchievement.getNum() + "");
        expected_commission.setText(PriceUtils.formatPrice(initGroupAchievement.getEstimateCommission(), false));
    }

    /**
     * 设置是否是团长ui
     */
    public void isCaptainUI(boolean isCaptain) {
        ly_captain_performance.setVisibility(isCaptain ? View.VISIBLE : View.GONE);
        ly_captain_tool.setVisibility(isCaptain ? View.VISIBLE : View.GONE);
        initServiceNav(isCaptain);
    }

    /**
     * 获取用户信息
     */
    @SuppressLint("CheckResult")
    public void getUserInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUserInfo(options)
                .flatMap(account -> {
                    //登录失效状态
                    if ("770012".equals(account.getCode())) {
                        AccountHelper.getInstance().logout();
                        setVipUIState(11);
                    }
                    AccountHelper.getInstance().setUserInfo(account);
                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.mobile", account.getData().getUserInfo().getMobile());

                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", account.getData().getUserInfo().getUserId());

                    Map<String, String> options2 = new HashMap<>();
                    options2.put("idKeyWord", account.getData().getUserInfo().getMobile());
                    options2.put("companyId", "2100001");
                    options2.put("idType", "2");

                    return RetrofitClient.getInstance().getNewApiService()
                            .queryMemberInfo(options2);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {
                    DialogUtil.dismissLoadingDialog();

                    AccountHelper.getInstance().setMemberInfo(memberInfoBean);
                    needLoginRequest();

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Log.v("accc", "333==" + throwable.getMessage());

                    //是否是团长
                    getCheckCaptain();

                    //绑定会员信息
                    bindAccountInfo();
                });
    }


    //现金券
    private void loadMemberCashCoupon() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, String> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mMobile);
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberCashCoupon(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    MemberCashCouponBean memberCashCouponBean = result;
                    tvTextCashCouponAmount.setText("¥" + (StringUtil.isEmpty(memberCashCouponBean.getData()) ? 0 : memberCashCouponBean.getData()));
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });


    }


    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    /**
     * 广告轮播图banner广告
     */
    @SuppressLint("CheckResult")
    private void getWidgetsInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .homeGetGroupBannerList("PERSIONAL_HOME_PAGE", "PERSIONAL_HOME_PAGE", "3")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(widgetsList -> {
                    bindWidgetsInfo(widgetsList);
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }

    /**
     * 设置会员信息
     */
    private void bindAccountInfo() {

        final AccountHelper accountHelper = AccountHelper.getInstance();

        if (AccountHelper.getInstance().isLogin()) {

            final MemberInfoBean memberInfo = accountHelper.getMemberInfo();
            final UserInfoBean userInfo = accountHelper.getUserInfo();

            if (memberInfo == null || memberInfo.getData() == null || memberInfo.getData().getAccntInfoResponseData() == null) {
                return;
            }

            //mMessageBadgeTV.setText(accountHelper.getAccount().getNuread());

            final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
            if (TextUtils.isEmpty(avatar)) {
                mAvatarIV.setImageResource(R.mipmap.default_avatar_icon);
            } else {
                Glide.with(getContext()).load(avatar).placeholder(R.mipmap.default_avatar_icon).into(mAvatarIV);
            }

            mLoginWithRegisterTV.setVisibility(View.GONE);

            mAccountInfoLy.setVisibility(View.VISIBLE);


            if (!TextUtils.isEmpty(userInfo.getData().getUserInfo().getNickname())) {
                mUsernameTV.setText(userInfo.getData().getUserInfo().getNickname());
            } else {
                String phoneNumber = userInfo.getData().getUserInfo().getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                mUsernameTV.setText(phoneNumber);
            }

            setVipState(Integer.parseInt(memberInfo.getData().getCustType()));
            String cmMaxDate = memberInfo.getData().getCustMemberInfoResponseData().getCmMaxDate();

            mTvValidity.setText("有效期至" + DateUtil.formatTime(cmMaxDate, DateUtil.DateFormatYMd));
            mTvRebateVouchersAmount.setText(formatPrice2Point(memberInfo.getData().getAccntInfoResponseData().getFlq()));
            mTvGiftCardAmount.setText(formatPrice2Point(memberInfo.getData().getAccntInfoResponseData().getYe()));
            mPointAmount.setText(((int) Float.parseFloat(memberInfo.getData().getAccntInfoResponseData().getJf())) + "");
        } else {
            mMessageBadgeTV.setText("0");

            mAvatarIV.setImageResource(R.mipmap.default_avatar_icon);
            mLoginWithRegisterTV.setVisibility(View.VISIBLE);
            mAccountInfoLy.setVisibility(View.GONE);
            mTvRebateVouchersAmount.setText(formatPrice("0"));
            mTvGiftCardAmount.setText(formatPrice("0"));
            mTvIntegralAmount.setText("0");
            mPointAmount.setText("0");
            //mCouponsAmountTV.setText("0");
            collection_good_num.setText("0");
            collection_shop_num.setText("0");
            coupon_num.setText("0");

            mPrePaymentBadgeTV.setText("");
            mPreReceiveBadgeTV.setText("");
            mDistributionBadgeTV.setText("");
            mCommentOrderBadgeTV.setText("");
            mRefundAfterSalesBadgeTV.setText("");

            mGroupPrePaymentBadgeTV.setText("");
            mGroupPreReceiveBadgeTV.setText("");
            mGroupDistributionBadgeTV.setText("");
            mGroupCommentOrderBadgeTV.setText("");
            mGroupRefundAfterSalesBadgeTV.setText("");


            setVipUIState(11);
        }
    }

    /**
     * 设置会员状态
     *
     * @param type
     */
    private void setVipState(int type) {
        setVipUIState(type);
        vipType = type;
        switch (type) {
            case 11:
                mIvVip.setImageResource(R.mipmap.icon_vip1);
                break;
            case 12:
                mIvVip.setImageResource(R.mipmap.icon_vip2);
                break;
            case 13:
                mIvVip.setImageResource(R.mipmap.icon_vip3);
                break;
            case 14:
                mIvVip.setImageResource(R.mipmap.icon_vip4);
                break;
            case 15:
                mIvVip.setImageResource(R.mipmap.icon_vip5);
                break;
        }
    }

    private void setVipUIState(int type) {
        if (type == 11) {
            mLlTopBg.setBackgroundResource(R.mipmap.img_usercenter_top_bg);
            mTvRebateVouchersAmountUnit.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvRebateVouchersAmount.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvRebateVouchersAmountText.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvGiftCardAmountUnit.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvGiftCardAmount.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvGiftCardAmountText.setTextColor(getResources().getColor(R.color.color_ff733900));
            mPointAmount.setTextColor(getResources().getColor(R.color.color_ff733900));
            mPointAmountText.setTextColor(getResources().getColor(R.color.color_ff733900));
            mTvIntegralAmountText.setTextColor(getResources().getColor(R.color.color_ff733900));
            ivCard.setColorFilter(Color.parseColor("#733900"));
        } else {
            mLlTopBg.setBackgroundResource(R.mipmap.img_usercenter_top_black_bg);
            mTvRebateVouchersAmountUnit.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvRebateVouchersAmount.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvRebateVouchersAmountText.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvGiftCardAmountUnit.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvGiftCardAmount.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvGiftCardAmountText.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mPointAmount.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mPointAmountText.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            mTvIntegralAmountText.setTextColor(getResources().getColor(R.color.color_fffff1e1));
            ivCard.setColorFilter(Color.parseColor("#FFF1E1"));
        }
    }

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice(String price) {
        if (StringUtil.isEmpty(price))
            return "";
        price = String.format(Locale.getDefault(), "%.1f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice2Point(String price) {
        if (StringUtil.isEmpty(price))
            return "";
        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    private void bindWidgetsInfo(UserCenterHomePageAdPager widgetsList) {
        mFlRVHolder.setVisibility(View.GONE);
        if (widgetsList == null || widgetsList.getData() == null
                || widgetsList.getData().getPERSIONAL_HOME_PAGE() == null ||
                widgetsList.getData().getPERSIONAL_HOME_PAGE().size() == 0) {
            return;
        }
        //设置广告
        mFlRVHolder.setVisibility(View.VISIBLE);
        RecommendationItemAdapter mBannerAdapter = new RecommendationItemAdapter(this, widgetsList.getData().getPERSIONAL_HOME_PAGE(), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean persionalhomepageBean = (UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean) v.getTag();
                if (persionalhomepageBean != null && persionalhomepageBean.getLinkUrl() != null) {
                    WidgetJumpHelper widgetJumpHelper = new WidgetJumpHelper(OldUserCenterFragment.this);
                    widgetJumpHelper.linkJump(persionalhomepageBean.getLinkUrl());
                }
            }
        });
        lyBanner.setIndicator(new CircleIndicator(getContext()));
        lyBanner.setAdapter(mBannerAdapter);
    }

    /**
     * 吊起拨打电话功能
     */
    private void doCallService() {
        final String phone = Constant.service.HOT_LINE;

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打" + phone);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();

                Dexter.withActivity(getActivity())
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

    /**
     * 跳转 - 消息中心
     */
    private void startMessageIfLogin() {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(new MessageCenterFragment());
        });
    }

    /**
     * 跳转 - 电子购物卡充值界面
     */
    private void startWebPageIfLogin(final String url) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(new CardRechargeFragment());
        });
    }

    /**
     * 跳转 - 我的订单
     */
    private void startOrdersIfLogin(int type, boolean isGroup) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false));
        });
    }

    private void startOrdersIfLogin(int type) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, false));
        });
    }


    //售后跳转
    private void startSaleApplyList(Boolean isGroup) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(AfterSalesListFragment.newInstance(true));
        });
    }


    //评价跳转
    private void startCommentCenterList(Boolean isGroup) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(CommentCenterFragment.newInstance(true));
        });
    }


    private void initServiceNav(boolean isCaptain) {
        if (serviceNavList != null && serviceNavList.size() > 0) {
            /*if(isCaptain){
                serviceNavList.remove("申请团长");
            }else {
                serviceNavList.add(new ServiceNavItem("申请团长", R.mipmap.apply_chief_icon));
            }
            serviceNavItemAdapter.setNewData(serviceNavList);
            return;*/
            serviceNavList.clear();
        }
        if (!isCaptain) {
            serviceNavList.add(new ServiceNavItem("申请团长", R.mipmap.apply_chief_icon));
        }
        serviceNavList.add(new ServiceNavItem("领券中心", R.mipmap.receive_coupon_icon));
        serviceNavList.add(new ServiceNavItem("加入Plus会员", "立享购物返利", R.mipmap.into_plus_icon));
        if (vipType == 11) {
            serviceNavList.add(new ServiceNavItem("升级VIP会员", "海量福利", R.mipmap.upgrade_vip_icon));
        }
        serviceNavList.add(new ServiceNavItem("平台客服", R.mipmap.customer_service_icon));
        serviceNavList.add(new ServiceNavItem("评价中心", R.mipmap.ic_message_center));
        serviceNavList.add(new ServiceNavItem("关于我们", R.mipmap.ic_help_center));
        //serviceNavList.add(new ServiceNavItem("建行福利充值", R.mipmap.ccb_welfare_recharge_icon));
        serviceNavItemAdapter = new UserCeneterServiceNavItemAdapter(serviceNavList);

        serviceNavItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final ServiceNavItem item = serviceNavItemAdapter.getItem(position);
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                if ("加入Plus会员".equals(item.getTitle())) {
                    ((SupportFragment) getParentFragment()).start(new OpenSuperVipFragment());
                }
                if ("领券中心".equals(item.getTitle())) {
                    ((SupportFragment) getParentFragment()).start(new GetCouponFragment());
                }
                if ("评价中心".equals(item.getTitle())) {
                    ((SupportFragment) getParentFragment()).start(new CommentCenterFragment());
                }
                if ("申请团长".equals(item.getTitle())) {
                    //走小程序
                    checkoutCmbWXPay();
                }
                if ("平台客服".equals(item.getTitle())) {
                    startActivity(CustomerServiceActivity.newInstance(getActivity()));
                }
                if ("关于我们".equals(item.getTitle())) {
                    ((SupportFragment) getParentFragment()).start(HelpCenterFragment.newInstance());
                }
                if ("升级VIP会员".equals(item.getTitle())) {
                    upgradeVip();
                }
                /*if ("建行福利充值".equals(item.getTitle())) {

                }*/
            });
        });

        service_navigation_rv.setLayoutManager(new GridLayoutManager(getContext(), 4));
        service_navigation_rv.setAdapter(serviceNavItemAdapter);
    }

    private void upgradeVip() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_26475e5dbb3a"; // 填小程序原始id
        req.path = "pages/customer/pages/upgradeVip/index?mobile="+mMobile;
        if (BuildConfig.DEBUG) {
            //体验版
            req.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;
        } else {
            //正式版
            req.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;
        }
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    private void checkoutCmbWXPay() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_2bdd4e3d12f4"; // 填小程序原始id
        req.path = "pages/main/pages/regimental/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        if (BuildConfig.DEBUG) {
            //体验版
            req.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;
        } else {
            //正式版
            req.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;
        }
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    private void initChiefAchievement() {
        mInnerTabLy.setTabData(getTabEntities());
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("本月"));
        tabEntityList.add(new TabEntity("累计"));
        return tabEntityList;
    }

    /***
     * 设置团长UI
     * @param selfStationId 自提点id，没有自提点id的时候 个人中心首页 收货管理 自提管理不显示
     */
    private void initTeamTools(String selfStationId) {
        TeamToolsNavList.clear();
        TeamToolsNavList.add(new ServiceNavItem("佣金管理", R.mipmap.commission_management_icon));
        TeamToolsNavList.add(new ServiceNavItem("分销订单", R.mipmap.distribution_order_icon));
        TeamToolsNavList.add(new ServiceNavItem("我的客户", R.mipmap.my_clients_icon));
        TeamToolsNavList.add(new ServiceNavItem("推广二维码", R.mipmap.promotion_of_code));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("收货管理", R.mipmap.receiving_management));
            TeamToolsNavList.add(new ServiceNavItem("自提管理", R.mipmap.self_management_icon));
            TeamToolsNavList.add(new ServiceNavItem("扫码核销", R.mipmap.code_scanning_verification_icon));
        }
        teamToolsNavItemAdapter = new UserCenterTeamToolsNavItemAdapter(TeamToolsNavList);
        teamToolsNavItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final ServiceNavItem item = teamToolsNavItemAdapter.getItem(position);
            if ("佣金管理".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(new CommissionManagementFragment());
            }
            if ("分销订单".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(new GroupSaleOrderFragment());
            }
            if ("我的客户".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(new MyCustomerFragment());
            }
            if ("推广二维码".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(GroupShareFragment.newInstance(captainName));
            }
            if ("收货管理".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(new GroupReceivingManagementFragment());
            }
            if ("自提管理".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(new ZiTiManagementFragment());
            }
            if ("扫码核销".equals(item.getTitle())) {
                ((SupportFragment) getParentFragment()).start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_OTHER, new QRCodeScanFragment.OnScanResultListener() {
                    @Override
                    public void onScanResult(int type, String result) {
                        showToast(result);
                    }

                    @Override
                    public int describeContents() {
                        return 0;
                    }

                    @Override
                    public void writeToParcel(Parcel dest, int flags) {

                    }
                }));
            }
        });


        team_leader_tools_rv.setAdapter(teamToolsNavItemAdapter);
    }

    /**
     * 是否是华为手机
     */
    public static boolean isEMUI() {
        String manufacturer = Build.MANUFACTURER;
        if ("HUAWEI".equalsIgnoreCase(manufacturer)) {
            return true;
        }
        return false;
    }

}