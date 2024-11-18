package com.yijiago.ecstore.platform.search.fragment.all;

import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.gyf.immersionbar.ImmersionBar;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.SearchResultTypeBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultCateAdapter;
import com.yijiago.ecstore.platform.search.fragment.provider.SearchHomeProvider;
import com.yijiago.ecstore.platform.search.fragment.widget.SearchShopDrawerPopupView;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.platform.search.widget.ShopDrawerPopupView;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_SUPERMARKETS;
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

/**
 * @author : lichao
 * @version : 1.0
 * @date : 2021/11/26 0:52
 * @description : 平台搜索结果页-到家
 */
public class SearchAllHomeResultFragment extends BaseFragment {

    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_SORT_TYPE = "sortType";
    private static final String EXTRA_PROMOTION_TYPES = "promotionTypes";
    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";

    // 搜索字段
    private String mKeyWord = "";
    // 搜索排序
    private String sortType = "10";
    // 搜索类型
    private String navCategoryIds = "";

    @BindView(R.id.rv_classification)
    RecyclerView rv_classification;

    @BindView(R.id.rv_goods_list)
    RecyclerView rv_goods_list;

    @BindView(R.id.rl_cate)
    RelativeLayout rl_cate;

    @BindView(R.id.et_keyword)
    TextView mKeywordTV;

    ShopListAdapter shopListAdapter;
    //促销和券是否展开(默认不展开)
    boolean isExpandAll = false;
    SearchResultCateAdapter searchResultCateAdapter;

    int mCurPageNum = 1;

    private SearchShopDrawerPopupView shopDrawerPopupView;

    String promotionTypes;

