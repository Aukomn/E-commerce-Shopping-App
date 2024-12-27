package cn.walmart.app.wemorder.aftersale.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.GlideUtils;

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
