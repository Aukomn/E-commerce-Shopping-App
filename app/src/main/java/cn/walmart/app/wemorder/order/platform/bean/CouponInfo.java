package cn.walmart.app.wemorder.order.platform.bean;

import java.util.List;

import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

/**
 * 首页优惠券信息
 */
public class CouponInfo {

    private int totalPage;
    private int pageNow;
    private List<CouponItem> listObj;
    private int total;

   public static class CouponItem implements EngineEntity {
        private long id;

        private String title;

        private long startTime;

        private long endTime;

        // 促销状态 0 未审核 1 待审核 2未开始 3 审核不通过 4 进行中 5 已结束 6 已关闭
        private int status;
        private int type;
        private int subType;
        private String descZh;
        private String descEn;
        private String remark;
        // 领取类型 0 常规领取 1 积分兑换 2 好友助力
        private int receiveType;
        private String faceValue;  //面值
        private int useLimit;  // 使用条件 有值：满XX元可用，无值：无使用门槛
        private int spentPoints;
        private int sortValue;
        private int couponType;  // 券类型 0-商品券 1-运费券
        List<CouponConfig> configs;
        private String customTitle;  //自定义标签
        private String customSubTitle;  //自定义副标题 必须
        private Object ext;
        private int couponStatus;  //  1-待领取 2-去使用

       public int getCouponStatus() {
           return couponStatus;
       }

       public void setCouponStatus(int couponStatus) {
           this.couponStatus = couponStatus;
       }

       public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getSubType() {
            return subType;
        }

        public void setSubType(int subType) {
            this.subType = subType;
        }

        public String getDescZh() {
            return descZh;
        }

        public void setDescZh(String descZh) {
            this.descZh = descZh;
        }

        public String getDescEn() {
            return descEn;
        }

        public void setDescEn(String descEn) {
            this.descEn = descEn;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public int getReceiveType() {
            return receiveType;
        }

        public void setReceiveType(int receiveType) {
            this.receiveType = receiveType;
        }

        public String getFaceValue() {
            return faceValue;
        }

        public void setFaceValue(String faceValue) {
            this.faceValue = faceValue;
        }

        public int getUseLimit() {
            return useLimit;
        }

        public void setUseLimit(int useLimit) {
            this.useLimit = useLimit;
        }

        public int getSpentPoints() {
            return spentPoints;
        }

        public void setSpentPoints(int spentPoints) {
            this.spentPoints = spentPoints;
        }

        public int getSortValue() {
            return sortValue;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }

        public int getCouponType() {
            return couponType;
        }

        public void setCouponType(int couponType) {
            this.couponType = couponType;
        }

        public List<CouponConfig> getConfigs() {
            return configs;
        }

        public void setConfigs(List<CouponConfig> configs) {
            this.configs = configs;
        }

        public String getCustomTitle() {
            return customTitle;
        }

        public void setCustomTitle(String customTitle) {
            this.customTitle = customTitle;
        }

        public String getCustomSubTitle() {
            return customSubTitle;
        }

        public void setCustomSubTitle(String customSubTitle) {
            this.customSubTitle = customSubTitle;
        }

        public Object getExt() {
            return ext;
        }

        public void setExt(Object ext) {
            this.ext = ext;
        }

        class CouponConfig{
            private int refType;
            private int refId;
            private int type;
            private String value;

            public int getRefType() {
                return refType;
            }

            public void setRefType(int refType) {
                this.refType = refType;
            }

            public int getRefId() {
                return refId;
            }

            public void setRefId(int refId) {
                this.refId = refId;
            }

            public int getType() {
                return type;
            }

            public void setType(int type) {
                this.type = type;
            }

            public String getValue() {
                return value;
            }

            public void setValue(String value) {
                this.value = value;
            }
        }
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public int getPageNow() {
        return pageNow;
    }

    public void setPageNow(int pageNow) {
        this.pageNow = pageNow;
    }

    public List<CouponItem> getListObj() {
        return listObj;
    }

    public void setListObj(List<CouponItem> listObj) {
        this.listObj = listObj;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }


}
