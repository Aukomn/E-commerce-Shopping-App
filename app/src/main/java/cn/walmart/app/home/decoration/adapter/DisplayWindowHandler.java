package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_WINDOW;
import static cn.walmart.app.wemutil.LinkDataUtil.getLinkValue;

import android.view.View;

import com.chad.library.adapter4.BaseQuickAdapter;

import java.util.ArrayList;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.DecorationViewModel;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.wemhome.bean.MagicCubeDataBean;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.LinkBean;

public class DisplayWindowHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private BaseFragment mFragment;
    private DecorationViewModel mViewModel;
    public DisplayWindowHandler(BaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;

    }
    public BaseQuickAdapter<?, ?> build(){
        serviceAdapter = new DisplayWindowAdapter(SERVICE_WINDOW.getItemType());
        setListener((DecorationSingleAdapter)serviceAdapter);
        return serviceAdapter;
    }
    private void setListener(DecorationSingleAdapter adapter){
        adapter.setLister(new DecorationBaseInterFace() {
            @Override
            public void setClickListener(View view, Object item, int position) {
                LinkDataUtil.setLinkClick(mFragment, (LinkBean) item);
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int parentPosition, int childPosition, boolean isClick) {
                IOThreadUtil.runIOThread(() -> addPoint((MagicCubeDataBean)item,parentPosition,childPosition,isClick));
            }
        });
    }
    /**
     * 添加埋点
     */
    private void addPoint(MagicCubeDataBean bean, int parentPosition, int childPosition, boolean isClick) {
        PlatformPageMultiItem item = ((DisplayWindowAdapter)serviceAdapter).getItem();
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_kitchen);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_kitchen);
        paramExt.setComponent_index(parentPosition + 1);
        paramExt.setComponent_title(data.getCustomName());
        paramExt.setElement_index(childPosition + 1);
        paramExt.setElement_name(bean.getTitleName());
        if (bean.getLink() != null) {
            paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(bean.getLink()));
            paramExt.setTarget_page_id(LinkDataUtil.getLinkValue(bean.getLink(),"hermesId"));
            if ("1".equals(bean.getLink().getType())){
                ArrayList<ActivityInfo> activityInfos = new ArrayList<>();
                ActivityInfo info = new ActivityInfo();
                info.setActivity_id(getLinkValue(bean.getLink(),"hermesId"));
                info.setActivity_name(getLinkValue(bean.getLink(),"title"));
                info.setActivity_type(getLinkValue(bean.getLink(),"type"));
                activityInfos.add(info);
                paramExt.setActivity_info(activityInfos);
            }
        }

        Path path = new Path();
        if ("FloorDcFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.home.FloorDcFragment";
            path.referPageUrl="cn.walmart.app.home.HomeDcFragment";
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.home.HomeDcFragment";
        }
        if (isClick){
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap,
                    BuriedPointConstant.type_tap+"_"+BuriedHomeComponent.module_kitchen,
                    paramExt,path);
        }else {
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_view,
                    BuriedPointConstant.type_view+"_"+BuriedHomeComponent.module_kitchen,
                    paramExt,path);
        }
    }

}
