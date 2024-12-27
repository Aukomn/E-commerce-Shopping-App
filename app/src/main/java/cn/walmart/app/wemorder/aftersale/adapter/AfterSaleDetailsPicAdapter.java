package cn.walmart.app.wemorder.aftersale.adapter;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.aftersales.bean.OrderdetailreturnBean;
import cn.walmart.app.utils.GlideUtils;

public class AfterSaleDetailsPicAdapter extends BaseQuickAdapter<String, BaseViewHolder> {
    public AfterSaleDetailsPicAdapter() {
        super(R.layout.item_aftersaledetailspicadapter);
    }


    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, String s) {
         try {
             ImageView iv= baseViewHolder.getView(R.id.iv);
             baseViewHolder.itemView.setBackgroundResource(R.color.white);
             Glide.with(baseViewHolder.itemView.getContext()).load(s).apply(GlideUtils.circleCrop(8)).into(iv);

         }catch (Exception e){
             e.printStackTrace();
         }
    }
}
