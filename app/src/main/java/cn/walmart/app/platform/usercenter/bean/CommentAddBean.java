package cn.walmart.app.platform.usercenter.bean;

import java.util.List;

public class CommentAddBean {
    private String isHideUserName;
    private String logisticsRate;
    private String serviceRate;
    private String riderCode;
    private String merchantCode;

    public String getIsHideUserName() {
        return isHideUserName;
    }

    public void setIsHideUserName(String isHideUserName) {
        this.isHideUserName = isHideUserName;
    }

    public String getLogisticsRate() {
        return logisticsRate;
    }

    public void setLogisticsRate(String logisticsRate) {
        this.logisticsRate = logisticsRate;
    }

    public String getServiceRate() {
        return serviceRate;
    }

    public void setServiceRate(String serviceRate) {
        this.serviceRate = serviceRate;
    }

    public String getRiderCode() {
        return riderCode;
    }

    public void setRiderCode(String riderCode) {
        this.riderCode = riderCode;
    }

    public String getMerchantCode() {
        return merchantCode;
    }

    public void setMerchantCode(String merchantCode) {
        this.merchantCode = merchantCode;
    }

    public static class CommentAddListBean {
        private String type;
        private String soItemId;
        private List<mpcPicListBean> mpcPicList;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getSoItemId() {
            return soItemId;
        }

        public void setSoItemId(String soItemId) {
            this.soItemId = soItemId;
        }

        public List<mpcPicListBean> getMpcPicList() {
            return mpcPicList;
        }

        public void setMpcPicList(List<mpcPicListBean> mpcPicList) {
            this.mpcPicList = mpcPicList;
        }

        public static class mpcPicListBean {
            private String type;
            private String url;

            public String getType() {
                return type;
            }

            public void setType(String type) {
                this.type = type;
            }

            public String getUrl() {
                return url;
            }

            public void setUrl(String url) {
                this.url = url;
            }
        }

        }
}
