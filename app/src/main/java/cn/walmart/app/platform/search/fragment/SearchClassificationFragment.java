package cn.walmart.app.platform.search.fragment;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.search.adapter.GridGoodsAdapter;
import cn.walmart.app.platform.search.adapter.LinearGoodsAdapter;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.platform.search.widget.CustomDrawerPopupView;
import cn.walmart.app.platform.search.widget.SortPop;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.SeaEditText;
import cn.walmart.app.wemwidget.YJGEmptyView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/4 20:15
 * @description : 平台分类页 - 分类型搜索页
 */
public class SearchClassificationFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener, IGoodsCallback {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";

    @BindView(R.id.et_keyword)
    SeaEditText mKeywordET;
    @BindView(R.id.view_top_line)
    View viewTopLine;

    @BindView(R.id.rv_goods_list)
    RecyclerView recyclerView;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.tv_sort_all)
    TextView tv_sort_all;
    @BindView(R.id.iv_sort_all)
    ImageView iv_sort_all;
    @BindView(R.id.tv_sale_num)
    TextView tv_sale_num;
    //    @BindView(R.id.iv_preview_type)
    ImageView iv_preview_type;
    @BindView(R.id.screen_container)
    FrameLayout screen_container;

    private LinearGoodsAdapter linearGoodsAdapter;
    private GridGoodsAdapter gridGoodsAdapter;

    private int page = 1;
    private LinearLayoutManager linearLayoutManager;
    private StaggeredGridLayoutManager gridLayoutManager;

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
    private String sortType = "10";
    private SortPop sortPop;    // 综合弹窗

    // 筛选弹窗
    private CustomDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();

    // 搜索类型
    private String navCategoryIds = "";
    // 搜索字段
    private String mKeyword = "";

    public static SearchClassificationFragment newInstance(String navCategoryIds) {
        return newInstance(navCategoryIds, "");
    }

    public static SearchClassificationFragment newInstance(String navCategoryIds, String keyword) {
        SearchClassificationFragment fragment = new SearchClassificationFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_classification;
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

        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS, "");
        mKeyword = getArguments().getString(EXTRA_KEY_WORD, "");

        viewTopLine.setVisibility(View.GONE);

        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);

        int screenWidth = ScreenUtils.getScreenWidth();
        int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
        gridGoodsAdapter = new GridGoodsAdapter(null, itemWidth);
        gridGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        gridGoodsAdapter.setGoodsCallback(this);

        linearGoodsAdapter = new LinearGoodsAdapter(null);
        linearGoodsAdapter.setGoodsCallback(this);
        linearLayoutManager = new LinearLayoutManager(getContext());
        gridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(linearGoodsAdapter);

        drawerPopupView = new CustomDrawerPopupView(getContext());
        drawerPopupView.setOnConfirmListener(new CustomDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(Map<String, String> map) {
                filterMap = map;
                getSearchList();
            }
        });

        // 初始化综合弹窗
        initPop();

        mKeywordET.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtil.hideSoftInputMethod(getContext(), mKeywordET);
//                    mKeyword = mKeywordET.getText().toString().trim();
//                    getSearchList();

                    return true;
                }
                return false;
            }
        });
        mKeywordET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // 自动搜索
                mKeyword = s.toString();
                getSearchList();
            }
        });
        if (!TextUtils.isEmpty(mKeyword)) {
            mKeywordET.setText(mKeyword);
        } else {
            getSearchList();
        }
    }

    private void initPop() {
        sortPop = new SortPop(getContext());
        sortPop.setAlignBackground(true);
        sortPop.setCurType(sortType);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    String sortTypeCode = ((GoodsSearchBean.SortByList) item).getSortTypeCode();
                    if (!TextUtils.isEmpty(sortTypeCode) && !sortType.equals(sortTypeCode)) {
                        sortType = sortTypeCode;
                        onRefresh(null);
                        sortPop.setCurType(sortType);
                        changeSortUI(true);
                    }
                }
                sortPop.dismiss();
            }
        });
        sortPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                ObjectAnimator.ofFloat(iv_sort_all, "rotation", 180f, 0f)
                        .setDuration(400)
                        .start();
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.tv_sort_all, R.id.iv_sort_all, R.id.tv_sale_num, R.id.screen_container})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_sort_all:
            case R.id.iv_sort_all:
                // 综合
                showPop();
                break;
            case R.id.tv_sale_num:
                // 销量
                sortType = "15";
                sortPop.setCurType(sortType);
                onRefresh(null);
                changeSortUI(false);
                break;
