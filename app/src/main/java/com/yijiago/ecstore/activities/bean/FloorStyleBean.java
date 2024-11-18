package com.yijiago.ecstore.activities.bean;

public class FloorStyleBean {

    private String code;
    private Data data;
    private String message;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public static class Data {

        private String name;
        private String imgUrl;
        private int style;
        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setImgUrl(String imgUrl) {
            this.imgUrl = imgUrl;
        }
        public String getImgUrl() {
            return imgUrl;
        }

        public void setStyle(int style) {
            this.style = style;
        }
        public int getStyle() {
            return style;
        }

    }

}