/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

import java.util.List;

public class AfterSalesReasonsBean {

    private String code;
    private String message;
    private List<Data> data;
    private boolean success;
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

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private String applyReasonName;
        private int applyReasonId;
        private int needUploadPic;
        public void setApplyReasonName(String applyReasonName) {
            this.applyReasonName = applyReasonName;
        }
        public String getApplyReasonName() {
            return applyReasonName;
        }

        public void setApplyReasonId(int applyReasonId) {
            this.applyReasonId = applyReasonId;
        }
        public int getApplyReasonId() {
            return applyReasonId;
        }

        public void setNeedUploadPic(int needUploadPic) {
            this.needUploadPic = needUploadPic;
        }
        public int getNeedUploadPic() {
            return needUploadPic;
        }

    }

}