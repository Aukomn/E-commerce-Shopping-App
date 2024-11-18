package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Color;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StoreModuleDataBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_FIVE_ONE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_FIVE_TWO;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_ONE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_THREE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_ONE_TWO;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_THREE_ONE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_THREE_THREE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_THREE_TWO;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_TWO_FOUR;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_TWO_ONE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_TWO_THREE;
import static com.yijiago.ecstore.platform.search.widget.CouponView.TYPE_ENOUGH_TWO_TWO;

//首页挂件--店铺列表(分页模式)
public class ShopListPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    ShopsItemAdapter shopsItemAdapter;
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
    //促销和券是否展开(默认缩进)
    boolean isExpandAll = false;
    //背景色
    String pageBgColor;

    public ShopListPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            mPageNum++;
            bindShopList();
        }
        Log.v("asdasdasdas","load============================");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.SHOP_LIST;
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
        if(shopsItemAdapter == null) {
            shopsItemAdapter = new ShopsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                        .showLastDivider(false)
                        .build());
            }
            /*shopsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
            shopsItemAdapter.setEnableLoadMore(false);
            shopsItemAdapter.setPreLoadNumber(3);
            shopsItemAdapter.setOnLoadMoreListener(() -> {
                Log.v("asdasdasdas","00000000=="+mPageNum);
                bindShopList(helper, item);
            });*/
            recommendGoodsRV.setAdapter(shopsItemAdapter);
        }

        /*recommendGoodsRV.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                Log.v("asdasdasdas","onScrolled111==");
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                RecyclerView.LayoutManager manager = recyclerView.getLayoutManager();//获取LayoutManager
                LinearLayoutManager linearManager = (LinearLayoutManager) manager;
                int lastVisibleItem = linearManager.findLastVisibleItemPosition();
                Log.v("asdasdasdas","onScrolled2222=="+lastVisibleItem);
            }
        });*/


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

                        //避免选了一个没店铺的经纬度，没数据的时候，不刷新
                        if(mPageNum == 1){
                            shopsItemAdapter.setNewData(result.getListObj());
                        }
                    }

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取促销标签
    public void queryStorePromotionTagsMap(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj,int mPageNum) {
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

        if (mPageNum == 1) {
            shopsItemAdapter.setNewData(listObj);
        } else {
            shopsItemAdapter.addData(listObj);
        }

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

    class ShopsItemAdapter extends BaseQuickAdapter<StoreModuleDataBean.ListObj, BaseViewHolderExt> {
        public ShopsItemAdapter(@Nullable List<StoreModuleDataBean.ListObj> data) {
            super(R.layout.fragment_new_home_shop_list_item, data);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, StoreModuleDataBean.ListObj item) {

            //是否支持预定
            boolean isAcceptReservation = item.getIsOpen();
            long nowTime = item.getNowTime();
            List<BusinessTime> effectiveTime = item.getEffectiveTime();
            boolean isBusinessHours = false;
            String beginTimeStr = "";
            if(isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()){
                for(BusinessTime businessTime : effectiveTime){
                    String beginTime = businessTime.getBeginTime();
                    //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                    String endTime = businessTime.getEndTime();
                    String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                    String endHour = endTime.substring(0,endTime.indexOf(":"));
                    String endMin = endTime.substring(endTime.indexOf(":")+1,endTime.indexOf(":",endTime.indexOf(":")+1));
                    isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime,Integer.parseInt(beginHour)
                            ,Integer.parseInt(beginMin),Integer.parseInt(endHour),Integer.parseInt(endMin));
                    if(isBusinessHours){
                        break;
                    }
                }
                if(!isBusinessHours){
                    boolean isBeforeBusinessHours = false;
                    for(BusinessTime businessTime : effectiveTime){
                        String beginTime = businessTime.getBeginTime();
                        String beginHour = beginTime.substring(0,beginTime.indexOf(":"));
                        String beginMin = beginTime.substring(beginTime.indexOf(":")+1,beginTime.indexOf(":",beginTime.indexOf(":")+1));
                        isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime,Integer.parseInt(beginHour)
                                ,Integer.parseInt(beginMin));
                        if(isBeforeBusinessHours){
                            beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                            break;
                        }
                    }
                    //说明今天的时间段，都不在当前时间后面，那只有等明天了
                    if(!isBeforeBusinessHours){
                        String beginTime = effectiveTime.get(0).getBeginTime();
                        beginTimeStr = "明天"+beginTime.substring(0,beginTime.lastIndexOf(":"));
                    }
                }
                helper.setGone(R.id.accept_reservation,isAcceptReservation && !isBusinessHours && item.getProductOperateType().getOperateType() == 0)
                        .setText(R.id.tv_right,beginTimeStr+"后配送");
            }else {
                helper.setGone(R.id.accept_reservation,false);
            }

            LinearLayout ly_shop_info = helper.getView(R.id.ly_shop_info);
            if (item.getIsOpen()) {
                ly_shop_info.setAlpha(1f);
                helper.setGone(R.id.tv_shop_close, false);
            } else {
                ly_shop_info.setAlpha(0.3f);
                helper.setGone(R.id.tv_shop_close, true);
            }

            if(!StringUtil.isEmpty(item.getMonthSalesOrderNum())){
                int monthSalesOrderNum = Integer.parseInt(item.getMonthSalesOrderNum());
                helper.setText(R.id.month_sales_num, "月售 "+(/*monthSalesOrderNum < 100 ? "小于100" : */monthSalesOrderNum));
            }else {
                helper.setText(R.id.month_sales_num, "月售 小于100");
            }
            if(!StringUtil.isEmpty(item.getDistance())){
                double distance = Double.parseDouble(item.getDistance());
                helper.setText(R.id.ju_li, (distance < 1 ? distance*1000+"m" : distance+"km"));
            }
            helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getLogoUrl())
                    .setText(R.id.store_name, item.getStoreName())
                    .setText(R.id.qi_song, "起送￥" + zHuan(item.getMinDeliveryAmount()))
                    .setText(R.id.pei_song, "配送￥" + zHuan(item.getShippingAmount()))
                    .setOnClickListener(R.id.ly_item, v -> {
                        int shopType = item.getProductOperateType().getOperateType();
                        //"operateType": 0,//商家经营类型  0到家商家，1实物类商家，2跨境购商家，3服务类商家
                        switch (shopType) {
                            case 0:
                                if (item.getInStoreFlag() == 0) {
                                    mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId())));
                                } else if (item.getInStoreFlag() == 1) {
                                    mFragment.start(ArrivalShopCmsFragment.getInstance(item.getMerchantId(), item.getStoreId()));
                                }
                                break;
                            case 1:
                            case 2:
                                mFragment.start(GlobalShopFragment.newInstance(String.valueOf(item.getStoreId())));
                                break;
                            case 3:
                                mFragment.start(NewServiceShopDetailFragment.getInstance(String.valueOf(item.getStoreId())));
                                break;
                        }
                    })
                    .setOnClickListener(R.id.expand_all, v -> {
                        changePreView(helper);
                    });

            final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods_item);

            GoodsItemAdapter goodsItemAdapter = new GoodsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                // recyclerview 回收导致重复添加 ItemDecoration
                recommendGoodsRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(mContext)
                        .showFirstDivider()
                        .showLastDivider()
                        .sizeResId(R.dimen.dp_8)
                        .colorResId(R.color.color_transparent)
                        .build());
            }
            recommendGoodsRV.setAdapter(goodsItemAdapter);
            getGoods(moduleId, item.getStoreId(),goodsItemAdapter);

            //活动标签
            TextView tejia_title = helper.getView(R.id.tejia_title);
            TextView activity_title = helper.getView(R.id.activity_title);
            TextView coupon_title = helper.getView(R.id.coupon_title);
            boolean hasTejiaLabel = false;
            boolean hasActivityLabel = false;
            boolean hasCouponLabel = false;

            //促销标签（加上券了）
            RecyclerView recyclerView = helper.getView(R.id.tv_ser_activities_list);
            List<PromotionIcon> tempList = new ArrayList<>();
            //表格视图 只取一个
            if (item.getPromotionIconList() != null && !item.getPromotionIconList().isEmpty()) {
                for (PromotionIcon icon : item.getPromotionIconList()) {
                    if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                        //去掉单一促销和组合促销
                        if (icon.getPromotionType() != TYPE_ENOUGH_ONE_ONE
                                && icon.getPromotionType() != TYPE_ENOUGH_ONE_TWO
                                && icon.getPromotionType() != TYPE_ENOUGH_ONE_THREE
                                && icon.getPromotionType() != TYPE_ENOUGH_FIVE_ONE
                                && icon.getPromotionType() != TYPE_ENOUGH_FIVE_TWO) {
                            tempList.add(icon);
                        }
                    }
                    if (icon.getPromType() == 1) {
                        hasTejiaLabel = true;
                    }
                    if (icon.getPromType() == 2 || icon.getPromType() == 3) {
                        hasActivityLabel = true;
                    }
                }
            }
            tejia_title.setVisibility(hasTejiaLabel ? View.VISIBLE : View.GONE);
            activity_title.setVisibility(hasActivityLabel ? View.VISIBLE : View.GONE);
            //加上券
            List<CouponItemBean> couponItemList = item.getCouponItemList();
            //去掉useRule为空的券，不去掉显示有问题
            /*if (couponItemList != null && couponItemList.size() > 0) {
                Iterator<CouponItemBean> it = couponItemList.iterator();
                while (it.hasNext()) {
                    CouponItemBean couponItem = it.next();
                    if (StringUtil.isEmpty(couponItem.getUseRule())) {
                        it.remove();
                    }
                }
            }*/
            if (couponItemList != null && couponItemList.size() > 0) {
                coupon_title.setVisibility(View.VISIBLE);
                hasCouponLabel = true;
                Iterator<CouponItemBean> it = couponItemList.iterator();
                while (it.hasNext()) {
                    CouponItemBean couponItem = it.next();
                    if (StringUtil.isEmpty(couponItem.getUseRule())) {
                        it.remove();
                    } else {
                        PromotionIcon promotionIcon = new PromotionIcon();
                        promotionIcon.setPromotionType(10086);
                        promotionIcon.setIconText(null);
                        promotionIcon.setDescription(couponItem.getUseRule());
                        tempList.add(promotionIcon);
                    }
                }
            } else {
                coupon_title.setVisibility(View.GONE);
            }

            List<PromotionIcon> labelList = new ArrayList<>();
            if(hasTejiaLabel){
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("特价");
                labelList.add(labelList.size(),promotionIcon);
            }

            if(hasActivityLabel){
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("满减");
                labelList.add(labelList.size(),promotionIcon);
            }

            if(hasCouponLabel){
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("领券");
                labelList.add(labelList.size(),promotionIcon);
            }

            tempList.addAll(0,labelList);

            if (tempList.size() > 0) {
                recyclerView.setVisibility(View.VISIBLE);
                CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                recyclerView.setAdapter(adapter);
            } else {
                recyclerView.setVisibility(View.GONE);
            }

            if (recyclerView.getVisibility() == View.GONE) {
                helper.setGone(R.id.expand_all, false);
            } else {
                boolean isShowExpand = true;
                if (recyclerView.getVisibility() == View.VISIBLE) {
                    if (recyclerView.getAdapter() != null && recyclerView.getAdapter().getItemCount() < 5) {
                        isShowExpand = false;
                    }
                }
                defaultNoExpand(helper, isShowExpand);
            }
        }
    }

    //获取商品
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(long moduleId, long storeId,GoodsItemAdapter goodsItemAdapter) {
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
                    getPriceStockList(result,goodsItemAdapter);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(GoodModuleDataBean moduleData,GoodsItemAdapter goodsItemAdapter) {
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
                    goodsItemAdapter.setNewData(listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class GoodsItemAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
        public GoodsItemAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
            super(R.layout.fragment_new_home_shop_list_item_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
            try {
                boolean hasPrice2 = false;
                double price2 = 0;
                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    hasPrice2 = true;
                    price2 = item.getPlist().getOriginalPrice();
                    //helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getPlist().getOriginalPrice());
                }
                //服务类划线价
                if (item.getProductOperateType().getOperateType() == 3) {
                    if(!(item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                        if (item.getPlist().getMarketPrice() > 0 && item.getPlist().getMarketPrice() > item.getPlist().getAvailablePrice()) {
                            hasPrice2 = true;
                            price2 = item.getPlist().getMarketPrice();
                            //helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getPlist().getMarketPrice());
                        }
                    }
                }
                helper.setGone(R.id.tv_recommend_goods_price_2,hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, price2);
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())
                        .setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setText(R.id.tv_recommend_goods_description, item.getMpName())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if (item.getProductOperateType().getOperateType() == 0) {
                                mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId())));
                            }else {
                                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                            }
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    public class CouponViewAdapter extends BaseQuickAdapter<PromotionIcon, BaseViewHolderExt> {

        public CouponViewAdapter(@Nullable List<PromotionIcon> data) {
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

    private void changePreView(BaseViewHolderExt helper) {
        isExpandAll = !isExpandAll;
        LinearLayout ly_promotion_coupon = helper.getView(R.id.ly_promotion_coupon);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if (isExpandAll) {
            helper.setImageResource(R.id.expand_all, R.mipmap.shrink_all_icon);
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        } else {
            helper.setImageResource(R.id.expand_all, R.mipmap.expand_all_icon);
            params.height = DensityUtils.dip2px(helper.itemView.getContext(), 20);
        }
        ly_promotion_coupon.setLayoutParams(params);

    }

    private void defaultNoExpand(BaseViewHolderExt helper,boolean isShowExpand) {
        LinearLayout ly_promotion_coupon = helper.getView(R.id.ly_promotion_coupon);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if(isShowExpand){
            helper.setImageResource(R.id.expand_all, R.mipmap.expand_all_icon);
        }else {
            helper.setGone(R.id.expand_all, false);
        }
        params.height = DensityUtils.dip2px(helper.itemView.getContext(), 20);
        ly_promotion_coupon.setLayoutParams(params);
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }

}