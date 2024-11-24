package cn.walmart.app.address;

import androidx.fragment.app.Fragment;

import com.amap.api.maps2d.model.LatLng;
import com.trello.rxlifecycle3.LifecycleTransformer;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.address.bean.AddressListBean;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.location.CurrentAddressInfo;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.location.LocationManager;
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


    public void initAddress(boolean isOpenLocation, Fragment fragment, LifecycleTransformer<AddressListBean> composer) {
        //默认收货地址>实时地址>最近一次历史实物订单地址>最近一次地址薄登记地址>临时地址>平台兜底地址
        getAddressList(null, composer, new AddressListener() {
            @Override
            public void getAddressListComplete(List<AddressListItem> addressInfos) {
                if (addressInfos.isEmpty()) {//无收货地址
                    startLocation(isOpenLocation, fragment);
                    return;
                }
                for (AddressListItem addressInfo : addressInfos) {
                    if (addressInfo.getIsDefault() == 1) {
                        //默认收货地址
                        ShareInfo.getInstance().setCurrentAddressInfo(CurrentAddressInfo.buildCurrentAddressInfo(addressInfo));
                        complete();
                        return;
                    }
                }
                startLocation(isOpenLocation, fragment);
            }

            @Override
            public void getAddressListFail(String failMsg) {
                startLocation(isOpenLocation, fragment);
            }
        });
    }

    private void complete() {
        LocationManager.getInstance().callAddressChange();
    }

    private void startLocation(boolean isOpenLocation, Fragment fragment) {
        if (!isOpenLocation) {//未开启定位
            locationFail();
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
                    LocationManager.getInstance().generateLocationAddressInfo();
                    complete();
                } else {//定位失败,取最近一次的收货地址
                    locationFail();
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
    private void locationFail() {
        AddressListItem recentAddress = getRecentAddress();
        if (recentAddress != null) {
            ShareInfo.getInstance().setCurrentAddressInfo(CurrentAddressInfo.buildCurrentAddressInfo(recentAddress));
            complete();
            return;
        }
        //临时缓存地址
        LocationAddressInfo cacheLocationAddressInfo = getCacheLocation();
        if (cacheLocationAddressInfo != null) {
            ShareInfo.getInstance().setLocationAddressInfo(cacheLocationAddressInfo);
            complete();
            return;
        }
        //平台兜底地址
        ShareInfo.getInstance().setLocationAddressInfo(mDefaultLocationAddressInfo);
        complete();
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

    public interface AddressListener {

        void getAddressListComplete(List<AddressListItem> addressInfos);

        void getAddressListFail(String failMsg);
    }

}
