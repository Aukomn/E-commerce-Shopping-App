package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.listener.AdapterViewAttachedToWindow;
import cn.walmart.app.wemhome.adapter.MainNavAdapter;
import cn.walmart.app.wemhome.adapter.MainNavigationListAdapter;
import cn.walmart.app.wemhome.bean.ListBean;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemwidget.GridItemDecoration;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;

/**
 * 金刚区组件
 */
public class MainNavigationAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {
    private BaseFragment mFragment;
    private int mPosition;
    private String componentName;

    public MainNavigationAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        mPosition = holder.getLayoutPosition();
        RelativeLayout rlMainNav = holder.getView(R.id.rlMainNav);
        ImageView ivHead = holder.getView(R.id.rlHeadView);
        View vTop = holder.getView(R.id.vTop);
        CardView cardMainNav = holder.getView(R.id.cardMainNav);
        ImageView ivMainNavBg = holder.getView(R.id.ivMainNavBg);
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        if (data.getList() != null && !data.getList().isEmpty()) {
            rlMainNav.setVisibility(View.VISIBLE);
            //获取整体主题样式
            //  TODO 移除头部padding
//            int bgMarginHor = Integer.parseInt(data.getPageMargin());//左右边距
//            int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(data.getMarginTop())) ? "0" : data.getMarginTop());
//            int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(data.getMarginBottom())) ? "0" : data.getMarginBottom());
//            rlMainNav.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
            int bgStyle = data.getBgStyle();
            if (bgStyle == 2) {
                String bgImg = data.getBgImg();
                int width = cardMainNav.getWidth() > 0 ? cardMainNav.getWidth() : ScreenUtils.getScreenWidth() - ScreenUtils.dp2px(16);
                Glide.with(getContext()).load(bgImg + getImageWebpUrl() + width).into(ivMainNavBg);
            } else {
                String bgColor = data.getBgColor();
                if (bgColor.contains("linear-gradient")) {
                    Drawable drw = ColorUtil.parseLinearGradient(bgColor);
                    Glide.with(getContext()).load(drw).into(ivMainNavBg);
                } else {
                    int c = ColorUtil.hex2Int(bgColor, Color.parseColor("#ffffff"));
                    Glide.with(getContext()).load(c).into(ivMainNavBg);
                }
            }
            //是否显示卡片头
            boolean isShowHead = data.isShowPageHeader();
            if (isShowHead) {
                ivHead.setVisibility(View.VISIBLE);
                vTop.setVisibility(View.VISIBLE);
            } else {
                ivHead.setVisibility(View.GONE);
                vTop.setVisibility(View.GONE);
            }
            HorizontalScrollView horizontalScroll = holder.getView(R.id.horizontalScroll);
            RecyclerView rvMainNavBig = holder.getView(R.id.rvMainNavBig);
            RecyclerView rvMainNavSmall = holder.getView(R.id.rvMainNavSmall);
            fixData(data, rvMainNavBig, rvMainNavSmall);
        } else {
            rlMainNav.setVisibility(View.GONE);
        }
    }

    private void fixData(TemplateVariableBean data, RecyclerView rvBig, RecyclerView rvSmall) {
        //获取字体数据
        String fontColor = data.getColor();
        int fontSize = data.getFontSize() / 2;
        //遍历处理数据
        if (data.getList() != null && !data.getList().isEmpty()) {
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
            initBigMainNav(rvBig, row, bigList);
            initSmallMainNav(rvSmall, smallList, bigList.size());
        }
    }

    //设置大金刚区数据
    private void initBigMainNav(RecyclerView rvBig, int row, ArrayList<MainNavAdapterBean> bigList) {
        if (row > 0 && bigList.size() > 0) {
            int clo = ((bigList.size() - 1) / row) + 1;//每行显示的最大数量
            rvBig.setVisibility(View.VISIBLE);
            MainNavigationBigAdapter listAdapter = new MainNavigationBigAdapter(clo, new MainNavigationBigAdapter.MainNavOnClick() {
                @Override
                public void onClick(MainNavAdapterBean bean, int position) {
                    addClickEvent(null, bean.getLink(), position);
                    addBuriedPointEvent(null, bean, mPosition,position,true);
                }

                @Override
                public void onAttach(MainNavAdapterBean bean, int position) {
                    addBuriedPointEvent(null, bean, mPosition,position,false);
                }
            });
            rvBig.setLayoutManager(new NoScrollLayoutManager(getContext()));
            rvBig.setAdapter(listAdapter);
            //根据行数，将list拆分为多个list
            int start = -1;
            ArrayList<List<MainNavAdapterBean>> bigListList = new ArrayList<>();
            for (int r = 1; r <= row; r++) {
                ArrayList<MainNavAdapterBean> list = new ArrayList<>();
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
    }

    //设置小金刚区数据
    private void initSmallMainNav(RecyclerView rvSmall, ArrayList<MainNavAdapterBean> smallList, int bigListSize) {
        if (smallList.isEmpty()) {
            rvSmall.setVisibility(View.GONE);
        } else {
            MainNavItemAdapter smallAdapter;
            rvSmall.setVisibility(View.VISIBLE);
            AdapterViewAttachedToWindow viewListener = new AdapterViewAttachedToWindow() {
                @Override
                public void onAttach(Object bean, int position) {
                    addBuriedPointEvent(null, bean, mPosition,bigListSize + position,false);
                }
            };
            if (smallList.size() > 5) {
                LinearLayoutManager lm = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
                rvSmall.setLayoutManager(lm);
                smallAdapter = new MainNavItemAdapter(R.layout.wem_item_widgets_main_nav_small2, viewListener);
            } else {
                GridLayoutManager lm = new GridLayoutManager(getContext(), smallList.size(), RecyclerView.VERTICAL, false);
                rvSmall.setLayoutManager(lm);
                if (rvSmall.getItemDecorationCount() == 0) {
                    GridItemDecoration itemDecoration = new GridItemDecoration(getHorizontalSpace(smallList.size()), 0);
                    rvSmall.addItemDecoration(itemDecoration);
                }
                smallAdapter = new MainNavItemAdapter(R.layout.wem_item_widgets_main_nav_small, viewListener);
            }
            smallAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                MainNavAdapterBean bean = smallAdapter.getData().get(i);
                addBuriedPointEvent(null, bean, mPosition,bigListSize + i,true);
                addClickEvent(view, bean.getLink(), i);
            });
            rvSmall.setAdapter(smallAdapter);
            smallAdapter.setNewData(smallList);
        }
    }

    /**
     * 获取水平方向的空白
     */
    private int getHorizontalSpace(int count) {
        //每个item的宽度
        int itemWidth = getContext().getResources().getDimensionPixelSize(R.dimen.dp_50);
        //RecyclerView左右间距的宽度
        int spaceWidth = getContext().getResources().getDimensionPixelSize(R.dimen.dp_40);
        int screenWidth = ScreenUtils.getScreenWidth();
        //除以2是3个item，2个空白间距
        return (screenWidth - count * itemWidth - 2 * spaceWidth) / (count - 1);
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_main_nav, viewGroup);
    }
}
