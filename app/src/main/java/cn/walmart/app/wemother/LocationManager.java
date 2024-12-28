package cn.walmart.app.wemother;

import android.Manifest;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.maps2d.AMapUtils;
import com.amap.api.maps2d.model.LatLng;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executors;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.AppEvent;
import cn.walmart.app.wemwidget.popup.PermissionExplainPopup;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.StringUtil;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;

//定位管理
public class LocationManager implements AMapLocationListener, EasyPermissions.PermissionCallbacks {

    //请求定位权限
    private static final int LOCATION_PERMISSION = 10010;

    //定位错误类型
    public static final int ERROR_NOT = 0; //没有错误
    public static final int ERROR_PERMISSION_DENIED = 1; //没有权限
    public static final int ERROR_OTHER = 2; //其他错误

    private static LocationManager locationManager;

    public static LocationManager getInstance() {
        if (locationManager == null){
            init(App.getInstance());
        }
        return locationManager;
    }

    //初始化
    public static void init(Context context) {
        locationManager = new LocationManager(context);
    }

    private LocationManager(Context context) {

        mContext = context;
        mLocationClientOption = new AMapLocationClientOption();
        mLocationClientOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        mLocationClientOption.setInterval(2000);
        mLocationClientOption.setOnceLocation(true);
        mLocationClientOption.setOnceLocationLatest(true);
        mLocationClientOption.setNeedAddress(true);

        EventBus.getDefault().register(this);
    }

    //
    private final Context mContext;

    //当前定位权限回调
    private LocationPermissionHandler mLocationPermissionHandler;

    //定位
    private AMapLocationClient mLocationClient;

    //定位参数
    private final AMapLocationClientOption mLocationClientOption;

    //定位回调
    private final HashSet<LocationHandler> mLocationHandlers = new HashSet<>();

    //当前位置
    private LatLng mLatLng;

    //历史有效位置
    private LatLng mHistoryLatLng;

    //当前地址
    private String mAddress;

    //当前城市地址
    private String mCity;

    //当前城市编码
    private String areaCode;
    //当前区域名称
    private String areaName;

    //当前省名称
    public String provinceName;
    //当前省code
    public String provinceCode;
    //当前市code
    public String cityCode;
    //当前定位信息
    private AMapLocation mLocation;

    //当前错误
    private int mError;

    //是否需要调用地址改变
    private boolean mShouldCallAddressChange;

    //是否正在定位
    private boolean mLocating;

    //是否回到前台
    private boolean mIsBackTop;

    /**
     * 获取当前定位经纬度
     */
    public LatLng getLatLng() {
        return mLatLng;
    }

    public LatLng getHistoryLatLng() {
        return mHistoryLatLng;
    }

    public String getAddress() {
        return mAddress;
    }

