package com.yijiago.ecstore.activities;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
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
import com.yijiago.ecstore.activities.adapter.FloorSearchAdapter;
import com.yijiago.ecstore.activities.adapter.FloorSelectorAdapter;
import com.yijiago.ecstore.activities.adapter.FloorSelectorTabAdapter;
import com.yijiago.ecstore.activities.bean.FloorSelectorBean;
import com.yijiago.ecstore.activities.bean.FloorStoreListBean;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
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

//楼层导航
public class FloorSearchFragment extends BaseFragment {

    @BindView(R.id.rv_search_list)
    RecyclerView rv_search_list;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.et_keyword)
    EditText mKeywordET;

    private long appData;
    private String storeName;
    FloorSearchAdapter floorSearchAdapter;

    public static FloorSearchFragment getInstance(long appData, String storeName) {
        FloorSearchFragment fragment = new FloorSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("appData", appData);
        bundle.putString("storeName", storeName);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_nav)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.white)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.floor_search_fragment;
    }

    @OnClick({R.id.iv_back})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            appData = getArguments().getLong("appData");
            storeName = getArguments().getString("storeName");
        }
        initRecycleView();
        if(!StringUtil.isEmpty(storeName)){
            title.setText(storeName);
        }

        AppUtil.showSoftInputMethod(getContext(),mKeywordET);
        mKeywordET.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    cmsFloorGet(mKeywordET.getText().toString().trim());
                    AppUtil.hideSoftInputMethod(getContext(), mKeywordET);
                    return true;
                }
                return false;
            }
        });
    }

    private void initRecycleView() {

        rv_search_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        floorSearchAdapter = new FloorSearchAdapter(this.getContext(), null);
        floorSearchAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                FloorStoreListBean.Data item = (FloorStoreListBean.Data) adapter.getData().get(i);
                goToShopDetail(item.getStoreOperateType(), item.getBindStoreId());
            }
        });
        rv_search_list.setAdapter(floorSearchAdapter);

    }

    private void cmsFloorGet(String name) {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("navId", appData);
        filters.put("name", name);
        filters.put("status", "1");
        options.put("filters", filters);

        RetrofitClient.getInstance()
                .getNewApiService()
                .cmsFloorGet(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    List<FloorStoreListBean.Data> data = result.getData();
                    if (floorSearchAdapter != null) {
                        floorSearchAdapter.setNewData(data);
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
