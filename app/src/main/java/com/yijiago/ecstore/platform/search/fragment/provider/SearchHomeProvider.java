package com.yijiago.ecstore.platform.search.fragment.provider;


import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.ShopAddressSelectFragment;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.home.provider.NearbyShopsProvider;
import com.yijiago.ecstore.platform.home.provider.ShopListProvider;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.SearchAllDataBean;
import com.yijiago.ecstore.platform.search.bean.SearchMultiItem;
import com.yijiago.ecstore.platform.search.bean.SearchResultTypeBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.bean.ShopSearchBean;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultCateAdapter;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultListAdapter;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllHomeResultFragment;
import com.yijiago.ecstore.platform.search.fragment.widget.SearchShopDrawerPopupView;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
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

//搜索-到家
public class SearchHomeProvider extends BaseItemProvider<SearchMultiItem, BaseViewHolderExt> implements LocationManager.LocationHandler {
    private BaseFragment mFragment;
    ShopListAdapter shopListAdapter;
    //促销和券是否展开(默认不展开)
    boolean isExpandAll = false;
    private String mKeyWord;
    SearchResultCateAdapter searchResultCateAdapter;
    private SearchShopDrawerPopupView shopDrawerPopupView;
    String searchWord;
    boolean isRefresh;
    TextView tv_location;
    LinearLayout search_empty;
    LinearLayout ly_more;
    RelativeLayout rl_cate;
    TextView not_keyword_content;

