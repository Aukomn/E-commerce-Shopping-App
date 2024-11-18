package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.material.appbar.AppBarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.adapter.GoodSearchAdapter;
import com.yijiago.ecstore.group.adapter.GoodSearchNewAdapter;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.LimitNumBean;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.bean.SelectionInfo;
import com.yijiago.ecstore.platform.goods.bean.ShareMoneyBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.popup.PeriodCatePopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.refresh.DefaultRefreshFooter;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.BindViews;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;


/**
 * ClassName: GroupHomeSearchResultFragment
 * Description: 团期全部商品搜索结果页
 *
 * 页面接口：
 * 1、联盛团搜索页头部信息 hermes-web/api/communityGroupon/getById
 * 2、获取分享信息 api/share/shareInfo
 * 3、获取搜索结果 search/rest/searchList
 * 4、购物车_列表查询 api/cart/list
 * 5、商品详情价格 api/realTime/getPriceStockList
 * 6、获取分享赚钱 /hermes-web/api/communityGroupon/getProductCommission
 * 7、购物车_购物车数量 api/cart/count
 * 8、联盛团团期分享图片 /api/sharePosters/getGroupServiceShare
 *
 * 页面布局结构：
 * 1、RecyclerView
 */
public class PeriodAllSearchResultFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {
    @BindView(R.id.et_keyword_2)
    EditText etKeyword2;

    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.ll_merge)
    LinearLayout llMerge;

    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindViews({R.id.iv_filter_up, R.id.iv_filter_down})
    List<ImageView> ivFilterDown;

    @BindViews({R.id.tv_merge, R.id.tv_sales_volume, R.id.tv_price})
    List<TextView> sortViewList;

    @BindView(R.id.ll_cate)
    LinearLayout ll_cate;

    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_PROMOTION_IDS = "promotionIds";

    private String mKeyword;
    private String mPromotionIds;

    private int page = 1;
    private String sortType = "";
    private GoodSearchNewAdapter mGoodsAdapter;

    private boolean sortPrice = false;
    PeriodCatePopup periodCatePopup;
    /**
     * 筛选tab id
     */
    private String navCategoryIds;

    public static PeriodAllSearchResultFragment newInstance(String keyword, String promotionIds) {
        PeriodAllSearchResultFragment fragment = new PeriodAllSearchResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_PROMOTION_IDS, promotionIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.period_all_search_result;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mKeyword = getArguments().getString(EXTRA_KEY_WORD);
            mPromotionIds = getArguments().getString(EXTRA_PROMOTION_IDS);
        }
        if (!TextUtils.isEmpty(mKeyword)) {
            etKeyword2.setText(mKeyword);
        }
        initRecyclerView();
        etKeyword2.setOnEditorActionListener(actionListener);
        getSearchGoodsList(true, false);
        getCartCount();
    }

    /**
     * 初始化recycler
     */
    private void initRecyclerView() {
        refreshLayout.setOnLoadMoreListener(this);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setRefreshFooter(new DefaultRefreshFooter(getContext()));

        rvContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        rvContainer.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        mGoodsAdapter = new GoodSearchNewAdapter(getContext(), null, this);
        mGoodsAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        mGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());
        mGoodsAdapter.setEnableLoadMore(true);
        rvContainer.setAdapter(mGoodsAdapter);

        rvContainer.addOnScrollListener(new RecyclerView.OnScrollListener() {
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

        //商品适配器点击
        mGoodsAdapter.setClickCallBackListener(new GoodSearchNewAdapter.ClickCallBackListener() {
            @Override
            public void onItemClick(GoodsSearchBean.ProductList bean) {
                //进入详情页
                if (bean != null) {
                    PeriodAllSearchResultFragment.this.start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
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

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_search_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback_2, R.id.iv_return_top, R.id.iv_cart, R.id.ll_merge, R.id.ll_price, R.id.ll_sales_volume, R.id.tv_search, R.id.ll_cate})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback_2:
                //返回
                pop();
                break;

            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop();
                break;

            case R.id.iv_cart:
                // 购物车
                start(CartFragment.newInstance(true));
                break;

            case R.id.ll_merge:
                //综合
                changeSortUI(0);
                sortType = SysGlobal.SortType.SORT_10;
                getSearchGoodsList(true, false);
                break;

            case R.id.ll_sales_volume:
                changeSortUI(1);
                sortType = SysGlobal.SortType.SORT_15;
                getSearchGoodsList(true, false);
                //销量
                break;

            case R.id.ll_price:
                changeSortUI(2);
                if (sortPrice) {
                    sortType = SysGlobal.SortType.SORT_14;
                    sortPrice = false;
                    changeFilterArrow(1);
                } else {
                    sortType = SysGlobal.SortType.SORT_13;
                    sortPrice = true;
                    changeFilterArrow(0);
                }
                getSearchGoodsList(true, false);
                //价格
                break;

            case R.id.tv_search:
                mKeyword = etKeyword2.getText().toString().trim();
                getSearchGoodsList(true, false);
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
                        getSearchGoodsList(true, false);
                        rollBackTop();
                    }
                };
                if(!childrenList.isEmpty()) {
                    periodCatePopup.showPopupWindow(llMerge);
                }
                break;
        }
    }

    private TextView.OnEditorActionListener actionListener = new TextView.OnEditorActionListener() {
        @Override
        public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                //执行对应的操作
                hideSoftInput();
                mKeyword = textView.getText().toString().trim();
                getSearchGoodsList(true, false);
                return true;
            }
            return false;
        }
    };

    /**
     * 获取商品列表
     */
    @SuppressLint("CheckResult")
    private void getSearchGoodsList(boolean isShowLoading, boolean isLoadMore) {
        if (TextUtils.isEmpty(mKeyword)) {
            return;
        }
        if (isShowLoading) {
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
        map.put("pageSize", 20);
        map.put("platformId", SysGlobal.PLATFORM_3);
        map.put("areaCode", instance.getAreaCode());
        map.put("keyword", mKeyword);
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
                        if (page == 1) {
                            mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                        } else {
                            checkFinishComplete();
                        }
                        return;
                    }
                    getShopCarInfo(searchResult.getProductList(), null);
                    bindCategoryData(searchResult.getNavCategoryTreeResult());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                    if (page == 1) {
                        mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                    }
                });
    }

    /**
     * 是否绑定过类目
     */
    private boolean isBindCategory = false;
    List<GoodsSearchBean.Children> childrenList = new ArrayList<>();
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
                            if (cartProductList.size() > 0) {
                                cartProductList.clear();
                            }
                            for (CartListBean.MerchantList bean : result.getMerchantList()) {
                                if (bean.getChannelType() == 5) {//5联盛团
                                    cartProductList.addAll(bean.getProductList());
                                }
                            }
                        }
                    }

                    //修改商品的数量
                    if (productBean != null) {
                        int limitNum = 0, num = 0;
                        String itemId = "";
                        for (CartListBean.ProductList productList : cartProductList) {
                            if (productList.getMpId() == productBean.getMpId()) {
                                limitNum = productList.getLimitNum();
                                num = productList.getNum();
                                itemId = productList.getItemId();
                                break;
                            }
                        }
                        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
                        for (GoodsSearchBean.ProductList productList : data) {
                            if (productList.getMpId() == productBean.getMpId()) {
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
                        mGoodsAdapter.notifyDataSetChanged();
                    } else {
                        //首次进入 修改该商品在购物车中的数量
                        if (itemList != null && cartProductList.size() > 0) {
                            for (CartListBean.ProductList cartProduct : cartProductList) {
                                for (GoodsSearchBean.ProductList product : itemList) {
                                    if (product.getMpId() == cartProduct.getMpId()) {
                                        product.setLimitNum(cartProduct.getLimitNum());
                                        product.setNum(cartProduct.getNum());
                                        product.setItemId(cartProduct.getItemId());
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
                    Timber.e(throwable, throwable.getMessage());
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
        RetrofitClient.getInstance()
                .getNewApiService()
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
                    getShareMoney(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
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

    private void bindData(List<GoodsSearchBean.ProductList> itemList) {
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
     * 切换筛选的UI
     */
    private void changeSortUI(int position) {
        try {
            for (int i = 0; i < sortViewList.size(); i++) {
                if (position == i) {
                    sortViewList.get(position).setTextColor(Color.parseColor("#333333"));
                    sortViewList.get(position).getPaint().setFakeBoldText(true);
                } else {
                    sortViewList.get(i).setTextColor(Color.parseColor("#666666"));
                    sortViewList.get(i).getPaint().setFakeBoldText(false);
                }
                sortViewList.get(i).postInvalidate();
            }
            //刷新刷选价格的箭头颜色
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
        for (int i = 0; i < ivFilterDown.size(); i++) {
            if (i == position) {
                ivFilterDown.get(i).setColorFilter(Color.parseColor("#333333"));
            } else {
                ivFilterDown.get(i).setColorFilter(Color.parseColor("#b1b1b1"));
            }
        }
    }

    /**
     * 加入购物车：
     *
     * @param mapId id
     */
    @SuppressLint("CheckResult")
    public void addCart(String mapId) {
        showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", "1");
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

    /**
     * 返回顶部
     */
    public void rollBackTop() {
        if (rvContainer != null) {
            rvContainer.smoothScrollToPosition(0);
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        getSearchGoodsList(false, false);
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        getSearchGoodsList(false, true);
    }
}
