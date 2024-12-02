package cn.walmart.app.order.o2ohome.adapter;

import android.graphics.Color;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;

public class ChooseAfterSalesSonAdapter extends BaseQuickAdapter<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO, BaseViewHolder> {
    public ChooseAfterSalesSonAdapter() {
        super(R.layout.item_chooseaftersalesson);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO proportionDTO) {
        try {
           TextView tv= baseViewHolder.getView(R.id.tv);

           if(proportionDTO.getProportion().equals("0.1")){
               tv.setText("退10%");
           }
            if(proportionDTO.getProportion().equals("0.3")){
                tv.setText("退30%");
            }
            if(proportionDTO.getProportion().equals("0.5")){
                tv.setText("退50%");
            }
            if(proportionDTO.getProportion().equals("1")){
                tv.setText("退全额");
            }

           if(proportionDTO.getCheck().equals("1")){
               tv.setBackgroundResource(R.drawable.shape_ffffff_0787f3_54);
               tv.setTextColor(Color.parseColor("#0787F3"));
           }else {
               tv.setBackgroundResource(R.drawable.shape_ffffff_54);
               tv.setTextColor(Color.parseColor("#111314"));
           }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
