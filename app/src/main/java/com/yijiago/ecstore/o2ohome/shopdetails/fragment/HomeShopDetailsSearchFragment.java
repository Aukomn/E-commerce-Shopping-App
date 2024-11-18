package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HotWorkRecommendAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopDataAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopSearchClassificationAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/4 22:36
 * @description : 到家店铺 - 搜索页
 */
public class HomeShopDetailsSearchFragment extends HomeShopBaseFragment {

    private static final String EXTRA_SHOP_ID = "shopId";
    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String CMS_TYPE = "cmsType";

    private static final String EXTRA_NAV_CATEGORY_ID = "navCategoryIds";

    @BindView(R.id.et_keyword)
    TextView etKeyword;

    @BindView(R.id.tv_sort_all)
    TextView tv_sort_all;
    @BindView(R.id.tv_sort_sold)
    TextView tv_sort_sold;
    @BindView(R.id.tv_sort_price)
    TextView tv_sort_price;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.rv_list)
    RecyclerView recyclerView;
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.ly_title_bar)
    LinearLayout lyTitleBar;
    @BindView(R.id.iv_sort_price)
    ImageView ivSortPrice;
    @BindView(R.id.fl_sort_price)
    FrameLayout flSortPrice;
    @BindView(R.id.rc_kind)
    RecyclerView rcKind;
    @BindView(R.id.rv_classification)
    RecyclerView rv_classification;

    private ShopDataAdapter linearGoodsAdapter;
    private int page = 1;
    //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
    private int mSortType = 0;
    // 搜索字段
    private String mKeyword = "";
    //子类型id
    private String sortId = "";
    private int cmsType = 0;

    //商品总数
    private int mTotalCount = 0;


    public static HomeShopDetailsSearchFragment newInstance(String shopId, String keyword, int cmsType) {
        HomeShopDetailsSearchFragment fragment = new HomeShopDetailsSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_SHOP_ID, shopId);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putInt(CMS_TYPE, cmsType);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static HomeShopDetailsSearchFragment newInstance(String shopId,String navCategoryIds) {
        HomeShopDetailsSearchFragment fragment = new HomeShopDetailsSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_SHOP_ID, shopId);
        bundle.putString(EXTRA_NAV_CATEGORY_ID, navCategoryIds);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_home_shop_details;
    }

    /**
     * 类似于 Activity的 onNewIntent()
     */
    @Override
    public void onNewBundle(Bundle args) {
        super.onNewBundle(args);
        mKeyword = args.getString(EXTRA_KEY_WORD);
        page = 1;
        navCategoryIds = null;
        getSearchList(true);
        if (!TextUtils.isEmpty(mKeyword)) {
            etKeyword.setText(mKeyword);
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

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        mShopId = getArguments().getString(EXTRA_SHOP_ID, "");
        mKeyword = getArguments().getString(EXTRA_KEY_WORD, "");
        cmsType = getArguments().getInt(CMS_TYPE, 0);

        navCategoryIds = getArguments().getString(EXTRA_NAV_CATEGORY_ID, "");

        refreshLayout.setEnableRefresh(true);
        //tv_sort_all.getPaint().setFakeBoldText(true);
        tv_sort_all.setTextColor(Color.parseColor("#FF4050"));
        getShopInfo();
        //配送信息优先显示促销标签里面的
        queryStorePromotionTags();
        linearGoodsAdapter = new ShopDataAdapter(mShopId, null, false);
        linearGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());
        linearGoodsAdapter.setEnableLoadMore(false);
        linearGoodsAdapter.setOnLoadMoreListener(() -> {
            getSearchList(false);
        });
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .build());
        recyclerView.setAdapter(linearGoodsAdapter);
        linearGoodsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                AccountHelper.getInstance().doLoginIfNeed(HomeShopDetailsSearchFragment.this, (currentFragment) -> {
                    GoodsSearchBean.ProductList productList1 = linearGoodsAdapter.getData().get(i);
                    start(GoodsDetailFragment.newInstance(String.valueOf(productList1.getMpId())));
                });
            }
        });
        linearGoodsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                start(GoodsDetailFragment.newInstance(linearGoodsAdapter.getItem(i).getMpId() + ""));
            }
        });

        linearGoodsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) baseQuickAdapter.getData().get(i);
                switch (view.getId()) {
                    case R.id.iv_plus:
                    case R.id.tv_more_guige:
                    case R.id.ll_min_pay:
                        addCart(item);
                        break;
                    case R.id.iv_reduce:
                        if (null == cartListBean) {
                            return;
                        }
                        for (CartListBean.ProductList data : cartListBean) {
                            if (data.getMpId() == item.getMpId()) {

                                int count = data.getNum() - 1;
                                int currentNum = data.getNum();

                                if(item != null && item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1){
                                    if(currentNum <= item.getMinPurchaseQty()){
                                        count = 0;
                                    }else {
                                        if(item.getMultiple() == 1){
                                            if(currentNum % item.getMinPurchaseQty() != 0){
                                                count = currentNum - currentNum % item.getMinPurchaseQty();
                                            }else {
                                                count = currentNum - item.getMinPurchaseQty();
                                            }
                                        }else {
                                            count = currentNum - 1;
                                        }
                                    }
                                }

                                updateGoodsCount(data.getItemId(), data.getMpId(), count);
                            }
                        }
                        break;
                }
            }
        });

        /*etKeyword.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtil.hideSoftInputMethod(getContext(), etKeyword);
                    return true;
                }
                return false;
            }
        });
        etKeyword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                mKeyword = s.toString();
                getSearchList();
            }
        });*/
        if (!TextUtils.isEmpty(mKeyword)) {
            etKeyword.setText(mKeyword);
        } else {
            //getSearchList();
        }
        getSearchList(true);
    }


    /**
     * 获取页面数据
     */
    private void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPeiSongInfo(restut.getData());
                    if ("1".equals(restut.getData().getStoreStatus())) {
                        getShopcarInfo();
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 查询店铺营销标签
     */
    private void queryStorePromotionTags() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    ArrayList<HomeShopCouponsTagsBean.DataBean> data = result.getData();
                    if (null != data && data.size() > 0) {
                        for(HomeShopCouponsTagsBean.DataBean dataBean : data){
                            if(dataBean.getPromType() == 9){
                                setPeiSongForPromotionTags(dataBean.getDescription());
                            }
                        }
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    @OnClick({R.id.iv_goback, R.id.tv_sort_all, R.id.tv_sort_sold, R.id.tv_sort_price, R.id.ly_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_sort_all:
                /*if (mSortType == 0) {
                    return;
                }*/
                setTitleViewState(0);
                //navCategoryIds = null;
                //shopSearchClassificationAdapter.setKeyWorkPos(-1);
                shopSearchClassificationAdapter.notifyDataSetChanged();
                onRefresh();
                break;
            case R.id.tv_sort_sold:
                // 销量
                if (mSortType == 1) {
                    return;
                }
                setTitleViewState(1);
                onRefresh();
                break;
            case R.id.tv_sort_price:
                if (mSortType < 2) {
                    setTitleViewState(2);
                } else if (mSortType == 2) {
                    setTitleViewState(3);
                } else if (mSortType == 3) {
                    setTitleViewState(2);
                }
                onRefresh();
                break;
            case R.id.ly_search:
                start(PlatformSearchFragment.newInstance("ArrivalShopCmsFragment", mShopId,mKeyword,true));
                break;
        }
    }

    /**
     * 设置view状态
     *
     * @param state
     */
    private void setTitleViewState(int state) {
        tv_sort_all.setTextColor(Color.parseColor("#666666"));
        tv_sort_all.getPaint().setFakeBoldText(false);
        tv_sort_price.setTextColor(Color.parseColor("#666666"));
        tv_sort_price.getPaint().setFakeBoldText(false);
        tv_sort_sold.setTextColor(Color.parseColor("#666666"));
        tv_sort_sold.getPaint().setFakeBoldText(false);
        ivSortPrice.setImageResource(R.mipmap.price_normal);
        switch (state) {
            case 0:
                tv_sort_all.setTextColor(Color.parseColor("#FF4050"));
                //tv_sort_all.getPaint().setFakeBoldText(true);
                break;
            case 1:
                //tv_sort_sold.getPaint().setFakeBoldText(true);
                tv_sort_sold.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 2:
                //tv_sort_price.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_asc);
                tv_sort_price.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 3:
                //tv_sort_price.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_desc);
                tv_sort_price.setTextColor(Color.parseColor("#FF4050"));
                break;
        }
        mSortType = state;
    }

    // 搜索接口
    @SuppressLint("CheckResult")
    private void getSearchList(boolean refreshCate) {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> map = new HashMap<>();
        if(!StringUtil.isEmpty(navCategoryIds) && !"0".equals(navCategoryIds)){
            map.put("navCategoryIds", navCategoryIds);
        }
        map.put("storeId", mShopId);
        map.put("companyId", "2100001");
        map.put("coverProvinceIds", "");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("priceRange", "");
        map.put("filterType", "");
        map.put("pageSize", 10);
        if (cmsType == ReleasePageBean.TYPE_SUPERMARKETS) {
            map.put("queryCustomFields[operateType]", "0");
        } else if (cmsType == ReleasePageBean.TYPE_FOOD) {
            map.put("queryCustomFields[operateType]", "0");
        } else if (cmsType == ReleasePageBean.TYPE_DRUG) {
            map.put("queryCustomFields[operateType]", "0");
        } else if (cmsType == ReleasePageBean.TYPE_CHOICE) {
            map.put("queryCustomFields[operateType]", "1");
        } else if (cmsType == ReleasePageBean.TYPE_GLOBAL) {
            map.put("queryCustomFields[operateType]", "2");
        } else if (cmsType == ReleasePageBean.TYPE_MALL) {
            map.put("queryCustomFields[operateType]", "3");
        }
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("mCategoryIds", sortId + "");//
        map.put("pageNo", page);
        map.put("keyword", mKeyword);

        //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
        //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
        switch (mSortType) {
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
                    mTotalCount = searchResult.getTotalCount();
                    List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult = searchResult.getNavCategoryTreeResult();
                    if (refreshCate) {
                        if (navCategoryTreeResult == null || navCategoryTreeResult.isEmpty()) {
                            rv_classification.setVisibility(View.GONE);
                        } else {
                            setClassification(navCategoryTreeResult);
                        }
                    }
                    ArrayList<String> hotwordsRecommended = searchResult.getHotwordsRecommended();
                    if (null == mHotWorkRecommendAdapter) {
                        if (hotwordsRecommended == null || hotwordsRecommended.isEmpty()) {
                            rcKind.setVisibility(View.GONE);
                        } else {
                            setRecommendHotWord(hotwordsRecommended);
                        }
                    }
                    getShopPrice(searchResult.getProductList());

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 设置搜索数据
     *
     * @param itemList
     */
    @Override
    protected void setShopListData(List<GoodsSearchBean.ProductList> itemList) {
        DialogUtil.dismissYJGLoadingDialog();
        if (itemList == null || itemList.isEmpty()) {
            if (page == 1) {
                linearGoodsAdapter.replaceData(new ArrayList<>());
            }
        } else {
            setdata(itemList);
        }
        if (null != cartListBean) {
            setGoodBuyNum();
        }
        bindEmptyView();
    }

    private HotWorkRecommendAdapter mHotWorkRecommendAdapter;

    /**
     * 设置推荐的热搜关键词
     *
     * @param hotwordsRecommended
     */
    private void setRecommendHotWord(ArrayList<String> hotwordsRecommended) {
        rcKind.setVisibility(View.VISIBLE);
        rcKind.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        ArrayList<ChildCategoryBean.DataBean> list = new ArrayList<>();
        for (String name : hotwordsRecommended) {
            ChildCategoryBean.DataBean bean = new ChildCategoryBean.DataBean(name);
            list.add(bean);
        }
        mHotWorkRecommendAdapter = new HotWorkRecommendAdapter(false, list);
        rcKind.setAdapter(mHotWorkRecommendAdapter);

        mHotWorkRecommendAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (mHotWorkRecommendAdapter.getKeyWorkPos() == i) {
                    return;
                }
                mHotWorkRecommendAdapter.setKeyWorkPos(i);
                mHotWorkRecommendAdapter.notifyDataSetChanged();
                sortId = (String) baseQuickAdapter.getItem(i);
                getSearchList(false);
            }
        });

    }

    private ShopSearchClassificationAdapter shopSearchClassificationAdapter;
    String navCategoryIds;

    /**
     * 设置分类
     *
     * @param navCategoryTreeResult
     */
    private void setClassification(List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult) {
        rv_classification.setVisibility(View.VISIBLE);
        if(navCategoryTreeResult.size() > 1){
            GoodsSearchBean.NavCategoryTreeResult allNavCategoryTree = new GoodsSearchBean.NavCategoryTreeResult();
            if(!StringUtil.isEmpty(navCategoryIds)){
                allNavCategoryTree.setId(Long.parseLong(navCategoryIds));
            }
            allNavCategoryTree.setName("全部");
            navCategoryTreeResult.add(0,allNavCategoryTree);
        }
        shopSearchClassificationAdapter = new ShopSearchClassificationAdapter(navCategoryTreeResult);
        rv_classification.setAdapter(shopSearchClassificationAdapter);

        shopSearchClassificationAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (shopSearchClassificationAdapter.getKeyWorkPos() == i) {
                    return;
                }
                page = 1;
                linearGoodsAdapter.setEnableLoadMore(true);
                shopSearchClassificationAdapter.setKeyWorkPos(i);
                shopSearchClassificationAdapter.notifyDataSetChanged();
                navCategoryIds = ((GoodsSearchBean.NavCategoryTreeResult)baseQuickAdapter.getItem(i)).getId()+"";
                getSearchList(false);
            }
        });

    }

    /**
     * 设置空数据状态布局
     */
    private void bindEmptyView() {
        if (linearGoodsAdapter.getEmptyView() == null) {
            YJGEmptyView emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT);
            linearGoodsAdapter.setEmptyView(emptyView);
        }
    }

    /**
     * 设置数据
     * @param itemList
     */
    private void setdata(List<GoodsSearchBean.ProductList> itemList) {
        if (page == 1) {
            linearGoodsAdapter.setNewData(itemList);
        } else {
            linearGoodsAdapter.loadMoreComplete();
            linearGoodsAdapter.addData(itemList);
        }
        if (null != getParentFragment())
            linearGoodsAdapter.setOutDistance(((HomeShopBaseFragment) getParentFragment()).isOutDistance());

        checkNoMoreData();
        page++;
    }

    private void checkNoMoreData() {
        if (page * 10 >= mTotalCount) {
            linearGoodsAdapter.loadMoreEnd();
        } else {
            linearGoodsAdapter.setEnableLoadMore(true);
        }
    }

    @Override
    public void onGetCartData(List<CartListBean.ProductList> cartList) {
        super.onGetCartData(cartList);
        this.cartListBean = cartList;
        setGoodBuyNum();
    }

    private List<CartListBean.ProductList> cartListBean;

    /**
     * 设置商品加入购物车数量
     */
    private void setGoodBuyNum() {
        if (null == linearGoodsAdapter) return;
        if (null == cartListBean) {
            List<GoodsSearchBean.ProductList> data = linearGoodsAdapter.getData();
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
//            return;导致适配器不能刷新
        } else {
            int size = cartListBean.size();
            List<GoodsSearchBean.ProductList> data = linearGoodsAdapter.getData();//列表数据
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
        linearGoodsAdapter.notifyDataSetChanged();
    }

    public void onRefresh() {
        page = 1;
        getSearchList(true);
    }

}
