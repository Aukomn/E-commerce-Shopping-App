package cn.walmart.app.home.decoration;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_NEW_TRY;

import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import com.chad.library.adapter4.BaseSingleItemAdapter;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.home.decoration.entity.GoodsListPointData;
import cn.walmart.app.home.decoration.entity.Pagination;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TabsBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.MainCouponResultBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class DecorationViewModel extends HyperBaseViewModel {

    public final MutableLiveData<String> decorationModuleName = new MutableLiveData<>();
    public final MutableLiveData<String> decorationBackground = new MutableLiveData<>();
    public final MutableLiveData<String> decorationBgColor = new MutableLiveData<>();
    public final MutableLiveData<String> decorationTabBgColor = new MutableLiveData<>();
    public final MutableLiveData<Pagination> engineMainListPagination = new MutableLiveData<>();
    public final MutableLiveData<List<GoodsListItemBean>> engineMainListInit = new MutableLiveData<>();
    public final MutableLiveData<List<GoodsListItemBean>> engineMainListLoad = new MutableLiveData<>();
    public final MutableLiveData<List<PlatformPageMultiItem>> engineDecorationList = new MutableLiveData<>();
    public final MutableLiveData<List<ThreeColumnsTitle>> engineTabsList = new MutableLiveData<>();
    public final MutableLiveData<Pair<List<ThreeColumnsTitle>, String>> engineTabsTop = new MutableLiveData();
    public final Map<Long, TemplateVariableBean> engineGoodsStyle = new HashMap<>();//所有的商品瀑布流对应的样式数据
    public final Map<Long, GoodsListPointData> engineGoodsPointDataList = new HashMap<>();//所有的商品瀑布流对应的module数据

    public DecorationViewModel() {
        RxJavaPlugins.setErrorHandler(throwable -> {
            Timber.e(throwable);
            showToast(throwable.getMessage());
        });
    }

    public Pagination fetchPagination() {
        if (engineMainListPagination.getValue() == null) {
            engineMainListPagination.setValue(new Pagination());
        }
        return engineMainListPagination.getValue();
    }

    public void initDecorationPage(String type, String id, String cityCode, String areaCode, double longitude, double latitude, String position) {
        if (TextUtils.isEmpty(id)) {
            BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.homePage);
        } else {
            BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.decorate);
        }
        engineGoodsStyle.clear();
        Disposable subscribe = requestDecorationData(type, id, cityCode, areaCode, longitude, latitude, position)
                .map(result -> {
                    if (TextUtils.isEmpty(result.getDisplayTitle())) {
                        result.setDisplayTitle("营销页");
                    }
                    if (!TextUtils.isEmpty(result.getBgImg())) {
                        decorationBackground.setValue(result.getBgImg());
                    }
                    if (!TextUtils.isEmpty(result.getBgColor())) {
                        decorationBgColor.setValue(result.getBgColor());
                    }
                    decorationModuleName.setValue(result.getDisplayTitle());
                    if (result.getModuleList().isEmpty()) {
                        return Collections.<PlatformPageMultiItem>emptyList();
                    }
                    if (TextUtils.isEmpty(id)) {
                        BuriedPointUtil.getInstance().setHomePageId(String.valueOf(result.getId()));
                    }
                    engineGoodsPointDataList.clear();
                    for (int i = 0; i < result.getModuleList().size(); i++) {
                        ReleasePageBean.ModuleListBean moduleListBean = result.getModuleList().get(i);
                        ServiceType serviceType = serviceTypeMapping(moduleListBean.getTemplateCode());
                        if (serviceType == ServiceType.SERVICE_TABS) {
                            if (moduleListBean.getTemplateVariable().getTabs() != null) {
                                for (int j = 0; j < moduleListBean.getTemplateVariable().getTabs().size(); j++) {
                                    TabsBean tabs = moduleListBean.getTemplateVariable().getTabs().get(j);
                                    GoodsListPointData pointData = new GoodsListPointData();
                                    pointData.setIndex(i+1);//页签下的商品瀑布流，index+1
                                    pointData.setTitle(moduleListBean.getTemplateVariable().getCustomName());
                                    pointData.setModuleId(String.valueOf(tabs.getModules().get(0).getId()));
                                    pointData.setTabsIndex(j+1);
                                    pointData.setTabsTitle(tabs.getTitle());
                                    engineGoodsPointDataList.put(tabs.getModules().get(0).getId(), pointData);
                                }
                            }
                        } else if (serviceType == ServiceType.SERVICE_TWO_COLUMN) {
                            GoodsListPointData pointData = new GoodsListPointData();
                            pointData.setIndex(i);
                            pointData.setTitle(moduleListBean.getTemplateVariable().getCustomName());
                            pointData.setModuleId(String.valueOf(moduleListBean.getId()));
                            engineGoodsPointDataList.put(moduleListBean.getId(), pointData);
                        }
                    }
                    return result.getModuleList().stream()
                            .filter(it -> serviceTypeMapping(it.getTemplateCode()) != ServiceType.SERVICE_UNKNOWN)
                            .map(it -> {
                                ServiceType serviceType = serviceTypeMapping(it.getTemplateCode());
                                if (serviceType == ServiceType.SERVICE_TABS) {
                                    decorationTabBgColor.setValue(it.getTemplateVariable().getBackgroundColor());
                                }
                                return new PlatformPageMultiItem(serviceType, it);
                            })
                            .collect(Collectors.toList());
                })
                .flatMap(list -> {
                    if (list.isEmpty()) {
                        return Observable.empty();
                    }
                    return Observable.fromIterable(list)
                            .zipWith(Observable.range(0, Integer.MAX_VALUE), (item, index) -> {
                                item.setEngineList(List.of(item));
                                item.setEngineIndex(index);
                                item.setIsLastWidgets(index == list.size() - 1);
                                return item;
                            })
                            .flatMap(it -> {
                                if (it.getServiceType() == ServiceType.SERVICE_COUPON) {
                                    return requestCouponListData(String.valueOf(it.getModuleListBean().getId()), position)
                                            .flatMap(item -> {
                                                if (item != null) {
                                                    it.setEngineList(item.getListObj());
                                                }
                                                return Observable.just(it);
                                            });
                                }
                                if (it.getServiceType() == ServiceType.SERVICE_WINDOW) {
                                    return requestDisplayWindowGoodsListData(it.getModuleListBean().getId(), it.getModuleListBean().getGroupKeys(), position)
                                            .flatMap(item -> {
                                                it.setEngineList(item);
                                                return Observable.just(it);
                                            });
                                }
                                if (it.getServiceType() == ServiceType.SERVICE_NEW_TRY) {
                                    return requestNewTryGoodsListData(it.getModuleListBean().getId(), position)
                                            .flatMap(item -> {
                                                it.setEngineList(item);
                                                return Observable.just(it);
                                            });
                                }
                                if (it.getServiceType() == ServiceType.SERVICE_TWO_COLUMN) {
                                    engineGoodsStyle.put(it.getModuleListBean().getId(), it.getModuleListBean().getTemplateVariable());
                                    return requestMainListData("", String.valueOf(it.getModuleListBean().getId()), areaCode, position)
                                            .flatMap(result -> {
                                                it.setEngineList(result);
                                                return Observable.just(it);
                                            });
                                }
                                return Observable.just(it);
                            })
                            .toSortedList(Comparator.comparingInt(PlatformPageMultiItem::getEngineIndex))
                            .toObservable();
                })
                .flatMap(list -> {
                    PlatformPageMultiItem lastItem = list.get(list.size() - 1);
                    boolean isSpecialType = lastItem.getServiceType() == ServiceType.SERVICE_TABS || lastItem.getServiceType() == ServiceType.SERVICE_TWO_COLUMN;
                    if (isSpecialType) {
                        if (lastItem.getServiceType() == ServiceType.SERVICE_TABS) {
                            engineDecorationList.setValue(list);
                        } else {
                            List<PlatformPageMultiItem> mainList = list.subList(0, list.size() - 1);
                            engineDecorationList.setValue(mainList);
                        }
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
                    fetchPagination().moduleId = String.valueOf(item.getModuleListBean().getId());
                    if (item.getServiceType() == ServiceType.SERVICE_TABS) {
                        ReleasePageBean.ModuleListBean firstModuleList = item.getModuleListBean().getTemplateVariable().getTabs().get(0).getModules().get(0);
                        fetchPagination().moduleId = String.valueOf(firstModuleList.getId());
                        engineGoodsStyle.put(firstModuleList.getId(), firstModuleList.getTemplateVariable());
                    }
                    return requestMainListData(fetchPagination().sequenceId, fetchPagination().moduleId, areaCode, position);
                })
                .subscribe(
                        result -> {
                            engineMainListInit.setValue(result);
                            engineMainListPagination.setValue(fetchPagination());
                        },
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            fetchPagination().throwable = throwable;
                            engineMainListPagination.setValue(fetchPagination());
                        }
                );
    }

    public void loadNewMainListData(String moduleId, String areaCode, String position) {
        fetchPagination().init();
        fetchPagination().moduleId = moduleId;
        loadMainListData(areaCode, position);
    }

    public void getCouponById(DecorationService service, int position, String couponId) {
        Disposable subscribe = fetchCouponById(couponId)
                .subscribe(
                        result -> {
                            //noinspection unchecked
                            PlatformPageMultiItem item = ((BaseSingleItemAdapter<PlatformPageMultiItem, ?>) service.getAdapter()).getItem();
                            if (item == null) return;
                            //noinspection unchecked
                            List<CouponInfo.CouponItem> engineList = (List<CouponInfo.CouponItem>) item.getEngineList();
                            CouponInfo.CouponItem couponItem = engineList.get(position);
                            couponItem.setCouponStatus(result.getCouponStatus());
                            service.getAdapter().notifyItemChanged(0);
                        },
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                        }
                );
    }

    public void addProductToCart(DecorationService service, int position, String locationPosition, String mpId, int itemType, int[] rlAddLocation) {
        Disposable subscribe = addGoodsCart(mpId, itemType, rlAddLocation)
                .flatMap(result -> requestProductCartCount(mpId, locationPosition)
                        .flatMap(item -> {
                            if (item.isSuccess()) {
                                return Observable.just(item.getData());
                            }
                            return Observable.error(new RuntimeException(item.getMessage()));
                        })
                        .flatMap(map -> {
                            if (!map.containsKey(mpId) || map.get(mpId) == null) {
                                return Observable.just(0);
                            }
                            CartNumberEvent event = new CartNumberEvent();
                            event.setNum(map.get(mpId));
                            event.setIds(mpId);
                            EventBus.getDefault().post(event);
                            return Observable.just(Objects.requireNonNull(map.get(mpId)));
                        }))
                .subscribe(
                        result -> {
                            if (service == null) {
                                return;
                            }
                            //noinspection unchecked
                            List<GoodsListItemBean> items = (List<GoodsListItemBean>) service.getAdapter().getItems();
                            GoodsListItemBean goodsListItemBean = items.get(position);
                            goodsListItemBean.setAddNum(result);
                            service.getAdapter().notifyItemChanged(position);
                        },
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                        }
                );
    }

    public void loadMainListData(String areaCode, String position) {
        Disposable subscribe = requestMainListData(fetchPagination().sequenceId, fetchPagination().moduleId, areaCode, position)
                .subscribe(
                        result -> {
                            if (fetchPagination().pageNum == 2) {
                                engineMainListInit.setValue(result);
                            } else {
                                engineMainListLoad.setValue(result);
                            }
                            engineMainListPagination.setValue(fetchPagination());
                        },
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            fetchPagination().throwable = throwable;
                            engineMainListPagination.setValue(fetchPagination());
                        }
                );
    }

    private Observable<ReleasePageBean> requestDecorationData(String type, String id, String cityCode, String areaCode, double longitude, double latitude, String position) {
        return RetrofitClient.getInstance().getNewApiService()
                .fetchDecorationData("zh_CN", type, cityCode, areaCode, longitude, latitude, position, id, null, null)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private Observable<List<GoodsListItemBean>> requestMainListData(String sequenceId, String moduleId, String areaCode, String position) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("sequenceId", sequenceId);
        params.put("moduleId", moduleId);
        params.put("positioner", position);
        params.put("currentPage", fetchPagination().pageNum);
        params.put("itemsPerPage", fetchPagination().pageSize);
        params.put("preview", "0");
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductHome(params)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnNext(result -> fetchPagination().sequenceId = result.getSequenceId())
                .doOnNext(result -> fetchPagination().hasMore = result.isHasMore())
                .doOnNext(result -> fetchPagination().pageNum++)
                .flatMap(result -> {
                    if (!result.getListObj().isEmpty()) {
                        String ids = String.join(",", result.getListObj().stream().map(GoodModuleDataBean.ListObj::getMpId).collect(Collectors.toList()));
                        return Observable.zip(
                                        requestProductPrice(ids, areaCode, position),
                                        requestProductCartCount(ids, position),
                                        (result1, result2) -> new Pair<>(result1.getData(), result2.getData())
                                )
                                .flatMap(it -> {
                                    GoodModuleDataBean bean = priceMapping(result, it.first,it.second);
                                    return Observable.just(goodsListItemMapping(moduleId,bean.getListObj(), it.second));
                                });
                    } else {
                        return Observable.just(Collections.emptyList());
                    }
                });
    }

    private Observable<BaseReq<List<CategoryProductsPriceEntity>>> requestProductPrice(String ids, String areaCode, String position) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(ids, areaCode, position)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private Observable<BaseReq<Map<String, Integer>>> requestProductCartCount(String ids, String position) {
        if (!AccountHelper.getInstance().isLogin()) {
            BaseReq<Map<String, Integer>> req = new BaseReq<>();
            req.setSuccess(true);
            req.setCode("0");
            req.setData(new HashMap<>());
            return Observable.just(req);
        }
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, position, ids)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io());
    }

    private List<GoodsListItemBean> goodsListItemMapping(String moduleId, List<GoodModuleDataBean.ListObj> listObj, Map<String, Integer> cartCountMap) {
        ArrayList<GoodsListItemBean> goodsList = new ArrayList<>();
        TemplateVariableBean temp = engineGoodsStyle.get(Long.parseLong(moduleId));
        GoodsListPointData pointData = engineGoodsPointDataList.get(Long.parseLong(moduleId));
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())) {
                    bean.setId(Long.parseLong(data.getMpId()));
                }
                bean.setModuleId(moduleId);
                if (temp != null) {
                    bean.setShowHer(temp.isShowHermesLabel());
                    bean.setAddBtnColor(temp.getBuyButtonColor());
                }
                if (pointData != null) {
                    bean.setIndex(pointData.getIndex());
                    bean.setTitle(pointData.getTitle());
                    bean.setTabsIndex(pointData.getTabsIndex());
                    bean.setTabsTitle(pointData.getTabsTitle());
                }
                bean.setFirstName(data.getMpName());
                bean.setSecondName(data.getSubtitle());
                if (data.getSellingPoints() != null && !data.getSellingPoints().isEmpty()) {
                    bean.setSellingPoints(data.getSellingPoints().get(0));
                }
                bean.setDeliveryType(data.getDeliveryType());
                String goodsUrl = data.getPicUrl();
                if (!TextUtils.isEmpty(data.getUrl600())) {
                    goodsUrl = data.getUrl600();
                }
                /*if (!TextUtils.isEmpty(data.getUrl300())) {
                    goodsUrl = data.getUrl300();
                } else if (!TextUtils.isEmpty(data.getUrl600())) {
                    goodsUrl = data.getUrl600();
                } else if (!TextUtils.isEmpty(data.getUrl1300())) {
                    goodsUrl = data.getUrl1300();
                } else {
                    goodsUrl = data.getPicUrl();
                }*/
                bean.setPictureUrl(goodsUrl);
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

                // 设置购物车数量
                Integer cartCount = cartCountMap.get(data.getMpId());
                if (cartCount != null) {
                    bean.setAddNum(cartCount);
                }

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
                            option.setName(optionTag.tagName);
                            if (TextUtils.isEmpty(optionTag.firstLevelTagDesc)) {
                                option.setDesc(optionTag.tagDesc);
                            } else {
                                option.setDesc(optionTag.firstLevelTagDesc);
                            }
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

    private GoodModuleDataBean priceMapping(GoodModuleDataBean result, List<CategoryProductsPriceEntity> productsPrice,Map<String,Integer> countMap) {
        for (GoodModuleDataBean.ListObj obj : result.getListObj()) {
            String id = obj.getMpId();
            for (CategoryProductsPriceEntity entity : productsPrice) {
                String id2 = String.valueOf(entity.getMpId());
                if (id2.equals(id)) {
                    obj.setHermesType(String.valueOf(entity.hermesType));
                    double price = getRealPrice(entity.salePriceWithTax, String.valueOf(entity.memberPrice), String.valueOf(entity.hermesPrice));
                    obj.setPrice(String.valueOf(price));
                    obj.setOptionTagList(entity.optionTagList);
                    obj.setCouponTagList(entity.couponTagList);
                    obj.setStockNum("" + entity.stockNum);
                    obj.setUnit(entity.unit);
                    if (entity.strikeThroughPrice != null) {
                        obj.setStrikeThroughPrice(String.valueOf(entity.strikeThroughPrice));
                    }
                    if (countMap!= null && countMap.containsKey(id2)){
                        obj.setQuantityInCart(countMap.get(id2));
                    }
                    break;
                }
            }
        }
        return result;
    }

    private double getRealPrice(double salePriceWithTax, String memberPrice, String hermesPrice) {
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)) {
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)) {
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if (memberPriceValue == -1 && hermesPriceValue == -1) {
            realPrice = salePriceWithTax;
        } else if (memberPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, hermesPriceValue);
        } else if (hermesPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, memberPriceValue);
        } else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        return realPrice;
    }

    //橱窗商品
    public Observable<List<GoodModuleDataBean.ListObj>> requestDisplayWindowGoodsListData(long moduleId, String groupKeys, String position) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDisplayWindow(moduleId, position, groupKeys, 1, 100)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(result -> {
                    if (!result.getListObj().isEmpty()) {
                        String ids = String.join(",", result.getListObj().stream().map(GoodModuleDataBean.ListObj::getMpId).collect(Collectors.toList()));
                        return requestProductPrice(ids, ShareInfo.getInstance().getAreaCode(), position)
                                .flatMap(it -> {
                                    GoodModuleDataBean bean = priceMapping(result, it.getData(),null);
                                    return Observable.just(bean.getListObj());
                                });
                    } else {
                        return Observable.just(new ArrayList<>());
                    }
                });
    }

    // 新人尝鲜价的商品
    public Observable<List<GoodModuleDataBean.ListObj>> requestNewTryGoodsListData(long moduleId, String position) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductNewCustomer(moduleId, position, 1, 100)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(result -> {
                    if (!result.getListObj().isEmpty()) {
                        String ids = String.join(",", result.getListObj().stream().map(GoodModuleDataBean.ListObj::getMpId).collect(Collectors.toList()));
                        return Observable.zip(
                                        requestProductPrice(ids, ShareInfo.getInstance().getAreaCode(), position),
                                        requestProductCartCount(ids, position),
                                        (result1, result2) -> new Pair<>(result1.getData(), result2.getData())
                                )
                                .flatMap(it -> {
                                    GoodModuleDataBean bean = priceMapping(result, it.first,it.second);
                                    return Observable.just(bean.getListObj());
                                });
                    } else {
                        return Observable.just(new ArrayList<>());
                    }
                });
    }

    //优惠券列表
    public Observable<CouponInfo> requestCouponListData(String moduleId, String position) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getHomePageCoupons(moduleId, position, 1, 20, 1)
                .map(new ResultCodeTransformFunction<>())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io());
    }


    //加入购物车
    private Observable<String> addGoodsCart(String mpId, int itemType, int[] rlAddLocation) {
        AddCartReq params = AddCartReq.getParams();
        params.detail = new AddCartReq.GoodsReq(
                itemType, 1, mpId
        );
        params.positioner = ShareInfo.getInstance().getPositioner();
        return RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(result -> {
                    if (result.isSuccess()) {
                        return Observable.just(result);
                    }
                    showToast(result.getMessage());
                    return Observable.error(new RuntimeException(result.getMessage()));
                })
                .doOnNext(result -> {
                    CartNumberEvent event = new CartNumberEvent();
                    event.setStartLocation(rlAddLocation);
                    EventBus.getDefault().post(event);
                })
                .flatMap(result -> Observable.just(mpId));
    }

    //领取优惠券
    private Observable<MainCouponResultBean> fetchCouponById(String couponId) {
        Map<String, Object> options = new HashMap<>();
        options.put("id", couponId);
        options.put("activityPlatform", 1);
        return RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCouponById(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .flatMap(result -> {
                    if (result.isSuccessful()) {
                        return Observable.just(result.getData());
                    }
                    return Observable.error(new RuntimeException(result.getMsg()));
                });
    }

}
