package cn.walmart.app.wemorder.aftersale.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.orderbean.AfterOrderBean;

public class StoreAfterSalesListorderAdapter extends BaseQuickAdapter<AfterOrderBean.DataDTO, BaseViewHolder> {
    public StoreAfterSalesListorderAdapter() {
        super(R.layout.item_storeaftersales);
    }


    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, AfterOrderBean.DataDTO dataDTO) {

    }
}
