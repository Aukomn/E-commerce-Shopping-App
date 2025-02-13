package cn.walmart.app.wemhome.provider;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.util.ArrayMap;
import android.view.View;

import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemmodel.event.BuriedPointEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemwidget.YJGLoadMoreView;
import cn.walmart.app.wemwidget.adapter.GoodsListItemAdapter;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 商品组件--瀑布流
 */
public class GoodsTwoClownProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    CmsHomeAdapter cmsHomeAdapter;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    //背景色
    String pageBgColor;
    private String TAG = this.getClass().getSimpleName();
    private List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表
    private RecyclerView recommendGoodsRV;
    private StaggeredGridLayoutManager layoutManager;
    //  商品列表adapter
    private GoodsListItemAdapter mGoodsListAdapter;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //  是否可以加载下一页商品数据
    private boolean canLoadMore;
    private long moduleId;
    private int mPosition;
    private String componentName = "商品推荐";


    public GoodsTwoClownProvider(BaseFragment mFragment, CmsHomeAdapter cmsHomeAdapter) {
        this.mFragment = mFragment;
        this.cmsHomeAdapter = cmsHomeAdapter;
        if (!EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().register(this);
        }
        RxJavaPlugins.setErrorHandler(new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                throwable.printStackTrace();//这里处理所有的Rxjava异常
            }
        });
    }

    //用来加载更多
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load() {
        if (isLastWidgets && canLoadMore) {
            getGoods(mhelper, String.valueOf(moduleId),null);
        }
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.GOODS_TWO_CLOWN;
    }

    @Override
    public int layout() {
        return R.layout.wem_provider_goods_two_clown;
    }

    //背景图
    String backgroundImg;
    private BaseViewHolderExt mhelper;

    @SuppressLint("NewApi")
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mhelper = helper;
        mPageNum = 1;
        canLoadMore = false;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        mPosition = position;
        componentName = templateVariableBean.getCustomName();
        pageBgColor = item.getModuleListBean().getPageBgColor();
        if (!TextUtils.isEmpty(pageBgColor) && pageBgColor.startsWith("#")){
            helper.getView(R.id.llView).setBackgroundColor(Color.parseColor(pageBgColor));
        }
        isLastWidgets = item.getIsLastWidgets();
        backgroundImg = templateVariableBean.getBackgroundImg();

        moduleId = module.getId();
        LogUtils.d(TAG, "moduleId==" + moduleId);
        if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
            getGoods(helper, String.valueOf(moduleId),templateVariableBean);
        }
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
        if (mCatList != null && !mCatList.isEmpty()) {
            getGoodsCount(mCatList);
        }
    }

    private String sequenceId = "";

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper, String moduleId,TemplateVariableBean temp) {
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> params = new ArrayMap<>();
        params.put("moduleId", moduleId);
        params.put("positioner", positioner);
        params.put("currentPage", mPageNum);
        params.put("itemsPerPage", PAGE_SIZE);
        params.put("preview", "0");
        if (mPageNum == 1) {
            params.put("sequenceId", "");
        } else {
            params.put("sequenceId", sequenceId);
        }
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getProductHome(params)
                    .map(new ResultCodeTransformFunction<>())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        mFragment.hideLoading();
                        if (result == null || result.getListObj() == null || result.getListObj().isEmpty()) {
                            if (!TextUtils.isEmpty(result.getSequenceId())){
                                sequenceId = result.getSequenceId();
                            }
                            canLoadMore = result.isHasMore();
                            if (mPageNum == 1 && mGoodsListAdapter != null) {
                                mGoodsListAdapter.setNewData(null);
                            }
                            if (canLoadMore){
                                mPageNum++;
                            }
                            return;
                        }
                        sequenceId = result.getSequenceId();
                        canLoadMore = result.isHasMore();
                        //获取价格再一起显示
                        getPriceStockList(helper, result.getListObj(),temp);
                    }, throwable -> {
                        if (mPageNum == 1 && mGoodsListAdapter != null) {
                            mGoodsListAdapter.setNewData(null);
                        }
                        mFragment.hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    //获取价格
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj,TemplateVariableBean temp) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getProductPrice(goodsId, SysGlobal.getAreaCode(), ShareInfo.getInstance().getPositioner())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
                        for (GoodModuleDataBean.ListObj obj : listObj) {//商品列表匹配价格
                            String id = obj.getMpId();
                            for (CategoryProductsPriceEntity entity : productsPrice) {
                                String id2 = String.valueOf(entity.getMpId());
                                if (id2.equals(id)) {
                                    obj.setHermesType(String.valueOf(entity.hermesType));
                                    double price = getRealPirce(entity.salePriceWithTax, String.valueOf(entity.memberPrice), String.valueOf(entity.hermesPrice));
                                    obj.setPrice(String.valueOf(price));
                                    obj.setOptionTagList(entity.optionTagList);
                                    obj.setCouponTagList(entity.couponTagList);
                                    obj.setStockNum("" + entity.stockNum);
                                    obj.setUnit(entity.unit);
                                    if (entity.strikeThroughPrice != null) {
                                        obj.setStrikeThroughPrice(String.valueOf(entity.strikeThroughPrice));
                                    }
                                    break;
                                }
                            }
                        }
                        GoodsTwoClownProvider.this.setMultiItem2(helper, listObj,temp);
                        GoodsTwoClownProvider.this.getGoodsCount(listObj);

                    }, throwable -> {
                        GoodsTwoClownProvider.this.setMultiItem2(helper, listObj,temp);
                        LogUtils.d(TAG, !StringUtil.isEmpty(throwable.getMessage()) ? throwable.getMessage() : "get getPriceStockList fail");
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @SuppressLint("CheckResult")
    private void getGoodsCount(List<GoodModuleDataBean.ListObj> listObj) {
        if (!AccountHelper.getInstance().isLogin()){
            return;
        }
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            GoodModuleDataBean.ListObj entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.getMpId());
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartDetail(1, 1, storePositions, ids.toString())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        if (result == null || result.getData() == null) {
                            LogUtils.d(TAG, "getGoodsCount empty");
                            return;
                        }
                        Map<String, Integer> cartCountMap = result.getData();
                        // 获取值的集合的迭代器
                        for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                            LogUtils.d(TAG, "getGoodsCount " + entry.getKey() + ":" + entry.getValue());
                        }

                        if (result.isSuccess() && !cartCountMap.isEmpty()) {
                            for (int i = 0; i < mCatList.size(); i++) {
                                GoodModuleDataBean.ListObj entity = mCatList.get(i);
                                String key = entity.getMpId();
                                if (cartCountMap.containsKey(key)) {
                                    if (cartCountMap.get(key) != null) {
                                        if (cartCountMap.get(key).intValue() != entity.getQuantityInCart()) {
                                            entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                            if (mGoodsListAdapter.getData().size()>i){
                                                mGoodsListAdapter.getData().get(i).setAddNum(cartCountMap.get(key).intValue());
                                                mGoodsListAdapter.notifyItemChanged(i);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }, throwable -> {
                        ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void setMultiItem2(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj,TemplateVariableBean temp){
        ArrayList<GoodsListItemBean> goodsList = new ArrayList();
        if (listObj != null){
            for (int i = 0; i< listObj.size(); i++){
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())){
                    bean.setId(Long.parseLong(data.getMpId()));
                }
                bean.setCode(data.getCode());
                bean.setFirstName(data.getMpName());
                bean.setSecondName(data.getSubtitle());
                if (data.getSellingPoints() != null && data.getSellingPoints().size()>0){
                    bean.setSellingPoints(data.getSellingPoints().get(0));
                }
                bean.setDeliveryType(data.getDeliveryType());
                String goodsUrl = "";
                if (!TextUtils.isEmpty(data.getUrl300x300())){
                    goodsUrl = data.getUrl300x300();
                }else if (!TextUtils.isEmpty(data.getUrl600x600())){
                    goodsUrl = data.getUrl600x600();
                }else if (!TextUtils.isEmpty(data.getUrl1300x1300())){
                    goodsUrl = data.getUrl1300x1300();
                }else {
                    goodsUrl = data.getPicUrl();
                }
                bean.setPictureUrl(goodsUrl);
                if (!TextUtils.isEmpty(data.getPrice())){
                    bean.setPrice(Double.parseDouble(data.getPrice()));
                }
                if (!TextUtils.isEmpty(data.getStrikeThroughPrice())){
                    bean.setStrikePrice(Double.parseDouble(data.getStrikeThroughPrice()));
                }
                if (!TextUtils.isEmpty(data.getStockNum())){
                    bean.setStockNum((int)Double.parseDouble(data.getStockNum()));
                }
                bean.setSpuId(data.getSpuId());
                bean.setSpuName(data.getSpuName());
                bean.setRecommendService(data.getRecommendService());
                bean.setMoreStyle(data.getSpuflag() == 1);
                bean.setShowNewCustomer("1400".equals(data.getHermesType()));
                bean.setGoodsUnit(data.getUnit());
                ArrayList<String> nameTags = new ArrayList<>();
                ArrayList<String> priceTags = new ArrayList<>();
                if (data.getScripts() != null){
                    for (GoodModuleDataBean.ListObj.ScriptBean script : data.getScripts()){
                        switch (script.getDisplayType()) {
                            case 1://左上
                                bean.setIconTL(script.getScriptIconUrl());
                                break;
                            case 2://右上
                                bean.setIconTR(script.getScriptIconUrl());
                                break;
                            case 4://价格前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    priceTags.add(script.getScriptIconUrl());
                                }
                                break;
                            case 3://名称前
                                if (!StringUtil.isEmpty(script.getScriptIconUrl())) {
                                    nameTags.add(script.getScriptIconUrl());
                                }
                                break;
                        }
                    }
                }
                bean.setPriceTags(priceTags);
                bean.setNameTags(nameTags);
                ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = new ArrayList<>();
                int count = 2;
                if (data.getCouponTagList() != null){
                    if (data.optionTagList != null && data.optionTagList.size() > 0){
                        count--;
                    }
                    for (CategoryProductsPriceEntity.CouponTag coupon : data.getCouponTagList()){
                        if (count > 0){
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            if (coupon.isInterestCard == 1){
                                option.setType(1);
                            }else {
                                option.setType(2);
                            }
                            option.setId(coupon.id);
                            option.setDesc(coupon.tagDesc);
                            option.setName(coupon.tagName);
                            couponList.add(option);
                            count -- ;
                        }else {
                            break;
                        }
                    }
                }
                if (data.optionTagList != null){
                    count = 2 - couponList.size();
                    for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList){
                        if (count > 0){
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            option.setType(3);
                            option.setId(optionTag.id);
                            option.setDesc(optionTag.tagDesc);
                            option.setName(optionTag.tagName);
                            couponList.add(option);
                            count++;
                        }else {
                            break;
                        }
                    }
                }
                bean.setGoodsCoupons(couponList);
                goodsList.add(bean);
            }
        }

        if (mGoodsListAdapter == null){
            mCatList.clear();
            mGoodsListAdapter = new GoodsListItemAdapter();
            if (temp != null){
                mGoodsListAdapter.setItemShowTabs(temp.isShowCorner(),temp.isShowHermesLabel(),temp.isShowLinePrice(),temp.getBuyButtonColor());
            }
            mGoodsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodsListItemBean bean = mGoodsListAdapter.getData().get(i);
                    if (view.getId() == R.id.llGoodsItemView){
                        addPoint("tap",i,bean);
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
                    }else if (view.getId() == R.id.ivAddBtn){
                        if (AccountHelper.getInstance().isLogin()) {
                            addPoint("add",i,bean);
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            int[] rlAddLocation = new int[2];
                            view.getLocationOnScreen(rlAddLocation);
                            widgetsGoodsCommonsHelper.addCartNew(String.valueOf(bean.getId()), rlAddLocation, bean.isShowNewCustomer() ?"1400":"",false);
                        } else {
                            // 暂时使用 Activity 跳转（Fragment）
                            final Activity activity = App.getInstance().getTopActivity();
                            //防止连点两次登录
                            if (activity instanceof LoginBaseActivity) {
                                return;
                            }
                            if (activity != null) {
                                activity.startActivity(new Intent(activity, LoginActivity.class));
                            }
                        }
                    }
                }
            });
        }
        if (recommendGoodsRV == null) {
            recommendGoodsRV = helper.getView(R.id.rvGoodsList);
            layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            recommendGoodsRV.setLayoutManager(layoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8, 0x00000000)
                );

            }
            recommendGoodsRV.setItemAnimator(null);
            mGoodsListAdapter.setLoadMoreView(new YJGLoadMoreView());
            mGoodsListAdapter.setEnableLoadMore(true);
            mGoodsListAdapter.setUpFetchEnable(true);
            recommendGoodsRV.setAdapter(mGoodsListAdapter);
        }
        Path path = new Path();
        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.HomeContainerFragment";
            path.referPageUrl="cn.walmart.app.wemhome.PlatformHomeFragment";
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.PlatformHomeFragment";
        }
        int[] location = new int[2];
        recommendGoodsRV.getLocationOnScreen(location);
        mGoodsListAdapter.setBuriedPointData(mPosition,componentName,-1,"", path,location[1] < ScreenUtils.getScreenHeight());
        if (mPageNum == 1) {
            mGoodsListAdapter.setNewData(goodsList);
            mCatList.clear();
        } else {
            int start = mGoodsListAdapter.getData().size();
            mGoodsListAdapter.addData(goodsList);
            mGoodsListAdapter.notifyItemRangeInserted(start, listObj.size());
        }
