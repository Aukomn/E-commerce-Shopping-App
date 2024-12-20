package cn.walmart.app.platform.usercenter;

import static cn.walmart.app.utils.BitmapUtils.zoomImg;
import static cn.walmart.app.utils.StringUtil.floatToString;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.CollectionUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.bumptech.glide.request.transition.ViewPropertyTransition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.nostra13.universalimageloader.utils.L;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.BuildConfig;
import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryFragment;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.coupon.fragment.MyCouponFragment;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.dialog.CornerRound;
import cn.walmart.app.dialog.MoneyCardDialog;
import cn.walmart.app.event.AddressChangeSuccessEvent;

import cn.walmart.app.event.PictureEntityEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.messagecenter.fragment.MsgCentreFragment;
import cn.walmart.app.order.aftersales.fragment.AfterSalesListFragment;
import cn.walmart.app.order.aftersales.fragment.NewAfterSalesFragment;
import cn.walmart.app.order.myorder.fragment.OrderContainerFragment;
import cn.walmart.app.order.myorder.fragment.OrderFragment;
import cn.walmart.app.platform.about.dialog.ServiceDialog;
import cn.walmart.app.platform.about.fragment.AboutFragment;
import cn.walmart.app.platform.about.fragment.PersonalInfoFragment;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PictureListBean;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.platform.usercenter.adapters.RecommendationItemAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserCenterNoticeAdAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserMoneyCardListAdapter;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.platform.usercenter.bean.PlatformPageMultiItemAdUser;
import cn.walmart.app.platform.usercenter.bean.ReleaseUserBeanPageBean;
import cn.walmart.app.platform.usercenter.bean.UserCenterHomePageAdPager;
import cn.walmart.app.platform.usercenter.callback.MyDiffCallback;
import cn.walmart.app.platform.usercenter.fragment.CardRechargeFragment;
import cn.walmart.app.platform.usercenter.fragment.CommentCenterFragment;
import cn.walmart.app.platform.usercenter.fragment.MoneyCardFragment;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.OtfUtil;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SharedPreferencesUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetJumpHelper;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.refresh.CategoryRefreshNextFooter;
import cn.walmart.app.widget.refresh.DefaultRefreshFooter;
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
public class UserCenterFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {

    @BindView(R.id.tv_login_or_register)
    TextView mLoginWithRegisterTV;
    @BindView(R.id.badge_view)
    BadgeValueTextView badgeView;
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
    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper;


    @BindView(R.id.iv_avatar2)
    ImageView mAvatarIV2;

    @BindView(R.id.fl_recommendation)
    FrameLayout mFlRVHolder;

    @BindView(R.id.ly_banner)
    Banner lyBanner;
    @BindView(R.id.iv_message)
    ImageView iv_message;
    @BindView(R.id.user_name)
    TextView userName;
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
    @BindView(R.id.ly_pre_service)
    RelativeLayout lyPreService;
    @BindView(R.id.ly_card)
    RelativeLayout lyCard;
    @BindView(R.id.ly_receive_address)
    RelativeLayout lyReceiveAddress;
    @BindView(R.id.ly_about)
    RelativeLayout lyAbout;
    @BindView(R.id.ticket_recycler)
    RecyclerView ticketRecycler;
    @BindView(R.id.rv_recommendation_goods)
    RecyclerView recommendGoodsRV;
    @BindView(R.id.ly_user_center_goods_shopping_pull_refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.cv_user_center_ad)
    CardView cvUserCenterAd;
    @BindView(R.id.ly_user_center_ad)
    Banner lyUserCenterAd;
    @BindView(R.id.clCardView)
    ConstraintLayout clCardView;
    @BindView(R.id.nsl_user_center)
    NestedScrollView nestedScrollView;
    @BindView(R.id.ly_title_bar)
    RelativeLayout ly_title_bar;

    @BindView(R.id.lila_tuijian_title)
    LinearLayout lila_tuijian_title;
    @BindView(R.id.ll_cart_no_more)
    LinearLayout ll_cart_no_more;

    private UserMoneyCardListAdapter couponListAdapter;
    private BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt> mGoodsAdapter;
    private String TAG = "UserCenterFragment";
    private BaseFragment mFragment;
    private List<CategoryProductEntity> mCatList = new ArrayList<>(); //  商品列表
    private int mPageNum = 1;
    private HashMap<String, Boolean> flagCartFlagMap = new LinkedHashMap<>();
    private int round = 0;//轮询次数

