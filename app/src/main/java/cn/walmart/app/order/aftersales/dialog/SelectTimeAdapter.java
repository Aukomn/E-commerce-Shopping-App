package cn.walmart.app.order.aftersales.dialog;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;

public class SelectTimeAdapter   extends BaseQuickAdapter<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO, BaseViewHolder> {
    public SelectTimeAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, SelectTimeBean.DataDTO.ArriveStoreTimeListDTO arriveStoreTimeListDTO) {
      try {
        ImageView iv_checked= baseViewHolder.getView(R.id.iv_checked);
           if(arriveStoreTimeListDTO.isCanChoice()){
               iv_checked.setVisibility(View.VISIBLE);
           }else {
               iv_checked.setVisibility(View.GONE);
           }
       TextView  tv_time= baseViewHolder.getView(R.id.tv_time);
        tv_time.setText(arriveStoreTimeListDTO.getTimeStr());
      }catch (Exception e){
          e.printStackTrace();
      }
    }
}
