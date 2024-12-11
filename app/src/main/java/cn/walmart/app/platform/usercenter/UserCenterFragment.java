package cn.walmart.app.platform.usercenter;

import static cn.walmart.app.utils.BitmapUtils.zoomImg;
import static cn.walmart.app.utils.StringUtil.floatToString;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.util.ArrayMap;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.CollectionUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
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

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.BuildConfig;
import cn.walmart.app.R;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.coupon.fragment.MyCouponFragment;
import cn.walmart.app.detail.GoodsDetailFragment;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.dialog.CornerRound;
import cn.walmart.app.event.AddressChangeSuccessEvent;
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
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.Link;
import cn.walmart.app.platform.home.bean.PictureListBean;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.platform.search.fragment.PlatformSearchFragment;
import cn.walmart.app.platform.usercenter.adapters.RecommendationItemAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserCenterNoticeAdAdapter;
import cn.walmart.app.platform.usercenter.adapters.UserMoneyCardListAdapter;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.platform.usercenter.bean.PlatformPageMultiItemAdUser;
import cn.walmart.app.platform.usercenter.bean.ReleaseUserBeanPageBean;
import cn.walmart.app.platform.usercenter.bean.UserCenterHomePageAdPager;
import cn.walmart.app.platform.usercenter.fragment.CardRechargeFragment;
import cn.walmart.app.platform.usercenter.fragment.CommentCenterFragment;
import cn.walmart.app.platform.usercenter.fragment.MoneyCardFragment;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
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
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 个人中心
 */
public class UserCenterFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {

    @BindView(R.id.tv_login_or_register)
    TextView mLoginWithRegisterTV;
    @BindView(R.id.badge_view)
    View badgeView;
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

    @BindView(R.id.iv_avatar)
    ImageView mAvatarIV;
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

    private UserMoneyCardListAdapter couponListAdapter;
    private BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt> mGoodsAdapter;
    private String TAG = "UserCenterFragment";
    private BaseFragment mFragment;
    private List<CategoryProductEntity> mCatList = new ArrayList<>(); //  商品列表
    private int page = 1;
    private HashMap<String, Boolean> flagCartFlagMap = new LinkedHashMap<>();

