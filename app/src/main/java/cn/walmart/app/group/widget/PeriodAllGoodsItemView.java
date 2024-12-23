package cn.walmart.app.group.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.walmart.app.platform.home.bean.GoodsSectionMultiItem;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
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
