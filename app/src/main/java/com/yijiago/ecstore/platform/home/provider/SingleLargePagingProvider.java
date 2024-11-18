package com.yijiago.ecstore.platform.home.provider;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.study.xuan.library.widget.EasyTextView;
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
import com.yijiago.ecstore.utils.ImageLoaderUtil;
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

//首页挂件--单行大图(分页)
public class SingleLargePagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    GoodsItemAdapter goodsItemAdapter;

    static final int PAGE_SIZE = 5;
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
    //评价显示
    private boolean displayEvaluate;
    //是否是团长
    boolean isTuanZhang;

    boolean isInStoreFragment;//是否在店铺页
    boolean storeIsRest;//在店铺页时是否休息

    //背景色
    String pageBgColor;

    public SingleLargePagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(){
        if(canLoadMore && isLastWidgets) {
            getGoods();
        }
        Log.v("asdasdasdas","load============SingleLargePagingProvider");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.SINGLE_LARGE;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_single_pic;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        this.helper = helper;
        isLastWidgets = item.getIsLastWidgets();
        mPageNum = 1;
        pageSize = item.getModuleListBean().getTemplateVariable().getDisplayNum();
        id = item.getModuleListBean().getId();
        displayNav = item.getModuleListBean().getTemplateVariable().getDisplayNav();
        displayBuyBtn = item.getModuleListBean().getTemplateVariable().getDisplayBuyBtn();
        displayEvaluate = item.getModuleListBean().getTemplateVariable().getDisplayEvaluate();
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }





        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.ly_item, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }
        if(goodsItemAdapter == null) {
            goodsItemAdapter = new GoodsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_12))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setAdapter(goodsItemAdapter);
        }

        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        getGoods();
        checkIsInStore();
    }

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods() {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getModuleCategoryIdDataPaging(id, categoryId, mPageNum,PAGE_SIZE, latitude, longitude)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //分类
                    setCategory(helper, result.getNavCategoryList());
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
                    getGoods();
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
            super(R.layout.provider_widgets_single_pic_big, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
            try {
                //促销标签
                RecyclerView recyclerView = helper.getView(R.id.rv_coupons);
                //促销id
                String promotionId = "0";
                if (item.getPlist() != null && item.getPlist().getPromotionIcon() != null && !item.getPlist().getPromotionIcon().isEmpty()) {
                    List<PromotionIcon> tempList = new ArrayList<>();
                    //表格视图 只取一个
                    for (PromotionIcon icon : item.getPlist().getPromotionIcon()) {
                        if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                            tempList.add(icon);
                        }
                        //联盛团商品（有分享赚金额）
                        if (icon.getPromotionType() == 2900) {
                            item.setIsLianSheng(true);
                            item.setCaptainCommission(icon.getCaptainCommission());
                            promotionId = icon.getPromotionId();

                            if(icon.getCaptainCommission() > 0){
                                item.getPlist().setCommissionAmount(icon.getCaptainCommission());
                            }
                            if(icon.getSelfCommission() > 0){
                                item.getPlist().setSelfCommissionAmount(icon.getSelfCommission());
                            }
                        }
                    }
                    if (tempList.size() > 0) {
                        recyclerView.setVisibility(View.VISIBLE);
                        CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                        recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                        recyclerView.setAdapter(adapter);
                    } else {
                        recyclerView.setVisibility(View.GONE);
                    }
                } else {
                    recyclerView.setVisibility(View.GONE);
                }

                TextView tv_recommend_goods_description = helper.getView(R.id.tv_goods_description);

                String tag = item.getProductOperateType().getIconText();

                if(isInStoreFragment){
                    tv_recommend_goods_description.setText(item.getMpName());
                }else {
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, tag,
                            "#ffffff", item.getProductOperateType().getTextBgColor(), item.getMpName());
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
                helper.setGone(R.id.tv_price2,hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_price2, price2);

                helper.getView(R.id.tv_surplus).setVisibility(displayEvaluate ? View.INVISIBLE : View.INVISIBLE);

                EasyTextView tv_rush_purchase = helper.getView(R.id.tv_rush_purchase);
                if(storeIsRest || !item.getIsOpen() || item.getPlist().getStockNum() <= 0){
                    tv_rush_purchase.setSolid(ContextCompat.getColor(mContext, R.color.color_999999));
                }else {
                    tv_rush_purchase.setSolid(ContextCompat.getColor(mContext, R.color.card_red_color));
                }

                if(item.getPlist().getStockNum() > 0){
                    helper.setGone(R.id.tv_failure_state_bg, false);
                    helper.setGone(R.id.tv_failure_state, false);
                    tv_rush_purchase.setText("立即抢购");
                }else {
                    helper.setGone(R.id.tv_failure_state_bg, true);
                    helper.setGone(R.id.tv_failure_state, true);
                    tv_rush_purchase.setText("已售完");
                }

                int itemWidth = ScreenUtils.getScreenWidth();
                ImageView imageView = helper.getView(R.id.iv_goods_picture);

                TextView iv_recommend_goods_picture_button = helper.getView(R.id.iv_recommend_goods_picture_button);
                FrameLayout iv_recommend_goods_fragment = helper.getView(R.id.iv_recommend_goods_fragment);
                TextView shareTitle = helper.getView(R.id.tv_share_title);
                TextView sharePrice = helper.getView(R.id.tv_share_price);
                LinearLayout share_price_linear = helper.getView(R.id.tv_share_linear);


                RoundedCorners roundedCorners = new RoundedCorners(12);//圆角为5
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                Glide.with(mFragment).asBitmap().apply(options).load(item.getPicUrl()).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = helper.getView(R.id.cv_sing_large_bg);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            params.height = itemWidth * height / width;
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, itemWidth, params.height);
                            imageView.setImageBitmap(resource);
                        }
                    }
                });



                ImageView iv_recommend_goods_fragment_image=helper.getView(R.id.iv_recommend_goods_fragment_image);
                if (/*item.getIsLianSheng()*/false) {
                    iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);
                    share_price_linear.setBackgroundResource(R.mipmap.liansheng_gorup_border_botton_new_big);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    share_price_linear.setVisibility(View.GONE);
                    //shareTitle.setText("团购价 ¥");
                    sharePrice.setText(PriceUtils.zHuan2(item.getPlist().getAvailablePrice()));

                }else {
                    iv_recommend_goods_fragment.setBackgroundResource(R.color.transparent);
                    iv_recommend_goods_picture_button.setVisibility(View.GONE);
                    iv_recommend_goods_fragment_image.setVisibility(View.GONE);
                    share_price_linear.setVisibility(View.GONE);
                }




                //                    else if(){
