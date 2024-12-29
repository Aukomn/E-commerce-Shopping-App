package cn.walmart.app.platform.home.provider;


import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.provider.BaseItemProvider;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.adapter.MainNavAdapter;
import cn.walmart.app.platform.home.adapter.MainNavigationListAdapter;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.ListBean;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.RefBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.GridItemDecoration;
import cn.walmart.app.widget.HorizontalGridLayoutDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * 首页金刚区组件（大金刚+小金刚）
 */
public class MainNavigationProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    public MainNavigationProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_FUNC_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_main_nav;
    }
    @Override
    public void convert(@NonNull BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        String pageBgColor = item.getModuleListBean().getPageBgColor();
        if (!StringUtil.isEmpty(pageBgColor)) {
            //helper.setBackgroundColor(R.id.ly_func_bg, Color.parseColor(pageBgColor));
        }
        LinearLayout llView = helper.getView(R.id.llMainNav);
        RelativeLayout rlHeadView = helper.getView(R.id.rlHeadView);
        RelativeLayout ly_nav = helper.getView(R.id.ly_nav);
        ImageView ivBg = helper.getView(R.id.iv_navigation_bg);
        RecyclerView rvBig = helper.getView(R.id.rv_big_function);
        RecyclerView rvSmall = helper.getView(R.id.rv_small_function);
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        //获取整体主题样式
        int bgMarginTop = Integer.parseInt(data.getMarginTop());
        int bgMarginBottom = Integer.parseInt(data.getMarginBottom());
        int bgMarginHor = Integer.parseInt(data.getPageMargin());//左右边距
        int bgStyle = data.getBgStyle();
        ViewGroup.MarginLayoutParams bgLayoutParams = (ViewGroup.MarginLayoutParams) llView.getLayoutParams();
        if (bgMarginHor > 0) {
            bgLayoutParams.leftMargin = ScreenUtil.dp2px(bgMarginHor);
            bgLayoutParams.rightMargin = ScreenUtil.dp2px(bgMarginHor);
        }
        if (bgMarginTop > 0) {
            bgLayoutParams.topMargin = ScreenUtil.dp2px(bgMarginTop);
        }
        if (bgMarginBottom > 0) {
            bgLayoutParams.bottomMargin = ScreenUtil.dp2px(bgMarginBottom);
        }
        if (bgStyle == 2) {
            String bgImg = data.getBgImg();
            Glide.with(mContext).load(bgImg).into(ivBg);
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
            //设置大金刚区数据
            if (row > 0 && bigList.size() > 0) {
                int clo = ((bigList.size() - 1) / row) + 1;//每行显示的最大数量
                rvBig.setVisibility(View.VISIBLE);
                MainNavigationListAdapter listAdapter = new MainNavigationListAdapter(clo, new MainNavigationListAdapter.MainNavOnClick() {
                    @Override
                    public void onClick(MainNavAdapterBean bean) {
                        LinkDataUtil.setLinkClick(mFragment, bean.getLink());
                    }
                });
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
                    smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small2);
                }else{
                    GridLayoutManager lm = new GridLayoutManager(mContext,smallList.size(), RecyclerView.VERTICAL,false);
                    rvSmall.setLayoutManager(lm);
                    if (rvSmall.getItemDecorationCount() == 0){
                        GridItemDecoration itemDecoration = new GridItemDecoration(getHorizontalSpace(smallList.size()),0);
                        rvSmall.addItemDecoration(itemDecoration);
                    }
                    smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small);
                }
                smallAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    MainNavAdapterBean bean = smallAdapter.getData().get(i);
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

