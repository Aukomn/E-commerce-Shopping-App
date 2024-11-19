package cn.walmart.app.platform.goods.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.base.network.CouponBean;
import cn.walmart.app.o2ohome.goods.bean.PromotionBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

public class CouponsItemAdapter extends BaseQuickAdapter<CouponBean, BaseViewHolderExt> {
    public CouponsItemAdapter(@Nullable List<CouponBean> data) {
        super(R.layout.platform_goods_detail_promotions_coupon_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CouponBean item) {
        if (item.hasRandom == 1){
            helper.setText(R.id.tv_coupon, "随机金额券");
        }else {
            helper.setText(R.id.tv_coupon, item.useRule);
        }
    }
}