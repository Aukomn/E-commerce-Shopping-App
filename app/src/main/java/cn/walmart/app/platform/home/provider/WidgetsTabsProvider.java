package cn.walmart.app.platform.home.provider;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.util.ArrayMap;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.MultipleItemRvAdapter;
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
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.o2ohome.shopdetails.adapter.AllKindsTabAdapter;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TabsBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.CenterSmoothScroller;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//首页挂件--页签
public class WidgetsTabsProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    //页签里当前选择的挂件
    int tabCurrentWidgets;

    CmsHomeAdapter cmsHomeAdapter;
    ShopListPagingProvider shopListProvider;
    TwoColumnsPagingProvider twoColumnsPagingProvider;
    NearbyShopsPagingProvider nearbyShopsPagingProvider;
    RectangleShopPagingProvider rectangleShopPagingProvider;
    ThreeColumnsPagingProvider threeColumnsPagingProvider;
    SingleSmallPagingProvider singleSmallPagingProvider;
    SingleLargePagingProvider singleLargePagingProvider;
    LianShengGroupPagingProvider lianShengGroupPagingProvider;
    CustomerNewTryBuyProvider customerNewTryBuyProvider;
    CmsTabHomeAdapter cmsTabHomeAdapter;



    //页签挂件id
    long tabId;

    //cms页面类型
    private int cmsPageType;

    //是否是最后一个挂件
    private boolean isLastWidgets;

    //背景色
    String pageBgColor;
    private RecyclerView rvAllKindsTab;  //  tab列表recyclerView
    private AllKindsTabAdapter mAllKindsAdapter;
    private String TAG = this.getClass().getSimpleName();
    private RecyclerView mGoodsRV;
    private List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表

    //  商品列表adapter
    private BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> mGoodsAdapter;
    private RecyclerView recommendGoodsRV;

    private StaggeredGridLayoutManager layoutManager;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //  是否可以加载下一页商品数据
    private boolean canLoadMore;
    private int curTabPos;  //  当前选中tab位置

    public WidgetsTabsProvider(BaseFragment mFragment, CmsHomeAdapter cmsHomeAdapter) {
        this.mFragment = mFragment;
        this.cmsHomeAdapter = cmsHomeAdapter;
        EventBus.getDefault().register(this);
        RxJavaPlugins.setErrorHandler(new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                throwable.printStackTrace();//这里处理所有的Rxjava异常
            }
        });
    }

    //用来加载更多
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(){
        if (canLoadMore) {
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG,"moduleId=="+moduleId);
            getGoods(mhelper, String.valueOf(moduleId),false);
        }
        switch (tabCurrentWidgets) {
            case CmsHomeAdapter.ITEM_GOODS_R1C2:
                if(twoColumnsPagingProvider != null){
                    twoColumnsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.SHOP_LIST:
                if(shopListProvider != null){
                    shopListProvider.load();
                }
                break;
            /*case CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY:
                if(customerNewTryBuyProvider != null){
                    customerNewTryBuyProvider.load();
                }
                break;*/
            case CmsHomeAdapter.NEAR_SHOPS:
                Log.v("asdasdasdas","22222load==========NearbyShopsPagingProvider");
                if(nearbyShopsPagingProvider != null){
                    nearbyShopsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.RECTANGLE_SHOP:
                if(rectangleShopPagingProvider != null){
                    rectangleShopPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.ITEM_GOODS_R1C3:
                if(threeColumnsPagingProvider != null){
                    threeColumnsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.SINGLE_SMALL:
                if(singleSmallPagingProvider != null){
                    singleSmallPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.SINGLE_LARGE:
                if(singleLargePagingProvider != null){
                    singleLargePagingProvider.load();
                }
                break;
            case CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING:
                if(lianShengGroupPagingProvider != null){
                    lianShengGroupPagingProvider.load();
                }
                break;
        }
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_TABS;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_tabs;
    }

    List<TabsBean> tabs;
    TemplateVariableBean templateVariableBean;
    //主标题默认  背景颜色，字体颜色
    /*DefaultColorBean defaultColorBean;
    //主标题选中  背景颜色，字体颜色
    ActiveColorBean activeColorBean;
    //副标题默认  背景颜色，字体颜色
    SubDefaultColorBean subDefaultColorBean;
    //副标题选中  背景颜色，自提颜色
    SubActiveColorBean subActiveColorBean;*/
    //背景图
    String backgroundImg;
    List<ThreeColumnsTitle> allCate = new ArrayList<>();  //  用于渲染UI的页签数据list
    //页签rv
    RecyclerView mCategoryFilterRV;
    //页签内容展示样式
    int tabStyle;
    TabAdapterStyle2 mAdapter;  //  tab页签对应adapter

    private BaseViewHolderExt mhelper;

    @SuppressLint("NewApi")
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mhelper = helper;
        curTabPos = 0;
        mPageNum = 1;
        canLoadMore = false;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        pageBgColor = item.getModuleListBean().getPageBgColor();
        pageBgColor = "#F3F5F6";
        tabId = module.getId();
        cmsPageType = item.getCmsPageType();
        isLastWidgets = item.getIsLastWidgets();
        tabs = module.getTemplateVariable().getTabs();
        templateVariableBean = module.getTemplateVariable();
        /*defaultColorBean = templateVariableBean.getDefaultColor();
        //activeColorBean = templateVariableBean.getActiveColor();
        subDefaultColorBean = templateVariableBean.getSubDefaultColor();
        subActiveColorBean = templateVariableBean.getSubActiveColor();*/
        backgroundImg = templateVariableBean.getBackgroundImg();
        //默认选中的tab项
        int defaultTab = templateVariableBean.getDefaultTab();
        //页签内容展示样式
        tabStyle = 0;
        if (templateVariableBean.getTabMode() == 1) {
            tabStyle = 0;//分页面
        } else if (templateVariableBean.getTabMode() == 2 && templateVariableBean.getTabInteractive() == 1) {
            tabStyle = 1;//同页面-标签模块
        } else if (templateVariableBean.getTabMode() == 2 && templateVariableBean.getTabInteractive() == 2) {
            tabStyle = 2;//同页面-锚点定位
        } else if (templateVariableBean.getTabMode() == 3) {
            tabStyle = 3;//tab切换
        }

        //内容-推荐商品rv
//        mGoodsRV = helper.getView(R.id.rv_recommendation_goods);
//        if(cmsTabHomeAdapter == null){
            //  替换掉原来的adapter
//            cmsTabHomeAdapter = new CmsTabHomeAdapter(mFragment);
//            mGoodsRV.setAdapter(cmsTabHomeAdapter);
//        }
        //页签rv 首页商品列表tab
        mCategoryFilterRV = helper.getView(R.id.rv_category_filter);
        FrameLayout ll_tab_bg = helper.getView(R.id.ll_tab_bg);
        if(!StringUtil.isEmpty(pageBgColor)) {
            ll_tab_bg.setBackgroundColor(Color.parseColor(pageBgColor));
        }
        //先固定两个样式参数调试
        tabStyle = 3;
        templateVariableBean.setTabStyle("style2");
        if (tabs != null && tabs.size() > 0) {
            if ("style1".equals(templateVariableBean.getTabStyle())) {
                allCate.clear();
                for (int i = 0; i < tabs.size(); i++) {
                    allCate.add(new ThreeColumnsTitle(tabs.get(i).getTitle(), "", i == defaultTab));
                }

                int finalTabStyle1 = tabStyle;
                final BaseQuickAdapter mTabAdapter = new BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt>(
                        R.layout.fragment_platform_home_tab, allCate) {
                    @Override
                    protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle cate) {
                        try {
                            helper.setText(R.id.tv_category_name, cate.getTitle())
                                    /*.setTextColor(R.id.tv_category_name, *//*cate.getCheck() ?
                                            Color.parseColor(activeColorBean.getActiveFontColor())
                                            : *//*Color.parseColor(defaultColorBean.getFontColor()))*/
                                    .setChecked(R.id.tv_category_name, cate.getCheck())
                                    .setGone(R.id.yueya, cate.getCheck())
                                    .setOnClickListener(R.id.tv_category_name, v -> {
                                        refreshThreeColumns(cate);
                                    });

                            ImageView yueya = helper.getView(R.id.yueya);
                            //yueya.setColorFilter(Color.parseColor(activeColorBean.getActiveFontColor()));
                            TextView tv_category_name = helper.getView(R.id.tv_category_name);
                            tv_category_name.setTextSize(cate.getCheck() ? 15 : 14);
                            TextPaint tp = tv_category_name.getPaint();
                            if (cate.getCheck()) {
                                tp.setFakeBoldText(true);
                            } else {
                                tp.setFakeBoldText(false);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        if (!StringUtil.isEmpty(backgroundImg)) {
                            Glide.with(mFragment).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                    Drawable drawable = new BitmapDrawable(resource);
                                    mCategoryFilterRV.setBackground(drawable);
                                }
                            });
                        } else {
                            /*if (!StringUtil.isEmpty(defaultColorBean.getBgColor())) {
                                mCategoryFilterRV.setBackgroundColor(Color.parseColor(defaultColorBean.getBgColor()));
                            }*/
                        }

                    }

                    private void refreshThreeColumns(ThreeColumnsTitle cate) {
                        if (allCate!=null&&allCate.size()>0){
                            for (int i = 0; i < allCate.size(); i++) {
                                final ThreeColumnsTitle cateInfo = allCate.get(i);
                                String title = cateInfo.getTitle();
                                if (cate.getTitle().equals(title)) {
                                    cateInfo.setCheck(true);
                                    switch (finalTabStyle1) {
                                        case 0:
                                            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                                            widgetsSkipHelper.skipFragment(tabs.get(i).getLink());
                                            break;
                                        case 1:
                                        case 3:
                                            final List<PlatformPageMultiItem> multiItems = transformDataForProvider(tabs.get(i).getModules());
                                            //if (multiItems != null) {
//                                            cmsTabHomeAdapter.setNewData(multiItems);
                                            //}
                                            break;
                                        case 2:
                                            List<ReleasePageBean.ModuleListBean> moduleList = tabs.get(i).getModules();
                                            if (moduleList != null && moduleList.size() > 0) {
                                                long id = moduleList.get(0).getId();
                                                cmsHomeAdapter.toPosition(tabId, id);
                                            }
                                            break;
                                    }
                                } else {
                                    cateInfo.setCheck(false);
                                }
                            }
                            notifyDataSetChanged();
                        }
                    }

                };
                mCategoryFilterRV.setAdapter(mTabAdapter);
            }
            if ("style2".equals(templateVariableBean.getTabStyle())) {
                if (mCategoryFilterRV.getItemDecorationCount() == 0) {
                    mCategoryFilterRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(mContext)
                            .colorResId(R.color.color_transparent)
                            .sizeResId(R.dimen.dp_3)
                            .build());
                }
                allCate.clear();
                for (int i = 0; i < tabs.size(); i++) {
                    ThreeColumnsTitle threeColumnsTitle = new ThreeColumnsTitle(tabs.get(i).getTitle(), tabs.get(i).getSubtitle(), i == defaultTab);
                    threeColumnsTitle.setPic(tabs.get(i).getPic());
                    allCate.add(threeColumnsTitle);
                }
                mAdapter = new TabAdapterStyle2(allCate);
                mCategoryFilterRV.setAdapter(mAdapter);
//                mCategoryFilterRV.setBackgroundColor(mContext.getResources().getColor(R.color.color_f5f5f5));
            }

            //当tabStyle == 1 || tabStyle == 3时，默认放第一个tab的数据
//            if (tabStyle == 1 || tabStyle == 3) {
//                final List<PlatformPageMultiItem> multiItems = transformDataForProvider(tabs.get(defaultTab < tabs.size()?defaultTab:0).getModules());
//                cmsTabHomeAdapter.setNewData(multiItems);
//            }

        }
        //  右边箭头点击 展开tab事件处理
        ImageView ivTabRow = helper.getView(R.id.iv_tab_arrow);
        RelativeLayout rlAllKindsTab = helper.getView(R.id.layout_all_kinds);
        ImageView ivTabClose = helper.getView(R.id.iv_close);
        rvAllKindsTab = helper.getView(R.id.rv_all_tabs);
        rvAllKindsTab.setLayoutManager(new GridLayoutManager(mContext, 3));
        ivTabRow.setOnClickListener(v ->
                {
                    EventBus.getDefault().post(new TabSelectEvent(this,TabSelectEvent.EVENT_SHOW_TAB_WINDOW,allCate));
//                    rlAllKindsTab.setVisibility(View.VISIBLE);
                    /*Toast.makeText(ivTabRow.getContext(), "箭头上下测试",Toast.LENGTH_SHORT).show();*/
                }

        );
        ivTabClose.setOnClickListener(v -> rlAllKindsTab.setVisibility(View.GONE));
        mAllKindsAdapter = new AllKindsTabAdapter(allCate);
        rvAllKindsTab.setAdapter(mAllKindsAdapter);
        mAllKindsAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            LogUtils.d(TAG,"pos=="+i);
            switchTab(i);
            ThreeColumnsTitle threeColumnsTitle = allCate.get(i);
            refreshThreeColumns(threeColumnsTitle);
            mAllKindsAdapter.notifyDataSetChanged();
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG,"moduleId=="+moduleId);
            getGoods(helper,String.valueOf(moduleId),true);
        });

        long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
        LogUtils.d(TAG,"moduleId=="+moduleId);
        getGoods(helper,String.valueOf(moduleId),true);
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG,"首页商品列表: onCartNumberEvent");
        if(mCatList != null  && !mCatList.isEmpty()){
            getGoodsCount(mCatList);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onShowAllKindTabsWindow(TabSelectEvent event) {
        if(event.getType() == TabSelectEvent.EVENT_TYPE_CHANGED){
            if(curTabPos == event.getPos()){
                return;
            }
            switchTab(event.getPos());
            refreshThreeColumns(allCate.get(event.getPos()));
        }
    }

    //  首页 tab标签 adapter
    public class TabAdapterStyle2 extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt>{
        public TabAdapterStyle2(@Nullable List<ThreeColumnsTitle> data) {
            super(R.layout.fragment_new_home_goods_two_columns_item, data);
        }
        @SuppressLint("NotifyDataSetChanged")
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle cate) {

            try {
                ImageView tabIcon = helper.getView(R.id.iv_tab_icon);
                TextView tvTitle = helper.getView(R.id.tv_category_title);
                if(StringUtil.isEmpty(cate.getPic())){
                    tabIcon.setVisibility(View.GONE);
                    tvTitle.setVisibility(View.VISIBLE);
                }else {
                    tabIcon.setVisibility(View.VISIBLE);
                    Glide.with(mContext).load(cate.getPic()).into(tabIcon);
                    tvTitle.setVisibility(View.GONE);
                }

                helper.setText(R.id.tv_category_title, cate.getTitle())
                        .setText(R.id.tv_category_name, cate.getName())
                        .setChecked(R.id.tv_category_name, cate.getCheck())
                        .addOnClickListener(R.id.ly_cate)
                        /*.setTextColor(R.id.tv_category_name, cate.getCheck() ?
                                Color.parseColor(subActiveColorBean.getActiveSubFontColor())
                                : Color.parseColor(subDefaultColorBean.getSubFontColor()))
                        .setTextColor(R.id.tv_category_title, *//*cate.getCheck() ?
                                Color.parseColor(activeColorBean.getActiveFontColor())
                                : *//*Color.parseColor(defaultColorBean.getFontColor()))*/
                        .setOnClickListener(R.id.ly_cate, v -> {
                            refreshThreeColumns(cate);
                            if(mAllKindsAdapter != null){
                                mAllKindsAdapter.notifyDataSetChanged();

                            }
                        });

                RelativeLayout ly_cate = helper.getView(R.id.ly_cate);
                ImageView ivSelectFire = helper.getView(R.id.iv_select_fire);
                if (cate.getCheck()) {
                    LogUtils.d(TAG,cate.getTitle()+" is checked");
                    tvTitle.setTextSize(16);
                    tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    ivSelectFire.setVisibility(View.VISIBLE);
                } else {
                    LogUtils.d(TAG,cate.getTitle()+" is unchecked");
                    ivSelectFire.setVisibility(View.INVISIBLE);
                    tvTitle.setTextSize(14);
                    tvTitle.setTypeface(Typeface.DEFAULT);
                }
                ly_cate.setGravity(Gravity.CENTER_VERTICAL);

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!StringUtil.isEmpty(backgroundImg)) {
                Glide.with(mFragment).asBitmap().load(backgroundImg).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Drawable drawable = new BitmapDrawable(resource);
                        mCategoryFilterRV.setBackground(drawable);
                    }
                });
            } else {
                /*if (!StringUtil.isEmpty(defaultColorBean.getBgColor())) {
                    mCategoryFilterRV.setBackgroundColor(Color.parseColor(defaultColorBean.getBgColor()));
                }*/
            }
        }
    }

    /**
     *
     * @param cate 点击的tab 的信息
     */
    //  刷新页签 tab数据
    @SuppressLint("NewApi")
    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        if (allCate!=null && allCate.size()>0){
            for (int i = 0; i < allCate.size(); i++) {
                final ThreeColumnsTitle cateInfo = allCate.get(i);
                String title = cateInfo.getTitle();
                if (cate.getTitle().equals(title)) {
                    cmsHomeAdapter.setDefaultTab(i);
                    cateInfo.setCheck(true);
                    if(mAllKindsAdapter != null){
                        mAllKindsAdapter.notifyDataSetChanged();
                    }
                    switchTab(i);
                    long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
                    LogUtils.d(TAG,"moduleId=="+moduleId);
                    getGoods(mhelper,String.valueOf(moduleId),true);
                    EventBus.getDefault().post(new TabSelectEvent(this,TabSelectEvent.EVENT_TYPE_CHANGED,curTabPos));
                    switch (tabStyle) {
                        case 0:
                            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                            widgetsSkipHelper.skipFragment(tabs.get(i).getLink());
                            break;
                        case 1:
                        case 3:
//                            final List<PlatformPageMultiItem> multiItems = transformDataForProvider(tabs.get(i).getModules());
                            //if (multiItems != null) {
//                            cmsTabHomeAdapter.setNewData(multiItems);
                            //}
                            break;
                        case 2:
                            List<ReleasePageBean.ModuleListBean> moduleList = tabs.get(i).getModules();
                            if (moduleList != null && moduleList.size() > 0) {
                                long id = moduleList.get(0).getId();
                                cmsHomeAdapter.toPosition(tabId, id);
                            }
                            break;
                    }
                } else {
                    cateInfo.setCheck(false);
                }
            }
            mAdapter.notifyDataSetChanged();
        }
    }

    // 切换tab 重置数据
    private void switchTab(int index){
        curTabPos = index;
        mPageNum = 1;
        canLoadMore = false;
        smoothScrollToPos(index);
    }

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper,String moduleId,boolean refreshCate) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 31.245267;
        double longitude = 121.523335;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
        }
        String positioner = ShareInfo.getInstance().getPositioner();

        Map<String, Object> params = new ArrayMap<>();
        params.put("moduleId", moduleId);
        params.put("positioner", positioner);
