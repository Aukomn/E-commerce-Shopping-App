package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class JiuLongInterestsBean {

    private String code;
    private String message;
    private String errMsg;
    private List<Data> data;
    private String stackTrace;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
    public String getErrMsg() {
        return errMsg;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    public String getStackTrace() {
        return stackTrace;
    }

    public static class Data {

        private String tel;
        private int status;
        private int type;
        private String descr;
        private String name;
        private String imgUrl;
        private String extField1;
        private String extField2;
        private String extField3;
        public void setTel(String tel) {
            this.tel = tel;
        }
        public String getTel() {
            return tel;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setDescr(String descr) {
            this.descr = descr;
        }
        public String getDescr() {
            return descr;
        }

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

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }
        public String getExtField1() {
            return extField1;
        }

        public void setExtField2(String extField2) {
            this.extField2 = extField2;
        }
        public String getExtField2() {
            return extField2;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }
        public String getExtField3() {
            return extField3;
        }

    }

}