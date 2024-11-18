package com.yijiago.ecstore.globalshop.fragment;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.makeramen.roundedimageview.RoundedImageView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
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
import com.yijiago.ecstore.event.RefreshCollectionGoodsInfo;
import com.yijiago.ecstore.event.RefreshCollectionInfo;
import com.yijiago.ecstore.globalshop.adapter.GlobalCouponsItemAdapter;
import com.yijiago.ecstore.globalshop.dialog.NewGlobalShopDetailDialog;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.PlatformCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsEvaluateFragment;
import com.yijiago.ecstore.platform.home.bean.MinPurchaseQtyBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.search.adapter.GridGoodsAdapter;
import com.yijiago.ecstore.platform.search.adapter.LinearGoodsAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.platform.search.widget.SortPop;
import com.yijiago.ecstore.popup.PeriodCouponPop;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.BindViews;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

/**
 * 全球购店铺首页home
 */
@SuppressLint("CheckResult")
public class GlobalShopHomeSubGoodsFragment extends BaseFragment {

    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    /**
     * 头部信息
     */
    @BindView(R.id.iv_shop_logo)
    RoundedImageView ivShopLogo;
    /**
     * 店铺名
     */
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    /**
     * 关注数
     */
    @BindView(R.id.tv_follow_num)
    TextView tvFollowNum;
    /**
     * 收藏
     */
    @BindView(R.id.iv_collection)
    ImageView ivCollection;
    @BindView(R.id.tv_collection_text)
    TextView tvCollectionText;

    /**
     * 判断是否已经收藏
     */
    private int mIsCollectShop;

    /**
     * 综合筛选
     */
    @BindViews({R.id.tv_sort_all, R.id.tv_sales_volume, R.id.tv_price})
    List<TextView> sortViewList;

    @BindView(R.id.iv_sort_all)
    ImageView ivSortAll;

    @BindView(R.id.ll_sort_all)
    LinearLayout llSortAll;

    //商品总数
    private int mTotalCount = 0;

    /**
     * 筛选价格箭头
     */
    @BindViews({R.id.iv_filter_up, R.id.iv_filter_down})
    List<ImageView> ivFilterArrow;

    /**
     * 切换视图
     */
    @BindView(R.id.iv_switch_show)
    ImageView ivSwitchShow;

    @BindView(R.id.ll_coupon)
    LinearLayout ll_coupon;
    @BindView(R.id.rv_coupons)
    RecyclerView rv_coupons;

    private LinearGoodsAdapter linearGoodsAdapter;
    private GridGoodsAdapter gridGoodsAdapter;
    private LinearLayoutManager linearLayoutManager;
    private StaggeredGridLayoutManager gridLayoutManager;

    @BindView(R.id.rv_label)
    RecyclerView rv_label;

    @BindView(R.id.tv_detail_title)
    TextView tv_detail_title;
    @BindView(R.id.tv_detail)
    TextView tv_detail;
    @BindView(R.id.more_detail)
    ImageView more_detail;
    @BindView(R.id.ll_shop_guide)
    LinearLayout ll_shop_guide;
    @BindView(R.id.ll_header)
    LinearLayout ll_header;

    LabelItemAdapter labelItemAdapter;

    /**
     * 店铺id
     */
    private String mStoreId = "";

    /**
     * 页数
     */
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

    private final static String EXTRA_KEY_STORE_ID = "extra_key_store_id";

    private SupportFragment mParentFragment;

    /**
     * 价格筛选箭头的判断
     */
    private boolean sortPrice = false;

    /**
     * 综合排序弹框
     */
    private SortPop sortPop;

    public GlobalShopHomeSubGoodsFragment setParentFragment(SupportFragment fragment) {
        this.mParentFragment = fragment;
        return this;
    }

    public static GlobalShopHomeSubGoodsFragment newInstance(String mStoreId) {
        GlobalShopHomeSubGoodsFragment fragment = new GlobalShopHomeSubGoodsFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_global_home_sub_goods;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);
        if (getArguments() != null) {
            mStoreId = getArguments().getString(EXTRA_KEY_STORE_ID);
        }
        initRecycleView();
        initPop();
        getGoodsListInfo();
        getStoreInfo();
        getCollectedState(false,false);
        getCoupon();

