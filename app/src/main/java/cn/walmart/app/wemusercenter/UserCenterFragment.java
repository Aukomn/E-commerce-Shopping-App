package cn.walmart.app.wemusercenter;

import static cn.walmart.app.wemutil.StringUtil.floatToString;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.alibaba.fastjson.JSON;
import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.BuildConfig;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.MsgCentreFragment;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PictureListBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.wemmodel.event.UserInfoSavedEvent;
import cn.walmart.app.wemorder.aftersale.NewAfterSalesFragment;
import cn.walmart.app.wemorder.allorder.fragment.OrderFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSalesListFragment;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemother.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemusercenter.about.fragment.AboutFragment;
import cn.walmart.app.wemusercenter.about.fragment.CardRechargeFragment;
import cn.walmart.app.wemusercenter.adapter.UserCenterGoodsItemAdapter;
import cn.walmart.app.wemusercenter.adapter.UserCenterNoticeAdAdapter;
import cn.walmart.app.wemusercenter.adapter.UserMoneyCardListAdapter;
import cn.walmart.app.wemusercenter.dialog.CallServiceTipsPopup;
import cn.walmart.app.wemusercenter.dialog.MoneyCardDialogCard;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemusercenter.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.wemusercenter.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.wemusercenter.usercenter.fragment.CommentCenterFragment;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.H5WebFragment;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemutil.network.NetworkEvent;
import cn.walmart.app.wemwidget.BadgeValueTextView;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.RefBean;
import cn.walmart.app.wemwidget.indicator.MyRectangleIndicator;
import cn.walmart.app.wemwidget.recyclerview.CategoryRefreshNextFooter;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 个人中心
 */
public class UserCenterFragment extends BaseFragment implements EasyPermissions.PermissionCallbacks {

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

    @BindView(R.id.ll_cart_no_more)
    LinearLayout ll_cart_no_more;
    @BindView(R.id.ly_user_center_goods_shopping_pull_refresh)
    SmartRefreshLayout smartRefreshLayout;

    private boolean isPositionerSuccess = false;

    private boolean isOnlyRefreshGoodsCount = false;

    //修改个人信息接口

    private UserMoneyCardListAdapter couponListAdapter;
    private BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> mGoodsAdapter;
    private final String TAG = "UserCenterFragment";
    private BaseFragment mFragment;
    private final List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表
    private int mPageNum = 1;
    private String sequenceId = "";
    private final HashMap<String, Boolean> flagCartFlagMap = new LinkedHashMap<>();
    private int round = 0;//轮询次数

    private UserCenterGoodsItemAdapter mGoodsListAdapter;
    private StaggeredGridLayoutManager layoutManager;
    CmsHomeAdapter cmsHomeAdapter;
    private boolean canLoadMore;
    private CallServiceTipsPopup placementLocationTipsPopup;

    private boolean isFirst = true;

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
                            .setContent("请到【微信小程序-沃尔玛卡包】管理或绑定")
                            .setRightText("我知道了")
                            .showPopupWindow();
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, null);
                }

                break;
            case R.id.ly_pre_service:
                placementLocationTipsPopup.showPopupWindow();
//                ((SupportFragment) getParentFragment()).start(H5WebFragment.getInstance("https://wlmart-imgdata-1258994470.file.myqcloud.com/walmart/kefu/prod/kefu-online-230906.6.html?h5QueryData={%22wid%22:224412160,%22unionid%22:%22owKUrw1bs1FjNkU0Nc0nYhwBIrNs%22,%22nickName%22:%22Frank%22,%22mobile%22:%2215618525807%22,%22avatar%22:%22https://wx.qlogo.cn/mmopen/vi_32/ajNVdqHZLLB61eHw7NjYZYKfXwDdljS3RDpXK5V7IW54d0eEpDaOEbc5c3sD6pibKPAQyw81B7KvrRf6zmN3YEw/132%22,%22identityNameList%22:[%22%E8%80%81%E5%AE%A2%22,%22%E6%96%B0%E4%B8%8B%E5%8D%95%E5%AE%A2%E6%88%B7%22,%2290%E5%A4%A9%E6%96%B0%E5%AE%A2%22,%22%E9%9D%9E%E9%A6%96%E5%8D%95%E7%94%A8%E6%88%B7%22,%22180%E5%A4%A9%E6%96%B0%E5%AE%A2%22,%222%E5%8D%95%E6%96%B0%E5%AE%A2%22],%22createTime%22:%222019-09-20%2023:40:39%22,%22city%22:%22%22}"));
                break;
            case R.id.clCardView:
                goToMoneyCardPage();
                break;

        }
    }

    private long mLastTouchTime;

    private void goToMoneyCardPage() {
        MoneyCardFragment moneyCardFragment = new MoneyCardFragment();
        moneyCardFragment.setReferPath(getPath());
        long time = System.currentTimeMillis();
        if (time - mLastTouchTime < 2000) {
            return;
        }
        mLastTouchTime = time;
        ((SupportFragment) getParentFragment()).start(moneyCardFragment);
        ticketRecycler.scrollToPosition(0);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center;
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        placementLocationTipsPopup = new CallServiceTipsPopup(UserCenterFragment.this);
        smartRefreshLayout.setRefreshFooter(new CategoryRefreshNextFooter(getContext()));
        smartRefreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                getGoodsShoppingAction();
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
            }
        });

        smartRefreshLayout.setEnableRefresh(false);
        smartRefreshLayout.setEnableLoadMore(true);
        widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initRecycler();

