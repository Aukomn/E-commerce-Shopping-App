package cn.walmart.app.o2ohome.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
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
import cn.walmart.app.platform.search.adapter.GridGoodsAdapter;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.helper.IGoodsCallback;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.BadgeValueTextView;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.recyclerView.itemdecoration.GridItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/6 12:36
 * @description : 到家店铺 - 活动专题页 (没有接口)
 */
public class HomeShopProjectActivitiesFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {

    private static final String EXTRA_TITLE = "extra_title";
    private static final String EXTRA_ID = "extra_id";

    @BindView(R.id.tv_title)
    TextView tvTitle;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.rv_goods_list)
    RecyclerView recyclerView;

    @BindView(R.id.confirm)
    TextView confirm;
    @BindView(R.id.shopcard)
    ImageView shopcard;
    @BindView(R.id.count)
    BadgeValueTextView count;
    @BindView(R.id.fee)
    TextView fee;
    @BindView(R.id.price)
    TextView price;
    @BindView(R.id.tip)
    TextView tip;

    private GridGoodsAdapter gridGoodsAdapter;
    private int page = 1;

    // 活动专题ID
    private long mId = 0;

    public static HomeShopProjectActivitiesFragment newInstance(String title, long id) {
        HomeShopProjectActivitiesFragment fragment = new HomeShopProjectActivitiesFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TITLE, title);
        bundle.putLong(EXTRA_ID, id);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_home_shop_project_activities;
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

        String title = getArguments().getString(EXTRA_TITLE, "");
        mId = getArguments().getLong(EXTRA_ID, 0);

        // 设置活动专题标题
        tvTitle.setText(title);

        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);

        if (recyclerView.getItemDecorationCount() == 0) {
            recyclerView.addItemDecoration(new GridItemDecoration.Builder(getContext())
                    .horSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_8))
                    .verSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_8))
                    .showLastDivider(false)
                    .build());
        }
        gridGoodsAdapter = new GridGoodsAdapter(null, 0);
        gridGoodsAdapter.addHeaderView(initHeaderView());
        gridGoodsAdapter.setGoodsCallback(new IGoodsCallback() {
            @Override
            public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
                // 进入 商品详情页
//                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                GoodsDetailFragment.startFragment(HomeShopProjectActivitiesFragment.this,String.valueOf(data.getMpId()));
            }

            @Override
            public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
                //加入购物车
                AccountHelper.getInstance().doLoginIfNeed(HomeShopProjectActivitiesFragment.this, (currentFragment) -> {
                    if (data != null) {
                        if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                            // 单规格商品直接加入购物车
                            addCart(String.valueOf(data.getMpId()));
                        } else {
                            // 多规格则进入商品详情页
//                            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                            GoodsDetailFragment.startFragment(HomeShopProjectActivitiesFragment.this,String.valueOf(data.getMpId()));
                        }
                    }
                });
            }

            @Override
            public void goToShopDetail(GoodsSearchBean.ProductList data) {
                // 跳转店铺详情
            }
        });
        StaggeredGridLayoutManager gridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setAdapter(gridGoodsAdapter);

        getListData();
    }

    private ImageView iv_topic;

    private View initHeaderView() {
        View view = View.inflate(getContext(), R.layout.header_search_home_shop_project_activities, null);
        iv_topic = view.findViewById(R.id.iv_topic);
        return view;
    }

    private void setHeaderData(String src) {
        if (!TextUtils.isEmpty(src)) {
            iv_topic.setVisibility(View.VISIBLE);
            Glide.with(getContext()).load(src).into(iv_topic);
        } else {
            iv_topic.setVisibility(View.GONE);
        }
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @SuppressLint("CheckResult")
    private void getListData() {
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "3000");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("pageNo", page);
        map.put("sortType", "10");
        map.put("keyword", "");
        map.put("navCategoryIds", "2106240000024754");

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {

                    // 设置顶部图片
                    setHeaderData("https://img0.baidu.com/it/u=384029267,1578774283&fm=26&fmt=auto&gp=0.jpg");

                    List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
                    if (itemList == null || itemList.isEmpty()) {
                        if (page == 1) {
                            gridGoodsAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(false);
                        refreshLayout.finishLoadMore();
                        refreshLayout.finishRefresh();
                    } else {
                        refreshLayout.setEnableLoadMore(true);
                        setData(itemList);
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
        if (gridGoodsAdapter.getEmptyView() == null) {
            YJGEmptyView emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT);
            gridGoodsAdapter.setEmptyView(emptyView);
        }
    }

    private void setData(List<GoodsSearchBean.ProductList> itemList) {
        refreshLayout.finishRefresh();
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
        } else {
            refreshLayout.setEnableLoadMore(true);
        }
        if (page == 1) {
            gridGoodsAdapter.setNewData(itemList);
        } else {
            gridGoodsAdapter.addData(itemList);
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        page = 1;
        getListData();
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        page++;
        getListData();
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
                        // 刷新底部数据
                        getCartData();
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 加入购物车后请求接口刷新底部购物车汇总数据
     */
    @SuppressLint("CheckResult")
    private void getCartData() {
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "3000");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("pageNo", page);
        map.put("sortType", "10");
        map.put("keyword", "");
        map.put("navCategoryIds", "2106240000024754");

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {

                    confirm.setText("￥20起送");
                    if (true) {
                        count.setVisibility(View.VISIBLE);
                        count.setText("20");
                    } else {
                        count.setVisibility(View.GONE);
                    }
                    fee.setText("满￥39免配送费");
                    price.setText("123");
                    tip.setText("456");

                    confirm.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                        }
                    });
                    shopcard.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                        }
                    });

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

}