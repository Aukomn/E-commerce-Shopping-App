package cn.walmart.app.group.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.network.CouponBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

public class PeriodCouponsItemAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolderExt> {
    public PeriodCouponsItemAdapter(@Nullable List<CouponBean> data) {
        super(R.layout.period_coupon_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponBean item) {
        helper.setText(R.id.tv_coupon, item.useRule);
    }
}