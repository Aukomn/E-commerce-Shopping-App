package cn.walmart.app.wemusercenter.usercenter.bean;

public class CheckPwdBean {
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

        private boolean check;
        private String payInfoCheckSign;
        public void setCheck(boolean check) {
            this.check = check;
        }
        public boolean getCheck() {
            return check;
        }

        public void setPayInfoCheckSign(String payInfoCheckSign) {
            this.payInfoCheckSign = payInfoCheckSign;
        }
        public String getPayInfoCheckSign() {
            return payInfoCheckSign;
        }

    }

}