    public SearchHomeProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return SearchResultListAdapter.ITEM_HOME;
    }

    @Override
    public int layout() {
        return R.layout.provider_search_home_shop;
    }

    @Override
    public void convert(BaseViewHolderExt helper, SearchMultiItem item, int position) {
        SearchAllDataBean searchAllDataBean = item.getModule();
        mKeyWord = item.getKeyword();
        if (!mKeyWord.equals(searchWord)) {
            isRefresh = true;
        }
        searchWord = mKeyWord;
        ShopSearchBean shopSearchBean = searchAllDataBean.getShopSearchBean();
        List<ShopBean> itemList = shopSearchBean.getDataList();
        RecyclerView recommendGoodsRV = helper.getView(R.id.rv_goods_list);
        tv_location = helper.getView(R.id.tv_location);
        search_empty = helper.getView(R.id.search_empty);
        ly_more = helper.getView(R.id.ly_more);
        rl_cate = helper.getView(R.id.rl_cate);
        not_keyword_content = helper.getView(R.id.not_keyword_content);

        if (shopListAdapter == null || isRefresh) {
            isRefresh = false;
            shopListAdapter = new ShopListAdapter(null);
            recommendGoodsRV.setAdapter(shopListAdapter);
            if (itemList != null && itemList.size() > 0) {
                //获取促销标签信息
                queryStorePromotionTagsMap(itemList);
            }
            LocationManager.getInstance().addLocationHandler(this);
        }

        if (searchResultCateAdapter == null) {
            searchResultCateAdapter = new SearchResultCateAdapter(null);
            RecyclerView classificationRV = helper.getView(R.id.rv_classification);
            classificationRV.setAdapter(searchResultCateAdapter);
            searchResultCateAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    if (searchResultCateAdapter.getKeyWorkPos() == i) {
                        return;
                    }
                    searchResultCateAdapter.setKeyWorkPos(i);
                    searchResultCateAdapter.notifyDataSetChanged();
                    mFragment.start(SearchAllHomeResultFragment.newInstance(mKeyWord, ((SearchResultTypeBean) baseQuickAdapter.getItem(i)).getSortType()));
                    //getShopList(((SearchResultTypeBean)baseQuickAdapter.getItem(i)).getSortType());
                }
            });
        }

        if (itemList != null && itemList.size() > 0) {
            helper.setGone(R.id.search_empty, false)
                    .setGone(R.id.ly_more, true)
                    .setGone(R.id.rl_cate, true);
           /* //获取促销标签信息
            queryStorePromotionTagsMap(itemList);*/
            List<SearchResultTypeBean> typeList = new ArrayList<>();
            typeList.add(new SearchResultTypeBean("综合排序", "10"));
            typeList.add(new SearchResultTypeBean("距离优先", "20"));
            typeList.add(new SearchResultTypeBean("销量最高", "15"));
            typeList.add(new SearchResultTypeBean("最低起送", "31"));
            typeList.add(new SearchResultTypeBean("最低配送", "32"));
            searchResultCateAdapter.setNewData(typeList);
            shopDrawerPopupView = new SearchShopDrawerPopupView(mFragment.getContext());
            shopDrawerPopupView.setOnConfirmListener(new SearchShopDrawerPopupView.OnConfirmListener() {
                @Override
                public void confirm(boolean isDaoJia, boolean isZiTi, String filterList) {
                    mFragment.start(SearchAllHomeResultFragment.newInstance(mKeyWord, "10", filterList));
                }
            });
        } else {
            shopListAdapter.setNewData(null);
            helper.setGone(R.id.search_empty, true)
                    .setGone(R.id.ly_more, false)
                    .setGone(R.id.rl_cate, false);
            if (!StringUtil.isEmpty(mKeyWord)) {
                SpannableStringBuilder builder = new SpannableStringBuilder("与“" + mKeyWord + "”相关的同城配送内容");
                builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mFragment.getContext(), R.color.color_ff101b)), 2, mKeyWord.length() + 2,
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                not_keyword_content.setText(builder);
            }
        }

        if (!StringUtil.isEmpty(mKeyWord)) {
            helper.setText(R.id.tv_keyword, mKeyWord)
                    .setText(R.id.tv_keyword2, mKeyWord);
        }

        helper.setText(R.id.tv_location, "送至: " + ShareInfo.getInstance().getAddress())
                .setOnClickListener(R.id.ly_location, v -> {
                    mFragment.start(new ShopAddressSelectFragment());
                })
                .setOnClickListener(R.id.ly_more, v -> {
                    mFragment.start(SearchAllHomeResultFragment.newInstance(mKeyWord, "10"));
                })
                .setOnClickListener(R.id.ly_title, v -> {
                    mFragment.start(SearchAllHomeResultFragment.newInstance(mKeyWord, "10"));
                })
                .setOnClickListener(R.id.sort_screen, v -> {
                    //筛选
                    new XPopup.Builder(mFragment.getContext())
                            .popupPosition(PopupPosition.Right)//右边
                            .hasStatusBarShadow(false) //启用状态栏阴影
                            .asCustom(shopDrawerPopupView)
                            .show();
                });

    }

    public void noItemList() {
        shopListAdapter.setNewData(null);
        search_empty.setVisibility(View.VISIBLE);
        ly_more.setVisibility(View.GONE);
        rl_cate.setVisibility(View.GONE);
        if (!StringUtil.isEmpty(mKeyWord)) {
            SpannableStringBuilder builder = new SpannableStringBuilder("与“" + mKeyWord + "”相关的同城配送内容");
            builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mFragment.getContext(), R.color.color_ff101b)), 2, mKeyWord.length() + 2,
                    Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            not_keyword_content.setText(builder);
        }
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
                    for (ShopBean shopBean : itemList) {
                        for (ShopStateBean shopState : shopsIsOpen) {
                            if (shopBean.getStoreId() == shopState.getStoreId()) {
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
        shopListAdapter.setNewData(itemList);
    }

    @Override
    public void onLocationManagerAddressChange() {
        tv_location.setText("送至: " + ShareInfo.getInstance().getAddress());
        getShopList();
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {

    }

    public class ShopListAdapter extends BaseQuickAdapter<ShopBean, BaseViewHolderExt> {

        public ShopListAdapter(@Nullable List<ShopBean> data) {
            super(R.layout.provider_search_home_shop_list_item, data);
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
            if (isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()) {
                for (BusinessTime businessTime : effectiveTime) {
                    String beginTime = businessTime.getBeginTime();
                    //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                    String endTime = businessTime.getEndTime();
                    String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                    String endHour = endTime.substring(0, endTime.indexOf(":"));
                    String endMin = endTime.substring(endTime.indexOf(":") + 1, endTime.indexOf(":", endTime.indexOf(":") + 1));
                    isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime, Integer.parseInt(beginHour)
                            , Integer.parseInt(beginMin), Integer.parseInt(endHour), Integer.parseInt(endMin));
                    if (isBusinessHours) {
                        break;
                    }
                }
                if (!isBusinessHours) {
                    boolean isBeforeBusinessHours = false;
                    for (BusinessTime businessTime : effectiveTime) {
                        String beginTime = businessTime.getBeginTime();
                        String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                        String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                        isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime, Integer.parseInt(beginHour)
                                , Integer.parseInt(beginMin));
                        if (isBeforeBusinessHours) {
                            beginTimeStr = beginTime.substring(0, beginTime.lastIndexOf(":"));
                            break;
                        }
                    }
                    //说明今天的时间段，都不在当前时间后面，那只有等明天了
                    if (!isBeforeBusinessHours) {
                        String beginTime = effectiveTime.get(0).getBeginTime();
                        beginTimeStr = "明天" + beginTime.substring(0, beginTime.lastIndexOf(":"));
                    }
                }
                helper.setGone(R.id.accept_reservation, isAcceptReservation && !isBusinessHours)
                        .setText(R.id.tv_right, beginTimeStr + "后配送");
            } else {
                helper.setGone(R.id.accept_reservation, false);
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
                        .setText(R.id.qi_song, "起送￥" + zHuan(item.getMinPrice()))
                        .setText(R.id.pei_song, "配送￥" + zHuan(item.getDistributionPrice()))
                        .setText(R.id.month_sales_num, "月售" + (/*item.getMonthSalesOrderNum() < 100? " 小于100":*/item.getMonthSalesOrderNum()))
                        .setText(R.id.ju_li, item.getAwayFrom())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if (item.getInStoreFlag() == 0) {
                                mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()), mKeyWord, true));
                            } else if (item.getInStoreFlag() == 1) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()), mKeyWord, item.getProductList().get(0).getMerchantId(), true));
                            }
                        })
                        .setOnClickListener(R.id.expand_all, v -> {
                            changePreView(helper);
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }

            final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods_item);

            GoodsItemAdapter goodsItemAdapter = new GoodsItemAdapter(item.getProductList());
            goodsItemAdapter.setTempItem(item);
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
            getPriceStockList(item, goodsItemAdapter, recommendGoodsRV);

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
            if (hasTejiaLabel) {
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("特价");
                labelList.add(labelList.size(), promotionIcon);
            }

            if (hasActivityLabel) {
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("满减");
                labelList.add(labelList.size(), promotionIcon);
            }

            if (hasCouponLabel) {
                PromotionIcon promotionIcon = new PromotionIcon();
                promotionIcon.setPromotionType(10087);
                promotionIcon.setIconText(null);
                promotionIcon.setDescription("领券");
                labelList.add(labelList.size(), promotionIcon);
            }

            tempList.addAll(0, labelList);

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

    private void defaultNoExpand(BaseViewHolderExt helper, boolean isShowExpand) {
        LinearLayout ly_promotion_coupon = helper.getView(R.id.ly_promotion_coupon);
        ViewGroup.LayoutParams params = ly_promotion_coupon.getLayoutParams();
        if (isShowExpand) {
            helper.setImageResource(R.id.expand_all, R.mipmap.expand_all_icon);
        } else {
            helper.setGone(R.id.expand_all, false);
        }
        params.height = DensityUtils.dip2px(helper.itemView.getContext(), 20);
        ly_promotion_coupon.setLayoutParams(params);
    }

    class GoodsItemAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {
        ShopBean tempItem;//临时店铺数据，用来点图片跳转

        public GoodsItemAdapter(@Nullable List<GoodsSearchBean.ProductList> data) {
            super(R.layout.provider_search_home_shop_list_item_item, data);
        }

        public void setTempItem(ShopBean tempItem) {
            this.tempItem = tempItem;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.ProductList item) {

            try {

                if (item.getPlist().getStockNum() > 0) {
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                } else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }
                boolean hasPrice2 = false;
                double price2 = 0;
                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    hasPrice2 = true;
                    price2 = item.getPlist().getOriginalPrice();
                    //helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getPlist().getOriginalPrice());
                }
                //服务类划线价
                if (item.getPlist().getTypeOfOperation().getOperateType() == 3) {
                    if (!(item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                        if (item.getPlist().getMarketPrice() > 0 && item.getPlist().getMarketPrice() > item.getPlist().getAvailablePrice()) {
                            hasPrice2 = true;
                            price2 = item.getPlist().getMarketPrice();
                            //helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getPlist().getMarketPrice());
                        }
                    }
                }
                helper.setGone(R.id.tv_recommend_goods_price_2, hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, price2);
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())
                        .setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setText(R.id.tv_recommend_goods_description, item.getMpName())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if (tempItem.getInStoreFlag() == 0) {
                                mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(tempItem.getStoreId()), mKeyWord, true));
                            } else if (tempItem.getInStoreFlag() == 1) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(tempItem.getStoreId()), mKeyWord, tempItem.getProductList().get(0).getMerchantId(), true));
                            }
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(ShopBean moduleData, GoodsItemAdapter goodsItemAdapter, RecyclerView recommendGoodsRV) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        List<GoodsSearchBean.ProductList> listObj = moduleData.getProductList();
        for (GoodsSearchBean.ProductList obj : listObj) {
            goodsIdList.add(obj.getMpId() + "");
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList obj : listObj) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getMpId() == plist.getMpId()) {
                                obj.setPlist(plist);
                            }
                        }
                    }
                    goodsItemAdapter.setNewData(listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //用来切换地址时刷新
    private void getShopList() {
        if (mFragment != null && mFragment.getContext() != null) {
            DialogUtil.showYJGLoadingDialog(mFragment.getContext());
        }
        Map<String, Object> map = new HashMap<>();
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        map.put("companyId", "2100001");
        map.put("sortType", 10);
        map.put("modeType", "1");
        map.put("pageNum", 1);
        map.put("pageSize", 10);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        map.put("channelCode", "-1");
        map.put("showProduct", "1");
        map.put("keyword", mKeyWord);
        map.put("guid", userId);
        map.put("queryCustomFields[operateType]", "0");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (searchResult.getDataList() != null && searchResult.getDataList().size() > 0) {
                        //获取促销标签信息
                        queryStorePromotionTagsMap(searchResult.getDataList());
                    } else {
                        noItemList();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }
}
