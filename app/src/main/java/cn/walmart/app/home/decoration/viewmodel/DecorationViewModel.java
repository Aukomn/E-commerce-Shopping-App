package cn.walmart.app.home.decoration.viewmodel;

import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemutil.StringUtil;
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
                .flatMap(list -> {
                    if (list.isEmpty()) {
                        engineDecorationList.setValue(list);
                        return Observable.empty();
                    }
                    PlatformPageMultiItem lastItem = list.get(list.size() - 1);
                    boolean isSpecialType = lastItem.getServiceType() == ServiceType.SERVICE_TABS ||
                            lastItem.getServiceType() == ServiceType.SERVICE_TWO_COLUMN;
                    if (isSpecialType) {
                        List<PlatformPageMultiItem> mainList = list.subList(0, list.size() - 1);
                        engineDecorationList.setValue(mainList);
                        return Observable.just(lastItem);
                    } else {
                        engineDecorationList.setValue(list);
                        return Observable.empty();
                    }
                })
                .flatMap(item -> {
                    if (item == null) {
                        List<GoodsListItemBean> emptyList = Collections.emptyList();
                        return Observable.just(emptyList);
                    }
                    return requestMainListData("", String.valueOf(item.getModuleListBean().getId()), position, 1, 10)
                            .flatMap(result -> Observable.just(goodsListItemMapping(result.getListObj())));
                })
                .doOnNext(engineMainList::setValue)
                .subscribe(
                        result -> {
                        },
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

    private Observable<GoodModuleDataBean> requestMainListData(String sequenceId, String moduleId, String position, int currentPage, int pageSize) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("sequenceId", sequenceId);
        params.put("moduleId", moduleId);
        params.put("positioner", position);
        params.put("currentPage", currentPage);
        params.put("itemsPerPage", pageSize);
        params.put("preview", "0");
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductHome(params)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private Observable<BaseReq<List<CategoryProductsPriceEntity>>> requestProductPrice(String goodsIds, String areaCode, String position) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(goodsIds, areaCode, position)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private List<GoodsListItemBean> goodsListItemMapping(List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<GoodsListItemBean> goodsList = new ArrayList<>();
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())) {
                    bean.setId(Long.parseLong(data.getMpId()));
                }
                bean.setFirstName(data.getMpName());
                bean.setSecondName(data.getSubtitle());
                if (data.getSellingPoints() != null && !data.getSellingPoints().isEmpty()) {
                    bean.setSellingPoints(data.getSellingPoints().get(0));
                }
                bean.setDeliveryType(data.getDeliveryType());
                bean.setPictureUrl(data.getPicUrl());
                if (!TextUtils.isEmpty(data.getPrice())) {
                    bean.setPrice(Double.parseDouble(data.getPrice()));
                }
                if (!TextUtils.isEmpty(data.getStrikeThroughPrice())) {
                    bean.setStrikePrice(Double.parseDouble(data.getStrikeThroughPrice()));
                }
                if (!TextUtils.isEmpty(data.getStockNum())) {
                    bean.setStockNum((int) Double.parseDouble(data.getStockNum()));
                }
                bean.setSpuId(data.getSpuId());
                bean.setSpuName(data.getSpuName());
                bean.setRecommendService(data.getRecommendService());
                bean.setMoreStyle(data.getSpuflag() == 1);
                bean.setShowNewCustomer("1400".equals(data.getHermesType()));
                bean.setGoodsUnit(data.getUnit());
                ArrayList<String> nameTags = new ArrayList<>();
                ArrayList<String> priceTags = new ArrayList<>();
                if (data.getScripts() != null) {
                    for (GoodModuleDataBean.ListObj.ScriptBean script : data.getScripts()) {
                        switch (script.getDisplayType()) {
                            case 1://左上
                                bean.setIconTL(script.getScriptIconUrl());
                                break;
                            case 2://右上
                                bean.setIconTR(script.getScriptIconUrl());
                                break;
                            case 4://价格前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    priceTags.add(script.getScriptIconUrl());
                                }
                                break;
                            case 3://名称前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    nameTags.add(script.getScriptIconUrl());
                                }
                                break;
                        }
                    }
                }
                bean.setPriceTags(priceTags);
                bean.setNameTags(nameTags);
                ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = new ArrayList<>();
                int count = 2;
                if (data.getCouponTagList() != null) {
                    if (data.optionTagList != null && !data.optionTagList.isEmpty()) {
                        count--;
                    }
                    for (CategoryProductsPriceEntity.CouponTag coupon : data.getCouponTagList()) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            if (coupon.isInterestCard == 1) {
                                option.setType(1);
                            } else {
                                option.setType(2);
                            }
                            option.setId(coupon.id);
                            option.setDesc(coupon.tagDesc);
                            option.setName(coupon.tagName);
                            couponList.add(option);
                            count--;
                        } else {
                            break;
                        }
                    }
                }
                if (data.optionTagList != null) {
                    count = 2 - couponList.size();
                    for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            option.setType(3);
                            option.setId(optionTag.id);
                            option.setDesc(optionTag.tagDesc);
                            option.setName(optionTag.tagName);
                            couponList.add(option);
                            count++;
                        } else {
                            break;
                        }
                    }
                }
                bean.setGoodsCoupons(couponList);
                goodsList.add(bean);
            }
        }
        return goodsList;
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
