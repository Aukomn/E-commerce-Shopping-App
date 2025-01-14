package cn.walmart.app.wemhome.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;
import static cn.walmart.app.wemutil.DrawableUtil.setRadiusBackground;
import static cn.walmart.app.wemutil.LinkDataUtil.getLinkPageId;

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

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

/**
 * 首页金刚区Item
 */
public class MainNavAdapter extends BaseQuickAdapter<MainNavAdapterBean, BaseViewHolder> {

    private int bigSize = 0;
    private int mPosition;
    private String componentName = "图文导航";
    private Path path;
    public MainNavAdapter(int layoutResId,int bigSize,int mPosition,String componentName,Path path) {
        super(layoutResId);
        this.bigSize = bigSize;
        this.mPosition = mPosition;
        this.componentName = componentName;
        this.path = path;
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
            Glide.with(mContext).load(item.getIcon() + getImageWebpUrl() + ScreenUtils.dp2px(50)).into(iv);
        }
        //曝光埋点
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_nav);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_nav);
        paramExt.setComponent_index(mPosition+1);
        paramExt.setComponent_title(componentName);
        //小金刚需要加上大金刚的总数量？
        paramExt.setElement_index(bigSize+holder.getLayoutPosition()+1);
        paramExt.setElement_name(item.getName());
        if (item.getLink()!= null){
            paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(item.getLink()));
            paramExt.setTarget_page_id(getLinkPageId(item.getLink()));
        }
        if (item.getLink() != null && "1".equals(item.getLink().getType())){//目前只有大转盘活动
            ArrayList<ActivityInfo> activityInfos = new ArrayList<>();
            ActivityInfo info = new ActivityInfo();
            info.setActivity_id(getLinkPageId(item.getLink()));
            info.setActivity_name(item.getName());
            info.setActivity_type("1");
            activityInfos.add(info);
            paramExt.setActivity_info(activityInfos);
        }
        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_view,
                BuriedPointConstant.type_view+"_"+BuriedHomeComponent.module_nav,
                paramExt,path);
    }
}
