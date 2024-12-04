package cn.walmart.app.order.o2ohome.adapter;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;

public class StoreAfterSalesListorderAdapter extends BaseQuickAdapter<AfterOrderBean.DataDTO, BaseViewHolder> {
    public StoreAfterSalesListorderAdapter() {
        super(R.layout.item_storeaftersales);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, AfterOrderBean.DataDTO dataDTO) {

    }
}
