package cn.walmart.app.wemother.pay.bean;

public class PaymentResultPopBean {


    private String code;
    private String message;
    private Object errMsg;
    private DataDTO data;
    private Object stackTrace;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(Object errMsg) {
        this.errMsg = errMsg;
    }

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Object getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(Object stackTrace) {
        this.stackTrace = stackTrace;
    }

    public static class DataDTO {

        String sharePicUrl1;
        String sharePicUrl2;
        String showFlag;

        public String getSharePicUrl1() {
            return sharePicUrl1;
        }

        public void setSharePicUrl1(String sharePicUrl1) {
            this.sharePicUrl1 = sharePicUrl1;
        }

        public String getSharePicUrl2() {
            return sharePicUrl2;
        }

        public void setSharePicUrl2(String sharePicUrl2) {
            this.sharePicUrl2 = sharePicUrl2;
        }

        public String getShowFlag() {
            return showFlag;
        }

        public void setShowFlag(String showFlag) {
            this.showFlag = showFlag;
        }
    }


}