    public static SupportFragment newInstance(String keyword,String sortType) {
        SearchAllHomeResultFragment fragment = new SearchAllHomeResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String navCategoryIds, String keyword, boolean navCate) {
        SearchAllHomeResultFragment fragment = new SearchAllHomeResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String keyword,String sortType,String promotionTypes) {
        SearchAllHomeResultFragment fragment = new SearchAllHomeResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_SORT_TYPE, sortType);
        bundle.putString(EXTRA_PROMOTION_TYPES, promotionTypes);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.search_all_home_shop;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle bundle) {
        super.onCreate(bundle);
        mKeyWord = getArguments().getString(EXTRA_KEY_WORD,"");
        sortType = getArguments().getString(EXTRA_SORT_TYPE,"10");
        promotionTypes = getArguments().getString(EXTRA_PROMOTION_TYPES);
        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
    }

    /**
     * 类似于 Activity的 onNewIntent()
     */
    @Override
    public void onNewBundle(Bundle args) {
        super.onNewBundle(args);
        mKeyWord = args.getString(EXTRA_KEY_WORD);
        mCurPageNum = 1;
        getShopList(sortType);
        if (!TextUtils.isEmpty(mKeyWord)) {
            mKeywordTV.setText(mKeyWord);
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.sort_screen,R.id.iv_goback,R.id.tv_search,R.id.ly_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.sort_screen:
                //筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(shopDrawerPopupView)
                        .show();
                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_search:
                mKeyWord = mKeywordTV.getText().toString().trim();
                mCurPageNum = 1;
                getShopList(sortType);
                break;
            case R.id.ly_search:
                start(PlatformSearchFragment.newInstance("supermarketHome",TYPE_SUPERMARKETS,mKeyWord));
                break;
            default:
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!TextUtils.isEmpty(mKeyWord)) {
            mKeywordTV.setText(mKeyWord);
        }
        shopListAdapter = new ShopListAdapter(null);
        rv_goods_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        shopListAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COLLECTION_GOODS));
        shopListAdapter.setLoadMoreView(new YJGLoadMoreView());
        shopListAdapter.setEnableLoadMore(false);
        shopListAdapter.setOnLoadMoreListener(() -> {
            getShopList(sortType);
        });
        rv_goods_list.setAdapter(shopListAdapter);

        searchResultCateAdapter = new SearchResultCateAdapter(null);
        rv_classification.setAdapter(searchResultCateAdapter);
        searchResultCateAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (searchResultCateAdapter.getKeyWorkPos() == i) {
                    return;
                }
                searchResultCateAdapter.setKeyWorkPos(i);
                searchResultCateAdapter.notifyDataSetChanged();
                sortType = ((SearchResultTypeBean)baseQuickAdapter.getItem(i)).getSortType();
                mCurPageNum = 1;
                getShopList(sortType);
            }
        });

        shopDrawerPopupView = new SearchShopDrawerPopupView(getContext());
        shopDrawerPopupView.setOnConfirmListener(new SearchShopDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(boolean isDaoJia, boolean isZiTi, String filterList) {
                promotionTypes = filterList;
                mCurPageNum = 1;
                getShopList(sortType);
            }
        });

        /*mKeywordTV.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String string = mKeywordTV.getText().toString();
                    if (!TextUtils.isEmpty(string)){
                        mKeyWord = mKeywordTV.getText().toString().trim();
                        mCurPageNum = 1;
                        getShopList(sortType);
                    }
                    return true;
                }
                return false;
            }
        });*/

        getShopList(sortType);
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
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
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
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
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
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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
                    //兼容一下，查询报错的情况
                    for (int i = 0; i < itemList.size(); i++) {
                        itemList.get(i).setIsOpe(true);
                    }
                    setMultiItem(itemList);

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(List<ShopBean> itemList) {
        if(mCurPageNum == 1){
            shopListAdapter.setNewData(itemList);
        }else {
            shopListAdapter.loadMoreComplete();
            shopListAdapter.addData(itemList);
        }
        checkNoMoreData(itemList);
        mCurPageNum++;
    }

    public class ShopListAdapter extends BaseQuickAdapter<ShopBean, BaseViewHolderExt> {

        public ShopListAdapter(@Nullable List<ShopBean> data) {
            super(R.layout.search_all_home_shop_list_item, data);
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
                        .setText(R.id.qi_song, "起送￥" + zHuan(item.getMinPrice()))
                        .setText(R.id.pei_song, "配送￥" + zHuan(item.getDistributionPrice()))
                        .setText(R.id.month_sales_num, "月售" + (/*item.getMonthSalesOrderNum() < 100? " 小于100":*/item.getMonthSalesOrderNum()))
                        .setText(R.id.ju_li, item.getAwayFrom())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if(item.getInStoreFlag() == 0){
                                start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()),mKeyWord,true));
                            }else if(item.getInStoreFlag() == 1){
                                start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()),mKeyWord,item.getProductList().get(0).getMerchantId(),true));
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
                    if (recyclerView.getAdapter() != null && recyclerView.getAdapter().getItemCount() < 3) {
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
            super(R.layout.fragment_new_home_shop_list_item_item, data);
        }
        public void setTempItem(ShopBean tempItem){
            this.tempItem = tempItem;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.ProductList item) {
            try {
                if(item.getPlist().getStockNum() > 0){
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                }else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }

                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getPlist().getOriginalPrice());
                }
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())
                        .setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setText(R.id.tv_recommend_goods_description, item.getMpName())
                        .setOnClickListener(R.id.ly_item, v -> {
                            if(tempItem.getInStoreFlag() == 0){
                                start(HomeShopDetailsFragment.getInstance(String.valueOf(tempItem.getStoreId()),mKeyWord,true));
                            }else if(tempItem.getInStoreFlag() == 1){
                                start(NewHomeShopAllCateFragment.getInstance(String.valueOf(tempItem.getStoreId()),mKeyWord,tempItem.getProductList().get(0).getMerchantId(),true));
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
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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

    //用来排序时候用
    private void getShopList(String sortType) {
        DialogUtil.showYJGLoadingDialog(this.getContext());
        Map<String, Object> map = new HashMap<>();
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("modeType", "1");
        map.put("pageNum", mCurPageNum);
        map.put("pageSize", 10);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        map.put("channelCode", "-1");
        map.put("showProduct", "1");
        map.put("keyword", mKeyWord);
        if (!TextUtils.isEmpty(navCategoryIds)) {
            map.put("navCategoryIds", navCategoryIds);
        }
        map.put("guid", userId);
        map.put("queryCustomFields[operateType]", "0");
        if(!StringUtil.isEmpty(promotionTypes)){
            map.put("promotionTypes", promotionTypes);
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    List<ShopBean> itemList = searchResult.getDataList();
                    checkNoMoreData(itemList);
                    if (itemList != null && itemList.size() > 0) {
                        queryStorePromotionTagsMap(itemList);

                        List<SearchResultTypeBean> typeList = new ArrayList<>();
                        typeList.add(new SearchResultTypeBean("综合排序", "10"));
                        typeList.add(new SearchResultTypeBean("距离优先", "20"));
                        typeList.add(new SearchResultTypeBean("销量最高","15"));
                        typeList.add(new SearchResultTypeBean("最低起送","31"));
                        typeList.add(new SearchResultTypeBean("最低配送","32"));
                        if(!StringUtil.isEmpty(sortType) && !sortType.equals("10")){
                            for(int i=0;i<typeList.size();i++){
                                if(sortType.equals(typeList.get(i).getSortType())){
                                    searchResultCateAdapter.setKeyWorkPos(i);
                                }
                            }
                        }
                        searchResultCateAdapter.setNewData(typeList);
                        rl_cate.setVisibility(View.VISIBLE);
                    }else {
                        if (mCurPageNum==1) {
                            shopListAdapter.setNewData(null);
                        }
                        //rl_cate.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    private void checkNoMoreData(List<ShopBean> itemList) {
        if (itemList != null && itemList.size() == 10) {
            shopListAdapter.setEnableLoadMore(true);
        } else {
            shopListAdapter.loadMoreEnd();
        }
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(f);
    }

}
