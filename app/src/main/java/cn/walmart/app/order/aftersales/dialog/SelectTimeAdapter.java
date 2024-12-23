package cn.walmart.app.order.aftersales.dialog;

import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import cn.walmart.app.R;

public class SelectTimeAdapter   extends BaseQuickAdapter<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO, BaseViewHolder> {
    public SelectTimeAdapter() {
        super(R.layout.item_selecttime);
    }
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, SelectTimeBean.DataDTO.ArriveStoreTimeListDTO arriveStoreTimeListDTO) {
      try {
          ConstraintLayout ll_timeView=baseViewHolder.getView(R.id.ll_timeView);
          TextView  tv_time= baseViewHolder.getView(R.id.tv_time);
          tv_time.setText(arriveStoreTimeListDTO.getTimeStr());
//          Calendar calendar = Calendar.getInstance();
//          Date currentTime = calendar.getTime();
//          SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//          Date   anotherTime = sdf.parse(arriveStoreTimeListDTO.getTimeList().get(1));
//          int result = currentTime.compareTo(anotherTime);
//          if(result < 0) {
//              ll_timeView.setVisibility(View.VISIBLE);
//          }else {
//              ll_timeView.setVisibility(View.GONE);
//          }
          Log.d("====isCanChoice==","=="+arriveStoreTimeListDTO.isCanChoice());
          if(arriveStoreTimeListDTO.isCanChoice()) {
              ll_timeView.setVisibility(View.VISIBLE);
          }else {
              ll_timeView.setVisibility(View.GONE);
          }
        ImageView iv_checked= baseViewHolder.getView(R.id.iv_checked);
           if(arriveStoreTimeListDTO.getXZcanChoice()){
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
