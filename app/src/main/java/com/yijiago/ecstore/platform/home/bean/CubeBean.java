package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

//魔方
public class CubeBean {

    private List<Children> children;
    private String width;
    public void setChildren(List<Children> children) {
        this.children = children;
    }
    public List<Children> getChildren() {
        return children;
    }

    public void setWidth(String width) {
        this.width = width;
    }
    public String getWidth() {
        return width;
    }

    public static class Children {

        private String imgUrl;
        private String sug;
        private String width;
        private String sort;
        private String float2;
        private Link link;
        private List<Children> children;
        public void setChildren(List<Children> children) {
            this.children = children;
        }
        public List<Children> getChildren() {
            return children;
        }
        public void setImgUrl(String imgUrl) {
            this.imgUrl = imgUrl;
        }
        public String getImgUrl() {
            return imgUrl;
        }

        public void setSug(String sug) {
            this.sug = sug;
        }
        public String getSug() {
            return sug;
        }

        public void setWidth(String width) {
            this.width = width;
        }
        public String getWidth() {
            return width;
        }

        public void setSort(String sort) {
            this.sort = sort;
        }
        public String getSort() {
            return sort;
        }

        public void setFloat2(String float2) {
            this.float2 = float2;
        }
        public String getFloat2() {
            return float2;
        }

        public void setLink(Link link) {
            this.link = link;
        }
        public Link getLink() {
            return link;
        }

    }

}
