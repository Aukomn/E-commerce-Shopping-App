package cn.walmart.app.wemhome.bean;

/**
 * 页签
 */

import java.util.List;

import cn.walmart.app.platform.home.bean.Link;
import cn.walmart.app.wemhome.bean.ReleasePageBean;

/**
 * Copyright 2021 bejson.com
 */
public class TabsBean {

    private String subtitle;
    private String id;
    private String title;
    private Link link;

    private String pic;
    private List<ReleasePageBean.ModuleListBean> modules;
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    public String getSubtitle() {
        return subtitle;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getId() {
        return id;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }

    public void setLink(Link link) {
        this.link = link;
    }
    public Link getLink() {
        return link;
    }

    public void setModules(List<ReleasePageBean.ModuleListBean> modules) {
        this.modules = modules;
    }
    public List<ReleasePageBean.ModuleListBean> getModules() {
        return modules;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }
}