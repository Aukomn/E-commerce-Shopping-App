package com.yijiago.ecstore.order.groupbuy.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.ShopAddressSelectFragment;
import com.yijiago.ecstore.address.widget.ShopAddressSelectLocationItem;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.App;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: SearchSelfStationFragment
 * Description: 搜多选择自提点
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.fragment
 * @date 2021/6/28 2:38 PM
 */
public class SearchSelfStationFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener,
        PoiSearch.OnPoiSearchListener, LocationManager.LocationHandler {
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    //要编辑的地址信息
    public static final String EDIT_SELF_ADDRESS_INFO = "com.yijiago.EDIT_SELF_ADDRESS_INFO";
    private static final String KEY_PROMOTION_ID = "promotionId";

    private SelfStationAdapter mSelfStationAdapter;

    private int page = 1;

    private String promotionId;

    //是否正在定位
    private boolean mLocating;

    //当前定位地址
    private String mAddress;

    private TextView tvLocationTitle;


    public static SearchSelfStationFragment newInstance(String promotionId) {
        Bundle bundle = new Bundle();
        bundle.putString(KEY_PROMOTION_ID, promotionId);
        SearchSelfStationFragment fragment = new SearchSelfStationFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.group_buy_search_selfstation_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initRecyclerView();
        promotionId = getArguments().getString(KEY_PROMOTION_ID);
        LocationManager.getInstance().addLocationHandler(this);
        locate();
        getSelfStationList(true);
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);

        mContainerRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mSelfStationAdapter = new SelfStationAdapter(null, this.getContext());
        mSelfStationAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        mSelfStationAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        mSelfStationAdapter.setEnableLoadMore(true);
        mSelfStationAdapter.setHeaderView(initHeaderView());
        mContainerRV.setAdapter(mSelfStationAdapter);
    }


    /**
     * 初始化头部view
     */
    private View initHeaderView() {
        View mHeaderView = View.inflate(getContext(), R.layout.group_buy_search_selfstation_header, null);
        tvLocationTitle = mHeaderView.findViewById(R.id.title);
        ImageView ivLocationIcon = mHeaderView.findViewById(R.id.iv_location_icon);
        ivLocationIcon.setImageResource(R.mipmap.map_red_min);
        mHeaderView.findViewById(R.id.iv_refresh_icon).setVisibility(View.VISIBLE);
        mHeaderView.findViewById(R.id.v_line).setVisibility(View.GONE);
        SeaEditText etKeyWord = mHeaderView.findViewById(R.id.et_keyword);
        TextView tvTryAgain = mHeaderView.findViewById(R.id.try_again);
        tvTryAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvLocationTitle.setText("定位中...");
                //刷新地址
                locate();
            }
        });
        etKeyWord.setInputType(InputType.TYPE_NULL);
        etKeyWord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                start(new ShopAddressSelectFragment());
            }
        });

        /*etKeyWord.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    return true;
                }
                return false;
            }
        });*/

        return mHeaderView;
    }

    //定位
    private void locate() {
        if (mLocating) {
            return;
        }
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public BaseFragment getFragment() {
                return SearchSelfStationFragment.this;
            }
        });
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.tv_address_choice:
                    SearchSelfStationBean.SelfStationItem item = mSelfStationAdapter.getItem(position);
                    if (item != null) {
                        savePickUpInfo(item);
                    }
                    break;
            }
        };
    }

    /**
     * 获取自提地址
     */
    @SuppressLint("CheckResult")
    private void getSelfStationList(boolean loading) {
        if (loading) {
            showLoading();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", page);
        map.put("pageSize", 10);
        map.put("promotionId", promotionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getSearchSelfPosition(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    bindData(searchResult.getSelfStationList());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    mSelfStationAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 绑定数据
     */
    private void bindData(List<SearchSelfStationBean.SelfStationItem> itemList) {
        refreshLayout.finishRefresh();//完成刷新
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
            refreshLayout.finishLoadMore();
            refreshLayout.finishRefresh();
            if (page == 1) {
                mSelfStationAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
        } else {
            refreshLayout.setEnableLoadMore(true);
        }
        if (itemList == null) {
            return;
        }
        if (page == 1) {
            mSelfStationAdapter.setNewData(itemList);
        } else {
            mSelfStationAdapter.addData(itemList);
        }
    }

    /**
     * 保存自提点信息
     */
    @SuppressLint("CheckResult")
    private void savePickUpInfo(SearchSelfStationBean.SelfStationItem item) {
        if (TextUtils.isEmpty(item.getId() + "")) {
            return;
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("pickupAddressId", item.getId());
        RetrofitClient.getInstance().getNewApiService()
                .savePickUpInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    hideLoading();
                    final Bundle bundle = new Bundle();
                    bundle.putParcelable(EDIT_SELF_ADDRESS_INFO, item);
                    setFragmentResult(Activity.RESULT_OK, bundle);
                    pop();
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        page++;
        getSelfStationList(false);
    }

    @Override
    public void onRefresh(@NonNull RefreshLayout refreshLayout) {
        page = 1;
        getSelfStationList(false);
    }

    @Override
    public void onPoiSearched(PoiResult poiResult, int i) {

    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    @Override
    public void onLocationManagerAddressChange() {
        page = 1;
        getSelfStationList(true);
        if(tvLocationTitle != null){
            tvLocationTitle.setText(ShareInfo.getInstance().getAddress());
        }
    }

    @Override
    public void onLocationManagerStart() {
        if (!LocationManager.getInstance().shouldCallAddressChange()) {
            mLocating = true;
        }
    }

    @Override
    public void onLocationManagerFinish() {
        mLocating = false;
        LocationManager manager = LocationManager.getInstance();
        mAddress = manager.getAddress();
        tvLocationTitle.setText(mAddress);
    }


    static class SelfStationAdapter extends BaseQuickAdapter<SearchSelfStationBean.SelfStationItem, BaseViewHolderExt> {
        private final Context mContext;

        public SelfStationAdapter(@Nullable List<SearchSelfStationBean.SelfStationItem> data, Context context) {
            super(R.layout.group_buy_search_self_station_item, data);
            this.mContext = context;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, SearchSelfStationBean.SelfStationItem item) {
            holder.setText(R.id.tv_shop_name, item.getOrgName());
            holder.setText(R.id.tv_distance, "距您" + item.getDistance() +"km");
            holder.setText(R.id.tv_detail_address, item.getProvince() + "" + item.getCity() +
                    "" + item.getRegion() + "" + item.getDetailAddress());
            if (holder.getLayoutPosition() == 1) {
                holder.setVisible(R.id.tv_min_distance, true);
            } else {
                holder.setGone(R.id.tv_min_distance, false);
            }
            holder.loadImage(R.id.iv_cover, mContext, item.getLogo());
            holder.addOnClickListener(R.id.tv_address_choice);
        }
    }
}
