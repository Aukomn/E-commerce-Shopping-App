package cn.walmart.app.wemother.address.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.wemother.address.model.PoiInfo;
import cn.walmart.app.wemother.address.permission.ApplyPermission;
import cn.walmart.app.wemother.address.permission.ProxyApplyPermissions;
import cn.walmart.app.wemother.address.widget.ShopAddressSearchBar;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemwidget.dialog.AskDialog;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemhome.selectcity.activities.SelectCityActivity;
import cn.walmart.app.wemutil.constant.AppConstant;
import cn.walmart.app.wemwidget.listener.OnSingleClickListener;
import cn.walmart.app.wemwidget.recyclerview.NoRecyclerView;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import pub.devrel.easypermissions.EasyPermissions;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 超市到家地址选择
 */
public class LocationFragment extends BaseFragment implements PoiSearch.OnPoiSearchListener,
        LocationManager.LocationHandler, ApplyPermission {

    public static final int TYPE_SELECT_POI = 0; //选择地址
    public static final int REQUEST_CODE_SELECT_CITY = 1;
    //返回的数据
    public static final String POI = "com.yijiago.POI"; //poi信息

    public static LocationFragment newInstance() {
        Bundle bundle = new Bundle();
        LocationFragment fragment = new LocationFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private static final int REQUEST_CODE_OPEN_GPS = 3;

    //搜索栏
    private ShopAddressSearchBar mSearchBar;
    //搜索栏城市名称
    private TextView city_name;

    //当前定位错误
    private int mLocationError;

    //当前坐标
    private LatLng mLatLng;

    //是否正在定位
    private boolean mLocating;

    //地址搜索api
    private PoiSearch mPoiSearch;

    //周边信息
    private ArrayList<PoiInfo> mPoiInfos;

    //当前第几页
    protected int mCurPage;
    /** 附近点列表 */
    @BindView(R.id.rv_location_list)
    NoRecyclerView rv_location_list;
    @BindView(R.id.ll_nearby_addresses)
    LinearLayout ll_nearby_addresses;
    /** 未开启定位页面 */
    @BindView(R.id.no_permission)
    LinearLayout no_permission;

    /** 附近地址adapter */
    LocationListItemAdapter locationListItemAdapter;

    private ProxyApplyPermissions mProxyApplyPermissions;

    @Override
    protected int getLayoutId() {
        return R.layout.location_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.tv_load_location, R.id.tv_open_positioning,})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_open_positioning:
                doApplyPermissions(getActivity());
                break;
            case R.id.tv_load_location:
                if (!locationAndGpsEnable()) {
                    new AskDialog(getActivity())
                            .setDialogTitle("提示")
                            .setContent("获取当前地理位置失败，请确定您已打开定位服务")
                            .setLeftText("取消")
                            .setRightText("设置")
                            .withRightClick(new AskDialog.ClickListener() {
                                @Override
                                public void onClick(Dialog dialog) {
                                    dialog.dismiss();
                                    doApplyPermissions(getActivity());
                                }
                            })
                            .show();
                } else {
                    applyPermissionSuccess();
                }
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + v.getId());
        }

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        setNoPermissionVisible(4);
        if (mProxyApplyPermissions != null) {
            mProxyApplyPermissions.onSupportVisible();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mProxyApplyPermissions = new ProxyApplyPermissions(this);
        mSearchBar = findViewById(R.id.search_bar);
        city_name = findViewById(R.id.city_name);
        mSearchBar.setTranslucentView(findViewById(R.id.translucent_view));
        mSearchBar.setFragment(this);
        FrameLayout fragmentContainer = findViewById(R.id.fragment_container);
        mSearchBar.setFragmentContainer(fragmentContainer);
        mSearchBar.setAddressSearchHandler(new AddressSearchFragment.AddressSearchHandler() {
            @Override
            public void onSelectAddress(PoiInfo info) {
                selectPoiInfo(info);
            }
        });
//        if (!StringUtil.isEmpty(ShareInfo.getInstance().getSelectCity())) {
//            city_name.setText(ShareInfo.getInstance().getSelectCity());
//        }
        ShareInfo.getInstance().setSelectCity(null);
        setSelectLocationCity();
        city_name.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                checkCity();
            }
        });
        ll_nearby_addresses.setVisibility(View.VISIBLE);
        rv_location_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        locationListItemAdapter = new LocationListItemAdapter(null);
        rv_location_list.setAdapter(locationListItemAdapter);
        locationListItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                PoiInfo info = locationListItemAdapter.getData().get(i);
                selectPoiInfo(info);
            }
        });
        if (locationAndGpsEnable()) {
            startLocation(1);
        } else {
            setNoPermissionVisible(2);
        }
    }

    public void checkCity() {
        Intent intent = new Intent(getContext(), SelectCityActivity.class);
        startActivityForResult(intent, REQUEST_CODE_SELECT_CITY);
        mProxyApplyPermissions.setToLocationSetting(true);
    }

    private void setSelectLocationCity() {
        String city = LocationManager.getInstance().getCity();
        String areaCode = LocationManager.getInstance().getAreaCode();
        if (!TextUtils.isEmpty(city) && !TextUtils.isEmpty(areaCode) && areaCode.length() >= 6) {
            ShareInfo.getInstance().setSelectCity(new CityChoiceInfo(city, areaCode.substring(0, 4) + "00"));
            setSelectCityName(city);
        }
    }

    private void setSelectCityName(String city) {
        String shortCity;
        if (city.length() <= 4) {
            shortCity = city;
        } else {
            shortCity = city.substring(0, 3) + "…";
        }
        city_name.setText(shortCity);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_SELECT_CITY:
                    CityChoiceInfo choiceCity = ShareInfo.getInstance().getSelectCity();
                    if (choiceCity != null && !TextUtils.isEmpty(choiceCity.getCityName())) {
                        String cityName = city_name.getText().toString();
                        setSelectCityName(choiceCity.getCityName());
                        String searchText = mSearchBar.getEditText().getText().toString().trim();
                        if (!TextUtils.isEmpty(cityName) && !cityName.equals(choiceCity.getCityName())
                                && !TextUtils.isEmpty(searchText)) {
                            mSearchBar.search();
                        }
                    }
                    break;
                case REQUEST_CODE_OPEN_GPS:
                    startLocation(3);
                    break;
            }
        }
    }

    private void setNoPermissionVisible(int source) {
        if (locationAndGpsEnable()) {
            ll_nearby_addresses.setVisibility(View.VISIBLE);
            no_permission.setVisibility(View.GONE);
        } else {
            ll_nearby_addresses.setVisibility(View.GONE);
            no_permission.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void doApplyPermissions(Activity activity) {
        mProxyApplyPermissions.doApplyPermissions(activity);
    }

    @Override
    public void applyPermissionSuccess() {
        setNoPermissionVisible(1);
        showLoading();
        startLocation(5);
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            try {
                switch (requestCode) {
                    case REQUEST_CODE_OPEN_GPS:
                        startLocation(3);
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + requestCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onDestroy() {
        setSelectLocationCity();
        EventBus.getDefault().unregister(this);
        LocationManager.getInstance().removeHandler(this);
        super.onDestroy();
    }

    /** 定位权限和gps定位都开启 */
    private boolean locationAndGpsEnable() {
        return LocationManager.getInstance().locationAndGpsEnable();
    }

    public void startLocation(int source) {
        if (mLocating) return;
        setNoPermissionVisible(3);
        LocationManager.getInstance().addLocationHandler(this);
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public BaseFragment getFragment() {
                return LocationFragment.this;
            }
        });
    }

    //定位结束
    private void onLocateFinish() {
        mPoiInfos = null;
        mCurPage = AppConstant.HttpFirstPage - 1;
        if (mLocationError == LocationManager.ERROR_NOT) {
            searchNear();
        }
    }

    public class LocationListItemAdapter extends BaseQuickAdapter<PoiInfo, BaseViewHolderExt> {

        public LocationListItemAdapter(@Nullable List<PoiInfo> data) {
            super(R.layout.address_location_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PoiInfo item) {
            int position = helper.getLayoutPosition();
            helper.setVisible(R.id.divider, position != (getItemCount() - 1));
            helper.setText(R.id.tv_location_poi, Html.fromHtml(position == 0
                            ? "<font color='#5C6163'>[当前位置]</font>" + item.poiItem.getTitle() : item.poiItem.getTitle()))
                    .setText(R.id.tv_location_detail, item.poiItem.getSnippet());
        }
    }

    @Override
    public void onLocationManagerAddressChange() {
        hideLoading();
        Log.v("sdaa", "111onLocationManagerAddressChange==");
        CityChoiceInfo selectCity = ShareInfo.getInstance().getSelectCity();
        if (selectCity != null && !TextUtils.isEmpty(selectCity.getCityName())) {
            setSelectCityName(selectCity.getCityName());
        } else {
            setSelectLocationCity();
        }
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
        hideLoading();
        mLocating = false;
        LocationManager manager = LocationManager.getInstance();
        mLocationError = manager.getError();
        mLatLng = manager.getLatLng();
        LocationManager.getInstance().generateLocationAddressInfo();
        onLocationManagerAddressChange();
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

        if (mCurPage == 0) {
            mCurPage = 1;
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
            }
            ArrayList<PoiItem> poiItems = poiResult.getPois();
            if (poiItems != null) {
                for (PoiItem item : poiItems) {
                    PoiInfo info = new PoiInfo(item);
                    mPoiInfos.add(info);
                }
            }
            if (mPoiInfos != null && mPoiInfos.size() > 0) {
                locationListItemAdapter.setNewData(mPoiInfos);
                CityChoiceInfo selectCity = ShareInfo.getInstance().getSelectCity();
                if (selectCity != null && !TextUtils.isEmpty(selectCity.getCityName())) {
                    setSelectCityName(selectCity.getCityName());
                }
            }
        } else {
            mCurPage--;
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    private void selectPoiInfo(PoiInfo info) {
        new Handler(Looper.getMainLooper()).post(() -> {
            Bundle bundle = new Bundle();
            bundle.putParcelable(POI, info);
            setFragmentResult(TYPE_SELECT_POI, bundle);
            pop();
        });
    }


}
