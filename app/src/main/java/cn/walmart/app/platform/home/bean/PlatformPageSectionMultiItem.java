package cn.walmart.app.platform.home.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import cn.walmart.app.wemhome.bean.ReleasePageBean;

/**
 * 平台首页与购物中心商品分类
 */
public class PlatformPageSectionMultiItem implements MultiItemEntity {

    private int itemType;

    private ReleasePageBean.ModuleListBean module;

    public PlatformPageSectionMultiItem(int itemType, ReleasePageBean.ModuleListBean module) {
        super();
        this.itemType = itemType;
        this.module = module;
    }

    @Override
    public int getItemType() {
        return itemType;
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