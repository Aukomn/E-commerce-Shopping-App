package cn.walmart.app.order.map;

import java.util.List;

public class TransportDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public String deliveryBusinessId;
        public double latitude;
        public String latestUpdateTime;
        public String remark;
        public Object url;
        public String courierName;
        public String deliveryId;
        public Object arrivalTimeStr;
        public String deliveryCompanyName;
        public String deliveryCompanyPhone;
        public String extField7;
        public String extField8;
        public Object arrivalTime;
        public String receiveFinishLocation;
        public int distince;
        public String deliveryLogoUrl;
        public String courierPhone;
        public String logisticsStatus;
        public Object riderDistanceStr;
        public double longitude;
        public List<String> receiveFinishImgList;
    }
}
