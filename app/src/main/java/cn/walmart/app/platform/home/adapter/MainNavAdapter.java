package cn.walmart.app.platform.home.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;

public class MainNavAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    public MainNavAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, MainNavAdapterBean item) {
        if (item.getName().isEmpty()){
            holder.setText(R.id.tvName,"");
        }else {
            holder.setText(R.id.tvName,item.getName());
        }
        ImageView iv = holder.getView(R.id.ivIcon);
        if (item.getIcon().isEmpty()){
            Glide.with(mContext).load(mContext.getResources().getDrawable(R.mipmap.app_icon)).into(iv);
        }else {
            Glide.with(mContext).load(item.getIcon()).into(iv);
        }
    }
}
