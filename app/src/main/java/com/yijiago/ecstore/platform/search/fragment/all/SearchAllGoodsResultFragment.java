package com.yijiago.ecstore.platform.search.fragment.all;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.gyf.immersionbar.ImmersionBar;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.event.CartNumberEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.YunShopSearchClassificationAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.home.widget.WidgetsGoodsCommonsHelper;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.SearchResultTypeBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultCateAdapter;
import com.yijiago.ecstore.platform.search.fragment.widget.SearchShopDrawerPopupView;
import com.yijiago.ecstore.platform.search.helper.SerializableMap;
import com.yijiago.ecstore.platform.search.widget.CustomDrawerPopupView;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_CHOICE;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_GLOBAL;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_MALL;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_SUPERMARKETS;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;


/**
 * @author : lichao
 * @version : 1.0
 * @date : 2021/11/26 0:52
 * @description : 平台搜索结果页-商品
 */
public class SearchAllGoodsResultFragment extends BaseFragment {

    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_SORT_TYPE = "sortType";
    private static final String EXTRA_TYPE = "type";
    private static final String EXTRA_PROMOTION_TYPES = "promotionTypes";
    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_FILTER_TYPE = "filter";
    private static final String EXTRA_STORE_ID = "storeId";
    private static final String EXTRA_JING_XUAN = "isJingxuan";
    private static final String EXTRA_TUAN = "isTuan";

    // 3：团购优惠，2：跨境好物，1：全国配送
    private int type = 1;
    // 搜索字段
    private String mKeyWord = "";
    // 搜索排序
    private String sortType = "10";
    // 搜索类型
    private String navCategoryIds = "";
    //精选好货cms搜索
    private boolean isJingxuan;
    //精选好货是不是联盛团
    private boolean isTuan;

    @BindView(R.id.rv_classification)
    RecyclerView rv_classification;

    @BindView(R.id.rv_cate)
    RecyclerView rv_cate;

    @BindView(R.id.rv_goods_list)
    RecyclerView rv_goods_list;

    @BindView(R.id.rl_cate)
    RelativeLayout rl_cate;

    @BindView(R.id.et_keyword)
    TextView mKeywordTV;

    @BindView(R.id.iv_cart)
    ImageView iv_cart;

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;


    SearchResultCateAdapter searchResultCateAdapter;
    GoodsListAdapter goodsListAdapter;

    int mCurPageNum = 1;

    private CustomDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();

    String promotionTypes;
    //是否是团长
    boolean isTuanZhang;
    int totalDy = 0;
    //商品总数
    private int mTotalCount = 0;
    boolean storeIsRest;//在店铺页时是否休息

    private String storeId;//店铺id

