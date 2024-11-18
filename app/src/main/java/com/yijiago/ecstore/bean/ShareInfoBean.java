package com.yijiago.ecstore.bean;

/**
 * ClassName: ShareInfoBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.bean
 * @date 2021/8/8 2:28 PM
 */
public class ShareInfoBean {
    public String shareCode;
    public String title;
    public boolean shareHomePage;
    public String content;
    public boolean empty;
    public String sharePicUrl;
    public String linkUrl;
    public String channelCode;

    public String getShareCode() {
        return shareCode;
    }

    public void setShareCode(String shareCode) {
        this.shareCode = shareCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isShareHomePage() {
        return shareHomePage;
    }

    public void setShareHomePage(boolean shareHomePage) {
        this.shareHomePage = shareHomePage;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    public String getSharePicUrl() {
        return sharePicUrl;
    }

    public void setSharePicUrl(String sharePicUrl) {
        this.sharePicUrl = sharePicUrl;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }
}
