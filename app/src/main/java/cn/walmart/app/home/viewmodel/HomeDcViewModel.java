package cn.walmart.app.home.viewmodel;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.text.TextUtils;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemhome.bean.HomePopupADListBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.UpgradeBean;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.PreferenceUtil;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.popup.HomeAdPopup;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class HomeDcViewModel extends HyperBaseViewModel {

    public final MutableLiveData<Integer> unReadMsgCount = new MutableLiveData<>();
    public final MutableLiveData<String> deliveryTime = new MutableLiveData<>();
    public final MutableLiveData<HomePopupADListBean.AdInfo.AdMaterial.MaterialContent> adInfoMaterial = new MutableLiveData<>();
    public final MutableLiveData<UpgradeBean> upgradeBean = new MutableLiveData<>();

    public void requestUnreadMsgCount() {
        if (AccountHelper.getInstance().isLogin()){
            RetrofitClient.getInstance().getNewApiService()
                    .getUnreadMsgNew()
                    .map(new ResultCodeTransformFunction<>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(unreadMsg -> {
                        unReadMsgCount.postValue(unreadMsg.unReadMsgCount);
                    });
        }else {
            unReadMsgCount.postValue(0);
        }

    }
    public void requestDeliveryTime() {
        RetrofitClient.getInstance().getNewApiService()
                .getDeliveryTime(ShareInfo.getInstance().getPositioner() ,"")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    String deliveryTimeStr = "";
                    int type = result.getDeliveryType();//1: 极速达 2: 半日达 3: 全城配 4: 全球购
                    String day = result.getDeliveryday();//0：当天 1：明天 2：后天
                    String startTime = result.getDeliveryStartTime();
                    String time = "";
                    String data = "";
                    if (!TextUtils.isEmpty(startTime)) {
                        time = startTime;
                    }
                    if (!TextUtils.isEmpty(day)) {
                        if ("0".equals(day)) {
                        } else if ("1".equals(day)) {
                            data = "明天";
                        } else if ("2".equals(day)) {
                            data = "后天";
                        } else {
                            data = DateUtil.getAfterTime(Integer.valueOf(day), "MM月dd日");
                        }
                    }
                    switch (type) {
                        case 1:
                        case 2:
                            if (!TextUtils.isEmpty(time) || !TextUtils.isEmpty(data)) {
                                deliveryTimeStr = "最快" + data + time + "送达";
                            }
                            break;
                        case 3:
                            if (!TextUtils.isEmpty(data)) {
                                deliveryTimeStr = "最快" + data + "送达";
                            }
                            break;
                        case 4:
                            deliveryTimeStr = "24小时内发货";
                            break;
                    }
                    deliveryTime.postValue(deliveryTimeStr);
                });
    }

    public void getAdPopWidgetsInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getHomePopupADList(1, 1, 204, ShareInfo.getInstance().getPositioner(), "3000")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(widgetsList -> {
                    if (widgetsList != null && widgetsList.getAdInfos() != null && widgetsList.getAdInfos().size() > 0) {
                        HomePopupADListBean.AdInfo adInfo = widgetsList.getAdInfos().get(0);
                        HomePopupADListBean.AdInfo.AdMaterial adMaterial = filterAdMaterialBySort(adInfo);
                        adInfoMaterial.postValue(adMaterial.getMaterialContent());
                    }
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }
    /**
     * 过滤出当前展示的广告素材
     */
    private HomePopupADListBean.AdInfo.AdMaterial filterAdMaterialBySort(HomePopupADListBean.AdInfo adInfo) {
        HomePopupADListBean.AdInfo.AdMaterial adMaterial = null;
        if (adInfo != null && adInfo.getAdMaterialList() != null && adInfo.getAdMaterialList().size() > 0) {
            int curSort = -1;
            for (int i = 0; i < adInfo.getAdMaterialList().size(); i++) {
                HomePopupADListBean.AdInfo.AdMaterial curMaterial = adInfo.getAdMaterialList().get(i);
                //素材类型：1-图片，2-视频，3-优惠券
                if (curMaterial != null && 1 == curMaterial.getType()) {//广告弹窗只支持图片类型素材
                    if (curMaterial.getSort() > curSort && curMaterial.getMaterialContent() != null &&
                            curMaterial.getMaterialContent().getPicture() != null &&
                            !TextUtils.isEmpty(curMaterial.getMaterialContent().getPicture().getImg())) {
                        adMaterial = curMaterial;
                        curSort = curMaterial.getSort();
                    }
                }
            }
        }
        return adMaterial;
    }
    /**
     * 接口请求 - 站内更新
     */
    public void updateAPKData() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUpgrade2(0, "cn.walmart.o2o")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    result.isGetDesc = true;
                    upgradeBean.postValue(result);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    public void getUpdateApkInfo(UpgradeBean bean) {
        UpgradeBean info = bean;
        info.isGetDesc = false;
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermNew("1013")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    info.describe = infoBean.content;
                    upgradeBean.postValue(info);
                }, throwable -> {
                    upgradeBean.postValue(info);
                });
    }


}
