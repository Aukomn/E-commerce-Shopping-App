package cn.walmart.app.platform.usercenter;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.io.FileNotFoundException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.coupon.fragment.MyCouponFragment;
import cn.walmart.app.dialog.CornerRound;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.PictureEntityEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.messagecenter.fragment.MsgCentreFragment;
import cn.walmart.app.order.aftersales.fragment.AfterSalesListFragment;
import cn.walmart.app.order.aftersales.fragment.NewAfterSalesFragment;
import cn.walmart.app.order.myorder.fragment.OrderFragment;
import cn.walmart.app.platform.about.dialog.ServiceDialog;
import cn.walmart.app.platform.about.fragment.AboutFragment;
import cn.walmart.app.platform.about.fragment.PersonalInfoFragment;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.platform.usercenter.adapters.RecommendationItemAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserCeneterServiceNavItemAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserMoneyCardListAdapter;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.platform.usercenter.bean.UserCenterHomePageAdPager;
import cn.walmart.app.platform.usercenter.fragment.CardRechargeFragment;
import cn.walmart.app.platform.usercenter.fragment.CommentCenterFragment;
import cn.walmart.app.platform.usercenter.fragment.MoneyCardFragment;
import cn.walmart.app.platform.usercenter.model.ServiceNavItem;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetJumpHelper;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.refresh.DefaultRefreshFooter;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 个人中心
 */
public class UserCenter2Fragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {

    @BindView(R.id.tvLogin)
    TextView tvLogin;
    @BindView(R.id.tvUserName)
    TextView tvUserName;
    @BindView(R.id.ivAvatar)
    ImageView ivAvatar;
    @BindView(R.id.ivMessage)
    ImageView ivMessage;
    @BindView(R.id.vMessagePoint)
    View vMessagePoint;
    //订单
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
    //广告位
    @BindView(R.id.fl_recommendation)
    FrameLayout mFlRVHolder;
    @BindView(R.id.ly_banner)
    Banner lyBanner;
    //省钱卡
    @BindView(R.id.clMoneyCard)
    ConstraintLayout clMoneyCard;
    @BindView(R.id.money_saving_card_login)
    TextView mTvMoneyCard;
    @BindView(R.id.llCardDesc)
    LinearLayout llCardDesc;
    @BindView(R.id.clCardNum)
    ConstraintLayout clCardNum;
    @BindView(R.id.ivRight)
    ImageView ivRight;
    @BindView(R.id.tvCardNumTitle)
    TextView tvCardNumTitle;
    @BindView(R.id.tvCardNum)
    TextView tvCardNum;
    @BindView(R.id.tvCardNumUnit)
    TextView tvCardNumUnit;
    @BindView(R.id.tvCardStatus)
    TextView tvCardStatus;
    @BindView(R.id.ticket_recycler)
    RecyclerView ticketRecycler;
    //推荐商品列表
    @BindView(R.id.rvGoodsList)
    RecyclerView recommendGoodsRV;
    @BindView(R.id.smartrefreshlayout)
    SmartRefreshLayout refreshLayout;

    UserCeneterServiceNavItemAdapter serviceNavItemAdapter;
    //服务导航
    List<ServiceNavItem> serviceNavList = new ArrayList<>();

    private boolean isCityPartner;

    private String partnerId;

    private UserMoneyCardListAdapter couponListAdapter;
    private BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt> mGoodsAdapter;
    private String TAG = "UserCenterFragment";
    private BaseFragment mFragment;
    private List<CategoryProductEntity> mCatList = new ArrayList<>(); //  商品列表
    private int page = 1;
    private boolean mShouldScroll;
    private int mToPostion;

