package com.yijiago.ecstore.platform.search.fragment.classify;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartContainerFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.ShareMoneyBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.search.adapter.PromotionGoodsAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.helper.IPromotionGoodsCallback;
import com.yijiago.ecstore.platform.search.widget.CustomDrawerPopupView;
import com.yijiago.ecstore.platform.search.widget.SortPop;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * @author : SongZhiFei
 * @version : 1.0
 * @date : 2021/7/30 10:09
 * @description : 促销活动页 ( 搜索 )
 */
public class CouponGoodsFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener, IPromotionGoodsCallback {

    private static final String PROMOTIONID = "promotionId";
    private static final String COUPONID = "couponId";

    @BindView(R.id.rv_goods_list)
    RecyclerView recyclerView;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.et_keyword)
    EditText et_keyword;
    @BindView(R.id.ll_zonghe)
    LinearLayout ll_zonghe;
    @BindView(R.id.tv_zonghe)
    TextView tv_zonghe;
    @BindView(R.id.iv_zonghe)
    ImageView iv_zonghe;
    @BindView(R.id.ll_sale_num)
    LinearLayout ll_sale_num;
    @BindView(R.id.ll_filter)
    LinearLayout ll_filter;
    @BindView(R.id.ll_tip)
    LinearLayout ll_tip;
    @BindView(R.id.tv_title)
    TextView tv_title;
    @BindView(R.id.tv_time)
    TextView tv_time;
    @BindView(R.id.tv_total_price)
    TextView tv_total_price;
    @BindView(R.id.tv_desc)
    TextView tv_desc;
    @BindView(R.id.tv_go_cart)
    TextView tv_go_cart;
    @BindView(R.id.tv_huangou)
    TextView tv_huangou;
//    @BindView(R.id.screen_container)
//    FrameLayout screen_container;

    PromotionGoodsAdapter linearGoodsAdapter;

    private String keyword;

    private int page = 1;
    private LinearLayoutManager linearLayoutManager;
    private SortPop sortPop;
    /**
     * 排序方式
     * "10","综合",
     * "12", "最新发布",
     * "13","价格从低到高",
     * "14", "价格从高到低",
     * "15", "销量从高到低",
     * "16", "评分从高到低",
     * "17","评论数量从高到低",
     * "23","积分价格从低到高",
     * "24", "积分价格从高到低"
     */
    private String sortType = "10";
    private CustomDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();
//    private ClassifyPop classifyPop;
//    private long classifyId;
    private String promotionIds;
    private String couponId;

    public static CouponGoodsFragment newInstance(String promotionIds, String couponId) {
        CouponGoodsFragment fragment = new CouponGoodsFragment();
        Bundle bundle = new Bundle();
        bundle.putString(PROMOTIONID, promotionIds);
        bundle.putString(COUPONID, couponId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_jifen_action;
    }

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        linearLayoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(linearGoodsAdapter);
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setOnRefreshListener(this);
        refreshLayout.setOnLoadMoreListener(this);
        drawerPopupView = new CustomDrawerPopupView(getContext());
        drawerPopupView.setOnConfirmListener(new CustomDrawerPopupView.OnConfirmListener() {
            @Override
            public void confirm(Map<String, String> map) {
                filterMap = map;
                getList();
            }
        });

        et_keyword.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String string = et_keyword.getText().toString();
                    Log.e("ffff","keyword:"+string);
//                    if (!TextUtils.isEmpty(string)){
                    keyword = string;
                    page = 1;
                    getList();
//                        EventBus.getDefault().post(new RefreshSearchResultEvent(string));
//                    }
                    return true;
                }
                return false;
            }
        });

        getList();
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        promotionIds = getArguments().getString(PROMOTIONID);
        couponId = getArguments().getString(COUPONID);

