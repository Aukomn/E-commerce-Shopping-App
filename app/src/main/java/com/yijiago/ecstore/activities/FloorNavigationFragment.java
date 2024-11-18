package com.yijiago.ecstore.activities;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.adapter.FloorCategoryGridAdapter;
import com.yijiago.ecstore.activities.adapter.FloorCategoryTabGridAdapter;
import com.yijiago.ecstore.activities.adapter.FloorSelectorAdapter;
import com.yijiago.ecstore.activities.adapter.FloorSelectorTabAdapter;
import com.yijiago.ecstore.activities.bean.FloorSelectorBean;
import com.yijiago.ecstore.activities.bean.FloorStoreListBean;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.fragment.CommissionManagementFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

//楼层导航
public class FloorNavigationFragment extends BaseFragment {

    @BindView(R.id.rv_form_container)
    RecyclerView rv_form_container;
    @BindView(R.id.floor_selector_rv)
    RecyclerView floor_selector_rv;
    @BindView(R.id.rv_category_filter)
    RecyclerView rv_category_filter;
    @BindView(R.id.rv_horizontal_container)
    RecyclerView rv_horizontal_container;
    @BindView(R.id.floor_name)
    TextView floor_name;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.nav_bg)
    LinearLayout nav_bg;
    @BindView(R.id.cv_floor_nav)
    CardView cv_floor_nav;
    @BindView(R.id.ly_horizontal_nav)
    LinearLayout ly_horizontal_nav;
    @BindView(R.id.ly_vertical_nav)
    LinearLayout ly_vertical_nav;

    private long appData;
    FloorCategoryGridAdapter floorCategoryGridAdapter;
    FloorSelectorAdapter floorSelectorAdapter;
    FloorSelectorTabAdapter floorSelectorTabAdapter;
    FloorCategoryTabGridAdapter floorCategoryTabGridAdapter;

    private int floorStyle;

    public static FloorNavigationFragment getInstance(long appData) {
        FloorNavigationFragment fragment = new FloorNavigationFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("appData", appData);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_nav)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.transparent)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.floor_nav_fragment;
    }

    @OnClick({R.id.iv_back, R.id.iv_nav_up, R.id.iv_nav_down, R.id.ly_search})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
                pop();
                break;
            case R.id.iv_nav_up:
                if(floorSelectorAdapter.getKeyWorkPos() != 0){
                    FloorSelectorBean.Data data = (FloorSelectorBean.Data) floorSelectorAdapter.getData().get(floorSelectorAdapter.getKeyWorkPos() - 1);
                    floorSelectorAdapter.setSelectPos(floorSelectorAdapter.getKeyWorkPos() - 1);
                    cmsFloorGet(data);
                }
                //floor_selector_rv.smoothScrollToPosition(0);
                break;
            case R.id.iv_nav_down:
                if(floorSelectorAdapter.getKeyWorkPos() != floorSelectorData.size() - 1){
                    FloorSelectorBean.Data data = (FloorSelectorBean.Data) floorSelectorAdapter.getData().get(floorSelectorAdapter.getKeyWorkPos() + 1);
                    floorSelectorAdapter.setSelectPos(floorSelectorAdapter.getKeyWorkPos() + 1);
                    cmsFloorGet(data);
                }
                //floor_selector_rv.smoothScrollToPosition(floorSelectorData.size() - 1);
                break;
            case R.id.ly_search:
                start(FloorSearchFragment.getInstance(appData,title.getText().toString()));
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            appData = getArguments().getLong("appData");
        }
        initRecycleView();
        getFloorStyle();
    }

    private void initRecycleView() {
        rv_form_container.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        if (rv_form_container.getItemDecorationCount() == 0) {
            rv_form_container.addItemDecoration(new GridItemDecoration.Builder(getContext())
                    .horSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .verSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .showLastDivider(true)
                    .build());
        }
        floorCategoryGridAdapter = new FloorCategoryGridAdapter(this.getContext(), null);
        floorCategoryGridAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                FloorStoreListBean.Data item = (FloorStoreListBean.Data) adapter.getData().get(i);
                goToShopDetail(item.getStoreOperateType(), item.getBindStoreId());
            }
        });
        rv_form_container.setAdapter(floorCategoryGridAdapter);

        floor_selector_rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        floorSelectorAdapter = new FloorSelectorAdapter(this.getContext(), null);
        floorSelectorAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                FloorSelectorBean.Data data = (FloorSelectorBean.Data) adapter.getData().get(i);
                floorSelectorAdapter.setSelectPos(i);
                cmsFloorGet(data);
            }
        });
        floor_selector_rv.setAdapter(floorSelectorAdapter);

        rv_category_filter.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        floorSelectorTabAdapter = new FloorSelectorTabAdapter(this.getContext(), null);
        floorSelectorTabAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                FloorSelectorBean.Data data = (FloorSelectorBean.Data) adapter.getData().get(i);
                floorSelectorTabAdapter.setSelectPos(i);
                cmsFloorGet(data);
            }
        });
        rv_category_filter.setAdapter(floorSelectorTabAdapter);

        rv_horizontal_container.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        if (rv_horizontal_container.getItemDecorationCount() == 0) {
            rv_horizontal_container.addItemDecoration(new GridItemDecoration.Builder(getContext())
                    .horSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .verSize(getContext().getResources().getDimensionPixelSize(R.dimen.dp_24))
                    .showLastDivider(true)
                    .build());
        }
        floorCategoryTabGridAdapter = new FloorCategoryTabGridAdapter(this.getContext(), null);
        floorCategoryTabGridAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                FloorStoreListBean.Data item = (FloorStoreListBean.Data) adapter.getData().get(i);
                goToShopDetail(item.getStoreOperateType(), item.getBindStoreId());
            }
        });
        rv_horizontal_container.setAdapter(floorCategoryTabGridAdapter);
    }

    private void getFloorStyle() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getFloorStyle(appData)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    floorStyle = result.getData().getStyle();
                    if(!StringUtil.isEmpty(result.getData().getName())){
                        title.setText(result.getData().getName());
                    }
                    if(!StringUtil.isEmpty(result.getData().getImgUrl())){
                        Glide.with(getContext()).asBitmap().load(result.getData().getImgUrl()).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                Drawable drawable = new BitmapDrawable(resource);
                                nav_bg.setBackground(drawable);
                            }
                        });
                    }else {
                        nav_bg.setBackgroundResource(R.mipmap.floor_nav_bg);
                    }
                    cmsFloorList();

                }, throwable -> {
                    cmsFloorList();
                    Log.v("asdasdasda",throwable.getMessage());
                });
    }

    private void cmsFloorGet(FloorSelectorBean.Data floorSelectorData) {
        floor_name.setText(floorSelectorData.getCode()+" "+floorSelectorData.getName());
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("navId", appData);
        filters.put("detailId", floorSelectorData.getId());
        filters.put("status", "1");
        options.put("filters", filters);

        RetrofitClient.getInstance()
                .getNewApiService()
                .cmsFloorGet(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    List<FloorStoreListBean.Data> data = result.getData();
                    if(floorStyle == 0){
                        if (floorCategoryTabGridAdapter != null) {
                            floorCategoryTabGridAdapter.setNewData(data);
                        }
                    }else if (floorStyle == 1){
                        if (floorCategoryGridAdapter != null) {
                            floorCategoryGridAdapter.setNewData(data);
                        }
                    }
                }, throwable -> {
                    Log.v("asdasdasda",throwable.getMessage());
                });
    }

    List<FloorSelectorBean.Data> floorSelectorData = new ArrayList<>();
    private void cmsFloorList() {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("navId", appData);
        options.put("filters", filters);

        RetrofitClient.getInstance()
                .getNewApiService()
                .cmsFloorList(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    floorSelectorData = result.getData();
                    if(!floorSelectorData.isEmpty()){
                        if(floorStyle == 0){
                            Collections.reverse(floorSelectorData);
                            cmsFloorGet(floorSelectorData.get(0));
                            ly_horizontal_nav.setVisibility(View.VISIBLE);
                            cv_floor_nav.setVisibility(View.GONE);
                            if (floorSelectorTabAdapter != null) {
                                floorSelectorTabAdapter.setKeyWorkPos(0);
                                floorSelectorTabAdapter.setNewData(floorSelectorData);
                            }
                        }else if (floorStyle == 1){
                            cmsFloorGet(floorSelectorData.get(floorSelectorData.size() - 1));
                            ly_vertical_nav.setVisibility(View.VISIBLE);
                            if (floorSelectorAdapter != null) {
                                floorSelectorAdapter.setKeyWorkPos(floorSelectorData.size() - 1);
                                floorSelectorAdapter.setNewData(floorSelectorData);
                            }
                            if (floor_selector_rv != null) {
                                floor_selector_rv.smoothScrollToPosition(floorSelectorData.size() - 1);
                            }
                        }
                    }
                }, throwable -> {
                    Log.v("asdasdasda",throwable.getMessage());
                });
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(int operateType, long storeId) {
        switch (operateType) {
            case 0: // 到家商家
                start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                break;
            case 3: // 服务类商家
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                start(new GroupFragment());
                break;
        }
    }
}
