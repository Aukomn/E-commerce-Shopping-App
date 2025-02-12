package cn.walmart.app.wemhome.provider;


import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.util.ArrayMap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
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
import cn.walmart.app.wemhome.WidgetsSkipHelper;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TabsBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemmodel.event.BuriedPointEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.event.TabSelectEvent;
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
import cn.walmart.app.wemwidget.CenterSmoothScroller;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import cn.walmart.app.home.decoration.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.wemwidget.YJGLoadMoreView;
import cn.walmart.app.wemwidget.adapter.GoodsListItemAdapter;
import cn.walmart.app.wemwidget.recyclerview.InnerRecyclerView;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//首页挂件--页签
public class WidgetsTabsProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_TABS;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_tabs;
    }

    List<TabsBean> tabs;
    //背景图
    String backgroundImg;
    List<ThreeColumnsTitle> allCate = new ArrayList<>();  //  用于渲染UI的页签数据list
    //页签rv
    RecyclerView mCategoryFilterRV;
    //页签内容展示样式
    int tabStyle;
    TabAdapterStyle2 mAdapter;  //  tab页签对应adapter

    private BaseViewHolderExt mhelper;
    private BaseFragment mFragment;
    CmsHomeAdapter cmsHomeAdapter;
    //页签挂件id
    long tabId;
    //背景色
    String pageBgColor;
    private final String TAG = this.getClass().getSimpleName();
    private final List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表

    //  商品列表adapter
    private InnerRecyclerView recommendGoodsRV;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //  是否可以加载下一页商品数据
    private boolean canLoadMore;
    private int curTabPos;  //  当前选中tab位置


    private GoodsListItemAdapter mGoodsListAdapter;

    private boolean isGetGoods;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    private int mPosition;
    private String componentName = "商品推荐";

    public WidgetsTabsProvider(BaseFragment mFragment, CmsHomeAdapter cmsHomeAdapter) {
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
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG, "moduleId==" + moduleId);
            componentName = tabs.get(curTabPos).getModules().get(0).getTemplateVariable().getCustomName();
            getGoods(mhelper, String.valueOf(moduleId), false,null);
        }
    }

    @SuppressLint("NewApi")
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mhelper = helper;
        curTabPos = 0;
        mPageNum = 1;
        canLoadMore = false;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        pageBgColor = templateVariableBean.getBackgroundColor();
        //pageBgColor = "#F3F5F6";
        tabId = module.getId();
        tabs = templateVariableBean.getTabs();
        mPosition = position;
        isLastWidgets = item.getIsLastWidgets();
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

        //页签rv 首页商品列表tab
        mCategoryFilterRV = helper.getView(R.id.rv_category_filter);
        RelativeLayout rlTabs = helper.getView(R.id.rlTabs);
        if (!StringUtil.isEmpty(pageBgColor)) {
            rlTabs.setBackgroundColor(Color.parseColor(pageBgColor));
        }
        //先固定两个样式参数调试
        tabStyle = 3;
        templateVariableBean.setTabStyle("style2");
        if (tabs != null && tabs.size() > 0) {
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
            }
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG, "moduleId==" + moduleId);
            if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
                isGetGoods = true;
                componentName = tabs.get(0).getModules().get(0).getTemplateVariable().getCustomName();
                getGoods(helper, String.valueOf(moduleId), true,tabs.get(0).getModules().get(0).getTemplateVariable());
            }
        }
        //  右边箭头点击 展开tab事件处理
        ImageView ivTabRow = helper.getView(R.id.iv_tab_arrow);
        ivTabRow.setOnClickListener(v -> {
                    EventBus.getDefault().post(new TabSelectEvent(this, TabSelectEvent.EVENT_SHOW_TAB_WINDOW, allCate));
                }

        );
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG, "首页商品列表: onCartNumberEvent");
        if (mCatList != null && !mCatList.isEmpty()) {
            getGoodsCount(mCatList);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onShowAllKindTabsWindow(TabSelectEvent event) {
        if (event.getType() == TabSelectEvent.EVENT_TYPE_CHANGED) {
            if (curTabPos == event.getPos()) {
                return;
            }
            refreshThreeColumns(allCate.get(event.getPos()));
            switchTab(event.getPos());
        }
    }

    //  首页 tab标签 adapter
    public class TabAdapterStyle2 extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt> {
        public TabAdapterStyle2(@Nullable List<ThreeColumnsTitle> data) {
            super(R.layout.fragment_new_home_goods_two_columns_item, data);
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle cate) {

            try {
                ImageView tabIcon = helper.getView(R.id.iv_tab_icon);
                TextView tvTitle = helper.getView(R.id.tv_category_title);
                if (StringUtil.isEmpty(cate.getPic())) {
                    tabIcon.setVisibility(View.GONE);
                    tvTitle.setVisibility(View.VISIBLE);
                } else {
                    tabIcon.setVisibility(View.VISIBLE);
                    RequestBuilder<Drawable> requestBuilder = Glide.with(mContext).load(cate.getPic());
                    if (cate.getWidth() > 0) {
                        ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                        params.width = cate.getWidth() ;
                    } else {
                        requestBuilder.listener(new RequestListener<>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                int width = resource.getIntrinsicWidth();
                                int height = resource.getIntrinsicHeight();
                                float aspectRatio = (float) width / height;
                                ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                                int imageViewHeight = params.height;
                                cate.setWidth((int) (imageViewHeight * aspectRatio));
                                params.width = cate.getWidth() ;
                                return false;
                            }
                        });
                    }

                    requestBuilder.into(tabIcon);
                    tvTitle.setVisibility(View.GONE);
                }

                helper.setText(R.id.tv_category_title, cate.getTitle())
                        .setText(R.id.tv_category_name, cate.getName())
                        .setChecked(R.id.tv_category_name, cate.getCheck())
                        .addOnClickListener(R.id.ly_cate)
                        .setOnClickListener(R.id.ly_cate, v -> {
                            refreshThreeColumns(cate);
                        });

                ImageView ivSelectFire = helper.getView(R.id.iv_select_fire);
                if (cate.getCheck()) {
                    tvTitle.setTextSize(16);
                    tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    ivSelectFire.setVisibility(View.VISIBLE);
                    if (tabIcon.getVisibility()==View.VISIBLE){
                        animation(tabIcon);
                    }
                } else {
                    ivSelectFire.setVisibility(View.INVISIBLE);
                    tvTitle.setTextSize(14);
                    tvTitle.setTypeface(Typeface.DEFAULT);
                    if (tabIcon.getVisibility()==View.VISIBLE){
                        animationE(tabIcon);
                    }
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

        private void animation(View view){
            ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1.1f);
            ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1.1f);
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(scaleUpX, scaleUpY);
            animatorSet.setDuration(300);
            animatorSet.start();
        }
        private void animationE(View view){
            ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f);
            ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f);
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(scaleUpX, scaleUpY);
            animatorSet.setDuration(300);
            animatorSet.start();
        }
    }

    /**
     * @param cate 点击的tab 的信息
     */
    //  刷新页签 tab数据
    @SuppressLint("NewApi")
    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        if (allCate != null && allCate.size() > 0) {
            for (int i = 0; i < allCate.size(); i++) {
                final ThreeColumnsTitle cateInfo = allCate.get(i);
                String title = cateInfo.getTitle();
                if (cate.getTitle().equals(title) && cate.getPic().equals(cateInfo.getPic())) {
                    cmsHomeAdapter.setDefaultTab(i);
                    if (i == curTabPos) {
                        return;
                    }
                    cateInfo.setCheck(true);
                    switchTab(i);
                    long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
                    LogUtils.d(TAG, "moduleId==" + moduleId);
                    componentName = tabs.get(curTabPos).getModules().get(0).getTemplateVariable().getCustomName();
                    getGoods(mhelper, String.valueOf(moduleId), true,null);
                    EventBus.getDefault().post(new TabSelectEvent(this, TabSelectEvent.EVENT_TYPE_CHANGED, curTabPos));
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
    private void switchTab(int index) {
        curTabPos = index;
        mPageNum = 1;
        canLoadMore = false;
        smoothScrollToPos(index);
        TemplateVariableBean temp = tabs.get(curTabPos).getModules().get(0).getTemplateVariable();
        if (temp != null){
            mGoodsListAdapter.setItemShowTabs(temp.isShowCorner(),temp.isShowHermesLabel(),temp.isShowLinePrice(),temp.getBuyButtonColor());
        }
        /*showHermesLabel = tabs.get(index).getModules().get(0).getTemplateVariable().isShowHermesLabel();
        showCorner = tabs.get(index).getModules().get(0).getTemplateVariable().isShowCorner();
        showLinePrice = tabs.get(index).getModules().get(0).getTemplateVariable().isShowLinePrice();*/
    }

    private String sequenceId = "";

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper, String moduleId, boolean refreshCate,TemplateVariableBean temp) {
        LatLng latLng = ShareInfo.getInstance().getLatLng();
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
                        isGetGoods = false;
                        if (result == null || result.getListObj() == null || result.getListObj().isEmpty()) {
                            if (!TextUtils.isEmpty(result.getSequenceId())){
                                sequenceId = result.getSequenceId();
                            }
                            canLoadMore = result.isHasMore();
                            if (mPageNum == 1 && mGoodsListAdapter != null) {
                                mGoodsListAdapter.setNewData(null);
                                if (!canLoadMore){
                                    mGoodsListAdapter.setEmptyView(R.layout.view_empty_list, recommendGoodsRV);
                                    mGoodsListAdapter.getEmptyView().findViewById(R.id.noDataLayout).setVisibility(View.VISIBLE);
                                }
                            }
                            if (canLoadMore){
                                mPageNum++;
                                load();
                            }
                            return;
                        }
                        if (!TextUtils.isEmpty(result.getSequenceId())){
                            sequenceId = result.getSequenceId();
                        }
                        canLoadMore = result.isHasMore();
                        //获取价格再一起显示
                        getPriceStockList(helper, result.getListObj(),temp);
                    }, throwable -> {
                        isGetGoods = false;
                        if (mPageNum == 1 && mGoodsListAdapter != null) {
                            mGoodsListAdapter.setNewData(null);
                        }
                        mFragment.hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        } catch (Exception e) {
            isGetGoods = false;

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
                        if (isGetGoods) {
                            return;
                        }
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
                        WidgetsTabsProvider.this.setMultiItem2(helper, listObj,temp);
                        WidgetsTabsProvider.this.getGoodsCount(listObj);

                    }, throwable -> {
                        WidgetsTabsProvider.this.setMultiItem2(helper, listObj,temp);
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
                        if (result.isSuccess() && !cartCountMap.isEmpty()) {
                            for (int i = 0; i < mGoodsListAdapter.getData().size(); i++) {
                                GoodsListItemBean entity = mGoodsListAdapter.getData().get(i);
                                String key = String.valueOf(entity.getId());
                                if (cartCountMap.containsKey(key)) {
                                    if (cartCountMap.get(key) != null) {
                                        if (cartCountMap.get(key).intValue() != entity.getAddNum()) {
                                            entity.setAddNum(cartCountMap.get(key).intValue());
                                            mGoodsListAdapter.notifyItemChanged(i);
                                            //mGoodsAdapter.notifyItemChanged(i);
                                            /*if (mGoodsListAdapter.getData().size() > i) {
                                                mGoodsListAdapter.getData().get(i).setAddAction(true);
                                                mGoodsListAdapter.getData().get(i).setAddNum(cartCountMap.get(key).intValue());
                                                mGoodsListAdapter.notifyItemChanged(i);
                                            }*/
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

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void setMultiItem2(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj, TemplateVariableBean temp) {
        if (isGetGoods) {
            return;
        }
        ArrayList<GoodsListItemBean> goodsList = new ArrayList();
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())) {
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
                if (!TextUtils.isEmpty(data.getPrice())) {
                    bean.setPrice(Double.parseDouble(data.getPrice()));
                }
                if (!TextUtils.isEmpty(data.getStrikeThroughPrice())) {
                    bean.setStrikePrice(Double.parseDouble(data.getStrikeThroughPrice()));
                }
                if (!TextUtils.isEmpty(data.getStockNum())) {
                    bean.setStockNum((int) Double.parseDouble(data.getStockNum()));
                }
                bean.setSpuId(data.getSpuId());
                bean.setSpuName(data.getSpuName());
                bean.setRecommendService(data.getRecommendService());
                bean.setMoreStyle(data.getSpuflag() == 1);
                bean.setShowNewCustomer("1400".equals(data.getHermesType()));
                bean.setGoodsUnit(data.getUnit());
                ArrayList<String> nameTags = new ArrayList<>();
                ArrayList<String> priceTags = new ArrayList<>();
                if (data.getScripts() != null) {
                    for (GoodModuleDataBean.ListObj.ScriptBean script : data.getScripts()) {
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
                int count = 2;//最多显示2张券
                if (data.getCouponTagList() != null) {
                    if (data.optionTagList != null && data.optionTagList.size() > 0) {
                        count--;
                    }
                    for (CategoryProductsPriceEntity.CouponTag coupon : data.getCouponTagList()) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            if (coupon.isInterestCard == 1) {
                                option.setType(1);
                            } else {
                                option.setType(2);
                            }
                            option.setId(coupon.id);
                            option.setDesc(coupon.tagDesc);
                            option.setName(coupon.tagName);
                            couponList.add(option);
                            count--;
                        } else {
                            break;
                        }
                    }
                }
                if (data.optionTagList != null) {
                    count = 2 - couponList.size();
                    for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean.GoodsCouponItemBean();
                            option.setType(3);
                            option.setId(optionTag.id);
                            option.setDesc(optionTag.tagDesc);
                            option.setName(optionTag.tagName);
                            couponList.add(option);
                            count++;
                        } else {
                            break;
                        }
                    }
                }
                bean.setGoodsCoupons(couponList);

                if (mPageNum == 1) {
                    goodsList.add(bean);
                } else {
                    if (!mGoodsListAdapter.getData().contains(bean)) {
                        goodsList.add(bean);
                    }
                }

            }
        }

        if (mGoodsListAdapter == null) {
            mCatList.clear();
            mGoodsListAdapter = new GoodsListItemAdapter();
            if (temp != null){
                mGoodsListAdapter.setItemShowTabs(temp.isShowCorner(),temp.isShowHermesLabel(),temp.isShowLinePrice(),temp.getBuyButtonColor());
            }
            mGoodsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodsListItemBean bean = mGoodsListAdapter.getData().get(i);
                    if (view.getId() == R.id.llGoodsItemView) {
                        addPoint("tap",i,bean);
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
                    } else if (view.getId() == R.id.ivAddBtn) {
                        if (bean.getStockNum() > 0) {
                            if (AccountHelper.getInstance().isLogin()) {
                                addPoint("add",i,bean);
                                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                int[] rlAddLocation = new int[2];
                                view.getLocationOnScreen(rlAddLocation);
                                widgetsGoodsCommonsHelper.addCartNew(String.valueOf(bean.getId()), rlAddLocation, bean.isShowNewCustomer() ? "1400" : "",false);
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
                }
            });
        }
        if (recommendGoodsRV == null) {
            recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
            recommendGoodsRV.setHasFixedSize(true);
            StaggeredGridLayoutManager layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            //layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
            recommendGoodsRV.setLayoutManager(layoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8, 0x00000000)
                );

            }
            recommendGoodsRV.setItemAnimator(null);
            mGoodsListAdapter.setLoadMoreView(new YJGLoadMoreView());
            mGoodsListAdapter.setPreLoadNumber(2);
            mGoodsListAdapter.setEnableLoadMore(true);
            mGoodsListAdapter.setUpFetchEnable(true);
            recommendGoodsRV.setAdapter(mGoodsListAdapter);
        }
        if (isLastWidgets){
            recommendGoodsRV.setNestedScrollingEnabled(true);
            recommendGoodsRV.resize();
        }
        Path path = new Path();
        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
        }
        int[] location = new int[2];
        recommendGoodsRV.getLocationOnScreen(location);
        mGoodsListAdapter.setBuriedPointData(mPosition,componentName,curTabPos,tabs.get(curTabPos).getTitle(), path,location[1] < ScreenUtils.getScreenHeight());
        int size = mGoodsListAdapter.getData().size();
        if (mPageNum == 1) {
            mGoodsListAdapter.setNewData(goodsList);
            mCatList.clear();
        } else {
            mGoodsListAdapter.getData().addAll(goodsList);
            mGoodsListAdapter.notifyDataSetChanged();

        }
        View endView = helper.getView(R.id.load_more_load_end_view);
        mCatList.addAll(listObj);
        mGoodsListAdapter.setOnLoadMoreListener(() -> {
        });
        if (canLoadMore) {
            if (mPageNum == 1 || mGoodsListAdapter.getData().size() != size) {
                mPageNum++;
            }
            mGoodsListAdapter.loadMoreEnd(true);
            endView.setVisibility(View.GONE);
            if (mGoodsListAdapter.getData().size() < 2){
                load();
            }
        } else {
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
                            v.getGlobalVisibleRect(r);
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
        paramExt.setComponent_index(mPosition+2);
        paramExt.setComponent_title(componentName);
        paramExt.setTab_1(tabs.get(curTabPos).getTitle());
        paramExt.setTab_1_index(curTabPos+1);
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

    private void smoothScrollToPos(int pos) {
        if (pos != RecyclerView.NO_POSITION) {
            CenterSmoothScroller scroller = new CenterSmoothScroller(mCategoryFilterRV.getContext());
            scroller.setTargetPosition(pos);
            RecyclerView.LayoutManager layoutManager = mCategoryFilterRV.getLayoutManager();
            if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
                layoutManager.startSmoothScroll(scroller);
            }
        }
    }
}
