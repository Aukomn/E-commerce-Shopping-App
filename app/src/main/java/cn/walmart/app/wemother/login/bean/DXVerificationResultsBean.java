package cn.walmart.app.wemother.login.bean;

public class DXVerificationResultsBean {

    private String code;
    private Data data;
    private String message;
    private boolean success;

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

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean getSuccess() {
        return success;
    }

    public class Data {

        private String captchaStatus;
        private String msg;
        private String result;

        public void setCaptchaStatus(String captchaStatus) {
            this.captchaStatus = captchaStatus;
        }

        public String getCaptchaStatus() {
            return captchaStatus;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public String getMsg() {
            return msg;
        }

        public void setResult(String result) {
            this.result = result;
        }

        public String getResult() {
            return result;
        }

    }

}