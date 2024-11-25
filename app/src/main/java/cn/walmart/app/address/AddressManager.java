package cn.walmart.app.address;

import androidx.fragment.app.Fragment;

import com.amap.api.maps2d.model.LatLng;
import com.trello.rxlifecycle3.LifecycleTransformer;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.address.bean.AddressListBean;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.AddressChangeSuccessEvent;
import cn.walmart.app.location.CurrentAddressInfo;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.platform.home.bean.HomepageStoreBean;
import cn.walmart.app.platform.home.bean.StoreIdTypeBean;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class AddressManager {

    private static AddressManager mInstance;

    public static AddressManager getInstance() {
        if (mInstance == null) {
            mInstance = new AddressManager();
        }
        return mInstance;
    }

    private AddressManager() {
    }

    /** 默认1059店定位 */
    private LocationAddressInfo mDefaultLocationAddressInfo = LocationAddressInfo.buildDefault();

    private List<AddressListItem> addressInfos = new ArrayList<>();


    public void initAddress(boolean isOpenLocation, Fragment fragment, LifecycleTransformer<AddressListBean> addressComposer,
                            LifecycleTransformer<HomepageStoreBean> homepageComposer, GetPositionerListener getPositionerListener) {
        //默认收货地址>实时地址>最近一次历史实物订单地址>最近一次地址薄登记地址>临时地址>平台兜底地址
        getAddressList(null, addressComposer, new AddressListener() {
            @Override
            public void getAddressListComplete(List<AddressListItem> addressInfos) {
                if (addressInfos.isEmpty()) {//无收货地址
                    startLocation(isOpenLocation, fragment, homepageComposer, getPositionerListener);
                    return;
                }
                for (AddressListItem addressInfo : addressInfos) {
                    if (addressInfo.getIsDefault() == 1) {
                        //默认收货地址
                        callAddressChange(homepageComposer, null, CurrentAddressInfo.buildCurrentAddressInfo(addressInfo), getPositionerListener);
                        return;
                    }
                }
                startLocation(isOpenLocation, fragment, homepageComposer, getPositionerListener);
            }

            @Override
            public void getAddressListFail(String failMsg) {
                startLocation(isOpenLocation, fragment, homepageComposer, getPositionerListener);
            }
        });
    }

    private void startLocation(boolean isOpenLocation, Fragment fragment, LifecycleTransformer<HomepageStoreBean> homepageComposer, GetPositionerListener getPositionerListener) {
        if (!isOpenLocation) {//未开启定位
            locationFail(homepageComposer, getPositionerListener);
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
                    callAddressChange(homepageComposer, locationAddressInfo, null, getPositionerListener);
                } else {//定位失败,取最近一次的收货地址
                    locationFail(homepageComposer, getPositionerListener);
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
    public void locationFail(LifecycleTransformer<HomepageStoreBean> homepageComposer, GetPositionerListener getPositionerListener) {
        AddressListItem recentAddress = getRecentAddress();
        if (recentAddress != null) {
            callAddressChange(homepageComposer, null, CurrentAddressInfo.buildCurrentAddressInfo(recentAddress), getPositionerListener);
            return;
        }
        //临时缓存地址
        LocationAddressInfo cacheLocationAddressInfo = getCacheLocation();
        if (cacheLocationAddressInfo != null) {
            callAddressChange(homepageComposer, cacheLocationAddressInfo, null, getPositionerListener);
            return;
        }
        //平台兜底地址
        callAddressChange(homepageComposer, mDefaultLocationAddressInfo, null, getPositionerListener);
    }

    private LocationAddressInfo getCacheLocation() {
        return null;
    }

    private AddressListItem getRecentAddress() {
        if (addressInfos.isEmpty()) return null;
        return addressInfos.get(addressInfos.size() - 1);
    }


    public void getAddressList(LatLng latLng, LifecycleTransformer<AddressListBean> composer, AddressListener addressListener) {
        Double latitude = null;
        Double longitude = null;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getAddressList(latitude, longitude)
                .compose(composer)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    addressInfos = result.getData();
                    if (addressInfos == null) {
                        addressInfos = new ArrayList<>();
                    }
                    if (addressListener != null) {
                        addressListener.getAddressListComplete(addressInfos);
                    }
                }, throwable -> {
                    if (addressListener != null) {
                        addressListener.getAddressListFail(throwable.getMessage());
                    }
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void getPositioner(LifecycleTransformer<HomepageStoreBean> composer, double latitude, double longitude, String areaCode, GetPositionerListener getPositionerListener) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getlocation(longitude, latitude, areaCode)
                .compose(composer)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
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
                        List<String> positioners = new ArrayList<>();
                        String positioner = "";
                        if (storeIdTypeList != null && storeIdTypeList.size() > 0) {
                            for (StoreIdTypeBean storeIdTypeBean : storeIdTypeList) {
                                positioners.add(storeIdTypeBean.getStoreId() + "-" + storeIdTypeBean.getDeliveryType() + "-" + storeIdTypeBean.getStoreDistance());
                            }
                            positioner = String.join(",", positioners);
                        }
                        ShareInfo info = ShareInfo.getInstance();
                        info.setPositioner(positioner);
                        info.setStoreIdTypeList(storeIdTypeList);
                        if (getPositionerListener != null) {
                            getPositionerListener.getPositionerSuccess();
                        }
                        EventBus.getDefault().post(new AddressChangeSuccessEvent(this, AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS));
                    }
                }, throwable -> {
                    if (getPositionerListener != null) {
                        getPositionerListener.getPositionerFail(throwable.getMessage());
                    }
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void callAddressChange(LifecycleTransformer<HomepageStoreBean> composer, LocationAddressInfo locationAddressInfo,
                                  CurrentAddressInfo currentAddressInfo, GetPositionerListener getPositionerListener) {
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

        getPositioner(composer, latitude, longitude, areaCode, new GetPositionerListener() {
            @Override
            public void getPositionerSuccess() {
                if (locationAddressInfo != null) {
                    ShareInfo.getInstance().setLocationAddressInfo(locationAddressInfo);
                    LocationManager.getInstance().callAddressChange();
                } else if (currentAddressInfo != null) {
                    ShareInfo.getInstance().setCurrentAddressInfo(currentAddressInfo);
                    LocationManager.getInstance().callAddressChange();
                }
                if (getPositionerListener != null) {
                    getPositionerListener.getPositionerSuccess();
                }
            }

            @Override
            public void getPositionerFail(String failMsg) {
                if (getPositionerListener != null) {
                    getPositionerListener.getPositionerFail(failMsg);
                }
            }
        });


    }

    public interface AddressListener {

        void getAddressListComplete(List<AddressListItem> addressInfos);

        void getAddressListFail(String failMsg);
    }

    public interface GetPositionerListener {

        void getPositionerSuccess();

        void getPositionerFail(String failMsg);
    }

}
