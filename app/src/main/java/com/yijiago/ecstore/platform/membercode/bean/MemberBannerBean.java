package com.yijiago.ecstore.platform.membercode.bean;

import java.util.List;

/**
 * 会员码页面banner数据
 * Created by llliao on 2021/7/20 14:45.
 */
public class MemberBannerBean {

    private List<MemberChannelBean> member_channel;

    public List<MemberChannelBean> getMember_channel() {
        return member_channel;
    }

    public void setMember_channel(List<MemberChannelBean> member_channel) {
        this.member_channel = member_channel;
    }

    public static class MemberChannelBean {
        /**
         * cacheTimeStr : 2021-07-20 14:40:53
         * channelCode : 110001
         * content : 312123312
         * countdown : 剩余41天
         * endTime : 1630342496000
         * goods : false
         * id : 2107130000000544
         * imageUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1626752716154_43.14960159314825_d952ddc9-79df-41d0-b048-cf09790cebd7.jpg
         * labelRule : 0
         * linkUrl : http://www.baidu.com
         * name : 九银积分互换
         * platform : 5
         * refType : 0
         * showType : 1
         * sort : 1626109054251
         * startTime : 1626108896000
         * title : 312123312
         * type : 1
         */

        private String cacheTimeStr;
        private String channelCode;
        private String content;
        private String countdown;
        private long endTime;
        private boolean goods;
        private long id;
        private String imageUrl;
        private int labelRule;
        private String linkUrl;
        private String name;
        private int platform;
        private int refType;
        private int showType;
        private long sort;
        private long startTime;
        private String title;
        private int type;

        public String getCacheTimeStr() {
            return cacheTimeStr;
        }

        public void setCacheTimeStr(String cacheTimeStr) {
            this.cacheTimeStr = cacheTimeStr;
        }

        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getCountdown() {
            return countdown;
        }

        public void setCountdown(String countdown) {
            this.countdown = countdown;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public boolean isGoods() {
            return goods;
        }

        public void setGoods(boolean goods) {
            this.goods = goods;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public int getLabelRule() {
            return labelRule;
        }

        public void setLabelRule(int labelRule) {
            this.labelRule = labelRule;
        }

        public String getLinkUrl() {
            return linkUrl;
        }

        public void setLinkUrl(String linkUrl) {
            this.linkUrl = linkUrl;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPlatform() {
            return platform;
        }

        public void setPlatform(int platform) {
            this.platform = platform;
        }

        public int getRefType() {
            return refType;
        }

        public void setRefType(int refType) {
            this.refType = refType;
        }

        public int getShowType() {
            return showType;
        }

        public void setShowType(int showType) {
            this.showType = showType;
        }

        public long getSort() {
            return sort;
        }

        public void setSort(long sort) {
            this.sort = sort;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }
    }
}
