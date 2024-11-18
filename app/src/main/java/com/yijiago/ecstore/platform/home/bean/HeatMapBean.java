package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

//热图
public class HeatMapBean {

    private List<Data> data;
    private String src;
    private List<String> use;
    private String customName;
    private ImgInfo imgInfo;
    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setSrc(String src) {
        this.src = src;
    }
    public String getSrc() {
        return src;
    }

    public void setUse(List<String> use) {
        this.use = use;
    }
    public List<String> getUse() {
        return use;
    }

    public void setCustomName(String customName) {
        this.customName = customName;
    }
    public String getCustomName() {
        return customName;
    }

    public void setImgInfo(ImgInfo imgInfo) {
        this.imgInfo = imgInfo;
    }
    public ImgInfo getImgInfo() {
        return imgInfo;
    }

    public class Data {

        private double top;
        private double left;
        private double width;
        private double height;
        public void setTop(double top) {
            this.top = top;
        }
        public double getTop() {
            return top;
        }

        public void setLeft(double left) {
            this.left = left;
        }
        public double getLeft() {
            return left;
        }

        public void setWidth(double width) {
            this.width = width;
        }
        public double getWidth() {
            return width;
        }

        public void setHeight(double height) {
            this.height = height;
        }
        public double getHeight() {
            return height;
        }

    }

    public class ImgInfo {

        private int width;
        private int height;
        public void setWidth(int width) {
            this.width = width;
        }
        public int getWidth() {
            return width;
        }

        public void setHeight(int height) {
            this.height = height;
        }
        public int getHeight() {
            return height;
        }

    }

}
