package cn.walmart.app.coupon.adapters;


import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import cn.walmart.app.R;
import cn.walmart.app.coupon.bean.MyCouponDetail2Bean;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;


public class MyCouponUseStoreListAdapter extends BaseQuickAdapter<MyCouponDetail2Bean.DataDTO.StoreListDTO, BaseViewHolderExt> {


    public MyCouponUseStoreListAdapter(@Nullable List<MyCouponDetail2Bean.DataDTO.StoreListDTO> data) {
        super(R.layout.mycoupon_use_store_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MyCouponDetail2Bean.DataDTO.StoreListDTO item) {
        helper.setText(R.id.tv1, item.getName());
        helper.setText(R.id.tv2, item.getAddress());
    }

}