        labelItemAdapter = new LabelItemAdapter(null);
        rv_label.setAdapter(labelItemAdapter);
    }

    /**
     * 初始化RecycleView
     */
    private void initRecycleView() {
        refreshLayout.setEnableRefresh(true);

        //列表视图
        linearLayoutManager = new LinearLayoutManager(getContext());
        linearGoodsAdapter = new LinearGoodsAdapter(null,false);
        linearGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_SHOP_NO_GOODS));
        linearGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());
        linearGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo();
        });
        linearGoodsAdapter.setGoodsCallback(new IGoodsCallback() {
            @Override
            public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
                //进入详情页
                if (data != null && mParentFragment != null) {
                    mParentFragment.start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                }
            }

            @Override
            public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
                //加入购物车
                AccountHelper.getInstance().doLoginIfNeed(GlobalShopHomeSubGoodsFragment.this, (currentFragment) -> {
                    if (data != null) {
                        if (data.getTypeOfProduct() == 0) {
                            // 单规格商品直接加入购物车
                            int num = 1;
                            if(data.getMinPurchaseQty() > 1 && data.getMinPurchaserTurn() == 1){
                                getShopcarInfo(String.valueOf(data.getMpId()), data.getMinPurchaseQty()
                                        , data.getMinPurchaserTurn(), data.getMultiple());
                                return;
                            }
                            addCart(String.valueOf(data.getMpId()), num);
                        } else {
                            // 多规格则进入商品详情页
                            mParentFragment.start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                        }
                    }
                });
            }

            @Override
            public void goToShopDetail(GoodsSearchBean.ProductList data) {

            }
        });


        //表格视图
        int screenWidth = ScreenUtils.getScreenWidth();
        int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
        gridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        gridGoodsAdapter = new GridGoodsAdapter(null, itemWidth, true);
        gridGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_SHOP_NO_GOODS));
        gridGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());
        gridGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo();
        });
        rvContainer.setLayoutManager(gridLayoutManager);
        rvContainer.setAdapter(gridGoodsAdapter);
        gridGoodsAdapter.setGoodsCallback(new IGoodsCallback() {
            @Override
            public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
                //进入详情页
                if (data != null && mParentFragment != null) {
                    mParentFragment.start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                }
            }

            @Override
            public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
                //加入购物车
                AccountHelper.getInstance().doLoginIfNeed(GlobalShopHomeSubGoodsFragment.this, (currentFragment) -> {
                    if (data != null) {
                        if (data.getTypeOfProduct() == 0) {
                            // 单规格商品直接加入购物车
                            int num = 1;
                            if(data.getMinPurchaseQty() > 1 && data.getMinPurchaserTurn() == 1){
                                getShopcarInfo(String.valueOf(data.getMpId()), data.getMinPurchaseQty()
                                        , data.getMinPurchaserTurn(), data.getMultiple());
                                return;
                            }
                            addCart(String.valueOf(data.getMpId()), num);
                        } else {
                            // 多规格则进入商品详情页
                            mParentFragment.start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                        }
                    }
                });
            }

            @Override
            public void goToShopDetail(GoodsSearchBean.ProductList data) {
            }
        });
    }

    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    protected void getShopcarInfo(String mpId, int minPurchaseQty, int minPurchaserTurn, int multiple) {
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
        RetrofitClient.getInstance()
                .getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    int cartNum = 0;
                    int size = result.getMerchantList().get(0).getProductGroups().size();
                    for (int i = 0; i < size; i++) {
                        cartList.addAll(result.getMerchantList().get(0).getProductGroups().get(i).getProductList());
                    }
                    for (CartListBean.ProductList data : cartList) {
                        if (data.getMpId() == Long.parseLong(mpId)) {
                            cartNum = data.getNum();
                        }
                    }

                    int num = 1;
                    if(cartNum < minPurchaseQty){
                        //num = data.getMinPurchaseQty();
                        //补全
                        num = minPurchaseQty - cartNum;
                    }else {
                        if(multiple == 1){
                            if(cartNum % minPurchaseQty != 0){
                                num = minPurchaseQty - cartNum % minPurchaseQty;
                            }else {
                                num = minPurchaseQty;
                            }
                        }else {
                            num = 1;
                        }
                    }

                    addCart(mpId, num);
                }, throwable -> {
                    addCart(mpId, minPurchaseQty);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @OnClick({R.id.ll_sort_all, R.id.ll_sales_volume, R.id.ll_price, R.id.iv_switch_show,R.id.iv_shop_logo,R.id.ll_head_info,
            R.id.iv_collection,R.id.tv_collection_text, R.id.ll_share, R.id.ll_coupon, R.id.rl_more_detail})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.ll_sort_all:
                //综合
                showPop();
                break;

            case R.id.ll_sales_volume:
                //销量
                sortType = "15";
                sortPop.setCurType(sortType); //重置综合的选中
                onRefresh();
                changeSortUI(1, "");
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
                changeSortUI(2, "");
                onRefresh();
                break;

            case R.id.iv_switch_show:
                //切换视图
                changePreView();
                break;
            case R.id.iv_shop_logo:
            case R.id.ll_head_info:
                //头部店铺详情信息
                showShopDetailDialog();
                break;
            case R.id.iv_collection:
            case R.id.tv_collection_text:
                // 头部收藏
                changeCollectionState();
                break;
            case R.id.ll_share:
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                        getShareInfo();
                    } else {
                        getPlaybillBitmap();
                    }
                });
                break;
            case R.id.ll_coupon:
                //showCouponList(couponsBeans);
                break;
            case R.id.rl_more_detail:
                defaultNoExpand();
                break;
        }
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo() {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        GroupHomeFragment.setShareCode(shareInfoBean);
                        getPlaybillBitmap();
                    }
                });
    }

    private void getPlaybillBitmap() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("path", "pages/shopHome/pages/putongStore/index/index");
        options.put("scene", GroupHomeFragment.getShareCode() + "," + mStoreId);
        options.put("storeName", storeName);
        options.put("storeLogo", storeLogo);
        options.put("storeUrl", storeUrl);
        RetrofitClient.getInstance().getNewApiService()
                .getStorePosterShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    playbillBitmap = decodedByte;
                    showShare();
                    //showPlaybillPopup();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 分享弹窗
     */
    private ShareNavPopup mShareNavPopup;//分享弹窗
    private void showShare() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }

        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        mShareNavPopup.setSharedImageURL(storeUrl);
        mShareNavPopup.setSharedTitle(storeName);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GLOBAL_HOME_ACTIVE, mStoreId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }

    String storeUrl;
    String storeLogo;
    String storeName;
    //海报图片bitmap
    Bitmap playbillBitmap;
    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {

                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.iv_close, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();

        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (playbillBitmap != null) {
            billPic.setImageBitmap(playbillBitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {

            Dexter.withActivity(getActivity())
                    .withPermissions(
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                    .withListener(new BaseMultiplePermissionsListener() {
                        @Override
                        public void onPermissionsChecked(MultiplePermissionsReport report) {
                            super.onPermissionsChecked(report);
                            if (report.areAllPermissionsGranted()) {
                                final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

                                playbillLy.setDrawingCacheEnabled(true);
                                playbillLy.buildDrawingCache();

                                Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
                                playbillLy.setDrawingCacheEnabled(false);

                                GetBitmapUtil.saveImageToGallery(bitmap);

                                ToastUtil.alert(getContext(), "保存到相册成功");

                                quickPopup.dismiss();
                            }
                        }
                    })
                    .check();

        });
    }

    /**
     * 显示综合排序弹窗
     */
    private void showPop() {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(llSortAll);
        ObjectAnimator.ofFloat(ivSortAll, "rotation", 0f, 180f).setDuration(400).start();
    }

    /**
     * 初始化综合排序弹框
     */
    private void initPop() {
        sortPop = new SortPop(getContext());
        sortPop.setAlignBackground(true);
        sortPop.setCurType(sortType);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    GoodsSearchBean.SortByList result = (GoodsSearchBean.SortByList) item;
                    String sortTypeCode = result.getSortTypeCode();
                    if (!TextUtils.isEmpty(sortTypeCode) && !sortType.equals(sortTypeCode)) {
                        sortType = sortTypeCode;
                        onRefresh();
                        sortPop.setCurType(sortType);
                        changeSortUI(0, result.getSortTypeDesc());
                    }
                }
                sortPop.dismiss();
            }
        });
        sortPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                ObjectAnimator.ofFloat(ivSortAll, "rotation", 180f, 0f).setDuration(400).start();
            }
        });
    }

    /**
     * 改变筛选类型的UI
     */
    private void changeSortUI(int position, String firstDesc) {
        for (int i = 0; i < sortViewList.size(); i++) {
            if (position == i) {
                sortViewList.get(i).setTextColor(Color.parseColor("#333333"));
                sortViewList.get(i).getPaint().setFakeBoldText(true);
            } else {
                sortViewList.get(i).setTextColor(Color.parseColor("#666666"));
                sortViewList.get(i).getPaint().setFakeBoldText(false);
            }

            if (position == 0) {
                sortViewList.get(0).setText(firstDesc);
            } else {
                sortViewList.get(0).setText("综合");
            }
        }

        if (position < 2) {
            changeFilterArrow(-1);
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
     * 切换视图
     */
    private void changePreView() {
        if (rvContainer.getAdapter() == gridGoodsAdapter) {
            ivSwitchShow.setImageResource(R.mipmap.icon_linear);
            rvContainer.setLayoutManager(linearLayoutManager);
            rvContainer.setAdapter(linearGoodsAdapter);
            linearGoodsAdapter.setNewData(gridGoodsAdapter.getData());
        } else {
            ivSwitchShow.setImageResource(R.mipmap.grid_item_icon);
            rvContainer.setLayoutManager(gridLayoutManager);
            rvContainer.setAdapter(gridGoodsAdapter);
            gridGoodsAdapter.setNewData(linearGoodsAdapter.getData());
        }
    }

    /**
     * 获取商品列表信息
     */
    private void getGoodsListInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mStoreId);
        map.put("pageNo", page);
        map.put("pageSize", 10);
        map.put("platformId", SysGlobal.PLATFORM_3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("isAllChannel", 1);
        if (!TextUtils.isEmpty(sortType)) {
            map.put("sortType", sortType);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    if (searchResult != null) {
                        if (sortPop != null) {
                            sortPop.setData(getMyList(searchResult.getSortByList()));
                        }
                        getPriceList(searchResult.getProductList());
                        mTotalCount = searchResult.getTotalCount();
                        if(!searchResult.getProductList().isEmpty()){
                            storeUrl = searchResult.getProductList().get(0).getPicUrl();
                        } else {
                            defaultNoExpand();
                            more_detail.setVisibility(View.GONE);
                            ll_header.setVisibility(View.GONE);
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    private List<GoodsSearchBean.SortByList> getMyList(List<GoodsSearchBean.SortByList> sortByList) {
        List<GoodsSearchBean.SortByList> resultList = new ArrayList<>();
        GoodsSearchBean.SortByList sortByList1 = null;
        GoodsSearchBean.SortByList sortByList2 = null;
        GoodsSearchBean.SortByList sortByList3 = null;
        for (int i = 0; i < sortByList.size(); i++) {
            if (sortByList.get(i).getSortTypeCode().equals("10")) {
                sortByList1 = sortByList.get(i);
                sortByList1.setSortTypeDesc("综合排序");
            }
            if (sortByList.get(i).getSortTypeCode().equals("12")) {
                sortByList2 = sortByList.get(i);
                sortByList2.setSortTypeDesc("新品上架");
            }
            if (sortByList.get(i).getSortTypeCode().equals("16")) {
                sortByList3 = sortByList.get(i);
                sortByList3.setSortTypeDesc("评价从高到低");
            }
        }
        resultList.add(sortByList1);
        resultList.add(sortByList2);
        resultList.add(sortByList3);
        return resultList;
    }


    /**
     * 通过id获取价格相关
     */
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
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
                                product.setSelfCommissionAmount(price.getSelfCommissionAmount());
                                product.setStockNum(price.getStockNum());
                                product.setCommissionAmount(price.getCommissionAmount());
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
                    bindGoodsListInfo(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 绑定商品列表信息
     */
    private void bindGoodsListInfo(List<GoodsSearchBean.ProductList> itemList) {
        if (page == 1) {
            if (rvContainer.getAdapter() == gridGoodsAdapter) {
                //表格
                gridGoodsAdapter.setNewData(itemList);
            } else {
                linearGoodsAdapter.setNewData(itemList);
            }
        } else {
            if (rvContainer.getAdapter() == gridGoodsAdapter) {
                //表格
                gridGoodsAdapter.loadMoreComplete();
                gridGoodsAdapter.addData(itemList);
            } else {
                linearGoodsAdapter.loadMoreComplete();
                linearGoodsAdapter.addData(itemList);
            }
        }
        checkNoMoreData();
        page++;
        bindEmptyView();
    }

    private void checkNoMoreData() {
        if (page * 10 >= mTotalCount) {
            if (rvContainer.getAdapter() == gridGoodsAdapter) {
                gridGoodsAdapter.loadMoreEnd();
            }else {
                linearGoodsAdapter.loadMoreEnd();
            }
        } else {
            if (rvContainer.getAdapter() == gridGoodsAdapter) {
                gridGoodsAdapter.setEnableLoadMore(true);
            }else {
                linearGoodsAdapter.setEnableLoadMore(true);
            }
        }
    }

    /**
     * 设置空数据状态布局
     */
    private void bindEmptyView() {
//        if (mAdapter.getEmptyView() == null) {
//            YJGEmptyView emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT);
//            mAdapter.setEmptyView(emptyView);
//        }
    }

    /**
     * 加入购物车
     */
    public void addCart(String mapId, int num) {
        showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mapId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getCode() == 0) {
                        ToastUtil.alertCenter(getContext(), "添加成功");
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

//    public static String geFileFromAssetsForAS(Context context, String fileName) {
//        if (context == null || TextUtils.isEmpty(fileName)) {
//            return null;
//        }
//
//        StringBuilder s = new StringBuilder("");
//        try {
//            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
//            BufferedReader br = new BufferedReader(in);
//            String line;
//            while ((line = br.readLine()) != null) {
//                s.append(line);
//            }
//            return s.toString();
//        } catch (IOException e) {
//            e.printStackTrace();
//            return null;
//        }
//    }


    public void onRefresh() {
        page = 1;
        getGoodsListInfo();
    }

//    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
//        return new RecyclerView.OnScrollListener() {
//
//            int totalDy = 0;
//            int bannerHeight = ScreenUtil.dp2px(240);
//            int screenHeight = ScreenUtil.getDisplayHeight();
//
//            @Override
//            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
//                super.onScrollStateChanged(recyclerView, newState);
//            }
//
//            @Override
//            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
//                super.onScrolled(recyclerView, dx, dy);
//
//                totalDy = Math.max(0, totalDy + dy);
//                // 搜索栏渐变
//                float alpha = Math.max(0f, Math.min(1f, (float) totalDy / bannerHeight));
//
//                Timber.d("Dy: %d - ScrollY：%d", dy, totalDy);
//            }
//        };
//    }

    /**
     * 获取头部店铺信息
     * 2106150000000155
     */
    private void getStoreInfo() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mStoreId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    bindStoreInfo(restut);
                }, throwable -> {
                    hideLoading();
                });
    }

    List<String> labels = new ArrayList<>();
    class LabelItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public LabelItemAdapter(@Nullable List<String> data) {
            super(R.layout.global_header_label, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {

            helper.setText(R.id.tv_label, item);
        }
    }

    /**
     * 绑定店铺信息
     */
    private ShopDetailBean.DataBean mCurShopDataBean;

    public void bindStoreInfo(ShopDetailBean bean) {
        if (bean == null || bean.getData() == null) {
            return;
        }
        mCurShopDataBean = bean.getData();
        Glide.with(getContext()).load(bean.getData().getLogoUrl()).into(ivShopLogo);
        storeLogo = bean.getData().getLogoUrl();
        tvShopName.setText(bean.getData().getOrgName());
        storeName = bean.getData().getOrgName();
        tvFollowNum.setText("收藏人数 "+bean.getData().getFavoriteNum());

        String[] tags = bean.getData().getTags();
        String shopGuideTitle = bean.getData().getShopGuideTitle();
        String shopGuideContent = bean.getData().getShopGuideContent();

        if(tags == null || tags.length == 0){
            rv_label.setVisibility(View.GONE);
        }else {
            tvFollowNum.setVisibility(View.GONE);
            List<String> labels = new ArrayList<>();
            labels = Arrays.asList(tags);
            labelItemAdapter.setNewData(labels);
        }
        if(!StringUtil.isEmpty(shopGuideTitle)){
            tv_detail_title.setText(shopGuideTitle);
        }
        if(!StringUtil.isEmpty(shopGuideContent)){
            tv_detail.setText(shopGuideContent);
        }
        if(!StringUtil.isEmpty(shopGuideTitle) || !StringUtil.isEmpty(shopGuideContent)){
            ll_shop_guide.setVisibility(View.VISIBLE);
        }
    }

    private NewGlobalShopDetailDialog detailDialog;

    private void showShopDetailDialog() {
        if (detailDialog == null) {
            detailDialog = new NewGlobalShopDetailDialog((BaseFragment) getParentFragment(), getContext(), mStoreId);
        }
        detailDialog.setData(mCurShopDataBean);
        detailDialog.setGlobalShopCallBack(new NewGlobalShopDetailDialog.GlobalShopCallBack() {
            @Override
            public void onCallBack() {
                //查看资质
            }
        });
        if (!detailDialog.isShowing()) {
            detailDialog.show();
        }
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState(boolean change,boolean event) {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryShopFavorite(mStoreId, "3", "3", "2100001", "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollectionText.setText("收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.color_666666));
                        ivCollection.setImageResource(R.mipmap.no_collection_icon);
                        if(change)updateFavoriteNum(false);
                    } else {
                        tvCollectionText.setText("已收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.card_red_color));
                        ivCollection.setImageResource(R.mipmap.ic_already_collection);
                        if(change)updateFavoriteNum(true);
                    }
                    if(event)EventBus.getDefault().post(new RefreshCollectionInfo());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 更新关注数
     */
    private void updateFavoriteNum(boolean isType) {
        try {
            if (!isDestroyed && tvFollowNum != null) {
                if (mCurShopDataBean != null) {
                    int favoriteNum = mCurShopDataBean.getFavoriteNum();
                    if (isType) {
                        favoriteNum = favoriteNum + 1;
                    } else {
                        if (favoriteNum > 0) {
                            favoriteNum = favoriteNum - 1;
                        }
                    }
                    mCurShopDataBean.setFavoriteNum(favoriteNum);
                    tvFollowNum.setText("收藏人数 "+favoriteNum);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .addShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true,true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            //删除收藏状态
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true,true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }

    /**
     * 刷新收藏
     *
     * @param event
     */
    @Subscribe
    public void refreshCollection(RefreshCollectionGoodsInfo event) {
        getCollectedState(true,false);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    List<CouponBean> couponsBeans = new ArrayList<>();
    ArrayList<CouponItemBean> couponItemData = new ArrayList<>();
    private void getCoupon() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreCouponThemeList(mStoreId, "2100001")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    couponsBeans = result.listObj;
                    if(couponsBeans.isEmpty()){
                        ll_coupon.setVisibility(View.GONE);
                    }else {
                        ll_coupon.setVisibility(View.VISIBLE);
                        if (couponsBeans.size() > 3) {
                            couponsBeans = couponsBeans.subList(0, 3);
                        }
                        //rv_coupons.setAdapter(new GlobalCouponsItemAdapter(couponsBeans));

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

                        PlatformCouponsAdapter mPlatformCouponsAdapter = new PlatformCouponsAdapter(couponItemData);
                        mPlatformCouponsAdapter.setHiddenAmount(true);
                        rv_coupons.setAdapter(mPlatformCouponsAdapter);
                        mPlatformCouponsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                            @Override
                            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                switch (view.getId()) {
                                    case R.id.ly_right_bg:
                                        AccountHelper.getInstance().doLoginIfNeed(GlobalShopHomeSubGoodsFragment.this, (currentFragment) -> {
                                            CouponItemBean item = mPlatformCouponsAdapter.getData().get(i);
                                            getCoupon(item);
                                        });
                                        break;
                                }
                            }
                        });

                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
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
            couponPop = new PeriodCouponPop(this, couponsBeanList);
        }
        couponPop.showPopupWindow();
    }

    boolean isShowExpand = true;
    private void defaultNoExpand() {
        if (isShowExpand) {
            tv_detail.setMaxLines(100);
            more_detail.setImageResource(R.mipmap.ic_shop_up);
        } else {
            tv_detail.setMaxLines(1);
            more_detail.setImageResource(R.mipmap.ic_shop_down);
        }
        isShowExpand = !isShowExpand;
    }
}