    @OnClick({R.id.iv_message,
            R.id.my_orderbt, R.id.ly_pre_payment, R.id.clCardView,
            R.id.ly_pre_distribution, R.id.ly_distribution, R.id.ly_consumed_order, R.id.ly_refund_after_sales
            , R.id.tv_login_or_register, R.id.coupon_ly, R.id.iv_avatar2, R.id.ly_about, R.id.ly_card, R.id.ly_pre_service,
            R.id.ly_receive_address})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_message:
                // 右上角 - 消息中心
                startMessageIfLogin();
                break;
            case R.id.tv_login_or_register:
            case R.id.iv_avatar2:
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
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

                break;
            case R.id.my_orderbt:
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
                startOrdersIfLogin(OrderFragment.TYPE_WAITE_COMMENT, false);
                // 待评价
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new CommentCenterFragment());
//                });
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
                if (AccountHelper.getInstance().isLogin()) {
                    ((SupportFragment) getParentFragment()).start(ShopAddressSelectFragment.newInstance(ShopAddressSelectFragment.FROM_USER_CENTER));
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

                break;
            case R.id.ly_about:
                if (AccountHelper.getInstance().isLogin()) {
                    startAbout();
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

                break;
            case R.id.ly_card:
                if (AccountHelper.getInstance().isLogin()) {
                    new PromptNewPopup(getContext())
                            .setContent("请前往【微信-礼品卡小程序】管理或绑定礼品卡")
                            .setRightText("我知道了")
                            .showPopupWindow();
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

                break;
            case R.id.ly_pre_service:
                ServiceDialog serviceDialog = new ServiceDialog(getActivity());
                serviceDialog.setBackgroundColor(CornerRound.Top, 12, getResources().getColor(R.color.white));
                serviceDialog.show();
                break;
            case R.id.clCardView:
                ((SupportFragment) getParentFragment()).start(new MoneyCardFragment());
                ticketRecycler.scrollToPosition(0);
                break;

        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        Log.v("---》UserCenterFragment", "onSupportVisible");

        ImmersionBar.with(this)
                .autoDarkModeEnable(true)
                .statusBarDarkFont(false)
                .statusBarColor(R.color.color_2Effffff)
                .init();


        mFragment = this;
        if (AccountHelper.getInstance().isLogin()) {
            try {
                //final String moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
                String mobile = userInfoBean.getMobile();
                String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                mLoginWithRegisterTV.setText(phoneNumber);

                Glide.with(getActivity()).load(userInfoBean.getHeadPicUrl()).error(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
            //未读消息
            getMsgCount();
        } else {
            mLoginWithRegisterTV.setClickable(true);
            mAvatarIV2.setImageResource(R.mipmap.default_avatar_icon);
            mLoginWithRegisterTV.setText(getResources().getString(R.string.str_login_register));
        }
        //省钱卡信息
        round = 0;
        getMoneySaveCardInfo();
        getGoodsShoppingAction(false, false);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        refreshLayout.setEnableRefresh(false);
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnLoadMoreListener(this);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setRefreshFooter(new CategoryRefreshNextFooter(getContext()));

        widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }


//        getGoodsShoppingAction(false, false);
        initGoodsShoopingView(null);
        //广告轮播图banner广告
        getUserCenterAdInfo();
        nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {

                if (scrollY > 100) {
                    ly_title_bar.setVisibility(View.VISIBLE);
                } else {
                    ly_title_bar.setVisibility(View.GONE);
                }
            }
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

    //个人中心广告轮播图
    @SuppressLint("CheckResult")
    private void getUserCenterAdInfo() {
        String cityCode = ShareInfo.getInstance().getCityCode();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        String positioner = ShareInfo.getInstance().getPositioner();
//        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
//            return;
//        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPageUserCenterAd("zh_CN", "26", cityCode, areaCode, latLng.longitude, latLng.latitude, positioner)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    bindAdInfo(result.data);
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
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

    private List<PlatformPageMultiItemAdUser> transformDataForProvider(ReleaseUserBeanPageBean releasePageBean) {
        final List<PlatformPageMultiItemAdUser> multiItems = new ArrayList<>();
        if (releasePageBean.getModuleList().size() != 0) {
            //记录最后一个组件的id
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
            int i = 0;
            for (ReleaseUserBeanPageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==55" + widgets_type);
                if ("swiper".equals(widgets_type)) {
                    multiItems.add(new PlatformPageMultiItemAdUser(CmsHomeAdapter.RICH_TEXT, module));
                    return multiItems;
                }
            }
        }
        return multiItems;
    }

    private void bindAdInfo(ReleaseUserBeanPageBean releasePageBean) {
        /*cvUserCenterAd.setVisibility(View.VISIBLE);*/
        if (releasePageBean == null || releasePageBean.getModuleList() == null) {
            cvUserCenterAd.setVisibility(View.GONE);
            return;
        }
        List<PictureListBean> pictureListBeans = null;
        if (null != transformDataForProvider(releasePageBean)) {
            if (0 < transformDataForProvider(releasePageBean).size()) {
                PlatformPageMultiItemAdUser platformPageMultiItem = transformDataForProvider(releasePageBean).get(0);
                if (null != platformPageMultiItem) {
                    if (null != platformPageMultiItem.getModuleListBean()) {
                        if (null != platformPageMultiItem.getModuleListBean().getTemplateVariable()) {
                            ReleaseUserBeanPageBean.ModuleListBean moduleListBean = platformPageMultiItem.getModuleListBean();

                            if (null != moduleListBean) {
                                pictureListBeans = moduleListBean.getTemplateVariable().getList();
                            }
                            if (null != pictureListBeans && pictureListBeans.size() > 0) {
                                //展示ad
                                cvUserCenterAd.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                }
            }
        }
        UserCenterNoticeAdAdapter mBannerAdapter = new UserCenterNoticeAdAdapter(mFragment, pictureListBeans, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PictureListBean pictureEntity = (PictureListBean) v.getTag();
                if (pictureEntity != null) {
                    LinkDataUtil.setLinkClick((BaseFragment) getParentFragment(), pictureEntity.getLink());
                }
            }
        });
        lyUserCenterAd.setIndicator(new CircleIndicator(getContext()));
        lyUserCenterAd.setAdapter(mBannerAdapter);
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
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//            ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false));
            ((SupportFragment) getParentFragment()).start(OrderContainerFragment.newInstance(type, isGroup, false));
        });
        /*((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false));*/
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

    @SuppressLint("CheckResult")
    private void getMsgCount() {
//        Map<String, Object> options = new HashMap<>();
//        options.put("modeType", 1);
//        RetrofitClient.getInstance().getNewApiService()
//                .getMsgSummary(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(HttpSchedulers.applySchedulers())
//                .subscribe(MsgCountBean -> {
//                    hideLoading();
//                    iv_message.setImageResource(R.mipmap.iv_message_black);
//                    badgeView.setVisibility(MsgCountBean.getUnReadMsgCount() > 0 ? View.VISIBLE : View.GONE);
////                    iv_message.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_icon : R.mipmap.iv_message_black);
////                    iv_message_a.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_white_icon : R.mipmap.ic_message_white);
//                }, throwable -> {
//                    hideLoading();
//
//                    DialogUtil.dismissYJGLoadingDialog();
//                    Timber.e(throwable, throwable.getMessage());
//                });
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUnreadMsg()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(unreadMsgBaseReq -> {
                    hideLoading();
                    if (unreadMsgBaseReq.isSuccess() && unreadMsgBaseReq.getData() != null) {
                        badgeView.setVisibility(unreadMsgBaseReq.getData().unReadMsgCount > 0 ? View.VISIBLE : View.GONE);
                        if (unreadMsgBaseReq.getData().unReadMsgCount > 0) {
                            badgeView.setText(unreadMsgBaseReq.getData().unReadMsgCount + "");
                            return;
                        }
                    }

                    badgeView.setVisibility(View.GONE);

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 获取好物推荐信息
     */
    @SuppressLint("CheckResult")
    private void getGoodsShoppingAction(boolean isShowLoading, boolean isLoadMore) {
        if (isShowLoading) {
            showLoading();
        }
        if (!isLoadMore) {
            mPageNum = 1;
        }
        String cityCode = ShareInfo.getInstance().getCityCode();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
            initGoodsShoopingView(null);
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .reviewSearch(mPageNum, 10, latLng.longitude, latLng.latitude, areaCode, 0, 1, 10, positioner)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
//                    mPageNum++;
                    if (result == null || result.productList == null || result.productList.isEmpty()) {
                        lila_tuijian_title.setVisibility(View.GONE);
                        ll_cart_no_more.setVisibility(View.VISIBLE);

                        if (mGoodsAdapter != null) {
                            /*page--;*/
                            if (mPageNum == 1) {
                                mGoodsAdapter.setNewData(null);
//                                mGoodsAdapter.notifyDataSetChanged();
                            }
                            checkFinishComplete();
                            refreshLayout.setEnableLoadMore(false);
                        }
                        return;
                    }

                    Log.e("USERCENTER", "getPriceStockList");
                    //获取价格再一起显示
                    getPriceStockList(result.productList, result.isHasMore());
                }, throwable -> {
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    checkFinishComplete();
                });
    }


    //获取价格
    @SuppressLint("CheckResult")
    public void getPriceStockList(List<CategoryProductEntity> listObj, boolean hasMore) {
        List<CategoryProductEntity> targetList = new ArrayList<>();
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (CategoryProductEntity obj : listObj) {
            goodsIdList.add(obj.mpId + "");
        }
        String goodsId = String.join(",", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .pricestock(goodsId, SysGlobal.getAreaCode(), "1", "7", "3", "1")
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

                    Log.e("USERCENTER", "    bindData(targetList, hasMore);");
//                    mCatList.clear();
//                    mCatList.addAll(targetList);
                    bindData(targetList, hasMore);
//                    mGoodsAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Log.e("USERCENTER", "    2222bindData(targetList, hasMore);");
                    bindData(listObj, hasMore);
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
                    obj.marketPrice = (double) entity.getMarketPrice();
                    obj.unit = entity.getUnit();


                    List<PriceNewBean.Data.CouponTag> couponTagList = entity.getCouponTagList();
                    if (null != couponTagList) {
                        PriceNewBean.Data.CouponTag couponTagTemp = couponTagList.get(i);
                        if (null != couponTagTemp) {
                            CategoryProductsPriceEntity.CouponTag couponTag = new CategoryProductsPriceEntity.CouponTag();
                            couponTag.tagDesc = (couponTagTemp.getTagDesc());
                            couponTag.type = couponTagTemp.getType();
                            couponTag.isInterestCard = couponTagTemp.getIsInterestCard();
                            List<CategoryProductsPriceEntity.CouponTag> couponTagArrayList = new ArrayList<>();
                            couponTagArrayList.add(i, couponTag);
                            obj.couponTagList = couponTagArrayList;
                        }
                    }
                    targetList.set(targetNum, obj);
                    Log.d(TAG, "stockNum:" + obj.stockNum + ":price:" + obj.salePriceWithTax);
                }
            }
        }
        return obj;
    }

    int j = 0;

    private void initGoodsShoopingView(List<CategoryProductEntity> listObj) {
        if (mGoodsAdapter == null) {
            mGoodsAdapter = new BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt>(
                    R.layout.fragment_new_home_goods_two_columns_item3, listObj) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, CategoryProductEntity item) {

                    int screenWidth = ScreenUtils.getScreenWidthNew();
                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext, 24)) / 2;
                    ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
//                    if(!item.picUrl.equals(imageView.getTag())){
                    Glide.with(mFragment).asBitmap().load(item.picUrl).into(new SimpleTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            int width = resource.getWidth();
                            int height = resource.getHeight();
                            CardView cardView = helper.getView(R.id.card);
                            if (cardView != null) {
                                ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                params.width = itemWidth;
                                params.height = (int) (((float) itemWidth) / width * height);
                                cardView.setLayoutParams(params);
                                resource = zoomImg(resource, params.width, params.height);

                                Glide.with(imageView).load(resource).error(R.mipmap.default_avatar_icon).into(imageView);
                            }
                        }
                    });
//                    helper.setTag(imageView.getId(),item.picUrl);
                    TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                    tv_goods_count.setVisibility(View.GONE);
//                    if (flagCartFlagMap != null) {
//                        if (flagCartFlagMap.get(item.mpId + "") != null) {
//                            if (flagCartFlagMap.get(item.mpId + "")) {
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
                    } else {
                        tv_goods_count.setVisibility(View.GONE);
                    }
//                            }
//                        }
//                    }
                    if (0 >= item.stockNum) {
                        helper.getView(R.id.add).setEnabled(false);
                        helper.getView(R.id.add).setAlpha(0.4f);
                        helper.getView(R.id.tv_failure_state).setVisibility(View.VISIBLE);
                        helper.getView(R.id.tv_failure_state_bg).setVisibility(View.VISIBLE);
                    }
                    if (item.couponTagList != null && !item.couponTagList.isEmpty()) {
                        CategoryProductsPriceEntity.CouponTag couponTagTemp = item.couponTagList.get(0);
                        if (couponTagTemp.type == 3500 || couponTagTemp.type == 4600) {//  4600和3500是优惠券
                            if (couponTagTemp.isInterestCard == 1) {  //  省钱卡优惠券
                                helper.setGone(R.id.ll_coupon_save, true);
                                helper.setGone(R.id.ll_coupon_common, false);
                                helper.setText(R.id.tv_coupon_save_discout_info, couponTagTemp.tagDesc);
                            } else {  //  普通优惠券
                                helper.setGone(R.id.ll_coupon_common, true);
                                helper.setGone(R.id.ll_coupon_save, false);
                                helper.setText(R.id.tv_coupon_common_discout_info, couponTagTemp.tagDesc);
                            }
                        } else {  // 其余促销券
                            helper.setGone(R.id.ll_coupon_common, true);
                            helper.setGone(R.id.ll_coupon_save, false);
                            helper.setGone(R.id.tv_coupon_common_pre_tag, false);
                            helper.setText(R.id.tv_coupon_common_discout_info, couponTagTemp.tagDesc);
                        }
                    } else {
                        helper.setGone(R.id.ll_coupon_save, false);
                        helper.setGone(R.id.ll_coupon_common, false);
                    }
                    double realPrice = item.salePriceWithTax == null ? 0 : item.salePriceWithTax;
                    helper.setText(R.id.tv_recommend_goods_price, PriceUtils.getPrice("¥" + PriceUtils.zHuan2(realPrice)))
                            .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.subtitle))
                            .setText(R.id.tv_goods_sub_title, item.subtitle)  //  卖点信息
                            .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.unit))
                            .setText(R.id.tv_goods_unit, "/" + item.unit) //  销售单位

                            .setOnClickListener(R.id.rl_top_view, v -> {
                                widgetsGoodsCommonsHelper.clickItemAction(categoryProductEntityToListObj(item));
                            }).setOnClickListener(R.id.add, v -> {
                                if (!AccountHelper.getInstance().isLogin()) {
                                    // 登录/注册
                                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                                } else {
                                    flagCartFlagMap.put(item.mpId + "", true);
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
                                    } else {
                                        tv_goods_count.setVisibility(View.GONE);
                                    }
                                    int[] addloaction = new int[2];
                                    v.getLocationOnScreen(addloaction);

                                    widgetsGoodsCommonsHelper.addCartNew(String.valueOf(item.mpId), addloaction);
                                }

                            });

                    if (item.couponTagList != null && !item.couponTagList.isEmpty()) {
                        CategoryProductsPriceEntity.CouponTag couponTAGItem = item.couponTagList.get(0);
                        if (couponTAGItem.type == 3500 || couponTAGItem.type == 4600) {//  4600和3500是优惠券
                            if (couponTAGItem.isInterestCard == 1) {  //  省钱卡优惠券
                                helper.setGone(R.id.ll_coupon_save, true);
                                helper.setGone(R.id.ll_coupon_common, false);
                                helper.setText(R.id.tv_coupon_save_discout_info, couponTAGItem.tagDesc);
                            } else {  //  普通优惠券
                                helper.setGone(R.id.ll_coupon_common, true);
                                helper.setGone(R.id.ll_coupon_save, false);
                                helper.setText(R.id.tv_coupon_common_discout_info, couponTAGItem.tagDesc);
                            }
                        } else {  // 其余促销券
                            helper.setGone(R.id.ll_coupon_save, false);
                            helper.setGone(R.id.ll_coupon_common, false);
                        }
                    }

                    try {
                        //促销id
                        ImageView ivSendType = helper.getView(R.id.iv_send_type);
                        TextView tv_send_type = helper.getView(R.id.tv_send_type);
                        if (null != item.deliveryTags) {
                            if (0 < item.deliveryTags.size()) {
                                /*setDeliveryLabel(ivSendType,item.deliveryTags.get(0));*/
                                setDeliveryLabel(tv_send_type, item.deliveryTags);
                            }
                        }


                        LogUtils.d(TAG, "salePriceWithTax memberPrice hermesPrice:" + item.salePriceWithTax);
                        if (0 != item.marketPrice) {
                            TextView tvPrice2 = helper.getView(R.id.tv_price22);
                            tvPrice2.setVisibility(View.VISIBLE);
                            helper.setTextFormatPriceStrickout2(R.id.tv_price22, PriceUtils.zHuan2(item.marketPrice));
                            tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                            LogUtils.d(TAG, "salePriceWithTax memberPrice hermesPrice:" + item.marketPrice);
                        }
                        // scipt 角标图片
                        List<CategoryProductEntity.ScriptsDTO> scriptBeans = item.scripts;
                        if (scriptBeans != null && !scriptBeans.isEmpty()) {
                            for (CategoryProductEntity.ScriptsDTO beans : scriptBeans) {
                                ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                                if (beans.displayType == 1) {  //  左上
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {
                                        ivLeftTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.scriptIconUrl).error(R.mipmap.default_avatar_icon).into(ivLeftTop);
                                    } else {
                                        ivLeftTop.setVisibility(View.GONE);
                                    }
                                } else if (beans.displayType == 2) {  //  右上
                                    ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                                    if (!StringUtil.isEmpty(beans.scriptIconUrl)) {
                                        ivRightTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.scriptIconUrl).error(R.mipmap.default_avatar_icon).into(ivRightTop);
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
                                                .error(R.mipmap.default_avatar_icon)
                                                .into(new CustomTarget<Bitmap>() {
                                                    @Override
                                                    public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                                        BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                                        drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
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
                                        Glide.with(mContext).load(beans.scriptIconUrl).error(R.mipmap.default_avatar_icon).into(priceTag);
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

//                        if (item.scripts != null && item.scripts.size() > 0) {
//                            helper.setGone(R.id.tv_failure_state, false);
//                            helper.setGone(R.id.tv_failure_state_bg, false);
//                        } else {
//                            helper.setGone(R.id.tv_failure_state, true);
//                            helper.setGone(R.id.tv_failure_state_bg, true);
//                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    j++;
                }
            };
        } else {
            Log.e("USERCENTER", "  mGoodsAdapter.setNewData(listObj);");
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
                    new StaggeredDividerItemDecoration(8, 0x00000000)
            );
        }
        recommendGoodsRV.setAdapter(mGoodsAdapter);

        recommendGoodsRV.setItemViewCacheSize(20);

    }

    public void refreshCarInfo() {
        lila_tuijian_title.setVisibility(View.VISIBLE);
        ll_cart_no_more.setVisibility(View.GONE);
        getGoodsShoppingAction(false, false);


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
                        Log.e("USERCENTER", " mGoodsAdapter.replaceData(mCatList)");
                        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(
                                new MyDiffCallback(mGoodsAdapter.getData(), mCatList));
                        mGoodsAdapter.setNewDiffData(diffResult, mCatList);
//                        diffResult.dispatchUpdatesTo(mGoodsAdapter);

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
            positioner = "";
        }
