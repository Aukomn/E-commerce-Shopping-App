package cn.walmart.app.platform.home.provider;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.order.service.fragment.ServiceCheckoutFragment;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.GoodsDistanceBean;
import cn.walmart.app.platform.home.bean.MinPurchaseQtyBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.home.bean.StoreModuleDataBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.platform.search.adapter.CouponViewAdapter;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.GetBitmapUtil;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SpanUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.VerticalImageSpan;
import cn.walmart.app.widget.recyclerView.itemdecoration.GridItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

//首页挂件--一行两列
public class TwoColumnsProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final String TAG = this.getClass().getSimpleName();
    private BaseFragment mFragment;
    //搜索商品id
    long id;
    //分类id
    String categoryId;
    //显示数量
    int pageSize;
    //导航栏显示
    private boolean displayNav;
    //购买按钮显示
    private boolean displayBuyBtn;
    //是否是团长
    boolean isTuanZhang;

    boolean isInStoreFragment;//是否在店铺页
    boolean storeIsRest;//在店铺页时是否休息

    //背景色
    String pageBgColor;
    private String moduleId;

    private BaseViewHolderExt mHelper;
    //  商品列表adapter
    private BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> mAdapter;
    //  商品列表RecyclerView
    private RecyclerView recommendGoodsRV;

    private List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表

    public TwoColumnsProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
        EventBus.getDefault().register(this);
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_GOODS_R1C2_FIX_NUM;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_two_columns;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        LogUtils.d("TwoColumnsProvider","111111");
        pageBgColor = item.getModuleListBean().getPageBgColor();
        pageSize = item.getModuleListBean().getTemplateVariable().getDisplayNum();
        moduleId = item.getModuleListBean().getId()+"";
        displayNav = item.getModuleListBean().getTemplateVariable().getDisplayNav();
        displayBuyBtn = item.getModuleListBean().getTemplateVariable().getDisplayBuyBtn();
        getGoods(helper,true);
        checkIsInStore();
        mHelper = helper;
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onTabSelectEvent(TabSelectEvent event) {
        if (event.getType() == TabSelectEvent.EVENT_TYPE_CHANGED) {
            if(StringUtil.isEmpty(event.getModuleId())){
                return;
            }
            LogUtils.d(TAG,"rececie module:"+event.getModuleId());
            this.moduleId = event.getModuleId();
            getGoods(mHelper,true);
        }
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG,"首页商品列表: onCartNumberEvent");
        if(mCatList != null  && !mCatList.isEmpty()){
            getGoodsCount(mCatList);
        }
    }

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper,boolean refreshCate) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 31.245267;
        double longitude = 121.523335;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        String positioner = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductHome(moduleId, positioner, 1, SysGlobal.getAreaCode(), longitude, latitude, 1, 20, 0)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    if(result == null || result.getListObj() == null || result.getListObj().isEmpty()){
                        if(mAdapter != null){
                            mAdapter.setNewData(null);
                        }
                        return;
                    }
                    //分类
