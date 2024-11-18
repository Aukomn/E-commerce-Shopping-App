package com.yijiago.ecstore.group.fragment;

import static com.sobot.chat.core.http.OkHttpUtils.runOnUiThread;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.google.android.material.appbar.AppBarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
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
import com.yijiago.ecstore.group.adapter.GoodSearchNewMultiItemAdapter;
import com.yijiago.ecstore.group.adapter.GoodsCategoryAdapter;
import com.yijiago.ecstore.group.adapter.PeriodCouponsItemAdapter;
import com.yijiago.ecstore.group.bean.GroupBannerBean;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ProductListBean;
import com.yijiago.ecstore.group.bean.SelectionGoodsBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.widget.GroupBannerLayoutView;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.CategoryAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.PlatformCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.LimitNumBean;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.bean.SelectionInfo;
import com.yijiago.ecstore.platform.goods.bean.ShareMoneyBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.PictureListBean;
import com.yijiago.ecstore.platform.home.provider.BannerProvider;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.popup.PeriodCatePopup;
import com.yijiago.ecstore.popup.PeriodCouponPop;
import com.yijiago.ecstore.popup.ShareNavNewPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.popup.ShopListPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.refresh.DefaultRefreshFooter;
import com.yijiago.ecstore.widget.tabBar.ScrollerTabLayout;
import com.yijiago.ecstore.widget.timber.TimerWidget;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.PaymentPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.youth.banner.adapter.BannerAdapter;
import com.yijiago.ecstore.group.widget.GroupListBannerLayoutView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.BindViews;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnBannerListener;
import com.youth.banner.listener.OnPageChangeListener;

