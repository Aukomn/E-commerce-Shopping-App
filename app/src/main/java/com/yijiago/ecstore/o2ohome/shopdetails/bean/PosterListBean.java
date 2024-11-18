package com.yijiago.ecstore.o2ohome.shopdetails.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * 作者：张海清
 * 海报信息
 */
public class PosterListBean {

    /**
     * code : 0
     * data : {"total":1,"totalPages":1,"posters":[{"companyId":2100001,"createTime":1625550154000,"createUserid":21020516038410,"createUsername":"15161226122","endTime":1720195200000,"endTimeStr":"2024-07-06","id":162555015379818636,"isDeleted":0,"mpCount":2,"name":"测试","pageNum":null,"pageSize":null,"positiveFlag":null,"posterSkuList":null,"posterUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625550142281_84.62263581943648_77a5a812-d84e-4770-909c-c985debfe0de.jpeg","startTime":1625500800000,"startTimeStr":"2021-07-06","storeId":2106150000008995,"timeSlot":null,"timeSlots":null,"timeType":1,"type":null,"updateTime":null,"updateUserid":null,"updateUsername":null,"weekDay":"[1, 2, 3, 4, 5, 6, 0]","weeks":null}]}
     * fullStackTrace : null
     * message : null
     * new : null
     * success : true
     * total : null
     * trace : null
     * ut : null
     */

    private String code;
    private DataBean data;
    private boolean success;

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


    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }


    public static class DataBean {
        /**
         * total : 1
         * totalPages : 1
         * posters : [{"companyId":2100001,"createTime":1625550154000,"createUserid":21020516038410,"createUsername":"15161226122","endTime":1720195200000,"endTimeStr":"2024-07-06","id":162555015379818636,"isDeleted":0,"mpCount":2,"name":"测试","pageNum":null,"pageSize":null,"positiveFlag":null,"posterSkuList":null,"posterUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625550142281_84.62263581943648_77a5a812-d84e-4770-909c-c985debfe0de.jpeg","startTime":1625500800000,"startTimeStr":"2021-07-06","storeId":2106150000008995,"timeSlot":null,"timeSlots":null,"timeType":1,"type":null,"updateTime":null,"updateUserid":null,"updateUsername":null,"weekDay":"[1, 2, 3, 4, 5, 6, 0]","weeks":null}]
         */

        private int total;
        private int totalPages;
        private List<PostersBean> posters;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public List<PostersBean> getPosters() {
            return posters;
        }

        public void setPosters(List<PostersBean> posters) {
            this.posters = posters;
        }

        public static class PostersBean {
            /**
             * companyId : 2100001
             * createTime : 1625550154000
             * createUserid : 21020516038410
             * createUsername : 15161226122
             * endTime : 1720195200000
             * endTimeStr : 2024-07-06
             * id : 162555015379818636
             * isDeleted : 0
             * mpCount : 2
             * name : 测试
             * pageNum : null
             * pageSize : null
             * positiveFlag : null
             * posterSkuList : null
             * posterUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625550142281_84.62263581943648_77a5a812-d84e-4770-909c-c985debfe0de.jpeg
             * startTime : 1625500800000
             * startTimeStr : 2021-07-06
             * storeId : 2106150000008995
             * timeSlot : null
             * timeSlots : null
             * timeType : 1
             * type : null
             * updateTime : null
             * updateUserid : null
             * updateUsername : null
             * weekDay : [1, 2, 3, 4, 5, 6, 0]
             * weeks : null
             */

            private int companyId;
            private long createTime;
            private long createUserid;
            private String createUsername;
            private long endTime;
            private String endTimeStr;
            private long id;
            private int isDeleted;
            private int mpCount;
            private String name;
            private String posterUrl;
            private long startTime;
            private String startTimeStr;
            private long storeId;
            private int timeType;
            private String weekDay;

            public int getCompanyId() {
                return companyId;
            }

            public void setCompanyId(int companyId) {
                this.companyId = companyId;
            }

            public long getCreateTime() {
                return createTime;
            }

            public void setCreateTime(long createTime) {
                this.createTime = createTime;
            }

            public long getCreateUserid() {
                return createUserid;
            }

            public void setCreateUserid(long createUserid) {
                this.createUserid = createUserid;
            }

            public String getCreateUsername() {
                return createUsername;
            }

            public void setCreateUsername(String createUsername) {
                this.createUsername = createUsername;
            }

            public long getEndTime() {
                return endTime;
            }

            public void setEndTime(long endTime) {
                this.endTime = endTime;
            }

            public String getEndTimeStr() {
                return endTimeStr;
            }

            public void setEndTimeStr(String endTimeStr) {
                this.endTimeStr = endTimeStr;
            }

            public long getId() {
                return id;
            }

            public void setId(long id) {
                this.id = id;
            }

            public int getIsDeleted() {
                return isDeleted;
            }

            public void setIsDeleted(int isDeleted) {
                this.isDeleted = isDeleted;
            }

            public int getMpCount() {
                return mpCount;
            }

            public void setMpCount(int mpCount) {
                this.mpCount = mpCount;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getPosterUrl() {
                return posterUrl;
            }

            public void setPosterUrl(String posterUrl) {
                this.posterUrl = posterUrl;
            }

            public long getStartTime() {
                return startTime;
            }

            public void setStartTime(long startTime) {
                this.startTime = startTime;
            }

            public String getStartTimeStr() {
                return startTimeStr;
            }

            public void setStartTimeStr(String startTimeStr) {
                this.startTimeStr = startTimeStr;
            }

            public long getStoreId() {
                return storeId;
            }

            public void setStoreId(long storeId) {
                this.storeId = storeId;
            }

            public int getTimeType() {
                return timeType;
            }

            public void setTimeType(int timeType) {
                this.timeType = timeType;
            }

            public String getWeekDay() {
                return weekDay;
            }

            public void setWeekDay(String weekDay) {
                this.weekDay = weekDay;
            }
        }
    }
}