//
//                        iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.seconds_kill_border_botton);
//                        iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
//                        iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
//                        share_price_linear.setVisibility(View.VISIBLE);
//                        shareTitle.setText("秒杀价 ¥");
//                        sharePrice.setText(StringUtil.getPrice(item.getPlist().getAvailablePrice()));
//
//
//                    }

                LinearLayout ly_share_view_big_all=helper.getView(R.id.ly_share_view_big_all);
                LinearLayout ly_share_view_big_right=helper.getView(R.id.ly_share_view_big_right);
                LinearLayout ly_share_view_big_left=helper.getView(R.id.ly_share_view_big_left);
                if(item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() > 0 && isTuanZhang){
                    ly_share_view_big_all.setVisibility(View.VISIBLE);
                    ly_share_view_big_right.setVisibility(View.GONE);
                    ly_share_view_big_left.setVisibility(View.GONE);
                    helper.setText(R.id.tv_big_all_right, ""+item.getPlist().getCommissionAmount());
                    helper.setText(R.id.tv_big_all_left, ""+item.getPlist().getSelfCommissionAmount());
                } else if(item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() == 0 && isTuanZhang){
                    ly_share_view_big_all.setVisibility(View.GONE);
                    ly_share_view_big_right.setVisibility(View.GONE);
                    ly_share_view_big_left.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_big_left, ""+item.getPlist().getCommissionAmount());
                } else if(item.getPlist().getCommissionAmount() == 0 && item.getPlist().getSelfCommissionAmount() > 0 && isTuanZhang){
                    ly_share_view_big_all.setVisibility(View.GONE);
                    ly_share_view_big_right.setVisibility(View.VISIBLE);
                    ly_share_view_big_left.setVisibility(View.GONE);
                    helper.setText(R.id.tv_big_right, ""+item.getPlist().getSelfCommissionAmount());
                } else {
                    ly_share_view_big_all.setVisibility(View.GONE);
                    ly_share_view_big_right.setVisibility(View.GONE);
                    ly_share_view_big_left.setVisibility(View.GONE);
                }


                String finalPromotionId = promotionId;
                helper/*.loadImage(R.id.iv_goods_picture, mContext, item.getPicUrl())*/
                        .setText(R.id.tv_price, getPrice("¥" + PriceUtils.zHuan2(item.getPlist().getAvailablePrice())))
                        /*.setGone(R.id.ly_share_view, isTuanZhang && item.getIsLianSheng() && item.getCaptainCommission() > 0)
                        .setText(R.id.tv_left, "分享赚" + PriceUtils.zHuan2(item.getCaptainCommission())+"元")
                        .setGone(R.id.tv_share_new, isTuanZhang && !item.getIsLianSheng() && item.getPlist().getCommissionAmount() != 0)
                        .setText(R.id.tv_share_new, "分享赚" + PriceUtils.zHuan2(item.getPlist().getCommissionAmount())+"元")*/
                        .setGone(R.id.tv_rush_purchase, displayBuyBtn)
                        .setGone(R.id.rl_indicator, item.getProductOperateType().getOperateType() == 3)
                        .setText(R.id.tv_indicator, "距离" + distanceFormat(item.getGoodsDistance().getDistance()))
                        .setText(R.id.tv_surplus, item.getRatingCount() == 0 ?
                                "暂无评论" : String.format("评论%s条", item.getRatingCount()))
                        .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                        .setText(R.id.tv_goods_sub_title, item.getSubtitle())
                        .setOnClickListener(R.id.ly_item, v -> {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            widgetsGoodsCommonsHelper.clickItem(item);
                        })
                        .setOnClickListener(R.id.tv_rush_purchase, v -> {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            widgetsGoodsCommonsHelper.clickAddButtonIfLogin(item, storeIsRest, Long.parseLong(finalPromotionId));
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(24)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(24)), price.indexOf("¥") + 1, price.length(), 0);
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

}