    public String getCity() {
        return mCity;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public String getProvinceCode() {
        return provinceCode;
    }

    public String getCityCode() {
        return cityCode;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public String getAreaName() {
        return areaName;
    }

    public AMapLocation getLocation() {
        return mLocation;
    }

    public int getError() {
        return mError;
    }

    public boolean isLocating() {
        return mLocating;
    }

    public boolean shouldCallAddressChange() {
        return mShouldCallAddressChange;
    }

    public void setShouldCallAddressChange(boolean shouldCallAddressChange) {
        mShouldCallAddressChange = shouldCallAddressChange;
    }

    //app进入前台
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAppEvent(AppEvent event) {
        if (event.getType() == AppEvent.TYPE_ENTER_FOREGROUND) {
            //根据getAddress不为空，过滤首次进入app
            if (mError == ERROR_NOT && locationEnable() && !StringUtil.isEmpty(getAddress())) {
                mIsBackTop = true;
                startLocation(mShouldCallAddressChange, mLocationPermissionHandler);
            }
        }
    }

    @Override
    public void onLocationChanged(AMapLocation aMapLocation) {

        mLocationClient.stopLocation();
        mLocationClient.onDestroy();
        mLocationClient = null;
        mLocating = false;
        mLocation = aMapLocation;
        int error = ERROR_NOT;
        if (aMapLocation != null) {
            int code = aMapLocation.getErrorCode();
            if (code == 0) {
                LatLng lastLatLng = null;
                if (mIsBackTop && mLatLng != null) {
                    //回到前台，记录上次经纬度
                    lastLatLng = mLatLng;
                }
                mLatLng = new LatLng(aMapLocation.getLatitude(), aMapLocation.getLongitude());
                if (mIsBackTop && mLatLng != null) {
                    LineDistance(lastLatLng, mLatLng);
                    mIsBackTop = false;
                }
                Log.v("LocationManager", "55mLatLng==" + mLatLng);
                mHistoryLatLng = mLatLng;

                //一开始进入主页设置当前的城市位置和编码
                if (!StringUtil.isEmpty(aMapLocation.getProvince())) {
                    provinceName = aMapLocation.getProvince();
                }
                if (!StringUtil.isEmpty(aMapLocation.getCity())) {
                    mCity = aMapLocation.getCity();
                }
                if (!StringUtil.isEmpty(aMapLocation.getCityCode()) && aMapLocation.getCityCode().length() > 4) {
                    cityCode = aMapLocation.getCityCode();
                }
                provinceCode=aMapLocation.getProvince();
                if (!StringUtil.isEmpty(aMapLocation.getAdCode()) && aMapLocation.getAdCode().length() > 4) {
                    //区域编码转化为城市编码（暂用区域编码）
                    areaCode = aMapLocation.getAdCode()/*.substring(0, 4) + "00"*/;
                }

                if (!StringUtil.isEmpty(aMapLocation.getDistrict())) {
                    areaName = aMapLocation.getDistrict();
                }

                if (!StringUtil.isEmpty(aMapLocation.getAoiName())) {
                    mAddress = aMapLocation.getAoiName();
                } else if (!StringUtil.isEmpty(aMapLocation.getPoiName())) {
                    mAddress = aMapLocation.getPoiName();
                } else if (!StringUtil.isEmpty(aMapLocation.getDistrict())) {
                    mAddress = aMapLocation.getDistrict();
                } else if (!StringUtil.isEmpty(aMapLocation.getCity())) {
                    mAddress = aMapLocation.getCity();
                } else if (!StringUtil.isEmpty(aMapLocation.getProvince())) {
                    mAddress = aMapLocation.getProvince();
                } else if (!StringUtil.isEmpty(aMapLocation.getCountry())) {
                    mAddress = aMapLocation.getCountry();
                }

                // TODO
//                Run.alert(mContext, "定位地址" + aMapLocation.getAddress());
            } else {
                error = code == 12 ? ERROR_PERMISSION_DENIED : ERROR_OTHER;
            }
        } else {
            error = ERROR_OTHER;
        }
        if (error != ERROR_NOT) {
            mLatLng = null;
            mAddress = "";
        }
        mError = error;
        onLocateFinish();
    }

    public void LineDistance(LatLng lastLatLng, LatLng latLng) {
        float distance = AMapUtils.calculateLineDistance(lastLatLng, latLng);
        mShouldCallAddressChange = distance > 200;
    }

    /**
     * 开始定位会返回位置和定位信息
     *
     * @param shouldCallAddressChange 是否需要调用地址改变，首页 购物车需要调用代理
     */
    public void startLocation(boolean shouldCallAddressChange, @NonNull LocationPermissionHandler handler) {
        if (mLocating) {
            return;
        }
        mShouldCallAddressChange = shouldCallAddressChange;
        mLocationPermissionHandler = handler;
        if (locationEnable()) {
            Executors.newSingleThreadExecutor().submit(new Runnable() {
                @Override
                public void run() {
                    mLocating = true;
                    mLocationClient = new AMapLocationClient(mContext);
                    mLocationClient.setLocationListener(LocationManager.this);
                    mLocationClient.setLocationOption(mLocationClientOption);

                    if (!mLocationHandlers.isEmpty()) {
                        HashSet<LocationHandler> handlers = new HashSet<>(mLocationHandlers.size());
                        handlers.addAll(mLocationHandlers);
                        for (LocationHandler locationHandler : handlers) {
                            locationHandler.onLocationManagerStart();
                        }
                    }
                    mLocationClient.startLocation();
                }
            });
        } else {
            //ToastUtilWhite.alertCenterLong(mContext,"位置权限使用说明：\n用于获取附近店铺");
            permissionExplainPopup = new PermissionExplainPopup(mContext);
            permissionExplainPopup.setContent("位置权限使用说明：\n用于获取附近店铺").showPopupWindow();
            EasyPermissions.requestPermissions(mLocationPermissionHandler.getFragment()
                    , mContext.getString(R.string.app_name) + "需要获取您周边的门店信息"
                    , LOCATION_PERMISSION
                    , necessaryPermissions());
        }
    }

    PermissionExplainPopup permissionExplainPopup;

    public void startLocation(@NonNull LocationPermissionHandler handler) {
        startLocation(false, handler);
    }

    //获取地址 如果地址为空会先去定位 然后调用代理
    public void fetchAddress(LocationPermissionHandler handler) {
        ShareInfo info = ShareInfo.getInstance();
        if (info.hasAddress() && !info.isDefaultLocation()) {
            callAddressChange();
        } else {
            startLocation(true, handler);
        }
    }

    //定位完成
    private void onLocateFinish() {
        if (mShouldCallAddressChange) {
            generateLocationAddressInfo();
        }

        if (!mLocationHandlers.isEmpty()) {
            HashSet<LocationHandler> handlers = new HashSet<>(mLocationHandlers.size());
            handlers.addAll(mLocationHandlers);

            for (LocationHandler handler : handlers) {
                handler.onLocationManagerFinish();
                if (mShouldCallAddressChange) {
                    handler.onLocationManagerAddressChange();
                }
            }
        }
    }

    /** 权限和定位都开启 */
    public boolean locationAndGpsEnable() {
        return locationEnable() && isGpsOPen(mContext);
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

    //判断是否可以定位
    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(mContext, necessaryPermissions());
    }

    //添加回调 不会添加重复的
    public void addLocationHandler(LocationHandler locationHandler) {
        if (locationHandler == null) {
            return;
        }
        mLocationHandlers.add(locationHandler);
    }

    //移除回调
    public void removeHandler(LocationHandler locationHandler) {
        if (mLocationHandlers.isEmpty()) {
            return;
        }
        mLocationHandlers.remove(locationHandler);
    }

    //通知地址改变
    public void callAddressChange() {
        if (!mLocationHandlers.isEmpty()) {
            HashSet<LocationHandler> handlers = new HashSet<>(mLocationHandlers.size());
            handlers.addAll(mLocationHandlers);
            for (LocationHandler handler : handlers) {
                handler.onLocationManagerAddressChange();
            }
        }
    }

    //生成定位信息
    public LocationAddressInfo generateLocationAddressInfo() {
        ShareInfo info = ShareInfo.getInstance();
        LocationAddressInfo addressInfo = new LocationAddressInfo(true);
        addressInfo.address = getAddress();
        addressInfo.latLng = getLatLng();
        addressInfo.error = getError();
        addressInfo.areaCode = getAreaCode();
        addressInfo.areaName = getAreaName();
        addressInfo.cityName = getCity();
//        info.setLocationAddressInfo(addressInfo);
//
//        //首次进入首页时，需要当前城市信息
        if (getError() == ERROR_NOT && !StringUtil.isEmpty(getCity())) {
            CityChoiceInfo choiceCity = info.getSelectCity();
            if (choiceCity == null) {
                if (!TextUtils.isEmpty(getCity()) && !TextUtils.isEmpty(getAreaCode()) && getAreaCode().length() >= 6) {
                    info.setSelectCity(new CityChoiceInfo(getCity(), getAreaCode().substring(0, 4) + "00"));
                }
            }
        }
        return addressInfo;
    }

    @AfterPermissionGranted(LOCATION_PERMISSION)
    private void onPermissionResult() {
        if (locationEnable()) {
            startLocation(mShouldCallAddressChange, mLocationPermissionHandler);
        } else {
            mError = ERROR_PERMISSION_DENIED;
            mAddress = null;
            mLatLng = null;
            onLocateFinish();
        }
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
//        Log.d("onPermissionsGranted", "onPermissionsGranted");
        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
            permissionExplainPopup.dismiss();
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
            permissionExplainPopup.dismiss();
        }
        if (locationEnable()) {
            startLocation(mShouldCallAddressChange, mLocationPermissionHandler);
        } else {
            mError = ERROR_PERMISSION_DENIED;
            mAddress = null;
            mLatLng = null;
            onLocateFinish();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

    }

    //定位所需权限
    public String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                /*Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE*/};
    }

