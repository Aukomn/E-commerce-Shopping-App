package cn.walmart.app.globalshop.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.base.network.CouponBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

public class GlobalCouponsItemAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolderExt> {
    public GlobalCouponsItemAdapter(@Nullable List<CouponBean> data) {
        super(R.layout.global_coupon_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponBean item) {
        helper.setText(R.id.tv_coupon, item.useRule);
    }
}