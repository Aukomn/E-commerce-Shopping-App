package cn.walmart.app.order.aftersales.dialog;

import java.util.List;

public class SelectTimeBean {

    private String code;

    private String message;

    private DataDTO data;

    private Boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class DataDTO {

        private String date;

        private List<ArriveStoreTimeListDTO> arriveStoreTimeList;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public List<ArriveStoreTimeListDTO> getArriveStoreTimeList() {
            return arriveStoreTimeList;
        }

        public void setArriveStoreTimeList(List<ArriveStoreTimeListDTO> arriveStoreTimeList) {
            this.arriveStoreTimeList = arriveStoreTimeList;
        }


        public static class ArriveStoreTimeListDTO {

            private Integer sort;

            private String timeStr;

            private Boolean canChoice;
            private Boolean isXZcanChoice;

            private List<String> timeList;

            public Integer getSort() {
                return sort;
            }

            public void setSort(Integer sort) {
                this.sort = sort;
            }

            public String getTimeStr() {
                return timeStr;
            }

            public Boolean getXZcanChoice() {
                return isXZcanChoice;
            }

            public void setXZcanChoice(Boolean XZcanChoice) {
                isXZcanChoice = XZcanChoice;
            }

            public void setTimeStr(String timeStr) {
                this.timeStr = timeStr;
            }

            public Boolean isCanChoice() {
                return canChoice;
            }

            public void setCanChoice(Boolean canChoice) {
                this.canChoice = canChoice;
            }

            public List<String> getTimeList() {
                return timeList;
            }

            public void setTimeList(List<String> timeList) {
                this.timeList = timeList;
            }
        }
    }
}
