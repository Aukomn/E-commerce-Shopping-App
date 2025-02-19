package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.GridLayoutManager;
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
import cn.walmart.app.wemwidget.recyclerview.CenterLinearLayoutManager;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;

/**
 * 页签组件
 */
public class CategoryTabAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    private RecyclerView rvCategoryFilter;
    private CategoryTabItemAdapter mCategoryAdapter;
    private TemplateVariableBean templateVariableBean;
    private CenterLinearLayoutManager rvLayoutManager;
    private boolean isScroll = true;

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
        ArrayList<ThreeColumnsTitle> allCate = new ArrayList();
        for (int i = 0; i < tabs.size(); i++) {
            ThreeColumnsTitle threeColumnsTitle = new ThreeColumnsTitle(tabs.get(i).getTitle(), tabs.get(i).getSubtitle(), i == defaultTab);
            threeColumnsTitle.setPic(tabs.get(i).getPic());
            threeColumnsTitle.setId(tabs.get(i).getId());
            threeColumnsTitle.setModuleId(tabs.get(i).getModules().get(0).getId());
            threeColumnsTitle.setTemplateVariableBean(tabs.get(i).getModules().get(0).getTemplateVariable());
            allCate.add(threeColumnsTitle);
        }
        if (allCate.size() > 4) {
            isScroll = true;
            ivTabArrow.setVisibility(View.VISIBLE);
            ivTabArrow.setOnClickListener(v -> {
                addClickEvent(llTabs, mCategoryAdapter.getData(), -1);
            });
            rvLayoutManager = new CenterLinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
            rvCategoryFilter.setLayoutManager(rvLayoutManager);
            if (rvCategoryFilter.getItemDecorationCount() == 0) {
                rvCategoryFilter.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                        .colorResId(R.color.color_transparent)
                        .sizeResId(R.dimen.dp_3)
                        .build());
            }
        } else {
            isScroll = false;
            ivTabArrow.setVisibility(View.GONE);
            rvCategoryFilter.setLayoutManager(new GridLayoutManager(getContext(), allCate.size()));
        }
        addClickEvent(llTabs, new Pair(allCate, pageBgColor), -2);
        mCategoryAdapter = new CategoryTabItemAdapter(allCate);
        mCategoryAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            ThreeColumnsTitle bean = mCategoryAdapter.getData().get(i);
            if (bean.getCheck()) {
                return;
            }
            selectTab(i);
            addClickEvent(llTabs, bean, i);
        });

        rvCategoryFilter.setAdapter(mCategoryAdapter);
        smoothScrollToPos(defaultTab);
    }

    public void selectTab(int index) {
        if (mCategoryAdapter != null && mCategoryAdapter.getData() != null && mCategoryAdapter.getData().size() > index) {
            int lastIndex = 0;
            for (int i = 0; i < mCategoryAdapter.getData().size(); i++) {
                if (mCategoryAdapter.getData().get(i).getCheck()) {
                    lastIndex = i;
                    mCategoryAdapter.getData().get(i).setCheck(false);
                }
                if (i == index) {
                    mCategoryAdapter.getData().get(i).setCheck(true);
                }
            }
            templateVariableBean.setDefaultTab(index);
//            mCategoryAdapter.notifyItemChanged(lastIndex);
//            mCategoryAdapter.notifyItemChanged(index);
            mCategoryAdapter.notifyDataSetChanged();
            smoothScrollToPos(index);
        }
    }

    private void smoothScrollToPos(int pos) {
        if (!isScroll) return;
        if (rvCategoryFilter != null && pos != RecyclerView.NO_POSITION) {
            new Handler().postDelayed(() -> rvLayoutManager.smoothScrollToPosition(rvCategoryFilter, new RecyclerView.State(), pos), 500);
            /*CenterSmoothScroller scroller = new CenterSmoothScroller(rvCategoryFilter.getContext());
            scroller.setTargetPosition(pos);
            RecyclerView.LayoutManager layoutManager = rvCategoryFilter.getLayoutManager();
            if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
                layoutManager.startSmoothScroll(scroller);
            }*/
        }
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_tabs, viewGroup);
    }

}
