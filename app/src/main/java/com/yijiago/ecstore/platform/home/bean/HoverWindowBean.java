package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

public class HoverWindowBean {

    private String code;
    private List<Data> data;
    private String message;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public static class Data {

        private String cmsPageId;
        private long endTime;
        private int id;
        private String imgUrl;
        private String jumpLink;
        private String name;
        private long startTime;
        public void setCmsPageId(String cmsPageId) {
            this.cmsPageId = cmsPageId;
        }
        public String getCmsPageId() {
            return cmsPageId;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setImgUrl(String imgUrl) {
            this.imgUrl = imgUrl;
        }
        public String getImgUrl() {
            return imgUrl;
        }

        public void setJumpLink(String jumpLink) {
            this.jumpLink = jumpLink;
        }
        public String getJumpLink() {
            return jumpLink;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        public long getStartTime() {
            return startTime;
        }

    }

}