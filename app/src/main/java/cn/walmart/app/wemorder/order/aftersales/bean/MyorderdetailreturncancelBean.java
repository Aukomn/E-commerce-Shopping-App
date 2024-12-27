package cn.walmart.app.wemorder.order.aftersales.bean;


public class MyorderdetailreturncancelBean {


    private String code;

    private String message;

    private DataDTO data;

    private Boolean success;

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

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class DataDTO {

        private Integer returnStatus;

        private String returnStatusStr;

        private String returnStatusNote;

        public Integer getReturnStatus() {
            return returnStatus;
        }

        public void setReturnStatus(Integer returnStatus) {
            this.returnStatus = returnStatus;
        }

        public String getReturnStatusStr() {
            return returnStatusStr;
        }

        public void setReturnStatusStr(String returnStatusStr) {
            this.returnStatusStr = returnStatusStr;
        }

        public String getReturnStatusNote() {
            return returnStatusNote;
        }

        public void setReturnStatusNote(String returnStatusNote) {
            this.returnStatusNote = returnStatusNote;
        }
    }
}