    @OnClick({R.id.ivMessage, R.id.tvLogin, R.id.ivAvatar, R.id.tv_check_orders,
            R.id.ly_pre_payment, R.id.ly_pre_distribution, R.id.ly_distribution, R.id.ly_consumed_order, R.id.ly_refund_after_sales,
            R.id.coupon_ly, R.id.ly_about, R.id.ly_card, R.id.ly_pre_service, R.id.ly_receive_address})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ivMessage:
                // 右上角 - 消息中心
                startMessageIfLogin();
                break;
            case R.id.tvLogin:
                // 登录/注册
                AccountHelper.getInstance().doLoginIfNeed(this, null);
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
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new AfterSalesListFragment());
//                });
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new NewAfterSalesFragment());
                });
                break;
            case R.id.coupon_ly:
                // 优惠劵 (我的优惠券)
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    ((SupportFragment) getParentFragment()).start(new MyCouponFragment());
                });
                break;
            case R.id.ly_receive_address:
                ((SupportFragment) getParentFragment()).start(ShopAddressSelectFragment.newInstance(ShopAddressSelectFragment.FROM_USER_CENTER));
                break;
            case R.id.ly_about:
                startAbout();
                break;
            case R.id.ly_card:
                new PromptNewPopup(getContext())
                        .setContent("请前往【微信-礼品卡小程序】管理或绑定礼品卡")
                        .setRightText("我知道了")
                        .showPopupWindow();
                break;
            case R.id.ly_pre_service:
                ServiceDialog serviceDialog = new ServiceDialog(getActivity());
                serviceDialog.setBackgroundColor(CornerRound.Top, 12, getResources().getColor(R.color.white));
                serviceDialog.show();
                break;
            case R.id.ivAvatar:
                /*recreateNum++;
                if(recreateNum == 5){
                    showToast("1s后重启App，切换环境");
                    boolean online = CacheUtil.loadPrefsBoolean(getContext(), Constant.prefs.KEY_ENVIRONMENT_SWITCHING, false);
                    CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_ENVIRONMENT_SWITCHING, !online);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            getActivity().recreate();
                        }
                    }, 1000);
                }*/
                if (AccountHelper.getInstance().isLogin()) {
                    ((SupportFragment) getParentFragment()).start(new PersonalInfoFragment());
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }
                break;
        }
    }

    int recreateNum = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center2;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        Log.v("---》UserCenterFragment", "onSupportVisible");
        mFragment = this;
        ImmersionBar.with(this).titleBar(R.id.clTitle).init();
        setUserInfo();
        //未读消息
        getMsgCount();
    }

    private String getMipmapToUri(int resId) {
        Resources r = getResources();
        Uri uri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://"
                + r.getResourcePackageName(resId) + "/"
                + r.getResourceTypeName(resId) + "/"
                + r.getResourceEntryName(resId));
        return uri.toString();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        refreshLayout.setOnLoadMoreListener(this);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setRefreshFooter(new DefaultRefreshFooter(getContext()));
        ImmersionBar.with(this)
                .statusBarColor(R.color.transparent)
                .statusBarDarkFont(false)
                .init();
        EventBus.getDefault().register(this);
        mTvMoneyCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mTvMoneyCard.getText().equals("立即开通") || mTvMoneyCard.getText().equals("立即续费")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        ((SupportFragment) getParentFragment()).start(new MoneyCardFragment());
                    });
                }
            }
        });

        //广告轮播图banner广告
        getWidgetsInfo();
        getGoodsShoppingAction(true, false);
        initGoodsShoopingView(null);
    }

    /**
     * 设置用户信息
     */
    private void setUserInfo() {
        if (AccountHelper.getInstance().isLogin()) {
            if (AccountHelper.getInstance().getUserInfo() == null
                    || AccountHelper.getInstance().getUserInfo().getData() == null
                    || AccountHelper.getInstance().getUserInfo().getData().getUserInfo() == null
                    || AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId() == null) {
                return;
            }
            UserInfoBean.UserInfo userInfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            String headUrl = userInfo.getHeadPicUrl();
            if (headUrl == null || headUrl.isEmpty()) {
                ivAvatar.setImageResource(R.mipmap.default_avatar_icon);
            } else {
                Glide.with(getContext()).load(headUrl).placeholder(R.mipmap.default_avatar_icon).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(ivAvatar);
            }
            String nickName = userInfo.getNickname();
            String mobile = userInfo.getMobile();
            if (mobile != null && !mobile.isEmpty()) {
                String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                tvUserName.setText(phoneNumber);
            }
            tvUserName.setVisibility(View.VISIBLE);
            tvLogin.setVisibility(View.GONE);
        } else {
            ivAvatar.setImageResource(R.mipmap.default_avatar_icon);
            tvUserName.setVisibility(View.GONE);
            tvLogin.setVisibility(View.VISIBLE);
        }
        //省钱卡信息
        getMoneySaveCardInfo();
        //订单状态数量
        getOrderStatusNum();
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


    private SpannableString getPrice2(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (price.contains(".")) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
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
                    WidgetJumpHelper widgetJumpHelper = new WidgetJumpHelper((BaseFragment) getParentFragment());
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
            ((SupportFragment) getParentFragment()).start(new MsgCentreFragment());
        });
    }

    private void startAbout() {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            ((SupportFragment) getParentFragment()).start(new AboutFragment());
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
//        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
        ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false));
//        });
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


    ///最后的点击时间
    private long mLastTouchTime = 0;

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

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (price.indexOf(".") == -1) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.length(), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.indexOf("."), 0);
        }
        return spanColor;
    }

    //保留两位，末尾0不要
    public static String zHuan2(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }

    private void getMsgCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    ivMessage.setImageResource(R.mipmap.iv_message_black);
                    vMessagePoint.setVisibility(MsgCountBean.getUnReadMsgCount() > 0 ? View.VISIBLE : View.GONE);