//        if (positioner.isEmpty()) return;
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMoneySaveCardList(positioner, 0)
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
     * 注册成功轮询
     */
    Handler mHandler = new Handler() {
    };

    /**
     * 刷新省钱卡状态
     */
    private void setMoneySaveCard(MoneySaveCardBean cardBean) {
        if (ShareInfo.getInstance().isNew()) {
            if (cardBean.getCurrentDetail() == null) {
                if (round < 3) {
                    mHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            getMoneySaveCardInfo();
                            round++;
                        }
                    }, 2000);
                }
            } else {
                if (cardBean.getCurrentDetail().getReceiveType() == 2) {
                    showMoneyCardInfoDialog(cardBean);
                }
            }
        }
        if (cardBean.getCurrentDetail() == null && cardBean.getToApplyDetail() == null) {
            clCardView.setVisibility(View.GONE);
            return;
        } else {
            clCardView.setVisibility(View.VISIBLE);
        }
        ivRight.setVisibility(View.GONE);
        llCardDesc.setVisibility(View.VISIBLE);
        clCardNum.setVisibility(View.GONE);
        tvCardStatus.setText("");
        tvCardNum.setTypeface(OtfUtil.getBogleBold());
        boolean isLogin = AccountHelper.getInstance().isLogin();
        //开卡状态 0.未开过卡 1.未过期  2.即将过期（7天内） 3.已过期30天内  4.已过期30天以上
        if (!isLogin) {
            mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
            mTvMoneyCard.setText("注册即送超值省钱卡 每月可用" + cardBean.getCouponTotalNum() + "张券");
            mTvMoneyCard.setBackground(null);
        } else {
            int cardStatus = cardBean.getCardStatus();
            int isSave = cardBean.getIsSave();//是否省钱 1.已省  0：未省
            switch (cardStatus) {
                case 0:
                case 4:
                    //已登录
                    mTvMoneyCard.setText("立即开通");
                    mTvMoneyCard.setTextColor(getResources().getColor(R.color.color_683300));
                    mTvMoneyCard.setBackground(getResources().getDrawable(R.mipmap.icon_goto_open_card));
                    break;
                case 1:
                    mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
                    mTvMoneyCard.setText("每月可用" + cardBean.getCouponTotalNum() + "张券");
                    mTvMoneyCard.setBackground(null);
//                    ivRight.setVisibility(View.VISIBLE);
                    llCardDesc.setVisibility(View.GONE);
                    clCardNum.setVisibility(View.VISIBLE);
                    if (isSave == 1) {
                        tvCardNumTitle.setText("本月已省");
                        tvCardNum.setText(floatToString(cardBean.getOrderMoney()));
                        tvCardNumUnit.setText("元");
                    } else {
                        tvCardNumTitle.setText("当前可用");
                        tvCardNum.setText(floatToString(cardBean.getCanUsedCouponNum()));
                        tvCardNumUnit.setText("张");
                    }
                    break;
                case 2:
                case 3:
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
        if (cardBean.getCurrentDetail() != null && cardBean.getCurrentDetail().getInterests() != null) {
            bindBuyCouponAction(cardBean.getCurrentDetail().getInterests());
        } else if (cardBean.getToApplyDetail() != null && cardBean.getToApplyDetail().getInterests() != null) {
            bindBuyCouponAction(cardBean.getToApplyDetail().getInterests());
        }

    }

    /**
     * 获赠省钱卡到账弹窗
     */
    private void showMoneyCardInfoDialog(MoneySaveCardBean bean) {
        new MoneyCardDialog(requireActivity()).setData(bean)
                .withNextClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //跳转个人中心
                        pop();
                    }
                }).show();
        ShareInfo.getInstance().setNew(false);
    }

    /**
     * 刷新省钱卡优惠券数据
     *
     * @param data
     */
    private void bindBuyCouponAction(List<MoneyCardItemBean> data) {
        if (data == null) {
            return;
        }
        if (couponListAdapter == null) {
            couponListAdapter = new UserMoneyCardListAdapter(null);
            couponListAdapter.setOnItemChildClickListener((adapter, view, position) -> {
                switch (view.getId()) {
                    case R.id.ll_coupon_item:
                        ((SupportFragment) getParentFragment()).start(new MoneyCardFragment());
                        ticketRecycler.scrollToPosition(0);
                        break;
                }
            });
            ticketRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            ticketRecycler.setAdapter(couponListAdapter);
        }
        couponListAdapter.setNewData(data);
        couponListAdapter.notifyDataSetChanged();

    }

    /**
     * 退出登录，再次定位后，刷新省钱卡数据
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        if (event.getType() == AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS) {
            getUserCenterAdInfo();
            refreshCarInfo();
            getMoneySaveCardInfo();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserLoginChange(UserEvent userEvent) {
        if (userEvent.getType() == UserEvent.TYPE_LOGOUT) {
            badgeView.setVisibility(View.GONE);
            //提前设置省钱卡部分信息，避免接口缓慢
            tvCardStatus.setText("");
            mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
            mTvMoneyCard.setText("注册即送超值省钱卡");
            mTvMoneyCard.setBackground(null);
            llCardDesc.setVisibility(View.VISIBLE);
            clCardNum.setVisibility(View.GONE);
        } else {
            getMsgCount();
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        //刷新后 先设置可以加载更多 后面根据响应过来的数据设置是否可以加载更多
        refreshLayout.setEnableLoadMore(true);
        getGoodsShoppingAction(false, false);
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        getGoodsShoppingAction(false, true);
    }

    private void bindData(List<CategoryProductEntity> itemList, boolean hasMore) {
        refreshLayout.finishRefresh();//完成刷新
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
            refreshLayout.finishLoadMore();
            refreshLayout.finishRefresh();
            if (mPageNum == 1) {
                mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            } else {
                ll_cart_no_more.setVisibility(View.VISIBLE);
            }
        } else {
            if (hasMore) {
                refreshLayout.setEnableLoadMore(true);
            } else {
                ll_cart_no_more.setVisibility(View.VISIBLE);
                refreshLayout.setEnableLoadMore(false);
            }

//            if (itemList.size() % 20 == 0)
//                refreshLayout.setEnableLoadMore(true);
//            else
//                refreshLayout.setEnableLoadMore(false);
        }
        if (itemList == null) {
            return;
        }
        if (mPageNum == 1) {
//            mGoodsAdapter.setNewData(itemList);
            mCatList = new ArrayList<>();
        } else {
            int start = mGoodsAdapter.getData().size();
            mGoodsAdapter.addData(itemList);
            mGoodsAdapter.notifyItemRangeInserted(start, itemList.size());
//            mGoodsAdapter.addData(itemList);
        }
        mCatList.addAll(itemList);
        if (hasMore) {
            mPageNum++;
        }
        if (mCatList != null && !mCatList.isEmpty()) {
            getGoodsCount(mCatList);
            Log.e("USERCENTER", "    getGoodsCount(mCatList);V");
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

    private void setDeliveryLabel(TextView textView, List<String> deliveryTags) {
        if (CollectionUtils.isEmpty(deliveryTags)) {
            textView.setVisibility(View.INVISIBLE);
            return;
        }

        textView.setVisibility(View.VISIBLE);
        switch (deliveryTags.get(0)) {
            case "极速达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagFastDelivery);
                textView.setText(R.string.fast_delivery);
                textView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_line_7f0071dc_r3));
                break;
            case "准时达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagHalfDayDelivery);
                textView.setText(R.string.half_day_delivery);
                textView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_line_7f54b92a_r3));
                break;
            case "全城配":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagCityWideDelivery);
                textView.setText(R.string.city_wide_delivery);
                textView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_line_7f8e360d_r3));
                break;
            case "沃选购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagWalCertificated);
                textView.setText(R.string.wal_certificated);
                textView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_line_7ff16e0d_r3));
                break;
            case "全球购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagGlobalPurchasing);
                textView.setText(R.string.global_purchasing);
                textView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_line_7f6a00b4_r3));
                break;
        }
    }

//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onCartNumberEvent(CartNumberEvent event) {
//        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
//        if (event.getStartLocation() != null) {
//            //添加加车动效
//            updateCartCount(event.getStartLocation());
//        } else {
//        }
//        if (mCatList != null && !mCatList.isEmpty()) {
//            getGoodsCount(mCatList);
//        }
//    }

//    //更改头像成功监听
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onPayEvent(PictureEntityEvent event) throws FileNotFoundException {
//        switch (event.getType()) {
//            case 1:
//                Glide.with(_mActivity).load(event.getPictureUrl()).apply(GlideUtils.circleCrop(4)).into(mAvatarIV);
//                mAvatarIV2.setImageBitmap(BitmapFactory.decodeStream(this.getContext().getContentResolver().openInputStream(event.getPictureUrl())));
//                break;
//            case 2:
//                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
//                break;
//            case 3:
//                Glide.with(_mActivity).load(R.mipmap.boy_avatar).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
//                break;
//            case 4:
//                Glide.with(_mActivity).load(R.mipmap.girl_avatar).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
//                break;
//        }
//
//    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    /*--- 购物卡跳转微信小程序 （暂时保留）----*/
    private void upgradeVip() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_26475e5dbb3a"; // 填小程序原始id
        req.path = "pages/customer/pages/upgradeVip/index?mobile=" + mMobile;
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