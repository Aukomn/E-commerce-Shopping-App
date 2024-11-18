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

//每期团购所有商品item
public class PeriodAllGoodsItemView extends LinearLayout {

    private SupportFragment mFragment;

    public PeriodAllGoodsItemView(@NonNull Context context) {
        super(context);
    }

    public PeriodAllGoodsItemView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PeriodAllGoodsItemView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    public void setMultiItem(BaseViewHolderExt helper, GoodsSectionMultiItem item, SupportFragment fragment) {
        mFragment = fragment;
    }
}
