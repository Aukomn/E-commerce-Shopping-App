package com.yijiago.ecstore.group.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.bean.GoodsSectionMultiItem;
import com.yijiago.ecstore.platform.home.bean.NewWidgets;
import com.yijiago.ecstore.platform.home.widget.BannerView;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

//联盛团item
public class GroupWidgetView extends LinearLayout {

    private SupportFragment mFragment;

    public GroupWidgetView(@NonNull Context context) {
        super(context);
    }

    public GroupWidgetView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupWidgetView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    public void setMultiItem(BaseViewHolderExt helper, GoodsSectionMultiItem item, SupportFragment fragment) {
        mFragment = fragment;
        final NewWidgets.ParamsBean paramsBean = item.getParamsBean();
        final List<NewWidgets.ParamsBean.ItemBean> itemBeans = paramsBean.getItem();

        final BaseQuickAdapter mAdapter = new BaseQuickAdapter<NewWidgets.ParamsBean.ItemBean, BaseViewHolderExt>(
                R.layout.group_item, itemBeans) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, NewWidgets.ParamsBean.ItemBean item2) {
                GroupItemView itemView = (GroupItemView) helper.getConvertView();
                itemView.setMultiItem(helper, item, mFragment);
            }
        };

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_group_widget);
        if (recommendGoodsRV.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            recommendGoodsRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        recommendGoodsRV.setAdapter(mAdapter);
        recommendGoodsRV.setBackgroundColor(ColorUtil.hex2Int(paramsBean.getBgcolor()
                , getContext().getResources().getColor(R.color.color_f7f7f7)));
    }
}
