package com.yijiago.ecstore.messagecenter.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.List;

/**
 * ClassName: AccountNotificateBean
 * Description: 账户通知bean
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.messagecenter.bean
 * @date 2021/7/15 10:43 PM
 */
public class MessageNotifyBean {
    private int pageNo;
    private int totalCount;
    private int pageSize;
    private int totalPage;
    private List<NotifyInfo> data;

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public List<NotifyInfo> getData() {
        return data;
    }

    public void setData(List<NotifyInfo> data) {
        this.data = data;
    }

    public static class NotifyInfo implements MultiItemEntity {
        /**
         * sendTimeStr : 前天 03:05
         * isRead : 1
         * appUrl : null
         * sendTime : 1626116701000
         * h5Url : null
         * coverUrl : null
         * companyId : 2100001
         * pageType : 0
         * msgContent : 系统取消
         * msgTitle : 系统取消
         * sendType : 2
         * id : 2107130000002862
         * mark : null
         */

        private int itemType;
        private String sendTimeStr;
        private int isRead;
        private String appUrl;
        private long sendTime;
        private String h5Url;
        private String coverUrl;
        private int companyId;
        private int pageType;
        private String msgContent;
        private String msgTitle;
        private int sendType;
        private long id;
        private String mark;

        public void setSendTimeStr(String sendTimeStr) {
            this.sendTimeStr = sendTimeStr;
        }

        public void setIsRead(int isRead) {
            this.isRead = isRead;
        }

        public void setAppUrl(String appUrl) {
            this.appUrl = appUrl;
        }

        public void setSendTime(long sendTime) {
            this.sendTime = sendTime;
        }

        public void setH5Url(String h5Url) {
            this.h5Url = h5Url;
        }

        public void setCoverUrl(String coverUrl) {
            this.coverUrl = coverUrl;
        }

        public void setCompanyId(int companyId) {
            this.companyId = companyId;
        }

        public void setPageType(int pageType) {
            this.pageType = pageType;
        }

        public void setMsgContent(String msgContent) {
            this.msgContent = msgContent;
        }

        public void setMsgTitle(String msgTitle) {
            this.msgTitle = msgTitle;
        }

        public void setSendType(int sendType) {
            this.sendType = sendType;
        }

        public void setId(long id) {
            this.id = id;
        }

        public void setMark(String mark) {
            this.mark = mark;
        }

        public String getSendTimeStr() {
            return sendTimeStr;
        }

        public int getIsRead() {
            return isRead;
        }

        public String getAppUrl() {
            return appUrl;
        }

        public long getSendTime() {
            return sendTime;
        }

        public String getH5Url() {
            return h5Url;
        }

        public String getCoverUrl() {
            return coverUrl;
        }

        public int getCompanyId() {
            return companyId;
        }

        public int getPageType() {
            return pageType;
        }

        public String getMsgContent() {
            return msgContent;
        }

        public String getMsgTitle() {
            return msgTitle;
        }

        public int getSendType() {
            return sendType;
        }

        public long getId() {
            return id;
        }

        public String getMark() {
            return mark;
        }

        @Override
        public int getItemType() {
            return itemType;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }
    }
}
