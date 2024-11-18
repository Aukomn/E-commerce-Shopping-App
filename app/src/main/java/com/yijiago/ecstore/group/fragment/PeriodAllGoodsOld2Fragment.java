package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.material.appbar.AppBarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.group.adapter.GoodSearchNewAdapter;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.widget.GroupListBannerLayoutView;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.PlatformCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.LimitNumBean;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.bean.SelectionInfo;
import com.yijiago.ecstore.platform.goods.bean.ShareMoneyBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.PeriodCatePopup;
import com.yijiago.ecstore.popup.PeriodCouponPop;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.ShareNavNewPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.tabBar.ScrollerTabLayout;
import com.yijiago.ecstore.widget.timber.TimerWidget;
import com.youth.banner.Banner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.BindViews;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 团期全部商品
 * <p>
 * 页面接口：
 * 1、联盛团搜索页头部信息 hermes-web/api/communityGroupon/getById
 * 2、获取分享信息 api/share/shareInfo
 * 3、获取搜索结果 search/rest/searchList
 * 4、购物车_列表查询 api/cart/list
 * 5、商品详情价格 api/realTime/getPriceStockList
 * 6、获取分享赚钱 /hermes-web/api/communityGroupon/getProductCommission
 * 7、购物车_购物车数量 api/cart/count
 * 8、联盛团团期分享图片 /api/sharePosters/getGroupServiceShare
 * <p>
 * 页面布局结构：
 * 1、RecyclerView
 */