    public static SupportFragment newInstance(int type, String keyword, String sortType, boolean isJingxuan) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        bundle.putBoolean(EXTRA_JING_XUAN, isJingxuan);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(int type, String keyword, String sortType) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(int type, String keyword, String sortType, Map<String, String> filterMap) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        final SerializableMap myMap=new SerializableMap();
        myMap.setMap(filterMap);
        bundle.putSerializable(EXTRA_FILTER_TYPE, myMap);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String keyword, String sortType) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(int type, String navCategoryIds, boolean isTuan, boolean isJingxuan) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putBoolean(EXTRA_JING_XUAN, isJingxuan);
        bundle.putBoolean(EXTRA_TUAN, isTuan);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(int type, String navCategoryIds, boolean navCate) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(int type, String navCategoryIds, boolean navCate, String storeId) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_STORE_ID, storeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String keyword, String sortType, String promotionTypes) {
        SearchAllGoodsResultFragment fragment = new SearchAllGoodsResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        bundle.putString(EXTRA_PROMOTION_TYPES, promotionTypes);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.search_all_home_shop;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle bundle) {
        super.onCreate(bundle);
        EventBus.getDefault().register(this);
        type = getArguments().getInt(EXTRA_TYPE, 1);
        mKeyWord = getArguments().getString(EXTRA_KEY_WORD, "");
        sortType = getArguments().getString(EXTRA_SORT_TYPE, "10");
        isJingxuan = getArguments().getBoolean(EXTRA_JING_XUAN, false);
        isTuan = getArguments().getBoolean(EXTRA_TUAN, false);
        promotionTypes = getArguments().getString(EXTRA_PROMOTION_TYPES);
        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
        storeId = getArguments().getString(EXTRA_STORE_ID);
        SerializableMap serializableMap = (SerializableMap)getArguments().getSerializable(EXTRA_FILTER_TYPE);
        if(serializableMap != null){
            filterMap = serializableMap.getMap();
        }

    }

    /**
     * 类似于 Activity的 onNewIntent()
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onNewBundle(Bundle args) {
        super.onNewBundle(args);
        mKeyWord = args.getString(EXTRA_KEY_WORD);
        mCurPageNum = 1;
        getSearchGoodsList(true);
        if (!TextUtils.isEmpty(mKeyWord)) {
            mKeywordTV.setText(mKeyWord);
        }
    }


    /**
     * 刷新进店页购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
//        if (shop_widgets_card != null) {
//            shop_widgets_card.getShopcarInfo();
//        }
        if (iv_cart != null && iv_cart.getVisibility() == View.VISIBLE) {
            getCartCount();
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();


    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @OnClick({R.id.sort_screen, R.id.iv_goback, R.id.tv_search, R.id.ly_search, R.id.iv_return_top, R.id.iv_cart})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.sort_screen:
                //筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(drawerPopupView)
                        .show();
                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_search:
                mKeyWord = mKeywordTV.getText().toString().trim();
                mCurPageNum = 1;
                getSearchGoodsList(true);
                break;
            case R.id.ly_search:
                if (type == 1) {
                    start(PlatformSearchFragment.newInstance("supermarketHome", TYPE_CHOICE, mKeyWord));
                } else if (type == 2) {
                    start(PlatformSearchFragment.newInstance("supermarketHome", TYPE_GLOBAL, mKeyWord));
                } else if (type == 3) {
                    start(PlatformSearchFragment.newInstance("supermarketHome", TYPE_MALL, mKeyWord));
                }
                break;

            case R.id.iv_cart:
                // 购物车
                start(CartFragment.newInstance(true));
                break;
            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop(0);
                break;

            default:
                break;
        }
    }

    /**
     * 返回顶部
     */
    public void rollBackTop(int position) {
//        if (rv_goods_list != null) {
//            totalDy=0;
//            rv_goods_list.smoothScrollToPosition(0);
//        }


        if (position != -1) {
            rv_goods_list.scrollToPosition(position);
            StaggeredGridLayoutManager mLayoutManager = (StaggeredGridLayoutManager) rv_goods_list.getLayoutManager();
            mLayoutManager.scrollToPositionWithOffset(position, 0);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!TextUtils.isEmpty(mKeyWord)) {
            mKeywordTV.setText(mKeyWord);
        }

        goodsListAdapter = new GoodsListAdapter(null);
        goodsListAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COLLECTION_GOODS));
        goodsListAdapter.setLoadMoreView(new YJGLoadMoreView());
        goodsListAdapter.setEnableLoadMore(false);
        goodsListAdapter.setOnLoadMoreListener(() -> {
            getSearchGoodsList(false);
        });
        rv_goods_list.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        rv_goods_list.addOnScrollListener(getOnScrollChangeListener());
        rv_goods_list.setAdapter(goodsListAdapter);

        searchResultCateAdapter = new SearchResultCateAdapter(null);
        rv_classification.setAdapter(searchResultCateAdapter);
        searchResultCateAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (searchResultCateAdapter.getKeyWorkPos() == i) {
                    return;
                }
                searchResultCateAdapter.setKeyWorkPos(i);
                searchResultCateAdapter.notifyDataSetChanged();
                sortType = ((SearchResultTypeBean) baseQuickAdapter.getItem(i)).getSortType();
                mCurPageNum = 1;
                getSearchGoodsList(false);
            }
        });

        drawerPopupView = new CustomDrawerPopupView(getContext());
        drawerPopupView.setOnConfirmListener(new CustomDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(Map<String, String> map) {
                filterMap = map;
                mCurPageNum = 1;
                getSearchGoodsList(true);
            }
        });

        /*mKeywordTV.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String string = mKeywordTV.getText().toString();
                    if (!TextUtils.isEmpty(string)){
                        mKeyWord = mKeywordTV.getText().toString().trim();
                        mCurPageNum = 1;
                        getSearchGoodsList();
                    }
                    return true;
                }
                return false;
            }
        });*/
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }

        getSearchGoodsList(true);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getSearchGoodsList(boolean refreshCate) {
        DialogUtil.showYJGLoadingDialog(this.getContext());
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("pageNo", mCurPageNum);
        map.put("pageSize", 10);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        map.put("guid", "38400000-8cf0-11bd-b23e-10b96e4ef00d");
        map.put("isAllChannel", 1);
        map.put("keyword", mKeyWord);
        // queryCustomFields[operateType]: 0到家 3团购优惠 2全球购 1实物
        if (isJingxuan){
            if(!isTuan){
                //map.put("queryCustomFields[operateType]", "1,2,3,4");
            }
        } else {
            map.put("queryCustomFields[operateType]", type);
        }
        if (!TextUtils.isEmpty(navCategoryIds) && !"0".equals(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        //筛选相关参数
        for (String key : filterMap.keySet()) {
            String value = filterMap.get(key);
            if (!TextUtils.isEmpty(value)) {
                map.put(key, value);
            }
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        if(!StringUtil.isEmpty(storeId)){
            map.put("storeId", storeId);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    mTotalCount = searchResult.getTotalCount();
                    List<GoodsSearchBean.ProductList> listObj = searchResult.getProductList();
                    List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult = searchResult.getNavCategoryTreeResult();
                    if (refreshCate) {
                        if (navCategoryTreeResult == null || navCategoryTreeResult.isEmpty()) {
                            rv_cate.setVisibility(View.GONE);
                        } else {
                            setClassification(navCategoryTreeResult);
                        }
                    }
                    if (listObj != null && listObj.size() > 0) {
                        getPriceStockList(listObj);

                        List<SearchResultTypeBean> typeList = new ArrayList<>();
                        typeList.add(new SearchResultTypeBean("综合排序", "10"));
                        typeList.add(new SearchResultTypeBean("价格最低", "13"));
                        typeList.add(new SearchResultTypeBean("销量最高", "15"));
                        typeList.add(new SearchResultTypeBean("最新上架", "12"));
                        if (!StringUtil.isEmpty(sortType) && !sortType.equals("10")) {
                            for (int i = 0; i < typeList.size(); i++) {
                                if (sortType.equals(typeList.get(i).getSortType())) {
                                    searchResultCateAdapter.setKeyWorkPos(i);
                                }
                            }
                        }
                        searchResultCateAdapter.setNewData(typeList);
                        rl_cate.setVisibility(View.VISIBLE);
                        iv_cart.setVisibility(View.VISIBLE);
                        tvCartCount.setVisibility(View.VISIBLE);
                        getCartCount();
                    } else {
                        goodsListAdapter.setNewData(null);
                        rl_cate.setVisibility(View.VISIBLE);
                        iv_cart.setVisibility(View.VISIBLE);

                    }

                    getFilterBean(searchResult);

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Log.e("szfdzf", throwable.toString());
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    private YunShopSearchClassificationAdapter shopSearchClassificationAdapter;
    private void setClassification(List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult) {
        rv_cate.setVisibility(View.VISIBLE);
        if(navCategoryTreeResult.size() > 1){
            GoodsSearchBean.NavCategoryTreeResult allNavCategoryTree = new GoodsSearchBean.NavCategoryTreeResult();
            if(!StringUtil.isEmpty(navCategoryIds)){
                allNavCategoryTree.setId(Long.parseLong(navCategoryIds));
            }
            allNavCategoryTree.setName("全部");
            navCategoryTreeResult.add(0,allNavCategoryTree);
        }
        shopSearchClassificationAdapter = new YunShopSearchClassificationAdapter(navCategoryTreeResult, getContext());
        rv_cate.setAdapter(shopSearchClassificationAdapter);

        shopSearchClassificationAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (shopSearchClassificationAdapter.getKeyWorkPos() == i) {
                    return;
                }
                mCurPageNum = 1;
                filterMap.clear();
                goodsListAdapter.setEnableLoadMore(true);
                shopSearchClassificationAdapter.setKeyWorkPos(i);
                shopSearchClassificationAdapter.notifyDataSetChanged();
                navCategoryIds = ((GoodsSearchBean.NavCategoryTreeResult)baseQuickAdapter.getItem(i)).getId()+"";
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    getSearchGoodsList(false);
                }
            }
        });

    }

    private void getFilterBean(GoodsSearchBean searchResult) {
        if(listFilter != null){
            drawerPopupView.setList2(listFilter,filterMap);
        }else {
            drawerPopupView.setData(searchResult, false);
        }
    }


    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int bannerHeight = ScreenUtil.dp2px(240);
            final int screenHeight = ScreenUtil.getDisplayHeight();


            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() - 1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

//                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
//                    //滑动到底部,通知去加载
//                    goodsListAdapter.load(lastCmsTypeNum);
//                }

                if (ivReturnTop != null) {
                    ivReturnTop.setVisibility(totalDy > screenHeight ? View.VISIBLE : View.INVISIBLE);
                }

            }
        };
    }

    /**
     * 获取购物车数量
     */
    @SuppressLint("CheckResult")
    private void getCartCount() {
        //判断是否登录
        if (!AccountHelper.getInstance().isLogin()) {
            tvCartCount.setVisibility(View.GONE);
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
                    tvCartCount.setVisibility(View.GONE);
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(List<GoodsSearchBean.ProductList> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodsSearchBean.ProductList obj : listObj) {
            goodsIdList.add(obj.getMpId() + "");
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList obj : listObj) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getMpId() == plist.getMpId()) {
                                obj.setPlist(plist);
                            }
                        }
                    }
                    //还要调一下距离接口
                    setMultiItem(listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(List<GoodsSearchBean.ProductList> itemList) {
        if (mCurPageNum == 1) {
            goodsListAdapter.setNewData(itemList);
        } else {
            goodsListAdapter.loadMoreComplete();
            goodsListAdapter.addData(itemList);
        }
        checkNoMoreData();
        mCurPageNum++;
    }

    private void checkNoMoreData() {
        if (mCurPageNum * 10 >= mTotalCount) {
            goodsListAdapter.loadMoreEnd();
        } else {
            goodsListAdapter.setEnableLoadMore(true);
        }
    }

    public class GoodsListAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

        public GoodsListAdapter(@Nullable List<GoodsSearchBean.ProductList> data) {
            super(R.layout.provider_search_group_discount_item2, data);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.ProductList item) {
            int screenWidth = ScreenUtils.getScreenWidth();
            int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
            try {
                ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                Glide.with(getContext()).asBitmap().load(item.getPicUrl()).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = helper.getView(R.id.card);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = itemWidth;
                            params.height = itemWidth * height / width;
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, params.width, params.height);
                            imageView.setImageBitmap(resource);
                        }
                    }
                });

                //促销标签
                RecyclerView recyclerView = helper.getView(R.id.rv_coupons);
                if (item.getPlist() != null && item.getPlist().getPromotionIcon() != null && !item.getPlist().getPromotionIcon().isEmpty()) {
                    List<PromotionIcon> tempList = new ArrayList<>();
                    //表格视图 只取一个
                    for (PromotionIcon icon : item.getPlist().getPromotionIcon()) {
                        if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                            tempList.add(icon);
                        }
                        //联盛团商品（有分享赚金额）
                        if (icon.getPromotionType() == 2900) {
                            item.setAmount(icon.getCaptainCommission());

                            if(icon.getCaptainCommission() > 0){
                                item.getPlist().setCommissionAmount(icon.getCaptainCommission());
                            }
                            if(icon.getSelfCommission() > 0){
                                item.getPlist().setSelfCommissionAmount(icon.getSelfCommission());
                            }
                        }
                    }
                    if (tempList.size() > 0) {
                        recyclerView.setVisibility(View.VISIBLE);
                        CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                        recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                        recyclerView.setAdapter(adapter);
                    } else {
                        recyclerView.setVisibility(View.GONE);
                    }
                } else {
                    recyclerView.setVisibility(View.GONE);
                }


                if (item.getPlist().getStockNum() <= 0) {
                    helper.setImageResource(R.id.add, R.mipmap.add_cart_gray);
                } else {
                    helper.setImageResource(R.id.add, R.mipmap.add_cart);
                }

                if (item.getPlist().getStockNum() > 0) {
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                } else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }


                boolean hasPrice2 = false;
                double price2 = 0;
                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    hasPrice2 = true;
                    price2 = item.getPlist().getOriginalPrice();
                    //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getOriginalPrice());
                }
                //服务类划线价
                if (item.getPlist().getTypeOfOperation().getOperateType() == 3) {
                    if (!(item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                        if (item.getPlist().getMarketPrice() > 0 && item.getPlist().getMarketPrice() > item.getPlist().getAvailablePrice()) {
                            hasPrice2 = true;
                            price2 = item.getPlist().getMarketPrice();
                            //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getMarketPrice());
                        }
                    }
                }
                helper.setGone(R.id.tv_price2, hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_price2, price2);
                boolean isLianSheng = false;
                TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                /*TextView iv_recommend_goods_picture_button = helper.getView(R.id.iv_recommend_goods_picture_button);
                FrameLayout iv_recommend_goods_fragment = helper.getView(R.id.iv_recommend_goods_fragment);
                TextView shareTitle = helper.getView(R.id.tv_share_title);
                LinearLayout share_price_linear = helper.getView(R.id.tv_share_linear);
                ImageView iv_recommend_goods_fragment_image = helper.getView(R.id.iv_recommend_goods_fragment_image);*/
                if ((item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                    //isLianSheng = true;
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, "联盛团",
                            "#ffffff", "#FF9101", item.getName());
                    /*iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.liansheng_gorup_border_botton_new);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    share_price_linear.setVisibility(View.VISIBLE);
                    iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);*/
                    //shareTitle.setText("团购价 ¥");

                } else if ((item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("秒杀"))) {
                    //isLianSheng = true;
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, "秒杀",
                            "#ffffff", "#FF9101", item.getName());
                    /*iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.seconds_kill_border_botton);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    share_price_linear.setVisibility(View.VISIBLE);
                    shareTitle.setText("秒杀价 ¥");*/

                } else {
                    //isLianSheng = false;
                    helper.setText(R.id.tv_recommend_goods_description, item.getName());
                    /*FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(imageView.getLayoutParams());
                    lp.setMargins(0, 0, 0, 0);
                    imageView.setLayoutParams(lp);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.color.transparent);
                    iv_recommend_goods_picture_button.setVisibility(View.GONE);
                    share_price_linear.setVisibility(View.GONE);
                    iv_recommend_goods_fragment_image.setVisibility(View.GONE);*/

                }

                LinearLayout ly_share_view_big_left=helper.getView(R.id.ly_share_view_big_left);
                if(item.getPlist().getCommissionAmount() > 0 && isTuanZhang){
                    ly_share_view_big_left.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_big_left, ""+item.getPlist().getCommissionAmount());
                } else {
                    ly_share_view_big_left.setVisibility(View.GONE);
                }

                if (type == 3) {
                    if (!StringUtil.isEmpty(item.getStoreName())) {
                        helper.setText(R.id.store_name, item.getStoreName())
                                .setGone(R.id.ly_store, true);
                    }
                    if (!StringUtil.isEmpty(item.getLogoUrl())) {
                        ImageLoaderUtil.displayRoundImage(helper.getView(R.id.store_icon), item.getLogoUrl(), 12);
                    }
                } else {
                    helper.setGone(R.id.ly_store, false);
                }

                /*LinearLayout ll_top_bg=helper.getView(R.id.ll_top_bg);
                if(item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() > 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_share_price_new, "分享赚"+item.getPlist().getCommissionAmount()+"元")
                            .setText(R.id.tv_self_purchase_price_new, "自购省"+item.getPlist().getSelfCommissionAmount()+"元")
                            .setGone(R.id.tv_share_price_new, true)
                            .setGone(R.id.tv_self_purchase_price_new, true);
                } else if (item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() == 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_1);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_share_price_new, "分享赚"+item.getPlist().getCommissionAmount()+"元")
                            .setGone(R.id.tv_share_price_new, true)
                            .setGone(R.id.tv_self_purchase_price_new, false);
                } else if (item.getPlist().getCommissionAmount() == 0 && item.getPlist().getSelfCommissionAmount() > 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_2);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_self_purchase_price_new, "自购省"+item.getPlist().getSelfCommissionAmount()+"元")
                            .setGone(R.id.tv_self_purchase_price_new, true)
                            .setGone(R.id.tv_share_price_new, false);
                } else {
                    ll_top_bg.setVisibility(View.GONE);
                }*/

                helper.setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setGone(R.id.tv_share, isLianSheng)
                        .setText(R.id.tv_share, PriceUtils.zHuan2(item.getPlist().getAvailablePrice()))
                        /*.setGone(R.id.ly_share_view, isTuanZhang && isLianSheng)
                        .setText(R.id.tv_left, "分享赚" + PriceUtils.zHuan2(item.getAmount())+"元")
                        .setGone(R.id.tv_share_new, isTuanZhang && !isLianSheng && item.getPlist().getCommissionAmount() != 0)
                        .setText(R.id.tv_share_new, "分享赚" + PriceUtils.zHuan2(item.getPlist().getCommissionAmount())+"元")*/
                        .setOnClickListener(R.id.rl_top_view, v -> {
                            start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                        }).setOnClickListener(R.id.ly_store, v -> {
                    start(NewServiceShopDetailFragment.getInstance(String.valueOf(item.getStoreId())));
                }).setOnClickListener(R.id.add, v -> {


                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(SearchAllGoodsResultFragment.this);
                    String promotionId = "0";
                    widgetsGoodsCommonsHelper.clickAddSearchButtonIfLogin(item, Long.parseLong(promotionId));
//                    getCartCount();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(CartNumberEvent event) {
        // 更新购物车数量
        getCartCount();
    }

    private List<SectionEntityImpl<FilterBean>> listFilter;
    public void setGoodsSearchBean(List<SectionEntityImpl<FilterBean>> list) {
        listFilter = list;
    }


}