//        params.put("pageType", 1);
//        params.put("areaCode", SysGlobal.getAreaCode());
//        params.put("longitude", longitude);
//        params.put("latitude", latitude);
        params.put("currentPage", mPageNum);
        params.put("itemsPerPage", PAGE_SIZE);
        if(mPageNum > 1){
            params.put("sequenceId", 0);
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
                        if(result == null || result.getListObj() == null || result.getListObj().isEmpty()){
                            canLoadMore = false;
//                        helper.setGone(R.id.load_tips, false);
                            if(mPageNum == 1 && mGoodsAdapter != null){
                                mGoodsAdapter.setNewData(null);
                            }
                            return;
                        }
                        canLoadMore = result.isHasMore();
                        //分类
//                    if(refreshCate) setCategory(helper, result.getNavCategoryList());
                        //获取价格再一起显示
                        getPriceStockList(helper, result.getListObj());
                    }, throwable -> {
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
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .pricestockNew(goodsId, SysGlobal.getAreaCode(), "1", "7",
                            "3", "1","1",ShareInfo.getInstance().getPositioner())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(new Consumer<PriceNewBean>() {
                        @Override
                        public void accept(PriceNewBean result) throws Exception {
                            if (result != null && result.getData() != null) {
                                for (GoodModuleDataBean.ListObj obj : listObj) {
                                    for (PriceNewBean.Data plist : result.getData()) {
                                        if (obj.getMpId().equals(plist.getMpId() + "")) {
                                            obj.setPricedData(plist);
                                        }
                                    }
                                }
                            } else {
                                LogUtils.d(TAG, "getPriceStockList error or null");
                            }
                            WidgetsTabsProvider.this.setMultiItem(helper, listObj);
                            WidgetsTabsProvider.this.getGoodsCount(listObj);

                        }

                    }, new Consumer<Throwable>() {
                        @Override
                        public void accept(Throwable throwable) throws Exception {
                            WidgetsTabsProvider.this.setMultiItem(helper, listObj);
                            LogUtils.d(TAG, !StringUtil.isEmpty(throwable.getMessage())?throwable.getMessage():"get getPriceStockList fail");
                            //getListMpPurchaseByMpIds(goodsIdList, helper, listObj, total);
//                            Timber.e(throwable, throwable.getMessage());
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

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
        try {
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
                        // 获取值的集合的迭代器
                        for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                            LogUtils.d(TAG,"getGoodsCount "+entry.getKey()+":"+entry.getValue());
                        }

                        if (result.isSuccess() && !cartCountMap.isEmpty()) {
                            for (int i = 0; i < mCatList.size(); i++) {
                                GoodModuleDataBean.ListObj entity =  mCatList.get(i);
                                String key = entity.getMpId();
                                if (cartCountMap.containsKey(key)) {
                                    if(cartCountMap.get(key) != null){
                                        entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                        mGoodsAdapter.notifyItemChanged(i);
                                    }
                                }
                            }
                        }
                    }, throwable -> {
                        ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                    });
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        if(listObj == null) return;
        helper.setGone(R.id.rv_recommendation_goods, !listObj.isEmpty());
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }

        if(mGoodsAdapter == null){
            mGoodsAdapter = new BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt>(
                    R.layout.item_tabs_recommond_goods, listObj) {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
                    boolean hasGoodsNameTag = false;
                    //  减去左右两边边距及itemDecepetion设置的间距
//                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
//                    LogUtils.d(TAG,"homepage CardView itemWidth=="+itemWidth);
                    int screenWidth = ScreenUtils.getScreenWidthNew();
                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
                    try {
                        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                        Glide.with(mFragment).asBitmap().load(item.getPicUrl())
                                .placeholder(R.drawable.image_product_placeholder).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                int width = resource.getWidth();
                                int height = resource.getHeight();
                                CardView cardView = helper.getView(R.id.card);
                                if (cardView != null) {
                                    ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                    params.width = itemWidth;
                                    params.height =(int)(((float)itemWidth) / width * height);
                                    cardView.setLayoutParams(params);
                                    resource = zoomImg(resource, params.width, params.height);
                                    Glide.with(imageView).load(resource).into(imageView);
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

                        if(item.getPricedData().getCouponTagList() != null && !item.getPricedData().getCouponTagList().isEmpty()){
                            PriceNewBean.Data.CouponTag couponTAGItem = item.getPricedData().getCouponTagList().get(0);
                            if(couponTAGItem.getType()== 3500 || couponTAGItem.getType()== 4600){//  4600和3500是优惠券
                                if(couponTAGItem.getIsInterestCard() == 1){  //  省钱卡优惠券
                                    helper.setGone(R.id.ll_coupon_save,true);
                                    helper.setGone(R.id.ll_coupon_common,false);
                                    helper.setText(R.id.tv_coupon_save_discout_info,couponTAGItem.getTagDesc());
                                }else {  //  普通优惠券
                                    helper.setGone(R.id.ll_coupon_common,true);
                                    helper.setGone(R.id.ll_coupon_save,false);
                                    helper.setText(R.id.tv_coupon_common_discout_info,couponTAGItem.getTagDesc());
                                }
                            } else {  // 其余促销券
                                helper.setGone(R.id.ll_coupon_common,true);
                                helper.setGone(R.id.ll_coupon_save,false);
                                helper.setGone(R.id.tv_coupon_common_pre_tag,false);
                                helper.setText(R.id.tv_coupon_common_discout_info,couponTAGItem.getTagDesc());
                            }
                        }else {
                            helper.setGone(R.id.ll_coupon_save,false);
                            helper.setGone(R.id.ll_coupon_common,false);
                        }

                        //  先清除缓存图片
                        helper.getView(R.id.left_top_icon).setVisibility(View.GONE);
                        helper.getView(R.id.right_top_icon).setVisibility(View.GONE);
//                        helper.getView(R.id.tv_recommend_goods_description).setVisibility(View.GONE);
//                        helper.getView(R.id.iv_icon_price).setVisibility(View.GONE);

                        // scipt 角标图片
                        List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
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
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivRightTop);
                                        ivRightTop.setVisibility(View.VISIBLE);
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
                                                        BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                                        drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
                                                        CenteredImageSpan centeredImageSpan = new CenteredImageSpan(drawable);
                                                        spannableString1.append(" ");  // 添加一个空格占位，便于图片显示位置调整
                                                        spannableString1.setSpan(centeredImageSpan, spannableString1.length() - 1, spannableString1.length(), 0);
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
//                        helper.setGone(R.id.icon, false);
//                        helper.setGone(R.id.ping_fen,false);
                        ImageView ivAdd = helper.getView(R.id.add);
//                        item.getPricedData().setStockNum(0);
                        if (item.getPricedData().getStockNum() > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.view_bg_sold_out, false);
//                            helper.setGone(R.id.tv_failure_state_bg, false);
                            helper.getView(R.id.add).setEnabled(true);
                            Glide.with(mContext).load(R.mipmap.add_cart).into(ivAdd);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.view_bg_sold_out, true);
//                            helper.setGone(R.id.tv_failure_state_bg, true);
                            helper.getView(R.id.add).setEnabled(false);
                            Glide.with(mContext).load(R.mipmap.add_cart_gray).into(ivAdd);
                        }
                        //  计算出展示价格
                        double realPrice = getRealPirce(item.getPricedData().getSalePriceWithTax(),item.getPricedData().getMemberPrice(),
                                item.getPricedData().getHermesPrice());
                        TextView tvPrice2 = helper.getView(R.id.tv_price2);
                        if(!StringUtil.isEmpty(item.getPricedData().getStrikeThroughPrice())){
                            tvPrice2.setVisibility(View.VISIBLE);
                            helper.setTextFormatPriceStrickout2(R.id.tv_price2, item.getPricedData().getStrikeThroughPrice());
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
                                    widgetsGoodsCommonsHelper.clickItem(item.getMpId());
                                }).setOnClickListener(R.id.add, v -> {
                                    if(AccountHelper.getInstance().isLogin()){
                                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                        int[]rlAddLocation=new int[2];
                                        helper.getView(R.id.add).getLocationOnScreen(rlAddLocation);
                                        widgetsGoodsCommonsHelper.addCartInHomeTabs(item, rlAddLocation);
                                    }else {
                                        // 暂时使用 Activity 跳转（Fragment）
                                        final Activity activity = App.getInstance().getTopActivity();
                                        //防止连点两次登录
                                        if (activity instanceof LoginBaseActivity) {
                                            return ;
                                        }
                                        if (activity != null) {
                                            activity.startActivity(new Intent(activity, LoginActivity.class));
                                        }
                                    }

                                });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
        }else {
            if (mPageNum == 1) {
                mGoodsAdapter.setNewData(listObj);
                mCatList.clear();
            } else {
                int start = mGoodsAdapter.getData().size();
                mGoodsAdapter.addData(listObj);
                mGoodsAdapter.notifyItemRangeInserted(start,listObj.size());
            }
            mCatList.addAll(listObj);
//            mGoodsAdapter.setNewData(listObj);
        }

        if(canLoadMore){
            mPageNum++;
        }
