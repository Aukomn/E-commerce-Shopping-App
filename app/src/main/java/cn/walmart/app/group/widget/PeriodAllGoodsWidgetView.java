package cn.walmart.app.group.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;


import cn.walmart.app.R;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import me.yokeyword.fragmentation.SupportFragment;

//每期团购所有商品
public class PeriodAllGoodsWidgetView extends LinearLayout {

    private SupportFragment mFragment;

    public PeriodAllGoodsWidgetView(@NonNull Context context) {
        super(context);
    }

    public PeriodAllGoodsWidgetView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PeriodAllGoodsWidgetView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

}