//        getGoodsShoppingAction();
//        initGoodsShoopingView(null);
        //广告轮播图banner广告
//        getUserCenterAdInfo();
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

    private void initRecycler() {
        mCatList.clear();
        mGoodsListAdapter = new UserCenterGoodsItemAdapter();
        mGoodsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                GoodsListItemBean bean = mGoodsListAdapter.getData().get(i);
                if (view.getId() == R.id.llGoodsItemView) {
                    isPositionerSuccess = true;
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper((BaseFragment) getParentFragment());
                    widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
                } else if (view.getId() == R.id.ivAddBtn) {
                    if (bean.getStockNum() > 0) {
                        if (AccountHelper.getInstance().isLogin()) {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper((BaseFragment) getParentFragment());
                            int[] rlAddLocation = new int[2];
                            view.getLocationOnScreen(rlAddLocation);
                            widgetsGoodsCommonsHelper.addCartNew(String.valueOf(bean.getId()), rlAddLocation, bean.isShowNewCustomer() ? "1400" : "", false);
                        } else {
                            // 暂时使用 Activity 跳转（Fragment）
                            final Activity activity = App.getInstance().getTopActivity();
                            //防止连点两次登录
                            if (activity instanceof LoginBaseActivity) {
                                return;
                            }
                            if (activity != null) {
                                activity.startActivity(new Intent(activity, LoginActivity.class));
                            }
                        }
                    }
                }
            }
        });

        layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recommendGoodsRV.setLayoutManager(layoutManager);
        if (recommendGoodsRV.getItemDecorationCount() == 0) {
            recommendGoodsRV.addItemDecoration(
                    new StaggeredDividerItemDecoration(8, 0x00000000)
            );

        }
        recommendGoodsRV.setItemAnimator(null);
        recommendGoodsRV.setAdapter(mGoodsListAdapter);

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
        double longitude;
        double latitude;
        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
            longitude = 0;
            latitude = 0;
        } else {
            longitude = latLng.longitude;
            latitude = latLng.latitude;
        }
        //LatLng  为null时  直接取空指针
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPageUserCenterAd("zh_CN", "26", cityCode, areaCode, longitude + "", latitude + "", positioner)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    bindAdInfo(result.data);
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }

    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();
        if (releasePageBean.getModuleList().size() != 0) {
            //记录最后一个组件的id
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
            int i = 0;
            for (ReleasePageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==55" + widgets_type);
                if ("swiper".equals(widgets_type)) {
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
                    return multiItems;
                }
            }
        }
        return multiItems;
    }

    private void bindAdInfo(ReleasePageBean releasePageBean) throws JSONException {
        /*cvUserCenterAd.setVisibility(View.VISIBLE);*/
        if (releasePageBean == null || releasePageBean.getModuleList() == null) {
            cvUserCenterAd.setVisibility(View.GONE);
            return;
        }
        List<PlatformPageMultiItem> platformPageMultiItemList = transformDataForProvider(releasePageBean);
        List<PictureListBean> pictureListBeans = new ArrayList<>();
        if (null != platformPageMultiItemList && 0 < platformPageMultiItemList.size()) {
            PlatformPageMultiItem platformPageMultiItem = platformPageMultiItemList.get(0);
            if (null != platformPageMultiItem) {
                if (null != platformPageMultiItem.getModuleListBean()) {
                    if (null != platformPageMultiItem.getModuleListBean().getTemplateVariable()) {
                        ReleasePageBean.ModuleListBean moduleListBean = platformPageMultiItem.getModuleListBean();
                        if (null != moduleListBean) {
                            List<String> picString = moduleListBean.getTemplateVariable().getList();
//                            Gson gson = new Gson();
                            for (String pic : picString) {

                                JSONObject jsonObject = new JSONObject(pic);
                                JSONObject jsonLinkObject = jsonObject.getJSONObject("link");
//                                if (jsonLinkObject.has("ref") && !StringUtil.isEmpty(jsonLinkObject.getString("ref")) && !jsonLinkObject.getString("ref").equals("[]")) {//后台返回ref 有时候是""
//                                    pictureListBeans.add(gson.fromJson(pic, PictureListBean.class));
//                                } else {
                                PictureListBean item = new PictureListBean();
                                LinkBean linkBean = new LinkBean();
                                item.setImgSrc(jsonObject.has("imgSrc") ? jsonObject.getString("imgSrc") : "");
                                linkBean.setData(jsonLinkObject.has("data") ? jsonLinkObject.getString("data") : "");
                                linkBean.setType(jsonLinkObject.has("type") ? jsonLinkObject.getString("type") : "");
                                List<RefBean> ref = new ArrayList<>();
                                if (jsonLinkObject.has("ref") && !StringUtil.isEmpty(jsonLinkObject.getString("ref")) && !jsonLinkObject.getString("ref").equals("[]")) {
                                    ref = JSON.parseArray(jsonLinkObject.getString("ref"), RefBean.class);
                                }
                                linkBean.setRef(ref);
                                item.setLink(linkBean);
                                pictureListBeans.add(item);
//                                }
                            }
                        }
                        if (null != pictureListBeans && pictureListBeans.size() > 0) {
                            //展示ad
                            cvUserCenterAd.setVisibility(View.VISIBLE);
                            lyUserCenterAd.start();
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
                    LinkDataUtil.setReferPath(getPath());
                    LinkDataUtil.setLinkClick((BaseFragment) getParentFragment(), pictureEntity.getLink());
                }
            }
        });
        // lyUserCenterAd.setIndicator(new CircleIndicator(getContext()));
        lyUserCenterAd.setIndicator(new MyRectangleIndicator(getContext()));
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
            ((SupportFragment) getParentFragment()).start(OrderFragment.newInstance(type, isGroup, false, "个人中心"));
//            ((SupportFragment) getParentFragment()).start(OrderContainerFragment.newInstance(type, isGroup, false));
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
    private void getGoodsShoppingAction() {
//        if (mPageNum == 1) {
//            showLoading();
//        }
        String cityCode = ShareInfo.getInstance().getCityCode();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        String positioner = ShareInfo.getInstance().getPositioner();

        Map<String, Object> params = new ArrayMap<>();
        params.put("pageNum", mPageNum);
        params.put("pageSize", 10);
        params.put("sequenceId", sequenceId);
        params.put("longitude", latLng == null ? 0 : latLng.longitude);
        params.put("latitude", latLng == null ? 0 : latLng.latitude);
        params.put("areaCode", areaCode);
        params.put("historyType", 0);
        params.put("preview", 1);
        params.put("searchRequestType", 10);
        params.put("positioner", positioner);

        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
//            mGoodsListAdapter.setNewData(null);
            smartRefreshLayout.setEnableLoadMore(false);
            ll_cart_no_more.setVisibility(View.VISIBLE);
//            return;
        }
        RetrofitClient.getInstance().getNewApiService()
//                .reviewSearch(mPageNum, 10, sequenceId, latLng == null ? 0 : latLng.longitude, latLng == null ? 0 : latLng.latitude, areaCode, 0, 1, 10, positioner)
                .reviewSearch(params)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    sequenceId = StringUtil.isEmpty(result.getSequenceId()) ? "" : result.getSequenceId();
                    canLoadMore = result.isHasMore();
                    if (result.getProductList() == null || result.getProductList().isEmpty()) {
                        ll_cart_no_more.setVisibility(View.VISIBLE);
                        smartRefreshLayout.finishLoadMore();
                        if (mPageNum == 1) {
                            mGoodsListAdapter.setNewData(null);
                        }
                    } else {
                        getPriceStockList(result.getProductList());
                    }
                }, throwable -> {
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                });
    }


    //获取价格
    @SuppressLint("CheckResult")
    public void getPriceStockList(List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(String.valueOf(obj.getMpId()));
        }
        String goodsId = String.join(",", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(goodsId, SysGlobal.getAreaCode(), ShareInfo.getInstance().getPositioner())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<CategoryProductsPriceEntity> productsPrice = result.getData();
                    for (GoodModuleDataBean.ListObj obj : listObj) { //商品列表匹配价格
                        String id = obj.getMpId();
                        if (obj.getDeliveryTags() != null && obj.getDeliveryTags().size() > 0) {
                            String tagName = obj.getDeliveryTags().get(0);
                            if ("极速达".equals(tagName)) {
                                obj.setDeliveryType(1);
                            } else if ("准时达".equals(tagName)) {
                                obj.setDeliveryType(2);
                            } else if ("全城配".equals(tagName)) {
                                obj.setDeliveryType(3);
                            } else if ("全球购".equals(tagName)) {
                                obj.setDeliveryType(4);
                            } else if ("沃选购".equals(tagName)) {
                                obj.setDeliveryType(5);
                            }
                        }
                        for (CategoryProductsPriceEntity entity : productsPrice) {
                            String id2 = String.valueOf(entity.getMpId());
                            if (id2.equals(id)) {
                                obj.setHermesType(String.valueOf(entity.hermesType));
                                double price = AppCommonValueUtils.getRealPirce(entity.salePriceWithTax, String.valueOf(entity.memberPrice), String.valueOf(entity.hermesPrice));
                                obj.setPrice(String.valueOf(price));
                                obj.setOptionTagList(entity.optionTagList);
                                obj.setCouponTagList(entity.couponTagList);
                                //obj.setScripts(entity.getScripts());
                                obj.setStockNum("" + entity.stockNum);
                                obj.setUnit(entity.unit);
                                if (entity.strikeThroughPrice != null) {
                                    obj.setStrikeThroughPrice(String.valueOf(entity.strikeThroughPrice));
                                }
                                break;
                            }
                        }
                    }
//                    if (result != null && result.getData() != null) {
//
//                        for (UserCenterTuiJianProductListDTOBean item1 : listObj) {
//                            for (PriceNewBean.Data item2 : result.getData()) {
//                                if (item2 != null) {
//                                    if (item1.getMpId() == item2.getMarketPrice()) {
//                                        GoodModuleDataBean.ListObj listObj1 = new GoodModuleDataBean.ListObj();
//                                        listObj1.setUnit(item2.getUnit());
//                                        listObj1.setHermesType(item2.getHermesType());
//                                        listObj1.setMarketPrice(String.valueOf(item2.getMarketPrice()));
//                                        listObj1.setStockNum(String.valueOf(item2.getStockNum()));
//                                        listObj1.setMerchantId(item2.getMerchantId());
//                                        List<CategoryProductsPriceEntity.CouponTag> tags = new ArrayList<>();
//                                        for (PriceNewBean.Data.CouponTag tag : item2.getCouponTagList()) {
//                                            CategoryProductsPriceEntity.CouponTag tag1 = new CategoryProductsPriceEntity.CouponTag();
//                                            tag1.id = Long.valueOf(tag.getId());
//                                            tag1.isInterestCard = tag.getIsInterestCard();
//                                            tag1.receivable = tag.getReceivable();
//                                            tag1.hasCoupon = tag.getHasCoupon();
//                                            tag1.storeCanUse = tag.getStoreCanUse();
//                                            tag1.subType = tag.getSubType();
//                                            tag1.tagName = tag.getTagName();
//                                            tag1.tagDesc = tag.getTagDesc();
//                                            tag1.type = tag.getType();
//                                            tags.add(tag1);
//                                        }
//                                        listObj1.setCouponTagList(tags);
//                                        listObj1.
//                                        mCatList.add(listObj1);
//                                    }
//                                }
//                            }
//                        }
////
////                        int i = 0;
////                        for (UserCenterTuiJianProductListDTOBean obj : listObj) {
////                            targetList.add(i, choiceSaleAction(listObj, obj, result.getData(), i));
////                            i++;
////                        }
//                    }
//                    mCatList.clear();
//                    mCatList.addAll(targetList);
                    setMultiItem2(listObj);
                    getGoodsCount(listObj);
                }, throwable -> {
                    setMultiItem2(listObj);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void refreshCarInfo() {
        ll_cart_no_more.setVisibility(View.GONE);
        getGoodsShoppingAction();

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
                    && null != entityParam.code && Boolean.parseBoolean(entityParam.code));
            listObj.setFrontCategorySet(!"null".equals(entityParam.deliveryTags)
                    && null != entityParam.deliveryTags
                    ? entityParam.deliveryTags.toString() : "");

            listObj.setH5DetailUrl(!"null".equals(entityParam.url60x60)
                    && null != entityParam.url60x60
                    ? entityParam.url60x60 : "");
            listObj.setIconTexts(!"null".equals(entityParam.brandName)
                    && null != entityParam.brandName
                    ? entityParam.brandName : "");
            listObj.setIconUrls(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setLackOfStock(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setLinkUrl(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setLiveStatus(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ? entityParam.picUrl : "");
            listObj.setMarketPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ? entityParam.marketPrice + "" : "");

            listObj.setMerchantId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId : 0);

            listObj.setMerchantName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ? entityParam.picUrl : "");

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
                    && null != entityParam.distance && (boolean) entityParam.distance);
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
    private void getGoodsCount(List<GoodModuleDataBean.ListObj> listObj) {
        if (!AccountHelper.getInstance().isLogin()) {
            return;
        }
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            GoodModuleDataBean.ListObj entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.getMpId());
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result == null || result.getData() == null) {
                        LogUtils.d(TAG, "getGoodsCount empty");
                        return;
                    }
                    if (result.getCode().equals("770012")) {
                        AccountHelper.getInstance().emptyLoginData();
                    }
                    Map<String, Integer> cartCountMap = result.getData();
                    // 获取值的集合的迭代器
                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (int i = 0; i < mCatList.size(); i++) {
                            GoodModuleDataBean.ListObj entity = mCatList.get(i);
                            String key = entity.getMpId();
                            if (cartCountMap.containsKey(key)) {
                                if (cartCountMap.get(key) != null) {
                                    if (cartCountMap.get(key).intValue() != entity.getQuantityInCart()) {
                                        entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                        //mGoodsAdapter.notifyItemChanged(i);
                                        if (mGoodsListAdapter.getData().size() > i) {
                                            mGoodsListAdapter.getData().get(i).setAddNum(cartCountMap.get(key).intValue());
                                            mGoodsListAdapter.notifyItemChanged(i);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }, throwable -> {
//                    ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                });
    }

    /**
     * 获取省钱卡信息
     */
    @SuppressLint("CheckResult")
    private void getMoneySaveCardInfo(boolean isVisiable) {
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null) {
            positioner = "";
        }
//        if (positioner.isEmpty()) return;
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMoneySaveCardList(positioner, 1)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    setMoneySaveCard(result, isVisiable);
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
    private void setMoneySaveCard(MoneySaveCardBean cardBean, boolean isVisiable) {
        if (isVisiable && ShareInfo.getInstance().isNew()) {
            if (cardBean.getCurrentDetail() == null) {
                if (round < 3) {
                    mHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            getMoneySaveCardInfo(true);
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

        if (cardBean.getToApplyDetail() == null) {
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
        int cardStatus = cardBean.getCardStatus();
        if (!isLogin) {
            mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
            mTvMoneyCard.setText("注册即送超值省钱卡 每月可用" + cardBean.getCouponTotalNum() + "张券");
            mTvMoneyCard.setBackground(null);
        } else {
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
        if (cardStatus == 0 || cardStatus == 3 || cardStatus == 4) {
            if (cardBean.getToApplyDetail() != null && cardBean.getToApplyDetail().getInterests() != null) {
                bindBuyCouponAction(cardBean.getToApplyDetail().getInterests());
            }
        } else {
            if (cardBean.getCurrentDetail() != null && cardBean.getCurrentDetail().getInterests() != null) {
                bindBuyCouponAction(cardBean.getCurrentDetail().getInterests());
            }
        }
    }

    /**
     * 获赠省钱卡到账弹窗
     */
    private void showMoneyCardInfoDialog(MoneySaveCardBean bean) {
        new MoneyCardDialogCard(requireActivity()).setData(bean)
                .withNextClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //跳转个人中心
                        pop();
                    }
                }).show();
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
                        goToMoneyCardPage();
                        break;
                }
            });
            ticketRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            ticketRecycler.setAdapter(couponListAdapter);
        }
        couponListAdapter.setNewData(data);
        ticketRecycler.scrollToPosition(0);
        couponListAdapter.notifyDataSetChanged();

    }

    /**
     * 退出登录，再次定位后，刷新省钱卡数据
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        if (event.getType() == AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS) {
            isPositionerSuccess = true;
            sequenceId = "";
            smartRefreshLayout.setEnableLoadMore(true);
            mPageNum = 1;
            getUserCenterAdInfo();
            getMoneySaveCardInfo(false);
            refreshCarInfo();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserLoginChange(UserEvent userEvent) {
        isPositionerSuccess = true;
        if (userEvent.getType() == UserEvent.TYPE_LOGOUT) {
            badgeView.setVisibility(View.GONE);
            //提前设置省钱卡部分信息，避免接口缓慢
            tvCardStatus.setText("");
            mTvMoneyCard.setTextColor(getResources().getColor(R.color.white));
            mTvMoneyCard.setText("注册即送超值省钱卡");
            mTvMoneyCard.setBackground(null);
            llCardDesc.setVisibility(View.VISIBLE);
            clCardNum.setVisibility(View.GONE);
            //省钱卡信息
            round = 0;
        } else {
            getMsgCount();
            getMoneySaveCardInfo(false);
        }
        mPageNum = 1;
        sequenceId = "";
        getUserCenterAdInfo();
        refreshCarInfo();

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
        if (mCatList != null && !mCatList.isEmpty()) {
            isOnlyRefreshGoodsCount = false;
            getGoodsCount(mCatList);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserInfoSaved(UserInfoSavedEvent event) {
        if (AccountHelper.getInstance().isLogin()) {
            try {
                UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
                String mobile = userInfoBean.getMobile();
                String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                mLoginWithRegisterTV.setText(phoneNumber);
                Glide.with(getActivity()).load(userInfoBean.getHeadPicUrl()).placeholder(R.mipmap.picture1).error(R.mipmap.picture1).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
        }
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

                Glide.with(getActivity()).load(userInfoBean.getHeadPicUrl()).placeholder(R.mipmap.picture1).error(R.mipmap.picture1).apply(GlideUtils.circleCrop(4)).into(mAvatarIV2);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }

        } else {
            mLoginWithRegisterTV.setClickable(true);
            mAvatarIV2.setImageResource(R.mipmap.picture1);
            mLoginWithRegisterTV.setText(getResources().getString(R.string.str_login_register));
        }
        if (isPositionerSuccess) {
            isPositionerSuccess = false;
        } else {
            //未读消息
            getMsgCount();
            //省钱卡信息
            round = 0;
            getUserCenterAdInfo();
            refreshCarInfo();
            if (mCatList != null && !mCatList.isEmpty()) {
                if (isOnlyRefreshGoodsCount) {
                    getGoodsCount(mCatList);
                    isOnlyRefreshGoodsCount = false;
                }
            }

        }
        getMoneySaveCardInfo(true);


        BuriedPointUtil.getInstance().addPageViewPoint(isFirst, getPath(), null);

    }

    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.userCenter;
        path.pageName = "我的";

        return path;
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isOnlyRefreshGoodsCount = true;
        isFirst = false;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), null);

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
        return "HUAWEI".equalsIgnoreCase(manufacturer);
    }

    private void setMultiItem2(List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<GoodsListItemBean> goodsList = new ArrayList();
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())) {
                    bean.setId(Long.parseLong(data.getMpId()));
                }
                bean.setCode(data.getCode());
                bean.setFirstName(data.getMpName());
                bean.setSecondName(data.getSubtitle());
                if (data.getSellingPoints() != null && data.getSellingPoints().size() > 0) {
                    bean.setSellingPoints(data.getSellingPoints().get(0));
                }
                bean.setDeliveryType(data.getDeliveryType());
                bean.setPictureUrl(StringUtil.isEmpty(data.getUrl300()) ? StringUtil.isEmpty(data.getUrl600()) ? data.getPicUrl() : data.getUrl600() : data.getUrl300());
                if (!TextUtils.isEmpty(data.getPrice())) {
                    bean.setPrice(Double.parseDouble(data.getPrice()));
                }
                if (!TextUtils.isEmpty(data.getStrikeThroughPrice())) {
                    bean.setStrikePrice(Double.parseDouble(data.getStrikeThroughPrice()));
                }
                if (!TextUtils.isEmpty(data.getStockNum())) {
                    bean.setStockNum((int) Double.parseDouble(data.getStockNum()));
                }

                bean.setMoreStyle(false);
                //bean.setShowNewCustomer("1400".equals(data.getHermesType()));
                bean.setGoodsUnit(data.getUnit());
                ArrayList<String> nameTags = new ArrayList<>();
                ArrayList<String> priceTags = new ArrayList<>();
                if (data.getScripts() != null) {
                    for (GoodModuleDataBean.ListObj.ScriptBean script : data.getScripts()) {
                        switch (script.getDisplayType()) {
                            case 1://左上
                                bean.setIconTL(script.getScriptIconUrl());
                                break;
                            case 2://右上
                                bean.setIconTR(script.getScriptIconUrl());
                                break;
                            case 4://价格前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    priceTags.add(script.getScriptIconUrl());
                                }
                                break;
                            case 3://名称前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    nameTags.add(script.getScriptIconUrl());
                                }
                                break;
                        }
                    }
                }
                bean.setPriceTags(priceTags);
                bean.setNameTags(nameTags);
                ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = new ArrayList<>();
                int count = 2;
                if (data.getCouponTagList() != null) {
                    if (data.optionTagList != null && data.optionTagList.size() > 0) {
                        count--;
                    }
                    boolean isHavaCard = false;
                    for (CategoryProductsPriceEntity.CouponTag coupon : data.getCouponTagList()) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            if (coupon.isInterestCard == 1) {
                                isHavaCard = true;
                                option.setType(1);
                            } else {
                                option.setType(2);
                            }
                            option.setId(coupon.id);
                            option.setDesc(coupon.tagDesc);
                            option.setName(coupon.tagName);
                            couponList.add(option);
                            count--;
                        } else {
                            break;
                        }
                    }
                }
                if (data.optionTagList != null) {
                    count = 2 - couponList.size();
                    for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            option.setType(3);
                            option.setId(optionTag.id);
                            option.setDesc(optionTag.tagDesc);
                            option.setName(optionTag.tagName);
                            couponList.add(option);
                            count++;
                        } else {
                            break;
                        }
                    }
                }
                bean.setGoodsCoupons(couponList);
                goodsList.add(bean);
            }
        }

        if (mPageNum == 1) {
            mGoodsListAdapter.setNewData(goodsList);
            mCatList.clear();
        } else {
            int start = mGoodsListAdapter.getData().size();
            mGoodsListAdapter.addData(goodsList);
            mGoodsListAdapter.notifyItemRangeInserted(start, listObj.size());
        }
        mCatList.addAll(listObj);
        smartRefreshLayout.finishLoadMore();
        if (canLoadMore) {
            mPageNum++;
        } else {
            smartRefreshLayout.setEnableLoadMore(false);
            ll_cart_no_more.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        Log.e("onPermissions", "onPermissionsGranted requestCode=" + requestCode);
        AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        if (placementLocationTipsPopup != null && placementLocationTipsPopup.isShowing()) {
            placementLocationTipsPopup.dismiss();
        }
        Log.e("onPermissions", "onPermissionsDenied requestCode=" + requestCode);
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
                        AppUtil.makeSafePhoneCall(getContext(), Constant.service.HOT_LINE);
                    }
                }, snackbarOnDeniedPermissionListener))
                .check();

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
        Log.e("onPermissions", "onRequestPermissionsResult requestCode=" + requestCode);
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNetWorkConnect(NetworkEvent event) {
        Log.e("network---", event.isOld()+"onNetWorkConnect: 网络发生变化了"+event.isNow() );
        if (!event.isOld() && event.isNow()){//old  为false ，now 为true  代表无网到有网 这时候更新接口
//            isPositionerSuccess = true;
//            sequenceId = "";
//            smartRefreshLayout.setEnableLoadMore(true);
//            mPageNum = 1;
//            getUserCenterAdInfo();
//            getMoneySaveCardInfo(false);
//            refreshCarInfo();
            onSupportVisible();
        }
    }
}