//        if (listObj.size() >= PAGE_SIZE) {
//            canLoadMore = true;
//            mPageNum++;
//        } else {
//            canLoadMore = false;
//        }

        if(recommendGoodsRV == null){
            recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
            layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            recommendGoodsRV.setLayoutManager(layoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                // 创建并添加ItemDecoration来设置间距
//                int spacing = DisplayUtil.dip2px(mContext,8);  // 间距大小，可根据实际需求调整
//                boolean includeEdge = true;  // 是否包含边缘间距，按需选择
//                recommendGoodsRV.addItemDecoration(new StaggeredGridSpacingItemDecoration(2, spacing, includeEdge));

//                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
//                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
//                        .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_8))
//                        .showLastDivider(false)
//                        .build());

                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8,0x00000000)
                );

            }
            recommendGoodsRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);
                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                        // 当列表正在滚动（用户正在拖动）时，暂停图片加载
                        Glide.with(mContext).pauseRequests();
                    } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        // 当列表停止滚动时，恢复图片加载
                        Glide.with(mContext).resumeRequests();
                    }
                }
            });
            recommendGoodsRV.setAdapter(mGoodsAdapter);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains("¥")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf("¥") ,price.indexOf("¥")+1 , Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf(".") , price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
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
        //  设置宽高同等比例拉伸或缩放
        matrix.postScale(scaleWidth, scaleWidth);
