package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TabsBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.CenterSmoothScroller;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;

/**
 * 页签组件
 */
public class CategoryTabAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    private RecyclerView rvCategoryFilter;
    private CategoryTabItemAdapter mCategoryAdapter;

    public CategoryTabAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        LinearLayout llTabs = holder.getView(R.id.llTabs);
        rvCategoryFilter = holder.getView(R.id.rvCategoryFilter);
        AppCompatImageView ivTabArrow = holder.getView(R.id.ivTabArrow);
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        String pageBgColor = templateVariableBean.getBackgroundColor();
        if (!StringUtil.isEmpty(pageBgColor)) {
            llTabs.setBackgroundColor(Color.parseColor(pageBgColor));
        }
        ivTabArrow.setOnClickListener(v -> {
            // TODO: 2025/1/16 显示首页顶部分栏
        });
        //默认选中的tab项
        int defaultTab = templateVariableBean.getDefaultTab();
        List<TabsBean> tabs = templateVariableBean.getTabs();
        if (rvCategoryFilter.getItemDecorationCount() == 0) {
            rvCategoryFilter.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                    .colorResId(R.color.color_transparent)
                    .sizeResId(R.dimen.dp_3)
                    .build());
        }
        ArrayList<ThreeColumnsTitle> allCate = new ArrayList();
        for (int i = 0; i < tabs.size(); i++) {
            ThreeColumnsTitle threeColumnsTitle = new ThreeColumnsTitle(tabs.get(i).getTitle(), tabs.get(i).getSubtitle(), i == defaultTab);
            threeColumnsTitle.setPic(tabs.get(i).getPic());
            allCate.add(threeColumnsTitle);
        }

        mCategoryAdapter = new CategoryTabItemAdapter(allCate);
        mCategoryAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            smoothScrollToPos(i);
            setSelectTab(allCate.get(i).getTitle());
            templateVariableBean.setDefaultTab(i);
            //refreshThreeColumns(tabsBean);
            // TODO: 2025/1/16 DC Home  更新首页分栏和对应商品瀑布流
            addClickEvent(view, tabs.get(i).getModules().get(0).getId(), i);
        });
        rvCategoryFilter.setAdapter(mCategoryAdapter);
        smoothScrollToPos(defaultTab);

    }

    private void smoothScrollToPos(int pos) {
        if (rvCategoryFilter != null && pos != RecyclerView.NO_POSITION) {
            CenterSmoothScroller scroller = new CenterSmoothScroller(rvCategoryFilter.getContext());
            scroller.setTargetPosition(pos);
            RecyclerView.LayoutManager layoutManager = rvCategoryFilter.getLayoutManager();
            if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
                layoutManager.startSmoothScroll(scroller);
            }
        }
    }

    //改变选中的tab
    public void setSelectTab(String title) {
        if (rvCategoryFilter != null && mCategoryAdapter != null) {
            for (int i = 0; i < mCategoryAdapter.getData().size(); i++) {
                ThreeColumnsTitle tab = mCategoryAdapter.getData().get(i);
                if (tab.getCheck() && !title.equals(tab.getTitle())) {
                    tab.setCheck(false);
                    mCategoryAdapter.notifyItemChanged(i);
                }
                if (title.equals(tab.getTitle())) {
                    tab.setCheck(true);
                    mCategoryAdapter.notifyItemChanged(i);
                }
            }

        }
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_tabs, viewGroup);
    }

}
