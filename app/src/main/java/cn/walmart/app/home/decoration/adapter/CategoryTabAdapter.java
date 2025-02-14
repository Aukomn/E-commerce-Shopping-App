package cn.walmart.app.home.decoration.adapter;

import android.annotation.SuppressLint;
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
    private TemplateVariableBean templateVariableBean;

    public CategoryTabAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        LinearLayout llTabs = holder.getView(R.id.llTabs);
        rvCategoryFilter = holder.getView(R.id.rvCategoryFilter);
        AppCompatImageView ivTabArrow = holder.getView(R.id.ivTabArrow);
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        templateVariableBean = module.getTemplateVariable();
        String pageBgColor = templateVariableBean.getBackgroundColor();
        if (!StringUtil.isEmpty(pageBgColor)) {
            llTabs.setBackgroundColor(Color.parseColor(pageBgColor));
        }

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
            threeColumnsTitle.setId(tabs.get(i).getId());
            threeColumnsTitle.setModuleId(tabs.get(i).getModules().get(0).getId());
            allCate.add(threeColumnsTitle);
        }
        ivTabArrow.setOnClickListener(v -> {
            addClickEvent(ivTabArrow,allCate,-1);
        });
        mCategoryAdapter = new CategoryTabItemAdapter(allCate);
        mCategoryAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            ThreeColumnsTitle bean = mCategoryAdapter.getData().get(i);
            if (bean.getCheck()){
                return;
            }
            selectTab(i);
            addClickEvent(view, bean.getModuleId(), i);
        });
        rvCategoryFilter.setAdapter(mCategoryAdapter);
        smoothScrollToPos(defaultTab);

    }

    public void selectTab(int i){
        if (mCategoryAdapter != null && mCategoryAdapter.getData() != null && mCategoryAdapter.getData().size() > i){
            smoothScrollToPos(i);
            mCategoryAdapter.getData().forEach(data-> data.setCheck(false));
            mCategoryAdapter.getData().get(i).setCheck(true);
            templateVariableBean.setDefaultTab(i);
            mCategoryAdapter.notifyDataSetChanged();
        }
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
    @SuppressLint("NotifyDataSetChanged")
    public void setSelectTab(String title) {
        if (rvCategoryFilter != null && mCategoryAdapter != null) {
            for (int i = 0; i < mCategoryAdapter.getData().size(); i++) {
                ThreeColumnsTitle tab = mCategoryAdapter.getData().get(i);
                if (tab.getCheck() && !title.equals(tab.getTitle())) {
                    tab.setCheck(false);
                }
                if (title.equals(tab.getTitle())) {
                    tab.setCheck(true);
                }
            }
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_tabs, viewGroup);
    }

}
