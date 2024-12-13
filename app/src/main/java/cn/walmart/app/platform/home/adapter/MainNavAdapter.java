package cn.walmart.app.platform.home.adapter;

import static cn.walmart.app.utils.DrawableUtil.setRadiusBackground;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sobot.chat.utils.ScreenUtils;

import cn.walmart.app.R;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;

/**
 * 首页金刚区Item
 */
public class MainNavAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    public MainNavAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, MainNavAdapterBean item) {
        /*ConstraintLayout clItem = holder.getView(R.id.clItem);
        if (holder.getLayoutPosition() == 0){
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(clItem.getLayoutParams());
            lp.setMarginStart(0);
            clItem.setLayoutParams(lp);
        }else if (holder.getLayoutPosition() == getData().size()-1){
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(clItem.getLayoutParams());
            lp.setMarginEnd(0);
            clItem.setLayoutParams(lp);
        }*/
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
                tvTab.setVisibility(View.VISIBLE);
                ivTab.setVisibility(View.GONE);
                tvTab.setText(item.getMarkTitle());
                tvTab.setBackgroundDrawable(setRadiusBackground(item.getMarkColor(),4,0,4,4));
            }
        }else {
            tvTab.setVisibility(View.GONE);
        }
        /*if (item.getFontSize() > 0){
            tvName.setTextSize(ScreenUtils.dip2px(mContext, item.getFontSize()));
        }*/
        ImageView iv = holder.getView(R.id.ivIcon);
        if (item.getIcon()!= null && item.getIcon().isEmpty()){
            Glide.with(mContext).load(mContext.getResources().getDrawable(R.mipmap.app_icon)).into(iv);
        }else {
            Glide.with(mContext).load(item.getIcon()).into(iv);
        }
    }
}
