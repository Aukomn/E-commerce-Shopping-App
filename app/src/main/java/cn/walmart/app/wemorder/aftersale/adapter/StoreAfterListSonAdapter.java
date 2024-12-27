package cn.walmart.app.wemorder.aftersale.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.orderbean.AfterOrderBean;
import cn.walmart.app.wemutil.GlideUtils;

public class StoreAfterListSonAdapter  extends BaseQuickAdapter<AfterOrderBean.DataDTO.ReturnProductDTO, BaseViewHolder> {
    public StoreAfterListSonAdapter() {
        super(R.layout.item_storeafterlistson);
    }
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, AfterOrderBean.DataDTO.ReturnProductDTO returnProductDTO) {
              try {
                ImageView imageView= baseViewHolder.getView(R.id.iv);
                String productPicPath=  returnProductDTO.getProductPicPath();

                  if(returnProductDTO.getOrderSource()==19){
                      imageView.setImageResource(R.mipmap.shengqianka_image);
                  }else {
                      Glide.with(mContext).load(productPicPath).apply(GlideUtils.circleCrop(4)).into(imageView);
                  }
              }catch (Exception e){
                  e.printStackTrace();
              }
    }
}
