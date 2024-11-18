package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

public class Widgets {

    public static final String TEMPLATE_TYPE_HOME = "platformindex"; // 首页数据
    public static final String TEMPLATE_TYPE_MALL = "plaza"; // 购物中心
    public static final String TEMPLATE_HOT_SEARCH = "keywords"; // 热门搜搜
    public static final String TEMPLATE_TYPE_MEMBER = "membercard"; // 会员码轮播广告
    public static final String TEMPLATE_TYPE_USERCENTER = "member"; // 用户中心轮播广告

    private String widgets_type;

    private SettingBean setting;

    private ParamsBean params;

    public class SettingBean {

    }

    public class ParamsBean {

        private List<PicBean> pic;

        public List<PicBean> getPic() {
            return pic;
        }

        public void setPic(List<PicBean> pic) {
            this.pic = pic;
        }

        public class PicBean {

            private String id;

            private String link;

            private String url_type;

            private String linktarget;

            private String linkinfo;

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getLink() {
                return link;
            }

            public void setLink(String link) {
                this.link = link;
            }

            public String getUrl_type() {
                return url_type;
            }

            public void setUrl_type(String url_type) {
                this.url_type = url_type;
            }

            public String getLinktarget() {
                return linktarget;
            }

            public void setLinktarget(String linktarget) {
                this.linktarget = linktarget;
            }

            public String getLinkinfo() {
                return linkinfo;
            }

            public void setLinkinfo(String linkinfo) {
                this.linkinfo = linkinfo;
            }
        }
    }

    public String getWidgets_type() {
        return widgets_type;
    }

    public void setWidgets_type(String widgets_type) {
        this.widgets_type = widgets_type;
    }

    public SettingBean getSetting() {
        return setting;
    }

    public void setSetting(SettingBean setting) {
        this.setting = setting;
    }

    public ParamsBean getParams() {
        return params;
    }

    public void setParams(ParamsBean params) {
        this.params = params;
    }
}
