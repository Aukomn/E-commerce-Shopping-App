package cn.walmart.app.platform.home.bean;


import java.io.Serializable;
import java.util.List;


public class ActivityLinkBean implements Serializable {

    public final static String LINK_TYPE_H5 = "1";//自定义链接
    public final static String LINK_TYPE_COMMONDITY = "2";//商品
    public final static String LINK_TYPE_SEARCH = "3";//搜索页
    public final static String LINK_TYPE_ONSITE = "4";//站内页
    public final static String LINK_TYPE_CATEGORY = "5";//类目
    public final static String LINK_TYPE_CMSPAGE = "6";//cms页面名

    public final static String PAGE_TYPE_HOME = "首页";//首页
    public final static String PAGE_TYPE_MINE = "个人中心";//个人中心
    public final static String PAGE_TYPE_CART = "购物车";//购物车
    public final static String PAGE_TYPE_CATEGORY = "分类";//分类
    public final static String PAGE_TYPE_NOTIFY = "消息";//消息
    public final static String PAGE_TYPE_LOGIN = "登录";//登录

    /**
    link.type = 1 //自定义链接
    link.data = 链接内容

    link.type = 2 //商品
    link.data = 商品名
    link.ref: 商品信息

    link.type = 3 //搜索页
    link.data = 搜索关键词

    link.type = 4 //站内页
    link.data = 页面名

    link.type = 5 //类目
    link.data = 前台类目名称
    link.ref = 前台类目信息

    link.type = 6 //页面
    link.data = cms页面名
    link.ref = cms页面内容
    */
    private String type;
    private String Ref;
    private String pageType;
    private String data;


    public String getRef() {
        return Ref;
    }

    public void setRef(String ref) {
        Ref = ref;
    }

    public void setPageType(String pageType) {
        this.pageType = pageType;
    }
    public String getPageType() {
        return pageType;
    }

    public void setData(String data) {
        this.data = data;
    }
    public String getData() {
        return data;
    }

    public void setType(String type) {
        this.type = type;
    }
    public String getType() {
        return type;
    }

}
