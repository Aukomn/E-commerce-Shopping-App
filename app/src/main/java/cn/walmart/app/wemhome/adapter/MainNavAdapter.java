package cn.walmart.app.wemhome.adapter;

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
import com.google.gson.Gson;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;

/**
 * 首页金刚区Item
 */
public class MainNavAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    public MainNavAdapter(int layoutResId) {
        super(layoutResId);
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
            Glide.with(mContext).load(mContext.getResources().getDrawable(R.mipmap.app_icon)).into(iv);
        }else {
            Glide.with(mContext).load(item.getIcon()).into(iv);
        }
        //曝光埋点
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id("navigationTabModule");
        paramExt.setComponent_name("图文导航");
        paramExt.setElement_index(holder.getLayoutPosition());
        if (item.getLink()!= null){
            paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(item.getLink()));
            paramExt.setTarget_page_id(item.getLink().getData());
        }
        Gson gson = new Gson();
        String param = gson.toJson(paramExt);
        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_view, BuriedHomeComponent.module_nav,param,new Path("", BuriedPointConstantPath.homePage,"",""));
    }
}
