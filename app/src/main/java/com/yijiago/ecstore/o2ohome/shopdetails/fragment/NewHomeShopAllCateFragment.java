package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.category.CategoryPopup;
import com.yijiago.ecstore.category.CategoryViewModel;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeWidgetFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.AllHotWorkRecommendAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.CategoryAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HotWorkRecommendAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HotWorkRecommendIconAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopAllCateDataAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.LogUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.CenterLinearLayoutManager;

import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.util.PopupUtils;
import timber.log.Timber;

/**
 * 进店页面-全部分类页
 */
public class NewHomeShopAllCateFragment extends HomeShopBaseFragment implements LocationManager.LocationHandler {
    @BindView(R.id.rc_left)
    RecyclerView rcLeft;
    @BindView(R.id.rc_right)
    RecyclerView rcRight;
    @BindView(R.id.rc_kind)
    RecyclerView rcKind;
    //    @BindView(R.id.tv_sort_all)
//    TextView tvSortAll;
    @BindView(R.id.btn_very_fast_access)
    TextView btnVeryFastAccess;
    @BindView(R.id.tv_sort_sold)
    TextView tvSortSold;
    @BindView(R.id.tv_sort_price)
    TextView tvSortPrice;

    @BindView(R.id.tv_screen)
    TextView tvScreen;
    @BindView(R.id.sort_line)
    View sortLine;
    //    @BindView(R.id.ll_sort_holder)
//    LinearLayout llSortHolder;
    @BindView(R.id.tv_youhui_msg)
    TextView tvYouhuiMsg;
    //    @BindView(R.id.iv_sort_price)
//    ImageView ivSortPrice;
    @BindView(R.id.cb_price)
    CheckBox cbPrice;
    @BindView(R.id.iv_open)
    ImageView ivOpen;
    @BindView(R.id.fl_kind_holder)
    FrameLayout flKindHolder;
    @BindView(R.id.fl_all_kind_holder)
    FrameLayout flAllKindHolder;
    @BindView(R.id.rc_all_kind)
    RecyclerView rcAllKind;
    @BindView(R.id.refresh)
    SmartRefreshLayout refreshLayout;
    //    @BindView(R.id.tv_kind_name)
//    TextView tvCurCateName;
    @BindView(R.id.go_to_home)
    TextView go_to_home;
    //    @BindView(R.id.top_cate)
//    FrameLayout top_cate;
//    @BindView(R.id.ly_sort)
//    LinearLayout ly_sort;
    @BindView(R.id.support_reservation)
    LinearLayout support_reservation;
    @BindView(R.id.tv_support_time)
    TextView tv_support_time;
    @BindView(R.id.iv_back)
    ImageView iv_back;
    @BindView(R.id.ly_search_bar)
    LinearLayout ly_search_bar;
    @BindView(R.id.rl_mini_cart)
    RelativeLayout rl_mini_cart;
    private int mLeftTagSelectPos = 0;
    private ShopAllCateDataAdapter shopDataAdapter;

    private int mPageNum = 10;
    private String shopOpenState;
    LinearLayoutManager linearLayoutManager;

    //ShopWidgetsCartView shop_widgets_card;
    /**
     * 记录所有分类数据
     */
    private ChildCategoryBean mAllCategoryBean = new ChildCategoryBean();

    //商品列表三级类目
    private HotWorkRecommendIconAdapter mHotWorkRecommendAdapter;

    private HomeShopCouponsTagsBean mCuXiaoData;

    private HomeShopDetailsFragment mParentFragment;

    private AllHotWorkRecommendAdapter mAllHotWrokRecomendAdater;

    private CenterLinearLayoutManager mCenterLayoutManager;

    //类目id
    private String navCategoryIds;
    //二级类目id
    private String childNavCategoryIds;

    //商品id
    private String mpId;

    //搜索keyWord
    private String keyWord;

    private long merchantId;

    //是否需要顶部
    public boolean hasTop;

    //滑动Y
    private int rcRightScrollYL;

    private CategoryViewModel viewModel;