//                    iv_message.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_icon : R.mipmap.iv_message_black);
//                    iv_message_a.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_white_icon : R.mipmap.ic_message_white);
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    String birthdayImageUrl = "";
    int birthdayThemeId = 0;

    private void listJoinTheme() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .listJoinTheme()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                        birthdayImageUrl = result.getData().get(0).getBigImgurl();
                        birthdayThemeId = result.getData().get(0).getThemeId();
                    } else {
                        birthdayImageUrl = "";
                        birthdayThemeId = 0;
                    }
                    if (StringUtil.isEmpty(birthdayImageUrl)) {
//                        isBirthday(false);
                    } else {
//                        isBirthday(true);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onPayEvent(PictureEntityEvent event) throws FileNotFoundException {
//        switch (event.getType()) {
//            case 1:
//                Glide.with(_mActivity).load(event.getPictureUrl()).apply(GlideUtils.circleCrop(4)).into(ivAvatar);
//                //ivAvatar.setImageBitmap(BitmapFactory.decodeStream(this.getContext().getContentResolver().openInputStream(event.getPictureUrl())));
//                break;
//            case 2:
//                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(ivAvatar);
//                break;
//            case 3:
//                Glide.with(_mActivity).load(R.mipmap.boy_avatar).apply(GlideUtils.circleCrop(4)).into(ivAvatar);
//
//                break;
//            case 4:
//                Glide.with(_mActivity).load(R.mipmap.girl_avatar).apply(GlideUtils.circleCrop(4)).into(ivAvatar);
//
//                break;
//        }
//
//    }

    /**
     * 获取好物推荐信息
     */
    @SuppressLint("CheckResult")
    private void getGoodsShoppingAction(boolean isShowLoading, boolean isLoadMore) {
        if (isShowLoading) {
            showLoading();
        }
        if (isLoadMore) {
            page++;
        } else {
            page = 1;
        }
        //默认深圳北站
        double longitude = 114.0295;
        double latitude = 22.609875;
        String areaCode = "440309";
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            longitude = latLng.longitude;
            latitude = latLng.latitude;
        }
        if (!StringUtil.isEmpty(SysGlobal.getAreaCode())) {
            areaCode = SysGlobal.getAreaCode();
        }
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "2410170000000004-1-0.174807,2410180000000029-2-0.174807,2410160000000308-3-7.603796";
        }
        longitude = 114.030865;
        latitude = 22.610815;
        areaCode = "440309";
        positioner = "2410170000000004-1-0.174807,2410180000000029-2-0.174807,2410160000000308-3-7.603796";