//        Log.d("===lastCmsTypeNum==",canLoadMore+"=="+mPageNum);
        View endView = helper.getView(R.id.load_more_load_end_view);
        mCatList.addAll(listObj);
        mGoodsListAdapter.setOnLoadMoreListener(() -> {
//            Log.d("===lastCmsTypeNum==",canLoadMore+"=="+mPageNum);

        });

        if (canLoadMore) {
            mPageNum++;
            mGoodsListAdapter.loadMoreEnd(true);
            endView.setVisibility(View.GONE);
        }else {
            mGoodsListAdapter.loadMoreEnd(true);
            if (isLastWidgets){
                endView.setVisibility(View.VISIBLE);
            }
        }

    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getWindowView(BuriedPointEvent event){
        if (event.pointType == 0){
            if (recommendGoodsRV != null && mGoodsListAdapter != null){
                int[] location = new int[2];
                recommendGoodsRV.getLocationOnScreen(location);
                if (location[1] < ScreenUtils.getScreenHeight()){
                    for (int i = 0; i<mGoodsListAdapter.getItemCount();i++){
                        View v = recommendGoodsRV.getLayoutManager().getChildAt(i);
                        if(v != null){
                            Rect r = new Rect();
                            v.getLocalVisibleRect(r);
                            if (!r.isEmpty()){
                                addPoint("view",i,mGoodsListAdapter.getData().get(i));
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 添加埋点--点击--推荐商品
     */
    private void addPoint(String type, int index, GoodsListItemBean bean){
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_recommend_goods);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_recommend_goods);
        paramExt.setComponent_index(mPosition+1);
        paramExt.setComponent_title(componentName);
        paramExt.setUpc(bean.getCode());
        paramExt.setUpc_name(bean.getFirstName());
        paramExt.setUpc_index((index+1)+"");
        int upcType = 1;//上架
        if (bean.getStockNum() == 0){
            upcType = 3;//售罄
        }else if (bean.getStockNum() < 0){
            upcType = 4;//超配
        }
        paramExt.setUpc_type(upcType);//售卖状态
        paramExt.setUpc_biztype(bean.getDeliveryType()+"");
        paramExt.setSpu_id(bean.getSpuId());
        paramExt.setSpu_name(bean.getSpuName());
        if (bean.getStrikePrice() > 0){
            paramExt.setOriginal_price(bean.getStrikePrice());
        }
        if (bean.getPrice() > 0){
            paramExt.setCurrent_price(bean.getPrice());
        }
        if (bean.getRecommendService() != null){
            RecommendService rs = new RecommendService();
            rs.setRequest_id(bean.getRecommendService().getRequestId());
            rs.setTrace_id(bean.getRecommendService().getTraceId());
            rs.setAlg_id(bean.getRecommendService().getAlgId());
            paramExt.setRecommend_service(rs);
        }

        String eventType = "";
        String eventName = "";
        if ("tap".equals(type)){
            eventType = "trigger_sku_component";
            eventName = "tap_sku_card";
        }else if ("add".equals(type)){
            eventType = "add_to_cart";
            eventName = "add_to_cart";
        }else {
            eventType = "expose_sku_component";
            eventName = "view_sku_card";
        }
        Path path = new Path();
        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.HomeContainerFragment";
            path.referPageUrl="cn.walmart.app.wemhome.PlatformHomeFragment";
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.PlatformHomeFragment";
            path.pageUrl = "cn.walmart.app.wemhome.PlatformHomeFragment";
        }
        BuriedPointUtil.getInstance().addPoint(eventType, eventName,
                paramExt,path);
    }

    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains("¥")) {
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf("¥"), price.indexOf("¥") + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf("."), price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }

    /**
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     *
     * @return 最终价格
     */
    private double getRealPirce(double salePriceWithTax, String memberPrice, String hermesPrice) {
        LogUtils.d(TAG, "salePriceWithTax memberPrice hermesPrice:" + salePriceWithTax + "," + memberPrice + "," + hermesPrice);
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)) {
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)) {
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if (memberPriceValue == -1 && hermesPriceValue == -1) {
            realPrice = salePriceWithTax;
        } else if (memberPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, hermesPriceValue);
        } else if (hermesPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, memberPriceValue);
        } else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        LogUtils.d(TAG, "realPrice==" + realPrice);
        return realPrice;
    }
}
