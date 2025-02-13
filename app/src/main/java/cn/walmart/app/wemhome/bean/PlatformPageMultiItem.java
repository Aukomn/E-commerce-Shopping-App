package cn.walmart.app.wemhome.bean;

import java.util.List;

import cn.walmart.app.home.decoration.engine.inf.EngineEntity;
import cn.walmart.app.home.decoration.service.ServiceType;

/**
 * 平台首页与购物中心商品分类
 */
public class PlatformPageMultiItem implements EngineEntity {

    //cms页面类型
    private int cmsPageType;

    private int itemType;
    private ServiceType serviceType;

    private ReleasePageBean.ModuleListBean module;

    private int engineIndex;
    private List<? extends EngineEntity> engineList;
    private boolean isLastWidgets;

    public PlatformPageMultiItem(ServiceType serviceType, ReleasePageBean.ModuleListBean module) {
        this.serviceType = serviceType;
        this.module = module;
    }

    public PlatformPageMultiItem(int itemType, ReleasePageBean.ModuleListBean module) {
        super();
        this.itemType = itemType;
        this.module = module;
    }

    public PlatformPageMultiItem(int itemType, ReleasePageBean.ModuleListBean module,int cmsPageType) {
        super();
        this.itemType = itemType;
        this.module = module;
        this.cmsPageType = cmsPageType;
    }

    public int getItemType() {
        return itemType;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public int getEngineIndex() {
        return engineIndex;
    }

    public void setEngineIndex(int engineIndex) {
        this.engineIndex = engineIndex;
    }

    public List<? extends EngineEntity> getEngineList() {
        return engineList;
    }

    public void setEngineList(List<? extends EngineEntity> engineList) {
        this.engineList = engineList;
    }

    public void setIsLastWidgets(boolean isLastWidgets) {
        this.isLastWidgets = isLastWidgets;
    }

    public boolean getIsLastWidgets() {
        return isLastWidgets;
    }

    public int getCmsPageType() {
        return cmsPageType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public ReleasePageBean.ModuleListBean getModuleListBean() {
        return module;
    }

    public void setModuleListBean(ReleasePageBean.ModuleListBean module) {
        this.module = module;
    }

}