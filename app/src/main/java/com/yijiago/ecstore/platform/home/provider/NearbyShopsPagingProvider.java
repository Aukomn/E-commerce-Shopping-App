package com.yijiago.ecstore.platform.home.provider;


import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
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
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.home.widget.ProviderScreenPop;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.platform.search.widget.ShopFenLeiPop;
import com.yijiago.ecstore.platform.search.widget.SortPop;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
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
import razerdp.basepopup.BasePopupWindow;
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

//首页挂件--附近商店(分页加载)
public class NearbyShopsPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    //cms页面类型
    private int cmsPageType;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;

    private BaseFragment mFragment;
    BaseViewHolderExt helper;
    ShopListAdapter shopListAdapter;
    private List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult;
    private ShopFenLeiPop shopFenLeiPop;
    TextView tv_fenlei;
    ImageView iv_fenlei;
    TextView tv_merge;
    ImageView iv_merge;
    TextView tv_filter;
    TextView tv_distance;
    //促销和券是否展开(默认不展开)
    boolean isExpandAll = false;

    private SortPop sortPop;
    private ProviderScreenPop screenPop;
    //筛选条件
    private Map<String, String> filterMap = new HashMap<>();

    //背景色
    String pageBgColor;

    private long classifyId;

    CmsHomeAdapter cmsHomeAdapter;

    /**
     * 排序条件，
     * interation默认，
     * volume4sale_desc销量从高到低，
     * positive_rate_desc评分从高到低，
     * distance距离，
     * min_price_asc起送价从低到高，
     * per_consume_desc人均消费从高到低，
     * per_consume_asc人均消费从低到高，
     * distribution_price_asc 配送费从低到高
     */
    private String shopSortType = "interation";

    public NearbyShopsPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public NearbyShopsPagingProvider(BaseFragment mFragment,CmsHomeAdapter cmsHomeAdapter) {
        this.mFragment = mFragment;
        this.cmsHomeAdapter = cmsHomeAdapter;
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            searchShopsList();
        }
        Log.v("asdasdasdas","load==========NearbyShopsPagingProvider");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.NEAR_SHOPS;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_near_shop;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        cmsPageType = item.getCmsPageType();
        isLastWidgets = item.getIsLastWidgets();
        //附近推荐应该只会配一个，不用mPageNum=1刷新(切换地址需要刷新，打开)
        mPageNum = 1;
        this.helper = helper;
        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_goods_list);
        if(shopListAdapter == null) {
            shopListAdapter = new ShopListAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setAdapter(shopListAdapter);
        }

        tv_fenlei = helper.getView(R.id.tv_fenlei);
        iv_fenlei = helper.getView(R.id.iv_fenlei);
        tv_merge = helper.getView(R.id.tv_merge);
        iv_merge = helper.getView(R.id.iv_merge);
        tv_filter = helper.getView(R.id.tv_filter);
        tv_distance = helper.getView(R.id.tv_distance);
        helper.setOnClickListener(R.id.lv_fenlei, view -> {
            showFenLeiPop(tv_fenlei);
        })
                .setOnClickListener(R.id.ll_merge, view -> {
                    showPop(tv_merge);
                })
                .setOnClickListener(R.id.ly_distance, view -> {
                    clickDistance();
                })
                .setOnClickListener(R.id.ll_filter, view -> {
                    showScreenPop(tv_filter);
                });

        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_goods_list, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        searchShopsList();
        initPop();

    }

    private void searchShopsList() {
        Map<String, Object> map = new HashMap<>();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            map.put("latitude", latitude);
            longitude = latLng.longitude;
            map.put("longitude", longitude);
        }
        map.put("sortType", shopSortType);
        map.put("queryCustomFields[typeOfOperation]", cmsPageType);
        map.put("queryCustomFields[operateType]", "0");
        map.put("channelCode", "-1");
        map.put("platformId", "3");
        map.put("pageNum", mPageNum);
        map.put("pageSize", PAGE_SIZE);
        map.put("modeType", "1");
        map.put("showProduct", "1");
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,ignoreDelivery:0");
        if (classifyId > 0) {
            if (map.containsKey("navCategoryIds")) {
                String navCategoryIds = (String) map.get("navCategoryIds");
                if (TextUtils.isEmpty(navCategoryIds)) {
                    navCategoryIds = String.valueOf(classifyId);
                } else {
                    navCategoryIds = navCategoryIds + "," + classifyId;
                }
                map.put("navCategoryIds", navCategoryIds);
            } else {
                map.put("navCategoryIds", classifyId);
            }
        }

        //筛选相关参数
        for (String key : filterMap.keySet()) {
            String value = filterMap.get(key);
            if (!TextUtils.isEmpty(value)) {
                map.put(key, value);
            }
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    navCategoryTreeResult = searchResult.getNavCategoryTreeResult();
                    List<ShopBean> itemList = searchResult.getDataList();

                    if (itemList != null && itemList.size() > 0) {
                        //获取促销标签信息
                        queryStorePromotionTagsMap(itemList);
                    } else {
                        canLoadMore = false;
                        helper.setGone(R.id.load_tips,false);
                        if(isLastWidgets) {
                            helper.setGone(R.id.load_end_view, true);
                        }
                        if(mPageNum == 1){
                            shopListAdapter.setNewData(null);
                            if(cmsHomeAdapter != null){
                                cmsHomeAdapter.setAdapterEmpty();
                            }
                        }
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                });
    }

    //获取促销标签
    public void queryStorePromotionTagsMap(List<ShopBean> itemList) {
        ArrayList<String> storeList = new ArrayList<>();
        for (ShopBean obj : itemList) {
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
                        for (ShopBean obj : itemList) {
                            if ((obj.getStoreId() + "").equals(key)) {
                                obj.setPromotionIconList(tagList);
                            }
                        }
                    }
                    //还要查一下券
                    couponThemeListMap(itemList);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取券标签
    public void couponThemeListMap(List<ShopBean> itemList) {
        ArrayList<String> storeList = new ArrayList<>();
        for (ShopBean obj : itemList) {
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
                        for (ShopBean obj : itemList) {
                            if ((obj.getStoreId() + "").equals(key)) {
                                obj.setCouponItemList(couponItemList);
                            }
                        }
                    }
                    //还特么要查一下店铺状态
                    checkStoreTime(itemList);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void checkStoreTime(List<ShopBean> itemList) {
        ArrayList<String> storeList = new ArrayList<>();
        for (ShopBean obj : itemList) {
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
                    for(ShopBean shopBean : itemList){
                        for(ShopStateBean shopState : shopsIsOpen){
                            if(shopBean.getStoreId() == shopState.getStoreId()){
                                shopBean.setIsOpe(shopState.getStoreState());
                            }
                        }
                    }
                    setMultiItem(itemList);

                }, throwable -> {
                    mFragment.hideLoading();
                    //兼容一下，查询报错的情况
                    for (int i = 0; i < itemList.size(); i++) {
                        itemList.get(i).setIsOpe(true);
                    }
                    setMultiItem(itemList);

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(List<ShopBean> itemList) {
        //shopListAdapter.setNewData(itemList);
        if (mPageNum == 1) {
            shopListAdapter.setNewData(itemList);
        } else {
            shopListAdapter.addData(itemList);
        }

        if(itemList.size() == PAGE_SIZE && isLastWidgets){
            canLoadMore = true;
            mPageNum++;
            helper.setGone(R.id.load_tips,true);
        }else {
            canLoadMore = false;
            helper.setGone(R.id.load_tips,false);
            if(isLastWidgets) {
                helper.setGone(R.id.load_end_view, true);
            }
        }
    }

    public class ShopListAdapter extends BaseQuickAdapter<ShopBean, BaseViewHolderExt> {

        public ShopListAdapter(@Nullable List<ShopBean> data) {
            super(R.layout.provider_widgets_near_shop_item, data);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ShopBean item) {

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
                helper.setGone(R.id.accept_reservation,isAcceptReservation && !isBusinessHours)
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
            try {
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getLogo())
                        .setText(R.id.store_name, item.getMerchantShopName())
                        .setText(R.id.ju_li, item.getAwayFrom())
                        .setText(R.id.qi_song, "起送￥" + zHuan(item.getMinPrice()))
                        .setText(R.id.pei_song, "配送￥" + zHuan(item.getDistributionPrice()))
                        .setText(R.id.month_sales_num, "月售 " + (/*item.getMonthSalesOrderNum() < 100 ? "小于100" : */item.getMonthSalesOrderNum()))
                        .setText(R.id.ju_li, item.getAwayFrom())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if(item.getInStoreFlag() == 0){
                                mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId())));
                            }else if(item.getInStoreFlag() == 1){
                                mFragment.start(ArrivalShopCmsFragment.getInstance(item.getParentId(),item.getStoreId()));
                            }
                        })
                        .setOnClickListener(R.id.expand_all, v -> {
                            changePreView(helper);
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }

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

            /*//促销标签
            RecyclerView recyclerView = helper.getView(R.id.tv_ser_activities_list);
            TextView activity_title = helper.getView(R.id.activity_title);
            if (item.getPromotionIconList() != null && !item.getPromotionIconList().isEmpty()) {
                List<PromotionIcon> tempList = new ArrayList<>();
                //表格视图 只取一个
                for (PromotionIcon icon : item.getPromotionIconList()) {
                    if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                        tempList.add(icon);
                    }
                }
                if (tempList.size() > 0) {
                    recyclerView.setVisibility(View.VISIBLE);
                    activity_title.setVisibility(View.VISIBLE);
                    CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                    recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                    recyclerView.setAdapter(adapter);
                } else {
                    recyclerView.setVisibility(View.GONE);
                    activity_title.setVisibility(View.GONE);
                }
            } else {
                recyclerView.setVisibility(View.GONE);
                activity_title.setVisibility(View.GONE);
            }

            //券标签
            RecyclerView recyclerCouponView = helper.getView(R.id.tv_ser_coupons_list);
            TextView coupon_title = helper.getView(R.id.coupon_title);
            List<CouponItemBean> couponItemList = item.getCouponItemList();

            //去掉useRule为空的券，不去掉显示有问题
            if (couponItemList != null && couponItemList.size() > 0) {
                Iterator<CouponItemBean> it = couponItemList.iterator();
                while (it.hasNext()) {
                    CouponItemBean couponItem = it.next();
                    if (StringUtil.isEmpty(couponItem.getUseRule())) {
                        it.remove();
                    }
                }
            }

            final BaseQuickAdapter couponAdapter = new BaseQuickAdapter<CouponItemBean, BaseViewHolderExt>(
                    R.layout.provider_widgets_shop_list_coupon_item, couponItemList) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {
                    if (!StringUtil.isEmpty(item.getUseRule())) {
                        helper.setText(R.id.tv_coupon, item.getUseRule());
                    }
                }
            };
            if (couponItemList != null && couponItemList.size() > 0) {
                recyclerCouponView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                recyclerCouponView.setAdapter(couponAdapter);
            } else {
                coupon_title.setVisibility(View.GONE);
                recyclerCouponView.setVisibility(View.GONE);
            }

            if (activity_title.getVisibility() == View.GONE && coupon_title.getVisibility() == View.GONE) {
                helper.setGone(R.id.expand_all, false);
            }else {
                helper.setGone(R.id.expand_all, true);
                defaultNoExpand(helper);
            }*/


        }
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

    //分类弹窗
    public void showFenLeiPop(TextView tv_fenlei) {
        if (shopFenLeiPop == null) {
            shopFenLeiPop = new ShopFenLeiPop(mContext);
            shopFenLeiPop.setAlignBackground(true);
            shopFenLeiPop.setListener(new ShopFenLeiPop.OnSelectListener() {
                @Override
                public void onSelect(GoodsSearchBean.Children bean) {
                    classifyId = bean.getId();
                    mPageNum = 1;
                    searchShopsList();
                }
            });
            shopFenLeiPop.setData(navCategoryTreeResult);
        }
        shopFenLeiPop.showPopupWindow(tv_fenlei);
        ObjectAnimator.ofFloat(iv_fenlei, "rotation", 0f, 180f)
                .setDuration(400)
                .start();
        shopFenLeiPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                ObjectAnimator.ofFloat(iv_fenlei, "rotation", 180f, 0f)
                        .setDuration(400)
                        .start();
            }
        });
    }

    /**
     * 综合排序弹窗
     */
    public void showPop(TextView tv_merge) {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(tv_merge);
        ObjectAnimator.ofFloat(iv_merge, "rotation", 0f, 180f)
                .setDuration(400)
                .start();
    }

    private void initPop() {
        sortPop = new SortPop(mContext);

        List<GoodsSearchBean.SortByList> sort = new ArrayList<>();
        sort.add(new GoodsSearchBean.SortByList("interation", "综合排序"));
        sort.add(new GoodsSearchBean.SortByList("volume4sale_desc", "销量优先"));
        sort.add(new GoodsSearchBean.SortByList("positive_rate_desc", "评价优先"));
        sort.add(new GoodsSearchBean.SortByList("min_price_asc", "起送价最低"));
        sort.add(new GoodsSearchBean.SortByList("distribution_price_asc", "配送费最低"));
        sortPop.setData(sort);

        sortPop.setAlignBackground(true);
        //直接用shopSortType，因为上面传给sortPop的sortTypeCode是interation类型（与搜索页不同，搜索页这个传的是数字，是网络获取的）
        sortPop.setCurType(shopSortType);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    String sortTypeCode = ((GoodsSearchBean.SortByList) item).getSortTypeCode();
                    String sortTypeDesc = ((GoodsSearchBean.SortByList) item).getSortTypeDesc();
                    if (!TextUtils.isEmpty(sortTypeCode) && !shopSortType.equals(sortTypeCode)) {
                        shopSortType = sortTypeCode;
                        if(cmsHomeAdapter != null){
                            cmsHomeAdapter.setSortTypeDesc(sortTypeDesc);
                        }
                        tv_merge.setText(sortTypeDesc);
                        mPageNum = 1;
                        searchShopsList();
                        sortPop.setCurType(shopSortType);
                        changeSortUI(true);
                    }
                }
                sortPop.dismiss();
            }
        });
        sortPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                ObjectAnimator.ofFloat(iv_merge, "rotation", 180f, 0f)
                        .setDuration(400)
                        .start();
            }
        });
    }

    /**
     * 点击距离
     */
    public void clickDistance() {
        shopSortType = "distance";
        sortPop.setCurType(shopSortType);
        changeSortUI(false);
        mPageNum = 1;
        searchShopsList();
    }

    //筛选弹窗
    public void showScreenPop(TextView tv_filter) {
        if (screenPop == null) {
            screenPop = new ProviderScreenPop(mContext);
            screenPop.setOnConfirmListener(new ProviderScreenPop.OnConfirmListener() {
                @Override
                public void confirm(boolean isDaoJia, boolean isZiTi, boolean isXiaoLiang, boolean is4Star, String min, String max) {
                    //每次提交，先清空，再赋值
                    filterMap.clear();
                    if (is4Star) {
                        filterMap.put("merchantFlagRange", "4");
                    }
                    //价格有问题，暂不传参
                    //filterMap.put("consumptionPerPersonRange", min + "," + max);
                    if (isZiTi) {
                        filterMap.put("distributionCodes", "24");
                    }
                    if (isDaoJia) {
                        filterMap.put("distributionCodes", "22");
                    }
                    shopSortType = isXiaoLiang ? "volume4sale_desc" : shopSortType;
                    sortPop.setCurType(shopSortType);
                    mPageNum = 1;
                    searchShopsList();
                }
            });
        }
        screenPop.setAlignBackground(true);
        screenPop.showPopupWindow(tv_filter);
    }

    private void changeSortUI(boolean isAll) {
        if (isAll) {
            tv_merge.setTextColor(Color.parseColor("#333333"));
            tv_merge.getPaint().setFakeBoldText(true);
            tv_distance.setText("距离");
            tv_distance.setTextColor(Color.parseColor("#666666"));
            tv_distance.getPaint().setFakeBoldText(false);
        } else {
            tv_merge.setTextColor(Color.parseColor("#666666"));
            tv_merge.getPaint().setFakeBoldText(false);
            tv_distance.setText("距离");
            tv_distance.setTextColor(Color.parseColor("#333333"));
            tv_distance.getPaint().setFakeBoldText(true);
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
            params.height = DensityUtils.dip2px(helper.itemView.getContext(),20);
        }
        ly_promotion_coupon.setLayoutParams(params);

    }

    private void defaultNoExpand(BaseViewHolderExt helper, boolean isShowExpand) {
        LinearLayout ly_promotion_coupon = helper.getView(R.id.ly_promotion_coupon);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if (isShowExpand) {
            helper.setImageResource(R.id.expand_all, R.mipmap.expand_all_icon);
            helper.setGone(R.id.expand_all, true);
        } else {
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