//            case R.id.iv_preview_type:
//                // 切换视图
//                changePreView();
//                break;
            case R.id.screen_container:
                // 筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(drawerPopupView)
                        .show();
                break;
            default:
                break;
        }
    }

    /**
     * 综合排序弹窗
     */
    private void showPop() {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(tv_sort_all);
        ObjectAnimator.ofFloat(iv_sort_all, "rotation", 0f, 180f)
                .setDuration(400)
                .start();
    }

    private void changeSortUI(boolean isAll) {
        if (isAll) {
            tv_sort_all.setTextColor(Color.parseColor("#333333"));
            tv_sort_all.getPaint().setFakeBoldText(true);
            tv_sale_num.setTextColor(Color.parseColor("#666666"));
            tv_sale_num.getPaint().setFakeBoldText(false);
        } else {
            tv_sort_all.setTextColor(Color.parseColor("#666666"));
            tv_sort_all.getPaint().setFakeBoldText(false);
            tv_sale_num.setTextColor(Color.parseColor("#333333"));
            tv_sale_num.getPaint().setFakeBoldText(true);
        }
    }

    /**
     * 切换视图
     */
    private void changePreView() {
        if (recyclerView.getAdapter() == gridGoodsAdapter) {
            iv_preview_type.setImageResource(R.mipmap.icon_linear);
            recyclerView.setLayoutManager(linearLayoutManager);
            recyclerView.setAdapter(linearGoodsAdapter);
        } else {
            iv_preview_type.setImageResource(R.mipmap.grid_item_icon);
            recyclerView.setLayoutManager(gridLayoutManager);
            recyclerView.setAdapter(gridGoodsAdapter);
        }
    }

    // 搜索接口
    @SuppressLint("CheckResult")
    private void getSearchList() {
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "3000");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("pageNo", page);
        map.put("sortType", sortType);
        map.put("keyword", mKeyword);
        map.put("navCategoryIds", navCategoryIds);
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

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {

                    sortPop.setData(searchResult.getSortByList());
                    drawerPopupView.setData(searchResult, false);

                    List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
                    if (itemList == null || itemList.isEmpty()) {
                        if (page == 1) {
                            linearGoodsAdapter.replaceData(new ArrayList<>());
                            gridGoodsAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(false);
                        refreshLayout.finishLoadMore();
                        refreshLayout.finishRefresh();
                    } else {
                        refreshLayout.setEnableLoadMore(true);
                        setdata(itemList);
                    }

                    bindEmptyView();

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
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

    private void setdata(List<GoodsSearchBean.ProductList> itemList) {
        refreshLayout.finishRefresh();
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
        } else {
            refreshLayout.setEnableLoadMore(true);
        }
        if (page == 1) {
            linearGoodsAdapter.setNewData(itemList);
            gridGoodsAdapter.setNewData(itemList);
        } else {
            linearGoodsAdapter.addData(itemList);
            gridGoodsAdapter.addData(itemList);
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        page = 1;
        getSearchList();
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        page++;
        getSearchList();
    }

    /**
     * 进入 商品详情页
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        if (data != null) {
//            start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
            GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
        }
    }

    /**
     * 加入购物车并进入详情
     */
    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    addCart(String.valueOf(data.getMpId()));
                } else {
                    // 多规格则进入商品详情页
//                    start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                    GoodsDetailFragment.startFragment(this, String.valueOf(data.getMpId()));
                }
            }
        });
    }

    /**
     * 跳转_店铺详情
     */
    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {
//        ToastUtil.alertCenter(getContext(), "后台未提供判断参数");

//        switch (data.getMerchantType()) {
//            case 0: // 到家商家
//            case 1: // 实物类商家
//                ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getMpId())));
//                break;
//            case 3: // 服务类商家
//                ((SupportFragment) getParentFragment()).start(NewServiceShopDetailFragment.getInstance(String.valueOf(data.getMpId())));
//                break;
//            case 2: // 跨境购商家
//            case 4: // 全平台
//                ((SupportFragment) getParentFragment()).start(GlobalShopFragment.newInstance(String.valueOf(data.getMpId())));
//                break;
//            case 5: // 联盛团
//                ((SupportFragment) getParentFragment()).start(new GroupFragment());
//                break;
//        }
    }

    /**
     * 加入购物车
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

        RetrofitClient.getInstance().getNewApiService()
                .addCart(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getCode() == 0) {
                        ToastUtil.alertCenter(getContext(), "添加成功");
                        // 加入购物车后跳转商品详情
//                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(mapId)));
                        GoodsDetailFragment.startFragment(this, String.valueOf(mapId));
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
