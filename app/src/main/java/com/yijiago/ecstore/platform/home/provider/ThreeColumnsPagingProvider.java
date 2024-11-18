package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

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
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.GoodsDistanceBean;
import com.yijiago.ecstore.platform.home.bean.MinPurchaseQtyBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.home.widget.WidgetsGoodsCommonsHelper;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

//首页挂件--一行三列(分页)
public class ThreeColumnsPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    GoodsItemAdapter goodsItemAdapter;

    static final int PAGE_SIZE = 12;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    BaseViewHolderExt helper;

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

    public ThreeColumnsPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(){
        if(canLoadMore && isLastWidgets) {
            getGoods(false);
        }
        Log.v("asdasdasdas","load===========ThreeColumnsPagingProvider");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_GOODS_R1C3;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_three_columns;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.helper = helper;
        pageBgColor = item.getModuleListBean().getPageBgColor();
        isLastWidgets = item.getIsLastWidgets();
        mPageNum = 1;
        pageSize = item.getModuleListBean().getTemplateVariable().getDisplayNum();
        id = item.getModuleListBean().getId();
        displayNav = item.getModuleListBean().getTemplateVariable().getDisplayNav();
        displayBuyBtn = item.getModuleListBean().getTemplateVariable().getDisplayBuyBtn();
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if(goodsItemAdapter == null) {
            goodsItemAdapter = new GoodsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                        .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                        .showLastDivider(true)
                        .build());
            }
            recommendGoodsRV.setLayoutManager(new GridLayoutManager(mContext, 3));
            recommendGoodsRV.setAdapter(goodsItemAdapter);
        }

        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        getGoods(true);
        checkIsInStore();
    }

    //获取商品
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(boolean refreshCate) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }

        RetrofitClient.getInstance().getNewApiService()
                .getModuleCategoryIdDataPaging(id, categoryId, mPageNum,PAGE_SIZE, latitude, longitude)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //分类
                    if(refreshCate)setCategory(helper, result.getNavCategoryList());
                    //获取价格再一起显示
                    if(result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        getPriceStockList(helper, result.getListObj());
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

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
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
                    //还要调一下距离接口
                    //getDistanceList(goodsIdList, helper, listObj);
                    getListMpPurchaseByMpIds(goodsIdList, helper, listObj);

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
                    checkStoreTimes(helper, listObj);
                    //setMultiItem(helper, listObj);

                }, throwable -> {
                    checkStoreTimes(helper, listObj);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void checkStoreTimes(BaseViewHolderExt helper,List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> storeList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            storeList.add(obj.getStoreId()+"");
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
        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_category_filter, Color.parseColor(pageBgColor));
        }
        if (categoryList == null || categoryList.size() <= 0) {
            mCategoryFilterRV.setVisibility(View.GONE);
            return;
        }
        if (mCategoryFilterRV != null) {
            if (mCategoryFilterRV.getItemDecorationCount() == 0) {
                mCategoryFilterRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(mCategoryFilterRV.getContext())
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

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {

        if (mPageNum == 1) {
            goodsItemAdapter.setNewData(listObj);
        } else {
            goodsItemAdapter.addData(listObj);
        }

        if(listObj.size() == PAGE_SIZE && isLastWidgets){
            canLoadMore = true;
            mPageNum++;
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

    class GoodsItemAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
        public GoodsItemAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
            super(R.layout.fragment_widgets_goods_three_columns_item3, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
            TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
            try {
                String tag = item.getProductOperateType().getIconText();
                if(isInStoreFragment){
                    tv_recommend_goods_description.setText(item.getMpName());
                }else {
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, tag,
                            "#ffffff", item.getProductOperateType().getTextBgColor(), item.getMpName());
                }
                item.setCaptainCommission(item.getPlist().getCommissionAmount());
                //促销id
                String promotionId = "0";
                if (item.getPlist() != null && item.getPlist().getPromotionIcon() != null && !item.getPlist().getPromotionIcon().isEmpty()) {
                    for (PromotionIcon icon : item.getPlist().getPromotionIcon()) {
                        //联盛团商品（有分享赚金额）
                        if (icon.getPromotionType() == 2900) {
                            item.setIsLianSheng(true);
                            item.setCaptainCommission(icon.getCaptainCommission());
                            promotionId = icon.getPromotionId();
                        }
                    }
                }

                if(storeIsRest || !item.getIsOpen() || item.getPlist().getStockNum() <= 0){
                    helper.setImageResource(R.id.add,R.mipmap.add_cart_gray);
                }else {
                    helper.setImageResource(R.id.add,R.mipmap.add_cart);
                }

                if(item.getPlist().getStockNum() > 0){
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                }else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }

                boolean hasPrice2 = false;
                double price2 = 0;
                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    hasPrice2 = true;
                    price2 = item.getPlist().getOriginalPrice();
                    //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getOriginalPrice());
                }
                //服务类划线价
                if (item.getProductOperateType().getOperateType() == 3) {
                    if(!(item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                        if (item.getPlist().getMarketPrice() > 0 && item.getPlist().getMarketPrice() > item.getPlist().getAvailablePrice()) {
                            hasPrice2 = true;
                            price2 = item.getPlist().getMarketPrice();
                            //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getMarketPrice());
                        }
                    }
                }
                helper.setVisible(R.id.tv_price2,hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_price2, price2);

                /*ImageView iv_recommend_goods_fragment_image=helper.getView(R.id.iv_recommend_goods_fragment_image);
                TextView iv_recommend_goods_picture_button = helper.getView(R.id.iv_recommend_goods_picture_button);
                TextView sharePrice=helper.getView(R.id.tv_share_price);
                TextView tv_share_price=helper.getView(R.id.tv_share_price);
                if (item.getIsLianSheng()){
                    iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.liansheng_gorup_border_botton_new_three);
                    // iv_recommend_goods_fragment_image.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);
                    tv_share_price.setVisibility(View.VISIBLE);
                    //shareTitle.setText("团购价 ¥");
                    sharePrice.setText(PriceUtils.zHuan2(item.getPlist().getAvailablePrice()));

                } else {
                    iv_recommend_goods_picture_button.setVisibility(View.GONE);
                    iv_recommend_goods_fragment_image.setVisibility(View.GONE);
                    tv_share_price.setVisibility(View.GONE);
                }*/

                if(item.getGoodsDistance() != null){
                    helper.setGone(R.id.rl_indicator, item.getProductOperateType().getOperateType() == 3)
                            .setText(R.id.tv_indicator, "距离" + distanceFormat(item.getGoodsDistance().getDistance()));
                }


                String finalPromotionId = promotionId;
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())
                        .setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setGone(R.id.add, displayBuyBtn)
                        .setGone(R.id.ly_share_view, /*isTuanZhang && item.getIsLianSheng() && item.getCaptainCommission() > 0*/false)
                        .setText(R.id.tv_left, String.format("分享赚%s元", item.getCaptainCommission()))
                        .setGone(R.id.ly_share_view_new, isTuanZhang && item.getCaptainCommission() != 0)
                        .setText(R.id.tv_right_amount, "分享赚" + PriceUtils.zHuan2(item.getCaptainCommission()))
                        /*.setGone(R.id.rl_indicator, item.getProductOperateType().getOperateType() == 3)
                        .setText(R.id.tv_indicator, "距离" + distanceFormat(item.getGoodsDistance().getDistance()))*/
                        .setOnClickListener(R.id.ly_item, v -> {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            widgetsGoodsCommonsHelper.clickItem(item);
                        }).setOnClickListener(R.id.add, v -> {
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    widgetsGoodsCommonsHelper.clickAddButtonIfLogin(item,storeIsRest, Long.parseLong(finalPromotionId));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(16)), price.indexOf("¥") + 1, price.indexOf("."), 0);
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

    private void checkIsInStore() {
        ISupportFragment preFragment = mFragment.getPreFragment();
        if((mFragment instanceof HomeShopDetailsFragment)
                || (preFragment instanceof HomeShopDetailsFragment)
                || (mFragment instanceof ArrivalShopCmsFragment)
                || (preFragment instanceof ArrivalShopCmsFragment)){
            isInStoreFragment = true;
        }
        if(isInStoreFragment){
            String shopId = "";
            if(mFragment instanceof HomeShopDetailsFragment){
                shopId = ((HomeShopDetailsFragment)mFragment).getShopId();
            }
            if(preFragment instanceof HomeShopDetailsFragment){
                shopId = ((HomeShopDetailsFragment)preFragment).getShopId();
            }
            if(mFragment instanceof ArrivalShopCmsFragment){
                shopId = ((ArrivalShopCmsFragment)mFragment).getShopId();
            }
            if(preFragment instanceof ArrivalShopCmsFragment){
                shopId = ((ArrivalShopCmsFragment)preFragment).getShopId();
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
