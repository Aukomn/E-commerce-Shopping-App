package cn.walmart.app.platform.home.provider;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class CustomerNewTryBuyProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter customerNewTryBuyViewAdapter;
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
    private String TAG = "CustomerNewTryBuyProvider";
    private List<CategoryProductEntity>  mCatList = new ArrayList<>(); //  商品列表

    public CustomerNewTryBuyProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
        EventBus.getDefault().register(this);
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            mPageNum++;
        }
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY;
    }

    @Override
    public int layout() {
        return R.layout.provider_widget_customer_new_try_list;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        isLastWidgets = item.getIsLastWidgets();
        this.helper = helper;
        mPageNum = 1;
        this.item =item;
        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_customer_new_try);
        if(customerNewTryBuyViewAdapter == null) {
            customerNewTryBuyViewAdapter = new CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter(null);
            recommendGoodsRV.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
            recommendGoodsRV.setAdapter(customerNewTryBuyViewAdapter);
        }
        getGoods(helper,item.getModuleListBean().getId()+"");
    }

    public class CustomerNewTryBuyViewAdapter extends BaseQuickAdapter<CategoryProductEntity, BaseViewHolderExt> {

        public CustomerNewTryBuyViewAdapter(@Nullable List<CategoryProductEntity> data) {
            super(R.layout.home_new_customer_adapter_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, CategoryProductEntity item) {
            int screenWidth = ScreenUtils.getScreenWidthNew();
            //  减去左右两边边距及itemDecepetion设置的间距
            int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
            ImageView imageView = holder.getView(R.id.iv_home_new_customer_shopping);
            if(null != item.picUrl && !"null".equals(item.picUrl)){
          /*      Glide.with(mFragment).asBitmap().load(item.picUrl).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = holder.getView(R.id.cv_new_customer_card);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = cardView.getWidth();
                            params.height = cardView.getHeight();
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, params.width, params.height);
                            imageView.setImageBitmap(resource);
                        }
                    }
                })*/;
                Glide.with(mFragment).asBitmap().load(item.picUrl).into(imageView);
            }
            TextView tv_goods_count = holder.getView(R.id.tv_goods_count);
            if(item.quantityInCart != null){
                if(item.quantityInCart > 0){
                    int count = item.quantityInCart;
                    if(count > 99){
                        tv_goods_count.setText("99+");
                        tv_goods_count.setVisibility(View.VISIBLE);
                    }else {

                        tv_goods_count.setText(String.valueOf(item.quantityInCart));
                        tv_goods_count.setVisibility(View.VISIBLE);
                    }
                }else {
                    tv_goods_count.setVisibility(View.GONE);
                }
            }
            double realPrice = 0;
            if(null != item.salePriceWithTax){
                if(0 != item.salePriceWithTax){
                    realPrice = item.salePriceWithTax;
                }
            }
            String mpName = "";
            if(null != item.mpName){
                if(!"".equals(item.mpName)){
                    mpName = item.mpName;
                }
            }
            String unit = "";
            if(null != item.unit){
                if(!"".equals(item.unit)){
                    unit = item.unit;
                }
            }
            holder .setText(R.id.tv_new_customer_go_shopping_real_price, getPrice("" + PriceUtils.zHuan2(realPrice)))
                    .setGone(R.id.tv_home_new_customer_address, !StringUtil.isEmpty(mpName))
                    .setText(R.id.tv_home_new_customer_address, "           "+mpName)
                    .setOnClickListener(R.id.ll_new_customer_item, v -> {
                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                widgetsGoodsCommonsHelper.clickItem(categoryProductEntityToListObj(item));
            }).setOnClickListener(R.id.iv_new_customer_add_shopping_to_cart, v -> {
                if (!AccountHelper.getInstance().isLogin()) {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                }else{
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    widgetsGoodsCommonsHelper.addCartNew(categoryProductEntityToListObj(item));
                }
            });
            TextView tvPrice2 = holder.getView(R.id.tv_new_customer_go_shopping_target_price);
            tvPrice2.setVisibility(View.VISIBLE);
            if(null != item.marketPrice){
                if(!"null".equals(item.marketPrice)){
                    holder.setTextFormatPriceStrickout2(R.id.tv_new_customer_go_shopping_target_price, PriceUtils.zHuan2(item.marketPrice) + "/" +unit);
                }else{
                    holder.getView(R.id.tv_new_customer_go_shopping_target_price).setVisibility(View.GONE);
                }
            }else{
                holder.getView(R.id.tv_new_customer_go_shopping_target_price).setVisibility(View.GONE);
            }
            tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }
    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (price.indexOf(".") == -1) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.length(), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.indexOf("."), 0);
        }
        return spanColor;
    }
    public Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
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
    private void getGoods(BaseViewHolderExt helper,String moduleId) {
        //默认深圳北站
        double longitude = 114.0295;
        double latitude = 22.609875;
        String areaCode = "440309";
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            longitude = latLng.longitude;
            latitude = latLng.latitude;
        }
        if (!StringUtil.isEmpty(SysGlobal.getAreaCode())) {
            areaCode = SysGlobal.getAreaCode();
        }
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "2410170000000004-1-0.174807,2410180000000029-2-0.174807,2410160000000308-3-7.603796";
        }
        longitude = 114.030865;
        latitude = 22.610815;
        areaCode = "440309";
        positioner = "2410170000000004-1-0.174807,2410180000000029-2-0.174807,2410160000000308-3-7.603796";

        RetrofitClient.getInstance().getNewApiService()
                .reviewSearch(1, 10, longitude, latitude, areaCode,0, 1, 10, positioner)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    if(result == null || result.productList == null || result.productList.isEmpty()){
                        if(customerNewTryBuyViewAdapter != null){
                            customerNewTryBuyViewAdapter.setNewData(null);
                        }
                        return;
                    }
                    //更新数据到适配器上
                    Map<String, Integer> cartCountMap = new HashMap<>();
                    // 获取值的集合的迭代器
                    for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                        LogUtils.d(TAG,"getGoodsCount "+entry.getKey()+":"+entry.getValue());
                    }
                    //获取价格再一起显示
                    getPriceStockList(result.productList);
                    customerNewTryBuyViewAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getGoodsCount(List<CategoryProductEntity> listObj){
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            CategoryProductEntity entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.mpId);
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result == null || result.getData() == null){
                        LogUtils.d(TAG,"getGoodsCount empty");
                        return;
                    }
                    Map<String, Integer> cartCountMap = result.getData();
                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (CategoryProductEntity entity : listObj) {
                            String key = entity.mpId + "";
                            if (cartCountMap.containsKey(key)) {
                                if(cartCountMap.get(key) != null){
                                    entity.quantityInCart = (cartCountMap.get(key).intValue());
                                }
                            }
                        }
                        customerNewTryBuyViewAdapter.setNewData(mCatList);
                        customerNewTryBuyViewAdapter.notifyDataSetChanged();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                });
    }

    //获取价格再一起显示
    public void getPriceStockList(List<CategoryProductEntity> listObj) {
        List<CategoryProductEntity> targetList = new ArrayList<>();
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (CategoryProductEntity obj : listObj) {
            goodsIdList.add(obj.mpId+"");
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
                        int i = 0;
                        for (CategoryProductEntity obj : listObj) {
                            targetList.add(i, choiceSaleAction(listObj,obj,result.getData(),i));
                            i++;
                        }
                    }
                    mCatList.clear();
                    mCatList.addAll(targetList);
                    customerNewTryBuyViewAdapter.setNewData(targetList);
                    customerNewTryBuyViewAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private CategoryProductEntity choiceSaleAction(List<CategoryProductEntity> targetList,CategoryProductEntity obj, List<PriceNewBean.Data> list,int targetNum){
        for(int i = 0 ; i < list.size(); i++){
            PriceNewBean.Data entity = list.get(i);
            if(entity != null){
                if(entity.getMpId() == obj.mpId){
                    obj.stockNum = (double)entity.getStockNum();
                    obj.salePriceWithTax = entity.getSalePriceWithTax();
                    obj.marketPrice = entity.getLivePrice();
                    obj.unit = entity.getUnit();
                    targetList.set(targetNum,obj);
                    Log.d(TAG,"stockNum:"+obj.stockNum+":price:"+obj.salePriceWithTax);
                }
            }
        }
        return obj;
    }
    private GoodModuleDataBean.ListObj categoryProductEntityToListObj(CategoryProductEntity entityParam){
        GoodModuleDataBean.ListObj listObj = new GoodModuleDataBean.ListObj();
        if(entityParam != null){
            listObj.setBrandId(!"null".equals(entityParam.brandId) && (null != entityParam.brandId)?entityParam.brandId+"":"");
            listObj.setBrandName(!"null".equals(entityParam.brandName) && (null != entityParam.brandName) ?entityParam.brandName:"");
            listObj.setCalculationUnit(!"null".equals(entityParam.unit) && (null != entityParam.unit)?entityParam.unit:"");
            listObj.setCategoryId(!"null".equals(entityParam.categoryId) && (null != entityParam.categoryId)?entityParam.categoryId:0);
            listObj.setCategoryName(!"null".equals(entityParam.categoryName) && (null != entityParam.categoryName) ?entityParam.categoryName:"");
            if(null != entityParam.scripts){
                if(null != entityParam.scripts.get(0)){
                    if("null".equals(entityParam.scripts.get(0).displayType)){
                        listObj.setChannel(entityParam.scripts.get(0).displayType.toString());
                    }
                }
            }
            listObj.setCode(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ? entityParam.code:"");
            listObj.setCompanyId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ? entityParam.merchantId:0);
            listObj.setContentType(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type+"":"");
            listObj.setCustomDesc(!"null".equals(entityParam.categoryName)
                    && null != entityParam.categoryName
                    ?entityParam.categoryName:"");
            listObj.setCustomName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setCustomPic(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl:"");
            listObj.setDataType(!"null".equals(entityParam.hermesPriceTag)
                    && null != entityParam.hermesPriceTag
                    ?entityParam.hermesPriceTag:"");
            listObj.setExist(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ? Boolean.parseBoolean(entityParam.code) :false);
            listObj.setFrontCategorySet(!"null".equals(entityParam.deliveryTags)
                    && null != entityParam.deliveryTags
                    ?entityParam.deliveryTags.toString():"");
            listObj.setH5DetailUrl(!"null".equals(entityParam.url60x60)
                    && null != entityParam.url60x60
                    ?entityParam.url60x60.toString():"");
            listObj.setIconTexts(!"null".equals(entityParam.brandName)
                    && null != entityParam.brandName
                    ?entityParam.brandName.toString():"");
            listObj.setIconUrls(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl.toString():"");
            listObj.setLackOfStock(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl.toString():"");
            listObj.setLinkUrl(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl.toString():"");
            listObj.setLiveStatus(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl.toString():"");
            ;
            listObj.setMarketPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ?entityParam.marketPrice+"":"");

            listObj.setMerchantId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId:0);

            listObj.setMerchantName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.picUrl.toString():"");

            listObj.setMpId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ?entityParam.mpId+"":"0");
            listObj.setModuleId(!"null".equals(entityParam.storeId)
                    && null != entityParam.storeId
                    ?entityParam.storeId+"":"0");
            listObj.setModuleId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"0");
            listObj.setMpCode(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");

            listObj.setMpName(!"null".equals(entityParam.mpName)
                    && null != entityParam.mpName
                    ?entityParam.mpName:"");
            listObj.setStoreName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setMpType(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type:0);
            listObj.setMpsId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setPcDetailUrl(!"null".equals(entityParam.url100x100)
                    && null != entityParam.url100x100
                    ?entityParam.url100x100:"");
            listObj.setPicUrl(!"null".equals(entityParam.url160x160)
                    && null != entityParam.url160x160
                    ?entityParam.url160x160:"");
            listObj.setPlayTime(!"null".equals(entityParam.merchantId+"")
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setPositiveRate(!"null".equals(entityParam.typeOfProduct)
                    && null != entityParam.typeOfProduct
                    ?entityParam.typeOfProduct:0);
            listObj.setPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ?entityParam.marketPrice+"":"");

            listObj.setProductId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ?entityParam.mpId+"":"");
            listObj.setProductOperateType(!"null".equals(entityParam.typeOfProduct)
                    && null != entityParam.typeOfProduct
                    ?entityParam.typeOfProduct+"":"");
            listObj.setMpsId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ?entityParam.mpId+"":"");
            listObj.setPromEndDate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setPromStartDate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");

            listObj.setPromType(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");

            listObj.setPromotionId(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setPromotionInfoExtVO(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setPromotionPrice(!"null".equals(entityParam.memberPrice)
                    && null != entityParam.memberPrice
                    ?entityParam.memberPrice+"":"");
            listObj.setPromotionType(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");

            listObj.setRate(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type:0);
            listObj.setRatingCount(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type:0);
            listObj.setRootCategoryId(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type+"":"");
            listObj.setRootCategoryName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setRootCategoryPictureUrl(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setRootCategorySort(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setSortValue(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setStandard(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setStatus(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type+"":"");
            listObj.setStockNum(!"null".equals(entityParam.stockNum)
                    && null != entityParam.stockNum
                    ?entityParam.stockNum+"":"0");
            listObj.setStoreId(!"null".equals(entityParam.storeId)
                    && null != entityParam.storeId
                    ?entityParam.storeId:0);
            listObj.setStoreName(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setLogoUrl(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setMerchantRate(!"null".equals(entityParam.merchantId)
                    && null != entityParam.merchantId
                    ?entityParam.merchantId+"":"");
            listObj.setThirdCode(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type+"":"");
            listObj.setVideoUrl(!"null".equals(entityParam.picUrl)
                    && null != entityParam.picUrl
                    ?entityParam.picUrl:"");
            listObj.setVolume4sale(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type+"":"");
            listObj.setTypeOfProduct(!"null".equals(entityParam.typeOfProduct)
                    && null != entityParam.typeOfProduct
                    ?entityParam.typeOfProduct:0);// 规格类型  0单规格  >0多规格
            listObj.setMpsId(!"null".equals(entityParam.mpId)
                    && null != entityParam.mpId
                    ?entityParam.mpId+"":"0");
            listObj.setExtField5(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            //是联盛团商品
            listObj.setIsLianSheng(!"null".equals(entityParam.spuFlag)
                    ? entityParam.spuFlag :false);
            //团长佣金
            listObj.setCaptainCommission(!"null".equals(entityParam.stockNum)
                    && null != entityParam.stockNum
                    ?entityParam.stockNum:0);
            //起送价
            listObj.setMinPrice(!"null".equals(entityParam.marketPrice)
                    && null != entityParam.marketPrice
                    ?entityParam.marketPrice:0);
            //店铺营业状态
            listObj.setCode(!"null".equals(entityParam.code)
                    && null != entityParam.code
                    ?entityParam.code:"");
            //为0就是普通模式，为1是进店模式
            listObj.setInStoreFlag(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type:0);
            //2:准时达
            listObj.setDeliveryType(!"null".equals(entityParam.type)
                    && null != entityParam.type
                    ?entityParam.type:0);
            //  已加车个数
            int quantityInCart = 0;
            if(null != entityParam.quantityInCart)
            {
                if(0 != entityParam.quantityInCart){
                    quantityInCart = entityParam.quantityInCart;
                }
            }
            listObj.setQuantityInCart(quantityInCart);
            //首页橱窗栏目
            listObj.setIndex(!"null".equals(entityParam.merchantName)
                    && null != entityParam.merchantName
                    ?entityParam.merchantName:"");
            listObj.setMinPrice(!"null".equals(entityParam.memberPrice)
                    && (null != entityParam.memberPrice)
                    ?entityParam.memberPrice:0);
        }
        return listObj;
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG,"首页商品列表: onCartNumberEvent2");
        if(mCatList != null  && !mCatList.isEmpty()){
            getGoodsCount(mCatList);
        }
    }
}
