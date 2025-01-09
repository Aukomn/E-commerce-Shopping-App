package cn.walmart.app.wemother.messagecenter.bean;

public class ParamsBean {

    private String ut;
    private long storeId;
    private String channelCode;
    private String msgTitle;
    private long partnerid;

    public void setUt(String ut) {
        this.ut = ut;
    }

    public String getUt() {
        return ut;
    }

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }

    public long getStoreId() {
        return storeId;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setMsgTitle(String msgTitle) {
        this.msgTitle = msgTitle;
    }

    public String getMsgTitle() {
        return msgTitle;
    }

    public void setPartnerid(long partnerid) {
        this.partnerid = partnerid;
    }

    public long getPartnerid() {
        return partnerid;
    }

}
