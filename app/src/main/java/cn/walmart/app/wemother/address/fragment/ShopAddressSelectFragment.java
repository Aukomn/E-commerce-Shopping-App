package cn.walmart.app.wemother.address.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.wemother.address.model.AddressInfo;
import cn.walmart.app.wemother.address.model.AddressListItem;
import cn.walmart.app.wemother.address.model.PoiInfo;
import cn.walmart.app.wemother.address.permission.ApplyPermission;
import cn.walmart.app.wemother.address.permission.ProxyApplyPermissions;
import cn.walmart.app.wemother.address.viewmodel.AddressViewModel;
import cn.walmart.app.wemother.address.widget.ShopAddressSearchBar;
import cn.walmart.app.wemother.address.widget.TagSpan;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemwidget.dialog.AskDialog;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemmodel.location.CurrentAddressInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemorder.order.o2ohome.model.ShopInfo;
import cn.walmart.app.wemhome.selectcity.activities.SelectCityActivity;
import cn.walmart.app.wemutil.PreferenceUtil;
import cn.walmart.app.wemutil.StringUtil;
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
public class ShopAddressSelectFragment extends BaseFragment implements PoiSearch.OnPoiSearchListener,
        LocationManager.LocationHandler, ApplyPermission {

    public static final String EXTRA_FROM_PAGE_TYPE = "formPageType";
    /** 从默认进入的 */
    public static final int FROM_DEFAULT = 0;
    /** 从结算页进入的 */
    public static final int FROM_CHECKOUT = 1;
    /** 从用户中心进入的 */
    public static final int FROM_USER_CENTER = 2;
    private Gson mGson;
    //默认首页进入
    private int fromPage = FROM_DEFAULT;

    public static ShopAddressSelectFragment newInstance(int fromType) {
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_FROM_PAGE_TYPE, fromType);
        ShopAddressSelectFragment fragment = new ShopAddressSelectFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static final int REQUEST_CODE_SELECT_CITY = 1;
    private static final int EDIT_ADDRESS = 2;
    private static final int REQUEST_CODE_OPEN_GPS = 3;
    public static final int EXPAND_SIZE = 3;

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

    List<AddressListItem> addressVOList;

    //地址是否展开
    private boolean mAddressExpand;

    //当前第几页
    protected int mCurPage;
    /** 收货地址列表 */
    @BindView(R.id.rv_shipping_list)
    NoRecyclerView rv_shipping_list;
    /** 附近点列表 */
    @BindView(R.id.rv_location_list)
    NoRecyclerView rv_location_list;
    /** 附近点列表上的重新定位 */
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
    /** 收货地址标题 */
    @BindView(R.id.address_title_tv)
    TextView address_title_tv;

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
    @BindView(R.id.tv_re_location)
    TextView tv_re_location;
    /** 定位失败提示 */
    @BindView(R.id.tv_location_fail)
    TextView tv_location_fail;
    /** 标题 */
    @BindView(R.id.appbar_title)
    TextView appbar_title;
    /** 用户中心收货地址空列表展示 */
    @BindView(R.id.no_address_empty)
    LinearLayout no_address_empty;


    /** 附近地址adapter */
    LocationListItemAdapter locationListItemAdapter;
    /** 收货地址adapter */
    AddressListItemAdapter addressListItemAdapter;

    private AddressViewModel mAddressViewModel;
    private boolean mIsPop;
    private boolean mIsFirst = true;
    private ProxyApplyPermissions mProxyApplyPermissions;

    //是否从确认订单页跳入
    private boolean isFormCheckout() {
        return fromPage == FROM_CHECKOUT;
    }

    //是否从个人中心页跳入
    private boolean isFormUserCenter() {
        return fromPage == FROM_USER_CENTER;
    }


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
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    editAddress(null);
                });
                break;
            case R.id.rl_expand:
                mAddressExpand = true;
                setAddressData();
                break;
            case R.id.tv_open_positioning:
                doApplyPermissions(getActivity());
                break;
            case R.id.tv_load_location:
            case R.id.tv_re_location:
                if (!locationAndGpsEnable()) {
                    new AskDialog(getActivity())
                            .setDialogTitle("提示")
                            .setContent("获取当前地理位置失败，请确定您已打开定位服务")
                            .setLeftText("取消")
                            .setRightText("去设置")
                            .withRightClick(
                                    new AskDialog.ClickListener() {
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

    private void setAddressData() {
        if (!mAddressExpand && addressVOList != null && addressVOList.size() > EXPAND_SIZE) {
            tv_expand.setText("展开更多地址");
            rl_expand.setVisibility(View.VISIBLE);
            int showItem = mAddressExpand ? addressVOList.size() : EXPAND_SIZE;
            addressListItemAdapter.setNewData(addressVOList.subList(0, showItem));
        } else {
            rl_expand.setVisibility(View.GONE);
            addressListItemAdapter.setNewData(addressVOList);
        }
        Drawable drawable = getDrawable(mAddressExpand ? R.mipmap.arrow_up_dark : R.mipmap
                .arrow_down_dark);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        tv_expand.setCompoundDrawables(null, null, drawable, null);
//        rl_expand.setVisibility(addressVOList.size() <= EXPAND_SIZE ? View.GONE : View.VISIBLE);
//        tv_expand.setText(mAddressExpand ? "收起全部地址" : "展开更多地址");
//        Drawable drawable = getDrawable(mAddressExpand ? R.mipmap.arrow_up_dark : R.mipmap
//                .arrow_down_dark);
//        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
//        tv_expand.setCompoundDrawables(null, null, drawable, null);
//        if (addressVOList.size() > EXPAND_SIZE) {
//            int showItem = mAddressExpand ? addressVOList.size() : EXPAND_SIZE;
//            addressListItemAdapter.setNewData(addressVOList.subList(0, showItem));
//        } else {
//            addressListItemAdapter.setNewData(addressVOList);
//        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        if (mProxyApplyPermissions != null) {
            mProxyApplyPermissions.onSupportVisible();
        }
        if (mAddressViewModel != null) {
            refreshUI();
//            loadAddressList();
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
            fromPage = getArguments().getInt(EXTRA_FROM_PAGE_TYPE, FROM_DEFAULT);
        }
        EventBus.getDefault().register(this);

        mProxyApplyPermissions = new ProxyApplyPermissions(this);
        mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        mAddressViewModel.addressInfosLiveData.observe(this, new Observer<List<AddressListItem>>() {
            @Override
            public void onChanged(List<AddressListItem> infos) {
                hideLoading();
                addressVOList = infos;
                refreshUI();
                if (mIsFirst) {
                    locate(mIsFirst);
                }
            }
        });
        mAddressViewModel.addressInfosFailLiveData.observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                hideLoading();
                if (mIsFirst) {
                    locate(false);
                }
            }
        });
        mAddressViewModel.callAddressChangeLiveData.observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                hideLoading();
                if (success != null && success) {
                    hideLoading();
                    addressVOList = ShareInfo.getInstance().getDeliveryAddressList();
                    refreshUI();
                    if (mIsPop) {
                        pop();
                    }
                } else {
                    showToast("更换地址失败，请稍后再试");
                }
            }
        });

        mSearchBar = findViewById(R.id.search_bar);
        if (isFormCheckout()) {
            mAddressExpand = true;
            mSearchBar.setVisibility(View.GONE);
            ll_nearby_addresses.setVisibility(View.GONE);
        }
        if (isFormUserCenter()) {
            appbar_title.setText("收货地址");
            mAddressExpand = true;
            mSearchBar.setVisibility(View.GONE);
            ll_nearby_addresses.setVisibility(View.GONE);
            ll_current_address.setVisibility(View.GONE);
        }

        city_name = findViewById(R.id.city_name);
        mSearchBar.setTranslucentView(findViewById(R.id.translucent_view));
        mSearchBar.setFragment(this);
        mSearchBar.setFragmentContainer(findViewById(R.id.fragment_container));
        mSearchBar.setAddressSearchHandler(info -> {
            LatLonPoint point = info.poiItem.getLatLonPoint();
            generateLocationAddress(new LatLng(point.getLatitude(), point.getLongitude()), info, 1, true);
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
        rv_shipping_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        addressListItemAdapter = new AddressListItemAdapter(null);
        rv_shipping_list.setAdapter(addressListItemAdapter);
        if (!isFormUserCenter()) {//个人中心的收货地址列表不能点击换地址
            addressListItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    AddressListItem info = addressListItemAdapter.getData().get(i);
                    AddressInfo addressInfo = AddressInfo.buildAddressInfo(info);
                    generateDeliveryAddress(addressInfo, true);
                }
            });
        }
        addressListItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        rv_location_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        locationListItemAdapter = new LocationListItemAdapter(null);
        rv_location_list.setAdapter(locationListItemAdapter);
        locationListItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                PoiInfo info = locationListItemAdapter.getData().get(i);
                LatLonPoint point = info.poiItem.getLatLonPoint();
                generateLocationAddress(new LatLng(point.getLatitude(), point.getLongitude()), info, 2, true);
            }
        });
        refreshUI(true);
        loadAddressList();
    }

    private void setDeliveryAddress(int source) {
        if (isFormUserCenter()) {
            ll_current_address.setVisibility(View.GONE);
            return;
        }
        CurrentAddressInfo addressInfo = ShareInfo.getInstance().getAddressInfo();
        if (addressInfo != null && addressInfo.deliveryAddressInfo != null) {
            ll_delivery_info.setVisibility(View.VISIBLE);
            tv_address_name.setText(addressInfo.deliveryAddressInfo.userName);
            if (!TextUtils.isEmpty(addressInfo.deliveryAddressInfo.mobile)){
                String phoneNumber = addressInfo.deliveryAddressInfo.mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                tv_address_mobile.setText(phoneNumber);
            }
        } else {
            ll_delivery_info.setVisibility(View.GONE);
        }
        String address = ShareInfo.getInstance().getAddress(true);
        if (!TextUtils.isEmpty(address) && ShareInfo.getInstance().hasAddress()
//                && !ShareInfo.getInstance().isDefaultLocation()
        ) {
            ll_current_address.setVisibility(View.VISIBLE);
            tv_shipping_address.setText(address);
        } else {
            ll_current_address.setVisibility(View.GONE);
        }
    }

    public void refreshUI() {
        refreshUI(false);
    }

    public void refreshUI(boolean init) {
        setDeliveryAddress(7);
        setLocationFailVisible(2);
        setNoPermissionVisible(4);
        if (hasAddressInfo()) {
            if (isFormUserCenter()) {
                address_title_tv.setVisibility(View.GONE);
                no_address_empty.setVisibility(View.GONE);
            }
            ll_harvest_address.setVisibility(View.VISIBLE);
            setAddressData();
        } else if (addressVOList != null && addressVOList.size() == 0) {
            addressListItemAdapter.setNewData(addressVOList);
            ll_harvest_address.setVisibility(View.GONE);
            rl_expand.setVisibility(View.GONE);
            if (!init && isFormUserCenter()) {
                no_address_empty.setVisibility(View.VISIBLE);
            } else {
                no_address_empty.setVisibility(View.GONE);
            }
        }
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            AddressListItem item = addressListItemAdapter.getItem(position);
            if (view.getId() == R.id.edit) {
                editAddress(item);
            }
        };
    }

    public void checkCity() {
        Intent intent = new Intent(getContext(), SelectCityActivity.class);
        intent.putExtra("form", "addressSelect");
        startActivityForResult(intent, REQUEST_CODE_SELECT_CITY);
        mProxyApplyPermissions.setToLocationSetting(true);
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
            }
        }
    }

    @Override
    public void doApplyPermissions(Activity activity) {
        mProxyApplyPermissions.doApplyPermissions(activity);
    }

    @Override
    public void applyPermissionSuccess() {
        setNoPermissionVisible(1);
        startLocation(5);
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
                            mAddressViewModel.initAddress(1, this, locationAndGpsEnable());
                        } else {
                            loadAddressList();
//                            mAddressViewModel.getAddressList(this, mLatLng);
                            locate(false);
                        }
                        break;
                    case REQUEST_CODE_OPEN_GPS:
                        setNoPermissionVisible(2);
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

    //登录登出需要刷新首页，更新团长状态
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLogoutSuccess(UserEvent userEvent) {
        if (userEvent.getType() == UserEvent.TYPE_LOGIN) {//登录
            loadAddressList();
        }
    }

    private void setNoPermissionVisible(int source) {
        if (fromPage != FROM_DEFAULT) {
            no_permission.setVisibility(View.GONE);
            return;
        }
        if (locationAndGpsEnable() || hasAddressInfo()) {
            no_permission.setVisibility(View.GONE);
        } else {
            no_permission.setVisibility(View.VISIBLE);
        }
    }

    private void setLocationFailVisible(int source) {
        if (!hasAddressInfo() || fromPage != FROM_DEFAULT) {
            ll_location_fail.setVisibility(View.GONE);
            return;
        }
        if (locationAndGpsEnable()) {
            if (mLocationError == LocationManager.ERROR_NOT) {
                ll_location_fail.setVisibility(View.GONE);
            } else {
                ll_location_fail.setVisibility(View.VISIBLE);
                tv_location_fail.setText("定位失败...");
                tv_re_location.setText("重新定位");
            }
        } else {
            ll_location_fail.setVisibility(View.VISIBLE);
            tv_location_fail.setText("未授权定位服务");
            tv_re_location.setText("去开启");
        }
    }

    @Override
    public void onDestroy() {
        setSelectLocationCity();
        EventBus.getDefault().unregister(this);
        LocationManager.getInstance().removeHandler(this);
        super.onDestroy();
    }

    //编辑地址
    private void editAddress(AddressListItem info) {
        if (info != null) {
            AddressInfo addressInfo = AddressInfo.buildAddressInfo(info);
            startForResult(AddressEditFragment.newInstance(addressInfo, isFormCheckout()), EDIT_ADDRESS);
        } else {
            startForResult(AddressEditFragment.newInstance(null), EDIT_ADDRESS);
        }
    }


    //定位
    private void locate(boolean isFirst) {
        if (fromPage != FROM_DEFAULT) return;
        if (mLocating) {
            return;
        }
        mIsFirst = false;
        setNoPermissionVisible(3);
        if (!locationAndGpsEnable()) {
            if (isFirst) {
                setLocationFailVisible(2);
            }
        } else {
//            if (isFirst && !hasAddressInfo()) {
//                startLocation(4);
//            } else {
            startLocation(4);
//            }
        }
    }

    /** 定位权限和gps定位都开启 */
    private boolean locationAndGpsEnable() {
        return LocationManager.getInstance().locationAndGpsEnable();
    }

    //是否有地址
    private boolean hasAddressInfo() {
        return addressVOList != null && !addressVOList.isEmpty();
    }

    public void startLocation(int source) {
        if (fromPage != FROM_DEFAULT) {
            return;
        }
        Log.i("AddressSelect", "startLocation:" + source);
        showLoading();
        LocationManager.getInstance().addLocationHandler(this);
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public BaseFragment getFragment() {
                return ShopAddressSelectFragment.this;
            }
        });
    }

    //定位结束
    private void onLocateFinish() {
        mPoiInfos = null;
        mCurPage = AppConstant.HttpFirstPage - 1;
        loadShopList(2);
        if (mLocationError == LocationManager.ERROR_NOT) {
            if (!ShareInfo.getInstance().hasAddress() || ShareInfo.getInstance().isDefaultLocation()) {
                LocationAddressInfo locationAddressInfo = LocationManager.getInstance().generateLocationAddressInfo();
                notifyPositioner(locationAddressInfo, null, false);
                setDeliveryAddress(6);
            }
            if (AccountHelper.getInstance().isLogin() && addressVOList == null) {
                loadShopList(3);
            }

        }
        Log.v("asssaa", "mLocationError==" + mLocationError);
        if (mLocationError != LocationManager.ERROR_NOT) {
            if (AccountHelper.getInstance().isLogin() && addressVOList == null) {
                loadShopList(4);
            }

        } else {
            LocationManager.getInstance().removeHandler(this);
        }
    }

    public class LocationListItemAdapter extends BaseQuickAdapter<PoiInfo, BaseViewHolderExt> {

        public LocationListItemAdapter(@Nullable List<PoiInfo> data) {
            super(R.layout.address_location_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PoiInfo item) {
            helper.setVisible(R.id.divider, helper.getLayoutPosition() != (getItemCount() - 1));
            int position = helper.getLayoutPosition();
            helper.setText(R.id.tv_location_poi, Html.fromHtml(position == 0
                            ? "<font color='#5C6163'>[当前位置]</font>" + item.poiItem.getTitle() : item.poiItem.getTitle()))
                    .setText(R.id.tv_location_detail, item.getProvinceName() + item.getCityName() + item.getAdName() + item.poiItem.getSnippet());
        }
    }

    public class AddressListItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {

        public AddressListItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.user_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {
            helper.setVisible(R.id.divider, helper.getLayoutPosition() != (getItemCount() - 1));
            TextView mAddressTextView = helper.getView(R.id.address);
            String detail = "";
            if (!TextUtils.isEmpty(item.getDetailAddress())) {
                /*detail = getShortDetailAddress(item.getDetailAddress());
                if (TextUtils.isEmpty(detail) && !TextUtils.isEmpty(item.getExactAddress())) {
                    detail = getShortDetailAddress(item.getExactAddress());
                }
                if (TextUtils.isEmpty(detail)) {
                    detail = item.getDetailAddress();
                }*/
                detail = item.getDetailAddress();
            } else if (!TextUtils.isEmpty(item.getExactAddress())) {
                /*detail = getShortDetailAddress(item.getExactAddress());
                if (TextUtils.isEmpty(detail)) {
                    detail = item.getExactAddress();
                }*/
                detail = item.getExactAddress();
            }
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            if (item.getIsDefault() == 1) {
                String defaultText = "默认";
                spannableStringBuilder.append(defaultText);
//                ImageSpan tagSpan = AddressTagUtil.getTagSpan(getContext(), R.layout.tag_default, defaultText);
                TagSpan tagSpan = new TagSpan(getContext(), "#F16E0D", "#FFEFC6", 8);
                spannableStringBuilder.setSpan(tagSpan, 0, defaultText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (!TextUtils.isEmpty(item.getAddressLabel())) {
                int start = spannableStringBuilder.length();
                spannableStringBuilder.append(item.getAddressLabel());
                int end = start + item.getAddressLabel().length();
//                ImageSpan tagSpan = AddressTagUtil.getTagSpan(getContext(), R.layout.tag_address_label, item.getAddressLabel());
                TagSpan tagSpan = new TagSpan(getContext(), "#0787F3", "#CFE9FF", 7.5f);
                spannableStringBuilder.setSpan(tagSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            spannableStringBuilder.append(detail);
            mAddressTextView.setText(spannableStringBuilder);
            if (!TextUtils.isEmpty(item.getMobile())){
                String phoneNumber = item.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                helper.setText(R.id.mobile, phoneNumber);
            }
            helper.setText(R.id.name, item.getUserName())
                    .addOnClickListener(R.id.edit);
        }

        private String getShortDetailAddress(String detailAddress) {
            if (TextUtils.isEmpty(detailAddress)) return "";
            String[] arrs = detailAddress.split(" ");
            if (arrs.length >= 3) {
                return arrs[1] + arrs[2];
            } else if (arrs.length >= 2) {
                return arrs[0] + arrs[1];
            }
            return "";
        }
    }

    @Override
    public void onLocationManagerAddressChange() {
        hideLoading();
        Log.v("sdaa", "111onLocationManagerAddressChange==");
        CityChoiceInfo selectCity = ShareInfo.getInstance().getSelectCity();
        if (selectCity != null) {
            setSelectCityName(selectCity.getCityName());
        } else {
            setSelectLocationCity();
        }
        if (!StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
//            ll_current_address.setVisibility(View.VISIBLE);
//            tv_shipping_address.setText(ShareInfo.getInstance().getAddress());
//            setDeliveryAddress(2);
            refreshUI();
        }
    }

    private void setSelectLocationCity() {
        String city = LocationManager.getInstance().getCity();
        String areaCode = LocationManager.getInstance().getAreaCode();
        if (!TextUtils.isEmpty(city) && !TextUtils.isEmpty(areaCode) && areaCode.length() >= 6) {
            ShareInfo.getInstance().setSelectCity(new CityChoiceInfo(city, areaCode.substring(0, 4) + "00"));
            setSelectCityName(city);
        }
    }

    /** 设置选中名称 */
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
//        loadAddressList(false);
        setDeliveryAddress(5);
        if (mLocationError == LocationManager.ERROR_NOT) {
            searchNear();
        }
    }

    //加载地址列表
    private void loadAddressList() {
        if (!AccountHelper.getInstance().isLogin()) {
            if (addressVOList != null) {
                addressVOList.clear();
                addressListItemAdapter.notify();
                ll_harvest_address.setVisibility(View.GONE);
            }
            locate(false);
            return;
        }
        mAddressViewModel.getAddressList(this);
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
                    LatLonPoint point = item.getLatLonPoint();
                    info.support = isInside(point.getLatitude(), point.getLongitude());
                    mPoiInfos.add(info);
                }
            }
            if (mPoiInfos != null && mPoiInfos.size() > 0) {
                ll_nearby_addresses.setVisibility(fromPage != FROM_DEFAULT ? View.GONE : View.VISIBLE);
                locationListItemAdapter.setNewData(mPoiInfos);
                if (!StringUtil.isEmpty(ShareInfo.getInstance().getAddress())) {
                    ll_current_address.setVisibility(View.VISIBLE);
//                    tv_shipping_address.setText(ShareInfo.getInstance().getAddress());
                    setDeliveryAddress(3);
                }
                CityChoiceInfo selectCity = ShareInfo.getInstance().getSelectCity();
                if (selectCity != null) {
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
    private void generateDeliveryAddress(AddressInfo addressInfo, boolean isPop) {
        ShareInfo info = ShareInfo.getInstance();
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = addressInfo;
        info.setCurrentAddressInfo(currentAddressInfo);
        notifyPositioner(null, currentAddressInfo, isPop);
    }

    //生成定位地址信息
    private void generateLocationAddress(LatLng latLng, PoiInfo info, int source, boolean isPop) {
        LocationAddressInfo locationAddressInfo = new LocationAddressInfo(false);
        locationAddressInfo.provinceName = info.getProvinceName();
        locationAddressInfo.cityName = info.getCityName();
        locationAddressInfo.areaName = info.getAdName();
        locationAddressInfo.areaCode = info.getAdCode();
        locationAddressInfo.address = info.poiItem.getTitle();
        locationAddressInfo.latLng = latLng;
        locationAddressInfo.error = LocationManager.ERROR_NOT;
        locationAddressInfo.cacheTime = System.currentTimeMillis();
        if (mGson == null) {
            mGson = new Gson();
        }
        PreferenceUtil.putString(getContext(), AddressViewModel.CACHE_LOCATION_TIME, mGson.toJson(locationAddressInfo));
        notifyPositioner(locationAddressInfo, null, isPop);
    }

    private void notifyPositioner(LocationAddressInfo locationAddressInfo, CurrentAddressInfo currentAddressInfo, boolean isPop) {
        Bundle bundle = new Bundle();
        bundle.putString(Constant.CURRENTADDRESSINFO, new Gson().toJson(currentAddressInfo));
        setFragmentResult(RESULT_OK, bundle);
        showLoading();
        mIsPop = isPop;
        mAddressViewModel.callAddressChange(6, this, locationAddressInfo, currentAddressInfo);
    }

}
