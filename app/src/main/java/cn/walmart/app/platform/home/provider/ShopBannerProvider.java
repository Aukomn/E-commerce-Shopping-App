package cn.walmart.app.platform.home.provider;


import android.graphics.Color;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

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
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.StoreModuleDataBean;
import cn.walmart.app.platform.home.bean.StorePromotionBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.search.adapter.CouponViewAdapter;
import cn.walmart.app.utils.ImageLoaderUtil;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//首页挂件--店铺轮播
public class ShopBannerProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    //模板id
    long moduleId;

    //是否有店招图
    boolean shopPicture;

    //楼层背景颜色
    String shopFloorBgColor;
    //楼层图标
    String shopFloorIcon;
    //楼层标题
    String shopFloorTitle;
    //楼层颜色
    String shopFloorTitleColor;
    //是否显示店铺评分
    boolean shopScore;

    //背景色
    String pageBgColor;

    BannerItemAdapter mBannerAdapter;

    public ShopBannerProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.SHOP_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_banner_grass_jelly_shop;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        pageBgColor = item.getModuleListBean().getPageBgColor();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        moduleId = module.getId();
        shopPicture = templateVariableBean.getShopPicture();
        shopScore = templateVariableBean.getShopScore();

        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.ly_item, Color.parseColor(pageBgColor));
        }

        Banner mBannerLy = helper.getView(R.id.ly_banner);

        mBannerAdapter = new BannerItemAdapter(null);
        mBannerLy.setVisibility(View.VISIBLE);
        mBannerLy.setIndicator(new CircleIndicator(mContext));
        mBannerLy.setAdapter(mBannerAdapter);

        bindShopList(helper, templateVariableBean);
    }

    private void bindShopList(BaseViewHolderExt helper, TemplateVariableBean templateVariableBean) {

        shopFloorBgColor = templateVariableBean.getShopFloorBgColor();
        shopFloorIcon = templateVariableBean.getShopFloorIcon();
        shopFloorTitle = templateVariableBean.getShopFloorTitle();
        shopFloorTitleColor = templateVariableBean.getShopFloorTitleColor();
        LinearLayout ly_shop_floor = helper.getView(R.id.ly_shop_floor);
        try {
            if (!StringUtil.isEmpty(shopFloorBgColor)) {
                ly_shop_floor.setBackgroundColor(Color.parseColor(shopFloorBgColor));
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
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean noTitle = StringUtil.isEmpty(shopFloorIcon) && StringUtil.isEmpty(shopFloorTitle);
        helper.setGone(R.id.ly_shop_floor,!noTitle);


        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        int limit = templateVariableBean.getShopDisplayNum();
        RetrofitClient.getInstance().getNewApiService()
                .cmsModuleStore(moduleId, 1, 99, latitude, longitude)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();

                    List<StoreModuleDataBean.ListObj> listObj = result.getListObj();
                    if(listObj != null && !listObj.isEmpty()){
                        //调用促销标签
                        if(limit < listObj.size()){
                            queryStorePromotionTagsMap(helper, listObj.subList(0,limit));
                        }else {
                            queryStorePromotionTagsMap(helper, listObj);
                        }
                    }else {
                        mBannerAdapter.setDatas(null);
                        mBannerAdapter.notifyDataSetChanged();
                    }

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取促销标签
    public void queryStorePromotionTagsMap(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj) {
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
                    setMultiItem(helper, listObj);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(BaseViewHolderExt helper, List<StoreModuleDataBean.ListObj> listObj) {
        mBannerAdapter.setDatas(listObj);
        mBannerAdapter.notifyDataSetChanged();
    }

    class BannerItemAdapter extends BannerAdapter<StoreModuleDataBean.ListObj, BaseViewHolderExt> {

        public BannerItemAdapter(List<StoreModuleDataBean.ListObj> datas) {
            super(datas);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.provider_widgets_banner_grass_jelly_shop_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        public void onBindView(BaseViewHolderExt holder, StoreModuleDataBean.ListObj data, int position, int size) {

            String storeSign = data.getStoreSign() != null ? data.getStoreSign() : "https://image.yijiago.com/fe/35/5a/90c15f7c9207ec607f32e2b3f32ae088ca418047.jpg";

            if (!StringUtil.isEmpty(storeSign) && shopPicture) {
                holder.loadImage(R.id.iv_recommend_goods_picture, mContext, storeSign);
            }
            if (!StringUtil.isEmpty(data.getLogoUrl())) {
                ImageView iv_recommend_goods_state2 = holder.getView(R.id.iv_recommend_goods_state2);
                ImageLoaderUtil.displayRoundImage(iv_recommend_goods_state2, data.getLogoUrl(), 10);
            }

            RecyclerView recyclerView;
            if (shopPicture) {
                recyclerView = holder.getView(R.id.rv_coupons_style1);
                holder.setTextColor(R.id.shop_name,Color.parseColor("#FFFFFF"));
            } else {
                recyclerView = holder.getView(R.id.rv_coupons_style2);
                holder.setTextColor(R.id.shop_name,Color.parseColor("#000000"));
            }

            if (data.getPromotionIconList() != null && !data.getPromotionIconList().isEmpty()) {
                List<PromotionIcon> tempList = new ArrayList<>();
                //表格视图 只取一个
                for (PromotionIcon icon : data.getPromotionIconList()) {
                    if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                        tempList.add(icon);
                    }
                }
                if (tempList.size() > 0) {
                    recyclerView.setVisibility(View.VISIBLE);
                    CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                    recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                    recyclerView.setAdapter(adapter);
                } else {
                    recyclerView.setVisibility(View.GONE);
                }
            } else {
                recyclerView.setVisibility(View.INVISIBLE);
            }

            try {
                if(!StringUtil.isEmpty(data.getMonthSalesOrderNum())){
                    int monthSalesOrderNum = Integer.parseInt(data.getMonthSalesOrderNum());
                    holder.setText(R.id.month_sales_num, "月售 "+(/*monthSalesOrderNum < 100 ? "小于100" : */monthSalesOrderNum));
                }else {
                    holder.setText(R.id.month_sales_num, "月售 小于100");
                }
                holder.setText(R.id.shop_name, data.getStoreName())
                        .setText(R.id.ping_fen, " " + data.getRating())
                        .setGone(R.id.ping_fen, shopScore)
                        .setGone(R.id.icon, shopScore)
                        .setGone(R.id.ly_shop_info, !shopPicture)
                        .setGone(R.id.rv_coupons_style1, shopPicture)
                        .setGone(R.id.rv_coupons_style2, !shopPicture)
                        .setOnClickListener(R.id.rl_title, v -> {
                            if(data.getInStoreFlag() == 0){
                                mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(data.getStoreId())));
                            }else if(data.getInStoreFlag() == 1){
                                mFragment.start(ArrivalShopCmsFragment.getInstance(data.getMerchantId(),data.getStoreId()));
                            }
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }


            final RecyclerView recommendGoodsRV = holder.getView(R.id.rv_recommendation_goods_item);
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
            getGoods(moduleId, data.getStoreId(),goodsItemAdapter);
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
                .getModuleCategoryIdDataForStore(moduleId, storeId, 3, latitude, longitude,"1","-1")
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    //获取价格再一起显示
                    if(result == null || result.getListObj() == null){
                        goodsItemAdapter.setNewData(null);
                    }else {
                        getPriceStockList(result, goodsItemAdapter);
                    }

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
            super(R.layout.fragment_new_home_grass_jelly_shop_item, data);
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
//                            mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                            GoodsDetailActivity.startActivity(mFragment.getContext(), String.valueOf(item.getMpId()));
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
}
