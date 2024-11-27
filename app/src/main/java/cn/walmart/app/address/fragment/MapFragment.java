package cn.walmart.app.address.fragment;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.CameraPosition;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.address.model.PoiInfo;
import cn.walmart.app.address.widget.MapAddressItem;
import cn.walmart.app.address.widget.ShopAddressSearchBar;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.order.o2ohome.model.ShopInfo;
import cn.walmart.app.platform.home.selectcity.activities.SelectCityActivity;
import cn.walmart.app.widget.App;
import cn.walmart.app.widget.listener.OnSingleClickListener;
import cn.walmart.app.widget.listview.AbsListViewAdapter;
import cn.walmart.app.widget.listview.StickListView;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.OnClick;
import pub.devrel.easypermissions.EasyPermissions;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 地图 - 选择收货地址
 */
public class MapFragment extends BaseFragment implements AMap.OnCameraChangeListener,
        LocationManager.LocationHandler, PoiSearch.OnPoiSearchListener {

    public static final int TYPE_SELECT_POI = 0; //选择地址
    public static final int REQUEST_CODE_SELECT_CITY = 1;

    //返回的数据
    public static final String POI = "com.yijiago.POI"; //poi信息

    //适配器
    private MapAdapter mAdapter;

    //地图空视图
    private View mEmptyView;

    //地图
    private MapView mMapView;
    private AMap mMap;

    //搜索栏
    private ShopAddressSearchBar mSearchBar;
    //搜索栏城市名称
    private TextView city_name;

    //当前定位错误
    private int mLocationError;

    //当前坐标
    private LatLng mLatLng;

    //当前定位地址
    private String mAddress;

    //是否正在定位
    private boolean mLocating;

    //是否已定位
    private boolean mLocated = false;

    //地址搜索api
    private PoiSearch mPoiSearch;

    //周边信息
    private ArrayList<PoiInfo> mPoiInfos;

    //是否已拖拽过
    private boolean mDragged;

    //是否在拖拽
    private boolean mDragging = false;

    //是否已加载店铺(现在加地址不分到家不到家，不用框定范围)
    //private boolean mLoadShop;

    @BindView(R.id.list_view)
    StickListView mListView;

    @BindView(R.id.iv_goback)
    ImageView goback;

    //当前第几页
    protected int mCurPage;

    /*//打开
    public static void open(Fragment fragment, LatLng latLng, String address, int requestCode){

        Intent intent = AppBaseActivity.getIntentWithFragment(fragment.getContext(), MapFragment.class);
        if(latLng != null){
            intent.putExtra("latlng", latLng);
            intent.putExtra("address", address);
        }
        fragment.startActivityForResult(intent, requestCode);
    }*/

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
    protected int getLayoutId() {
        return R.layout.map_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        LatLng latLng = LocationManager.getInstance().getLatLng();
        if (latLng != null) {
            mLatLng = ShareInfo.getInstance().getLatLng();
        }
        mAddress = getArguments().getString("address");

        mSearchBar = findViewById(R.id.search_bar);
        city_name = findViewById(R.id.city_name);
        mSearchBar.setTranslucentView(findViewById(R.id.translucent_view));
        mSearchBar.setFragment(this);
        mSearchBar.setFragmentContainer((FrameLayout) findViewById(R.id.fragment_container));
        mSearchBar.setAddressSearchHandler(new AddressSearchFragment.AddressSearchHandler() {
            @Override
            public void onSelectAddress(PoiInfo info) {
                selectAddress(info);
            }
        });
        String selectCity = ShareInfo.getInstance().getSelectCity();
        city_name.setText(TextUtils.isEmpty(selectCity) ? "请选择" : selectCity);
        city_name.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                checkCity();
            }
        });

        mMapView = findViewById(R.id.map_view);
        mMapView.setVisibility(View.INVISIBLE);
        mMapView.onCreate(savedInstanceState);
        mMap = mMapView.getMap();
        mMap.setOnMapTouchListener(new AMap.OnMapTouchListener() {
            @Override
            public void onTouch(MotionEvent motionEvent) {
                mDragging = true;
            }
        });
        mMap.setOnCameraChangeListener(this);

        locate();
        mAdapter = new MapAdapter(getContext());
        mListView.setAdapter(mAdapter);
    }

    @OnClick({R.id.iv_goback})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + v.getId());
        }

    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        //键盘事件
        /*KeyboardVisibilityEvent.setEventListener(mActivity, new KeyboardVisibilityEventListener() {
            @Override
            public void onVisibilityChanged(boolean isOpen) {
                mSearchBar.setKeyboardVisible(isOpen);
            }
        });*/
    }

    public void checkCity() {
        Intent intent = new Intent(getContext(), SelectCityActivity.class);
        intent.putExtra("form", "mapFragment");
        startActivityForResult(intent, REQUEST_CODE_SELECT_CITY);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_SELECT_CITY:

                    ShareInfo info = ShareInfo.getInstance();
                    city_name.setText(info.getSelectCity());
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mMapView != null) {
            mMapView.onDestroy();
        }
        LocationManager.getInstance().removeHandler(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mMapView != null) {
            mMapView.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mMapView != null) {
            mMapView.onPause();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mMapView != null) {
            mMapView.onSaveInstanceState(outState);
        }
    }

    @Override
    public void onCameraChange(CameraPosition cameraPosition) {
    }

    @Override
    public void onCameraChangeFinish(CameraPosition cameraPosition) {

        if (mDragging) {
            mDragged = true;
            refresh();
        }
    }

    //刷新
    private void refresh() {
        mDragged = true;
        mCurPage = App.HttpFirstPage - 1;
        mLatLng = mMap.getCameraPosition().target;
        if (mPoiInfos != null) {
            mPoiInfos.clear();
        }
        mAdapter.setLoadMoreEnable(true);
        mAdapter.setShouldDisplayEmptyView(false);
        mAdapter.loadMoreComplete(true);
    }

    //定位
    private void locate() {
        if (mLocating)
            return;

        if (mLatLng != null) {
            mLocated = true;
            mLocating = false;
            mLocationError = LocationManager.ERROR_NOT;
            onLocateFinish();
        } else {
            mLocated = false;
            LocationManager.getInstance().addLocationHandler(this);
            LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
                @Override
                public BaseFragment getFragment() {
                    return MapFragment.this;
                }
            });
        }
    }

    //定位结束
    private void onLocateFinish() {

        if (mLocated) {
            mCurPage = App.HttpFirstPage;
            if (mLocationError != LocationManager.ERROR_NOT) {
                mAdapter.setLoadMoreEnable(false);
                mAdapter.setShouldDisplayEmptyView(true);
                mAdapter.notifyDataSetChanged();
            } else {
                mMapView.setVisibility(View.VISIBLE);
                mMap.moveCamera(CameraUpdateFactory.changeLatLng(mLatLng));
                mMap.moveCamera(CameraUpdateFactory.zoomBy(12));
                searchNear();
            }
        }
    }

    @Override
    public void onLocationManagerAddressChange() {

    }

    @Override
    public void onLocationManagerStart() {
        if (!LocationManager.getInstance().shouldCallAddressChange()) {

            mLocationError = LocationManager.ERROR_NOT;
            mLocating = true;
        }
    }

    @Override
    public void onLocationManagerFinish() {
        mLocating = false;
        LocationManager.getInstance().removeHandler(this);
        mLocated = true;
        LocationManager manager = LocationManager.getInstance();
        mLocationError = manager.getError();
        mAddress = manager.getAddress();
        mLatLng = manager.getLatLng();
        onLocateFinish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[]
            grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, LocationManager.getInstance());
    }

    //搜索周边
    private void searchNear() {
        if (mPoiSearch != null) {
            mPoiSearch.setOnPoiSearchListener(null);
        }

        PoiSearch.Query query = new PoiSearch.Query("",
                "", "");
        query.setPageNum(mCurPage);
        query.setPageSize(10);
        mPoiSearch = new PoiSearch(getContext(), query);
        mPoiSearch.setOnPoiSearchListener(this);
        mPoiSearch.setBound(new PoiSearch.SearchBound(new LatLonPoint(mLatLng.latitude, mLatLng.longitude),
                1000));
        mPoiSearch.searchPOIAsyn();
    }

    @Override
    public void onPoiSearched(PoiResult poiResult, int i) {
        if (i == 1000 && poiResult != null) {
            if (mPoiInfos == null) {
                mPoiInfos = new ArrayList<>();
//                AMapLocation location = LocationManager.getInstance().getLocation();
//                PoiItem item = new PoiItem("", new LatLonPoint(mLatLng.latitude, mLatLng.longitude), mAddress,
//                        location.getAddress());
//                PoiInfo info = new PoiInfo(item);
//                info.support = isInside(mLatLng.latitude, mLatLng.longitude);
//                mPoiInfos.add(info);
            }
            ArrayList<PoiItem> poiItems = poiResult.getPois();
            int count = 0;
            if (poiItems != null) {
                count = poiItems.size();
                for (PoiItem item : poiItems) {
                    PoiInfo info = new PoiInfo(item);
                    LatLonPoint point = item.getLatLonPoint();
                    info.support = true;
                    mPoiInfos.add(info);
                }
            }
            if (count > 0) {
                mAdapter.loadMoreComplete(count >= poiResult.getQuery().getPageSize());
            } else {
                mAdapter.setLoadMoreEnable(false);
                mAdapter.setShouldDisplayEmptyView(true);
                mAdapter.notifyDataSetChanged();
            }
        } else {
            if (mPoiInfos != null && mPoiInfos.size() > 0) {
                mCurPage--;
                mAdapter.loadMoreComplete(false);
            } else {
                mAdapter.setLoadMoreEnable(false);
                mAdapter.setShouldDisplayEmptyView(true);
                mAdapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    //当前地址是否在服务范围内
    private boolean isInside(double latitude, double longitude) {
        ArrayList<ShopInfo> shopInfos = ShareInfo.getInstance().shopInfos;
        LatLng latLng = new LatLng(latitude, longitude);

        if (shopInfos != null && shopInfos.size() > 0) {
            for (ShopInfo info : shopInfos) {
                if (info.isInside(latLng)) {
                    return true;
                }
            }
        } else {
            return ShareInfo.getInstance().getConfirmShopInfo().isInside(latLng);
        }
        return false;
    }

    //选择地址
    private void selectAddress(PoiInfo info) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(POI, info);
        setFragmentResult(TYPE_SELECT_POI, bundle);
        pop();
    }

    //适配器
    private class MapAdapter extends AbsListViewAdapter {

        public MapAdapter(@NonNull Context context) {
            super(context);

            //setEmptyView(LayoutInflater.from(getContext()).inflate(R.layout.map_emtpy_view, null));
        }

        @Override
        public boolean loadMoreEnableForData(int count) {
            return true;
        }

        @Override
        public void onLoadMore() {
            if (mLocated) {
                //mCurPage++;
                searchNear();
            } else {
                locate();
            }
        }

        @Override
        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.map_address_item, parent, false);
            }
            MapAddressItem item = (MapAddressItem) convertView;
            item.setCurrent(!mDragged && indexInSection == 0);
            item.setPoiInfo(mPoiInfos.get(indexInSection));

            return convertView;
        }

        @Override
        public int numberOfItemInSection(int section) {
            return mPoiInfos == null ? 0 : mPoiInfos.size();
        }

        @Override
        public void onItemClick(int indexInSection, int section, View view) {
            PoiInfo info = mPoiInfos.get(indexInSection);
            if (!info.support) {
                showToast("该地址附近暂无服务门店，请重新选择!");
                return;
            }

            selectAddress(info);
        }

        @Override
        protected void onEmptyViewDisplay(View emptyView) {
            TextView textView = emptyView.findViewById(R.id.text);
            if (mLocationError == LocationManager.ERROR_NOT) {
                textView.setText("正在定位您当前地址！");
            } else {
                textView.setText("定位失败，请选择搜索地址！");
            }
        }
    }
}