    @OnClick({R.id.iv_message,
            R.id.tv_check_orders, R.id.ly_pre_payment,
            R.id.ly_pre_distribution, R.id.ly_distribution, R.id.ly_consumed_order, R.id.ly_refund_after_sales
            , R.id.tv_login_or_register, R.id.coupon_ly, R.id.iv_avatar, R.id.ly_about, R.id.ly_card, R.id.ly_pre_service,
            R.id.ly_receive_address})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_message:
                // 右上角 - 消息中心
                startMessageIfLogin();
                break;
            case R.id.tv_login_or_register:
                if (AccountHelper.getInstance().isLogin()) {
                    ((SupportFragment) getParentFragment()).start(new PersonalInfoFragment());
                } else {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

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
                    ((SupportFragment) getParentFragment()).start(ShopAddressSelectFragment.newInstance(true));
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
            case R.id.iv_avatar:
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

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        Log.v("---》UserCenterFragment", "onSupportVisible");
        mFragment = this;
        if (AccountHelper.getInstance().isLogin()) {
            try {
                final String headPicUrl = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.headPicUrl", "");
//                Glide.with(_mActivity).load(headPicUrl).apply(GlideUtils.circleCrop(4)).into(mAvatarIV);//暂时不用远端太丑的图片该功能暂时注释
                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(mAvatarIV);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
            try {
                //final String moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
                String mobile = userInfoBean.getMobile();
                String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                mLoginWithRegisterTV.setText(phoneNumber);
                /*mLoginWithRegisterTV.setClickable(false);*/
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
            //未读消息
            getMsgCount();
        } else {
            mLoginWithRegisterTV.setClickable(true);
            mAvatarIV.setImageResource(R.mipmap.default_avatar_icon);
            mLoginWithRegisterTV.setText(getResources().getString(R.string.str_login_register));
        }
        //省钱卡信息
        getMoneySaveCardInfo();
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
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnLoadMoreListener(this);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setRefreshFooter(new DefaultRefreshFooter(getContext()));
        ImmersionBar.with(this)
                .statusBarColor(R.color.transparent)
                .statusBarDarkFont(false)
                .init();

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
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
        getUserCenterAdInfo();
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

    //个人中心广告轮播图
    private void getUserCenterAdInfo() {
        //默认深圳北站
        double longitude = 114.030865;
        double latitude = 22.610815;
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
        String cityCode = ShareInfo.getInstance().getCityCode();

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPageUserCenterAd("zh_CN", "26", cityCode, areaCode, longitude, latitude, positioner)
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
                    if (null != pictureEntity.getLink()) {
                        Link link = pictureEntity.getLink();
                        if (null != link) {
                            /**
                             * 跳转类型type： 1.外链  2商品详情  3 关键字（key）搜索页   4 站内页（路由）目前根据名字 5： 分类 6 营销页 7 任务组 8 加车商品 9订单详情 10售后详情
                             */
                            if ("1".equals(link.getType())) {
                                //跳连接
                                WidgetJumpHelper widgetJumpHelper = new WidgetJumpHelper((BaseFragment) getParentFragment());
                                widgetJumpHelper.linkJump(link.getData());
                            } else if ("4".equals(link.getType())) {
                                //跳购物车
                                /*Toast.makeText(_mActivity,"配置是购物车",Toast.LENGTH_SHORT).show();*/
                                if (!AccountHelper.getInstance().isLogin()) {
                                    // 登录/注册
                                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                                } else {
                                    /*WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.addCartNew(categoryProductEntityToListObj(item));*/
                                    ((SupportFragment) getParentFragment()).start(CartFragment.newInstance(true));

                                }
                            } else if ("3".equals(link.getType())) {
                                /*Toast.makeText(_mActivity,"配置是图片",Toast.LENGTH_SHORT).show();*/
                                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance(TAG));
                            } else if ("2".equals(link.getType())) {
                                //商品详情
                                /*GoodsDetailFragment.startFragment(this, String.valueOf(pictureEntity));*/
                            } else if ("5".equals(link.getType())) {
                                //分类

                            } else if ("6".equals(link.getType())) {
                                //营销页

                            } else if ("7".equals(link.getType())) {
                                //任务组
                            } else if ("8".equals(link.getType())) {
                                //加车商品
                            } else if ("9".equals(link.getType())) {
                                //订单详情
                            } else if ("10".equals(link.getType())) {
                                //售后详情
                            }
                        }
                    }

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
            ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false));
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

    private void getMsgCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    hideLoading();
                    iv_message.setImageResource(R.mipmap.iv_message_black);
                    badgeView.setVisibility(MsgCountBean.getUnReadMsgCount() > 0 ? View.VISIBLE : View.GONE);
//                    iv_message.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_icon : R.mipmap.iv_message_black);
//                    iv_message_a.setImageResource(MsgCountBean.getUnReadMsgCount() > 0 ? R.mipmap.unread_msg_white_icon : R.mipmap.ic_message_white);
                }, throwable -> {
                    hideLoading();

                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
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
     /*   longitude = 114.030865;
        latitude = 22.610815;
        areaCode = "440309";
        positioner = "2410170000000004-1-0.174807,2410180000000029-2-0.174807,2410160000000308-3-7.603796";
*/
        RetrofitClient.getInstance().getNewApiService()
                .reviewSearch(page, 20, longitude, latitude, areaCode, 0, 1, 10, positioner)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result == null || result.productList == null || result.productList.isEmpty()) {
                        if (mGoodsAdapter != null) {
                            /*page--;*/
                            mGoodsAdapter.notifyDataSetChanged();
                            checkFinishComplete();
                        }
                        return;
                    }
                    //更新数据到适配器上
                    Map<String, Integer> cartCountMap = new HashMap<>();
                    // 获取值的集合的迭代器
                    for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                        LogUtils.d(TAG, "getGoodsCount " + entry.getKey() + ":" + entry.getValue());
                    }
                    //获取价格再一起显示
                    getPriceStockList(result.productList);
                  /*  if (result.productList != null && !cartCountMap.isEmpty()) {
                        for (CategoryProductEntity entity : mCatList) {
                            String key = entity.mpId+"";
                            if (cartCountMap.containsKey(key)) {
                                if(cartCountMap.get(key) != null){
                                    entity.quantityInCart = (cartCountMap.get(key).intValue());
                                }
                            }
                        }
                        mGoodsAdapter.notifyDataSetChanged();
                    }*/
                    mGoodsAdapter.notifyDataSetChanged();
                    bindData(result.productList);
                    page++;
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
                                Glide.with(imageView).load(resource).into(imageView);
                            }
                        }
                    });
                    TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                    tv_goods_count.setVisibility(View.GONE);
                    if (flagCartFlagMap != null) {
                        if (flagCartFlagMap.get(item.mpId + "") != null) {
                            if (flagCartFlagMap.get(item.mpId + "")) {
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
                            }
                        }
                    }
                    if (0 > item.stockNum) {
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
                    helper.setText(R.id.tv_recommend_goods_price, "¥" + PriceUtils.zHuan2(realPrice))
                            .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.subtitle))
                            .setText(R.id.tv_goods_sub_title, item.subtitle)  //  卖点信息
                            .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.unit))
                            .setText(R.id.tv_goods_unit, "/" + item.unit) //  销售单位

                            .setOnClickListener(R.id.rl_top_view, v -> {
                                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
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

                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.addCartNew(categoryProductEntityToListObj(item));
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

                        if (item.scripts != null && item.scripts.size() > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.tv_failure_state_bg, false);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.tv_failure_state_bg, true);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    j++;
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
                    new StaggeredDividerItemDecoration(8, 0x00000000)
            );
        }
        recommendGoodsRV.setAdapter(mGoodsAdapter);
        recommendGoodsRV.setItemViewCacheSize(20);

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
            positioner = "";
        }
        if (positioner.isEmpty()) return;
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
     * 刷新省钱卡状态
     */
    private void setMoneySaveCard(MoneySaveCardBean cardBean) {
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
                    ivRight.setVisibility(View.VISIBLE);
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
            getMoneySaveCardInfo();
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        getGoodsShoppingAction(false, false);
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        getGoodsShoppingAction(false, false);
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
            //注意 只有首次加载够1页数据 才可加载更多
            if (itemList.size() == 20)
                refreshLayout.setEnableLoadMore(true);
            else
                refreshLayout.setEnableLoadMore(false);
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
        if (mCatList != null && !mCatList.isEmpty()) {
            getGoodsCount(mCatList);
        }
    }

    //更改头像成功监听
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PictureEntityEvent event) throws FileNotFoundException {
        switch (event.getType()) {
            case 1:
                Glide.with(_mActivity).load(event.getPictureUrl()).apply(GlideUtils.circleCrop(4)).into(mAvatarIV);
                mAvatarIV2.setImageBitmap(BitmapFactory.decodeStream(this.getContext().getContentResolver().openInputStream(event.getPictureUrl())));
                break;
            case 2:
                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
                break;
            case 3:
                Glide.with(_mActivity).load(R.mipmap.boy_avatar).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
                break;
            case 4:
                Glide.with(_mActivity).load(R.mipmap.girl_avatar).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
                break;
        }

    }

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