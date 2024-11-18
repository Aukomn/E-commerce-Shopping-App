package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class JiuLongDetailsListBean {

    private String code;
    private List<Data> data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;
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

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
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

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public static class Data {

        private int actBalance;
        private double amount;
        private int balance;
        private long batchId;
        private String cid;
        private int entId;
        private String evtId;
        private int faceValue;
        private int fsUnact;
        private String getevtid;
        private String getevtscd;
        private String getruleid;
        private String groupId;
        private String groupName;
        private long logSeq;
        private String logdate;
        private String media;
        private String memo;
        private String occurBillid;
        private String occurBillsta;
        private String occurDate;
        private int occurInvno;
        private String occurOrderno;
        private String occurSalebill;
        private String occurTerm;
        private String occurTransseq;
        private String occurWorkno;
        private String originalBillno;
        private String srcBuid;
        private String srcChannel;
        private String srcCorp;
        private String srcDate;
        private String srcType;
        private String status;
        private String summary;
        private String summaryName;
        private long transId;
        private String typeId;
        private String typeName;
        private String userId;
        public void setActBalance(int actBalance) {
            this.actBalance = actBalance;
        }
        public int getActBalance() {
            return actBalance;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }
        public double getAmount() {
            return amount;
        }

        public void setBalance(int balance) {
            this.balance = balance;
        }
        public int getBalance() {
            return balance;
        }

        public void setBatchId(long batchId) {
            this.batchId = batchId;
        }
        public long getBatchId() {
            return batchId;
        }

        public void setCid(String cid) {
            this.cid = cid;
        }
        public String getCid() {
            return cid;
        }

        public void setEntId(int entId) {
            this.entId = entId;
        }
        public int getEntId() {
            return entId;
        }

        public void setEvtId(String evtId) {
            this.evtId = evtId;
        }
        public String getEvtId() {
            return evtId;
        }

        public void setFaceValue(int faceValue) {
            this.faceValue = faceValue;
        }
        public int getFaceValue() {
            return faceValue;
        }

        public void setFsUnact(int fsUnact) {
            this.fsUnact = fsUnact;
        }
        public int getFsUnact() {
            return fsUnact;
        }

        public void setGetevtid(String getevtid) {
            this.getevtid = getevtid;
        }
        public String getGetevtid() {
            return getevtid;
        }

        public void setGetevtscd(String getevtscd) {
            this.getevtscd = getevtscd;
        }
        public String getGetevtscd() {
            return getevtscd;
        }

        public void setGetruleid(String getruleid) {
            this.getruleid = getruleid;
        }
        public String getGetruleid() {
            return getruleid;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }
        public String getGroupId() {
            return groupId;
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName;
        }
        public String getGroupName() {
            return groupName;
        }

        public void setLogSeq(long logSeq) {
            this.logSeq = logSeq;
        }
        public long getLogSeq() {
            return logSeq;
        }

        public void setLogdate(String logdate) {
            this.logdate = logdate;
        }
        public String getLogdate() {
            return logdate;
        }

        public void setMedia(String media) {
            this.media = media;
        }
        public String getMedia() {
            return media;
        }

        public void setMemo(String memo) {
            this.memo = memo;
        }
        public String getMemo() {
            return memo;
        }

        public void setOccurBillid(String occurBillid) {
            this.occurBillid = occurBillid;
        }
        public String getOccurBillid() {
            return occurBillid;
        }

        public void setOccurBillsta(String occurBillsta) {
            this.occurBillsta = occurBillsta;
        }
        public String getOccurBillsta() {
            return occurBillsta;
        }

        public void setOccurDate(String occurDate) {
            this.occurDate = occurDate;
        }
        public String getOccurDate() {
            return occurDate;
        }

        public void setOccurInvno(int occurInvno) {
            this.occurInvno = occurInvno;
        }
        public int getOccurInvno() {
            return occurInvno;
        }

        public void setOccurOrderno(String occurOrderno) {
            this.occurOrderno = occurOrderno;
        }
        public String getOccurOrderno() {
            return occurOrderno;
        }

        public void setOccurSalebill(String occurSalebill) {
            this.occurSalebill = occurSalebill;
        }
        public String getOccurSalebill() {
            return occurSalebill;
        }

        public void setOccurTerm(String occurTerm) {
            this.occurTerm = occurTerm;
        }
        public String getOccurTerm() {
            return occurTerm;
        }

        public void setOccurTransseq(String occurTransseq) {
            this.occurTransseq = occurTransseq;
        }
        public String getOccurTransseq() {
            return occurTransseq;
        }

        public void setOccurWorkno(String occurWorkno) {
            this.occurWorkno = occurWorkno;
        }
        public String getOccurWorkno() {
            return occurWorkno;
        }

        public void setOriginalBillno(String originalBillno) {
            this.originalBillno = originalBillno;
        }
        public String getOriginalBillno() {
            return originalBillno;
        }

        public void setSrcBuid(String srcBuid) {
            this.srcBuid = srcBuid;
        }
        public String getSrcBuid() {
            return srcBuid;
        }

        public void setSrcChannel(String srcChannel) {
            this.srcChannel = srcChannel;
        }
        public String getSrcChannel() {
            return srcChannel;
        }

        public void setSrcCorp(String srcCorp) {
            this.srcCorp = srcCorp;
        }
        public String getSrcCorp() {
            return srcCorp;
        }

        public void setSrcDate(String srcDate) {
            this.srcDate = srcDate;
        }
        public String getSrcDate() {
            return srcDate;
        }

        public void setSrcType(String srcType) {
            this.srcType = srcType;
        }
        public String getSrcType() {
            return srcType;
        }

        public void setStatus(String status) {
            this.status = status;
        }
        public String getStatus() {
            return status;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }
        public String getSummary() {
            return summary;
        }

        public void setSummaryName(String summaryName) {
            this.summaryName = summaryName;
        }
        public String getSummaryName() {
            return summaryName;
        }

        public void setTransId(long transId) {
            this.transId = transId;
        }
        public long getTransId() {
            return transId;
        }

        public void setTypeId(String typeId) {
            this.typeId = typeId;
        }
        public String getTypeId() {
            return typeId;
        }

        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }
        public String getTypeName() {
            return typeName;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }
        public String getUserId() {
            return userId;
        }

    }

}
