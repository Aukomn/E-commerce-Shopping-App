package cn.walmart.app.home.decoration.viewmodel;

import androidx.lifecycle.MutableLiveData;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class DecorationViewModel extends HyperBaseViewModel {

    public final MutableLiveData<List<GoodsListItemBean>> engineMainList = new MutableLiveData<>();
    public final MutableLiveData<List<PlatformPageMultiItem>> engineDecorationList = new MutableLiveData<>();

    public void initDecorationPage(String type, String id, String cityCode, String areaCode, double longitude, double latitude, String position) {
        Disposable subscribe = requestDecorationData(type, id, cityCode, areaCode, longitude, latitude, position)
                .map(result -> {
                    if (result.getModuleList().isEmpty()) {
                        return Collections.<PlatformPageMultiItem>emptyList();
                    }
                    return result.getModuleList().stream()
                            .filter(it -> serviceTypeMapping(it.getTemplateCode()) != ServiceType.SERVICE_UNKNOWN)
                            .map(it -> {
                                ServiceType serviceType = serviceTypeMapping(it.getTemplateCode());
                                return new PlatformPageMultiItem(serviceType, it);
                            })
                            .collect(Collectors.toList());
                })
                .map(list -> {
                    if (list.isEmpty()) {
                        return list;
                    }
                    PlatformPageMultiItem lastItem = list.get(list.size() - 1);
                    if (lastItem.getServiceType() == ServiceType.SERVICE_TABS || lastItem.getServiceType() == ServiceType.SERVICE_TWO_COLUMN) {
                        return list.subList(0, list.size() - 1);
                    } else {
                        return list;
                    }
                })
                .subscribe(
                        engineDecorationList::setValue,
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                        }
                );
    }

    private Observable<ReleasePageBean> requestDecorationData(String type, String id, String cityCode, String areaCode, double longitude, double latitude, String position) {
        return RetrofitClient.getInstance().getNewApiService()
                .fetchDecorationData("zh_CN", type, cityCode, areaCode, longitude, latitude, position, id, null, null)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnNext(it -> BuriedPointUtil.getInstance().setPageId(String.valueOf(it.getId())));
    }

    private ServiceType serviceTypeMapping(String templateCode) {
        switch (templateCode) {
            case "goods":
                return ServiceType.SERVICE_NEW_TRY;
            case "img-text-nav":
                return ServiceType.SERVICE_BANNER;
            case "img-map":
                return ServiceType.SERVICE_HEAT;
            case "tabs":
                return ServiceType.SERVICE_TABS;
            case "coupon":
                return ServiceType.SERVICE_COUPON;
            case "showcase":
                return ServiceType.SERVICE_WINDOW;
            case "goods-recommend":
                return ServiceType.SERVICE_TWO_COLUMN;
            default:
                return ServiceType.SERVICE_UNKNOWN;
        }

    }

}