//        promotionIds = "2107150000032199";
//        storeId = "2107030000006046";
        linearGoodsAdapter = new PromotionGoodsAdapter(null);
        linearGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        linearGoodsAdapter.setGoodsCallback(this);

        initPop();
        initClassifyPop();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

        getPromotionDetail();
        getCartNum(linearGoodsAdapter.getData());
        getCartExt();
    }

    @OnClick({R.id.tv_zonghe, R.id.iv_zonghe, R.id.ll_sale_num, R.id.ll_zonghe, R.id.ll_filter, R.id.iv_goback, R.id.tv_search, R.id.tv_go_cart, R.id.tv_huangou})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_huangou:
                //换购
                break;
            case R.id.tv_go_cart:
                //去购物车
                start(CartContainerFragment.newInstance());
//                EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_CART));
//                popTo(MainFragment.class, false);
                break;
            case R.id.tv_search:
                //搜索
                String word = et_keyword.getText().toString();
//                if (!word.equals(keyword)) {
                    keyword = word;
                    page = 1;
                    getList();
//                }
                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_zonghe:
            case R.id.iv_zonghe:
                //综合
                showPop();
                break;
            case R.id.ll_sale_num:
                //销量
                sortType = "15";
                sortPop.setCurType(sortType);
                onRefresh(null);
                changeSortUI(false);
                break;
//            case R.id.ll_classify:
//                //分类
//                showClassifyPop();
//                break;
            case R.id.ll_filter:
                //筛选
                new XPopup.Builder(getContext())
                        .popupPosition(PopupPosition.Right)//右边
                        .hasStatusBarShadow(false) //启用状态栏阴影
                        .asCustom(drawerPopupView)
                        .show();
                break;
            default:
                break;
        }
    }

    /**
     * 综合排序弹窗
     */
    private void showPop() {
        if (sortPop == null) {
            initPop();
        }
        sortPop.showPopupWindow(tv_zonghe);
        ObjectAnimator.ofFloat(iv_zonghe, "rotation", 0f, 180f)
                .setDuration(400)
                .start();
    }

    /**
     * 综合排序弹窗
     */
