package cn.walmart.app.platform.usercenter.bean;

import cn.walmart.app.platform.home.bean.ReleasePageBean;

public class PlatformPageMultiItemAdUser {

    //cms页面类型
    private int cmsPageType;
    //是否最后一个挂件
    private boolean isLastWidgets;

    private int itemType;

    private ReleaseUserBeanPageBean.ModuleListBean module;

    public PlatformPageMultiItemAdUser(int itemType, ReleaseUserBeanPageBean.ModuleListBean module) {
        super();
        this.itemType = itemType;
        this.module = module;
    }

    public PlatformPageMultiItemAdUser(int itemType, ReleaseUserBeanPageBean.ModuleListBean module,int cmsPageType) {
        super();
        this.itemType = itemType;
        this.module = module;
        this.cmsPageType = cmsPageType;
    }

    public int getItemType() {
        return itemType;
    }

    public int getCmsPageType() {
        return cmsPageType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public void setIsLastWidgets(boolean isLastWidgets) {
        this.isLastWidgets = isLastWidgets;
    }

    public boolean getIsLastWidgets() {
        return isLastWidgets;
    }

    public ReleaseUserBeanPageBean.ModuleListBean getModuleListBean() {
        return module;
    }

    public void setModuleListBean(ReleaseUserBeanPageBean.ModuleListBean module) {
        this.module = module;
    }
}
