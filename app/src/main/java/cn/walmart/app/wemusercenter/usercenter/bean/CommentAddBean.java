package cn.walmart.app.wemusercenter.usercenter.bean;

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
        private String content;
        private String isHideUserName;
        private String mainMpId;
        private String mainOrderCode;
        private List<EvaluateItemsBean> evaluateItems;

        public List<EvaluateItemsBean> getEvaluateItems() {
            return evaluateItems;
        }

        public void setEvaluateItems(List<EvaluateItemsBean> evaluateItems) {
            this.evaluateItems = evaluateItems;
        }

        public String getMainMpId() {
            return mainMpId;
        }

        public void setMainMpId(String mainMpId) {
            this.mainMpId = mainMpId;
        }

        public String getMainOrderCode() {
            return mainOrderCode;
        }

        public void setMainOrderCode(String mainOrderCode) {
            this.mainOrderCode = mainOrderCode;
        }



        private List<MpcPicListBean> mpcPicList;

        public String getIsHideUserName() {
            return isHideUserName;
        }

        public void setIsHideUserName(String isHideUserName) {
            this.isHideUserName = isHideUserName;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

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

        public List<MpcPicListBean> getMpcPicList() {
            return mpcPicList;
        }

        public void setMpcPicList(List<MpcPicListBean> mpcPicList) {
            this.mpcPicList = mpcPicList;
        }

        public static class MpcPicListBean {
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
        public static class EvaluateItemsBean {
            private String evaluateId;
            private String chooseTags;

            public String getEvaluateId() {
                return evaluateId;
            }

            public void setEvaluateId(String evaluateId) {
                this.evaluateId = evaluateId;
            }

            public String getChooseTags() {
                return chooseTags;
            }

            public void setChooseTags(String chooseTags) {
                this.chooseTags = chooseTags;
            }
        }

        }
}
