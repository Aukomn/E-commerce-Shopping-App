package cn.walmart.app.order.o2ohome.adapter;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;

public class OnLineAfterSalesListorderAdapter extends BaseQuickAdapter<AfterOrderBean.DataDTO, BaseViewHolder> {
    public OnLineAfterSalesListorderAdapter() {
        super(R.layout.item_onlineaftersaleslistorder);
    }

    //tv_state tv_id
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, AfterOrderBean.DataDTO dataDTO) {
        try {
            TextView tv_applyTime = baseViewHolder.getView(R.id.tv_applyTime);
            TextView tv_apply = baseViewHolder.getView(R.id.tv_apply);
            TextView tv_money = baseViewHolder.getView(R.id.tv_money);
            TextView tv_state = baseViewHolder.getView(R.id.tv_state);
            TextView tv_number = baseViewHolder.getView(R.id.tv_number);

            TextView tv_id = baseViewHolder.getView(R.id.tv_id);
            tv_id.setText("id="+dataDTO.getId()+"\n,orderCode="+dataDTO.getOrderCode());
            RecyclerView pic_ry = baseViewHolder.getView(R.id.pic_ry);
            tv_number.setText("共"+dataDTO.getReturnProduct().size()+"件");
            tv_money.setText("¥"+dataDTO.getApplyUnionReturnAmount());
            if (!dataDTO.getReturnProduct().isEmpty() && dataDTO.getReturnProduct().size() > 0) {
                pic_ry.setLayoutManager(new LinearLayoutManager(baseViewHolder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
                StoreAfterListSonAdapter storeAfterListSonAdapter = new StoreAfterListSonAdapter();
                pic_ry.setAdapter(storeAfterListSonAdapter);
                storeAfterListSonAdapter.setNewData(dataDTO.getReturnProduct());
                pic_ry.setVisibility(View.VISIBLE);
            } else {
                pic_ry.setVisibility(View.GONE);
            }
            tv_applyTime.setText(dataDTO.getApplyTime());
            TextView tv_type = baseViewHolder.getView(R.id.tv_type);
            tv_type.setText(dataDTO.getTypeStr());
            tv_state.setText(dataDTO.getReturnStatusStr());

            if(dataDTO.getReturnStatus()==4000){
                tv_apply.setText("取消申请");
            }
            if(dataDTO.getReturnStatus()==4020){
                tv_apply.setText("重新申请");
            }
            if(dataDTO.getReturnStatus()==4041){
                tv_apply.setText("重新申请");
            }
            if(dataDTO.getReturnStatus()==9000){
                tv_apply.setText("重新申请");
            }
            baseViewHolder.addOnClickListener(R.id.cl_itemOnclick);
            baseViewHolder.addOnClickListener(R.id.tv_apply);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
