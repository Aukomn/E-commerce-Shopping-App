package cn.walmart.app.wemother.messagecenter.model.entity;

/**
 * @author j0d0pdy
 */
public class MsgItem {
    public long id;
    public int companyId;
    public Boolean isDeleted;
    public int sendType;
    public int pageType;
    public String msgTitle;
    public String msgContent;
    public long sendTime;
    public String sendTimeStr;
    public int isRead;
    public String sendTypeStr;
    public String appUrl;
    public String h5Url;
}
