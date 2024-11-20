package cn.walmart.app.platform.home.adapter;

import android.widget.ImageView;

import com.yijiago.ecstore.R;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.platform.home.bean.MainNavAdapterBean;

public class MainNavAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    public MainNavAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, MainNavAdapterBean item) {
        holder.setText(R.id.tvName,item.getName());
        ImageView iv = holder.getView(R.id.ivIcon);
        Glide.with(mContext).load(item.getIcon()).into(iv);
    }
}