    public static NewHomeShopAllCateFragment getInstance(String shopId) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static NewHomeShopAllCateFragment getInstance(String shopId, String navCategoryIds) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("navCategoryIds", navCategoryIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static NewHomeShopAllCateFragment getInstance(String shopId, String navCategoryIds, String childNavCategoryIds) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("navCategoryIds", navCategoryIds);
        bundle.putString("childNavCategoryIds", childNavCategoryIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static NewHomeShopAllCateFragment getInstance(String shopId, String mpId, long merchantId) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("mpId", mpId);
        bundle.putLong("merchantId", merchantId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static NewHomeShopAllCateFragment getInstance(String shopId, String keyWord, long merchantId, boolean search) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("keyWord", keyWord);
        bundle.putLong("merchantId", merchantId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static NewHomeShopAllCateFragment getInstance(String shopId, String mpId, long merchantId, GoodsSearchBean.ProductList productList) {
        NewHomeShopAllCateFragment fragment = new NewHomeShopAllCateFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        bundle.putString("mpId", mpId);
        bundle.putLong("merchantId", merchantId);
        bundle.putParcelable("producteData", productList);
        fragment.setArguments(bundle);
        return fragment;
    }

    public void setParentFragment(HomeShopDetailsFragment fragment) {
        this.mParentFragment = fragment;
    }

    public NewHomeShopAllCateFragment setIsNewUi(boolean isNewUi) {
        this.isNewUi = isNewUi;
        return this;
    }

    public NewHomeShopAllCateFragment setIsSimple(boolean isSimple) {
        this.isSimple = isSimple;
        return this;
    }

    public NewHomeShopAllCateFragment setHasTop(boolean hasTop) {
        this.hasTop = hasTop;
        return this;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_home_shop_all_cate;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        if (!isNewUi || hasTop) {
            ImmersionBar.with(this)
                    .titleBar(R.id.ly_search_bar).
                    autoDarkModeEnable(true)
                    .statusBarColor(R.color.color_f6f7fb)
                    .init();
        }
        viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        if (!TextUtils.isEmpty(mShopId)) {
            getShopcarInfo();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (isNewUi && !hasTop && iv_back != null) {
            iv_back.setVisibility(View.GONE);
        }
        if (isSimple) {
            ly_search_bar.setVisibility(View.GONE);
            rl_mini_cart.setVisibility(View.GONE);
        }
        mShopId = getArguments().getString("data");
        navCategoryIds = getArguments().getString("navCategoryIds");
        mpId = getArguments().getString("mpId");
        keyWord = getArguments().getString("keyWord");
        merchantId = getArguments().getLong("merchantId");
        productList = getArguments().getParcelable("producteData");
        childNavCategoryIds = getArguments().getString("childNavCategoryIds");
        ISupportFragment preFragment = getPreFragment();
        if (preFragment instanceof ArrivalShopCmsFragment || preFragment instanceof HomeShopDetailsFragment) {
            go_to_home.setVisibility(View.GONE);
        } else {
            if (!StringUtil.isEmpty(mpId) || !StringUtil.isEmpty(keyWord)) {
                go_to_home.setVisibility(View.VISIBLE);
            }
        }
        if (isNewUi) {
            go_to_home.setVisibility(View.GONE);
        }
        if (mShopId != null) {
            shopOpenState = CacheUtil.getObject(App.getInstance(), Constants.SHOP_STATE + mShopId);
        }
        LocationManager.getInstance().addLocationHandler(this);
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                if (mLeftTagSelectPos > 0) {
                    mLeftTagSelectPos--;
                    ChildCategoryBean.DataBean dataBean = mLeftCategoryAdapter.getItem(mLeftTagSelectPos);
                    rightAllShopListScrollToPos(dataBean);
                    mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    setShopTopTitle();
                } else {
                    queryStorePromotionTags(false);
                }
            }
        });
        queryStorePromotionTags(true);
        getShopInfo();
        /*shop_widgets_card = findViewById(R.id.shop_widgets_card);
        shop_widgets_card.setFragment(this);*/
        initCart();
    }

    /**
     * 设置顶部信息显示
     */
    private void setShopTopTitle() {
//        if (null == mLeftCategoryAdapter || null == mAllCategoryBean)
//            return;
//        tvCurCateName.setText(mLeftCategoryAdapter.getData().get(mLeftTagSelectPos).getName());
        if ("推荐".equals(mLeftCategoryAdapter.getData().get(mLeftTagSelectPos).getName())) {
//            top_cate.setVisibility(View.GONE);
        } else {
//            top_cate.setVisibility(View.VISIBLE);
        }
        if ("搜索".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())) {
//            tvCurCateName.setText("搜索 "+keyWord+" 的内容");
//            tvSortAll.setVisibility(View.GONE);
//            ly_sort.setVisibility(View.GONE);
        } else {
//            tvSortAll.setVisibility(View.VISIBLE);
//            ly_sort.setVisibility(View.VISIBLE);
        }
        ChildCategoryBean.DataBean bean = mAllCategoryBean.getData().get(mLeftTagSelectPos);
        if (bean != null) {
            setSortView(bean.getSortType());
            set3CategoryData(bean.getIsCuXiaoItem(), bean.getChildCategoryData());
        }
    }

    public void initCart() {
        /*if (!TextUtils.isEmpty(mShopId)) {
            shop_widgets_card.setShopId(mShopId);
            shop_widgets_card.getShopcarInfo();
            shop_widgets_card.queryStorePromotionTags();
            shop_widgets_card.getShopInfo();
            shop_widgets_card.setOnOnBusinessListener((ShopDetailBean.DataBean data) -> {
                //返回店铺信息
                setAcceptReservation(data);
            });
        }*/
    }

    private void setAcceptReservation(ShopDetailBean.DataBean data) {
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = data.getStoreCalendarVOList();
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean> effectiveTime = new ArrayList<>();
        if (null != storeCalendarVOList && storeCalendarVOList.size() > 0) {
            ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
            effectiveTime = storeCalendarVOListBean.getEffectiveTimeList();
        }
        //是否支持预定
        boolean isAcceptReservation = data.getBusinessState() == 1;
        long nowTime = data.getNowTime();
        boolean isBusinessHours = false;
        String beginTimeStr = "";
        if (isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()) {
            for (ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime) {
                String beginTime = businessTime.getBeginTime();
                //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                String endTime = businessTime.getEndTime();
                String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                String endHour = endTime.substring(0, endTime.indexOf(":"));
                String endMin = endTime.substring(endTime.indexOf(":") + 1, endTime.indexOf(":", endTime.indexOf(":") + 1));
                isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime, Integer.parseInt(beginHour)
                        , Integer.parseInt(beginMin), Integer.parseInt(endHour), Integer.parseInt(endMin));
                if (isBusinessHours) {
                    break;
                }
            }
            if (!isBusinessHours) {
                boolean isBeforeBusinessHours = false;
                for (ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime) {
                    String beginTime = businessTime.getBeginTime();
                    String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                    isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime, Integer.parseInt(beginHour)
                            , Integer.parseInt(beginMin));
                    if (isBeforeBusinessHours) {
                        beginTimeStr = beginTime.substring(0, beginTime.lastIndexOf(":"));
                        break;
                    }
                }
                //说明今天的时间段，都不在当前时间后面，那只有等明天了
                if (!isBeforeBusinessHours) {
                    String beginTime = effectiveTime.get(0).getBeginTime();
                    beginTimeStr = "明天" + beginTime.substring(0, beginTime.lastIndexOf(":"));
                }
            }
            support_reservation.setVisibility((isAcceptReservation && !isBusinessHours) ? View.VISIBLE : View.GONE);
            tv_support_time.setText("预定配送，" + beginTimeStr + "后开始配送");
        } else {
            support_reservation.setVisibility(View.GONE);
        }
    }

    /**
     * 查询店铺营销标签
     */
    public void queryStorePromotionTags(boolean showLoading) {
        if (showLoading) {
            DialogUtil.showYJGLoadingDialog(getContext());
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionGroup(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mCuXiaoData = result;
                    mAllCategoryBean = new ChildCategoryBean();
                    mAllCategoryBean.setData(new ArrayList<>());
                    mCurParentCatePos = 0;
                    mLeftTagSelectPos = 0;
                    mCurChildCatePos = -1;
                    if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
                    if (mpId != null) {
                        mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("推荐", true, "推荐", mpId));
                    }
                    if (keyWord != null) {
                        mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("搜索", true, "搜索", keyWord));
                    }
                    addCuXiaoCategory();
                    getRootCategoryWithNologin();
                    setStorePromotionTags(result.getData());
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        if (null != data && data.size() > 0) {
            for (HomeShopCouponsTagsBean.DataBean dataBean : data) {
                if (dataBean.getPromType() == 9) {
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        }
    }

    /**
     * 获取页面数据
     */
    public void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    setPeiSongInfo(restut.getData());
                    if (!isNewUi) {
                        setAcceptReservation(restut.getData());
                    }
                }, throwable -> {
                });
    }

    /**
     * 添加促销类目
     * todo：注意，这里的大分类 promotionIds 可能不准，如果有小分类的时候不可以直接使用，但是小分类的是没问题的，可以直接使用
     */
    private void addCuXiaoCategory() {
        boolean showCuXiao = mCuXiaoData != null && mCuXiaoData.getData() != null && mCuXiaoData.getData().size() > 0;
        if (!showCuXiao) return;
        //特价
        ArrayList<ChildCategoryBean.DataBean> mTeJiaTags = new ArrayList<>();
        //直降
        ArrayList<ChildCategoryBean.DataBean> mZhiJiangTags = new ArrayList<>();
        //折扣
        ArrayList<ChildCategoryBean.DataBean> mZheKouTags = new ArrayList<>();
        //满减
        ArrayList<ChildCategoryBean.DataBean> mManJianTags = new ArrayList<>();
        ArrayList<HomeShopCouponsTagsBean.DataBean> cuXiaoDataData = mCuXiaoData.getData();
        for (HomeShopCouponsTagsBean.DataBean bean : cuXiaoDataData) {
            if (bean.getPromType() == 1 && bean.getPromotionType() == 1) {
                mTeJiaTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 1 && bean.getPromotionType() == 8) {
                mZhiJiangTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 1 && bean.getPromotionType() == 7) {
                mZheKouTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 3 && bean.getPromotionType() == 1004) {
                ArrayList<HomeShopCouponsTagsBean.DataBean> promotionInfoSecExtList = bean.getPromotionInfoSecExtList();
                if (promotionInfoSecExtList != null && !promotionInfoSecExtList.isEmpty()) {
                    for (HomeShopCouponsTagsBean.DataBean manJianBean : promotionInfoSecExtList) {
                        mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(manJianBean.getDescription()) ? manJianBean.getIconText() : manJianBean.getDescription(), true, manJianBean.getRuleDesc(), manJianBean.getPromotionIds()));
                    }
                } else {
                    //这种情况是，满减里面promotionInfoSecExtList为null，即满减没有二级分类，id用的是promotionId（不是promotionIds）
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionId() + ""));
                }
            }
            if (bean.getPromType() == 2 && bean.getPromotionType() == 1002) {
                ArrayList<HomeShopCouponsTagsBean.DataBean> promotionInfoSecExtList = bean.getPromotionInfoSecExtList();
                if (promotionInfoSecExtList != null && !promotionInfoSecExtList.isEmpty()) {
                    for (HomeShopCouponsTagsBean.DataBean manJianBean : promotionInfoSecExtList) {
                        mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(manJianBean.getDescription()) ? manJianBean.getIconText() : manJianBean.getDescription(), true, manJianBean.getRuleDesc(), manJianBean.getPromotionIds()));
                    }
                } else {
                    //这种情况是，满减里面promotionInfoSecExtList为null，即满减没有二级分类，id用的是promotionId（不是promotionIds）
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionId() + ""));
                }
            }
        }
        if (!mTeJiaTags.isEmpty()) {
            if (mTeJiaTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mTeJiaTags.get(0);
                dataBean.setName("特价");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("特价", true, mTeJiaTags.get(0).getPromotionIds(), mTeJiaTags));
            }
        }
        if (!mZhiJiangTags.isEmpty()) {
            if (mZhiJiangTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mZhiJiangTags.get(0);
                dataBean.setName("直降");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("直降", true, mZhiJiangTags.get(0).getPromotionIds(), mZhiJiangTags));
            }
        }
        if (!mZheKouTags.isEmpty()) {
            if (mZheKouTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mZheKouTags.get(0);
                dataBean.setName("折扣");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("折扣", true, mZheKouTags.get(0).getPromotionIds(), mZheKouTags));
            }
        }
        if (!mManJianTags.isEmpty()) {
            if (mManJianTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mManJianTags.get(0);
                dataBean.setName("满减");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("满减", true, mManJianTags.get(0).getPromotionIds(), mManJianTags));
            }
        }
        mCuXiaoData = null;
    }

    /**
     * 查询左侧类目，这个实际上是获取跟类目id
     */
    public void getRootCategoryWithNologin() {
        if (null != productList) {
            addCart(productList);
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("platformId", "3");
        options.put("modeType", "1");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getRootCategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (null != mAllCategoryBean.getData() && !mAllCategoryBean.getData().isEmpty()) {
//                        tvCurCateName.setText(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName());
                        if ("推荐".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())) {
//                            top_cate.setVisibility(View.GONE);
                        } else {
//                            top_cate.setVisibility(View.VISIBLE);
                        }
                        if ("搜索".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())) {
//                            tvCurCateName.setText("搜索 "+keyWord+" 的内容");
//                            tvSortAll.setVisibility(View.GONE);
//                            ly_sort.setVisibility(View.GONE);
                        } else {
//                            tvSortAll.setVisibility(View.VISIBLE);
//                            ly_sort.setVisibility(View.VISIBLE);
                        }
                    }
                    if (null == result.getData()) {
                        setLeftCategoryData();
                    } else {
                        get2subCategory(result.getData().getId());
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 临时保存总的类型
     */
    private ArrayList<ChildCategoryBean.DataBean> mChildCategoryBean;

    /**
     * 获取1级类目
     *
     * @param id
     */
    @SuppressLint("CheckResult")
    private void get2subCategory(long id) {
        int cuXiaoNum = mAllCategoryBean.getData().size();
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mChildCategoryBean = result.getData();
                    for (int i = 0; i < result.getData().size(); i++) {
                        if ((result.getData().get(i).getId() + "").equals(navCategoryIds)) {
                            //类目选中的1级分类
                            mCurParentCatePos = i + cuXiaoNum;
                        }
                    }
                    if (cuXiaoNum >= 3) {//促销就超过3个了，直接显示左侧
                        if (null != mChildCategoryBean) {
                            for (ChildCategoryBean.DataBean item : mChildCategoryBean) {
                                mAllCategoryBean.getData().add(item);
                            }
                        }
                        setLeftCategoryData();
                    } else {
                        if (null != mChildCategoryBean && mChildCategoryBean.size() > 0) {
                            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                            mAllCategoryBean.getData().add(item);
                            get3subCategory(item.getId(), true);
                        } else {
                            setLeftCategoryData();
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 获取2级类目
     *
     * @param id
     */
    private void get3subCategory(long id, boolean checkNum) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (mAllCategoryBean.getData().size() < 3) {//没有加载完3个呢
                        mAllCategoryBean.getData().get(mAllCategoryBean.getData().size() - 1).setChildCategoryData(result.getData());
                        if (mChildCategoryBean.size() > 0) {
                            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                            mAllCategoryBean.getData().add(item);
                            get3subCategory(item.getId(), true);
                        } else {//总共不到3个，则直接显示
                            mChildCategoryBean = null;
                            setLeftCategoryData();
                        }
                    } else {
                        if (checkNum) {
                            mAllCategoryBean.getData().get(mAllCategoryBean.getData().size() - 1).setChildCategoryData(result.getData());
                            for (ChildCategoryBean.DataBean item : mChildCategoryBean) {
                                mAllCategoryBean.getData().add(item);
                            }
                            setLeftCategoryData();
                        } else {
                            ArrayList<ChildCategoryBean.DataBean> dataBeans = mAllCategoryBean.getData();
                            for (ChildCategoryBean.DataBean ite : dataBeans) {
                                if (ite.getId() == id) {
                                    ite.setChildCategoryData(result.getData());
                                    if (mChildCategoryBean.size() > 0) {
                                        ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                                        get3subCategory(item.getId(), false);
                                    } else {
                                        mChildCategoryBean = null;
                                        if (!mAutoLoadingMoreData) checkAutoLoadMoreData();
                                    }
                                    return;
                                }
                            }
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 设置三级类目数据
     *
     * @param data
     */
    private void set3CategoryData(boolean cuXiao, ArrayList<ChildCategoryBean.DataBean> data) {
        flAllKindHolder.setVisibility(View.GONE);
        if (null == data || data.size() == 0) {
            flKindHolder.setVisibility(View.GONE);
        } else {
            flKindHolder.setVisibility(View.VISIBLE);
            if (null == mHotWorkRecommendAdapter) {
                mHotWorkRecommendAdapter = new HotWorkRecommendIconAdapter(cuXiao, data);
                mCenterLayoutManager = new CenterLinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
                rcKind.setLayoutManager(mCenterLayoutManager);
                rcKind.setAdapter(mHotWorkRecommendAdapter);
                mHotWorkRecommendAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        switch (view.getId()) {
                            case R.id.ll_root:
                                if (mHotWorkRecommendAdapter.getKeyWorkPos() == i) {
                                    return;
                                }
                                mHotWorkRecommendAdapter.setKeyWorkPos(i);
                                mHotWorkRecommendAdapter.notifyDataSetChanged();
                                setBottomShopDataToCur2CatePos(i);
//                                if (mAllCategoryBean.getData().get(mLeftTagSelectPos).getIsCuXiaoItem()) {
//                                    String ruleDesc = mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData().get(i).getRuleDesc();
//                                    tvYouhuiMsg.setVisibility(View.VISIBLE);
//                                    if (!StringUtil.isEmpty(ruleDesc)) {
//                                        tvYouhuiMsg.setText(ruleDesc);
//                                    } else {
//                                        tvYouhuiMsg.setText(mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData().get(i).getName());
//                                    }
//                                } else {
                                tvYouhuiMsg.setVisibility(View.GONE);
//                                }
                                break;
                        }
                    }
                });
            } else {
                mHotWorkRecommendAdapter.resetData(cuXiao, data);
            }
            mHotWorkRecommendAdapter.setSelectPos(0);
            if (mHotWorkRecommendAdapter.getData().size() > 2) {
                ivOpen.setVisibility(View.VISIBLE);
            } else {
                ivOpen.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 底部商品滚动到指定二级分类条目这里
     *
     * @param pos
     */
    private void setBottomShopDataToCur2CatePos(int pos) {
        ArrayList<ChildCategoryBean.DataBean> childCategoryData = mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData();
        if (null == childCategoryData) return;
        ChildCategoryBean.DataBean bean = childCategoryData.get(pos);
        String cateId = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId() + "";
        List<MultiItemEntity> data = shopDataAdapter.getData();
        int shopSize = data.size();
        for (int i = 0; i < shopSize; i++) {
            MultiItemEntity itemEntity = data.get(i);
            if (itemEntity.getItemType() == 0) {
                if (!StringUtil.isEmpty(cateId) && cateId.equals(((GoodsSearchBean.ProductList) itemEntity).getCateId())) {//数据已经在页面上了，直接显示
                    mShopListLayoutManager.scrollToPositionWithOffset(i, 0);
                    return;
                }
            }
        }

        ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
        for (ChildCategoryBean.DataBean item : categoryBeanData) {
//                if (!item.isLoadDataFinish()) {
            item.reset();
            if (null != item.getChildCategoryData()) {
                ArrayList<ChildCategoryBean.DataBean> childData = item.getChildCategoryData();
                for (ChildCategoryBean.DataBean dataBean : childData) {
                    dataBean.reset();
                }
            }
//                }
        }
        //加载数据
        mCurParentCatePos = mLeftTagSelectPos;
        shopDataAdapter.setNewData(null);
        mCurChildCatePos = pos;
        getShopDataList(mAllCategoryBean.getData().get(mCurParentCatePos).getChildCategoryData().get(pos));

    }

    //记录当前分类总共有多少商品，用于计算是否加载完
    private int mCurCateTotalCount = 0;
    /**
     * 用于保存当前正在加载的类目 可以是大类也可以是小类
     */
    private ChildCategoryBean.DataBean mCurCateDataBean;
    /**
     * 用于保存当前大类的位置，和左侧选中的位置不是一个概念
     */
    private int mCurParentCatePos = 0;

    /**
     * 用于保存当前小类的位置，-1表示没有小类
     */
    private int mCurChildCatePos = -1;

    /**
     * 临时用于保存当前小类的位置，用于二级类目跳转
     */
    //private int tempCurChildCatePos = 0;

    /**
     * 搜索商品列表
     */
    private void getShopDataList(ChildCategoryBean.DataBean dataBean) {
        mCurCateDataBean = dataBean;
        if (dataBean.getIsCuXiaoItem() && !StringUtil.isEmpty(dataBean.getPromotionIds()) && dataBean.getPromotionIds().equals(mpId)) {
            //说明是推荐商品
            getMerchant(mpId);
            return;
        }
        if (dataBean.getIsCuXiaoItem() && !StringUtil.isEmpty(dataBean.getPromotionIds()) && dataBean.getPromotionIds().equals(keyWord)) {
            //说明是搜索商品
            getSearchList(dataBean);
            return;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("companyId", "2100001");
        map.put("coverProvinceIds", "");
        map.put("priceRange", "");
        map.put("pageNo", dataBean.getmCurPage());
        map.put("pageSize", 10);
        map.put("platformId", "3");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("isAllChannel", 1);
        if (dataBean.getIsCuXiaoItem()) {
            map.put("promotionIds", StringUtil.isEmpty(dataBean.getPromotionIds()) ? "" : dataBean.getPromotionIds());//
        } else {
            map.put("mCategoryIds", dataBean.getId() + "");//
        }

        //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
        //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
        switch (dataBean.getSortType()) {
            case 0:
                map.put("sortType", "10");
                break;
            case 1:
                map.put("sortType", "15");
                break;
            case 2:
                map.put("sortType", "13");
                break;
            case 3:
                map.put("sortType", "14");
                break;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    mCurCateTotalCount = searchResult.getTotalCount();
                    getShopPrice(searchResult.getProductList());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    // 搜索商品接口
    @SuppressLint("CheckResult")
    private void getSearchList(ChildCategoryBean.DataBean dataBean) {
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("companyId", "2100001");
        map.put("coverProvinceIds", "");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("priceRange", "");
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("pageNo", dataBean.getmCurPage());
        map.put("pageSize", 10);
        map.put("keyword", keyWord);
        map.put("sortType", "10");

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    mCurCateTotalCount = searchResult.getTotalCount() > 40 ? 40 : searchResult.getTotalCount();
                    getShopPrice(searchResult.getProductList());

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取商品信息
     *
     * @param goodsId
     */
    public void getMerchant(String goodsId) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService()
                .getMerchant(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodsSearchBean.ProductList> searchResult = new ArrayList<>();
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(result.getId());
                    productList.setTypeOfProduct(result.getTypeOfProduct());
                    productList.setExtField5(result.getExtField5());
                    productList.setName(result.getChineseName());
                    productList.setPicUrl(result.getMainPictureUrl());
                    productList.setMinPurchaserTurn(result.getMinPurchaserTurn());
                    productList.setMultiple(result.getMultiple());
                    productList.setMinPurchaseQty(result.getMinPurchaseQty());
                    searchResult.add(productList);
                    mCurCateTotalCount = 1;
                    getShopPrice(searchResult);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取价格失败
     */
    @Override
    protected void getShopPriceFail() {
        super.getShopPriceFail();
        DialogUtil.dismissYJGLoadingDialog();
        if (null != refreshLayout) refreshLayout.finishRefresh(false);
    }

    private LinearLayoutManager mShopListLayoutManager;
    private boolean mAutoLoadingMoreData = false;

    /**
     * 设置商品列表
     *
     * @param productList
     */
    @Override
    protected void setShopListData(List<GoodsSearchBean.ProductList> productList) {
        DialogUtil.dismissYJGLoadingDialog();
        refreshLayout.finishRefresh(true);
        for (GoodsSearchBean.ProductList item : productList) {
            ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
            item.setFatherCateId(dataBean.getIsCuXiaoItem() ? dataBean.getPromotionIds() : dataBean.getId() + "");
            if (mCurChildCatePos == -1) {
                item.setCateId("-1");
            } else {
                ChildCategoryBean.DataBean bean = mAllCategoryBean.getData().get(mCurParentCatePos).getChildCategoryData().get(mCurChildCatePos);
                item.setCateId(bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId() + "");
            }
        }
        if (mCurCateTotalCount <= mCurCateDataBean.getmCurPage() * mPageNum) {//这个类目数据加载完了
            mCurCateDataBean.setLoadDataFinish(true);
//            if (null == mCurCateDataBean.getProductList()) {
//                mCurCateDataBean.setProductList(productList);
//            } else {
//                mCurCateDataBean.getProductList().addAll(productList);
//            }
        } else {
            mCurCateDataBean.setLoadDataFinish(false);
//            if (null == mCurCateDataBean.getProductList()) {
//                mCurCateDataBean.setProductList(productList);
//            } else {
//                mCurCateDataBean.getProductList().addAll(productList);
//            }
            mCurCateDataBean.addCurPage();
        }
        if (null != cartListBean) {
            setGoodBuyNum(productList);
        }
        if (null == shopDataAdapter) {
            ArrayList<MultiItemEntity> temp = new ArrayList<>();
            temp.addAll(productList);
            shopDataAdapter = new ShopAllCateDataAdapter(mShopId, temp);
            mShopListLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
            rcRight.setLayoutManager(mShopListLayoutManager);
            rcRight.setAdapter(shopDataAdapter);
            rcRight.setOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    rcRightScrollYL = dy;
                    if (!mAutoLoadingMoreData) {
                        checkAutoLoadMoreData();
                    }
                    checkCurCategory();
                }
            });

            rcRight.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_UP://手指抬起
                            if (mHotWorkRecommendAdapter != null) {
                                mHotWorkRecommendAdapter.setHideImage(rcRightScrollYL > 0);
                                mHotWorkRecommendAdapter.notifyDataSetChanged();
                            }
                            break;
                    }
                    return false;
                }
            });


            shopDataAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    if (shopDataAdapter.getItem(i).getItemType() == 0) {
                        if (isNewUi && !hasTop) {
                            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(((GoodsSearchBean.ProductList) shopDataAdapter.getItem(i)).getMpId() + ""));
                        } else {
                            start(GoodsDetailFragment.newInstance(((GoodsSearchBean.ProductList) shopDataAdapter.getItem(i)).getMpId() + ""));
                        }
                    }
                }
            });
            shopDataAdapter.setEnableLoadMore(false);
            shopDataAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    MultiItemEntity itemEntity = (MultiItemEntity) baseQuickAdapter.getData().get(i);
                    switch (itemEntity.getItemType()) {
                        case 0:
                            GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) baseQuickAdapter.getData().get(i);
                            switch (view.getId()) {
                                case R.id.iv_plus:
                                case R.id.tv_more_guige:
                                case R.id.ll_min_pay:
                                    if ("2".equals(shopOpenState)) {
                                        ToastUtil.alertCenter(getActivity(), "本店休息中，欢迎营业时间再来选购!");
                                    } else {
                                        /*if (null != mParentFragment) mParentFragment.*/
                                        addCart(item);
                                    }
                                    break;
                                case R.id.iv_reduce:
                                    if (null == cartListBean) {
                                        return;
                                    }
                                    /*for (CartListBean.ProductList data : cartListBean) {
                                        if (data.getMpId() == item.getMpId()) {
                                            if (null != shop_widgets_card)
                                                shop_widgets_card.updateGoodsCount(data.getItemId(), data.getMpId(), data.getNum() - 1);
                                            break;
                                        }
                                    }*/
                                    for (CartListBean.ProductList data : cartListBean) {
                                        if (data.getMpId() == item.getMpId()) {

                                            int count = data.getNum() - 1;
                                            int currentNum = data.getNum();

                                            if (item != null && item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1) {
                                                if (currentNum <= item.getMinPurchaseQty()) {
                                                    count = 0;
                                                } else {
                                                    if (item.getMultiple() == 1) {
                                                        if (currentNum % item.getMinPurchaseQty() != 0) {
                                                            count = currentNum - currentNum % item.getMinPurchaseQty();
                                                        } else {
                                                            count = currentNum - item.getMinPurchaseQty();
                                                        }
                                                    } else {
                                                        count = currentNum - 1;
                                                    }
                                                }
                                            }

                                            updateGoodsCount(data.getItemId(), data.getMpId(), count);
                                            break;
                                        }
                                    }
                                    break;
                            }
                            break;
                        case 1:
                            ChildCategoryBean.DataBean bean = (ChildCategoryBean.DataBean) baseQuickAdapter.getData().get(i);
                            reloadDataBySortType(view, bean);
                            break;
                    }
                }
            });
            mAutoLoadingMoreData = false;
            checkAutoLoadMoreData();
        } else {
            mAutoLoadingMoreData = false;
            shopDataAdapter.addData(productList);
            checkAutoLoadMoreData();
        }
        rcRight.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (null != rcRight) rcRight.requestLayout();
            }
        }, 500);
    }

    /**
     * 重新加载数据
     *
     * @param view
     * @param bean
     */
    private void reloadDataBySortType(View view, ChildCategoryBean.DataBean bean) {
        switch (view.getId()) {
//            case R.id.tv_sort_all:
//                if (bean.getSortType() == 0) return;
//                bean.setmSortType(0);
//                break;
            case R.id.btn_very_fast_access:
                //TODO 极速达
                break;
            case R.id.btn_price:
                CategoryPopup.showPriceSort(requireContext(), sortLine, new CategoryPopup.PriceSortCallback() {
                    @Override
                    public void callback(int type, float low, float high) {

                    }
                });
//                if (bean.getSortType() == 2) {
//                    bean.setmSortType(3);
//                } else {
//                    bean.setmSortType(2);
//                }
                break;
            case R.id.tv_sort_sold:
                if (bean.getSortType() == 1) return;
                bean.setmSortType(1);
                break;

            case R.id.btn_screen:
//                CategoryPopup.showFilter(requireContext(), sortLine, new ArrayList<>());
                break;
        }
        shopDataAdapter.setNewData(null);
        reloadCurBottomAllData(bean);
    }

    /**
     * 检查左侧分类位置和顶部二级分类位置
     */
    private void checkCurCategory() {
        if (mShopListLayoutManager.findFirstVisibleItemPosition() < 0) return;
        MultiItemEntity entity = shopDataAdapter.getData().get(mShopListLayoutManager.findFirstVisibleItemPosition());
        if (entity.getItemType() != 0) {
            return;
        }
        GoodsSearchBean.ProductList productList = (GoodsSearchBean.ProductList) entity;
        String fatherCateId = productList.getFatherCateId();
        String cateId = productList.getCateId();
        ArrayList<ChildCategoryBean.DataBean> data = mAllCategoryBean.getData();
        int size = data.size();
        for (int i = 0; i < size; i++) {
            ChildCategoryBean.DataBean bean = data.get(i);
            String id = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId() + "";
            if (!StringUtil.isEmpty(id) && id.equals(fatherCateId) && mLeftTagSelectPos != i) {
                mLeftTagSelectPos = i;
                mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                setShopTopTitle();
                return;
            }
        }
        ArrayList<ChildCategoryBean.DataBean> childCategoryData = data.get(mLeftTagSelectPos).getChildCategoryData();
        if (null != childCategoryData) {
            int childSize = childCategoryData.size();
            for (int i = 0; i < childSize; i++) {
                ChildCategoryBean.DataBean bean = childCategoryData.get(i);
                String id = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId() + "";
                if (!StringUtil.isEmpty(id) && id.equals(cateId)) {
                    if (null != mHotWorkRecommendAdapter) {
                        mHotWorkRecommendAdapter.setSelectPos(i);
                        mCenterLayoutManager.smoothScrollToPosition(rcKind, new RecyclerView.State(), i);
                    }
                    return;
                }
            }
        }
    }

    /**
     * 自动加载下个类目或者下一页数据
     */
    private void checkAutoLoadMoreData() {
        if (null == shopDataAdapter || null == mShopListLayoutManager || mShopListLayoutManager.findFirstVisibleItemPosition() < 0)
            return;
        if (shopDataAdapter.getData().size() - mShopListLayoutManager.findFirstVisibleItemPosition() < 20) {
            mAutoLoadingMoreData = true;
            if (mCurCateDataBean.isLoadDataFinish()) {
                if (-1 == mCurChildCatePos) {//表示没有子类，这是个大类
                    if ((null != mChildCategoryBean && mCurParentCatePos == 2) || mCurParentCatePos == mAllCategoryBean.getData().size() - 1) {//全部加载完
                        mAutoLoadingMoreData = false;
                        loadOtherCategory();
                        return;
                    }
                    mCurParentCatePos++;
                    ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
                    shopDataAdapter.addData(dataBean);
                    getShopDataList(getCurRightDataId(dataBean));
                } else {//表示这个是个子类
                    ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
                    if (mCurChildCatePos == dataBean.getChildCategoryData().size() - 1) {//表示当前为最后一个小类，大类下所有小类均加载完了，因为是后加加，所以是减2
                        dataBean.setLoadDataFinish(true);
                        if ((null != mChildCategoryBean && mCurParentCatePos == 2) || mCurParentCatePos == mAllCategoryBean.getData().size() - 1) {//全部加载完
                            mAutoLoadingMoreData = false;
                            loadOtherCategory();
                            return;
                        }
                        mCurParentCatePos++;
                        ChildCategoryBean.DataBean nextData = mAllCategoryBean.getData().get(mCurParentCatePos);
                        shopDataAdapter.addData(nextData);
                        getShopDataList(getCurRightDataId(nextData));
                    } else {
                        mCurChildCatePos++;
                        getShopDataList(dataBean.getChildCategoryData().get(mCurChildCatePos));
                    }
                }
            } else {//加载下一页
                getShopDataList(mCurCateDataBean);
            }
        } else {
            loadOtherCategory();
        }
    }

    private boolean mLoadOtherCategory = false;

    /**
     *
     */
    private void loadOtherCategory() {
        if (mLoadOtherCategory) return;
        if (null != mChildCategoryBean && mChildCategoryBean.size() > 0) {
            mLoadOtherCategory = true;
            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
            get3subCategory(item.getId(), false);
        }
    }

    /**
     * 设置商品加入购物车数量
     */
    private void setGoodBuyNum(List<GoodsSearchBean.ProductList> data) {
        if (null == cartListBean) {
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
        } else {
            int size = cartListBean.size();
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
            for (int i = 0; i < size; i++) {
                CartListBean.ProductList cartItem = cartListBean.get(i);//购物车数据
                for (GoodsSearchBean.ProductList item : data) {
                    if (item.getMpId() == cartItem.getSeriesParentId()) {
                        item.setCartNum(item.getCartNum() + cartItem.getNum());
                    }
                }
            }
        }
    }

    private CategoryAdapter mLeftCategoryAdapter;

    /**
     * 设置左侧类目数据
     */
    private void setLeftCategoryData() {
        if (null == mAllCategoryBean.getData() || mAllCategoryBean.getData().size() == 0) return;
        linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        rcLeft.setLayoutManager(linearLayoutManager);
        mLeftCategoryAdapter = new CategoryAdapter(mAllCategoryBean.getData());
        mLeftCategoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                mLeftTagSelectPos = i;
                if (mHotWorkRecommendAdapter != null) {
                    mHotWorkRecommendAdapter.setHideImage(false);
                }
                rcRight.dispatchTouchEvent(MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, 0, 0, 0));
                ChildCategoryBean.DataBean dataBean = (ChildCategoryBean.DataBean) baseQuickAdapter.getItem(i);
                rightAllShopListScrollToPos(dataBean);
                mLeftCategoryAdapter.setLeftTagSelectPos(i);
                setShopTopTitle();
            }
        });


        rcLeft.setAdapter(mLeftCategoryAdapter);

        ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
        //mCurParentCatePos不为0，说明进来的时候，不是选中一级分类的第一项，这时候他的二级分类还没加载好，需要单独处理
        if (mCurParentCatePos != 0 || !StringUtil.isEmpty(childNavCategoryIds)) {
            getAppointRightDataId(dataBean);
            rollBackTop();
        } else {
            getShopDataList(getCurRightDataId(dataBean));
        }

        setShopTopTitle();
    }

    public void rollBackTop() {
        if (linearLayoutManager != null) {
            linearLayoutManager.scrollToPositionWithOffset(mCurParentCatePos, 0);
        }
    }

    private void getAppointRightDataId(ChildCategoryBean.DataBean dataBean) {
        get3subCategory(dataBean, dataBean.getId());
    }

    /**
     * 获取2级类目
     *
     * @param id
     */
    private void get3subCategory(ChildCategoryBean.DataBean dataBean, long id) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    dataBean.setChildCategoryData(result.getData());
                    if (result.getData() != null && result.getData().size() > 0) {
                        int tempCurChildCatePos = 0;
                        if (!StringUtil.isEmpty(childNavCategoryIds)) {
                            for (int i = 0; i < result.getData().size(); i++) {
                                if (childNavCategoryIds.equals(result.getData().get(i).getId() + "")) {
                                    tempCurChildCatePos = i;
                                }
                            }
                        }
                        getShopDataList(result.getData().get(tempCurChildCatePos));
                        mCurChildCatePos = tempCurChildCatePos;
                    } else {
                        //点击分类进来，没有2级分类，查询1级分类
                        getShopDataList(dataBean);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void rightAllShopListScrollToPos(ChildCategoryBean.DataBean dataBean) {
        List<MultiItemEntity> data = shopDataAdapter.getData();
        if (null == data || null == dataBean) return;
        int size = data.size();
        int pos = -1;
        String id = dataBean.getIsCuXiaoItem() ? dataBean.getPromotionIds() : dataBean.getId() + "";
        for (int i = 0; i < size; i++) {
            if (data.get(i).getItemType() == 0 && ((GoodsSearchBean.ProductList) data.get(i)).getFatherCateId().equals(id)) {
                pos = i;
                break;
            }
        }
        if (-1 != pos) {//说明右侧商品在列表中，跳转到指定位置即可
            mShopListLayoutManager.scrollToPositionWithOffset(pos, 0);
        } else {//说明右侧没有指定商品需要加载，需要把本地数据中未加载完的数据清空了
            ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
            for (ChildCategoryBean.DataBean item : categoryBeanData) {
//                if (!item.isLoadDataFinish()) {
                item.reset();
                if (null != item.getChildCategoryData()) {
                    ArrayList<ChildCategoryBean.DataBean> childCategoryData = item.getChildCategoryData();
                    for (ChildCategoryBean.DataBean bean : childCategoryData) {
                        bean.reset();
                    }
                }
//                }
            }
            //加载数据
            mCurParentCatePos = mLeftTagSelectPos;
            shopDataAdapter.setNewData(null);
            getShopDataList(getCurRightDataId(mAllCategoryBean.getData().get(mCurParentCatePos)));
        }
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void reloadCurBottomAllData(ChildCategoryBean.DataBean dataBean) {
        ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
        int num = categoryBeanData.size();
        int index = 0;
        for (int i = 0; i < num; i++) {
            if (dataBean == categoryBeanData.get(i)) {
                index = i;
                break;
            }
        }
        for (int i = index; i < num; i++) {
            ChildCategoryBean.DataBean item = categoryBeanData.get(i);
            item.reset();
            if (null != item.getChildCategoryData()) {
                ArrayList<ChildCategoryBean.DataBean> childCategoryData = item.getChildCategoryData();
                for (ChildCategoryBean.DataBean bean : childCategoryData) {
                    bean.reset();
                }
            }
        }
        if (null != dataBean.getChildCategoryData()) {
            ArrayList<ChildCategoryBean.DataBean> categoryData = dataBean.getChildCategoryData();
            for (ChildCategoryBean.DataBean ite : categoryData) {
                ite.setmSortType(dataBean.getSortType());
            }
        }
        mLeftTagSelectPos = index;
        mCurParentCatePos = index;
        mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
        //加载数据
        getShopDataList(getCurRightDataId(dataBean));
        setShopTopTitle();
    }

    private ChildCategoryBean.DataBean getCurRightDataId(ChildCategoryBean.DataBean dataBean) {
        if (null != dataBean.getChildCategoryData() && dataBean.getChildCategoryData().size() > 0) {
            mCurChildCatePos = 0;
            return dataBean.getChildCategoryData().get(0);
        } else {
            mCurChildCatePos = -1;
            return dataBean;
        }
    }

    /**
     * 设置排序view
     *
     * @param pos
     */
    private void setSortView(int pos) {
//        if(null==tvSortAll) return;
//        tvSortAll.setTextColor(Color.parseColor("#666666"));
//        tvSortAll.getPaint().setFakeBoldText(false);

        if (pos != 3) {
            btnVeryFastAccess.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
            btnVeryFastAccess.getPaint().setFakeBoldText(false);
            tvSortPrice.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
            tvSortPrice.getPaint().setFakeBoldText(false);
            tvSortSold.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
            tvSortSold.getPaint().setFakeBoldText(false);
//            tvScreen.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
//            tvScreen.getPaint().setFakeBoldText(false);
        }
//        ivSortPrice.setImageResource(R.mipmap.price_new_normal);
        cbPrice.setChecked(false);
        switch (pos) {
            case 0:
//                tvSortAll.setTextColor(Color.parseColor("#FF4050"));
                //tvSortAll.getPaint().setFakeBoldText(true);
                btnVeryFastAccess.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                btnVeryFastAccess.getPaint().setFakeBoldText(false);
                break;
            case 1:
                tvSortSold.getPaint().setFakeBoldText(true);
                tvSortSold.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                break;
            case 2:
                tvSortPrice.getPaint().setFakeBoldText(true);
//                ivSortPrice.setImageResource(R.mipmap.price_new_asc);
                cbPrice.setChecked(true);
                tvSortPrice.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                break;
            case 3:
                //tvSortPrice.getPaint().setFakeBoldText(true);
//                ivSortPrice.setImageResource(R.mipmap.price_new_desc);
                tvScreen.getPaint().setFakeBoldText(true);
                tvScreen.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                break;
        }
    }

    @OnClick({R.id.btn_very_fast_access, R.id.tv_sort_sold, R.id.btn_price, R.id.btn_screen, R.id.iv_open, R.id.fl_all_kind_holder, R.id.iv_close, R.id.iv_back, R.id.ly_search, R.id.go_to_home})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_open:
                if (null != mHotWorkRecommendAdapter)
                    showAllKindView(mHotWorkRecommendAdapter.getData());
                break;
            case R.id.iv_close:
                flAllKindHolder.setVisibility(View.GONE);
                break;
            case R.id.fl_all_kind_holder:
                break;
            case R.id.iv_back:
                pop();
                break;
            case R.id.ly_search:
                if (isNewUi) {
                    if (hasTop) {
                        start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true, true));
                    } else {
                        ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true, true));
                    }
                } else {
                    start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true, false));
                }
                break;
