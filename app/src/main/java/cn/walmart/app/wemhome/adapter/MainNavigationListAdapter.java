package cn.walmart.app.wemhome.adapter;

import static cn.walmart.app.wemutil.LinkDataUtil.getLinkValue;

import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.HorizontalGridLayoutDecoration;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;

public class MainNavigationListAdapter extends BaseQuickAdapter<List<MainNavAdapterBean>, BaseViewHolder> {
    private final MainNavOnClick clickListener;
    private final int clown;
    private int mPosition;
    private String componentName = "图文导航";
    private Path path;

    public MainNavigationListAdapter(int clown, MainNavOnClick listener,int mPosition,String componentName,Path path) {
        super(R.layout.wem_item_main_nav_list);
        this.clown = clown;
        clickListener = listener;
        this.mPosition = mPosition;
        this.componentName = componentName;
        this.path = path;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, List<MainNavAdapterBean> data) {
        RecyclerView childList = holder.getView(R.id.rvMainNav);
        if (data != null && data.size() > 0) {
            //计算item的间距
            int screenW = ScreenUtil.getDisplayWidth();
            int space = 0;
            if (clown > 5) {//UI显示五个半
                space = (int) ((screenW - ScreenUtil.dp2px(30f) - (5.5 * ScreenUtil.dp2px(55f))) / 5);
                if (space > 0) {
                    int subWidth = ScreenUtil.dp2px(55f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                    holder.itemView.setLayoutParams(lp);
                }
            } else if (clown == 5){//均分
                space = (screenW - ScreenUtil.dp2px(40f) - (5 * ScreenUtil.dp2px(55f))) / 4;
                int subWidth = ScreenUtil.dp2px(55f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                holder.itemView.setLayoutParams(lp);
            }else {
                if (clown > 1){
                    space = (screenW - ScreenUtil.dp2px(40f) - (clown * ScreenUtil.dp2px(56f))) / (clown-1);
                }
                int subWidth = ScreenUtil.dp2px(56f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                holder.itemView.setLayoutParams(lp);
            }
            childList.setLayoutManager(new NoScrollLayoutManager(mContext, RecyclerView.HORIZONTAL, false));

            MainNavAdapter mAdapter = null;
            if (clown > 4) {
                mAdapter = new MainNavAdapter(R.layout.wem_item_widgets_main_nav2,holder.getLayoutPosition()*clown,mPosition,componentName,path);
            } else {
                mAdapter = new MainNavAdapter(R.layout.wem_item_widgets_main_nav,holder.getLayoutPosition()*clown,mPosition,componentName,path);
            }
            childList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), space));
            mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                MainNavAdapterBean bean = (MainNavAdapterBean) baseQuickAdapter.getData().get(i);
                //点击埋点
                ParamExt paramExt = new ParamExt();
                paramExt.setComponent_id(BuriedHomeComponent.module_nav);
                paramExt.setComponent_name(BuriedHomeComponent.module_name_nav);
                paramExt.setComponent_index(mPosition+1);
                paramExt.setComponent_title(componentName);
//                paramExt.setElement_index(i);
                paramExt.setElement_index(holder.getLayoutPosition()*clown + i +1);

                paramExt.setElement_name(bean.getName());
                if (bean.getLink()!= null){
                    paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(bean.getLink()));
                    paramExt.setTarget_page_id(LinkDataUtil.getLinkValue(bean.getLink(),"hermesId"));
                }
                if (bean.getLink() != null && "1".equals(bean.getLink().getType())){
                    ArrayList<ActivityInfo> activityInfos = new ArrayList<>();
                    ActivityInfo info = new ActivityInfo();
                    info.setActivity_id(getLinkValue(bean.getLink(),"hermesId"));
                    info.setActivity_name(getLinkValue(bean.getLink(),"title"));
                    info.setActivity_type(getLinkValue(bean.getLink(),"type"));
                    activityInfos.add(info);
                    paramExt.setActivity_info(activityInfos);
                }
                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap,
                        BuriedPointConstant.type_tap+"_"+BuriedHomeComponent.module_nav,
                        paramExt,path);
                //点击跳转
                if (clickListener != null) {
                    clickListener.onClick(bean);
                }
            });
            childList.setAdapter(mAdapter);
            mAdapter.setNewData(data);
        }
    }

    public interface MainNavOnClick {
        void onClick(MainNavAdapterBean bean);
    }
}
