package cn.walmart.app.order.aftersales.dialog;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;

public class SelectTimeAdapter   extends BaseQuickAdapter<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO, BaseViewHolder> {
    public SelectTimeAdapter() {
        super(R.layout.item_selecttime);
    }
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, SelectTimeBean.DataDTO.ArriveStoreTimeListDTO arriveStoreTimeListDTO) {
      try {
          TextView  tv_time= baseViewHolder.getView(R.id.tv_time);
          tv_time.setText(arriveStoreTimeListDTO.getTimeStr());
        ImageView iv_checked= baseViewHolder.getView(R.id.iv_checked);
           if(arriveStoreTimeListDTO.isCanChoice()){
               iv_checked.setVisibility(View.VISIBLE);
               tv_time.setTextColor(Color.parseColor("#0787F3"));
           }else {
               iv_checked.setVisibility(View.GONE);
               tv_time.setTextColor(Color.parseColor("#111314"));
           }

      }catch (Exception e){
          e.printStackTrace();
      }
    }
}
