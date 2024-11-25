package cn.walmart.app.address.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.address.AddressManager;
import cn.walmart.app.address.bean.AddressInfo;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.address.model.PoiInfo;
import cn.walmart.app.address.widget.ShopAddressItem;
import cn.walmart.app.address.widget.ShopAddressSearchBar;
import cn.walmart.app.address.widget.ShopAddressSelectLocationItem;
import cn.walmart.app.address.widget.ShopNearAddressItem;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.location.CurrentAddressInfo;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.o2ohome.fragment.HomeCheckoutFragment;
import cn.walmart.app.order.o2ohome.model.ShopInfo;
import cn.walmart.app.platform.home.selectcity.activities.SelectCityActivity;
import cn.walmart.app.popup.CommonPopup;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.App;
import cn.walmart.app.widget.listener.OnSingleClickListener;
import cn.walmart.app.widget.listview.AbsListViewAdapter;
import cn.walmart.app.widget.listview.StickListView;
import cn.walmart.app.widget.recyclerView.NoRecyclerView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.viewHoler.ViewHolder;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 超市到家地址选择
 */
public class ShopAddressSelectFragment extends BaseFragment implements PoiSearch.OnPoiSearchListener,
        LocationManager.LocationHandler {

    //是否从确认订单页跳入
    boolean formCheckout = false;
    public static final String EXTRA_CHECKOUT_TYPE = "formCheckout";
    public static ShopAddressSelectFragment newInstance(boolean formCheckout) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(EXTRA_CHECKOUT_TYPE, formCheckout);
        ShopAddressSelectFragment fragment = new ShopAddressSelectFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static final int REQUEST_CODE_SELECT_CITY = 1;
    private static final int EDIT_ADDRESS = 2;
    private static final int REQUEST_CODE_OPEN_GPS = 3;
    public static final int EXPAND_SIZE = 3;

    //适配器
    private ShopAddressSelectAdapter mAdapter;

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

    //当前定位地址areaCode
    private String areaCode;
    //当前区名称
    public String areaName;
    //当前省名称
    public String provinceName;
    //当前省code
    public String provinceCode;
    //当前市名称
    public String cityName;
    //当前市code
    public String cityCode;

    //是否正在定位
    private boolean mLocating;

    //当前地址是否在服务范围内
    private boolean mOutside;

    //地址搜索api
    private PoiSearch mPoiSearch;

    //周边信息
    private ArrayList<PoiInfo> mPoiInfos;

    //地址信息
    //private ArrayList<AddressVO> mAddressInfos;
    List<AddressListItem> addressVOList;

    //地址是否展开
    private boolean mAddressExpand;

    //是否已选择地址，没选择地址时，如果首页的定位是失败的，用当前定位
    private boolean mAlreadySelectAddress;

    //是否已加载店铺
    private boolean mLoadShop;

    protected StickListView mListView;

    //当前第几页
    protected int mCurPage;
    List<String> stringList = new ArrayList<>();

    @BindView(R.id.rv_shipping_list)
    NoRecyclerView rv_shipping_list;

    @BindView(R.id.rv_location_list)
    NoRecyclerView rv_location_list;

    @BindView(R.id.tv_load_location)
    TextView tv_load_location;

    @BindView(R.id.rl_expand)
    RelativeLayout rl_expand;

    @BindView(R.id.tv_expand)
    TextView tv_expand;

    @BindView(R.id.tv_shipping_address)
    TextView tv_shipping_address;
    /** 配送信息布局 */
    @BindView(R.id.ll_delivery_info)
    LinearLayout ll_delivery_info;
    /** 配送姓名 */
    @BindView(R.id.tv_address_name)
    TextView tv_address_name;
    /** 配送手机号 */
    @BindView(R.id.tv_address_mobile)
    TextView tv_address_mobile;

    @BindView(R.id.ll_harvest_address)
    LinearLayout ll_harvest_address;

    @BindView(R.id.ll_current_address)
    LinearLayout ll_current_address;

    @BindView(R.id.ll_nearby_addresses)
    LinearLayout ll_nearby_addresses;

    @BindView(R.id.no_permission)
    LinearLayout no_permission;

    @BindView(R.id.tv_open_positioning)
    TextView tv_open_positioning;
    /** 定位失败布局 */
    @BindView(R.id.ll_location_fail)
    LinearLayout ll_location_fail;
    /** 定位失败提示 */
    @BindView(R.id.tv_location_fail)
    TextView tv_location_fail;


    /** 附近地址adapter */
    LocationListItemAdapter locationListItemAdapter;
    /** 收货地址adapter */
    AddressListItemAdapter addressListItemAdapter;
    /** 跳转到设置,返回不走回调,需要手动处理 */
    private boolean toLocationSetting = false;

    @Override
    protected int getLayoutId() {
        return R.layout.shop_address_select_fragment;
    }

    @OnClick({R.id.iv_goback, R.id.address_bottom, R.id.tv_load_location, R.id.rl_expand, R.id.tv_open_positioning, R.id.tv_re_location})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.address_bottom:
                String selectCity = ShareInfo.getInstance().getSelectCity();
                if (TextUtils.isEmpty(selectCity)) {
                    showToast("请先选择收货城市 ");
                } else {
                    AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                        editAddress(null);
                    });
                }
                break;
            case R.id.tv_load_location:
                showLoading();
                locate(false);
                break;
            case R.id.rl_expand:
                mAddressExpand = !mAddressExpand;
                tv_expand.setText(mAddressExpand ? "收起全部地址" : "展开更多地址");
                Drawable drawable = getDrawable(mAddressExpand ? R.mipmap.arrow_up_dark : R.mipmap
                        .arrow_down_dark);
                drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                tv_expand.setCompoundDrawables(null, null, drawable, null);
                setAddressDate();
                break;
            case R.id.tv_open_positioning:
                doApplyPermissions();
                break;
            case R.id.tv_re_location:
                if (!(locationEnable() && isGpsOPen(getContext()))) {
                    new PromptNewPopup(getContext())
                            .setTitle("提示")
                            .setContent("获取当前地理位置失败，请确定您已打开定位服务")
                            .setLeftText("取消")
                            .setRightText("设置")
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    doApplyPermissions();
                                }
                            })
                            .showPopupWindow();
                } else {
                    startLocation();
                }
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + v.getId());
        }

    }

    private void setAddressDate() {
        int showItem = mAddressExpand ? addressVOList.size() : EXPAND_SIZE;
        addressListItemAdapter.setNewData(addressVOList.subList(0, showItem));
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        if (toLocationSetting) {
            toLocationSetting = false;
            setNoPermissionVisible(1);
            if (locationEnable() && isGpsOPen(getContext())) {
                startLocation();
            }
        }
    }

    //获取颜色
    public @ColorInt
    int getColor(@ColorRes int colorRes) {
        return ContextCompat.getColor(getContext(), colorRes);
    }

    //获取drawable
    public Drawable getDrawable(@DrawableRes int drawableRes) {
        return ContextCompat.getDrawable(getContext(), drawableRes);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        if (getArguments() != null) {
            formCheckout = getArguments().getBoolean(EXTRA_CHECKOUT_TYPE);
        }

        mListView = findViewById(R.id.list_view);

        mListView.setBackgroundColor(getColor(R.color.color_f7f7f7));
        mSearchBar = findViewById(R.id.search_bar);
        if(formCheckout){
            mSearchBar.setVisibility(View.GONE);
            ll_nearby_addresses.setVisibility(View.GONE);
        }
        city_name = findViewById(R.id.city_name);
        mSearchBar.setTranslucentView(findViewById(R.id.translucent_view));
        mSearchBar.setFragment(this);
        mSearchBar.setFragmentContainer((FrameLayout) findViewById(R.id.fragment_container));
        mSearchBar.setAddressSearchHandler(new AddressSearchFragment.AddressSearchHandler() {
            @Override
            public void onSelectAddress(PoiInfo info) {
                LatLonPoint point = info.poiItem.getLatLonPoint();
                generateLocationAddress(new LatLng(point.getLatitude(), point
                                .getLongitude()), info.getProvinceName(), info.getProvinceCode(),
                        info.getCityName(), info.getCityCode(), info.getAdName(), info.getAdCode(),
                        info.poiItem.getTitle(), 1);
                pop();
            }
        });
        if (!StringUtil.isEmpty(ShareInfo.getInstance().getSelectCity())) {
            city_name.setText(ShareInfo.getInstance().getSelectCity());
        }
        city_name.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                checkCity();
            }
        });
        rv_shipping_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        addressListItemAdapter = new AddressListItemAdapter(null);
        rv_shipping_list.setAdapter(addressListItemAdapter);
        addressListItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                AddressListItem info = (AddressListItem) addressListItemAdapter.getData().get(i);
                AddressInfo addressInfo = AddressInfo.buildAddressInfo(info);
                generateDeliveryAddress(addressInfo);
                pop();
            }
        });
        addressListItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        rv_location_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        locationListItemAdapter = new LocationListItemAdapter(null);
        rv_location_list.setAdapter(locationListItemAdapter);
        locationListItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                PoiInfo info = (PoiInfo) locationListItemAdapter.getData().get(i);
                LatLonPoint point = info.poiItem.getLatLonPoint();
                generateLocationAddress(new LatLng(point.getLatitude(), point.getLongitude()),
                        info.getProvinceName(), info.getProvinceCode(), info.getCityName()
                        , info.getCityCode(), info.getAdName(), info.getAdCode(), info.poiItem.getTitle(), 2);
                pop();
            }
        });

        mAdapter = new ShopAddressSelectAdapter(getContext());
        //mListView.setAdapter(mAdapter);
        setDeliveryAddress(1);