//    private void showClassifyPop() {
//        if (classifyPop == null) {
//            initClassifyPop();
//        }
//        classifyPop.showPopupWindow(ll_classify);
//        ObjectAnimator.ofFloat(iv_classify, "rotation", 0f, 180f)
//                .setDuration(400)
//                .start();
//    }

    private void initClassifyPop() {
//        classifyPop = new ClassifyPop(getContext());
//        classifyPop.setAlignBackground(true);
//        classifyPop.setListener(new ClassifyPop.OnSelectListener() {
//            @Override
//            public void onSelect(GoodsSearchBean.Children bean) {
//                page = 1;
//                classifyId = bean.getId();
//                getList();
//            }
//        });
//        classifyPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
//            @Override
//            public void onDismiss() {
//                ObjectAnimator.ofFloat(iv_classify, "rotation", 180f, 0f)
//                        .setDuration(400)
//                        .start();
//            }
//        });
    }

    private void initPop() {
        sortPop = new SortPop(getContext());
        sortPop.setAlignBackground(true);
        sortPop.setCurType(sortType);
        sortPop.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                Object item = adapter.getItem(i);
                if (item instanceof GoodsSearchBean.SortByList) {
                    String sortTypeCode = ((GoodsSearchBean.SortByList) item).getSortTypeCode();
                    if (!TextUtils.isEmpty(sortTypeCode) && !sortType.equals(sortTypeCode)) {
                        sortType = sortTypeCode;
                        onRefresh(null);
                        sortPop.setCurType(sortType);
                        changeSortUI(true);
                    }
                }
                sortPop.dismiss();
            }
        });
        sortPop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                ObjectAnimator.ofFloat(iv_zonghe, "rotation", 180f, 0f)
                        .setDuration(400)
                        .start();
            }
        });
    }

    private void changeSortUI(boolean isAll) {
//        if (isAll) {
//            tv_sort_all.setTextColor(Color.parseColor("#333333"));
//            tv_sort_all.getPaint().setFakeBoldText(true);
//            tv_sale_num.setTextColor(Color.parseColor("#666666"));
//            tv_sale_num.getPaint().setFakeBoldText(false);
//        }else {
//            tv_sort_all.setTextColor(Color.parseColor("#666666"));
//            tv_sort_all.getPaint().setFakeBoldText(false);
//            tv_sale_num.setTextColor(Color.parseColor("#333333"));
//            tv_sale_num.getPaint().setFakeBoldText(true);
//        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        getPromotionDetail();
//        getCartExt();
//        getCartNum(linearGoodsAdapter.getData());
    }

    @SuppressLint("CheckResult")
    private void getCartExt() {
        //{"platformId":3,
        // "areaCode":"360403",
        // "sessionId":"t1628766917505",
        // "promotionId":"2107250000015139",
        // "type":2,
        // "longitude":116.00146,
        // "latitude":29.70548,
        // "companyId":2100001}
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("type", 2);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("promotionId", promotionIds);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }

        Log.e("szfdzf", map.toString());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartExt(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    Log.e("szfdzf", searchResult.toString());
                    tv_total_price.setText("¥" + searchResult.totalPrice);
                    tv_desc.setText(searchResult.message);
//                    tv_time.setText("活动有效期："+ DateUtil.getTime(searchResult.startTime,16,true)+" 至"+DateUtil.getTime(searchResult.endTime,16,true));
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getList() {
        //pageNo=1
        // &pageSize=5
        // &platformId=3
        // &areaCode=360403&
        // isAllChannel=1&
        // couponThemeIdList=2107250000015139&
        // returnCustomFields=operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType
        // &companyId=2100001&
        // guid=t1628769188802
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("sortType", sortType);
        map.put("pageNo", page);
        map.put("pageSize", 20);
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("couponThemeIdList", promotionIds);
        if (!TextUtils.isEmpty(keyword)) {
            map.put("keyword", keyword);
        }
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        //筛选相关参数
        for (String key : filterMap.keySet()) {
            String value = filterMap.get(key);
            if (!TextUtils.isEmpty(value)) {
                map.put(key, value);
            }
        }
//        if (classifyId > 0) {
//            if (map.containsKey("navCategoryIds")) {
//                String navCategoryIds = (String) map.get("navCategoryIds");
//                if (TextUtils.isEmpty(navCategoryIds)) {
//                    navCategoryIds = String.valueOf(classifyId);
//                } else {
//                    navCategoryIds = navCategoryIds + "," + classifyId;
//                }
//                map.put("navCategoryIds", navCategoryIds);
//            } else {
//                map.put("navCategoryIds", classifyId);
//            }
//        }
        Log.e("szfdzf", map.toString());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
                    sortPop.setData(searchResult.getSortByList());
//                    classifyPop.setData(searchResult.getNavCategoryTreeResult());
                    if (itemList == null || itemList.isEmpty()) {
                        if (page == 1) {
                            linearGoodsAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(false);
                        refreshLayout.finishLoadMore();
                        refreshLayout.finishRefresh();
                    } else {
                        if (page == 1) {
                            linearGoodsAdapter.replaceData(new ArrayList<>());
                        }
                        refreshLayout.setEnableLoadMore(true);
                        getPriceList(searchResult.getProductList());
                    }

                    getFilterBean(searchResult);

                    getCartExt();

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }


    //获取购物车数量
    private void getCartNum(List<GoodsSearchBean.ProductList> data) {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("v", "1.2");
        options.put("platformId", "3");
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
//        options.put("storeId", String.valueOf(storeId));

        RetrofitClient.getInstance().getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList datum : data) {
                        datum.setCartNum(0);
                    }
                    for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
                        if (merchantList.getProductGroups() != null) {
                            Log.e("szfzf", "merchantList:" + merchantList.getProductGroups().size());

                            for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
                                Log.e("szfzf", "productGroup.getStoreId() :" + productGroup.getStoreId() + "  storeId:" + couponId);
                                for (CartListBean.ProductList productList : productGroup.getProductList()) {
                                    for (GoodsSearchBean.ProductList datum : data) {
                                        if (productList.getSeriesParentId() == datum.getMpId()){
                                            datum.setItemId(productList.getItemId());
                                            datum.setCartNum(datum.getCartNum()+productList.getNum());
                                        }
                                    }

                                }

                            }

                        }
                    }
                    linearGoodsAdapter.notifyDataSetChanged();

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    @SuppressLint("CheckResult")
    private void getPromotionDetail() {
//        Map<String, Object> map = new HashMap<>();
//        map.put("companyId", "2100001");
//        map.put("merchantId", storeId);
//        map.put("platformId", 3);
//        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        map.put("promotionId", promotionIds);
//
//        Log.e("szfdzf", map.toString());
//
//        showLoading();
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getPromotionDetail(map)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(searchResult -> {
//                    hideLoading();
//                    if (TextUtils.isEmpty(searchResult.description)) {
//                        tv_title.setVisibility(View.GONE);
//                    } else {
//                        tv_title.setVisibility(View.VISIBLE);
//                        tv_title.setText(searchResult.description);
//                    }
//                    if(searchResult.startTime == 0 && searchResult.endTime == 0){
//                        tv_time.setVisibility(View.GONE);
//                    } else {
//                        tv_time.setVisibility(View.VISIBLE);
//                        tv_time.setText("活动有效期：" + DateUtil.getTime(searchResult.startTime, 16, true) + " 至" + DateUtil.getTime(searchResult.endTime, 16, true));
//                    }
//                    if(tv_time.getVisibility() ==View.GONE && tv_title.getVisibility() ==View.GONE){
//                        ll_tip.setVisibility(View.GONE);
//                    } else {
//                        ll_tip.setVisibility(View.VISIBLE);
//                    }
//                }, throwable -> {
//                    hideLoading();
//                    Timber.e(throwable, throwable.getMessage());
//                    showToast(throwable.getMessage());
//                });
        //{"pageNo":1,
        // "pageSize":10,
        // "platformId":3,
        // "myCouponType":1,
        // "couponStatus":1,
        // "couponId":"2108050000000131",
        // "companyId":2100001}
        Map<String, Object> options = new HashMap<>();
        options.put("pageNo", 1);
        options.put("pageSize", 10);
        options.put("platformId", 3);
        options.put("myCouponType", 1);
        options.put("couponStatus", 1);
        options.put("companyId", "2100001");
        options.put("couponId", couponId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .couponNew(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    hideLoading();
                    List<CouponItemBean> canUseCouponList = resultBean.getCanUseCouponList();
                    if (canUseCouponList != null && canUseCouponList.size() > 0) {
                        CouponItemBean couponItemBean = canUseCouponList.get(0);
                        String description = (TextUtils.isEmpty(couponItemBean.getCouponThreshold())?"":couponItemBean.getCouponThreshold())+(TextUtils.isEmpty(couponItemBean.getMoneyRule())?"":couponItemBean.getMoneyRule());

                        if (TextUtils.isEmpty(description)) {
                            tv_title.setVisibility(View.GONE);
                        } else {
                            tv_title.setVisibility(View.VISIBLE);
                            tv_title.setText("以下商品"+description);
                        }
                        if(couponItemBean.getStartTime() == 0 && couponItemBean.getEndTime() == 0){
                            tv_time.setVisibility(View.GONE);
                        } else {
                            tv_time.setVisibility(View.VISIBLE);
                            tv_time.setText("活动有效期：" + DateUtil.getTime(couponItemBean.getStartTime(), 16, true) + " 至" + DateUtil.getTime(couponItemBean.getEndTime(), 16, true));
                        }
                        if(tv_time.getVisibility() ==View.GONE && tv_title.getVisibility() ==View.GONE){
                            ll_tip.setVisibility(View.GONE);
                        } else {
                            ll_tip.setVisibility(View.VISIBLE);
                        }
                    }


                }, throwable -> {
                    hideLoading();
                });
    }

    private void getFilterBean(GoodsSearchBean searchResult) {
        drawerPopupView.setData(searchResult, false);
    }

    /**
     * 通过id获取价格相关
     *
     * @param itemList
     */
    @SuppressLint("CheckResult")
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    for (GoodsSearchBean.ProductList product : itemList) {
                        long mpId = product.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                product.setMarketPrice(price.getMarketPrice());
                                product.setOriginalPrice(price.getOriginalPrice());
                                product.setPrice(price.getAvailablePrice());
                                product.setStockNum(price.getStockNum());
                                if (price.getPromotionIcon() != null) {
                                    for (PromotionIcon icon : price.getPromotionIcon()) {
                                        if (icon.getPromotionType() == 2900) {
                                            product.setLianSheng(true);
                                            getCheckCaptain(icon.getPromotionId(), product.getCode(), mpId, itemList);
                                        } else if (icon.getPromotionType() == 1012) {
                                            product.setMiaoSha(true);
                                            product.setStartTime(icon.getStartTime());
                                            product.setEndTime(icon.getEndTime());
                                        }
                                    }
                                    product.setPromotionIcon(price.getPromotionIcon());
                                }
                                if (price.getTypeOfOperation() != null) {
                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
                                }
//                                if (price.getPromotionIcon() != null) {
//                                    for (PromotionIcon icon : price.getPromotionIcon()) {
//                                        if (icon.getPromotionType() == 2900) {
//                                            product.setLianSheng(true);
//                                        }
//                                    }
//                                    product.setPromotionIcon(price.getPromotionIcon());
//                                }
//                                if (price.getTypeOfOperation() != null) {
//                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
//                                }
                            }
                        }
                    }
                    getDistanceList(itemList);
                }, throwable -> {
                    hideLoading();
                    getDistanceList(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 检查是否是团长
     */
    private void getCheckCaptain(String promotionId, String codes, long mpId, List<GoodsSearchBean.ProductList> itemList) {

        RetrofitClient.getInstance().getNewApiService()
                .checkCaptain()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    hideLoading();
//                    Log.v("adsdaa", "==" + checkCaptainBean.getData());
                    CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                    if (!TextUtils.isEmpty(checkCaptainBean.getData().getId())) {
                        //是团长
                        getShareMoney(promotionId, codes, mpId, itemList);
                    } else {
                        //不是团长
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 分享赚钱
     *
     * @param promotionId
     * @param codes
     * @param mpId
     * @param itemList
     */
    private void getShareMoney(String promotionId, String codes, long mpId, List<GoodsSearchBean.ProductList> itemList) {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        List<String> codeList = new ArrayList<>();
        codeList.add(codes);
        options.put("hermesId", promotionId);
        options.put("codes", codeList);
        options.put("companyId", "2100001");
//        {"hermesId":"2107060000007359","codes":["tpnhsgdlyq","2106200000003682","dkhfsr","2106200000003820","2021061503"],"companyId":2100001}

        RetrofitClient.getInstance().getNewApiService()
                .getShareMoney(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(action -> {
                    if (action != null && !action.isEmpty()) {
                        ShareMoneyBean moneyBean = action.get(0);
                        if (moneyBean != null && moneyBean.amount > 0) {
//                            int m = (int) moneyBean.amount;
                            for (GoodsSearchBean.ProductList productList : itemList) {
                                if (productList.getCode().equals(moneyBean.code)) {
                                    productList.setSharePrice(moneyBean.amount);
                                }
                            }
                            linearGoodsAdapter.notifyDataSetChanged();
                        }
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getDistanceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add(String.valueOf(product.getMpId()));
        }

        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", itemIds);
        options.put("companyId", "2100001");
        options.put("guid", "t1624675607801");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("customerLongitude", latLng.longitude);
            options.put("customerLatitude", latLng.latitude);
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getDistanceList(options)
//                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
//                    for (GoodsSearchBean.ProductList product : itemList) {
//                        for (DistanceBean bean : result) {
//                            if (product.getMpId() == bean.getMpId()) {
//                                product.setDistance(bean.getDistance()+"");
//                            }
//                        }
//                    }

                    setdata(itemList);
                }, throwable -> {
                    hideLoading();
                    setdata(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setdata(List<GoodsSearchBean.ProductList> itemList) {
        refreshLayout.finishRefresh();//完成刷新
        refreshLayout.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            refreshLayout.setEnableLoadMore(false);
        } else {
            refreshLayout.setEnableLoadMore(true);
        }
        if (page == 1) {
            linearGoodsAdapter.setNewData(itemList);
        } else {
            linearGoodsAdapter.addData(itemList);
        }
        getCartNum(linearGoodsAdapter.getData());
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        page = 1;
        getList();
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        page++;
        getList();
    }

    /**
     * 进入详情页
     */
    @Override
    public void goToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
        start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
    }

    /**
     * 加入购物车并进入详情
     */
    @Override
    public void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
//        addCart(this,String.valueOf(data.getMpId()));
//        start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    addCart(this, String.valueOf(data.getMpId()));
                } else {
                    // 多规格则进入商品详情页
                    start(GoodsDetailFragment.newInstance(String.valueOf(data.getMpId())));
                }
            }
        });
    }

    @Override
    public void removeAndGoToGoodsDetail(GoodsSearchBean.ProductList data) {
        deleteGoodsItem(data.getItemId());
//        ToastUtil.alertCenter(getActivity(), "删除");
    }

    // 删除商品
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(String itemIds) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemIds", itemIds);

        RetrofitClient.getInstance()
                .getNewApiService()
                .removeItemBatch(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
//                        ToastUtil.alertCenter(getContext(), "删除成功");
                        // 刷新整个列表
//                        getShopcarInfo();
                        getCartNum(linearGoodsAdapter.getData());
                        getCartExt();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 进入店铺
     */
    @Override
    public void goToShopDetail(GoodsSearchBean.ProductList data) {
        // TODO: 2021/6/27
//        ToastUtil.alert(getContext()," 进入店铺");
        if (data != null && data.getNewTypeOfOperation() != null) {
            switch (data.getNewTypeOfOperation().getOperateType()) {
                case 0: // 到家商家
                    start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                    break;
                case 3: // 服务类商家
                    start(NewServiceShopDetailFragment.getInstance(String.valueOf(data.getStoreId())));
                    break;
                case 1: // 实物类商家
                case 2: // 跨境购商家
                case 4: // 全平台
                    start(GlobalShopFragment.newInstance(String.valueOf(data.getStoreId())));
                    break;
                case 5: // 联盛团
                    start(new GroupFragment());
                    break;
                default:
                    ToastUtil.alertCenter(getContext(), "未找到对应店铺类型");
                    break;
            }
        }
    }

    @Override
    public void updateCartNum(GoodsSearchBean.ProductList data, int number) {
        updateGoodsCount(data,number);
    }

    /**
     * 增加商品数量
     */
    @SuppressLint("CheckResult")
    private void updateGoodsCount(GoodsSearchBean.ProductList goodsVO, int count) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", goodsVO.getItemId());
        options.put("mpId", goodsVO.getMpId());
        options.put("num", count);

        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemNum(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
                    hideLoading();
                    if (o.getCode() == 0) {
//                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
                    }else {
                        ToastUtil.alertCenter(getContext(), o.getMessage());
                    }
                    getCartNum(linearGoodsAdapter.getData());
                    getCartExt();

                }, throwable -> {
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 修改失败重置数据
                });
    }


    /**
     * 加入购物车
     */
    @SuppressLint("CheckResult")
    public void addCart(BaseFragment fragment, String mapId) {
        fragment.showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mapId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    fragment.hideLoading();
                    if (result.getCode() == 0) {
                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
//                        start(GoodsDetailFragment.newInstance(String.valueOf(mapId)));
                        getCartExt();
                    } else {
                        ToastUtil.alert(getContext(), result.getMessage());
                    }
                    getCartNum(linearGoodsAdapter.getData());
                }, throwable -> {
                    fragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
