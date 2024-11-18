package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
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
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.GoodsDistanceBean;
import com.yijiago.ecstore.platform.home.bean.HomepageStoreBean;
import com.yijiago.ecstore.platform.home.bean.MinPurchaseQtyBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.PriceNewBean;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.bean.StoreIdTypeBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.home.widget.WidgetsGoodsCommonsHelper;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.VerticalImageSpan;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

//首页挂件--一行两列(分页)
public class TwoColumnsPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {

    static final int PAGE_SIZE = 20;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;    //是否是最后一个挂件
    private boolean isLastWidgets;
    BaseViewHolderExt helper;
    PlatformPageMultiItem item;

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
    GoodsItemAdapter mGoodsItemAdapter;

    boolean isInStoreFragment;//是否在店铺页
    boolean storeIsRest;//在店铺页时是否休息

    //背景色
    String pageBgColor;

    public TwoColumnsPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load() {
        if (canLoadMore && isLastWidgets) {
            getGoods(false);
        }
        Log.v("asdasdasdas", "load============================");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_GOODS_R1C2;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_two_columns;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.helper = helper;
        pageBgColor = item.getModuleListBean().getPageBgColor();
        isLastWidgets = item.getIsLastWidgets();
        //创建的时候初始化mPageNum，以免复用造成页面不刷新（不执行mGoodsItemAdapter.setNewData(listObj)）
        mPageNum = 1;
        pageSize = item.getModuleListBean().getTemplateVariable().getDisplayNum();
        id = item.getModuleListBean().getId();
        displayNav = item.getModuleListBean().getTemplateVariable().getDisplayNav();
        displayBuyBtn = item.getModuleListBean().getTemplateVariable().getDisplayBuyBtn();

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if (mGoodsItemAdapter == null) {
            mGoodsItemAdapter = new GoodsItemAdapter(null);
            recommendGoodsRV.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
                        .showLastDivider(true)
                        .build());
            }
            recommendGoodsRV.setAdapter(mGoodsItemAdapter);
        }

        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        getGoods(true);
        checkIsInStore();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(boolean refreshCate) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 31.245267;
        double longitude = 121.523335;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        String positioner = ShareInfo.getInstance().getPositioner();
        //positioner = "2410170000000004-4-1139.411393";
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductHome(id+"", positioner, 1, SysGlobal.getAreaCode(), longitude, latitude, mPageNum, PAGE_SIZE, 0)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    mFragment.hideLoading();
                    //分类
                    if(refreshCate)setCategory(helper, result.getNavCategoryList());
                    //获取价格再一起显示
                    if (result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        getPriceStockList(helper, result.getListObj(), result.getTotal());
                        helper.setGone(R.id.load_end_view, false);
                    } else {
                        canLoadMore = false;
                        helper.setGone(R.id.load_tips, false);
                        if (isLastWidgets) {
                            helper.setGone(R.id.load_end_view, true);
                        }
                        if (mPageNum == 1) {
                            mGoodsItemAdapter.setNewData(null);
                        }
                    }
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取商品
    /*@RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(boolean refreshCate) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getModuleCategoryIdDataPaging(id, categoryId, mPageNum, PAGE_SIZE, latitude, longitude)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //分类
                    if(refreshCate)setCategory(helper, result.getNavCategoryList());
                    //获取价格再一起显示
                    if (result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        getPriceStockList(helper, result.getListObj(), result.getTotal());
                        helper.setGone(R.id.load_end_view, false);
                    } else {
                        canLoadMore = false;
                        helper.setGone(R.id.load_tips, false);
                        if (isLastWidgets) {
                            helper.setGone(R.id.load_end_view, true);
                        }
                        if (mPageNum == 1) {
                            mGoodsItemAdapter.setNewData(null);
                        }
                    }
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }*/

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, int total) {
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
                    setMultiItem(helper, listObj,total);
                    //还要调一下距离接口
                    //getDistanceList(goodsIdList, helper, listObj, total);
                    //getListMpPurchaseByMpIds(goodsIdList, helper, listObj, total);

                }, throwable -> {
                    setMultiItem(helper, listObj,total);
                    //getListMpPurchaseByMpIds(goodsIdList, helper, listObj, total);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getListMpPurchaseByMpIds(ArrayList<String> goodsIdList, BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, int total) {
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
                    getDistanceList(goodsIdList, helper, listObj, total);
                    //setMultiItem(helper, listObj);
                }, throwable -> {
                    getDistanceList(goodsIdList, helper, listObj, total);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getDistanceList(ArrayList<String> goodsIdList, BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, int total) {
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
                    checkStoreTime(helper, listObj, total);
                    //setMultiItem(helper, listObj);
                }, throwable -> {
                    checkStoreTime(helper, listObj, total);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void checkStoreTime(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, int total) {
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
                    setMultiItem(helper, listObj, total);
                }, throwable -> {
                    mFragment.hideLoading();
                    setMultiItem(helper, listObj, total);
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
                    mPageNum = 1;
                    getGoods(false);
                }
            };
            mCategoryFilterRV.setAdapter(mAdapter);
        }
    }

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, int total) {
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }
        //mGoodsItemAdapter.setNewData(listObj);
        if (mPageNum == 1) {
            mGoodsItemAdapter.setNewData(listObj);
        } else {
            mGoodsItemAdapter.addData(listObj);
        }

        if (mPageNum * PAGE_SIZE < total && isLastWidgets) {
            canLoadMore = true;
            mPageNum++;
            helper.setGone(R.id.load_tips, true);
            if (!StringUtil.isEmpty(pageBgColor)) {
                helper.setBackgroundColor(R.id.load_tips, Color.parseColor(pageBgColor));
            }
        } else {
            canLoadMore = false;
            helper.setGone(R.id.load_tips, false);
            if (isLastWidgets) {
                helper.setGone(R.id.load_end_view, true);
            }
        }

    }

    class GoodsItemAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
        public GoodsItemAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
            super(R.layout.fragment_new_home_goods_two_columns_item2, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
            int screenWidth = ScreenUtils.getScreenWidth();
            int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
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
                String promotionId = "0";
                LinearLayout share_price_linear = helper.getView(R.id.tv_share_linear);

                TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                SpannableString spannableString = new SpannableString("  " + item.getMpName());
                Drawable drawable = mFragment.getContext().getResources().getDrawable(R.mipmap.walmart_icon_title_icon);
                drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
                spannableString.setSpan(new VerticalImageSpan(drawable), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_recommend_goods_description.setText(spannableString);

                helper.setGone(R.id.icon, false);
                helper.setGone(R.id.ping_fen, false);

                if (item.getPricedData().getStockNum() > 0) {
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                } else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }

                boolean hasPrice2 = false;
                double price2 = 0;
                helper.setGone(R.id.tv_price2, hasPrice2);
                helper.setTextFormatPriceStrickout2(R.id.tv_price2, PriceUtils.zHuan2(price2));


                String finalPromotionId = promotionId;
                helper/*.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())*/
                        .setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2(item.getPricedData().getLivePrice())))
                        .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                        .setText(R.id.tv_goods_sub_title, item.getSubtitle())
                        .setOnClickListener(R.id.rl_top_view, v -> {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            widgetsGoodsCommonsHelper.clickItem(item);
                        }).setOnClickListener(R.id.add, v -> {
                    /*WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    widgetsGoodsCommonsHelper.clickAddButtonIfLogin(item, storeIsRest, Long.parseLong(finalPromotionId));*/
                });


            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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
