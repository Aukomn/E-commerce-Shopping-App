package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.DrawableUtil.setRadiusBackground;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.listener.AdapterViewAttachedToWindow;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemutil.AppCommonValueUtils;

/**
 * 首页金刚区Item
 */
public class MainNavItemAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    private AdapterViewAttachedToWindow listener;
    public MainNavItemAdapter(int layoutResId, AdapterViewAttachedToWindow listener) {
        super(layoutResId);
        this.listener = listener;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, MainNavAdapterBean item) {
        TextView tvName = holder.getView(R.id.tvName);
        if (item.getName()!= null && item.getName().isEmpty()){
            tvName.setText("");
        }else {
            tvName.setText(item.getName());
        }
        if (item.getFontColor()!= null && !item.getFontColor().isEmpty()){
            tvName.setTextColor(Color.parseColor(item.getFontColor()));
        }
        TextView tvTab = holder.getView(R.id.tvTab);
        ImageView ivTab = holder.getView(R.id.ivTab);
        if (item.isShowMark()){
            if (item.getMarkImg() != null && !item.getMarkImg().isEmpty()){
                tvTab.setVisibility(View.GONE);
                ivTab.setVisibility(View.VISIBLE);
                Glide.with(mContext).load(item.getMarkImg()).into(ivTab);
            }else {
                ivTab.setVisibility(View.GONE);
                if (TextUtils.isEmpty(item.getMarkTitle())){
                    tvTab.setVisibility(View.GONE);
                }else {
                    tvTab.setVisibility(View.VISIBLE);
                    tvTab.setText(item.getMarkTitle());
                    tvTab.setBackgroundDrawable(setRadiusBackground(item.getMarkColor(),4,0,4,4));
                }
            }
        }else {
            tvTab.setVisibility(View.GONE);
        }
        /*if (item.getFontSize() > 0){
            tvName.setTextSize(ScreenUtils.dip2px(mContext, item.getFontSize()));
        }*/
        ImageView iv = holder.getView(R.id.ivIcon);
        if (item.getIcon()!= null && item.getIcon().isEmpty()){
            Glide.with(mContext).load(mContext.getResources().getDrawable(R.drawable.wem_image_product_placeholder)).into(iv);
        }else {
            Glide.with(mContext).load(AppCommonValueUtils.smallWebpImageUrl(item.getIcon())).into(iv);
        }
    }
    @Override
    public void onViewAttachedToWindow(@NonNull BaseViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        if (listener != null){
            int position = holder.getLayoutPosition();
            MainNavAdapterBean bean = getData().get(position);
            listener.onAttach(bean,position);
        }
    }

}