//                    if(refreshCate) setCategory(helper, result.getNavCategoryList());
                    //获取价格再一起显示
                    getPriceStockList(helper, result.getListObj());
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取价格
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .pricestock(goodsId, SysGlobal.getAreaCode(), "2", "7", "3", "1")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null){
                        for (GoodModuleDataBean.ListObj obj : listObj) {
                            for (PriceNewBean.Data plist : result.getData()) {
                                if (obj.getMpId().equals(plist.getMpId() + "")) {
                                    obj.setPricedData(plist);
                                }
                            }
                        }
                    }
                    mCatList.clear();
                    mCatList.addAll(listObj);
                    setMultiItem(helper, listObj);
                    getGoodsCount(listObj);
                    //还要调一下距离接口
                    //getDistanceList(goodsIdList, helper, listObj, total);
                    //getListMpPurchaseByMpIds(goodsIdList, helper, listObj, total);

                }, throwable -> {
                    setMultiItem(helper, listObj);
                    //getListMpPurchaseByMpIds(goodsIdList, helper, listObj, total);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getGoodsCount(List<GoodModuleDataBean.ListObj> listObj){
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            GoodModuleDataBean.ListObj entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.getMpId());
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
//                    if (isLoading) {
//                        mFragment.hideLoading();
//                    }
                    Map<String, Integer> cartCountMap = result.getData();
                    // 获取值的集合的迭代器
                    for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                       LogUtils.d(TAG,"getGoodsCount "+entry.getKey()+":"+entry.getValue());
                    }

                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (GoodModuleDataBean.ListObj entity : mCatList) {
                            String key = entity.getMpId();
                            if (cartCountMap.containsKey(key)) {
                                if(cartCountMap.get(key) != null){
                                    entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                }
                            }
                        }
                        mAdapter.notifyDataSetChanged();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                });
    }

    //第二次获取价格  未调用到
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList2(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj1, List<GoodModuleDataBean.ListObj> listObj2) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        final List<GoodModuleDataBean.ListObj> listObjSecondRequest;
        if (listObj2.size() > 50) {
            listObjSecondRequest = listObj2.subList(0, 50);
        } else {
            listObjSecondRequest = listObj2;
        }
        for (GoodModuleDataBean.ListObj obj : listObjSecondRequest) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodModuleDataBean.ListObj obj : listObjSecondRequest) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getMpId().equals(plist.getMpId() + "")) {
                                obj.setPlist(plist);
                            }
                        }
                    }

                    //此时,商品数量为第一次请求，和第二次请求总和
                    listObj1.addAll(listObjSecondRequest);

                    //还要调一下距离接口
                    //getDistanceList(goodsIdList, helper, listObj1);
                    getListMpPurchaseByMpIds(goodsIdList, helper, listObj1);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getListMpPurchaseByMpIds(ArrayList<String> goodsIdList, BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .listMpPurchaseByMpIds(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodModuleDataBean.ListObj obj : listObj) {
                        for (MinPurchaseQtyBean minPurchaseQtyBean : result) {
                            if (obj.getMpId().equals(minPurchaseQtyBean.getId() + "")) {
                                obj.setMinPurchaseQtyBean(minPurchaseQtyBean);
                            }
                        }
                    }
                    //还要调一下距离接口
                    getDistanceList(goodsIdList, helper, listObj);
                    //setMultiItem(helper, listObj);
                }, throwable -> {
                    getDistanceList(goodsIdList, helper, listObj);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getDistanceList(ArrayList<String> goodsIdList, BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsIdList);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("customerLongitude", latLng.longitude);
            options.put("customerLatitude", latLng.latitude);
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCmsGoodsDistanceList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodModuleDataBean.ListObj obj : listObj) {
                        for (GoodsDistanceBean goodsDistance : result) {
                            if (obj.getMpId().equals(goodsDistance.getMpId() + "")) {
                                obj.setGoodsDistance(goodsDistance);
                            }
                        }
                    }
                    //还要查询一下店铺状态
                    checkStoreTime(helper, listObj);
                    //setMultiItem(helper, listObj);
                }, throwable -> {
                    checkStoreTime(helper, listObj);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void checkStoreTime(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> storeList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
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

                    for (GoodModuleDataBean.ListObj obj : listObj) {
                        for (ShopStateBean shopState : shopsIsOpen) {
                            if (obj.getStoreId() == shopState.getStoreId()) {
                                obj.setIsOpe(shopState.getStoreState());
                            }
                        }
                    }
                    setMultiItem(helper, listObj);
                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void setCategory(BaseViewHolderExt helper, List<GoodModuleDataBean.NavCategoryList> categoryList) {
        final RecyclerView mCategoryFilterRV = helper.getView(R.id.rv_category_filter);
        if (!displayNav) {
            mCategoryFilterRV.setVisibility(View.GONE);
            return;
        }
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_category_filter, Color.parseColor(pageBgColor));
        }
        if (categoryList == null || categoryList.size() <= 0) {
            mCategoryFilterRV.setVisibility(View.GONE);
            return;
        }
        if (mCategoryFilterRV != null) {
            if (mCategoryFilterRV.getItemDecorationCount() == 0) {
                mCategoryFilterRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(mCategoryFilterRV.getContext())
                        .showFirstDivider()
                        .colorResId(R.color.color_transparent)
                        .sizeResId(R.dimen.dp_10)
                        .showLastDivider()
                        .build());
            }
            //默认选中第一个全部分类
            GoodModuleDataBean.NavCategoryList allCate = categoryList.get(0);
            allCate.setCheck(true);

            final BaseQuickAdapter mAdapter = new BaseQuickAdapter<GoodModuleDataBean.NavCategoryList, BaseViewHolderExt>(
                    R.layout.fragment_new_home_goods_three_columns_item, categoryList) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.NavCategoryList cate) {
                    try {
                        helper.setText(R.id.tv_category_name, cate.getCategoryName())
                                .setChecked(R.id.tv_category_name, cate.getCheck())
                                .setTextColor(R.id.tv_category_name, cate.getCheck() ? Color.WHITE : Color.BLACK)
                                .setOnClickListener(R.id.tv_category_name, v -> {
                                    refreshThreeColumns(cate);
                                });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                private void refreshThreeColumns(GoodModuleDataBean.NavCategoryList cate) {
                    for (int i = 0; i < categoryList.size(); i++) {
                        final GoodModuleDataBean.NavCategoryList cateInfo = categoryList.get(i);
                        String title = cateInfo.getCategoryName();
                        if (cate.getCategoryName().equals(title)) {
                            cateInfo.setCheck(true);
                            categoryId = cate.getCategoryId();
                        } else {
                            cateInfo.setCheck(false);
                        }
                    }
                    notifyDataSetChanged();
                    getGoods(helper,false);
                }
            };
            mCategoryFilterRV.setAdapter(mAdapter);
        }
    }

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {

        helper.setGone(R.id.rv_recommendation_goods, listObj != null && !listObj.isEmpty());
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }
        if(mAdapter == null){
            mAdapter = new BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt>(
                    R.layout.fragment_new_home_goods_two_columns_item3, listObj) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
                    boolean hasGoodsNameTag = false;
                    int screenWidth = ScreenUtils.getScreenWidth(); //  减去左右两边边距
                    int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
                    LogUtils.d(TAG,"CardView itemWidth=="+itemWidth);
                    try {
                        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                        Glide.with(mFragment).asBitmap().load(item.getPicUrl()).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                int width = resource.getWidth();
                                int height = resource.getHeight();
                                CardView cardView = helper.getView(R.id.card);
                                if (cardView != null) {
                                    ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                    params.width = itemWidth;
                                    params.height = itemWidth * height / width;
                                    cardView.setLayoutParams(params);
                                    resource = zoomImg(resource, params.width, params.height);
                                    imageView.setImageBitmap(resource);
                                }
                            }
                        });

                        //促销id
                        ImageView ivSendType = helper.getView(R.id.iv_send_type);
                        int resId = getResID(item.getDeliveryType()) ;
                        if(resId != -1){
                            ivSendType.setImageResource(resId);
                            ivSendType.setVisibility(View.VISIBLE);
                        }else {
                            ivSendType.setVisibility(View.GONE);
                        }

                        // scipt 角标图片
                        List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
