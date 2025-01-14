package cn.walmart.app.wemother.address.viewmodel;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.wemother.address.model.AddressListBean;
import cn.walmart.app.wemother.address.model.AddressListItem;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.location.CurrentAddressInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemhome.bean.HomepageStoreBean;
import cn.walmart.app.wemhome.bean.StoreIdTypeBean;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.PreferenceUtil;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class AddressViewModel extends BaseViewModel {

    private static final String TAG = "AddressViewModel";
    /** 临时缓存地址key */
    public static final String CACHE_LOCATION_TIME = "cache_location_time";
    public final MutableLiveData<List<AddressListItem>> addressInfosLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> addressInfosFailLiveData = new MutableLiveData<>();
    public final MutableLiveData<List<StoreIdTypeBean>> positionerLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> positionerFailLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> callAddressChangeLiveData = new MutableLiveData<>();
    /** 是否有默认地址 */
    private boolean hasDefaultAddress;


    /** 是否有地址 */
    public boolean hasAddress() {
        List<AddressListItem> deliveryAddressList = ShareInfo.getInstance().getDeliveryAddressList();
        return deliveryAddressList != null && !deliveryAddressList.isEmpty();
    }

    /** 初始化地址 */
    @SuppressLint("CheckResult")
    public void initAddress(int source, BaseFragment fragment, boolean isOpenLocation) {
        LogUtils.i(TAG, "initAddress source:" + source);
        hasDefaultAddress = false;
        //默认收货地址>实时地址>最近一次历史实物订单地址>最近一次地址薄登记地址>临时地址>平台兜底地址
        if (!AccountHelper.getInstance().isLogin()) {
            //没有登录,直接走定位
            startLocation(fragment, isOpenLocation, null);
            return;
        }
        getAddressInfosObservable(fragment)
                .subscribe(addressInfos -> {
                    addressInfosLiveData.setValue(addressInfos);
                    if (addressInfos.isEmpty()) {//无收货地址
                        startLocation(fragment, isOpenLocation, addressInfos);
                        return;
                    }
                    for (AddressListItem addressInfo : addressInfos) {
                        if (addressInfo.getIsDefault() == 1) {
                            //默认收货地址
                            hasDefaultAddress = true;
                            callAddressChange(1, fragment, null, CurrentAddressInfo.buildCurrentAddressInfo(addressInfo));
                            return;
                        }
                    }
                    startLocation(fragment, isOpenLocation, addressInfos);
                }, throwable -> {
                    startLocation(fragment, isOpenLocation, null);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /** 定位 */
    private void startLocation(BaseFragment fragment, boolean isOpenLocation, List<AddressListItem> addressInfos) {
        if (!isOpenLocation) {//未开启定位
            locationFail(fragment, addressInfos);
            return;
        }
        LocationManager.LocationHandler locationHandler = new LocationManager.LocationHandler() {
            @Override
            public void onLocationManagerAddressChange() {

            }

            @Override
            public void onLocationManagerStart() {

            }

            @Override
            public void onLocationManagerFinish() {
                LocationManager.getInstance().removeHandler(this);
                int error = LocationManager.getInstance().getError();
                if (error == LocationManager.ERROR_NOT) {//定位成功
                    LocationAddressInfo locationAddressInfo = LocationManager.getInstance().generateLocationAddressInfo();
                    if (!hasDefaultAddress) {//无默认地址,定位成功后,取定位成功的地址
                        callAddressChange(2, fragment, locationAddressInfo, null);
                    } else {
                        locationFail(fragment, addressInfos);
                    }
                } else {//定位失败,取最近一次的收货地址
                    locationFail(fragment, addressInfos);
                }
            }
        };
        LocationManager.getInstance().addLocationHandler(locationHandler);
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public Fragment getFragment() {
                return fragment;
            }
        });
    }

    //定位失败
    public void locationFail(BaseFragment fragment, List<AddressListItem> addressInfos) {
        //最近一次的添加地址
        AddressListItem recentAddress = getRecentAddress(addressInfos);
        if (recentAddress != null) {
            callAddressChange(3, fragment, null, CurrentAddressInfo.buildCurrentAddressInfo(recentAddress));
            return;
        }
        //临时缓存地址
        LocationAddressInfo cacheLocationAddressInfo = getCacheLocation(fragment.getContext());
        if (cacheLocationAddressInfo != null) {
            callAddressChange(4, fragment, cacheLocationAddressInfo, null);
            return;
        }
        //平台兜底地址, 默认1059店定位
        callAddressChange(5, fragment, LocationAddressInfo.buildDefault(), null);
    }

    /** 缓存最后一次24小时内的地址 */
    private LocationAddressInfo getCacheLocation(Context context) {
        String cacheLocationStr = PreferenceUtil.getString(context, AddressViewModel.CACHE_LOCATION_TIME, "");
        if (TextUtils.isEmpty(cacheLocationStr)) return null;
        try {
            LocationAddressInfo locationAddressInfo = new Gson().fromJson(cacheLocationStr, LocationAddressInfo.class);
            //24小时内缓存地址
            boolean isIn24Hour = System.currentTimeMillis() - locationAddressInfo.cacheTime <= 24 * 60 * 60 * 1000;
            if (locationAddressInfo != null && isIn24Hour) {
                return locationAddressInfo;
            }
        } catch (Exception e) {
            LogUtils.e(TAG, "getCacheLocation parse error");
        }
        return null;
    }

    /** 最近一次的添加地址 */
    private AddressListItem getRecentAddress(List<AddressListItem> addressInfos) {
        if (addressInfos == null || addressInfos.isEmpty()) return null;
        return addressInfos.get(0);
    }

    /** 请求地址列表 */
    @SuppressLint("CheckResult")
    public void getAddressList(BaseFragment fragment) {
        getAddressInfosObservable(fragment)
                .subscribe(addressInfos -> {
                    addressInfosLiveData.setValue(addressInfos);
                }, throwable -> {
                    addressInfosFailLiveData.setValue(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /** by定位请求商铺信息 */
    @SuppressLint("CheckResult")
    public void getPositioner(BaseFragment fragment, double latitude, double longitude, String areaCode) {
        getPositionerObservable(latitude, longitude, areaCode)
                .subscribe(positionerLiveData::setValue, throwable -> {
                    positionerFailLiveData.setValue(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /** 更改定位,拉取商铺信息,同时发送通知 */
    public void callAddressChange(int source, BaseFragment fragment, LocationAddressInfo locationAddressInfo,
                                  CurrentAddressInfo currentAddressInfo) {
        LogUtils.e(TAG, "callAddressChange source:" + source);
        LocationAddressInfo defaultLocationAddressInfo = LocationAddressInfo.buildDefault();
        double latitude = defaultLocationAddressInfo.latLng.latitude;
        double longitude = defaultLocationAddressInfo.latLng.longitude;
        String areaCode = defaultLocationAddressInfo.areaCode;
        if (locationAddressInfo != null) {
            latitude = locationAddressInfo.latLng.latitude;
            longitude = locationAddressInfo.latLng.longitude;
            areaCode = locationAddressInfo.areaCode;
        } else if (currentAddressInfo != null) {
            latitude = currentAddressInfo.deliveryAddressInfo.latitude;
            longitude = currentAddressInfo.deliveryAddressInfo.longitude;
            areaCode = currentAddressInfo.deliveryAddressInfo.regionCode;
        } else {
            new Throwable("获取店铺参数有问题");
        }
        Disposable disposable = RetrofitClient.getInstance()
                .getNewApiService()
                .getlocation(longitude, latitude, areaCode)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap((Function<HomepageStoreBean, ObservableSource<List<StoreIdTypeBean>>>) result -> {
                    if (result != null && result.getSuccess() && result.getData() != null) {
                        List<StoreIdTypeBean> storeIdTypeList = new ArrayList<>();
                        List<HomepageStoreBean.DeliveryStoreList> deliveryStoreList = result.getData().getDeliveryStoreList();
                        if (deliveryStoreList != null && deliveryStoreList.size() > 0) {
                            for (HomepageStoreBean.DeliveryStoreList deliveryStore : deliveryStoreList) {
                                long storeId2 = deliveryStore.getStoreId();
                                long storeCoverageId = deliveryStore.getStoreCoverageId();
                                int deliveryType2 = deliveryStore.getDeliveryType();
                                double storeDistance = deliveryStore.getStoreDistance();
                                int walmartCode = deliveryStore.getWalmartCode();

                                StoreIdTypeBean storeIdTypeBean2 = new StoreIdTypeBean();
                                storeIdTypeBean2.setStoreId(storeId2);
                                storeIdTypeBean2.setDeliveryType(deliveryType2);
                                storeIdTypeBean2.setStoreDistance(storeDistance);
                                storeIdTypeBean2.setStoreCoverageId(storeCoverageId);
                                storeIdTypeBean2.setWalmartCode(walmartCode);
                                storeIdTypeList.add(storeIdTypeBean2);
                            }
                        }
                        return Observable.just(storeIdTypeList);
                    }
                    return Observable.error(new Throwable("数据异常"));
                }).subscribe(storeIdTypeList -> {
                    List<String> positioners = new ArrayList<>();
                    String positioner = "";
                    StringBuffer sids = new StringBuffer();
                    List<Integer> storeDeliveryTypeList = new ArrayList<>();
                    Map<Integer, Long> storeCoverageIdMap = new HashMap<>();
                    if (storeIdTypeList != null && storeIdTypeList.size() > 0) {
                        for (StoreIdTypeBean storeIdTypeBean : storeIdTypeList) {
                            storeDeliveryTypeList.add(storeIdTypeBean.getDeliveryType());
                            storeCoverageIdMap.put(storeIdTypeBean.getDeliveryType(), storeIdTypeBean.getStoreCoverageId());
                            positioners.add(storeIdTypeBean.getStoreId() + "-" + storeIdTypeBean.getDeliveryType() + "-" + storeIdTypeBean.getStoreDistance());
                        }
                        positioner = String.join(",", positioners);
                        //升序排序,然后获取storeCoverageId
//                        Collections.sort(storeDeliveryTypeList);
                        for (int i = 0; i < storeDeliveryTypeList.size(); i++) {
                            if (i == 0) {
                                sids.append(storeCoverageIdMap.get(storeDeliveryTypeList.get(i)));
                            } else {
                                sids.append(",");
                                sids.append(storeCoverageIdMap.get(storeDeliveryTypeList.get(i)));
                            }
                        }
                    }
                    Log.i(TAG, "positioner:" + positioner);
                    ShareInfo info = ShareInfo.getInstance();
                    info.setPositioner(positioner);
                    info.setSids(sids.toString());
                    info.setStoreIdTypeList(storeIdTypeList);
                    try {
                        if (locationAddressInfo != null) {
                            ShareInfo.getInstance().setLocationAddressInfo(locationAddressInfo);
                            LocationManager.getInstance().callAddressChange();
                        } else if (currentAddressInfo != null) {
                            ShareInfo.getInstance().setCurrentAddressInfo(currentAddressInfo);
                            LocationManager.getInstance().callAddressChange();
                        }
                    } catch (Exception e) {
                        Log.e("callAddressChange", e.getMessage());
                    }
                    EventBus.getDefault().post(new AddressChangeSuccessEvent(this, AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS));
                    callAddressChangeLiveData.setValue(true);
                }, throwable -> {
                    callAddressChangeLiveData.setValue(false);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /** 地址列表请求 */
    private Observable<List<AddressListItem>> getAddressInfosObservable(BaseFragment fragment) {
        return RetrofitClient.getInstance().getNewApiService()
                .getAddressList()
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap((Function<AddressListBean, ObservableSource<List<AddressListItem>>>) result -> {
                    if (result != null && result.getSuccess() && result.getData() != null) {
                        List<AddressListItem> addressInfos = result.getData();
                        if (addressInfos == null) {
                            addressInfos = new ArrayList<>();
                        }
                        ShareInfo.getInstance().setDeliveryAddressList(addressInfos);
                        return Observable.just(addressInfos);
                    }
                    return Observable.error(new Throwable("数据异常"));
                });
    }

    /** by定位获取商铺信息请求 */
    private Observable<List<StoreIdTypeBean>> getPositionerObservable(double latitude, double longitude, String areaCode) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getlocation(longitude, latitude, areaCode)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap((Function<HomepageStoreBean, ObservableSource<List<StoreIdTypeBean>>>) result -> {
                    if (result != null && result.getSuccess() && result.getData() != null) {
                        List<StoreIdTypeBean> storeIdTypeList = new ArrayList<>();
                        List<HomepageStoreBean.DeliveryStoreList> deliveryStoreList = result.getData().getDeliveryStoreList();
                        if (deliveryStoreList != null && deliveryStoreList.size() > 0) {
                            for (HomepageStoreBean.DeliveryStoreList deliveryStore : deliveryStoreList) {
                                long storeId2 = deliveryStore.getStoreId();
                                int deliveryType2 = deliveryStore.getDeliveryType();
                                double storeDistance = deliveryStore.getStoreDistance();
                                StoreIdTypeBean storeIdTypeBean2 = new StoreIdTypeBean();
                                storeIdTypeBean2.setStoreId(storeId2);
                                storeIdTypeBean2.setDeliveryType(deliveryType2);
                                storeIdTypeBean2.setStoreDistance(storeDistance);
                                storeIdTypeList.add(storeIdTypeBean2);
                            }
                        }
                        return Observable.just(storeIdTypeList);
                    }
                    return Observable.error(new Throwable("数据异常"));
                });
    }

}
