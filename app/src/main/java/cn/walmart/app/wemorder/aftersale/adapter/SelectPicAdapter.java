package cn.walmart.app.wemorder.aftersale.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.ScreenUtils;

public class SelectPicAdapter extends RecyclerView.Adapter<SelectPicAdapter.SelectPicHolder> {
    ArrayList<String> localMedialist =new ArrayList<String>();
    private int typeSH;
    public void setList(ArrayList<String> localMedialist){
        this.localMedialist=localMedialist;
        notifyDataSetChanged();
    }
    public void setRefree(int type){
        typeSH=type;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public SelectPicHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SelectPicHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selectpic,parent,false));
    }
    OnItemClick  monItemClick;
    public void setOnItem(OnItemClick onItemClick){
        this.monItemClick=onItemClick;
    }
    @Override
    public void onBindViewHolder(@NonNull SelectPicHolder holder, @SuppressLint("RecyclerView") int position) {
          try {
              String localMedia = localMedialist.get(position);

              if(TextUtils.isEmpty(localMedia)){
                 holder.ctl_iv.setVisibility(View.GONE);
                 holder.ly_def.setVisibility(View.VISIBLE);
              }else {
                  holder.ctl_iv.setVisibility(View.VISIBLE);
                  holder.ly_def.setVisibility(View.GONE);
                  Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
                  Glide.with(holder.itemView.getContext()).load(localMedia + getImageUrl() + ScreenUtils.dp2px(74))
                          .apply(new RequestOptions()
                                  .transform(transformation)
                                  .placeholder(R.drawable.wem_image_product_placeholder))
                          .into(holder.iv);
              }

              holder.itemView.setOnClickListener(new View.OnClickListener() {
                  @Override
                  public void onClick(View view) {
                      monItemClick.Click(position);
                  }
              });
              holder.iv_delete.setOnClickListener(new View.OnClickListener() {
                  @Override
                  public void onClick(View view) {
                      monItemClick.delete(position);
                  }
              });

              if(position==0){
                  if(typeSH==3){
                      holder.tv_num_xinghao.setVisibility(View.VISIBLE);
                  }else {
                      holder.tv_num_xinghao.setVisibility(View.GONE);

                  }
                  holder.tv_num.setText("上传凭证");
              }else {
                  holder.tv_num.setText((position)+"/6");
                  holder.tv_num_xinghao.setVisibility(View.GONE);

              }

          }catch (Exception e){
              e.printStackTrace();

          }
    }

    @Override
    public int getItemCount() {
        return localMedialist.size();
    }

    class SelectPicHolder extends RecyclerView.ViewHolder{
        ImageView iv;
        ImageView iv_delete;
        LinearLayoutCompat ly_def;
        TextView tv_num;
        ConstraintLayout ctl_iv;
        TextView tv_num_xinghao;
        public SelectPicHolder(@NonNull View itemView) {
            super(itemView);
            iv=itemView.findViewById(R.id.iv);
            iv_delete=itemView.findViewById(R.id.iv_delete);
            ly_def=itemView.findViewById(R.id.ly_def);
            tv_num=itemView.findViewById(R.id.tv_num);
            ctl_iv=itemView.findViewById(R.id.ctl_iv);
            tv_num_xinghao=itemView.findViewById(R.id.tv_num_xinghao);
        }
    }
    public interface  OnItemClick{
        void Click(int position);
        void delete(int position);
    }
}