//                        for (int i = 0;i<4;i++) {
//                            GoodModuleDataBean.ListObj.ScriptBean scriptBean = new GoodModuleDataBean.ListObj.ScriptBean();
//                            if(i == 0){
//                                scriptBean.setDisplayType(1);
//                                scriptBean.setScriptIconUrl("https://aloha-qa.walmartmobile.cn/commonImage/showImageByTemplate/bktdev-mdsezhongtai-8476810026132738049.png");
//                            }
//                            if(i == 1){
//                                scriptBean.setDisplayType(2);
//                                scriptBean.setScriptIconUrl("https://aloha-qa.walmartmobile.cn/commonImage/showImageByTemplate/bktdev-mdsezhongtai-8476810026132738049.png");
//                            }
//                            if(i == 2){
//                                scriptBean.setDisplayType(3);
//                                scriptBean.setScriptIconUrl("https://aloha-qa.walmartmobile.cn/commonImage/showImageByTemplate/bktdev-mdsezhongtai-8476810026132738049.png");
//                            }
//                            if(i == 3){
//                                scriptBean.setDisplayType(4);
//                                scriptBean.setScriptIconUrl("https://aloha-qa.walmartmobile.cn/commonImage/showImageByTemplate/bktdev-mdsezhongtai-8476810026132738049.png");
//                            }
//                            scriptBeans.add(scriptBean);
//                        }


                        if(scriptBeans != null && !scriptBeans.isEmpty()){
                            for (GoodModuleDataBean.ListObj.ScriptBean beans:scriptBeans) {
                                ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                                if(beans.getDisplayType() == 1){  //  左上
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        ivLeftTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivLeftTop);
                                    }else {
                                        ivLeftTop.setVisibility(View.GONE);
                                    }
                                }else if(beans.getDisplayType() == 2){  //  右上
                                    ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        ivRightTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivRightTop);
                                    }else {
                                        ivRightTop.setVisibility(View.GONE);
                                    }
                                }else if(beans.getDisplayType() == 3){   //  商品名称前
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        hasGoodsNameTag = true;

                                        SpannableStringBuilder spannableString1 = new SpannableStringBuilder("");
                                        TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                                        // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                                        Glide.with(mContext)
                                                .asBitmap()
                                                .load(beans.getScriptIconUrl())
                                                .into(new CustomTarget<Bitmap>() {
                                                    @Override
                                                    public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                                        ImageSpan imageSpan = new ImageSpan(mContext, resource);
                                                        spannableString1.append(" ");  // 添加一个空格占位，便于图片显示位置调整
                                                        spannableString1.setSpan(imageSpan, spannableString1.length() - 1, spannableString1.length(), 0);
                                                        spannableString1.append(item.getMpName());
                                                        tv_recommend_goods_description.setText(spannableString1);
                                                    }

                                                    @Override
                                                    public void onLoadCleared(@Nullable Drawable placeholder) {}
                                                });
                                    }
                                }else if(beans.getDisplayType() == 4){   //  价格区
                                    ImageView priceTag = helper.getView(R.id.iv_icon_price);
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        priceTag.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(priceTag);
                                    }else {
                                        priceTag.setVisibility(View.GONE);
                                    }
                                }
                            }
                        }

                        //  如果商品名字前不带 tag标签
                        if(!hasGoodsNameTag){
                            TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                            tv_recommend_goods_description.setText(item.getMpName());
                        }

