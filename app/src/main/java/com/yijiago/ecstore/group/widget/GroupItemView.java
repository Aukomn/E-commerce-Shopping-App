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
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

//联盛团item
public class GroupItemView extends LinearLayout {

    private SupportFragment mFragment;

    public GroupItemView(@NonNull Context context) {
        super(context);
    }

    public GroupItemView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupItemView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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

        helper.setGone(R.id.rv_recommendation_goods, itemBeans != null && !itemBeans.isEmpty());

        final BaseQuickAdapter mAdapter = new BaseQuickAdapter<NewWidgets.ParamsBean.ItemBean, BaseViewHolderExt>(
                R.layout.fragment_widgets_goods_three_columns_item2, itemBeans) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, NewWidgets.ParamsBean.ItemBean item) {
                final boolean isSoldOut = item.getRealStore() <= 0;
                helper.loadImage(R.id.iv_recommend_goods_picture, getContext(), item.getImage_default_id())
                        .setTextFormatPrice(R.id.tv_recommend_goods_price, item.getCurrentPrice())
                        .setImageResource(R.id.iv_recommend_hot_label, item.getGoodsLabel())
                        .setText(R.id.tv_recommend_goods_description, item.getTitle())
                        .setVisible(R.id.iv_recommend_goods_state, isSoldOut)
                        .setVisible(R.id.tv_active_discount, !TextUtils.isEmpty(item.getGoodsActiveDescLabel()))
                        .setText(R.id.tv_active_discount, item.getGoodsActiveDescLabel())
                        .setOnClickListener(R.id.ly_item, v -> {
                            //((SupportFragment) mFragment).start(GoodsDetailWrapFragment.newInstance(item.getItem_id()));
                        });
            }
        };

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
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
