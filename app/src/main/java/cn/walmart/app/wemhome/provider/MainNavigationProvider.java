package cn.walmart.app.wemhome.provider;


import static cn.walmart.app.wemutil.LinkDataUtil.getLinkValue;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.provider.BaseItemProvider;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.adapter.MainNavAdapter;
import cn.walmart.app.wemhome.adapter.MainNavigationListAdapter;
import cn.walmart.app.wemhome.bean.ListBean;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.GridItemDecoration;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;
import cn.walmart.app.wemwidget.RefBean;

/**
 * 首页金刚区组件（大金刚+小金刚）
 */
public class MainNavigationProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private int mPosition;
    private String componentName = "图文导航";

    public MainNavigationProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_FUNC_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.wem_provider_widgets_main_nav;
    }
    @Override
    public void convert(@NonNull BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        String pageBgColor = item.getModuleListBean().getPageBgColor();
        if (!TextUtils.isEmpty(pageBgColor)) {
            //helper.setBackgroundColor(R.id.ly_func_bg, Color.parseColor(pageBgColor));
        }
        LinearLayout llView = helper.getView(R.id.llMainNav);
        ImageView rlHeadView = helper.getView(R.id.rlHeadView);
        RelativeLayout ly_nav = helper.getView(R.id.ly_nav);
        ImageView ivBg = helper.getView(R.id.iv_navigation_bg);
        RecyclerView rvBig = helper.getView(R.id.rv_big_function);
        RecyclerView rvSmall = helper.getView(R.id.rv_small_function);
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        mPosition = position;
        componentName = data.getCustomName();
        //获取整体主题样式
        int bgMarginHor = Integer.parseInt(data.getPageMargin());//左右边距
        int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(data.getMarginTop()))? "0":data.getMarginTop());
        int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(data.getMarginBottom()))? "0":data.getMarginBottom());
        llView.setPadding(0,ScreenUtil.dp2px(bgMarginTop),0,ScreenUtil.dp2px(bgMarginBottom));
        int bgStyle = data.getBgStyle();
        if (bgStyle == 2) {
            String bgImg = data.getBgImg();
            int width = ivBg.getWidth() > 0 ? ivBg.getWidth() : ScreenUtils.getScreenWidth() - ScreenUtils.dp2px(16);
            Glide.with(mContext).load(AppCommonValueUtils.bigImageUrl(bgImg)).into(ivBg);
        } else {
            String bgColor = data.getBgColor();
            if (bgColor.contains("linear-gradient")) {
                Drawable drw = ColorUtil.parseLinearGradient(bgColor);
                Glide.with(mContext).load(drw).into(ivBg);
            } else {
                int c = ColorUtil.hex2Int(bgColor, Color.parseColor("#ffffff"));
                Glide.with(mContext).load(c).into(ivBg);
            }

        }
        //是否显示卡片头
        boolean isShowHead = data.isShowPageHeader();
        if (isShowHead) {
            rlHeadView.setVisibility(View.VISIBLE);
        } else {
            rlHeadView.setVisibility(View.GONE);
        }
        //获取字体数据
        String fontColor = data.getColor();
        int fontSize = data.getFontSize() / 2;
        //遍历处理数据
        if (data.getList() != null && data.getList().size() > 0) {
            llView.setVisibility(View.VISIBLE);
            int row = data.getRow();
            if (data.isShowAtom()) {
                row--;
            }
            int column = data.getColumn();
            //处理数据，获取大金刚区和小金刚区数据
            ArrayList<MainNavAdapterBean> bigList = new ArrayList();
            ArrayList<MainNavAdapterBean> smallList = new ArrayList();
            for (int i = 0; i < data.getList().size(); i++) {
                // 直接解析为JSONArray，然后转换为List<ListBean>
                JSONArray jsonArray = JSON.parseArray(data.getList().get(i));
                int index = jsonArray.size();
                if (data.isShowAtom()) {
                    index = jsonArray.size() - column;
                }
                for (int j = 0; j < jsonArray.size(); j++) {
                    ListBean bean = JSON.parseObject(jsonArray.get(j).toString(), ListBean.class);
                    if (bean != null && bean.getImg() != null && !bean.getImg().isEmpty() && bean.getOpen()) {
                        MainNavAdapterBean b = new MainNavAdapterBean();
                        b.setName(bean.getName());
                        b.setIcon(bean.getImg());
                        b.setLink(bean.getLink());
                        b.setShowMark(bean.isShowMark());
                        b.setMarkTitle(bean.getMarkTitle());
                        b.setMarkColor(bean.getMarkColor());
                        b.setMarkImg(bean.getMarkImg());
                        if (!TextUtils.isEmpty(fontColor)) {
                            b.setFontColor(fontColor);
                        }
                        if (fontSize > 0) {
                            b.setFontSize(fontSize);
                        }
                        if (j < index) {
                            bigList.add(b);
                        } else {
                            smallList.add(b);
                        }
                    }
                }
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
            //设置大金刚区数据
            if (row > 0 && bigList.size() > 0) {
                int clo = ((bigList.size() - 1) / row) + 1;//每行显示的最大数量
                rvBig.setVisibility(View.VISIBLE);
                MainNavigationListAdapter listAdapter = new MainNavigationListAdapter(clo, new MainNavigationListAdapter.MainNavOnClick() {
                    @Override
                    public void onClick(MainNavAdapterBean bean) {
                        LinkDataUtil.setLinkClick(mFragment, bean.getLink());
                    }
                },mPosition,componentName,path);
                rvBig.setLayoutManager(new NoScrollLayoutManager(mContext));
                rvBig.setAdapter(listAdapter);
                //根据行数，将list拆分为多个list
                int start = -1;
                ArrayList<List<MainNavAdapterBean>> bigListList = new ArrayList();
                for (int r = 1; r <= row; r++) {
                    ArrayList<MainNavAdapterBean> list = new ArrayList();
                    for (int index = 0; index < bigList.size(); index++) {
                        if (index > start && index < r * clo) {
                            start = index;
                            list.add(bigList.get(index));
                        }
                    }
                    bigListList.add(list);
                }
                listAdapter.setNewData(bigListList);
            } else {
                rvBig.setVisibility(View.GONE);
            }

            //设置小金刚区数据
            if (smallList.isEmpty()){
                rvSmall.setVisibility(View.GONE);
            }else{
                MainNavAdapter smallAdapter;
                rvSmall.setVisibility(View.VISIBLE);
                if (smallList.size() > 5){
                    LinearLayoutManager lm = new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false);
                    rvSmall.setLayoutManager(lm);
                    smallAdapter = new MainNavAdapter(R.layout.wem_item_widgets_main_nav_small2,bigList.size(),mPosition,componentName,path);
                }else{
                    GridLayoutManager lm = new GridLayoutManager(mContext,smallList.size(), RecyclerView.VERTICAL,false);
                    rvSmall.setLayoutManager(lm);
                    if (rvSmall.getItemDecorationCount() == 0){
                        GridItemDecoration itemDecoration = new GridItemDecoration(getHorizontalSpace(smallList.size()),0);
                        rvSmall.addItemDecoration(itemDecoration);
                    }
                    smallAdapter = new MainNavAdapter(R.layout.wem_item_widgets_main_nav_small,bigList.size(),mPosition,componentName,path);
                }
                smallAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    MainNavAdapterBean bean = smallAdapter.getData().get(i);
                    //点击埋点
                    ParamExt paramExt = new ParamExt();
                    paramExt.setComponent_id(BuriedHomeComponent.module_nav);
                    paramExt.setComponent_name(BuriedHomeComponent.module_name_nav);
                    paramExt.setComponent_index(mPosition+1);
                    paramExt.setComponent_title(componentName);
                    //小金刚需要加上大金刚的总数量？
//                    paramExt.setElement_index(i);
                    paramExt.setElement_index(bigList.size()+i+1);


                    paramExt.setElement_name(bean.getName());
                    if (bean.getLink()!= null){
                        paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(bean.getLink()));
                        paramExt.setTarget_page_id(LinkDataUtil.getLinkValue(bean.getLink(),"hermesId"));
                    }
                    if (bean.getLink() != null && "1".equals(bean.getLink().getType())){
                        ArrayList<ActivityInfo> activityInfos = new ArrayList<>();
                        ActivityInfo info = new ActivityInfo();
                        info.setActivity_id(getLinkValue(bean.getLink(),"hermesId"));
                        info.setActivity_name(getLinkValue(bean.getLink(),"title"));
                        info.setActivity_type(getLinkValue(bean.getLink(),"type"));
                        activityInfos.add(info);
                        paramExt.setActivity_info(activityInfos);
                    }

                    BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap,
                            BuriedPointConstant.type_tap+"_"+BuriedHomeComponent.module_nav,
                            paramExt,path);
                    //点击跳转
                    LinkDataUtil.setLinkClick(mFragment,bean.getLink());
                });
                rvSmall.setAdapter(smallAdapter);
                smallAdapter.setNewData(smallList);

                /*rvSmall.setLayoutManager(new NoScrollLayoutManager(mContext, RecyclerView.HORIZONTAL, false));
                MainNavAdapter smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small);
//                //计算item的间距
                int screenW = ScreenUtil.getDisplayWidth();
                int space = 0;
                int side = ScreenUtil.dp2px(12f);
                int itemWidth = ScreenUtil.dp2px(50f);
                if (smallList.size() > 5) {//UI显示五个半
                    space = (int) ((screenW - (side * 2) - (5.5 * itemWidth)) / 5);
                } else {
                    space = (screenW - (side * 2) - (5 * itemWidth)) / 4;
                }
                smallAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    MainNavAdapterBean bean = smallAdapter.getData().get(i);
                    LinkDataUtil.setLinkClick(mFragment, bean.getLink());
                });
                rvSmall.setAdapter(smallAdapter);
                rvSmall.addItemDecoration(new HorizontalGridLayoutDecoration(side, space));
                smallAdapter.setNewData(smallList);
                smallAdapter.notifyDataSetChanged();*/
            }

        }else {
            llView.setVisibility(View.GONE);
        }
    }
    /**
     * 获取水平方向的空白
     */
    private int getHorizontalSpace(int count){
        //每个item的宽度
        int itemWidth = mFragment.getResources().getDimensionPixelSize(R.dimen.dp_50);
        //RecyclerView左右间距的宽度
        int spaceWidth = mFragment.getResources().getDimensionPixelSize(R.dimen.dp_40);
        int screenWidth = getScreenWidth(mContext);
        //除以2是3个item，2个空白间距
        int horizontalSpace = (screenWidth - count * itemWidth - 2 * spaceWidth) / (count-1);
        return horizontalSpace;
    }

    private int getScreenWidth(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics metrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(metrics);
        return metrics.widthPixels;
    }

    private ArrayList<MainNavAdapterBean> setNavList(int size) {
        ArrayList<MainNavAdapterBean> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            MainNavAdapterBean b = new MainNavAdapterBean();
            b.setName("name" + i);
            b.setIcon("");
            LinkBean l = new LinkBean();
            RefBean r = new RefBean();
            r.setMmpId(2410170000000189L);
            List<RefBean> lf = new ArrayList<>();
            lf.add(r);
            l.setRef(lf);
            b.setLink(l);
            list.add(b);
        }
        return list;
    }
}

