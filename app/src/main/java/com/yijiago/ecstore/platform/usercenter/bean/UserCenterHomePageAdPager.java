package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 适配器 -
 */
public class UserCenterHomePageAdPager {
    /**
     * code : 0
     * data : {"PERSIONAL_HOME_PAGE":[{"cacheTimeStr":"2021-07-21 22:58:32","channelCode":"110001","countdown":"剩余9天","endTime":1627716736000,"goods":false,"id":2107110000013397,"imageUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1625988875807_79.38835247267512_877a00d7-8250-47dc-9de6-52d588de98eb.jpg","labelRule":0,"linkUrl":"http://www.baidu.com","name":"九江银行积分互换1","platform":5,"refType":0,"showType":1,"sort":1625988880597,"startTime":1625988736000,"type":1}]}
     * message : 操作成功
     */

    private String code;
    private DataBean data;
    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static class DataBean {
        private List<PERSIONALHOMEPAGEBean> PERSIONAL_HOME_PAGE;

        public List<PERSIONALHOMEPAGEBean> getPERSIONAL_HOME_PAGE() {
            return PERSIONAL_HOME_PAGE;
        }

        public void setPERSIONAL_HOME_PAGE(List<PERSIONALHOMEPAGEBean> PERSIONAL_HOME_PAGE) {
            this.PERSIONAL_HOME_PAGE = PERSIONAL_HOME_PAGE;
        }

        private List<PERSIONALHOMEPAGEBean> home_popup;

        public List<PERSIONALHOMEPAGEBean> getHome_popup() {
            return home_popup;
        }

        public void setHome_popup(List<PERSIONALHOMEPAGEBean> home_popup) {
            this.home_popup = home_popup;
        }

        public static class PERSIONALHOMEPAGEBean {
            /**
             * cacheTimeStr : 2021-07-21 22:58:32
             * channelCode : 110001
             * countdown : 剩余9天
             * endTime : 1627716736000
             * goods : false
             * id : 2107110000013397
             * imageUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1625988875807_79.38835247267512_877a00d7-8250-47dc-9de6-52d588de98eb.jpg
             * labelRule : 0
             * linkUrl : http://www.baidu.com
             * name : 九江银行积分互换1
             * platform : 5
             * refType : 0
             * showType : 1
             * sort : 1625988880597
             * startTime : 1625988736000
             * type : 1
             */

            private String cacheTimeStr;
            private String channelCode;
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

            public int getType() {
                return type;
            }

            public void setType(int type) {
                this.type = type;
            }
        }
    }
}