//        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

    private List<PlatformPageMultiItem> transformDataForProvider(List<ReleasePageBean.ModuleListBean> moduleList) {
        if (moduleList == null || moduleList.size() == 0) {
            return null;
        }
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();
        String lastCmsType = moduleList.get(moduleList.size() -1).getTemplateCode();
        for (ReleasePageBean.ModuleListBean module : moduleList) {
            if(!StringUtil.isEmpty(pageBgColor)) {
                module.setPageBgColor(pageBgColor);
            }
            final String widgets_type = module.getTemplateCode();
            if ("slider".equals(widgets_type)) { // banner
                if (module.getTemplateVariable().getPictureList() != null
                        && module.getTemplateVariable().getPictureList().size() != 0
                        && !"".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())) {
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BANNER, module));
                }

                //bindBanner2(mHeaderLy, module);
            } else if ("channel".equals(widgets_type)) {// 功能导航
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_FUNC_BANNER, module));
            } else if ("bulletin".equals(widgets_type)) {// 跑马灯消息
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BULLETIN, module));
            } else if ("title".equals(widgets_type)) {// 标题挂件
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TITLE, module));
            } else if ("video".equals(widgets_type)) {// 视频挂件
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_VIDEO, module));
            } else if ("h5-multipic".equals(widgets_type)) {// 单列多图
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_MULTI_PIC, module));
            } else if ("cube".equals(widgets_type)) {// 魔方
                final int type = module.getTemplateVariable().getLayout();
                Log.v("acc22", "type==" + type);
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_CDATA_0 + type, module));
            } else if ("slide-show".equals(widgets_type)) {//单行多图
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_SLIDE_SHOW, module));
            } else if ("img-map".equals(widgets_type)) {//热图
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_HEAT_MAP, module));
            } else if ("goods-r1c3".equals(widgets_type)) {//一行三列商品
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "goods-r1c3".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.ITEM_GOODS_R1C3;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("shop-r1cn".equals(widgets_type)) {//单行滚动店铺
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_SHOP, module));
            } else if ("shop-r1c2".equals(widgets_type)) {//矩形店铺
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "shop-r1c2".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.RECTANGLE_SHOP;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("shop-r1c1s".equals(widgets_type)) {//店铺列表
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "shop-r1c1s".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.SHOP_LIST;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("count-down".equals(widgets_type)) {//倒计时
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.COUNT_DOWN, module));
            } else if ("goods-r1cn".equals(widgets_type)) {//单行滚动商品
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_GOODS, module));
            } else if ("goods-r1c1b".equals(widgets_type)) {//单行大图
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "goods-r1c1b".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.SINGLE_LARGE;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("goods-r1c1s".equals(widgets_type)) {//单行小图
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "goods-r1c1s".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.SINGLE_SMALL;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("multi-coupons".equals(widgets_type)) {//优惠劵
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
            } else if ("groupon".equals(widgets_type)) {//联盛团
                PlatformPageMultiItem platformPageMultiItem;
                if(isLastWidgets && "groupon".equals(lastCmsType)){
                    platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING, module);
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING;
                } else {
                    platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP, module);
                    platformPageMultiItem.setIsLastWidgets(false);
                }
                multiItems.add(platformPageMultiItem);
            } else if ("goods".equals(widgets_type)) {//一行两列商品
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "goods".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.ITEM_GOODS_R1C2;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("goods-recommend".equals(widgets_type)) {//一行两列商品
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "goods".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.ITEM_GOODS_R1C2;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("seckill".equals(widgets_type)) {//秒杀
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SEC_KILL, module));
            } else if ("tabs".equals(widgets_type)) {//页签
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TABS, module));
            } else if ("shop-single-carousel".equals(widgets_type)) {//店铺轮播
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SHOP_BANNER, module));
            } else if ("spacing".equals(widgets_type)) {//辅助空白
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.BLANK_SPACE, module));
            } else if ("shop-recommend".equals(widgets_type)) {//附近商店
                PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.NEAR_SHOPS, module, cmsPageType);
                //首先要满足页签是最后一个，再去判断里面的是不是最后一个
                if(isLastWidgets && "shop-recommend".equals(lastCmsType)){
                    platformPageMultiItem.setIsLastWidgets(true);
                    tabCurrentWidgets = CmsHomeAdapter.NEAR_SHOPS;
                }
                multiItems.add(platformPageMultiItem);
            } else if ("rich-text".equals(widgets_type)) {//富文本
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
            } else if("goods".equals(widgets_type)){//新人尝鲜价
                /*multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY,module));*/
            }
            /*else {
                //默认
                multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DEFAULT_TYPE, module));
            }*/
        }

        return multiItems;
    }

    public class CmsTabHomeAdapter extends MultipleItemRvAdapter<PlatformPageMultiItem, BaseViewHolderExt> {

        private BaseFragment mFragment;

        public CmsTabHomeAdapter(BaseFragment mFragment) {
            super(null);
            this.mFragment = mFragment;
            finishInitialize();
        }

        @Override
        protected int getViewType(PlatformPageMultiItem platformPageMultiItem) {
            int type = platformPageMultiItem.getItemType();
            return type;
        }

        @Override
        public void registerItemProvider() {
            //首页banner
            mProviderDelegate.registerProvider(new BannerProvider(mFragment));
            //跑马灯消息
            mProviderDelegate.registerProvider(new BulletinProvider(mFragment));
            //功能导航
            mProviderDelegate.registerProvider(new FuncBannerProvider(mFragment));
            //热图
            mProviderDelegate.registerProvider(new HeatMapProvider(mFragment));
            //单列多图
            mProviderDelegate.registerProvider(new MultiPicProvider(mFragment));
            //标题挂件---更多》》
            mProviderDelegate.registerProvider(new TitleProvider(mFragment));
            //视频
            mProviderDelegate.registerProvider(new VideoProvider());
            //单行多图
            mProviderDelegate.registerProvider(new SlideProvider(mFragment));
            //一行三列
            threeColumnsPagingProvider = new ThreeColumnsPagingProvider(mFragment);
            mProviderDelegate.registerProvider(threeColumnsPagingProvider);
            //魔方0
            mProviderDelegate.registerProvider(new Cdata0Provider(mFragment));
            //魔方1
            mProviderDelegate.registerProvider(new Cdata1Provider(mFragment));
            //魔方2
            mProviderDelegate.registerProvider(new Cdata2Provider(mFragment));
            //魔方3
            mProviderDelegate.registerProvider(new Cdata3Provider(mFragment));
            //魔方4
            mProviderDelegate.registerProvider(new Cdata4Provider(mFragment));
            //魔方5
            mProviderDelegate.registerProvider(new Cdata5Provider(mFragment));
            //魔方6
            mProviderDelegate.registerProvider(new Cdata6Provider(mFragment));
            //魔方7
            mProviderDelegate.registerProvider(new Cdata7Provider(mFragment));
            //魔方8
            mProviderDelegate.registerProvider(new Cdata8Provider(mFragment));
            //魔方9
            mProviderDelegate.registerProvider(new Cdata9Provider(mFragment));
            //魔方10
            mProviderDelegate.registerProvider(new Cdata10Provider(mFragment));
            //单行滚动店铺
            mProviderDelegate.registerProvider(new SingleRollingShopProvider(mFragment));
            //矩形店铺
            rectangleShopPagingProvider = new RectangleShopPagingProvider(mFragment);
            mProviderDelegate.registerProvider(rectangleShopPagingProvider);
            //店铺列表
            shopListProvider = new ShopListPagingProvider(mFragment);
            mProviderDelegate.registerProvider(shopListProvider);
            //倒计时
            mProviderDelegate.registerProvider(new CountDownProvider(mFragment));
            //单行滚动商品
            mProviderDelegate.registerProvider(new SingleRollingGoodProvider(mFragment));
            //单行大图
            singleLargePagingProvider = new SingleLargePagingProvider(mFragment);
            mProviderDelegate.registerProvider(singleLargePagingProvider);
            //连胜团（分页）
            lianShengGroupPagingProvider = new LianShengGroupPagingProvider(mFragment);
            mProviderDelegate.registerProvider(lianShengGroupPagingProvider);
            //单行小图
            singleSmallPagingProvider = new SingleSmallPagingProvider(mFragment);
            mProviderDelegate.registerProvider(singleSmallPagingProvider);
            //优惠劵
            mProviderDelegate.registerProvider(new CouponProvider(mFragment));
            //新人尝鲜价
            /*mProviderDelegate.registerProvider(new CustomerNewTryBuyProvider(mFragment));*/
            //联盛团
            mProviderDelegate.registerProvider(new LianShengGroupProvider(mFragment));
            //一行两列
            twoColumnsPagingProvider = new TwoColumnsPagingProvider(mFragment);
            mProviderDelegate.registerProvider(twoColumnsPagingProvider);
            //秒杀
            mProviderDelegate.registerProvider(new SecKillProvider(mFragment));
            //店铺轮播
            mProviderDelegate.registerProvider(new ShopBannerProvider(mFragment));
            //辅助空白
            mProviderDelegate.registerProvider(new BlankSpaceProvider(mFragment));
            //附近推荐
            nearbyShopsPagingProvider = new NearbyShopsPagingProvider(mFragment);
            mProviderDelegate.registerProvider(nearbyShopsPagingProvider);
            //默认类型
            mProviderDelegate.registerProvider(new DefaultProvider());
            //页签
            mProviderDelegate.registerProvider(new WidgetsTabsProvider(mFragment, cmsHomeAdapter));

        }
    }

    private void smoothScrollToPos(int pos){
        if (pos!= RecyclerView.NO_POSITION) {
            CenterSmoothScroller scroller = new CenterSmoothScroller(mCategoryFilterRV.getContext());
            scroller.setTargetPosition(pos);
            RecyclerView.LayoutManager layoutManager = mCategoryFilterRV.getLayoutManager();
            if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
                layoutManager.startSmoothScroll(scroller);
            }
        }
    }
}
