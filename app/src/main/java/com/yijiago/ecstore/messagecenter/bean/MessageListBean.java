package com.yijiago.ecstore.messagecenter.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MessageListBean {

    private String code;
    private String message;
    private Data data;
    private String trace;
    private String errorMessage;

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

    public void setData(Data data) {
        this.data = data;
    }

    public Data getData() {
        return data;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public String getTrace() {
        return trace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static class MessageList {

        private String agentNick;
        private String msg;
        private String updateTime;

        private long id;
        private String createUserid;
        private String createTime;
        private String updateUserid;
        private String createUsername;
        private String updateUsername;
        private long companyId;
        private int isDeleted;
        private String cid;
        private String msgCode;
        private String msgId;
        private String msgType;
        private String agentid;
        private String agentFace;
        private String partnerid;
        private String params;
        private int isView;
        private String channelCode;

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setUpdateUserid(String updateUserid) {
            this.updateUserid = updateUserid;
        }

        public String getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }

        public String getUpdateUsername() {
            return updateUsername;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }

        public long getCompanyId() {
            return companyId;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }

        public int getIsDeleted() {
            return isDeleted;
        }

        public void setCid(String cid) {
            this.cid = cid;
        }

        public String getCid() {
            return cid;
        }

        public void setMsgCode(String msgCode) {
            this.msgCode = msgCode;
        }

        public String getMsgCode() {
            return msgCode;
        }

        public void setMsgId(String msgId) {
            this.msgId = msgId;
        }

        public String getMsgId() {
            return msgId;
        }

        public void setMsgType(String msgType) {
            this.msgType = msgType;
        }

        public String getMsgType() {
            return msgType;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public String getMsg() {
            return msg;
        }

        public void setAgentid(String agentid) {
            this.agentid = agentid;
        }

        public String getAgentid() {
            return agentid;
        }

        public void setAgentNick(String agentNick) {
            this.agentNick = agentNick;
        }

        public String getAgentNick() {
            return agentNick;
        }

        public void setAgentFace(String agentFace) {
            this.agentFace = agentFace;
        }

        public String getAgentFace() {
            return agentFace;
        }

        public void setPartnerid(String partnerid) {
            this.partnerid = partnerid;
        }

        public String getPartnerid() {
            return partnerid;
        }

        public void setParams(String params) {
            this.params = params;
        }

        public String getParams() {
            return params;
        }

        public void setIsView(int isView) {
            this.isView = isView;
        }

        public int getIsView() {
            return isView;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getChannelCode() {
            return channelCode;
        }

    }

    public class Data {

        private int total;
        private int totalPages;
        private List<MessageList> list;

        public void setTotal(int total) {
            this.total = total;
        }

        public int getTotal() {
            return total;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setList(List<MessageList> list) {
            this.list = list;
        }

        public List<MessageList> getList() {
            return list;
        }

    }

}