//        locate();
        loadAddressList(true);
    }

    private void setDeliveryAddress(int source) {
        CurrentAddressInfo addressInfo = ShareInfo.getInstance().getAddressInfo();
        if (addressInfo != null && addressInfo.deliveryAddressInfo != null) {
            ll_delivery_info.setVisibility(View.VISIBLE);
            tv_address_name.setText(addressInfo.deliveryAddressInfo.userName);
            String phoneNumber = addressInfo.deliveryAddressInfo.mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            tv_address_mobile.setText(phoneNumber);
        } else {
            ll_delivery_info.setVisibility(View.GONE);
        }
        String address = ShareInfo.getInstance().getAddress();
        if ((isGpsOPen(getContext()) && locationEnable()) && !TextUtils.isEmpty(address) && !ShareInfo.getInstance().isDefaultLocation()) {
            ll_current_address.setVisibility(View.VISIBLE);
            tv_shipping_address.setText(address);
        }
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            AddressListItem item = (AddressListItem) addressListItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.edit:
                    editAddress(item);
                    break;
            }
        };
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    public void checkCity() {
        Intent intent = new Intent(getContext(), SelectCityActivity.class);
        intent.putExtra("form", "addressSelect");
        startActivityForResult(intent, REQUEST_CODE_SELECT_CITY);
        toLocationSetting = true;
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
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            try {
                switch (requestCode) {
                    case EDIT_ADDRESS:
                        if (data != null && data.getBoolean(AddressEditFragment.IS_DELETE_CURRENT_LOCATION, false)) {
                            ShareInfo.getInstance().setCurrentAddressInfo(null);
                            LocationManager.getInstance().fetchAddress(() -> {
                                return ShopAddressSelectFragment.this;
                            });
                        } else {
                            locate(false);
                        }
                        setDeliveryAddress(4);
                        loadAddressList(false);

                        break;
                    case REQUEST_CODE_OPEN_GPS:
                        setNoPermissionVisible(2);
                        startLocation();
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + requestCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void setNoPermissionVisible(int source) {
        ShareInfo shareInfo = ShareInfo.getInstance();
        if ((isGpsOPen(getContext()) && locationEnable()) || hasAddressInfo() || (mPoiInfos != null && !mPoiInfos.isEmpty())
                || (shareInfo.hasAddress() && !shareInfo.isDefaultLocation())) {
            no_permission.setVisibility(View.GONE);
        } else {
            no_permission.setVisibility(View.VISIBLE);
        }
    }

    private void setLocationFailVisible(int source) {
        if (!hasAddressInfo()) {
            ll_location_fail.setVisibility(View.GONE);
            return;
        }
        if (isGpsOPen(getContext()) && locationEnable()) {
            if (mLocationError == LocationManager.ERROR_NOT) {
                ll_location_fail.setVisibility(View.GONE);
            } else {
                ll_location_fail.setVisibility(View.VISIBLE);
                tv_location_fail.setText("定位失败...");
            }
        } else {
            ll_location_fail.setVisibility(View.VISIBLE);
            tv_location_fail.setText("未授权定位服务");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        LocationManager.getInstance().removeHandler(this);
    }

    //编辑地址
    private void editAddress(AddressListItem info) {
        if (info != null) {
            AddressInfo addressInfo = AddressInfo.buildAddressInfo(info);
            startForResult(AddressEditFragment.newInstance(addressInfo), EDIT_ADDRESS);
        } else {
            startForResult(AddressEditFragment.newInstance(null), EDIT_ADDRESS);
        }
    }


    //定位
    private void locate(boolean isFirst) {
        if (mLocating)
            return;
        setNoPermissionVisible(3);
        if (!(locationEnable() && isGpsOPen(getContext()))) {
            if (isFirst && !hasAddressInfo()) {
                showNoAddressLocationPopup(false);
            }
            if (isFirst) {
                setLocationFailVisible(2);
            }
        } else {
            startLocation();
            if (isFirst && !hasAddressInfo()) {
                showNoAddressLocationPopup(true);
            }
        }
    }

    //是否有地址
    private boolean hasAddressInfo() {
        return addressVOList != null && !addressVOList.isEmpty();
    }

    private void showNoAddressLocationPopup(boolean isOpenLocation) {
        CommonPopup commonPopup = new CommonPopup(getContext());
        commonPopup.setCloseListener(new CommonPopup.OnCloseListener() {
            @Override
            public void close() {
                if (!isOpenLocation) {
                    no_permission.setVisibility(View.VISIBLE);
                }
            }
        });
        commonPopup.setTitle("未找到您的收货地址");
        commonPopup.setContent(isOpenLocation ? "建议您新增收货地址\n便于我们更准确地为您展示商品" : "建议您开启定位或新增收货地址\n便于我们更准确地为您展示商品");
        if (!isOpenLocation) {
            commonPopup.setTopText("开启定位").withTopClick(v -> doApplyPermissions());
        }
        commonPopup.setBottomText("新增收货地址")
                .withBottomClick(v -> AccountHelper.getInstance().doLoginIfNeed(ShopAddressSelectFragment.this, (currentFragment) -> {
                    editAddress(null);
                }))
                .showPopupWindow();
    }

    private void doApplyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        //Manifest.permission.INTERNET,
                        //Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.isAnyPermissionPermanentlyDenied()) {
//                            no_permission.setVisibility(View.GONE);
                            if (isGpsOPen(getContext())) {
                                startLocation();
                            } else {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                                toLocationSetting = true;
                            }
                        }
                    }
                })
                .check();
    }

    public void startLocation() {
        LocationManager.getInstance().addLocationHandler(this);
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public BaseFragment getFragment() {
                return ShopAddressSelectFragment.this;
            }
        });
    }

    /**
     * 判断GPS是否开启，GPS或者AGPS开启一个就认为是开启的
     *
     * @param context
     * @return true 表示开启
     */
    public boolean isGpsOPen(Context context) {
        android.location.LocationManager locationManager
                = (android.location.LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
    }

    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(getContext(), necessaryPermissions());
    }

    //定位所需权限
    public String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    //定位结束
    private void onLocateFinish() {
        mPoiInfos = null;
        mCurPage = App.HttpFirstPage - 1;
        loadShopList(2);
        if (mLocationError == LocationManager.ERROR_NOT) {
            if (!ShareInfo.getInstance().hasAddress() || ShareInfo.getInstance().isDefaultLocation()) {
                LocationManager.getInstance().generateLocationAddressInfo();
                LocationManager.getInstance().callAddressChange();
                setDeliveryAddress(6);
            }
            mAdapter.setLoadMoreEnable(false);
            mAdapter.notifyDataSetChanged();
            if (AccountHelper.getInstance().isLogin() && addressVOList == null) {
                loadShopList(3);
            }

        }
        Log.v("asssaa", "mLocationError==" + mLocationError);
        if (mLocationError != LocationManager.ERROR_NOT) {
            mAdapter.setLoadMoreEnable(false);
            mAdapter.notifyDataSetChanged();
            if (AccountHelper.getInstance().isLogin() && addressVOList == null) {
                loadShopList(4);
            }

        } else {
            if (mLoadShop && mLatLng != null) {
                mOutside = !isInside(mLatLng.latitude, mLatLng.longitude);
            }
            LocationManager.getInstance().removeHandler(this);
            mAdapter.setLoadMoreEnable(true);
            mAdapter.loadMoreComplete(true);
        }
    }

    public class LocationListItemAdapter extends BaseQuickAdapter<PoiInfo, BaseViewHolderExt> {

        public LocationListItemAdapter(@Nullable List<PoiInfo> data) {
            super(R.layout.address_location_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PoiInfo item) {
            int position = helper.getLayoutPosition();
            helper.setText(R.id.tv_location_poi, Html.fromHtml(position == 0
                            ? "<font color='#5C6163'>[当前位置]</font>" + item.poiItem.getTitle() : item.poiItem.getTitle()))
                    .setText(R.id.tv_location_detail, item.poiItem.getSnippet());
        }
    }

    public class AddressListItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {

        public AddressListItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.user_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {

            TextView mAddressTextView = helper.getView(R.id.address);
            if (item.getExactAddress() == null) {
                String[] arrs = item.getDetailAddress().split(" ");
                String detail = "";
                if (arrs != null && arrs.length >= 3) {
                    detail = arrs[1];
                }
                mAddressTextView.setText(detail);
            } else {
                mAddressTextView.setText(String.format(Locale.getDefault(), "%s  %s ", item.getExactAddress(), item.getDetailAddress()));
            }

            String phoneNumber = item.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            helper.setText(R.id.name, item.getUserName())
                    .setText(R.id.mobile, phoneNumber)
                    .setGone(R.id.address_default, item.getIsDefault() == 1)
                    .setGone(R.id.address_tag, !TextUtils.isEmpty(item.getAddressLabel()))
                    .addOnClickListener(R.id.edit);

            String addressLabel = item.getAddressLabel();
            if (!TextUtils.isEmpty(addressLabel)) {
                helper.setText(R.id.address_tag, addressLabel);
            }
        }
    }

    @Override
    public void onLocationManagerAddressChange() {
        hideLoading();
        Log.v("sdaa", "111onLocationManagerAddressChange==");
        if (!StringUtil.isEmpty(ShareInfo.getInstance().getSelectCity())) {
            city_name.setText(ShareInfo.getInstance().getSelectCity());
        }
        if (!StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
            ll_current_address.setVisibility(View.VISIBLE);
//            tv_shipping_address.setText(ShareInfo.getInstance().getAddress());
            setDeliveryAddress(2);
        }
    }

    @Override
    public void onLocationManagerStart() {
        if (!LocationManager.getInstance().shouldCallAddressChange()) {

            //取消以前的加载
            if (mAdapter.isLoadingMore()) {
                mAdapter.setLoadMoreEnable(false);
                mAdapter.loadMoreComplete(false);
                if (mPoiSearch != null) {
                    mPoiSearch.setOnPoiSearchListener(null);
                }
            }

            mLocationError = LocationManager.ERROR_NOT;
            mLocating = true;
            mAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onLocationManagerFinish() {
        hideLoading();
        mLocating = false;
        LocationManager manager = LocationManager.getInstance();
        mLocationError = manager.getError();
        mAddress = manager.getAddress();
        mLatLng = manager.getLatLng();
        provinceName = manager.getProvinceName();
        provinceCode = manager.getProvinceCode();
        cityCode = manager.getCityCode();
        cityName = manager.getCity();
        areaName = manager.getAreaName();
        areaCode = manager.getAreaCode();
        LocationManager.getInstance().generateLocationAddressInfo();
        onLocationManagerAddressChange();
        onLocateFinish();
        setLocationFailVisible(1);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[]
            grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, LocationManager.getInstance());
    }


    private void loadShopList(int source) {
        onLoadFinish();
    }

    //加载完成
    private void onLoadFinish() {
        mLoadShop = true;
//        loadAddressList(false);
        setDeliveryAddress(5);
        if (mLocationError == LocationManager.ERROR_NOT) {
            mOutside = !isInside(mLatLng.latitude, mLatLng.longitude);
            searchNear();
        }
    }

    //加载地址列表
    private void loadAddressList(boolean isFirst) {
        if (!AccountHelper.getInstance().isLogin()) {
            locate(false);
            return;
        }
        AddressManager.getInstance().getAddressList(mLatLng, this.bindUntilEvent(FragmentEvent.DESTROY_VIEW), new AddressManager.AddressListener() {
            @Override
            public void getAddressListComplete(List<AddressListItem> infos) {
                hideLoading();
                addressVOList = infos;
                if (addressVOList != null && addressVOList.size() > 0) {
                    ll_harvest_address.setVisibility(View.VISIBLE);
                    int showItem = Math.min(addressVOList.size(), EXPAND_SIZE);
                    addressListItemAdapter.setNewData(addressVOList.subList(0, showItem));
                    rl_expand.setVisibility(addressVOList.size() > EXPAND_SIZE ? View.VISIBLE : View.GONE);
                } else if (addressVOList != null && addressVOList.size() == 0) {
                    addressListItemAdapter.setNewData(addressVOList);
                }
                if (isFirst) {
                    locate(isFirst);
                }
            }

            @Override
            public void getAddressListFail(String failMsg) {
                hideLoading();
                if (isFirst) {
                    locate(false);
                }
            }
        });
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
            int count = 0;
            if (poiItems != null) {
                count = poiItems.size();
                for (PoiItem item : poiItems) {
                    PoiInfo info = new PoiInfo(item);
                    LatLonPoint point = item.getLatLonPoint();
                    info.support = isInside(point.getLatitude(), point.getLongitude());
                    mPoiInfos.add(info);
                }
            }
            mAdapter.loadMoreComplete(count >= poiResult.getQuery().getPageSize());
            if (mPoiInfos != null && mPoiInfos.size() > 0) {
                if(!formCheckout){
                    ll_nearby_addresses.setVisibility(View.VISIBLE);
                }
                locationListItemAdapter.setNewData(mPoiInfos);
                if (!StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
                    ll_current_address.setVisibility(View.VISIBLE);
//                    tv_shipping_address.setText(ShareInfo.getInstance().getAddress());
                    setDeliveryAddress(3);
                }
                if (!StringUtil.isEmpty(ShareInfo.getInstance().getSelectCity())) {
                    city_name.setText(ShareInfo.getInstance().getSelectCity());
                }
            }
        } else {
            mCurPage--;
            mAdapter.loadMoreComplete(false);
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    //当前地址是否在服务范围内
    private boolean isInside(double latitude, double longitude) {

        if (ShareInfo.getInstance().existShopInfos()) {
            ArrayList<ShopInfo> shopInfos = ShareInfo.getInstance().shopInfos;
            LatLng latLng = new LatLng(latitude, longitude);
            for (ShopInfo info : shopInfos) {
                if (info.isInside(latLng)) {
                    return true;
                }
            }
        }
        return true;
    }

    //生成定位地址信息
    private void generateDeliveryAddress(AddressInfo addressInfo) {
        mAlreadySelectAddress = true;
        ShareInfo info = ShareInfo.getInstance();
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = addressInfo;
        info.setCurrentAddressInfo(currentAddressInfo);
        LocationManager.getInstance().callAddressChange();
    }

    //生成定位地址信息
    private void generateLocationAddress(LatLng latLng, String provinceName, String provinceCode,
                                         String cityName, String cityCode, String areaName, String areaCode, String address, int source) {

        mAlreadySelectAddress = true;
        ShareInfo info = ShareInfo.getInstance();
        LocationAddressInfo addressInfo = new LocationAddressInfo(false);
        addressInfo.provinceName = provinceName;
        addressInfo.provinceCode = provinceCode;
        addressInfo.cityName = cityName;
        addressInfo.cityCode = cityCode;
        addressInfo.areaName = areaName;
        addressInfo.address = address;
        addressInfo.latLng = latLng;
        addressInfo.error = LocationManager.ERROR_NOT;
        addressInfo.areaCode = areaCode;
        info.setLocationAddressInfo(addressInfo);
        LocationManager.getInstance().callAddressChange();
    }

    //适配器
    private class ShopAddressSelectAdapter extends AbsListViewAdapter {

        public ShopAddressSelectAdapter(@NonNull Context context) {
            super(context);
            getLoadMoreControl().setShouldDisplayWhileNoMoreData(true);
        }

        @Override
        public void onLoadMore() {
            if (mLoadShop) {
                //mCurPage++;
                searchNear();
            } else {
                loadShopList(5);
            }
        }

        @Override
        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {
            switch (section) {
                case 0: {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout
                                .shop_address_select_location_item, parent, false);
                        ShopAddressSelectLocationItem item = (ShopAddressSelectLocationItem) convertView;
                        item.getRefreshImageView().setOnClickListener(new OnSingleClickListener() {
                            @Override
                            public void onSingleClick(View v) {
                                //刷新地址
                                locate(false);
                            }
                        });
                    }

                    ShopAddressSelectLocationItem item = (ShopAddressSelectLocationItem) convertView;
                    if (mLocating) {
                        item.locating();
                    } else {
                        switch (mLocationError) {
                            case LocationManager.ERROR_NOT: {
                                item.getTitleTextView().setText(mAddress);
                                if (mOutside) {
                                    item.noShop();
                                } else {
                                    item.other();
                                }
                            }
                            break;
                            case LocationManager.ERROR_PERMISSION_DENIED: {
                                item.locationPermissionDenied();
                            }
                            break;
                            case LocationManager.ERROR_OTHER: {
                                item.locateFail();
                            }
                            break;
                            default:
                                throw new IllegalStateException("Unexpected value: " + mLocationError);
                        }
                    }
                }
                break;
                case 1: {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.shop_address_item, parent, false);
                        ShopAddressItem item = (ShopAddressItem) convertView;
                        item.getEditTextView().setOnClickListener(new OnSingleClickListener() {
                            @Override
                            public void onSingleClick(View v) {
                                //编辑
                                AddressListItem info = (AddressListItem) v.getTag();
                                editAddress(info);
                            }
                        });
                    }

                    AddressListItem info = addressVOList.get(indexInSection);
                    ShopAddressItem item = (ShopAddressItem) convertView;
                    item.getEditTextView().setTag(info);
                    item.setAddressInfo(info);
                    item.setShowTick(false);
                    item.setLast(indexInSection == numberOfItemInSection(section) - 1);
                }
                break;
                case 2: {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.shop_near_address_item, parent, false);
                    }
                    ShopNearAddressItem item = (ShopNearAddressItem) convertView;
                    PoiInfo info = mPoiInfos.get(indexInSection);
                    item.getTitleTextView().setText(info.poiItem.getTitle());
                    item.setLast(indexInSection == mPoiInfos.size() - 1);
                    item.setSelectEnable(info.support);
                }
                break;
                default:
                    throw new IllegalStateException("Unexpected value: " + section);
            }

            return convertView;
        }

        @Override
        public View getSectionHeaderForSection(int section, View convertView, ViewGroup parent) {
            if (shouldExistSectionHeaderForSection(section)) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.shop_address_select_section_header,
                            parent, false);
                }
                TextView textView = ViewHolder.get(convertView, R.id.title);
                ImageView icon = ViewHolder.get(convertView, R.id.icon);
                switch (section) {
                    case 0: {
                        textView.setText("当前定位");
                        icon.setVisibility(View.GONE);
                    }
                    break;
                    case 1: {
                        textView.setText("我的收货地址");
                        icon.setImageResource(R.mipmap.address_home_icon);
                    }
                    break;
                    case 2: {
                        textView.setText("附近地址");
                        icon.setImageResource(R.mipmap.nearby_address);
                    }
                    break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + section);
                }
            }
            return convertView;
        }

        @Override
        public View getSectionFooterForSection(int section, View convertView, ViewGroup parent) {
            if (shouldExistSectionFooterForSection(section)) {
                switch (section) {
                    case 0: {
                        if (convertView == null) {
                            convertView = LayoutInflater.from(getContext()).inflate(R.layout
                                    .shop_address_select_empty_footer, parent, false);
                        }

                        boolean denied = mLocationError == LocationManager.ERROR_PERMISSION_DENIED;
                        ImageView imageView = ViewHolder.get(convertView, R.id.img);
                        imageView.setImageResource(denied ? R
                                .mipmap.address_locate_fail : R.mipmap.address_empty);

                        TextView textView = ViewHolder.get(convertView, R.id.text);
                        textView.setText(denied ? "无法定位您当前的位置" : "定位失败，请重新选择地址");

                        AbsListView.LayoutParams params = (AbsListView.LayoutParams) convertView.getLayoutParams();
                        params.height = mListView.getHeight() - SizeUtil.pxFormDip(75, getContext());
                    }
                    break;
                    case 1: {
                        if (convertView == null) {
                            convertView = LayoutInflater.from(getContext()).inflate(R.layout
                                    .shop_address_select_expand_footer, parent, false);
                        }
                        TextView textView = ViewHolder.get(convertView, R.id.tv_expand);
                        textView.setText(mAddressExpand ? "收起全部地址" : "展开全部地址");
                        Drawable drawable = getDrawable(mAddressExpand ? R.mipmap.arrow_up_dark : R.mipmap
                                .arrow_down_dark);
                        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                        textView.setCompoundDrawables(null, null, drawable, null);
                    }
                    break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + section);
                }
            }
            return convertView;
        }

        @Override
        public void onFooterClick(int section) {
            super.onFooterClick(section);
            if (section == 1 && shouldExistSectionFooterForSection(section)) {
                mAddressExpand = !mAddressExpand;
                notifyDataSetChanged();
            }
        }

        @Override
        public void onItemClick(int indexInSection, int section, View view) {
            switch (section) {
                case 0: {
                    ShopAddressSelectLocationItem item = (ShopAddressSelectLocationItem) view;
                    if (item.isSelectEnable()) {
                        generateLocationAddress(mLatLng, provinceName, provinceCode, cityName, cityCode, areaName, areaCode, mAddress, 3);
                        pop();
                    } else if (item.isOutside()) {
                        ToastUtil.alert(getContext(), "该地址附近暂无服务门店，请重新选择!");
                    }
                }
                break;
                case 1: {
                    AddressListItem info = addressVOList.get(indexInSection);
                    String detail = "";
                    if (info.getDetailAddress() != null) {
                        String[] arrs = info.getDetailAddress().split(" ");
                        if (arrs != null && arrs.length >= 3) {
                            detail = arrs[1];
                        }
                    }
                    generateLocationAddress(new LatLng(info.getLatitude(), info.getLongitude()), info.getProvinceName(), info.getProvinceCode(), info.getCityName(), info.getCityCode(),
                            info.getRegionName(), info.getRegionCode(), detail, 4);
                    pop();
                }
                break;
                case 2: {
                    PoiInfo info = mPoiInfos.get(indexInSection);
//                    if (!info.support) {
//                        ToastUtil.alert(getContext(), "该地址附近暂无服务门店，请重新选择!");
//                        return;
//                    }
                    LatLonPoint point = info.poiItem.getLatLonPoint();
                    generateLocationAddress(new LatLng(point.getLatitude(), point.getLongitude()), info.getProvinceName(), info.getProvinceCode(), info.getCityName(), info.getCityCode(),
                            info.getAdName(), info.getAdCode(), info.poiItem.getTitle(), 5);
                    pop();
                    //back();
                }
                break;
                default:
                    throw new IllegalStateException("Unexpected value: " + section);
            }
        }

        @Override
        public int numberOfItemInSection(int section) {
            switch (section) {
                case 0: {
                    return 1;
                }
                case 1: {
                    if (addressVOList != null) {
                        return mAddressExpand ? addressVOList.size() : Math.min(addressVOList.size(), EXPAND_SIZE);
                    }
                }
                break;
                case 2: {
                    return mPoiInfos != null ? mPoiInfos.size() : 0;
                }
                default:
                    throw new IllegalStateException("Unexpected value: " + section);
            }
            return 0;
        }

        @Override
        public int numberOfSection() {
            return 3;
        }

        @Override
        public boolean shouldExistSectionHeaderForSection(int section) {
            switch (section) {
                case 0: {
                    return true;
                }
                case 1: {
                    return addressVOList != null && addressVOList.size() > 0;
                }
                case 2: {
                    return mPoiInfos != null && mPoiInfos.size() > 0;
                }
            }
            return false;
        }

        @Override
        public boolean shouldExistSectionFooterForSection(int section) {
            switch (section) {
                case 0: {
                    if (mLocationError != LocationManager.ERROR_NOT && (addressVOList == null || addressVOList.size()
                            == 0)) {
                        return true;
                    }
                }
                break;
                case 1: {
                    return addressVOList != null && addressVOList.size() > EXPAND_SIZE;
                }
            }
            return false;
        }

        @Override
        public int getItemViewTypeForIndexPath(int indexInSection, int section, int type) {
            switch (type) {
                case ITEM_TYPE_HEADER: {
                    return 0;
                }
                case ITEM_TYPE_VIEW: {
                    return section + 1;
                }
                case ITEM_TYPE_FOOTER: {
                    return numberOfSection() + section + 1;
                }
            }
            return 0;
        }

        @Override
        public int numberOfItemViewTypes() {
            return 6;
        }
    }
}
