package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.BackTopBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class HomeShopDetailsWidgetFragment extends BaseFragment {
    CmsHomeAdapter mCmsHomeAdapter;
    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    private String mShopId;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    public static HomeShopDetailsWidgetFragment getInstance(String shopId) {
        HomeShopDetailsWidgetFragment fragment = new HomeShopDetailsWidgetFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_shop_details_widgets;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mShopId = getArguments().getString("data");

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment());
        mContainerRV.setAdapter(mCmsHomeAdapter);

        getWidgetsInfo();
    }

    private void getWidgetsInfo() {

        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN","1", "0", "11", mShopId,"3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {

                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext()));
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 数据结构转换，非常重要，全部数据模型，并在 adapter 中区分对应数据
     *
     * @return
     */
    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        String bgColor = releasePageBean.getBgColor();
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();

        if (releasePageBean != null && releasePageBean.getModuleList().size() != 0) {
            lastCmsType = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() -1).getTemplateCode();
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() -1).getId();
            for (ReleasePageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                if(!StringUtil.isEmpty(bgColor)) {
                    module.setPageBgColor(bgColor);
                }
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==" + widgets_type);
                if ("slider".equals(widgets_type)) { // banner
                    if (module.getTemplateVariable().getPictureList() != null
                            && module.getTemplateVariable().getPictureList().size() != 0
                            && !"".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())) {
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BANNER, module));
                    }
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
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"goods-r1c3".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C3;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("tabs".equals(widgets_type)) {//页签
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TABS, module);
                    if(/*"tabs".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_TABS;
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1cn".equals(widgets_type)) {//单行滚动店铺
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_SHOP, module));
                } else if ("shop-r1c2".equals(widgets_type)) {//矩形店铺
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"shop-r1c2".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.RECTANGLE_SHOP;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1c1s".equals(widgets_type)) {//店铺列表
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"shop-r1c1s".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SHOP_LIST;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("count-down".equals(widgets_type)) {//倒计时
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.COUNT_DOWN, module));
                } else if ("goods-r1cn".equals(widgets_type)) {//单行滚动商品
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_GOODS, module));
                } else if ("goods-r1c1b".equals(widgets_type)) {//单行大图
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"goods-r1c1b".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_LARGE;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("goods-r1c1s".equals(widgets_type)) {//单行小图
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"goods-r1c1s".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_SMALL;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("multi-coupons".equals(widgets_type)) {//优惠劵
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
                } else if ("groupon".equals(widgets_type)) {//联盛团
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP, module));
                } else if ("goods".equals(widgets_type)) {//一行两列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if(/*"goods".equals(lastCmsType)*/id == module.getId()){
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C2;
                    }else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("seckill".equals(widgets_type)) {//秒杀
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SEC_KILL, module));
                } else if ("shop-single-carousel".equals(widgets_type)) {//店铺轮播
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SHOP_BANNER, module));
                } else if ("spacing".equals(widgets_type)) {//辅助空白
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.BLANK_SPACE, module));
                } else if ("rich-text".equals(widgets_type)) {//富文本
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
                } /*else {
                    //默认
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DEFAULT_TYPE, module));
                }*/
            }
            if(lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C3 || lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS
                    || lastCmsTypeNum == CmsHomeAdapter.RECTANGLE_SHOP || lastCmsTypeNum == CmsHomeAdapter.SHOP_LIST
                    || lastCmsTypeNum == CmsHomeAdapter.SINGLE_LARGE || lastCmsTypeNum == CmsHomeAdapter.SINGLE_SMALL
                    || lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C2){

            }else {
                //当不是这些分页在最后一页，显示没有更多了。。
                mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
                mCmsHomeAdapter.setOnLoadMoreListener(() -> {
                });
            }
        }

        return multiItems;
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int bannerHeight = ScreenUtil.dp2px(240);
            final int screenHeight = ScreenUtil.getDisplayHeight();
            int totalDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() -1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
                    //滑动到底部,通知去加载
                    mCmsHomeAdapter.load(lastCmsTypeNum);
                }

            }
        };
    }

    /**
     * 刷新数据
     */
    public void refreshWidgetsData() {
        getWidgetsInfo();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCmsHomeAdapter != null){
            mCmsHomeAdapter.stopVideo();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mCmsHomeAdapter != null){
            mCmsHomeAdapter.stopVideo();
        }
    }

    public void stopVideo(){
        if (mCmsHomeAdapter != null){
            mCmsHomeAdapter.stopVideo();
        }
    }

}