import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import com.yijiago.ecstore.group.fragment.GroupShareCustomFragment;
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
public class PeriodAllGoodsFragment extends BaseFragment {

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.coordinatorLayout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.appbarLayout)
    AppBarLayout appbarLayout;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.rc_left)
    RecyclerView rc_left;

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
    @BindView(R.id.fl_container)
    LinearLayout fl_container;
    @BindView(R.id.right_top_cate)
    FrameLayout right_top_cate;
    @BindView(R.id.filter_top_cate)
    LinearLayout filter_top_cate;
    @BindView(R.id.tv_sort_all_right)
    TextView tv_sort_all_right;
    @BindView(R.id.ll_right)
    LinearLayout ll_right;
    @BindView(R.id.tv_sort_sold_right)
    TextView tv_sort_sold_right;
    @BindView(R.id.tv_sort_price_right)
    TextView tv_sort_price_right;
    @BindView(R.id.iv_sort_price_right)
    ImageView iv_sort_price_right;
    @BindView(R.id.tv_kind_name_right)
    TextView tvCurCateName;
    @BindView(R.id.rl_cart_view)
    RelativeLayout rl_cart_view;

    private GoodSearchNewMultiItemAdapter mGoodsAdapter;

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

    public boolean categoryNavigation;

    List<GoodsSearchBean.Children> childrenList = new ArrayList<>();
    private LinearLayoutManager mShopListLayoutManager;

    /**
     * 记录所有分类数据
     */
    private List<GoodsSearchBean.NavCategoryTreeResult> mAllCategoryBean = new ArrayList<>();
    /**
     * 用于保存当前大类的位置，和左侧选中的位置不是一个概念
     */
    private int mCurParentCatePos = 0;
    //左侧选中位置
    private int mLeftTagSelectPos = 0;
    //记录当前分类总共有多少商品，用于计算是否加载完
    private int mCurCateTotalCount = 0;
    /**
     * 用于保存当前正在加载的类目
     */
    GoodsSearchBean.NavCategoryTreeResult mCurCateDataBean;
    private boolean mAutoLoadingMoreData = false;


    public static PeriodAllGoodsFragment newInstance(String promotionIds, int status) {
        PeriodAllGoodsFragment fragment = new PeriodAllGoodsFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PROMOTION_ID, promotionIds);
        bundle.putInt(EXTRA_STATUS, status);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.period_all_goods;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (lyBanner != null) {
            lyBanner.start();
        }
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
        getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        if(gotoCart) {
            getGoodsListInfo(false, false, mCurCateDataBean);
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
        //searchSelectionGoods();
        //getGoodsListInfo(true, false);
        getCartCount();
        getCoupon();

        appbarLayout.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            if (Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange() - 2) {//折叠
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.parseColor("#F6F7FB"));
                setTint(ivBack, R.mipmap.back_icon, R.color.color_black);
                setTint(iv_share, R.mipmap.share_home_details_new, R.color.color_black);
                setTint(iv_search, R.mipmap.ic_qn_search_new, R.color.color_black);
                tv_period_title.setTextColor(Color.parseColor("#000000"));
                ly_cate_bg.setBackgroundColor(Color.parseColor("#F6F7FB"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    getActivity().getWindow().getDecorView().setSystemUiVisibility(
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
            } else {
                if (null == toolbar) return;
                toolbar.setBackgroundColor(Color.parseColor("#F6F7FB"));
                setTint(ivBack, R.mipmap.back_icon, R.color.white);
                setTint(iv_share, R.mipmap.share_home_details_new, R.color.white);
                setTint(iv_search, R.mipmap.ic_qn_search_new, R.color.white);
                tv_period_title.setTextColor(Color.parseColor("#000000"));
                ly_cate_bg.setBackgroundColor(Color.parseColor("#F6F7FB"));
            }
        });
        changeSortUI(0);

        rl_cart_view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                //动画移动的距离 屏幕的宽度减去图片距左边的宽度 就是图片距右边的宽度，再加上隐藏的一半
                moveDistance = getScreenWidth() - rl_cart_view.getRight() + rl_cart_view.getWidth() / 2;
                //监听结束之后移除监听事件
                rl_cart_view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });

        mContainerRV.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN://手指按下
                        if (System.currentTimeMillis() - upTime < 1000) {
                            //本次按下距离上次的抬起小于1s时，取消Timer
                            timer.cancel();
                        }
                        startY = event.getY();
                        break;
                    case MotionEvent.ACTION_MOVE://手指滑动
                        if (Math.abs(startY - event.getY()) > 10) {
                            if (isCartView) {
                                hideFloatImage(moveDistance);
                            }
                        }
                        startY = event.getY();
                        break;
                    case MotionEvent.ACTION_UP://手指抬起
                        if (!isCartView) {
                            //抬起手指1s后再显示悬浮按钮
                            //开始1s倒计时
                            upTime = System.currentTimeMillis();
                            timer = new Timer();
                            timer.schedule(new FloatTask(), 1000);
                        }
                        break;
                }
                return false;
            }
        });
    }

    private int moveDistance;//动画移动的距离
    private float startY;//上下滑动的距离
    private boolean isCartView = true;//标记图片是否显示
    private Timer timer;//计时器
    private long upTime;//记录抬起的时间

    private int getScreenWidth() {
        DisplayMetrics dm = new DisplayMetrics();
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(dm);
        return dm.widthPixels;
    }

    private void hideFloatImage(int distance) {
        isCartView = false;

        //位移动画
        TranslateAnimation ta = new TranslateAnimation(0, distance, 0, 0);
        ta.setDuration(300);

        //渐变动画
        AlphaAnimation al = new AlphaAnimation(1f, 0.5f);
        al.setDuration(300);

        AnimationSet set = new AnimationSet(true);
        //动画完成后不回到原位
        set.setFillAfter(true);
        set.addAnimation(ta);
        set.addAnimation(al);
        if(rl_cart_view != null){
            rl_cart_view.startAnimation(set);
        }
    }

    private void showCartView(int distance) {
        isCartView = true;

        //位移动画
        TranslateAnimation ta = new TranslateAnimation(distance, 0, 0, 0);
        ta.setDuration(300);

        //渐变动画
        AlphaAnimation al = new AlphaAnimation(0.5f, 1f);
        al.setDuration(300);

        AnimationSet set = new AnimationSet(true);
        //动画完成后不回到原位
        set.setFillAfter(true);
        set.addAnimation(ta);
        set.addAnimation(al);
        if(rl_cart_view != null){
            rl_cart_view.startAnimation(set);
        }
    }

    private class FloatTask extends TimerTask {
        @Override
        public void run() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showCartView(moveDistance);
                }
            });
        }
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
                if (mLeftTagSelectPos > 0) {
                    mLeftTagSelectPos--;
                    GoodsSearchBean.NavCategoryTreeResult dataBean = mLeftCategoryAdapter.getItem(mLeftTagSelectPos);
                    rightAllShopListScrollToPos(dataBean);
                    mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    setShopTopTitle();
                } else {
                    refreshLayout.finishRefresh();//完成刷新
                }
            }
        });

        mShopListLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(mShopListLayoutManager);
        mGoodsAdapter = new GoodSearchNewMultiItemAdapter(getContext(), null, this);
        /*mGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());//上来加载时，加载的布局
        mGoodsAdapter.setEnableLoadMore(false);//默认设置不能加载更多
        mGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo(false, true);
        });*/
        if (mContainerRV.getItemDecorationCount() == 0) {
            mContainerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_12)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        mContainerRV.setAdapter(mGoodsAdapter);

        /*mContainerRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
        });*/

        //点击监听回调
        mGoodsAdapter.setClickCallBackListener(new GoodSearchNewMultiItemAdapter.ClickCallBackListener() {
            @Override
            public void onItemClick(GoodsSearchBean.ProductList bean) {
                if (bean != null) {
                    PeriodAllGoodsFragment.this.start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
                }
            }

            @Override
            public void onAddCartSuccess(GoodsSearchBean.ProductList bean) {
                if (bean != null) {
                    getCartCount();
                    getShopCarInfo(null, bean, false);
                }
            }
        });

        mGoodsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                MultiItemEntity itemEntity = (MultiItemEntity) baseQuickAdapter.getData().get(i);
                switch (itemEntity.getItemType()) {
                    case GoodSearchNewMultiItemAdapter.RIGHT_SORT:
                        GoodsSearchBean.NavCategoryTreeResult bean = (GoodsSearchBean.NavCategoryTreeResult) baseQuickAdapter.getData().get(i);
                        reloadDataBySortType(view, bean);
                        break;
                }
            }
        });

    }

    /**
     * 点击事件
     */
    @OnClick({R.id.iv_goback, R.id.iv_return_top, R.id.iv_cart, R.id.iv_share,R.id.iv_share_period,
            R.id.ll_merge, R.id.ll_sales_volume, R.id.ll_price, R.id.ll_cate, R.id.ll_coupon, R.id.iv_search,
            R.id.tv_sort_all_right, R.id.tv_sort_sold_right, R.id.ll_sort_price_right})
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
                    if (mShareNavNewPopup == null) {
                        mShareNavNewPopup = new ShareNavNewPopup(getContext());
                    }
                    mShareNavNewPopup.setFragment(this);
                    mShareNavNewPopup.setGroupGoodsListBean(mCurHeaderInfoBean);
                    mShareNavNewPopup.setShareType(ShareNavNewPopup.TYPE_TUAN_ACTIVE);
                    mShareNavNewPopup.setShareCode(mShareCode);
                    if (mGoodsAdapter != null && !mGoodsAdapter.getData().isEmpty()) {

                        List<MultiItemEntity> multiItem = mGoodsAdapter.getData();
                        List<GoodsSearchBean.ProductList> viewProducts = new ArrayList<>();
                        for(MultiItemEntity multiItemEntity : multiItem){

                            if(multiItemEntity != null && (multiItemEntity.getItemType() == 1 || multiItemEntity.getItemType() == 2)){
                                viewProducts.add((GoodsSearchBean.ProductList)multiItemEntity);
                            }
                        }
                        if (viewProducts.size() > 3) {
                            viewProducts = viewProducts.subList(0, 3);
                        } else {
                            viewProducts = viewProducts;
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
                            PeriodAllGoodsFragment.this.start(GroupShareCustomFragment.newInstance(getPromotionIds,mStatus));

                        }
                    });

                });
                break;

            case R.id.ll_merge:
                //综合
                sortType = SysGlobal.SortType.SORT_10;
                changeSortUI(0);
                getGoodsListInfo(true, false, null);
                break;

            case R.id.ll_sales_volume:
                //销量
                sortType = SysGlobal.SortType.SORT_15;
                changeSortUI(1);
                getGoodsListInfo(true, false, null);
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
                getGoodsListInfo(true, false, null);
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
                        getGoodsListInfo(true, false, null);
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
            case R.id.tv_sort_all_right:
            case R.id.tv_sort_sold_right:
            case R.id.ll_sort_price_right:
                if(isSelectionGoods && mLeftTagSelectPos == 0){//推荐不参与筛选
                    return;
                }
                GoodsSearchBean.NavCategoryTreeResult dataBean = mAllCategoryBean.get(mLeftTagSelectPos);
                reloadDataBySortType(view, dataBean);
                break;
        }
    }

    /**
     * 重新加载数据
     *
     * @param view
     * @param bean
     */
    private void reloadDataBySortType(View view, GoodsSearchBean.NavCategoryTreeResult bean) {
        switch (view.getId()) {
            case R.id.tv_sort_all_right:
                if (bean.getSortType() == 0) return;
                bean.setmSortType(0);
                sortType = SysGlobal.SortType.SORT_10;
                break;
            case R.id.ll_sort_price_right:
                if (bean.getSortType() == 2) {
                    bean.setmSortType(3);
                    sortType = SysGlobal.SortType.SORT_14;
                } else {
                    bean.setmSortType(2);
                    sortType = SysGlobal.SortType.SORT_13;
                }
                break;
            case R.id.tv_sort_sold_right:
                if (bean.getSortType() == 1) return;
                bean.setmSortType(1);
                sortType = SysGlobal.SortType.SORT_15;
                break;
        }
        mGoodsAdapter.setNewData(null);
        reloadCurBottomAllData(bean);
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void reloadCurBottomAllData(GoodsSearchBean.NavCategoryTreeResult dataBean) {
        List<GoodsSearchBean.NavCategoryTreeResult> categoryBeanData = mAllCategoryBean;
        int num = categoryBeanData.size();
        int index = 0;
        for (int i = 0; i < num; i++) {
            if (dataBean == categoryBeanData.get(i)) {
                index = i;
                break;
            }
        }
        for (int i = index; i < num; i++) {
            GoodsSearchBean.NavCategoryTreeResult item = categoryBeanData.get(i);
            item.reset();
        }
        mLeftTagSelectPos = index;
        mCurParentCatePos = index;
        mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
        //加载数据
        getGoodsListInfo(true, false, dataBean);
        setShopTopTitle();
    }

    /**
     * 设置顶部信息显示
     */
    private void setShopTopTitle() {
        if (null == tvCurCateName || null == mLeftCategoryAdapter || null == mAllCategoryBean)
            return;
        tvCurCateName.setText(mLeftCategoryAdapter.getData().get(mLeftTagSelectPos).getName());
        if(isSelectionGoods && mLeftTagSelectPos == 0){
            setSortUI(false);
        } else {
            setSortUI(true);
        }
        GoodsSearchBean.NavCategoryTreeResult bean = mAllCategoryBean.get(mLeftTagSelectPos);
        if(bean != null){
            setSortView(bean.getSortType());
        }
    }

    //隐藏推荐商品排序UI
    private void setSortUI(boolean view) {
        tv_sort_all_right.setVisibility(view ? View.VISIBLE : View.INVISIBLE);
        ll_right.setVisibility(view ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 设置排序view
     *
     * @param pos
     */
    private void setSortView(int pos) {
        if(null==tv_sort_all_right) return;
        tv_sort_all_right.setTextColor(Color.parseColor("#666666"));
        tv_sort_all_right.getPaint().setFakeBoldText(false);
        tv_sort_price_right.setTextColor(Color.parseColor("#666666"));
        tv_sort_price_right.getPaint().setFakeBoldText(false);
        tv_sort_sold_right.setTextColor(Color.parseColor("#666666"));
        tv_sort_sold_right.getPaint().setFakeBoldText(false);
        iv_sort_price_right.setImageResource(R.mipmap.price_new_normal);
        switch (pos) {
            case 0:
                tv_sort_all_right.setTextColor(Color.parseColor("#FF4050"));
                //tvSortAll.getPaint().setFakeBoldText(true);
                break;
            case 1:
                //tvSortSold.getPaint().setFakeBoldText(true);
                tv_sort_sold_right.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 2:
                //tvSortPrice.getPaint().setFakeBoldText(true);
                iv_sort_price_right.setImageResource(R.mipmap.price_new_asc);
                tv_sort_price_right.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 3:
                //tvSortPrice.getPaint().setFakeBoldText(true);
                iv_sort_price_right.setImageResource(R.mipmap.price_new_desc);
                tv_sort_price_right.setTextColor(Color.parseColor("#FF4050"));
                break;
        }
    }


    /**
     * 是否绑定过类目
     */
    private boolean isBindCategory = false;

    GoodsCategoryAdapter mLeftCategoryAdapter;
    public void bindCategoryData(List<GoodsSearchBean.NavCategoryTreeResult> attributeResult) {
        if (attributeResult == null || isBindCategory) {
            return;
        }
        mAllCategoryBean.addAll(attributeResult);
        tvCurCateName.setText(mAllCategoryBean.get(mLeftTagSelectPos).getName());
        isBindCategory = true;
        mLeftCategoryAdapter = new GoodsCategoryAdapter(mAllCategoryBean);
        mLeftCategoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                mLeftTagSelectPos = i;
                mContainerRV.dispatchTouchEvent(MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, 0, 0, 0));
                GoodsSearchBean.NavCategoryTreeResult dataBean = (GoodsSearchBean.NavCategoryTreeResult) baseQuickAdapter.getItem(i);
                rightAllShopListScrollToPos(dataBean);
                mLeftCategoryAdapter.setLeftTagSelectPos(i);
                setShopTopTitle();
            }
        });
        rc_left.setAdapter(mLeftCategoryAdapter);

        //getGoodsListInfo(true, false, attributeResult.get(0));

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
                            if(groupGoodsListBean.getCategoryNavigation()){
                                getGoodsCate();
                            } else {
                                initNoCate();
                                searchSelectionGoods();
                            }
                            activityPoster = groupGoodsListBean.getActivityPoster();
                            getShareInfo(groupGoodsListBean.getHermesId() + "");
                            //返回banner数据
                            if (groupGoodsListBean.getProductSubInfoVOS() != null) {
                                lyBanner.setVisibility(View.VISIBLE);
                                cblBanner.setVisibility(View.VISIBLE);
                                cblBanner.setMultiItem(lyBanner, groupGoodsListBean.getProductSubInfoVOS(), PeriodAllGoodsFragment.this);
                            } else {
                                lyBanner.setVisibility(View.GONE);
                                cblBanner.setVisibility(View.GONE);

                            }
                            bindSearchHeaderData(groupGoodsListBean);
                        }
                    }

                });
    }

    public void initNoCate(){
        right_top_cate.setVisibility(View.GONE);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) fl_container.getLayoutParams();
        layoutParams.leftMargin = DensityUtils.dip2px(getContext(), 12);
        fl_container.setLayoutParams(layoutParams);
        mGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());//上来加载时，加载的布局
        mGoodsAdapter.setEnableLoadMore(false);//默认设置不能加载更多
        mGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo(false, true, null);
        });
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
        getGoodsListInfo(true, false, null);
    }

    public void initLeft(){
        fl_container.setBackgroundResource(R.drawable.bg_ffffff_right_r12);
        mContainerRV.setBackgroundColor(Color.WHITE);
        filter_top_cate.setVisibility(View.GONE);
        mContainerRV.setOnScrollListener(new RecyclerView.OnScrollListener() {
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

                if (null == refreshLayout || null == mContainerRV) return;
                if (mLeftTagSelectPos == 0 && mShopListLayoutManager.findFirstCompletelyVisibleItemPosition() == 0) {
                    refreshLayout.setNestedScrollingEnabled(true);
                    mContainerRV.setNestedScrollingEnabled(true);
                } else {
                    refreshLayout.setNestedScrollingEnabled(false);
                    mContainerRV.setNestedScrollingEnabled(false);
                }

                if (!mAutoLoadingMoreData) {
                    checkAutoLoadMoreData();
                }
                checkCurCategory();
            }
        });
        rc_left.setVisibility(View.VISIBLE);
        rc_left.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
    }

    @SuppressLint("CheckResult")
    private void getGoodsCate() {
        ShareInfo instance = ShareInfo.getInstance();
        Map<String, Object> map = new HashMap<>();
        if (!TextUtils.isEmpty(sortType)) {
            map.put("sortType", sortType);
        }
        map.put("pageNo", 1);
        map.put("pageSize", 1);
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
                    if(searchResult.getNavCategoryTreeResult() != null && searchResult.getNavCategoryTreeResult().size() > 0){
                        categoryNavigation = true;
                        initLeft();
                        bindCategoryData(searchResult.getNavCategoryTreeResult());
                    } else {
                        initNoCate();
                    }
                    searchSelectionGoods();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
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

    boolean isSelectionGoods;
    String selectionGoodsTitle = "";
    boolean isAddCate;//推荐分类，只添加一次
    private void searchSelectionGoods() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", mPromotionIds);
        RetrofitClient.getInstance().getNewApiService()
                .searchSelectionGoods(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    if(searchResult.getData() != null && searchResult.getData().getGoodsList() != null && !searchResult.getData().getGoodsList().isEmpty()){
                        List<GoodsSearchBean.ProductList> itemList = new ArrayList<>();
                        selectionGoodsTitle = searchResult.getData().getTitle();
                        for(SelectionGoodsBean.GoodsList bean : searchResult.getData().getGoodsList()){
                            GoodsSearchBean.ProductList item = new GoodsSearchBean.ProductList();
                            item.setMpId(bean.getId());
                            item.setName(bean.getProductName());
                            item.setItemType(categoryNavigation ? 2 : 0);
                            item.setSubtitle(bean.getSubTitle());
                            item.setPicUrl(bean.getPicUrl());
                            item.setCode(bean.getCode());
                            item.setIsRecommend(true);
                            item.setTypeOfProduct(bean.getTypeOfProduct());
                            item.setRecommendTitle(selectionGoodsTitle);
                            itemList.add(item);
                        }
                        if(categoryNavigation && !isAddCate){
                            isSelectionGoods = true;
                            isAddCate = true;
                            GoodsSearchBean.NavCategoryTreeResult nCategoryTree = new GoodsSearchBean.NavCategoryTreeResult();
                            nCategoryTree.setName(selectionGoodsTitle);
                            nCategoryTree.setIsRecommend(true);
                            nCategoryTree.setId(searchResult.getData().getGoodsList().get(0).getCategoryId());
                            //将推荐加入到加载逻辑，加载完推荐商品可以继续下一个分类。因为在上一个提交里，当推荐商品加载的慢，正常商品
                            //在设置setFatherCateId的时候，mAllCategoryBean会get(0)，这样设置的是推荐商品的id
                            //而单纯在setFatherCateId时判断是get0还是get1又会出现其他逻辑问题
                            mCurCateDataBean = nCategoryTree;
                            mCurCateTotalCount = itemList.size();

                            mAllCategoryBean.add(0, nCategoryTree);
                            tvCurCateName.setText(mAllCategoryBean.get(mLeftTagSelectPos).getName());
                            setSortUI(false);
                            mLeftCategoryAdapter.notifyDataSetChanged();
                        }
                        getShopCarInfo(itemList, null, true);
                    } else {
                        if(categoryNavigation){
                            //防止没有推荐商品时，也可以加载第一个分类
                            getGoodsListInfo(true, false, mAllCategoryBean.get(0));
                        }
                    }
                }, throwable -> {
                });
    }

    @SuppressLint("CheckResult")
    private void getGoodsListInfo(boolean loading, boolean isLoadMore, GoodsSearchBean.NavCategoryTreeResult navCategory) {
        mCurCateDataBean = navCategory;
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
        if(navCategory != null){
            map.put("pageNo", navCategory.getmCurPage());
            map.put("navCategoryIds", navCategory.getId());
        } else {
            map.put("pageNo", page);
        }
        map.put("pageSize", PAGE_SIZE);
        map.put("platformId", 3);
        map.put("areaCode", instance.getAreaCode());
        map.put("promotionIds", mPromotionIds);
        map.put("isAllChannel", "1");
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
                    //bindCategoryData(searchResult.getNavCategoryTreeResult());
                    //总数据量
                    mTotalCount = searchResult.getTotalCount();
                    mCurCateTotalCount = searchResult.getTotalCount();
                    getShopCarInfo(searchResult.getProductList(), null, false);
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
    protected void getShopCarInfo(List<GoodsSearchBean.ProductList> itemList, GoodsSearchBean.ProductList productBean, boolean isSelectionGoods) {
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
                        List<MultiItemEntity> multiItem = mGoodsAdapter.getData();
                        List<GoodsSearchBean.ProductList> data = new ArrayList<>();
                        for(MultiItemEntity multiItemEntity : multiItem){
                            if(multiItemEntity != null && (multiItemEntity.getItemType() == 1 || multiItemEntity.getItemType() == 2)){
                                data.add((GoodsSearchBean.ProductList)multiItemEntity);
                            } else if(multiItemEntity != null && multiItemEntity.getItemType() == 0) {
                                ProductListBean productListBean = (ProductListBean)multiItemEntity;
                                List<GoodsSearchBean.ProductList> selectionProductList = productListBean.getProductList();
                                data.addAll(0,selectionProductList);
                            }
                        }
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
                        getPriceList(itemList, isSelectionGoods);
                    }
                }, throwable -> {
                    hideLoading();
                    if (itemList != null && productBean == null) {
                        getPriceList(itemList, isSelectionGoods);
                    }
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    /**
     * 通过id获取价格相关
     */
    @SuppressLint("CheckResult")
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            if(!isSelectionGoods){
                if(categoryNavigation){
                    product.setItemType(2);
                } else {
                    product.setItemType(1);
                }
            }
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
                                            product.setCommissionAmount(icon.getCaptainCommission());
                                            product.setSelfCommissionAmount(icon.getSelfCommission());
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
                    getShareMoney(itemList, isSelectionGoods);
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
    private void getShareMoney(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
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
                    getLimitNum(itemList, isSelectionGoods);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    private void getLimitNum(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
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
                    getProductStatus(itemList, isSelectionGoods);
                }, throwable -> {
                    hideLoading();
                    //bindData(itemList);
                    getProductStatus(itemList, isSelectionGoods);
                    Timber.e(throwable, throwable.getMessage());
                    checkFinishComplete();
                });
    }

    private void getProductStatus(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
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
                    if(categoryNavigation){
                        bindDataRight(itemList, isSelectionGoods);
                    } else {
                        bindData(itemList, isSelectionGoods);
                    }
                }, throwable -> {
                    hideLoading();
                    if(categoryNavigation){
                        bindDataRight(itemList, isSelectionGoods);
                    } else {
                        bindData(itemList, isSelectionGoods);
                    }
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
            tv_period_title.setText(StringUtil.isEmpty(listBean.getPresetTitle()) ? "联盛团" : listBean.getPresetTitle());
        }


        if (mStatus == 1) {
            // 1.正在开团 2788079000
            final long countdownTime = listBean.getEndTime() - System.currentTimeMillis();
            lyActiveTimer.start(countdownTime);
            lyActiveTimer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                    .setShowDay(true)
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

    boolean hasLoadSelectionGoods = false;
    List<ProductListBean> loadedSelectionGoods = new ArrayList<>();
    private void bindData(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
        Log.v("dasaaaa","bindData=="+isSelectionGoods);
        if(refreshLayout != null){
            refreshLayout.finishRefresh();//完成刷新
        }
        if(isSelectionGoods){
            if (itemList == null || itemList.isEmpty()) {
            } else {
                List<ProductListBean> productListBeans = new ArrayList<>();
                ProductListBean productListBean = new ProductListBean();
                productListBean.setItemType(0);
                productListBean.setProductList(itemList);
                productListBean.setTitle(selectionGoodsTitle);
                productListBeans.add(0,productListBean);
                loadedSelectionGoods.clear();
                loadedSelectionGoods.addAll(productListBeans);
                hasLoadSelectionGoods = true;
                mGoodsAdapter.addData(0,productListBeans);
                mContainerRV.smoothScrollToPosition(0);
            }
            return;
        }
        if (itemList == null || itemList.isEmpty()) {
            if (page == 1) {
                mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            } else {
            }
        } else {
            if (page == 1) {
                if(!hasLoadSelectionGoods){
                    mGoodsAdapter.setNewData(null);
                } else {
                    mGoodsAdapter.setNewData(null);
                    if(loadedSelectionGoods != null && !loadedSelectionGoods.isEmpty()){
                        mGoodsAdapter.addData(0,loadedSelectionGoods);
                    }
                }
                mGoodsAdapter.addData(itemList);
            } else {
                mGoodsAdapter.loadMoreComplete();
                mGoodsAdapter.addData(itemList);
            }
            if (page * PAGE_SIZE >= mTotalCount) {
                mGoodsAdapter.loadMoreEnd();
            } else {
                mGoodsAdapter.setEnableLoadMore(true);
            }
        }
    }

    private void bindDataRight(List<GoodsSearchBean.ProductList> itemList, boolean isSelectionGoods) {
        if(refreshLayout != null){
            refreshLayout.finishRefresh();//完成刷新
        }

        for (GoodsSearchBean.ProductList item : itemList) {
            GoodsSearchBean.NavCategoryTreeResult dataBean = mAllCategoryBean.get(mCurParentCatePos);
            item.setFatherCateId(dataBean.getId()+"");
        }

        if(isSelectionGoods){
            if (itemList == null || itemList.isEmpty()) {
            } else {
                mGoodsAdapter.addData(0,itemList);
                mContainerRV.smoothScrollToPosition(0);
                mCurCateDataBean.setLoadDataFinish(true);
            }
            return;
        }

        if (mCurCateTotalCount <= mCurCateDataBean.getmCurPage() * PAGE_SIZE) {//这个类目数据加载完了
            mCurCateDataBean.setLoadDataFinish(true);
        } else {
            mCurCateDataBean.setLoadDataFinish(false);
            mCurCateDataBean.addCurPage();
        }

        mAutoLoadingMoreData = false;
        mGoodsAdapter.addData(itemList);
        checkAutoLoadMoreData();
    }

    /**
     * 自动加载下个类目或者下一页数据
     */
    private void checkAutoLoadMoreData() {
        if (null == mGoodsAdapter || null == mShopListLayoutManager || mShopListLayoutManager.findFirstVisibleItemPosition() < 0)
            return;
        if (mGoodsAdapter.getData().size() - mShopListLayoutManager.findFirstVisibleItemPosition() < 10) {
            mAutoLoadingMoreData = true;
            if (mCurCateDataBean.isLoadDataFinish()) {
                if (/*(null != mChildCategoryBean && mCurParentCatePos == 2)||*/mCurParentCatePos == mAllCategoryBean.size() - 1) {//全部加载完
                    mAutoLoadingMoreData = false;
                    return;
                }
                mCurParentCatePos++;
                GoodsSearchBean.NavCategoryTreeResult dataBean = mAllCategoryBean.get(mCurParentCatePos);
                dataBean.setItemType(GoodSearchNewMultiItemAdapter.RIGHT_SORT);
                mGoodsAdapter.addData(dataBean);
                getGoodsListInfo(true, false, dataBean);
            } else {//加载下一页
                getGoodsListInfo(true, false, mCurCateDataBean);
            }
        }/* else {
            loadOtherCategory();
        }*/
    }

    /**
     * 检查左侧分类位置和顶部二级分类位置
     */
    private void checkCurCategory() {
        if (mShopListLayoutManager.findFirstVisibleItemPosition() < 0) return;
        MultiItemEntity entity = mGoodsAdapter.getData().get(mShopListLayoutManager.findFirstVisibleItemPosition());
        if (entity.getItemType() != 2) {
            return;
        }
        GoodsSearchBean.ProductList productList = (GoodsSearchBean.ProductList) entity;
        String fatherCateId = productList.getFatherCateId();
        String cateId = productList.getCateId();
        int size = mAllCategoryBean.size();
        for (int i = 0; i < size; i++) {
            GoodsSearchBean.NavCategoryTreeResult bean = mAllCategoryBean.get(i);
            String id = bean.getId()+"";
            if (!StringUtil.isEmpty(id) && id.equals(fatherCateId) && mLeftTagSelectPos != i) {
                mLeftTagSelectPos = i;
                mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                setShopTopTitle();
                return;
            }
        }
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void rightAllShopListScrollToPos(GoodsSearchBean.NavCategoryTreeResult dataBean) {
        List<MultiItemEntity> data = mGoodsAdapter.getData();
        if (null == data || null == dataBean) return;
        int size = data.size();
        int pos = -1;
        String id = dataBean.getId()+"";
        for (int i = 0; i < size; i++) {
            if (data.get(i).getItemType() == 2 && ((GoodsSearchBean.ProductList) data.get(i)).getFatherCateId().equals(id)) {
                pos = i;
                break;
            }
        }
        if (-1 != pos) {//说明右侧商品在列表中，跳转到指定位置即可
            mShopListLayoutManager.scrollToPositionWithOffset(pos, 0);
        } else {//说明右侧没有指定商品需要加载，需要把本地数据中未加载完的数据清空了
            for (GoodsSearchBean.NavCategoryTreeResult item : mAllCategoryBean) {
                item.reset();
            }
            //加载数据
            mCurParentCatePos = mLeftTagSelectPos;
            mGoodsAdapter.setNewData(null);
            if(isSelectionGoods && mLeftTagSelectPos == 0){//选中了推荐，请求方法不一样
                searchSelectionGoods();
            } else {
                getGoodsListInfo(true, false, mAllCategoryBean.get(mCurParentCatePos));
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
                    sortViewList.get(i).setTextColor(Color.parseColor("#FF4050"));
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
                                couponItemBean.setCouponThemeId(bean.couponThemeId);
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
                                couponItemBean.setCouponThemeId(bean.couponThemeId);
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
                                        AccountHelper.getInstance().doLoginIfNeed(PeriodAllGoodsFragment.this, (currentFragment) -> {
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

    @Override
    public void onDestroy() {
        if(mShareNavNewPopup != null && mShareNavNewPopup.isShowing()){
            mShareNavNewPopup.dismiss();
        }
        super.onDestroy();
    }

}
