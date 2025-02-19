package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.HorizontalGridLayoutDecoration;
import cn.walmart.app.wemwidget.LinkBean;

/**
 * 新人尝鲜价组件
 */
public class CustomerNewTryBuyAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    private RecyclerView rvList;
    private CustomerNewTryBuyGoodsAdapter mGoodsAdapter;

    public CustomerNewTryBuyAdapter(int viewType) {
        super(viewType);
    }

    public CustomerNewTryBuyGoodsAdapter getGoodsAdapter(){
        return mGoodsAdapter;
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        if (item != null && item.getEngineList() != null && !item.getEngineList().isEmpty()) {

            List<GoodModuleDataBean.ListObj> mGoodsList = (List<GoodModuleDataBean.ListObj>) item.getEngineList();

            LinearLayout llTabs = holder.getView(R.id.ll_shop_list_bg);
            rvList = holder.getView(R.id.rvList);
            ReleasePageBean.ModuleListBean module = item.getModuleListBean();
            TemplateVariableBean templateVariableBean = module.getTemplateVariable();
            String pageBgColor = templateVariableBean.getBackgroundColor();
            if (!StringUtil.isEmpty(pageBgColor)) {
                llTabs.setBackgroundColor(Color.parseColor(pageBgColor));
            }
            setProviderTitle(holder, templateVariableBean);
            int row = templateVariableBean.getRowNum();
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), row, RecyclerView.HORIZONTAL, false);
            rvList.setLayoutManager(gridLayoutManager);
            if (rvList.getItemDecorationCount() == 0) {
                rvList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), ScreenUtil.dp2px(4f), row));
            }
            mGoodsAdapter = new CustomerNewTryBuyGoodsAdapter(mGoodsList);
            rvList.setItemAnimator(null);
            mGoodsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodModuleDataBean.ListObj item = mGoodsAdapter.getData().get(i);
                    addClickEvent(view, item, i);
                }
            });
            rvList.setAdapter(mGoodsAdapter);
        }
    }

    /**
     * 设置标题
     */
    private void setProviderTitle(EngineViewHolder helper, TemplateVariableBean templateVariableBean) {
        if (helper == null || templateVariableBean == null) return;
        LinearLayout ll_shop_list_bg = helper.getView(R.id.ll_shop_list_bg);
        try {
            int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getMarginTop())) ? "0" : templateVariableBean.getMarginTop());
            int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getMarginBottom())) ? "0" : templateVariableBean.getMarginBottom());
            int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getPageMargin())) ? "0" : templateVariableBean.getPageMargin());//左右边距
            ll_shop_list_bg.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
        } catch (Exception e) {
            e.printStackTrace();
        }
        boolean isShowTitle = templateVariableBean.getShowTitle();//是否显示标题
        ConstraintLayout clTitle = helper.getView(R.id.clTitle);
        if (isShowTitle) {
            //标题
            ImageView ivTitle = helper.getView(R.id.ivTitle);
            TextView tvTitle = helper.getView(R.id.tvTitle);
            int titleStyle = templateVariableBean.getTitleStyle();//标题样式
            if (titleStyle == 2) {
                String titleImg = templateVariableBean.getTitleImg();//标题图片
                Glide.with(getContext()).load(titleImg).into(ivTitle);
                tvTitle.setVisibility(View.GONE);
                ivTitle.setVisibility(View.VISIBLE);
            } else {
                String titleText = templateVariableBean.getTitleText();//标题
                String titleColor = templateVariableBean.getTitleColor();//标题颜色
                tvTitle.setTextColor(Color.parseColor(titleColor));
                tvTitle.setText(titleText);
                tvTitle.setVisibility(View.VISIBLE);
                ivTitle.setVisibility(View.GONE);
            }
            //跳转链接
            boolean isShowLink = templateVariableBean.isShowLink();//是否显示标题
            TextView tvMore = helper.getView(R.id.tvMore);
            if (isShowLink) {
                LinkBean linkBean = templateVariableBean.getLink();//跳转链接
                String linkColor = templateVariableBean.getLinkColor();//链接颜色
                tvMore.setTextColor(Color.parseColor(linkColor));
                tvMore.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        addClickEvent(v, linkBean, 0);
                    }
                });
                tvMore.setVisibility(View.VISIBLE);
            } else {
                tvMore.setVisibility(View.GONE);
            }
            clTitle.setVisibility(View.VISIBLE);
        } else {
            clTitle.setVisibility(View.GONE);
        }
    }


    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_customer_new_try, viewGroup);
    }

}