//            case R.id.tv_sort_all:
            case R.id.btn_very_fast_access:
            case R.id.tv_sort_sold:
            case R.id.btn_price:
            case R.id.btn_screen:
                ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mLeftTagSelectPos);
                reloadDataBySortType(view, dataBean);
                break;
            case R.id.go_to_home:
                start(ArrivalShopCmsFragment.getInstance(merchantId, Long.parseLong(mShopId)));
                break;
        }
    }

    /**
     * 展开显示所有二级分类
     *
     * @param data
     */
    private void showAllKindView(List<ChildCategoryBean.DataBean> data) {
        flAllKindHolder.setVisibility(View.VISIBLE);
        if (null == mAllHotWrokRecomendAdater) {
            rcAllKind.setLayoutManager(new GridLayoutManager(getContext(), 2));
            mAllHotWrokRecomendAdater = new AllHotWorkRecommendAdapter(false, data);
            mAllHotWrokRecomendAdater.setKeyWorkPos(mHotWorkRecommendAdapter.getKeyWorkPos());
            mAllHotWrokRecomendAdater.notifyDataSetChanged();
            rcAllKind.setAdapter(mAllHotWrokRecomendAdater);
            mAllHotWrokRecomendAdater.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                    switch (view.getId()) {
                        case R.id.tv_name:
                            if (mAllHotWrokRecomendAdater.getKeyWorkPos() == position) {
                                flAllKindHolder.setVisibility(View.GONE);
                                return;
                            }
                            mAllHotWrokRecomendAdater.setKeyWorkPos(position);
                            mAllHotWrokRecomendAdater.notifyDataSetChanged();
                            mHotWorkRecommendAdapter.setKeyWorkPos(position);
                            mHotWorkRecommendAdapter.notifyDataSetChanged();
                            setBottomShopDataToCur2CatePos(position);
//                            if (mAllCategoryBean.getData().get(mLeftTagSelectPos).getIsCuXiaoItem()) {
//                                if (!StringUtil.isEmpty(bean.getRuleDesc())) {
//                                    tvYouhuiMsg.setText(bean.getRuleDesc());
//                                } else {
//                                    tvYouhuiMsg.setText(bean.getName());
//                                }
//                            }
                            flAllKindHolder.setVisibility(View.GONE);
                            break;
                    }
                }
            });
        } else {
            mAllHotWrokRecomendAdater.resetData(false, data);
            mAllHotWrokRecomendAdater.setKeyWorkPos(mHotWorkRecommendAdapter.getKeyWorkPos());
            mAllHotWrokRecomendAdater.notifyDataSetChanged();
        }
    }

    private List<CartListBean.ProductList> cartListBean;

    /**
     * 获取购物车数据
     *
     * @param cartList
     */
    @Override
    public void onGetCartData(List<CartListBean.ProductList> cartList) {
        super.onGetCartData(cartList);
        onRestGoodData(cartList);
    }

    /**
     * 根据购物车重新设置商品列表加入购物车数量
     *
     * @param cartList
     */
    public void onRestGoodData(List<CartListBean.ProductList> cartList) {
        this.cartListBean = cartList;
        if (null != shopDataAdapter && null != shopDataAdapter.getData()) {
            List<MultiItemEntity> data = shopDataAdapter.getData();
            ArrayList<Integer> list = new ArrayList<>();
            for (MultiItemEntity item : data) {
                if (item.getItemType() == 0) {
                    GoodsSearchBean.ProductList product = (GoodsSearchBean.ProductList) item;
                    list.add(product.getCartNum());
                    product.setCartNum(0);
                } else {
                    list.add(-1);
                }
            }
            ArrayList<Integer> notifyPos = new ArrayList<>();
            if (null == this.cartListBean) {
                int size = list.size();
                for (int i = 0; i < size; i++) {
                    if (list.get(i) > 0) {
                        notifyPos.add(i);
                    }
                }
            } else {
                int num = data.size();
                int size = cartListBean.size();
                for (int m = 0; m < num; m++) {
                    MultiItemEntity entity = data.get(m);
                    if (entity.getItemType() == 0) {
                        GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) entity;
                        for (int i = 0; i < size; i++) {
                            CartListBean.ProductList cartItem = cartListBean.get(i);//购物车数据
                            if (item.getMpId() == cartItem.getSeriesParentId()) {
                                item.setCartNum(item.getCartNum() + cartItem.getNum());
                            }
                        }
                        if (item.getCartNum() != list.get(m)) {
                            notifyPos.add(m);
                        }
                    }
                }
            }
            for (Integer pos : notifyPos) {
                shopDataAdapter.notifyItemChanged(pos);
            }
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        queryStorePromotionTags(false);
        getShopcarInfo();
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {

    }
}
