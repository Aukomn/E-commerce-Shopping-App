package cn.walmart.app.platform.home.provider;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.util.ArrayMap;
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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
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
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.adapter.GoodsListItemAdapter;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.GoodsListItemBean;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.o2ohome.shopdetails.adapter.AllKindsTabAdapter;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TabsBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.AppCommonValueUtils;
import cn.walmart.app.utils.BitmapUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.OtfUtil;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.CenterSmoothScroller;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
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
    private BaseFragment mFragment;
    CmsHomeAdapter cmsHomeAdapter;
    //页签挂件id
    long tabId;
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
    private boolean showHermesLabel = true;//是否展示营销标签 控制 ：满促、优惠券 标签
    private boolean showCorner = true;//商品角标；（仅控制： 右上角、左上角位置标签）
    private boolean showLinePrice = true;//是否显示划线价

    private GoodsListItemAdapter mGoodsListAdapter;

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
    public void load() {
        if (canLoadMore) {
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG, "moduleId==" + moduleId);
            getGoods(mhelper, String.valueOf(moduleId), false);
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
        pageBgColor = item.getModuleListBean().getPageBgColor();
        pageBgColor = "#F3F5F6";
        tabId = module.getId();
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

        //页签rv 首页商品列表tab
        mCategoryFilterRV = helper.getView(R.id.rv_category_filter);
        FrameLayout ll_tab_bg = helper.getView(R.id.ll_tab_bg);
        if (!StringUtil.isEmpty(pageBgColor)) {
            ll_tab_bg.setBackgroundColor(Color.parseColor(pageBgColor));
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
        }
        //  右边箭头点击 展开tab事件处理
        ImageView ivTabRow = helper.getView(R.id.iv_tab_arrow);
        RelativeLayout rlAllKindsTab = helper.getView(R.id.layout_all_kinds);
        ImageView ivTabClose = helper.getView(R.id.iv_close);
        rvAllKindsTab = helper.getView(R.id.rv_all_tabs);
        rvAllKindsTab.setLayoutManager(new GridLayoutManager(mContext, 3));
        ivTabRow.setOnClickListener(v -> {
                    EventBus.getDefault().post(new TabSelectEvent(this, TabSelectEvent.EVENT_SHOW_TAB_WINDOW, allCate));
                }

        );
        ivTabClose.setOnClickListener(v -> rlAllKindsTab.setVisibility(View.GONE));
        mAllKindsAdapter = new AllKindsTabAdapter(allCate);
        rvAllKindsTab.setAdapter(mAllKindsAdapter);
        mAllKindsAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            LogUtils.d(TAG, "pos==" + i);
            switchTab(i);
            ThreeColumnsTitle threeColumnsTitle = allCate.get(i);
            refreshThreeColumns(threeColumnsTitle);
            mAllKindsAdapter.notifyDataSetChanged();
            long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
            LogUtils.d(TAG, "moduleId==" + moduleId);
            getGoods(helper, String.valueOf(moduleId), true);
        });

        long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
        LogUtils.d(TAG, "moduleId==" + moduleId);
        if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
            getGoods(helper, String.valueOf(moduleId), true);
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onShowAllKindTabsWindow(TabSelectEvent event) {
        if (event.getType() == TabSelectEvent.EVENT_TYPE_CHANGED) {
            if (curTabPos == event.getPos()) {
                return;
            }
            switchTab(event.getPos());
            refreshThreeColumns(allCate.get(event.getPos()));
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
                            if (mAllKindsAdapter != null) {
                                mAllKindsAdapter.notifyDataSetChanged();

                            }
                        });

                RelativeLayout ly_cate = helper.getView(R.id.ly_cate);
                ImageView ivSelectFire = helper.getView(R.id.iv_select_fire);
                if (cate.getCheck()) {
                    LogUtils.d(TAG, cate.getTitle() + " is checked");
                    tvTitle.setTextSize(16);
                    tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    ivSelectFire.setVisibility(View.VISIBLE);
                } else {
                    LogUtils.d(TAG, cate.getTitle() + " is unchecked");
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
     * @param cate 点击的tab 的信息
     */
    //  刷新页签 tab数据
    @SuppressLint("NewApi")
    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        if (allCate != null && allCate.size() > 0) {
            for (int i = 0; i < allCate.size(); i++) {
                final ThreeColumnsTitle cateInfo = allCate.get(i);
                String title = cateInfo.getTitle();
                if (cate.getTitle().equals(title)) {
                    cmsHomeAdapter.setDefaultTab(i);
                    cateInfo.setCheck(true);
                    if (mAllKindsAdapter != null) {
                        mAllKindsAdapter.notifyDataSetChanged();
                    }
                    switchTab(i);
                    long moduleId = tabs.get(curTabPos).getModules().get(0).getId();
                    LogUtils.d(TAG, "moduleId==" + moduleId);
                    getGoods(mhelper, String.valueOf(moduleId), true);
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
        /*showHermesLabel = tabs.get(index).getModules().get(0).getTemplateVariable().isShowHermesLabel();
        showCorner = tabs.get(index).getModules().get(0).getTemplateVariable().isShowCorner();
        showLinePrice = tabs.get(index).getModules().get(0).getTemplateVariable().isShowLinePrice();*/
    }

    private String sequenceId = "";

    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper, String moduleId, boolean refreshCate) {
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
                        if (result == null || result.getListObj() == null || result.getListObj().isEmpty()) {
                            canLoadMore = false;
                            if (mPageNum == 1 && mGoodsListAdapter != null) {
                                mGoodsListAdapter.setNewData(null);
                                mGoodsListAdapter.setEmptyView(R.layout.view_empty_list, recommendGoodsRV);
                            }
                            return;
                        }
                        sequenceId = result.getSequenceId();
                        canLoadMore = result.isHasMore();
                        //获取价格再一起显示
                        getPriceStockList(helper, result.getListObj());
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
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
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
                                    //obj.setScripts(entity.getScripts());
                                    obj.setStockNum("" + entity.stockNum);
                                    obj.setUnit(entity.unit);
                                    if (entity.strikeThroughPrice != null) {
                                        obj.setStrikeThroughPrice(String.valueOf(entity.strikeThroughPrice));
                                    }
                                    break;
                                }
                            }
                        }
                        WidgetsTabsProvider.this.setMultiItem2(helper, listObj);
                        WidgetsTabsProvider.this.getGoodsCount(listObj);

                    }, throwable -> {
                        WidgetsTabsProvider.this.setMultiItem2(helper, listObj);
                        LogUtils.d(TAG, !StringUtil.isEmpty(throwable.getMessage()) ? throwable.getMessage() : "get getPriceStockList fail");
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @SuppressLint("CheckResult")
    private void getGoodsCount(List<GoodModuleDataBean.ListObj> listObj) {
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
                            for (int i = 0; i < mCatList.size(); i++) {
                                GoodModuleDataBean.ListObj entity = mCatList.get(i);
                                String key = entity.getMpId();
                                if (cartCountMap.containsKey(key)) {
                                    if (cartCountMap.get(key) != null) {
                                        if (cartCountMap.get(key).intValue() != entity.getQuantityInCart()) {
                                            entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                            //mGoodsAdapter.notifyItemChanged(i);
                                            if (mGoodsListAdapter.getData().size() > i) {
                                                mGoodsListAdapter.getData().get(i).setAddAction(true);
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

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        if (listObj == null) return;
        helper.setGone(R.id.rv_recommendation_goods, !listObj.isEmpty());
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }

        if (mGoodsAdapter == null) {
            mCatList.clear();
            mCatList.addAll(listObj);
            mGoodsAdapter = new BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt>(
                    R.layout.item_tabs_recommond_goods, listObj) {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
                    int screenWidth = ScreenUtils.getScreenWidthNew();
                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext, 24)) / 2;
                    try {
                        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                        CardView cardView = helper.getView(R.id.card);
                        ViewGroup.LayoutParams params = cardView.getLayoutParams();
                        params.width = itemWidth;
                        if (!TextUtils.isEmpty(item.getPicUrl())) {
                            Glide.with(mFragment).asBitmap().load(item.getPicUrl())
                                    .placeholder(R.drawable.image_product_placeholder).into(new SimpleTarget<Bitmap>() {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            int width = resource.getWidth();
                                            int height = resource.getHeight();
                                            params.height = (int) (((float) itemWidth) / width * height);
                                            cardView.setLayoutParams(params);
                                            resource = BitmapUtils.zoomImg(resource, params.width, params.height);
                                            Glide.with(imageView).load(resource).into(imageView);
                                        }
                                    });
                        } else {
                            /*params.height = ScreenUtils.dp2px(176);
                            cardView.setLayoutParams(params);*/
                            Glide.with(imageView).load(R.drawable.image_product_placeholder).override(itemWidth, itemWidth).centerCrop().into(imageView);
                        }
                        //业态（极速达，次日达）
                        ImageView ivSendType = helper.getView(R.id.iv_send_type);
                        int resId = AppCommonValueUtils.getResID(item.getDeliveryType());
                        if (resId != -1) {
                            ivSendType.setImageResource(resId);
                            ivSendType.setVisibility(View.VISIBLE);
                        } else {
                            ivSendType.setVisibility(View.GONE);
                        }
                        //角标
                        String nameHeadTag = "";
                        ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                        ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                        ImageView priceTag = helper.getView(R.id.iv_icon_price);
                        List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
                        if (scriptBeans != null && !scriptBeans.isEmpty()) {
                            for (GoodModuleDataBean.ListObj.ScriptBean beans : scriptBeans) {
                                switch (beans.getDisplayType()) {
                                    case 1://左上
                                        setImageUri(ivLeftTop, beans.getScriptIconUrl());
                                        break;
                                    case 2://右上
                                        setImageUri(ivRightTop, beans.getScriptIconUrl());
                                        break;
                                    case 4://价格前
                                        setImageUri(priceTag, beans.getScriptIconUrl());
                                        break;
                                    case 3://名称前
                                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                                            nameHeadTag = beans.getScriptIconUrl();
                                        }
                                        break;
                                }
                            }
                        } else {
                            ivLeftTop.setVisibility(View.GONE);
                            ivRightTop.setVisibility(View.GONE);
                            priceTag.setVisibility(View.GONE);
                        }

                        //  商品名字
                        String mpName = "";
                        if (!TextUtils.isEmpty(item.getMpName())) {
                            mpName = item.getMpName();
                        }
                        TextView tvName = helper.getView(R.id.tv_recommend_goods_description);
                        if ("1400".equals(item.getHermesType())) {//是否有新人价标签
                            String spaceStr = "";
                            if (TextUtils.isEmpty(nameHeadTag)) {
                                spaceStr = "  ";
                            } else {
                                spaceStr = "   ";
                            }
                            SpannableString sb = new SpannableString(spaceStr + mpName);
                            Drawable drawable = Objects.requireNonNull(ContextCompat.getDrawable(mContext,
                                    R.mipmap.icon_home_new_customer_notice));
                            drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
                            //imageSpan使用drawable
                            ImageSpan imageSpan = new ImageSpan(drawable);
                            sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                            if (!TextUtils.isEmpty(nameHeadTag)) {
                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(nameHeadTag)
                                        .into(new CustomTarget<Bitmap>() {
                                            @Override
                                            public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                                BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                                int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                                int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                                drawable.setBounds(0, 0, flagWidth, flagHeight);
                                                //imageSpan使用drawable
                                                ImageSpan imageSpan2 = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                                sb.setSpan(imageSpan2, 1, 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                                tvName.setText(sb);
                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                            }
                                        });
                            } else {
                                tvName.setText(sb);
                            }
                        } else {
                            if (TextUtils.isEmpty(nameHeadTag)) {
                                tvName.setText(mpName);
                            } else {
                                // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(nameHeadTag)
                                        .into(new CustomTarget<Bitmap>() {
                                            @Override
                                            public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                                BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                                //drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
                                                int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                                int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                                drawable.setBounds(0, 0, flagWidth, flagHeight);
                                                SpannableString sb = new SpannableString("  " + item.getMpName());
                                                //imageSpan使用drawable
                                                ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                                sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                                tvName.setText(sb);
                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                            }
                                        });
                            }
                        }
                        //标签
                        //if (showHermesLabel){
                        String moneyCardDesc = "";//省钱卡标签 leve 1
                        String commonCouponDesc1 = "";//优惠券标签 leve 2
                        String commonCouponDesc2 = "";//优惠券标签 leve 2
                        String saleCouponDesc1 = "";//促销标签 leve 3
                        String saleCouponDesc2 = "";//促销标签 leve 3
                        //（省钱卡，券）、（省钱卡，促销标签）、（券，促销标签）、（券，券）、（促销标签，促销标签）
                        //促销标签
                        if (item.optionTagList != null && item.optionTagList.size() > 0) {
                            String tag = item.optionTagList.get(0).tagDesc;
                            if (!TextUtils.isEmpty(tag)) {
                                saleCouponDesc1 = tag;
                            }
                        }
                        //券
                        if (null != item.getCouponTagList() && !item.getCouponTagList().isEmpty()) {
                            ArrayList<CategoryProductsPriceEntity.CouponTag> moneyCardList = new ArrayList<>();
                            ArrayList<CategoryProductsPriceEntity.CouponTag> couponList = new ArrayList<>();
                            for (int i = 0; i < item.getCouponTagList().size(); i++) {
                                CategoryProductsPriceEntity.CouponTag couponTAGItem = item.getCouponTagList().get(i);
                                if (couponTAGItem.isInterestCard == 1) {//省钱卡
                                    moneyCardList.add(couponTAGItem);
                                } else {
                                    couponList.add(couponTAGItem);
                                }
                            }
                            if (!moneyCardList.isEmpty()) {
                                moneyCardDesc = moneyCardList.get(0).tagDesc;
                            }
                            if (!couponList.isEmpty()) {
                                commonCouponDesc1 = couponList.get(0).tagDesc;
                            }
                            if (TextUtils.isEmpty(saleCouponDesc1) && couponList.size() > 1) {
                                commonCouponDesc2 = couponList.get(1).tagDesc;
                            }
                            if (TextUtils.isEmpty(moneyCardDesc) && TextUtils.isEmpty(commonCouponDesc1) && item.optionTagList != null && item.optionTagList.size() > 1) {
                                saleCouponDesc2 = item.optionTagList.get(1).tagDesc;
                            }
                        }
                        //（省钱卡，券）、（省钱卡，促销标签）、（券，促销标签）、（券，券）、（促销标签，促销标签）
                        if (TextUtils.isEmpty(moneyCardDesc)) {
                            helper.setGone(R.id.ll_coupon_save, false);
                        } else {
                            helper.setGone(R.id.ll_coupon_save, true);
                            helper.setText(R.id.tv_coupon_save_discout_info, moneyCardDesc);
                        }
                        TextView tvTagHead1 = helper.getView(R.id.tv_coupon_common_pre_tag);
                        TextView tvTag1 = helper.getView(R.id.tv_coupon_common_discout_info);
                        TextView tvTagHead2 = helper.getView(R.id.tvSaleCouponHead);
                        TextView tvTag2 = helper.getView(R.id.tvSaleCouponName);
                        if (TextUtils.isEmpty(commonCouponDesc1)) {
                            if (TextUtils.isEmpty(saleCouponDesc1)) {
                                helper.setGone(R.id.ll_coupon_common, false);
                                helper.setGone(R.id.llCouponSale, false);
                            } else {
                                tvTagHead1.setVisibility(View.GONE);
                                tvTag1.setText(saleCouponDesc1);
                                helper.setGone(R.id.ll_coupon_common, true);
                                if (TextUtils.isEmpty(saleCouponDesc2)) {
                                    helper.setGone(R.id.llCouponSale, false);
                                } else {
                                    tvTagHead2.setVisibility(View.GONE);
                                    tvTag2.setText(saleCouponDesc1);
                                    helper.setGone(R.id.llCouponSale, true);
                                }
                            }
                        } else {
                            tvTagHead1.setVisibility(View.VISIBLE);
                            tvTag1.setText(commonCouponDesc1);
                            helper.setGone(R.id.ll_coupon_common, true);
                            if (TextUtils.isEmpty(commonCouponDesc2)) {
                                if (TextUtils.isEmpty(saleCouponDesc1)) {
                                    helper.setGone(R.id.llCouponSale, false);
                                } else {
                                    tvTagHead2.setVisibility(View.GONE);
                                    tvTag2.setText(saleCouponDesc1);
                                    helper.setGone(R.id.llCouponSale, true);
                                }
                            } else {
                                tvTagHead2.setVisibility(View.VISIBLE);
                                tvTag2.setText(commonCouponDesc2);
                                helper.setGone(R.id.llCouponSale, true);
                            }
                        }
                        //}

                        ImageView ivAdd = helper.getView(R.id.add);
                        int stockNum = 0;
                        if (!TextUtils.isEmpty(item.getStockNum())) {
                            stockNum = (int) Double.parseDouble(item.getStockNum());
                        }
                        if (stockNum > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.view_bg_sold_out, false);
                            helper.getView(R.id.add).setEnabled(true);
                            Glide.with(mContext).load(R.mipmap.add_cart).into(ivAdd);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.view_bg_sold_out, true);
                            helper.getView(R.id.add).setEnabled(false);
                            Glide.with(mContext).load(R.mipmap.add_cart_gray).into(ivAdd);
                        }
                        //  计算出展示价格
                        TextView tvPrice = helper.getView(R.id.tv_recommend_goods_price);
                        TextView tvPrice2 = helper.getView(R.id.tv_price2);
                        tvPrice.setTypeface(OtfUtil.getBogleBold());
                        double realPrice = 0;
                        if (null != item.getPrice() && !"".equals(item.getPrice())) {
                            realPrice = Double.parseDouble(item.getPrice());
                        }
                        //if(showLinePrice && !StringUtil.isEmpty(item.getPricedData().getStrikeThroughPrice())){
                        if (!StringUtil.isEmpty(item.getStrikeThroughPrice())) {
                            tvPrice2.setVisibility(View.VISIBLE);
                            helper.setTextStrickout(R.id.tv_price2, item.getStrikeThroughPrice());
                        } else {
                            tvPrice2.setVisibility(View.GONE);
                        }

                        TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                        if (item.getQuantityInCart() > 0) {
                            int count = item.getQuantityInCart();
                            if (count > 99) {
                                tv_goods_count.setText("99+");
                                tv_goods_count.setVisibility(View.VISIBLE);
                            } else {
                                tv_goods_count.setText(String.valueOf(item.getQuantityInCart()));
                                tv_goods_count.setVisibility(View.VISIBLE);
                            }
                        } else {
                            tv_goods_count.setVisibility(View.GONE);
                        }
                        helper/*.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())*/
                                .setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2(realPrice)))
                                .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                                .setText(R.id.tv_goods_sub_title, item.getSubtitle())  //  卖点信息
                                .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.getUnit()))
                                .setText(R.id.tv_goods_unit, "/" + item.getUnit()) //  销售单位

                                .setOnClickListener(R.id.rl_top_view, v -> {
                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.clickItem(item.getMpId());
                                }).setOnClickListener(R.id.add, v -> {
                                    if (AccountHelper.getInstance().isLogin()) {
                                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                        int[] rlAddLocation = new int[2];
                                        helper.getView(R.id.add).getLocationOnScreen(rlAddLocation);
                                        widgetsGoodsCommonsHelper.addCartInHomeTabs(item, rlAddLocation);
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

                                });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                private void setImageUri(ImageView iv, String uri) {
                    //if (showCorner) {
                    if (!StringUtil.isEmpty(uri)) {
                        iv.setVisibility(View.VISIBLE);
                        Glide.with(mContext).load(uri).into(iv);
                    } else {
                        iv.setVisibility(View.GONE);
                    }
                    /*} else {
                        iv.setVisibility(View.GONE);
                    }*/
                }
            };
        } else {
            if (mPageNum == 1) {
                mGoodsAdapter.setNewData(listObj);
                mCatList.clear();
            } else {
                int start = mGoodsAdapter.getData().size();
                mGoodsAdapter.addData(listObj);
                mGoodsAdapter.notifyItemRangeInserted(start, listObj.size());
            }
            mCatList.addAll(listObj);
        }
        if (canLoadMore) {
            mPageNum++;
        } else {
            cmsHomeAdapter.setOnLoadMoreListener(() -> {
            });
            cmsHomeAdapter.loadMoreEnd();
        }

        if (recommendGoodsRV == null) {
            recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
            layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            recommendGoodsRV.setLayoutManager(layoutManager);
            recommendGoodsRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);
                    layoutManager.invalidateSpanAssignments();
                }
            });
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8, 0x00000000)
                );

            }
            /*recommendGoodsRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
            });*/
            recommendGoodsRV.setAdapter(mGoodsAdapter);
        }
    }

    private void setMultiItem2(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<GoodsListItemBean> goodsList = new ArrayList();
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                GoodModuleDataBean.ListObj data = listObj.get(i);
                GoodsListItemBean bean = new GoodsListItemBean();
                if (!TextUtils.isEmpty(data.getMpId())) {
                    bean.setId(Long.parseLong(data.getMpId()));
                }
                bean.setFirstName(data.getMpName());
                bean.setSecondName(data.getSubtitle());
                bean.setDeliveryType(data.getDeliveryType());
                bean.setPictureUrl(data.getPicUrl());
                if (!TextUtils.isEmpty(data.getPrice())) {
                    bean.setPrice(Double.parseDouble(data.getPrice()));
                }
                if (!TextUtils.isEmpty(data.getStrikeThroughPrice())) {
                    bean.setStrikePrice(Double.parseDouble(data.getStrikeThroughPrice()));
                }
                if (!TextUtils.isEmpty(data.getStockNum())) {
                    bean.setStockNum((int) Double.parseDouble(data.getStockNum()));
                }

                bean.setMoreStyle(false);
                //bean.setShowNewCustomer("1400".equals(data.getHermesType()));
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
                int count = 3;
                if (data.getCouponTagList() != null) {
                    if (data.optionTagList != null && data.optionTagList.size() > 0) {
                        count = 2;
                    }
                    boolean isHavaCard = false;
                    for (CategoryProductsPriceEntity.CouponTag coupon : data.getCouponTagList()) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean().new GoodsCouponItemBean();
                            if (coupon.isInterestCard == 1) {
                                isHavaCard = true;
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
                    count = 3 - couponList.size();
                    for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                        if (count > 0) {
                            GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean().new GoodsCouponItemBean();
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
                goodsList.add(bean);
            }
        }

        if (mGoodsListAdapter == null) {
            mCatList.clear();
            mGoodsListAdapter = new GoodsListItemAdapter();
            mGoodsListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodsListItemBean bean = mGoodsListAdapter.getData().get(i);
                    if (view.getId() == R.id.ivPicture) {
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
                    } else if (view.getId() == R.id.ivAddBtn) {
                        if (bean.getStockNum() > 0) {
                            if (AccountHelper.getInstance().isLogin()) {
                                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                int[] rlAddLocation = new int[2];
                                view.getLocationOnScreen(rlAddLocation);
                                widgetsGoodsCommonsHelper.addCartNew(String.valueOf(bean.getId()), rlAddLocation, bean.isShowNewCustomer() ? "1400" : "");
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
            layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            //layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
            recommendGoodsRV.setLayoutManager(layoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8, 0x00000000)
                );

            }
            recommendGoodsRV.setAdapter(mGoodsListAdapter);
        }
        if (mPageNum == 1) {
            mGoodsListAdapter.setNewData(goodsList);
            mCatList.clear();
        } else {
            int start = mGoodsListAdapter.getData().size();
            mGoodsListAdapter.addData(goodsList);
            mGoodsListAdapter.notifyItemRangeInserted(start, listObj.size());
        }
        mCatList.addAll(listObj);
        cmsHomeAdapter.setOnLoadMoreListener(() -> {
        });
        if (canLoadMore) {
            mPageNum++;
            cmsHomeAdapter.loadMoreEnd(true);
        } else {
            cmsHomeAdapter.loadMoreEnd();
        }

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
