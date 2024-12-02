package cn.walmart.app.platform.home.provider;

import static cn.walmart.app.platform.search.widget.CouponView.TYPE_ENOUGH_FIVE_ONE;
import static cn.walmart.app.platform.search.widget.CouponView.TYPE_ENOUGH_FIVE_TWO;
import static cn.walmart.app.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_ONE;
import static cn.walmart.app.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_THREE;
import static cn.walmart.app.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_TWO;

import android.graphics.Color;
import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.home.bean.StoreModuleDataBean;
import cn.walmart.app.platform.home.bean.StorePromotionBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.search.widget.CouponView;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.GridItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class CustomerNewTryBuyProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter customerNewTryBuyViewAdapter;
    static final int PAGE_SIZE = 6;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    BaseViewHolderExt helper;
    PlatformPageMultiItem item;
    //模板id
    long moduleId;
    //背景色
    String pageBgColor;

    public CustomerNewTryBuyProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            mPageNum++;
            bindShopList();
        }
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_shop_list;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        isLastWidgets = item.getIsLastWidgets();
        this.helper = helper;
        mPageNum = 1;
        this.item =item;
        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if(customerNewTryBuyViewAdapter == null) {
            customerNewTryBuyViewAdapter = new CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setAdapter(customerNewTryBuyViewAdapter);
        }

        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        String shopFloorBgColor = templateVariableBean.getShopFloorBgColor();
        String shopFloorIcon = templateVariableBean.getShopFloorIcon();
        String shopFloorTitle = templateVariableBean.getShopFloorTitle();
        String shopFloorTitleColor = templateVariableBean.getShopFloorTitleColor();

        LinearLayout ly_shop_floor = helper.getView(R.id.ly_shop_floor);
        if (!StringUtil.isEmpty(shopFloorBgColor)) {
            ly_shop_floor.setBackgroundColor(Color.parseColor(shopFloorBgColor));
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(shopFloorBgColor));
        }else if(!StringUtil.isEmpty(pageBgColor)){
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }
        if(!StringUtil.isEmpty(pageBgColor)){
            helper.setBackgroundColor(R.id.ll_shop_list_bg, Color.parseColor(pageBgColor));
        }
        if (!StringUtil.isEmpty(shopFloorIcon)) {
            helper.loadImage(R.id.iv_shop_logo, mContext, shopFloorIcon);
        }
        if (!StringUtil.isEmpty(shopFloorTitle)) {
            helper.setText(R.id.tv_shop_title, shopFloorTitle);
            if (!StringUtil.isEmpty(shopFloorTitleColor)) {
                helper.setTextColor(R.id.tv_shop_title, Color.parseColor(shopFloorTitleColor));
            }
        }

        if(StringUtil.isEmpty(shopFloorIcon) && StringUtil.isEmpty(shopFloorTitle)){
            helper.setGone(R.id.ly_shop_floor,false);
        }

        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        bindShopList();
    }

    private void bindShopList() {

        moduleId = item.getModuleListBean().getId();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        int limit = item.getModuleListBean().getTemplateVariable().getShopDisplayNum();
        Log.v("asdasdasdas","mPageNum=="+mPageNum);
        RetrofitClient.getInstance().getNewApiService()
                .cmsModuleStore(moduleId, mPageNum, PAGE_SIZE, latitude, longitude)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //调用促销标签
                    if(result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        queryStorePromotionTagsMap(helper, result.getListObj(),mPageNum);
                    }else {
                        canLoadMore = false;
                        helper.setGone(R.id.load_tips,false);
                        if(isLastWidgets) {
                            helper.setGone(R.id.load_end_view, true);
                        }

                    }

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取促销标签
    public void queryStorePromotionTagsMap(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj, int mPageNum) {
        ArrayList<String> storeList = new ArrayList<>();
        for (StoreModuleDataBean.ListObj obj : listObj) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeList", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .queryStorePromotionTagsMap(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    JSONObject jsonObject = new JSONObject(result);
                    JSONObject dataJSON = jsonObject.getJSONObject("data");

                    Iterator<String> iterator = dataJSON.keys();
                    while (iterator.hasNext()) {
                        String key = iterator.next();
                        String keyJSON = dataJSON.getString(key);
                        final StorePromotionBean storePromotionBean = JsonHelper.parseJson2Obj(keyJSON, StorePromotionBean.class);
                        List<PromotionIcon> tagList = storePromotionBean.getTagList();
                        for (StoreModuleDataBean.ListObj obj : listObj) {
                            if ((obj.getStoreId() + "").equals(key)) {
                                obj.setPromotionIconList(tagList);
                            }
                        }
                    }
                    //还要查一下券
                    couponThemeListMap(helper, listObj,mPageNum);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取券标签
    public void couponThemeListMap(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj,int mPageNum) {
        ArrayList<String> storeList = new ArrayList<>();
        for (StoreModuleDataBean.ListObj obj : listObj) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .couponThemeListMap(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    JSONObject jsonObject = new JSONObject(result);
                    JSONObject dataJSON = jsonObject.getJSONObject("data");

                    Iterator<String> iterator = dataJSON.keys();
                    while (iterator.hasNext()) {
                        String key = iterator.next();
                        String keyJSON = dataJSON.getString(key);
                        final List<CouponItemBean> couponItemList = JsonHelper.parseJson2List(keyJSON, CouponItemBean.class);
                        for (StoreModuleDataBean.ListObj obj : listObj) {
                            if ((obj.getStoreId() + "").equals(key)) {
                                obj.setCouponItemList(couponItemList);
                            }
                        }
                    }
                    //还特么要查一下店铺状态
                    checkStoreTime(helper, listObj,mPageNum);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void checkStoreTime(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj,int mPageNum) {
        ArrayList<String> storeList = new ArrayList<>();
        for (StoreModuleDataBean.ListObj obj : listObj) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .checkStoreTime(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<ShopStateBean> shopsIsOpen = result;
                    for(StoreModuleDataBean.ListObj obj : listObj){
                        for(ShopStateBean shopState : shopsIsOpen){
                            if(obj.getStoreId() == shopState.getStoreId()){
                                obj.setIsOpe(shopState.getStoreState());
                            }
                        }
                    }
                    setMultiItem(helper, listObj,mPageNum);
                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj,int mPageNum) {

        if(listObj.size() == PAGE_SIZE && isLastWidgets){
            canLoadMore = true;
            helper.setGone(R.id.load_tips,true);
            if(!StringUtil.isEmpty(pageBgColor)) {
                helper.setBackgroundColor(R.id.load_tips, Color.parseColor(pageBgColor));
            }
        }else {
            canLoadMore = false;
            helper.setGone(R.id.load_tips,false);
            if(isLastWidgets) {
                helper.setGone(R.id.load_end_view, true);
            }
        }

    }

    //获取商品
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(long moduleId, long storeId, CustomerNewTryBuyViewAdapter customerNewTryBuyViewAdapter) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }

        RetrofitClient.getInstance().getNewApiService()
                .getModuleCategoryIdDataForStore(moduleId, storeId, 3, latitude, longitude, "1", "-1")
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //获取价格再一起显示
                    getPriceStockList(result,customerNewTryBuyViewAdapter);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(GoodModuleDataBean moduleData, CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter customerNewTryBuyViewAdapter) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        List<GoodModuleDataBean.ListObj> listObj = moduleData.getListObj();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodModuleDataBean.ListObj obj : listObj) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getMpId().equals(plist.getMpId() + "")) {
                                obj.setPlist(plist);
                            }
                        }
                    }
                    /*customerNewTryBuyViewAdapter.setNewData(listObj);*/

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    public class CustomerNewTryBuyViewAdapter extends BaseQuickAdapter<PromotionIcon, BaseViewHolderExt> {

        public CustomerNewTryBuyViewAdapter(@Nullable List<PromotionIcon> data) {
            super(R.layout.provider_widgets_shop_promotion_tag_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionIcon item) {
            CouponView couponView = holder.getView(R.id.cv_tag);
            couponView.setPromotionType(item.getPromotionType());
            couponView.setLeftText(item.getIconText());
            couponView.setRigthText(item.getDescription());
        }
    }


    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }
}
