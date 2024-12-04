package cn.walmart.app.order.map;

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
        public Object arrivalTime;
        public int distince;
        public String courierPhone;
        public String logisticsStatus;
        public Object riderDistanceStr;
        public double longitude;
    }
}
