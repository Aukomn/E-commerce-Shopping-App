package com.yijiago.ecstore.seckill.bean;

import java.util.List;

/**
 * ClassName: SecondKillTimelist
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.seckill.bean
 * @date 2021/6/29 7:46 PM
 */
public class SecondKillTimeList {
    private List<TimeListBean> timeList;

    public List<TimeListBean> getTimeList() {
        return timeList;
    }

    public void setTimeList(List<TimeListBean> timeList) {
        this.timeList = timeList;
    }

    public static class TimeListBean {
        /**
         * date : 今日秒杀
         * times : [{"monthOrDay":"06月29日","statusStr":"秒杀中","sysTime":1624967002964,"timeStr":"00:00","startTime":1624896000000,"endTime":1624978800000,"promotionId":2106280000003089,"yearAndMonthAndDay":"2021/06/29","status":2}]
         */
        private String date;
        private List<TimesBean> times;

        public void setDate(String date) {
            this.date = date;
        }

        public void setTimes(List<TimesBean> times) {
            this.times = times;
        }

        public String getDate() {
            return date;
        }

        public List<TimesBean> getTimes() {
            return times;
        }
    }

    public static class TimesBean {
        /**
         * monthOrDay : 06月29日
         * statusStr : 秒杀中
         * sysTime : 1624967002964
         * timeStr : 00:00
         * startTime : 1624896000000
         * endTime : 1624978800000
         * promotionId : 2106280000003089
         * yearAndMonthAndDay : 2021/06/29
         * status : 2
         */
        private String monthOrDay;
        private String statusStr;
        private long sysTime;
        private String timeStr;
        private long startTime;
        private long endTime;
        private long promotionId;
        private String yearAndMonthAndDay;
        /**
         * 1表示即将开始 2表示秒杀中 3表示已结束
         */
        private int status;
        private int currentSelect = 0;

        private String promotionTitle;
        private String sharePoster;
        private String programSharePictures;

        public void setMonthOrDay(String monthOrDay) {
            this.monthOrDay = monthOrDay;
        }

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }

        public void setSysTime(long sysTime) {
            this.sysTime = sysTime;
        }

        public void setTimeStr(String timeStr) {
            this.timeStr = timeStr;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public void setYearAndMonthAndDay(String yearAndMonthAndDay) {
            this.yearAndMonthAndDay = yearAndMonthAndDay;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getMonthOrDay() {
            return monthOrDay;
        }

        public String getStatusStr() {
            return statusStr;
        }

        public long getSysTime() {
            return sysTime;
        }

        public String getTimeStr() {
            return timeStr;
        }

        public long getStartTime() {
            return startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public String getYearAndMonthAndDay() {
            return yearAndMonthAndDay;
        }

        public int getStatus() {
            return status;
        }

        public int getCurrentSelect() {
            return currentSelect;
        }

        public void setCurrentSelect(int currentSelect) {
            this.currentSelect = currentSelect;
        }

        public String getPromotionTitle() {
            return promotionTitle;
        }

        public void setPromotionTitle(String promotionTitle) {
            this.promotionTitle = promotionTitle;
        }

        public String getSharePoster() {
            return sharePoster;
        }

        public void setSharePoster(String sharePoster) {
            this.sharePoster = sharePoster;
        }

        public String getProgramSharePictures() {
            return programSharePictures;
        }

        public void setProgramSharePictures(String programSharePictures) {
            this.programSharePictures = programSharePictures;
        }
    }
}