//        RetrofitClient.getInstance().getNewApiService()
//                .reviewSearch(page, 10,"", longitude, latitude, areaCode, 0, 1, 10, positioner)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    this.hideLoading();
//                    if (result == null || result.productList == null || result.productList.isEmpty()) {
//                        if (mGoodsAdapter != null) {
//                            mGoodsAdapter.setNewData(null);
//                        }
//                        return;
//                    }
//                    //更新数据到适配器上
//                    Map<String, Integer> cartCountMap = new HashMap<>();
//                    // 获取值的集合的迭代器
//                    for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
//                        LogUtils.d(TAG, "getGoodsCount " + entry.getKey() + ":" + entry.getValue());
//                    }
//                    //获取价格再一起显示
//                    getPriceStockList(result.productList);
//                  /*  if (result.productList != null && !cartCountMap.isEmpty()) {
//                        for (CategoryProductEntity entity : mCatList) {
//                            String key = entity.mpId+"";
//                            if (cartCountMap.containsKey(key)) {
//                                if(cartCountMap.get(key) != null){
//                                    entity.quantityInCart = (cartCountMap.get(key).intValue());
//                                }
//                            }
//                        }
//                        mGoodsAdapter.notifyDataSetChanged();
//                    }*/
//                    mGoodsAdapter.notifyDataSetChanged();
//                }, throwable -> {
//                    Log.v("daasssaa", "==" + throwable.getMessage());
//                    DialogUtil.dismissYJGLoadingDialog();
//                    Timber.e(throwable, throwable.getMessage());
//                });
    }


    //获取价格
    @SuppressLint("CheckResult")
    public void getPriceStockList(List<CategoryProductEntity> listObj) {
        List<CategoryProductEntity> targetList = new ArrayList<>();
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (CategoryProductEntity obj : listObj) {
            goodsIdList.add(obj.mpId + "");
        }
        String goodsId = String.join(",", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .pricestock(goodsId, SysGlobal.getAreaCode(), "2", "7", "3", "1")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
                        int i = 0;
                        for (CategoryProductEntity obj : listObj) {
                            targetList.add(i, choiceSaleAction(listObj, obj, result.getData(), i));
                            i++;
                        }
                    }
                    mCatList.clear();
                    mCatList.addAll(targetList);
                    mGoodsAdapter.setNewData(targetList);
                    mGoodsAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private CategoryProductEntity choiceSaleAction(List<CategoryProductEntity> targetList, CategoryProductEntity obj, List<PriceNewBean.Data> list, int targetNum) {
        for (int i = 0; i < list.size(); i++) {
            PriceNewBean.Data entity = list.get(i);
            if (entity != null) {
                if (entity.getMpId() == obj.mpId) {
                    obj.stockNum = (double) entity.getStockNum();
                    obj.salePriceWithTax = entity.getSalePriceWithTax();
                    obj.unit = entity.getUnit();
                    targetList.set(targetNum, obj);
                    Log.d(TAG, "stockNum:" + obj.stockNum + ":price:" + obj.salePriceWithTax);
                }
            }
        }
        return obj;
    }

    private void initGoodsShoopingView(List<CategoryProductEntity> listObj) {
        if (mGoodsAdapter == null) {
            mGoodsAdapter = new BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt>(
                    R.layout.fragment_new_home_goods_two_columns_item3, listObj) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, CategoryProductEntity item) {
                    /*Toast.makeText(getContext(), "产品ID:"+item.mpId, Toast.LENGTH_SHORT).show();*/
                    int screenWidth = ScreenUtils.getScreenWidthNew();
                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
                        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                        Glide.with(mFragment).asBitmap().load(item.picUrl).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                int width = resource.getWidth();
                                int height = resource.getHeight();
                                CardView cardView = helper.getView(R.id.card);
                                if (cardView != null) {
                                    ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                    params.width = itemWidth;
                                    params.height =(int)(((float)itemWidth) / width * height);
                                    cardView.setLayoutParams(params);
                                    resource = zoomImg(resource, params.width, params.height);
                                    Glide.with(imageView).load(resource).into(imageView);
                                }
                            }
                        });

                    TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                    if (item.quantityInCart != null) {
                        if (item.quantityInCart > 0) {
                            int count = item.quantityInCart;
                            if (count > 99) {
                                tv_goods_count.setText("99+");
                                tv_goods_count.setVisibility(View.VISIBLE);
                            } else {
                                tv_goods_count.setText(String.valueOf(item.quantityInCart));
                                tv_goods_count.setVisibility(View.VISIBLE);
                            }
                        } else {
                            tv_goods_count.setVisibility(View.GONE);
                        }
                    }

                    double realPrice = item.salePriceWithTax;
                    helper.setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2(realPrice)))
                            .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.subtitle))
                            .setText(R.id.tv_goods_sub_title, item.subtitle)  //  卖点信息
                            .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.unit))
                            .setText(R.id.tv_goods_unit, "/" + item.unit) //  销售单位

                            .setOnClickListener(R.id.rl_top_view, v -> {
                                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                widgetsGoodsCommonsHelper.clickItem(String.valueOf(item.mpId));
                            }).setOnClickListener(R.id.add, v -> {
                                if (!AccountHelper.getInstance().isLogin()) {
                                    // 登录/注册
                                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                                } else {
                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.addCartNew(String.valueOf(item.mpId),null);
                                }

                            });

                    try {
                        //促销id
                        ImageView ivSendType = helper.getView(R.id.iv_send_type);
                        int resId = getResID(item.typeOfProduct);
                        if (resId != -1) {
                            ivSendType.setImageResource(resId);
                            ivSendType.setVisibility(View.VISIBLE);
                        } else {
                            ivSendType.setVisibility(View.GONE);
                        }

                        // scipt 角标图片
                        List<CategoryProductEntity.ScriptsDTO> scriptBeans = item.scripts;
                        if (scriptBeans != null && !scriptBeans.isEmpty()) {
                            for (CategoryProductEntity.ScriptsDTO beans : scriptBeans) {
                                ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                                if (beans.displayType == 1) {  //  左上
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {
                                        ivLeftTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.scriptIconUrl).into(ivLeftTop);
                                    } else {
                                        ivLeftTop.setVisibility(View.GONE);
                                    }
                                } else if (beans.displayType == 2) {  //  右上
                                    ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {
                                        ivRightTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.scriptIconUrl).into(ivRightTop);
                                    } else {
                                        ivRightTop.setVisibility(View.GONE);
                                    }
                                } else if (beans.displayType == 3) {   //  商品名称前
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {

                                        SpannableStringBuilder spannableString1 = new SpannableStringBuilder("");
                                        TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                                        // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                                        Glide.with(mContext)
                                                .asBitmap()
                                                .load(beans.scriptIconUrl)
                                                .into(new CustomTarget<Bitmap>() {
                                                    @Override
                                                    public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                                        BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                                        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                                                        CenteredImageSpan centeredImageSpan = new CenteredImageSpan(drawable);
                                                        spannableString1.append(" ");  // 添加一个空格占位，便于图片显示位置调整
                                                        spannableString1.setSpan(centeredImageSpan, spannableString1.length() - 1, spannableString1.length(), 0);
                                                        spannableString1.append(item.mpName);
                                                        tv_recommend_goods_description.setText(spannableString1);
                                                    }

                                                    @Override
                                                    public void onLoadCleared(@Nullable Drawable placeholder) {
                                                    }
                                                });
                                    }
                                } else if (beans.displayType == 4) {   //  价格区
                                    ImageView priceTag = helper.getView(R.id.iv_icon_price);
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {
                                        priceTag.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.scriptIconUrl).into(priceTag);
                                    } else {
                                        priceTag.setVisibility(View.GONE);
                                    }
                                }
                            }
                        }

                        //  如果商品名字前不带 tag标签

                        TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                        tv_recommend_goods_description.setText(item.mpName);
                        helper.setGone(R.id.icon, false);
                        helper.setGone(R.id.ping_fen, false);

                        if (item.scripts.size() > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.tv_failure_state_bg, false);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.tv_failure_state_bg, true);
                        }
                        LogUtils.d(TAG, "salePriceWithTax memberPrice hermesPrice:" + item.salePriceWithTax);
                        TextView tvPrice2 = helper.getView(R.id.tv_price2);
                        tvPrice2.setVisibility(View.VISIBLE);
                        helper.setTextFormatPriceStrickout2(R.id.tv_price2, PriceUtils.zHuan2(realPrice));
                        tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
        } else {
            mGoodsAdapter.setNewData(listObj);
        }

        StaggeredGridLayoutManager staggeredGridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        staggeredGridLayoutManager.scrollToPositionWithOffset(0, 0);
        recommendGoodsRV.setLayoutManager(staggeredGridLayoutManager);
        if (recommendGoodsRV.getItemDecorationCount() == 0) {
//            recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(getContext())
//                    .horSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_8))
//                    .verSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_8))
//                    .showLastDivider(false)
//                    .build());
            recommendGoodsRV.addItemDecoration(
                    new StaggeredDividerItemDecoration(8,0x00000000)
            );
        }
        recommendGoodsRV.setAdapter(mGoodsAdapter);
        recommendGoodsRV.setItemViewCacheSize(20);
        /*recommendGoodsRV.setHasFixedSize(true);*/
        /*recommendGoodsRV.setNestedScrollingEnabled(false);*/

    }

    private GoodModuleDataBean.ListObj categoryProductEntityToListObj(CategoryProductEntity entityParam) {
        GoodModuleDataBean.ListObj listObj = new GoodModuleDataBean.ListObj();
        if (entityParam != null) {
            listObj.setBrandId(!"null".equals(entityParam.brandId) && (null != entityParam.brandId) ? entityParam.brandId + "" : "");
            listObj.setBrandName(!"null".equals(entityParam.brandName) && (null != entityParam.brandName) ? entityParam.brandName : "");
            listObj.setCalculationUnit(!"null".equals(entityParam.unit) && (null != entityParam.unit) ? entityParam.unit : "");
            listObj.setCategoryId(!"null".equals(entityParam.categoryId) && (null != entityParam.categoryId) ? entityParam.categoryId : 0);
            listObj.setCategoryName(!"null".equals(entityParam.categoryName) && (null != entityParam.categoryName) ? entityParam.categoryName : "");
            if (null != entityParam.scripts) {
                if (null != entityParam.scripts.get(0)) {
                    if ("null".equals(entityParam.scripts.get(0).displayType)) {
                        listObj.setChannel(entityParam.scripts.get(0).displayType.toString());
                    }
                }
            }
            listObj.setCode(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ? entityParam.code : "");
            listObj.setCompanyId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId : 0);
            listObj.setContentType(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type + "" : "");
            listObj.setCustomDesc(!"null".equals(entityParam.categoryName)
                    && null != entityParam.categoryName
                    ? entityParam.categoryName : "");
            listObj.setCustomName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setCustomPic(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setDataType(!"null".equals(entityParam.hermesPriceTag)
                    && null != entityParam.hermesPriceTag
                    ? entityParam.hermesPriceTag : "");
            listObj.setExist(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ? Boolean.parseBoolean(entityParam.code) : false);
            listObj.setFrontCategorySet(!"null".equals(entityParam.deliveryTags)
                    && null != entityParam.deliveryTags
                    ? entityParam.deliveryTags.toString() : "");
            listObj.setH5DetailUrl(!"null".equals(entityParam.url60x60)
                    && null != entityParam.url60x60
                    ? entityParam.url60x60.toString() : "");
            listObj.setIconTexts(!"null".equals(entityParam.brandName)
                    && null != entityParam.brandName
                    ? entityParam.brandName.toString() : "");
            listObj.setIconUrls(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl.toString() : "");
            listObj.setLackOfStock(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl.toString() : "");
            listObj.setLinkUrl(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl.toString() : "");
            listObj.setLiveStatus(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl.toString() : "");
            ;
            listObj.setMarketPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ? entityParam.marketPrice + "" : "");

            listObj.setMerchantId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId : 0);

            listObj.setMerchantName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.picUrl.toString() : "");

            listObj.setMpId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ? entityParam.mpId + "" : "");
            listObj.setModuleId(!"null".equals(entityParam.storeId)
                    && null != entityParam.storeId
                    ? entityParam.storeId + "" : "");
            listObj.setModuleId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setMpCode(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");

            listObj.setMpName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setStoreName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setMpType(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type : 0);
            listObj.setMpsId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setPcDetailUrl(!"null".equals(entityParam.url100x100)
                    && null != entityParam.url100x100
                    ? entityParam.url100x100 : "");
            listObj.setPicUrl(!"null".equals(entityParam.url160x160)
                    && null != entityParam.url160x160
                    ? entityParam.url160x160 : "");
            listObj.setPlayTime(!"null".equals(entityParam.merchantId + "")
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setPositiveRate(!"null".equals(entityParam.typeOfProduct)
                    && null != entityParam.typeOfProduct
                    ? entityParam.typeOfProduct : 0);
            listObj.setPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ? entityParam.marketPrice + "" : "");

            listObj.setProductId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ? entityParam.mpId + "" : "");
            listObj.setProductOperateType(!"null".equals(entityParam.typeOfProduct)
                    && null != entityParam.typeOfProduct
                    ? entityParam.typeOfProduct + "" : "");
            listObj.setMpsId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ? entityParam.mpId + "" : "");
            listObj.setPromEndDate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setPromStartDate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");

            listObj.setPromType(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");

            listObj.setPromotionId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setPromotionInfoExtVO(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setPromotionPrice(!"null".equals(entityParam.memberPrice)
                    && null != entityParam.memberPrice
                    ? entityParam.memberPrice + "" : "");
            listObj.setPromotionType(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");

            listObj.setRate(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type : 0);
            listObj.setRatingCount(!"null".equals(entityParam.quantityInCart)
                    && null != entityParam.quantityInCart
                    ? entityParam.quantityInCart : 0);
            listObj.setRootCategoryId(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type + "" : "");
            listObj.setRootCategoryName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setRootCategoryPictureUrl(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setRootCategorySort(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setSortValue(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setStandard(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setStatus(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type + "" : "");
            listObj.setStockNum(!"null".equals(entityParam.stockNum)
                    && null != entityParam.stockNum
                    ? entityParam.stockNum + "" : "");
            listObj.setStoreId(!"null".equals(entityParam.storeId)
                    && null != entityParam.storeId
                    ? entityParam.storeId : 0);
            listObj.setStoreName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setLogoUrl(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setMerchantRate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId + "" : "");
            listObj.setThirdCode(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type + "" : "");
            listObj.setVideoUrl(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setVolume4sale(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ? entityParam.type + "" : "");
            listObj.setTypeOfProduct(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.typeOfProduct : 0);// 规格类型  0单规格  >0多规格
            listObj.setMpsId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ? entityParam.mpId + "" : "");
            listObj.setExtField5(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            //是联盛团商品
            listObj.setIsLianSheng(!"null".equals(entityParam.distance)
                    && null != entityParam.distance
                    ? (boolean) entityParam.distance : false);
            //团长佣金
            listObj.setCaptainCommission(!"null".equals(entityParam.stockNum)
                    && null != entityParam.stockNum
                    ? entityParam.stockNum : 0);
            //起送价
            listObj.setMinPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ? entityParam.marketPrice : 0);
            //店铺营业状态
            listObj.setCode(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ? entityParam.code : "");
            //为0就是普通模式，为1是进店模式
            listObj.setInStoreFlag(!"null".equals(entityParam.quantityInCart)
                    && null != entityParam.quantityInCart
                    ? entityParam.quantityInCart : 0);
            //2:准时达
            listObj.setDeliveryType(!"null".equals(entityParam.quantityInCart)
                    && null != entityParam.quantityInCart
                    ? entityParam.quantityInCart : 0);
            //  已加车个数
            listObj.setQuantityInCart(!"null".equals(entityParam.quantityInCart)
                    && null != entityParam.quantityInCart
                    ? entityParam.quantityInCart : 0);
            //首页橱窗栏目
            listObj.setIndex(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.merchantName : "");
            listObj.setMinPrice(!"null".equals(entityParam.memberPrice) && (null != entityParam.memberPrice) ? entityParam.memberPrice : 0);
        }
        return listObj;
    }

    //改变bitmap尺寸的方法
    public Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

    private int getResID(int type) {
        int resId = -1;
        if (type == 1) {
            resId = R.mipmap.send_fast;
        } else if (type == 2) {
            resId = R.mipmap.send_half_day;
        } else if (type == 3) {
            resId = R.mipmap.send_whole_city;
        } else if (type == 4) {
            resId = R.mipmap.send_gloabl;
        } else if (type == 5) {
            resId = R.mipmap.send_wo;
        }
        return resId;
    }

    /**
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     *
     * @return 最终价格
     */
    private double getRealPirce(String salePriceWithTax, String memberPrice, String hermesPrice) {
        LogUtils.d(TAG, "salePriceWithTax memberPrice hermesPrice:" + salePriceWithTax + "," + memberPrice + "," + hermesPrice);
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double salePriceWithTaxValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice) && memberPrice.length() > 0 && !memberPrice.equals("null")) {
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice) && hermesPrice.length() > 0 && !hermesPrice.equals("null")) {
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if (!StringUtil.isEmpty(salePriceWithTax) && salePriceWithTax.length() > 0 && !salePriceWithTax.equals("null")) {
            salePriceWithTaxValue = Double.parseDouble(salePriceWithTax);
        }
        if (memberPriceValue == -1 && hermesPriceValue == -1) {
            realPrice = salePriceWithTaxValue;
        } else if (memberPriceValue == -1) {
            realPrice = Math.min(salePriceWithTaxValue, hermesPriceValue);
        } else if (hermesPriceValue == -1) {
            realPrice = Math.min(salePriceWithTaxValue, memberPriceValue);
        } else {
            realPrice = Math.min(salePriceWithTaxValue, Math.min(hermesPriceValue, memberPriceValue));
        }
        LogUtils.d(TAG, "realPrice==" + realPrice);
        return realPrice;
    }

    @SuppressLint("CheckResult")
    private void getGoodsCount(List<CategoryProductEntity> listObj) {
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            CategoryProductEntity entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.mpId);
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
//                    if (isLoading) {
//                        mFragment.hideLoading();
//                    }
                    if (result == null || result.getData() == null) {
                        LogUtils.d(TAG, "getGoodsCount empty");
                        return;
                    }
                    Map<String, Integer> cartCountMap = result.getData();
                    // 获取值的集合的迭代器
                    for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                        LogUtils.d(TAG, "getGoodsCount " + entry.getKey() + ":" + entry.getValue());
                    }

                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (CategoryProductEntity entity : mCatList) {
                            String key = entity.mpId + "";
                            if (cartCountMap.containsKey(key)) {
                                if (cartCountMap.get(key) != null) {
                                    entity.quantityInCart = (cartCountMap.get(key).intValue());
                                }
                            }
                        }
                        mGoodsAdapter.setNewData(mCatList);
                        mGoodsAdapter.notifyDataSetChanged();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                });
    }

    /**
     * 获取省钱卡信息
     */
    @SuppressLint("CheckResult")
    private void getMoneySaveCardInfo() {
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null) {
            //positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
            positioner = "";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMoneySaveCardList(positioner,0)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    setMoneySaveCard(result);
                }, throwable -> {
                    Log.v("dsfdsdss", "==" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 刷新省钱卡状态
     */
    private void setMoneySaveCard(MoneySaveCardBean cardBean) {
        if (cardBean.getCurrentDetail() == null && cardBean.getToApplyDetail() == null) {
            clMoneyCard.setVisibility(View.GONE);
            return;
        } else {
            clMoneyCard.setVisibility(View.VISIBLE);
        }
        if (cardBean.getCurrentDetail() != null && cardBean.getCurrentDetail().getInterests() != null) {
            bindBuyCouponAction(cardBean.getCurrentDetail().getInterests());
        } else if (cardBean.getToApplyDetail() != null && cardBean.getToApplyDetail().getInterests() != null) {
            bindBuyCouponAction(cardBean.getToApplyDetail().getInterests());
        }
        ivRight.setVisibility(View.GONE);
        llCardDesc.setVisibility(View.VISIBLE);
        clCardNum.setVisibility(View.GONE);
        tvCardStatus.setText("");
        boolean isLogin = AccountHelper.getInstance().isLogin();
        //开卡状态 0.未开过卡 1.未过期  2.即将过期（7天内） 3.已过期30天内  4.已过期30天以上
        if (!isLogin) {
            mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
            mTvMoneyCard.setText("注册即送超值省钱卡 每月可用12张券");
            mTvMoneyCard.setBackground(null);
        } else {
            int cardStatus = cardBean.getCardStatus();
            int isSave = cardBean.getIsSave();//是否省钱 1.已省  0：未省
            switch (cardStatus) {
                case 0:
                    //已登录
                    mTvMoneyCard.setText("立即开通");
                    mTvMoneyCard.setTextColor(getResources().getColor(R.color.color_683300));
                    mTvMoneyCard.setBackground(getResources().getDrawable(R.mipmap.icon_goto_open_card));
                    break;
                case 1:
                    mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
                    mTvMoneyCard.setText("每月可用" + cardBean.getCouponTotalNum() + "张券");
                    mTvMoneyCard.setBackground(null);
                    ivRight.setVisibility(View.VISIBLE);
                    llCardDesc.setVisibility(View.GONE);
                    clCardNum.setVisibility(View.VISIBLE);
                    if (isSave == 1) {
                        tvCardNumTitle.setText("本月已省");
                        tvCardNum.setText("" + cardBean.getOrderMoney());
                        tvCardNumUnit.setText("元");
                    } else {
                        tvCardNumTitle.setText("当前可用");
                        tvCardNum.setText("" + cardBean.getCanUsedCouponNum());
                        tvCardNumUnit.setText("张");
                    }
                    break;
                case 2:
                case 3:
                case 4:
                    mTvMoneyCard.setTextColor(getResources().getColor(R.color.color_683300));
                    mTvMoneyCard.setText("立即续费");
                    mTvMoneyCard.setBackground(getResources().getDrawable(R.mipmap.icon_goto_open_card));
                    if (cardStatus == 2) {
                        tvCardNumTitle.setText("本月已省");
                        tvCardStatus.setText(cardBean.getExpirationDays() + "天后过期,请及时续费");
                    } else {
                        tvCardNumTitle.setText("上个月已省");
                        tvCardStatus.setText("已过期");
                    }
                    if (isSave == 1) {
                        llCardDesc.setVisibility(View.GONE);
                        clCardNum.setVisibility(View.VISIBLE);
                        tvCardNum.setText("" + cardBean.getOrderMoney());
                        tvCardNumUnit.setText("元");
                    } else {
                        llCardDesc.setVisibility(View.VISIBLE);
                        clCardNum.setVisibility(View.GONE);
                    }
                    break;
            }
        }
    }

    /**
     * 刷新省钱卡优惠券数据
     *
     * @param data
     */
    private void bindBuyCouponAction(List<MoneyCardItemBean> data) {
        if (couponListAdapter == null) {
            couponListAdapter = new UserMoneyCardListAdapter((ArrayList<MoneyCardItemBean>) data);
            couponListAdapter.setOnItemChildClickListener((adapter, view, position) -> {
                switch (view.getId()) {
                    case R.id.ll_coupon_item:
                        ((SupportFragment) getParentFragment()).start(new MoneyCardFragment());
                        break;
                }
            });
            ticketRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            ticketRecycler.setAdapter(couponListAdapter);
        }
        couponListAdapter.setNewData(data);
        couponListAdapter.notifyDataSetChanged();
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        getGoodsShoppingAction(false, false);
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        getGoodsShoppingAction(false, true);
    }

    private void bindData(List<CategoryProductEntity> itemList) {
        refreshLayout.finishRefresh();//完成刷新
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
            refreshLayout.finishLoadMore();
            refreshLayout.finishRefresh();
            if (page == 1) {
                mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
        } else {
            refreshLayout.setEnableLoadMore(true);
        }
        if (itemList == null) {
            return;
        }
        if (page == 1) {
            mGoodsAdapter.setNewData(itemList);
        } else {
            mGoodsAdapter.addData(itemList);
        }
    }

    /**
     * 检查加载完成
     */
    private void checkFinishComplete() {
        if (refreshLayout != null) {
            refreshLayout.finishRefresh();
            refreshLayout.finishLoadMore();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
        if (mCatList != null && !mCatList.isEmpty()) {
            getGoodsCount(mCatList);
        }
    }
}