public class PeriodAllGoodsOld2Fragment extends BaseFragment {

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.ly_pull_refresh_2)
    SmartRefreshLayout refreshLayout2;

    @BindView(R.id.coordinatorLayout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.appbarLayout)
    AppBarLayout appbarLayout;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.iv_search)
    ImageView iv_search;

    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    /**
     * 头部数据
     */
    @BindView(R.id.tv_title)
    TagTextView tvTitle;
    @BindView(R.id.ly_active_timer)
    TimerWidget lyActiveTimer;
    @BindView(R.id.ll_active_timer)
    LinearLayout llActiveTimer;
    @BindView(R.id.tv_start_time)
    TextView tvStartTime;
    @BindView(R.id.ll_start_group_time)
    LinearLayout llStartGroupTime;
    @BindView(R.id.tv_delivery_pick_time)
    TextView tvDeliveryPickTime;
    @BindView(R.id.ly_cate_bg)
    LinearLayout ly_cate_bg;

    /**
     * 帅选
     */
    @BindView(R.id.ly_tab_bar)
    ScrollerTabLayout lyTabBar;

    @BindViews({R.id.iv_filter_up, R.id.iv_filter_down})
    List<ImageView> ivFilterArrow;

    @BindViews({R.id.tv_merge, R.id.tv_sales_volume, R.id.tv_price})
    List<TextView> sortViewList;

    @BindView(R.id.ly_banner)
    Banner lyBanner;
    @BindView(R.id.cbl_banner)
    GroupListBannerLayoutView cblBanner;

    @BindView(R.id.ll_merge)
    LinearLayout ll_merge;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.iv_goback)
    ImageView ivBack;
    @BindView(R.id.iv_share)
    ImageView iv_share;
    @BindView(R.id.tv_period_title)
    TextView tv_period_title;
    @BindView(R.id.rv_coupons)
    RecyclerView rv_coupons;
    @BindView(R.id.ll_coupon)
    LinearLayout ll_coupon;
    @BindView(R.id.ll_cate)
    LinearLayout ll_cate;

    private GoodSearchNewAdapter mGoodsAdapter;

    private int page = 1;
    /**
     * 排序方式
     * "10","综合",
     * "12", "最新发布",
     * "13","价格从低到高",
     * "14", "价格从高到低",
     * "15", "销量从高到低",
     * "16", "评分从高到低",
     * "17","评论数量从高到低",
     * "23","积分价格从低到高",
     * "24", "积分价格从高到低"
     */
    private String sortType = "";
    private static final String EXTRA_PROMOTION_ID = "promotionIds";
    private static final String EXTRA_STATUS = "status";
    /**
     * 每页总数
     */
    private static final int PAGE_SIZE = 10;

    private String mPromotionIds;
    private boolean sortPrice = false;

    /**
     * 筛选tab id
     */
    private String navCategoryIds;

    //状态 1.正在开团 0：预计开团
    private int mStatus;

    /**
     * 总数据量
     */
    private int mTotalCount = 0;

    /**
     * 分享弹框
     */
    private ShareNavPopup mShareNavPopup;

    /**
     * 新分享弹框
     */
    private ShareNavNewPopup mShareNavNewPopup;

    private String mShareCode;
    //预设海报
    private String activityPoster;

    PeriodCatePopup periodCatePopup;

    boolean gotoCart;

    List<GoodsSearchBean.Children> childrenList = new ArrayList<>();

    public static PeriodAllGoodsOld2Fragment newInstance(String promotionIds, int status) {
        PeriodAllGoodsOld2Fragment fragment = new PeriodAllGoodsOld2Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PROMOTION_ID, promotionIds);
        bundle.putInt(EXTRA_STATUS, status);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.period_all_goods_old2;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (lyBanner != null) {
            lyBanner.start();
        }
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
        /*ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();*/
        if(gotoCart) {
            getGoodsListInfo(false, false);
            getCartCount();
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();

        if (lyBanner != null) {
            lyBanner.stop();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mPromotionIds = getArguments().getString(EXTRA_PROMOTION_ID);
            mStatus = getArguments().getInt(EXTRA_STATUS);
        }
        getSearchHeaderInfo();
        initView();
        initRecyclerView();
        getGoodsListInfo(true, false);
        getCartCount();
        getCoupon();

        appbarLayout.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            if (Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange() - 2) {//折叠
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.WHITE);
                /*ImmersionBar.with(this)
                        .titleBarMarginTop(R.id.ly_title_bar)
                        .autoDarkModeEnable(true)
                        .statusBarColor(R.color.color_white)
                        .init();*/
                setTint(ivBack, R.mipmap.back_icon, R.color.color_black);
                setTint(iv_share, R.mipmap.share_home_details_new, R.color.color_black);
                setTint(iv_search, R.mipmap.ic_qn_search_new, R.color.color_black);
                tv_period_title.setTextColor(Color.parseColor("#000000"));
                ly_cate_bg.setBackgroundColor(Color.parseColor("#ffffff"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    getActivity().getWindow().getDecorView().setSystemUiVisibility(
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
            } else {
                /*ImmersionBar.with(this)
                        .titleBarMarginTop(R.id.ly_title_bar)
                        .autoDarkModeEnable(true)
                        .statusBarColor(R.color.color_transparent)
                        .init();*/
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.TRANSPARENT);
                setTint(ivBack, R.mipmap.back_icon, R.color.white);
                setTint(iv_share, R.mipmap.share_home_details_new, R.color.white);
                setTint(iv_search, R.mipmap.ic_qn_search_new, R.color.white);
                tv_period_title.setTextColor(Color.parseColor("#ffffff"));
                ly_cate_bg.setBackgroundColor(Color.parseColor("#F1F1F1"));
            }
        });
        changeSortUI(0);
    }

    /**
     * 设置顶部吸顶状态图标颜色值
     *
     * @param view
     * @param resId
     * @param color
     */
    public void setTint(ImageView view, int resId, int color) {
        //获得相关的Drawable
        Drawable drawable = ContextCompat.getDrawable(getContext(), resId);
        view.setImageDrawable(drawable);

        //获得ConstantState状态
        Drawable.ConstantState state = drawable.getConstantState();
        Drawable test_drawable = DrawableCompat.wrap((state == null ? drawable : state.newDrawable()).mutate());

        test_drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());

        //DrawableCompat向下兼容设置tint
        DrawableCompat.setTint(test_drawable, ContextCompat.getColor(getContext(), color));

        view.setImageDrawable(test_drawable);

    }

    /**
     * 初始化view
     */
    private void initView() {
        if (mStatus == 1) {
            //1.正在开团
            llActiveTimer.setVisibility(View.VISIBLE);
            llStartGroupTime.setVisibility(View.GONE);
        } else {
            //0：预计开团
            llActiveTimer.setVisibility(View.GONE);
            llStartGroupTime.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        //刷新的refreshLayout
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                getGoodsListInfo(false, false);
            }
        });

        //加载更多的refreshLayout
        /*refreshLayout2.setEnableRefresh(false);
        refreshLayout2.setEnableLoadMore(true);
        refreshLayout2.setRefreshFooter(new DefaultRefreshFooter(getContext()));*/
        /*refreshLayout2.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                getGoodsListInfo(false, true);
            }
        });*/

        mContainerRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mGoodsAdapter = new GoodSearchNewAdapter(getContext(), null, this);
        mGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());//上来加载时，加载的布局
        mGoodsAdapter.setEnableLoadMore(false);//默认设置不能加载更多
        mGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo(false, true);
        });
        if (mContainerRV.getItemDecorationCount() == 0) {
            mContainerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_15)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        mContainerRV.setAdapter(mGoodsAdapter);
        mContainerRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                RecyclerView.LayoutManager manager = recyclerView.getLayoutManager();//获取LayoutManager
                if (manager != null && manager instanceof LinearLayoutManager) {
                    //第一个可见的位置
                    int firstPosition = ((LinearLayoutManager) manager).findFirstVisibleItemPosition();
                    //如果 dx>0 则表示 右滑 ,dx<0 表示 左滑,dy <0 表示 上滑, dy>0 表示下滑
                    if (null == ivReturnTop) return;
                    if (dy < 0) {
                        //上滑监听
                        ivReturnTop.setVisibility(firstPosition < 3 ? View.INVISIBLE : View.VISIBLE);
                    } else {
                        //下滑监听
                        ivReturnTop.setVisibility(firstPosition >= 3 ? View.VISIBLE : View.INVISIBLE);
                    }
                }
            }
        });

        //点击监听回调
        mGoodsAdapter.setClickCallBackListener(new GoodSearchNewAdapter.ClickCallBackListener() {
            @Override
            public void onItemClick(GoodsSearchBean.ProductList bean) {
                if (bean != null) {
                    PeriodAllGoodsOld2Fragment.this.start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
                }
            }

            @Override
            public void onAddCartSuccess(GoodsSearchBean.ProductList bean) {
                if (bean != null) {
                    getCartCount();
                    getShopCarInfo(null, bean);
                }
            }
        });
    }

    /**
     * 点击事件
     */
    @OnClick({R.id.iv_goback, R.id.iv_return_top, R.id.iv_cart, R.id.iv_share,R.id.iv_share_period,
            R.id.ll_merge, R.id.ll_sales_volume, R.id.ll_price, R.id.ll_cate, R.id.ll_coupon, R.id.iv_search})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;

            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop();
                break;

            case R.id.iv_cart:
                // 购物车
                start(CartFragment.newInstance(true));
                gotoCart = true;
                break;

            case R.id.iv_share:
            case R.id.iv_share_period:
                //分享
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    //getGroupListShareImg(mCurHeaderInfoBean);
                    /*if(!StringUtil.isEmpty(activityPoster)){
                        getActivityPoster(mCurHeaderInfoBean);
                    }else {
                        getGroupListShareImgNew(mCurHeaderInfoBean);
                    }*/
                    if (mShareNavNewPopup == null) {
                        mShareNavNewPopup = new ShareNavNewPopup(getContext());
                    }
                    mShareNavNewPopup.setFragment(this);
                    mShareNavNewPopup.setGroupGoodsListBean(mCurHeaderInfoBean);
                    mShareNavNewPopup.setShareType(ShareNavNewPopup.TYPE_TUAN_ACTIVE);
                    if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {
                        List<GoodsSearchBean.ProductList> viewProducts = new ArrayList<>();
                        if (mGoodsAdapter.getData().size() > 3) {
                            viewProducts = mGoodsAdapter.getData().subList(0, 3);
                        } else {
                            viewProducts = mGoodsAdapter.getData();
                        }
                        mShareNavNewPopup.setProductList(viewProducts);
                    }
                    mShareNavNewPopup.showPopupWindow();

                    mShareNavNewPopup.setGoodsOnClickListener(new ShareNavNewPopup.GoodsOnClickListener() {
                        @Override
                        public void onClick() {
                            mShareNavNewPopup.dismiss();
                            long promotionIds = mCurHeaderInfoBean.getHermesId();
                            String getPromotionIds=String.valueOf(promotionIds);
                            PeriodAllGoodsOld2Fragment.this.start(GroupShareCustomFragment.newInstance(getPromotionIds,mStatus));

                        }
                    });

                });
                break;

            case R.id.ll_merge:
                //综合
                sortType = SysGlobal.SortType.SORT_10;
                changeSortUI(0);
                getGoodsListInfo(true, false);
                break;

            case R.id.ll_sales_volume:
                //销量
                sortType = SysGlobal.SortType.SORT_15;
                changeSortUI(1);
                getGoodsListInfo(true, false);
                break;

            case R.id.ll_price:
                //价格
                if (sortPrice) {
                    sortType = SysGlobal.SortType.SORT_14;
                    sortPrice = false;
                    changeFilterArrow(1);
                } else {
                    sortType = SysGlobal.SortType.SORT_13;
                    sortPrice = true;
                    changeFilterArrow(0);
                }
                changeSortUI(2);
                getGoodsListInfo(true, false);
                break;

            case R.id.ll_cate:
                //分类
                if (periodCatePopup == null) {
                    periodCatePopup = new PeriodCatePopup(getContext(), this, childrenList);
                }
                periodCatePopup.mCallBack = new PeriodCatePopup.CallBack() {
                    @Override
                    public void callBack(GoodsSearchBean.Children children) {
                        sortType = "";

                        //获取tab对应的id 已经去掉全部分类
                        if (children != null && children.getId() != 0) {
                            navCategoryIds = children.getId() + "";
                        } else {
                            navCategoryIds = "";
                        }
                        getGoodsListInfo(true, false);
                        rollBackTop();
                    }
                };
                if(!childrenList.isEmpty()){
                    periodCatePopup.showPopupWindow(ll_merge);
                }
                break;
            case R.id.ll_coupon:
                showCouponList(couponsBeans);
                break;
            case R.id.iv_search:
                SupportFragment platformSearchFragment = PlatformSearchFragment.newInstance("periodAllGoodsFragment");
                start(platformSearchFragment);
                if(platformSearchFragment instanceof PlatformSearchFragment){
                    ((PlatformSearchFragment)platformSearchFragment).setPromotionIds(mPromotionIds);
                }
                break;
        }
    }


    /**
     * 初始化筛选的view
     */
    private String[] arrayTitle;
    /**
     * 是否绑定过类目
     */
    private boolean isBindCategory = false;

    public void bindCategoryData(List<GoodsSearchBean.NavCategoryTreeResult> attributeResult) {
        if (attributeResult == null || isBindCategory) {
            return;
        }

        isBindCategory = true;
        childrenList.clear();
        if (!attributeResult.isEmpty()) {
            for (GoodsSearchBean.NavCategoryTreeResult navCategoryTreeResult : attributeResult) {
                List<GoodsSearchBean.Children> childrenListTemp = navCategoryTreeResult.getChildren();
                if (childrenListTemp != null && childrenListTemp.size() > 0) {
                    childrenList.addAll(childrenListTemp);
                }
            }
        }
        if(childrenList.isEmpty()){
            ll_cate.setAlpha(0.3f);
        }else {
            GoodsSearchBean.Children children = new GoodsSearchBean.Children();
            children.setName("全部");
            children.setId(0L);
            childrenList.add(0,children);
        }


        /*arrayTitle = new String[tabTitle.size()];
        if (tabTitle.size() > 0) {
            for (int i = 0; i < tabTitle.size(); i++) {
                arrayTitle[i] = tabTitle.get(i);
            }
        }
        //类目bar
        if (arrayTitle.length > 0) {
            lyTabBar.setVisibility(View.VISIBLE);
            lyTabBar.setTitles(arrayTitle);
            lyTabBar.setCurrentTab(0);
        } else {
            lyTabBar.setVisibility(View.GONE);
        }
        lyTabBar.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                //刷新tab选中状态
                lyTabBar.notifyDataSetChanged();

                //重置当前tab下筛选的选中为综合
                changeSortUI(-1);
                sortType = "";

                //获取tab对应的id 已经去掉全部分类
                if (position > 0 && position < tabId.size()) {
                    navCategoryIds = tabId.get(position) + "";
                } else {
                    navCategoryIds = "";
                }
                getGoodsListInfo(true, false);
            }

            @Override
            public void onTabReselect(int position) {
            }
        });*/
    }

    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSearchHeaderInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getGroupSearchHeaderInfo(mPromotionIds)//   2203140000000800
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupGoodsListBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupGoodsListBean groupGoodsListBean) {
                        if (groupGoodsListBean != null) {
                            activityPoster = groupGoodsListBean.getActivityPoster();
                            getShareInfo(groupGoodsListBean.getHermesId() + "");
                            //返回banner数据
                            if (groupGoodsListBean.getProductSubInfoVOS() != null) {
                                lyBanner.setVisibility(View.VISIBLE);
                                cblBanner.setVisibility(View.VISIBLE);
                                //cblBanner.setMultiItem(lyBanner, groupGoodsListBean.getProductSubInfoVOS(), PeriodAllGoodsOld2Fragment.this);
                            } else {
                                lyBanner.setVisibility(View.GONE);
                                cblBanner.setVisibility(View.GONE);

                            }
                            bindSearchHeaderData(groupGoodsListBean);
                        }
                    }

                });
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo(String hermesId) {
        if (TextUtils.isEmpty(hermesId)) {
            return;
        }
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", hermesId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        mShareCode = shareInfoBean != null ? shareInfoBean.getShareCode() : "";
                    }
                });
    }

    @SuppressLint("CheckResult")
    private void getGoodsListInfo(boolean loading, boolean isLoadMore) {
        if (loading) {
            showLoading();
        }
        if (isLoadMore) {
            page++;
        } else {
            page = 1;
        }
        ShareInfo instance = ShareInfo.getInstance();
        Map<String, Object> map = new HashMap<>();
        if (!TextUtils.isEmpty(sortType)) {
            map.put("sortType", sortType);
        }
        map.put("pageNo", page);
        map.put("pageSize", PAGE_SIZE);
        map.put("platformId", 3);
        map.put("areaCode", instance.getAreaCode());
        map.put("promotionIds", mPromotionIds);
        map.put("isAllChannel", "1");
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        RetrofitClient.getInstance().getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    if (searchResult == null || searchResult.getProductList().isEmpty()) {
                        hideLoading();
                        lyTabBar.setVisibility(View.GONE);
                        if (page == 1) {
                            mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                        } else {
                            checkFinishComplete();
                        }
                        return;
                    }
                    bindCategoryData(searchResult.getNavCategoryTreeResult());
                    //总数据量
                    mTotalCount = searchResult.getTotalCount();
                    getShopCarInfo(searchResult.getProductList(), null);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                    checkFinishComplete();
                });
    }

    /**
     * 接口请求 - 购物车列表
     */
    @SuppressLint("CheckResult")
    protected void getShopCarInfo(List<GoodsSearchBean.ProductList> itemList, GoodsSearchBean.ProductList productBean) {
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("receiverId", "");
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            options.put("sessionId", sessionId);
        }
        RetrofitClient.getInstance().getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<CartListBean.ProductList> cartProductList = new ArrayList<>();
                    if (result != null) {
                        if (result.getMerchantList() != null && !result.getMerchantList().isEmpty()) {
                            for (CartListBean.MerchantList bean : result.getMerchantList()) {
                                //if (bean.getChannelType() == 5) {//5联盛团
                                for (CartListBean.ProductGroups productGroups : bean.getProductGroups()) {
                                    cartProductList.addAll(productGroups.getProductList());
                                }
                                    //cartProductList.addAll(bean.getProductGroups().get(0).getProductList());
                                //}
                            }
                        }
                    }

                    //修改商品的数量
                    if (productBean != null) {
                        /*int limitNum = 0, num = 0;
                        String itemId = "";
                        for (CartListBean.ProductList productList : cartProductList) {
                            Log.v("dssssss","=="+productList.getMpId());
                            Log.v("dssssss","=="+productBean.getMpId());
                            Log.v("dssssss","=="+productList.getSeriesParentId());
                            Log.v("dssssss","=="+productBean.getSeriesParentId());
                            if (productList.getSeriesParentId() == productBean.getSeriesParentId()) {
                                limitNum = productList.getLimitNum();
                                Log.v("dssssss","=="+num);
                                for (CartListBean.ProductList cartProduct : cartProductList) {
                                        if (productBean.getSeriesParentId() == cartProduct.getSeriesParentId()) {
                                            num += cartProduct.getNum();
                                        }
                                }
                                Log.v("dssssss","22=="+num);
                                //num = productList.getNum();
                                itemId = productList.getItemId();
                                break;
                            }
                        }
                        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
                        for (GoodsSearchBean.ProductList productList : data) {
                            if (productList.getMpId() == productBean.getSeriesParentId()) {
                                if (limitNum > 0) {
                                    productList.setLimitNum(limitNum);
                                }
                                if (num > 0) {
                                    productList.setNum(num);
                                }
                                productList.setItemId(itemId);
                                break;
                            }
                        }
                        mGoodsAdapter.notifyDataSetChanged();*/

                        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
                        for (GoodsSearchBean.ProductList item : data) {
                            item.setNum(0);
                        }
                        for (CartListBean.ProductList cartProduct : cartProductList) {
                            for (GoodsSearchBean.ProductList product : data) {
                                if (product.getMpId() == cartProduct.getSeriesParentId()) {
                                    product.setLimitNum(cartProduct.getLimitNum());
                                    product.setNum(product.getNum() + cartProduct.getNum());
                                    product.setItemId(cartProduct.getItemId());
                                    product.setMarketPrice(cartProduct.getOriginalPrice());
                                }
                            }
                        }
                        mGoodsAdapter.notifyDataSetChanged();
                    } else {
                        //首次进入 修改该商品在购物车中的数量
                        if (itemList != null && cartProductList.size() > 0) {
                            for (GoodsSearchBean.ProductList item : itemList) {
                                item.setNum(0);
                            }
                            for (CartListBean.ProductList cartProduct : cartProductList) {
                                for (GoodsSearchBean.ProductList product : itemList) {
                                    //用GoodSearchAdapter列表里的mpid对比购物车里的SeriesParentId
                                    //单规格时MpId=SeriesParentId，多规格时，SeriesParentId相同的加起来
                                    if (product.getMpId() == cartProduct.getSeriesParentId()) {
                                        product.setLimitNum(cartProduct.getLimitNum());
                                        product.setNum(product.getNum() + cartProduct.getNum());
                                        product.setItemId(cartProduct.getItemId());
                                        product.setMarketPrice(cartProduct.getOriginalPrice());
                                    }
                                }
                            }
                        }
                    }

                    if (itemList != null && productBean == null) {
                        getPriceList(itemList);
                    }
                }, throwable -> {
                    hideLoading();
                    if (itemList != null && productBean == null) {
                        getPriceList(itemList);
                    }
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    /**
     * 通过id获取价格相关
     */
    @SuppressLint("CheckResult")
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList2(itemIdsString, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList product : itemList) {
                        long mpId = product.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                product.setMarketPrice(price.getMarketPrice());
                                product.setOriginalPrice(price.getOriginalPrice());
                                product.setPrice(price.getAvailablePrice());
                                product.setStockNum(price.getStockNum());
                                if (price.getPromotionIcon() != null) {
                                    for (PromotionIcon icon : price.getPromotionIcon()) {
                                        if (icon.getPromotionType() == 2900) {
                                            product.setLianSheng(true);
                                        }
                                    }
                                    product.setPromotionIcon(price.getPromotionIcon());
                                }
                                if (price.getTypeOfOperation() != null) {
                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
                                }
                            }
                        }
                    }
                    getShareMoney(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    /**
     * 分享赚钱
     * <p>
     * {"hermesId":"2106300000008821","codes":["2106170000029296","2106170000029271"],"companyId":2100001}
     */
    @SuppressLint("CheckResult")
    private void getShareMoney(List<GoodsSearchBean.ProductList> itemList) {
        Map<String, Object> options = new HashMap<>();
        List<String> codeList = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            codeList.add(product.getCode());
        }
        options.put("hermesId", mPromotionIds);
        options.put("codes", codeList);
        RetrofitClient.getInstance().getNewApiService()
                .getShareMoney(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    for (GoodsSearchBean.ProductList product : itemList) {
                        String code = product.getCode();
                        for (ShareMoneyBean price : result) {
                            if (!TextUtils.isEmpty(code) && code.equals(price.getCode())) {
                                product.setAmount(price.getAmount());
                            }
                        }
                    }
                    //bindData(itemList);
                    getLimitNum(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    private void getLimitNum(List<GoodsSearchBean.ProductList> itemList) {
        Map<String, Object> options = new HashMap<>();
        List<SelectionInfo> selections = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            selections.add(new SelectionInfo(product.getCode()));
        }
        options.put("hermesId", mPromotionIds);
        options.put("selections", selections);
        RetrofitClient.getInstance().getNewApiService()
                .getLimitNum(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result != null && result.getData() != null && !result.getData().isEmpty()){
                        for (GoodsSearchBean.ProductList product : itemList) {
                            String code = product.getCode();
                            for (LimitNumBean.Data data : result.getData()) {
                                if (!TextUtils.isEmpty(code) && code.equals(data.getLimitCode())) {
                                    product.setGroupLimitNum(data.getLimitCount());
                                }
                            }
                        }
                    }
                    //bindData(itemList);
                    getProductStatus(itemList);
                }, throwable -> {
                    hideLoading();
                    //bindData(itemList);
                    getProductStatus(itemList);
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    private void getProductStatus(List<GoodsSearchBean.ProductList> itemList) {
        Map<String, Object> options = new HashMap<>();
        List<SelectionInfo> selections = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            selections.add(new SelectionInfo(product.getCode()));
        }
        options.put("hermesId", mPromotionIds);
        options.put("selections", selections);
        RetrofitClient.getInstance().getNewApiService()
                .getProductTime(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result != null && result.getData() != null && !result.getData().isEmpty()){
                        for (GoodsSearchBean.ProductList product : itemList) {
                            String code = product.getCode();
                            for (ProductStatusBean.Data data : result.getData()) {
                                if (!TextUtils.isEmpty(code) && code.equals(data.getSelectionCode())) {
                                    product.setProductStatus(data.getProductStatus());
                                    product.setTimeStr(data.getTimeStr());
                                    product.setMinPurchaserTurn(data.getMinPurchaserTurn());
                                    product.setMultiple(data.getMultiple());
                                    product.setMinPurchaseQty(data.getMinPurchaseQty());
                                }
                            }
                        }
                    }
                    bindData(itemList);
                }, throwable -> {
                    hideLoading();
                    bindData(itemList);
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    /**
     * 绑定头部信息
     */
    private GroupGoodsListBean mCurHeaderInfoBean;

    private void bindSearchHeaderData(GroupGoodsListBean listBean) {
        if (listBean == null) {
            return;
        }
        mCurHeaderInfoBean = listBean;
        if (tvTitle != null) {
            tvTitle.setText(listBean.getTitle());
//            tvTitle.setContentAndTag(listBean.getTitle(), listBean.getGroupTypeStr(), LabelHelper.getRes(listBean.getGroupTypeStr()));
        }
        if (tv_period_title != null) {
            tv_period_title.setText(StringUtil.isEmpty(listBean.getPresetTitle()) ? listBean.getGroupTypeStr() : listBean.getPresetTitle());
        }


        if (mStatus == 1) {
            // 1.正在开团 2788079000
            final long countdownTime = listBean.getEndTime() - System.currentTimeMillis();
            lyActiveTimer.start(countdownTime);
            lyActiveTimer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                    .setShowDay(countdownTime > 24 * 60 * 60 * 1000)
                    .setShowHour(true)
                    .setShowSecond(true)
                    .setShowMinute(true)
                    .build());
            lyActiveTimer.setOnCountdownEndListener(cv -> {
                Timber.i("活动结束了");
            });
        } else {
            // 0：预计开团
            tvStartTime.setText(String.format("%s%s", DateUtil.getTime(listBean.getStartTime(), 2, true), "开团"));
        }


        if (listBean.status == 5) {
            new PromptNewPopup(getContext()).setImg()
                    .setContent("此团期已结束")
                    .setRightText("确认")
                    .withRightClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pop();
                        }
                    })
                    .showPopupWindow();
        } else if (listBean.status == 6) {
            new PromptNewPopup(getContext()).setImg()
                    .setContent("此团期已关闭")
                    .setRightText("确认")
                    .withRightClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pop();
                        }
                    })
                    .showPopupWindow();
        }

        //0：自提团  1：快递团 2：服务团
        if (listBean.getGroupType() == 0) {
            String time = String.format("提货时间：%s-%s", DateUtil.getTime(listBean.getStartDeliveryOrPickUpTime(), 19),
                    DateUtil.getTime(listBean.getEndDeliveryOrPickUpTime(), 19));
            tvDeliveryPickTime.setText(time);
            tvDeliveryPickTime.setVisibility(View.VISIBLE);
        } else if (listBean.getGroupType() == 1) {
            String time = String.format("发货时间：%s-%s", DateUtil.getTime(listBean.getStartDeliveryOrPickUpTime(), 10),
                    DateUtil.getTime(listBean.getEndDeliveryOrPickUpTime(), 10));
            tvDeliveryPickTime.setText(time);
            tvDeliveryPickTime.setVisibility(View.VISIBLE);
        } else {
            tvDeliveryPickTime.setVisibility(View.GONE);
        }
    }

    private void bindData(List<GoodsSearchBean.ProductList> itemList) {
        if(refreshLayout != null){
            refreshLayout.finishRefresh();//完成刷新
        }
        //refreshLayout2.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            if (page == 1) {
                mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            } else {
                //refreshLayout2.setEnableLoadMore(false);
            }
        } else {
            if (page == 1) {
                mGoodsAdapter.setNewData(itemList);
            } else {
                mGoodsAdapter.loadMoreComplete();
                mGoodsAdapter.addData(itemList);
            }
            if (page * PAGE_SIZE >= mTotalCount) {
                //refreshLayout2.setEnableLoadMore(true);
                mGoodsAdapter.loadMoreEnd();
            } else {
                //refreshLayout2.setEnableLoadMore(false);
                mGoodsAdapter.setEnableLoadMore(true);
            }
        }
    }

    /**
     * 检查加载完成
     */
    private void checkFinishComplete() {
        if (refreshLayout != null) {
            refreshLayout.finishRefresh();
        }

        if (refreshLayout2 != null) {
            //refreshLayout2.finishLoadMore();
        }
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
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() > 0) {
                        tvCartCount.setVisibility(View.VISIBLE);
                        if (result.getData() > 99) {
                            tvCartCount.setText("99+");
                        } else {
                            tvCartCount.setText(result.getData() + "");
                        }
                    } else {
                        tvCartCount.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    /**
     * 改变筛选的UI
     */
    private void changeSortUI(int position) {
        try {
            for (int i = 0; i < sortViewList.size(); i++) {
                if (position == i) {
                    sortViewList.get(i).setTextColor(Color.parseColor("#333333"));
                    sortViewList.get(i).getPaint().setFakeBoldText(true);
                } else {
                    sortViewList.get(i).setTextColor(Color.parseColor("#666666"));
                    sortViewList.get(i).getPaint().setFakeBoldText(false);
                }
                sortViewList.get(i).postInvalidate();
            }
            if (position < 2) {
                changeFilterArrow(-1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 切换箭头的颜色
     */
    private void changeFilterArrow(int position) {
        for (int i = 0; i < ivFilterArrow.size(); i++) {
            if (i == position) {
                ivFilterArrow.get(i).setColorFilter(Color.parseColor("#333333"));
            } else {
                ivFilterArrow.get(i).setColorFilter(Color.parseColor("#b1b1b1"));
            }
        }
    }

    /**
     * 返回顶部
     */
    public void rollBackTop() {
        if (mContainerRV != null) {
            mContainerRV.smoothScrollToPosition(0);
        }

        /*CoordinatorLayout.Behavior behavior = ((CoordinatorLayout.LayoutParams) appbarLayout.getLayoutParams()).getBehavior();
        if (behavior instanceof AppBarLayout.Behavior) {
            AppBarLayout.Behavior appBarLayoutBehavior = (AppBarLayout.Behavior) behavior;
            int topAndBottomOffset = appBarLayoutBehavior.getTopAndBottomOffset();
            if (topAndBottomOffset != 0) {
                appBarLayoutBehavior.setTopAndBottomOffset(0);
            }
        }*/
    }

    /**
     * 联盛团团期分享图片
     * {
     * "name": "明天",
     * "scene": "",
     * "page": "pages/index/index",
     * "activityText": "逗彤的联盛自提团-类目测试",
     * "commodityImageUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1628920864331_68.22714204370388_25af3b94-88aa-4528-9eac-318af2c80528.jpg",
     * "goodsUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1628920864331_68.22714204370388_25af3b94-88aa-4528-9eac-318af2c80528.jpg",
     * "oldPrice": 0.01,
     * "price": 0.01,
     * "commodityDesc": "活动时间：08月14日-8月31日",
     * "companyId": 2100001
     * }
     */
    /*@SuppressLint("CheckResult")
    private void getGroupListShareImg(GroupGoodsListBean headerInfoBean) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String tuanZhangName = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_NAME);
        if (!StringUtil.isEmpty(tuanZhangName)) {
            options.put("name", tuanZhangName);
        } else if (userinfo != null) {
            options.put("name", userinfo.getMobile());
        }
        options.put("page", Constant.web.URL_GROUP_ACTIVE_PAGE);
        if (headerInfoBean != null) {
            options.put("title", headerInfoBean.getTitle());
            options.put("activityText", headerInfoBean.getTitle());
            options.put("path", String.format(Constant.web.URL_GROUP_ACTIVE, headerInfoBean.getHermesId(), mShareCode));
            options.put("commodityDesc", "活动时间:" + DateUtil.getTime(headerInfoBean.getStartTime(), 17) + "-" + DateUtil.getTime(headerInfoBean.getEndTime(), 17));
        }
        if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {
            GoodsSearchBean.ProductList productList = mGoodsAdapter.getData().get(0);
            if (productList != null) {
                options.put("imageUrl", productList.getPicUrl());
                options.put("commodityImageUrl", productList.getPicUrl());
                options.put("goodsUrl", productList.getPicUrl());
                options.put("oldPrice", productList.getOriginalPrice());
                options.put("price", productList.getPrice());
            }
        }
        if (headerInfoBean != null && headerInfoBean.getHermesId() > 0) {
            options.put("scene", GroupHomeFragment.getShareCode() + "," + headerInfoBean.getHermesId());
        } else {
            options.put("scene", GroupHomeFragment.getShareCode());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupServiceShareImg(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (share != null && !"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    showShareNavPopup(headerInfoBean, decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }*/

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNew(GroupGoodsListBean item) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("name", userinfo.getNickname());
        options.put("groupType", 1);//团类型 0自提团 1快递团
        options.put("mobile", mMobile);
        if (item != null) {
            options.put("title", item.getTitle());
            options.put("activityName", item.getTitle());
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE+"?hermesId=%s", item.getHermesId()));
            options.put("path", String.format(Constant.web.URL_GROUP_INDEX_PAGE, item.getHermesId(), GroupHomeFragment.getShareCode()));
            options.put("activityTimeStart", item.getStartTime());
            options.put("activityTimeEnd", item.getEndTime());
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {
                List<GoodsSearchBean.ProductList> viewProducts = new ArrayList<>();
                if(mGoodsAdapter.getData().size() > 3){
                    viewProducts = mGoodsAdapter.getData().subList(0,3);
                }else {
                    viewProducts = mGoodsAdapter.getData();
                }
                for (GoodsSearchBean.ProductList viewProductsEntity : viewProducts){
                    ShareRequestItem shareRequestItem = new ShareRequestItem();
                    shareRequestItem.setTitle(viewProductsEntity.getName());
                    shareRequestItem.setImageUrl(viewProductsEntity.getPicUrl());
                    shareRequestItem.setPrice(PriceUtils.zHuan2(viewProductsEntity.getPrice()));
                    shareRequestItem.setOldPrice(PriceUtils.zHuan2(viewProductsEntity.getOriginalPrice()));
                    shareRequestItem.setTop(0);
                    items.add(shareRequestItem);
                }
            }
            options.put("items", items);
        }
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", GroupHomeFragment.getShareCode() + "," + item.getHermesId());
        } else {
            options.put("scene", GroupHomeFragment.getShareCode());
        }
        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        options.put("userHead", avatar);
        RetrofitClient.getInstance().getNewApiService()
                .getGroupPosterShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    getGroupListShareImgNewCard(item,decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getActivityPoster(GroupGoodsListBean item) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("posterUrl", activityPoster);
        options.put("path", String.format(Constant.web.URL_GROUP_INDEX_PAGE, item.getHermesId(), GroupHomeFragment.getShareCode()));
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", GroupHomeFragment.getShareCode() + "," + item.getHermesId());
        } else {
            options.put("scene", GroupHomeFragment.getShareCode());
        }
        options.put("circle", 1);
        RetrofitClient.getInstance().getNewApiService()
                .putQrCodeIntoPoster(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    getGroupListShareImgNewCard(item,decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNewCard(GroupGoodsListBean item, Bitmap sharePosterBitmap) {
        Map<String, Object> options = new HashMap<>();
        if (item != null) {
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {
                List<GoodsSearchBean.ProductList> viewProducts = new ArrayList<>();
                if(mGoodsAdapter.getData().size() > 3){
                    viewProducts = mGoodsAdapter.getData().subList(0,3);
                }else {
                    viewProducts = mGoodsAdapter.getData();
                }
                for (GoodsSearchBean.ProductList viewProductsEntity : viewProducts){
                    ShareRequestItem shareRequestItem = new ShareRequestItem();
                    shareRequestItem.setImageUrl(viewProductsEntity.getPicUrl());
                    shareRequestItem.setPrice(PriceUtils.zHuan2(viewProductsEntity.getPrice()));
                    shareRequestItem.setTop(0);
                    items.add(shareRequestItem);
                }
            }
            options.put("items", items);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupCardShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData();
                    showShareNavPopup(item, sharePosterBitmap, s);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 显示分享弹框
     */
    private void showShareNavPopup(GroupGoodsListBean headerInfoBean, Bitmap sharePosterBitmap, String shareCardUrl) {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_TUAN_ACTIVE);
        String hermesId = "";
        if (headerInfoBean != null) {
            hermesId = headerInfoBean.getHermesId() + "";
            mShareNavPopup.setSharedTitle(headerInfoBean.getTitle());
            List<GroupGoodsListBean.ViewProductsEntity> products = headerInfoBean.getViewProducts();
            if (products != null && !products.isEmpty()) {
                mShareNavPopup.setSharedContent(products.get(0).productName);
            }
            /*if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {
                GoodsSearchBean.ProductList productList = mGoodsAdapter.getData().get(0);
                mShareNavPopup.setSharedImageURL(productList != null ? productList.getPicUrl() : "");
            }*/
            mShareNavPopup.setSharedImageURL(shareCardUrl);
        }
        mShareNavPopup.setShareCode(mShareCode);
        mShareNavPopup.setShareId(hermesId);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, hermesId, mShareCode));
        mShareNavPopup.setPlaybillBitmap(sharePosterBitmap);
        mShareNavPopup.showPopupWindow();

        mShareNavPopup.setGoodsOnClickListener(new ShareNavPopup.GoodsOnClickListener() {
            @Override
            public void onClick() {
                mShareNavPopup.dismiss();
                long promotionIds = headerInfoBean.getHermesId();
                String getPromotionIds=String.valueOf(promotionIds);
                PeriodAllGoodsOld2Fragment.this.start(GroupShareCustomFragment.newInstance(getPromotionIds,mStatus));

            }
        });
    }

    List<CouponBean> couponsBeans = new ArrayList<>();
    ArrayList<CouponItemBean> couponItemData = new ArrayList<>();
    private void getCoupon() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCommunityCoupons(mPromotionIds)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    couponsBeans = result.getData();
                    if(couponsBeans.isEmpty()){
                        ll_coupon.setVisibility(View.GONE);
                    }else {
                        ll_coupon.setVisibility(View.VISIBLE);
                        if (couponsBeans.size() > 3) {
                            for(CouponBean bean : couponsBeans.subList(0, 3)){
                                CouponItemBean couponItemBean = new CouponItemBean();
                                couponItemBean.setUseRule(bean.useRule);
                                couponItemBean.setCouponDeductionType(bean.couponDeductionType);
                                couponItemBean.setCouponDiscountType(bean.couponDiscountType);
                                couponItemBean.setCouponValue(bean.getRuleAmount());
                                couponItemBean.setHasRandom(bean.hasRandom);
                                couponItemData.add(couponItemBean);
                            }
                            //rv_coupons.setAdapter(new PeriodCouponsItemAdapter(couponsBeans.subList(0, 3)));
                        } else {
                            for(CouponBean bean : couponsBeans){
                                CouponItemBean couponItemBean = new CouponItemBean();
                                couponItemBean.setUseRule(bean.useRule);
                                couponItemBean.setCouponDeductionType(bean.couponDeductionType);
                                couponItemBean.setCouponDiscountType(bean.couponDiscountType);
                                couponItemBean.setCouponValue(bean.getRuleAmount());
                                couponItemBean.setHasRandom(bean.hasRandom);
                                couponItemData.add(couponItemBean);
                            }
                        }

                        PlatformCouponsAdapter mPlatformCouponsAdapter = new PlatformCouponsAdapter(couponItemData);
                        mPlatformCouponsAdapter.setHiddenAmount(true);
                        rv_coupons.setAdapter(mPlatformCouponsAdapter);
                        mPlatformCouponsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                            @Override
                            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                switch (view.getId()) {
                                    case R.id.ly_right_bg:
                                        AccountHelper.getInstance().doLoginIfNeed(PeriodAllGoodsOld2Fragment.this, (currentFragment) -> {
                                            CouponItemBean item = mPlatformCouponsAdapter.getData().get(i);
                                            getCoupon(item);
                                        });
                                        break;
                                }
                            }
                        });

                    }
                }, throwable -> {
                });
    }

    /**
     * 领取优惠券
     *
     * @param item
     * @param item
     */
    private void getCoupon(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("couponThemeId", item.getCouponThemeId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    ToastUtil.alertCenter(getContext(), result.getMessage());
                }, throwable -> {
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 显示优惠券弹窗
     *
     * @param couponsBeanList
     */
    private PeriodCouponPop couponPop;//优惠券弹窗
    private void showCouponList(List<CouponBean> couponsBeanList) {
        if (couponPop == null) {
            for(CouponBean bean : couponsBeanList){
                bean.setCouponValue(bean.getRuleAmount());
            }
            couponPop = new PeriodCouponPop(this, couponsBeanList);
        }
        couponPop.showPopupWindow();
    }


}