    //跳转到设置
    public void openAppSettings() {
        AppUtil.openAppSettings(mContext);
    }

    //获取当前权限提示语
    public String permissionTips() {
        boolean hasLocation = false;
        android.location.LocationManager locationManager = (android.location.LocationManager) mContext
                .getSystemService(Context.LOCATION_SERVICE);
        boolean gps = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        boolean network = locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER);

        if (gps || network) {
            String[] locationPermissions = {Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION};
            if (EasyPermissions.hasPermissions(mContext, locationPermissions)) {
                hasLocation = true;
            }
        }


        /*String[] storagePermissions = {Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};
        boolean hasStorage = false;
        if (EasyPermissions.hasPermissions(mContext, storagePermissions)) {
            hasStorage = true;
        }*/

        /*boolean hasPhoneState = false;
        String[] statePermissions = {
                Manifest.permission.READ_PHONE_STATE};
        if (EasyPermissions.hasPermissions(mContext, statePermissions)) {
            hasPhoneState = true;
        }*/

        String tip = "请开启";
        if (!hasLocation) {
            tip += "定位服务";
        }

        /*if (!hasStorage) {
            tip += !hasLocation ? "，存储权限" : "存储权限";
        }*/

        /*if (!hasPhoneState) {
            tip += tip.length() > 3 ? "，读取手机信息权限" : "读取手机信息权限";
        }*/

        tip += "！";
        return tip;
    }

    //定位回调
    public interface LocationHandler {

        //地址改变，主要用于首页 购物车 通过 YJGSharedInfo 获取
        void onLocationManagerAddressChange();

        //开始定位
        void onLocationManagerStart();

        //定位完成 主要用于地址选择 地图 通过 locationManager 获取对应信息
        void onLocationManagerFinish();
    }

    //定位权限
    public interface LocationPermissionHandler {

        //需要返回一个fragment请求权限
        Fragment getFragment();
    }

}
