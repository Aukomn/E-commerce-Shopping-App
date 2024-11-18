package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.GridLayoutManager;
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
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.StoreModuleDataBean;
import com.yijiago.ecstore.platform.home.bean.StorePromotionBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//首页挂件--矩形店铺(分页)
public class RectangleShopPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {

    private BaseFragment mFragment;
    ShopsItemAdapter shopsItemAdapter;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    BaseViewHolderExt helper;
    long id;

    //背景色
    String pageBgColor;

    public RectangleShopPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            bindShopList();
        }
        Log.v("asdasdasdas","load===========RectangleShopPagingProvider");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.RECTANGLE_SHOP;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_rectangle_shop;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        this.helper = helper;
        id = item.getModuleListBean().getId();
        isLastWidgets = item.getIsLastWidgets();
        mPageNum = 1;
        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if(shopsItemAdapter == null) {
            shopsItemAdapter = new ShopsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
                        .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_2))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setLayoutManager(new GridLayoutManager(mContext, 2));
            recommendGoodsRV.setAdapter(shopsItemAdapter);
        }

        int limit = item.getModuleListBean().getTemplateVariable().getShopDisplayNum();
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        if (!StringUtil.isEmpty(templateVariableBean.getShopFloorTitleColor())) {
            helper.setTextColor(R.id.shop_name, Color.parseColor(templateVariableBean.getShopFloorTitleColor()));
        }
        if (!StringUtil.isEmpty(templateVariableBean.getShopFloorBgColor())) {
            helper.setBackgroundColor(R.id.recent_bg, Color.parseColor(module.getTemplateVariable().getShopFloorBgColor()));
        }
        try {
            helper.loadImage(R.id.shop_icon, mContext, templateVariableBean.getShopFloorIcon())
                    .setText(R.id.shop_name, templateVariableBean.getShopFloorTitle());
            if(StringUtil.isEmpty(templateVariableBean.getShopFloorIcon()) && StringUtil.isEmpty(templateVariableBean.getShopFloorTitle())){
                helper.setGone(R.id.ly_pre_sale_info,false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.load_end_view, Color.parseColor(pageBgColor));
        }

        bindShopList();
    }

    private void bindShopList() {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }

        RetrofitClient.getInstance().getNewApiService()
                .cmsModuleStore(id, mPageNum, PAGE_SIZE, latitude, longitude)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();

                    //调用促销标签
                    if(result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        queryStorePromotionTagsMap(helper, result.getListObj());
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

        if (mPageNum == 1) {
            shopsItemAdapter.setNewData(listObj);
        } else {
            shopsItemAdapter.addData(listObj);
        }

        if(listObj.size() == PAGE_SIZE && isLastWidgets){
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

    class ShopsItemAdapter extends BaseQuickAdapter<StoreModuleDataBean.ListObj, BaseViewHolderExt> {
        public ShopsItemAdapter(@Nullable List<StoreModuleDataBean.ListObj> data) {
            super(R.layout.fragment_new_home_rectangle_shop_item, data);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, StoreModuleDataBean.ListObj item) {
            //促销标签
            RecyclerView recyclerView = helper.getView(R.id.rv_coupons);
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

                ImageView iv_recommend_goods_state2 = helper.getView(R.id.iv_recommend_goods_state2);
                ImageLoaderUtil.displayRoundImage(iv_recommend_goods_state2, item.getLogoUrl(), 10);

                String storeSign = item.getStoreSign() != null ? item.getStoreSign() : "https://image.yijiago.com/fe/35/5a/90c15f7c9207ec607f32e2b3f32ae088ca418047.jpg";

                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, storeSign)
                        //.loadImage(R.id.iv_recommend_goods_state2, mContext, item.getLogoUrl())
                        .setText(R.id.tv_recommend_goods_description, item.getStoreName())
                        .setOnClickListener(R.id.ly_item, v -> {
                            int shopType = item.getProductOperateType().getOperateType();
                            //"operateType": 0,//商家经营类型  0到家商家，1实物类商家，2跨境购商家，3服务类商家
                            switch (shopType) {
                                case 0:
                                    if(item.getInStoreFlag() == 0){
                                        mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId())));
                                    }else if(item.getInStoreFlag() == 1){
                                        mFragment.start(ArrivalShopCmsFragment.getInstance(item.getMerchantId(),item.getStoreId()));
                                    }
                                    break;
                                case 1:
                                case 2:
                                    mFragment.start(GlobalShopFragment.newInstance(String.valueOf(item.getStoreId())));
                                    break;
                                case 3:
                                    mFragment.start(NewServiceShopDetailFragment.getInstance(String.valueOf(item.getStoreId())));
                                    break;
                            }
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}