//                        TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
//                        SpannableString spannableString = new SpannableString("  " + item.getMpName());
//                        Drawable drawable = mFragment.getContext().getResources().getDrawable(R.mipmap.walmart_icon_title_icon);
//                        drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
//                        spannableString.setSpan(new VerticalImageSpan(drawable), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
//                        tv_recommend_goods_description.setText(spannableString);

                        helper.setGone(R.id.icon, false);
                        helper.setGone(R.id.ping_fen,false);

                        if (item.getPricedData().getStockNum() > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.tv_failure_state_bg, false);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.tv_failure_state_bg, true);
                        }
                        //  计算出展示价格
                        double realPrice = getRealPirce(item.getPricedData().getSalePriceWithTax(),item.getPricedData().getMemberPrice(),
                                item.getPricedData().getHermesPrice());
                        TextView tvPrice2 = helper.getView(R.id.tv_price2);
                        if(realPrice < item.getPricedData().getMarketPrice()){
                            int price2 = item.getPricedData().getMarketPrice();
                            tvPrice2.setVisibility(View.VISIBLE);
                            helper.setTextFormatPriceStrickout2(R.id.tv_price2, PriceUtils.zHuan2(price2));
                            tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        }else {
                            tvPrice2.setVisibility(View.GONE);
                        }

                        TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                        if(item.getQuantityInCart() > 0){
                            int count = item.getQuantityInCart();
                            if(count > 99){
                                tv_goods_count.setText("99+");
                                tv_goods_count.setVisibility(View.VISIBLE);
//                                helper.setText(R.id.tv_goods_count,"99+")
//                                        .setGone(R.id.tv_goods_count,true);
                            }else {
//                                helper.setText(R.id.tv_goods_count,item.getQuantityInCart())
//                                        .setGone(R.id.tv_goods_count,true);
                                tv_goods_count.setText(String.valueOf(item.getQuantityInCart()));
                                tv_goods_count.setVisibility(View.VISIBLE);
                            }
                        }else {
                            tv_goods_count.setVisibility(View.GONE);
//                            helper.setGone(R.id.tv_goods_count,false);
                        }
                        helper/*.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())*/
                                .setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2(realPrice)))
                                .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                                .setText(R.id.tv_goods_sub_title, item.getSubtitle())  //  卖点信息
                                .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.getPricedData().getUnit()))
                                .setText(R.id.tv_goods_unit, "/"+item.getPricedData().getUnit()) //  销售单位

                                .setOnClickListener(R.id.rl_top_view, v -> {
                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.clickItem(item);
                                }).setOnClickListener(R.id.add, v -> {
                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.addCartNew(item);
                                });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
        }else {
            mAdapter.setNewData(listObj);
        }

        if(recommendGoodsRV == null){
            recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
            recommendGoodsRV.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
                        .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setAdapter(mAdapter);
        }
    }

    private int getResID(int type){
        int resId = -1 ;
        if(type == 1){
            resId = R.mipmap.send_fast;
        }else if(type == 2){
            resId = R.mipmap.send_half_day;
        }else if(type == 3){
            resId = R.mipmap.send_whole_city;
        }else if(type == 4){
            resId = R.mipmap.send_gloabl;
        }else if(type == 5){
            resId = R.mipmap.send_wo;
        }
        return resId;
    }


    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    /**
     *
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     * @return 最终价格
     */
    private double getRealPirce(double salePriceWithTax,String memberPrice,String hermesPrice){
        LogUtils.d(TAG,"salePriceWithTax memberPrice hermesPrice:"+salePriceWithTax+","+memberPrice+","+hermesPrice);
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)){
             memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)){
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if(memberPriceValue == -1 && hermesPriceValue == -1){
            realPrice = salePriceWithTax;
        }else if(memberPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,hermesPriceValue);
        }else if(hermesPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,memberPriceValue);
        }else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        LogUtils.d(TAG,"realPrice=="+realPrice);
        return realPrice;
    }

    private String distanceFormat(long distance) {
        if (distance < 1000) {
            return distance + "m";
        } else {
            return zHuan((double) distance / 1000) + "km";
        }
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.#");
        return df.format(f);
    }


    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

    private void checkIsInStore() {
        ISupportFragment preFragment = mFragment.getPreFragment();
        if ((mFragment instanceof HomeShopDetailsFragment)
                || (preFragment instanceof HomeShopDetailsFragment)
                || (mFragment instanceof ArrivalShopCmsFragment)
                || (preFragment instanceof ArrivalShopCmsFragment)) {
            isInStoreFragment = true;
        }
        if (isInStoreFragment) {
            String shopId = "";
            if (mFragment instanceof HomeShopDetailsFragment) {
                shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
            }
            if (preFragment instanceof HomeShopDetailsFragment) {
                shopId = ((HomeShopDetailsFragment) preFragment).getShopId();
            }
            if (mFragment instanceof ArrivalShopCmsFragment) {
                shopId = ((ArrivalShopCmsFragment) mFragment).getShopId();
            }
            if (preFragment instanceof ArrivalShopCmsFragment) {
                shopId = ((ArrivalShopCmsFragment) preFragment).getShopId();
            }
            checkStoreTime(shopId);
        }

    }

    public void checkStoreTime(String shopId) {
        ArrayList<String> storeList = new ArrayList<>();
        storeList.add(shopId);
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
                    ShopStateBean shopState = shopsIsOpen.get(0);
                    storeIsRest = !shopState.getStoreState();
                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
