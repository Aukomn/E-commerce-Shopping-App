package com.yijiago.ecstore.globalshop.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.globalshop.adapter.CategoryGridAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.CategoryAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.RootCategoryWithNologinBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.search.adapter.GridGoodsAdapter;
import com.yijiago.ecstore.platform.search.adapter.LinearGoodsAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.SearchClassificationFragment;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllGoodsResultFragment;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 全球购店铺首页home
 */
@SuppressLint("CheckResult")
public class GlobalShopHomeSubSortFragment extends BaseFragment {

    @BindView(R.id.rv_left_container)
    RecyclerView rvLeftContainer;

    @BindView(R.id.rv_right_container)
    RecyclerView rvRightContainer;

    private CategoryAdapter leftAdapter;
    private CategoryGridAdapter rightAdapter;

    /**
     * 店铺id
     */
    private String mStoreId = "";

    private final static String EXTRA_KEY_STORE_ID = "extra_key_store_id";

    private SupportFragment mParentFragment;

    private int operateType;

    public GlobalShopHomeSubSortFragment setParentFragment(SupportFragment fragment) {
        this.mParentFragment = fragment;
        return this;
    }

    public void setOperateType(int operateType) {
        this.operateType = operateType;
    }

    public static GlobalShopHomeSubSortFragment newInstance(String mStoreId) {
        GlobalShopHomeSubSortFragment fragment = new GlobalShopHomeSubSortFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_global_home_sub_sort;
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
        if (getArguments() != null) {
            mStoreId = getArguments().getString(EXTRA_KEY_STORE_ID);
        }
        initRecycleView();
        getRootCategoryWithNologin();
    }

    /**
     * 初始化RecycleView
     */
    private int mLeftTagSelectPos = 0;

    private void initRecycleView() {
        rvLeftContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        leftAdapter = new CategoryAdapter(null);
        rvLeftContainer.setAdapter(leftAdapter);
        leftAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                ChildCategoryBean.DataBean bean = (ChildCategoryBean.DataBean) adapter.getData().get(position);
                if (mLeftTagSelectPos != position && bean != null) {
                    mLeftTagSelectPos = position;
                    get2subCategory(bean.getId(), 2);
                    leftAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    leftAdapter.notifyDataSetChanged();
                }
            }
        });

        rvRightContainer.setLayoutManager(new StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL));
        if (rvRightContainer.getItemDecorationCount() == 0) {
            rvRightContainer.addItemDecoration(new GridItemDecoration.Builder(getContext())
                    .horSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .verSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .showLastDivider(true)
                    .build());
        }
        rightAdapter = new CategoryGridAdapter(this.getContext(), null);
        rightAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                // 跳转 - 对应类型搜索页
                ChildCategoryBean.DataBean dataBean = (ChildCategoryBean.DataBean) adapter.getData().get(i);
                if (dataBean != null && mParentFragment != null) {
                    //mParentFragment.start(SearchClassificationFragment.newInstance(String.valueOf(dataBean.getId())));
                    //mParentFragment.start(SearchAllGoodsResultFragment.newInstance(operateType, String.valueOf(dataBean.getId()), true));
                    mParentFragment.start(SearchAllGoodsResultFragment.newInstance(operateType, String.valueOf(dataBean.getId()), true, mStoreId));
                }
            }
        });

        rvRightContainer.setAdapter(rightAdapter);
    }

    /**
     * 查询左侧类目
     */
    private void getRootCategoryWithNologin() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mStoreId);
        options.put("platformId", "3");
        options.put("modeType", "1");
        RetrofitClient.getInstance().getNewApiService()
                .getRootCategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null) {
                        RootCategoryWithNologinBean.DataBean dataBean = result.getData();
                        if (dataBean != null) {
                            get2subCategory(dataBean.getFirstCategoryId(), 1);
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取2级类目(应该是下级类目，比如3级4级。。。)
     *
     * @param id
     * @param cate2 1表示为一级类目 2表示为二级类目
     */
    private void get2subCategory(long id, int cate2) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "2");
        RetrofitClient.getInstance().getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (cate2 == 1) {
                        bindOneLevelSort(result);
                    } else {
                        bindTwoLevelSort(result);
                    }
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }


    /**
     * 绑定一级类目
     */
    private void bindOneLevelSort(ChildCategoryBean data) {
        if (data == null) {
            return;
        }
        ArrayList<ChildCategoryBean.DataBean> dataBeans = new ArrayList<>();
        if (data.getData() != null && !data.getData().isEmpty()) {
            for (ChildCategoryBean.DataBean bean : data.getData()) {
                if ("2".equals(bean.getLevel() + "")) {
                    dataBeans.add(bean);
                }
            }
        }
        if (leftAdapter != null) {
            leftAdapter.setLeftTagSelectPos(0);
            leftAdapter.setNewData(dataBeans);
        }
        if (dataBeans != null && dataBeans.size() > 0) {
            get2subCategory(dataBeans.get(0).getId(), 2);
        }
    }

    /**
     * 绑定二级类目
     */
    private void bindTwoLevelSort(ChildCategoryBean data) {
        if (data == null) {
            return;
        }
        ArrayList<ChildCategoryBean.DataBean> dataBeans = data.getData();
        if (rightAdapter != null) {
            rightAdapter.setNewData(dataBeans);
        }
//        if (dataBeans != null && dataBeans.isEmpty()) {
//            rightAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
//        }
    }

    /**
     * 设置空数据状态布局
     */
    private void bindEmptyView() {

    }

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder("");
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            int totalDy = 0;
            int bannerHeight = ScreenUtil.dp2px(240);
            int screenHeight = ScreenUtil.getDisplayHeight();

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);
                // 搜索栏渐变
                float alpha = Math.max(0f, Math.min(1f, (float) totalDy / bannerHeight));

                Timber.d("Dy: %d - ScrollY：%d", dy, totalDy);
            }
        };
    }
}
