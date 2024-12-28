package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class CollectionNumBean {

    private String code;
    private int data;
    private List<String> errStatckTrace;
    private String errorMessage;
    private boolean flag;
    private String fullErrStackTraceStr;
    private boolean serviceSucceed;
    private String successMsg;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(int data) {
        this.data = data;
    }
    public int getData() {
        return data;
    }

    public void setErrStatckTrace(List<String> errStatckTrace) {
        this.errStatckTrace = errStatckTrace;
    }
    public List<String> getErrStatckTrace() {
        return errStatckTrace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }
    public boolean getFlag() {
        return flag;
    }

    public void setFullErrStackTraceStr(String fullErrStackTraceStr) {
        this.fullErrStackTraceStr = fullErrStackTraceStr;
    }
    public String getFullErrStackTraceStr() {
        return fullErrStackTraceStr;
    }

    public void setServiceSucceed(boolean serviceSucceed) {
        this.serviceSucceed = serviceSucceed;
    }
    public boolean getServiceSucceed() {
        return serviceSucceed;
    }

    public void setSuccessMsg(String successMsg) {
        this.successMsg = successMsg;
    }
    public String getSuccessMsg() {
        return successMsg;
    }

}