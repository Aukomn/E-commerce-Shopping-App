package cn.walmart.app.wemusercenter.about.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import org.jetbrains.annotations.NotNull;

import cn.walmart.app.R;
import cn.walmart.app.wemusercenter.about.viewmodel.PictureBean;

/**
 * 文件名：cn.walmart.app.platform.about.adapter.PictureAdapter
 * 描  述：
 */
public class PictureAdapter extends BaseQuickAdapter<PictureBean, BaseViewHolder> {


    public PictureAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NotNull BaseViewHolder holder, PictureBean item) {
        holder.setVisible(R.id.iv_default_choice_head_icon, item.isSelect());
        holder.setImageResource(R.id.iv_picture, item.getIcon());
        holder.setBackgroundRes(R.id.default_avatar,item.isSelect()?R.drawable.shape_user_head_identifying_doing:R.drawable.shape_user_head_doing);
    }
}
