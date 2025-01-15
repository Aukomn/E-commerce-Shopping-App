package cn.walmart.app.wemorder.orderbean;

import java.util.List;

public class TransportDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    @Override
    public String toString() {
        return "TransportDataBean{" +
                "code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", success=" + success +
                '}';
    }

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
        public double distince;
        public String deliveryLogoUrl;
        public String courierPhone;
        public String logisticsStatus;
        public Object riderDistanceStr;
        public double longitude;
        public List<String> receiveFinishImgList;

        @Override
        public String toString() {
            return "DataDTO{" +
                    "deliveryBusinessId='" + deliveryBusinessId + '\'' +
                    ", latitude=" + latitude +
                    ", latestUpdateTime='" + latestUpdateTime + '\'' +
                    ", remark='" + remark + '\'' +
                    ", url=" + url +
                    ", courierName='" + courierName + '\'' +
                    ", deliveryId='" + deliveryId + '\'' +
                    ", arrivalTimeStr=" + arrivalTimeStr +
                    ", deliveryCompanyName='" + deliveryCompanyName + '\'' +
                    ", deliveryCompanyPhone='" + deliveryCompanyPhone + '\'' +
                    ", extField7='" + extField7 + '\'' +
                    ", extField8='" + extField8 + '\'' +
                    ", arrivalTime=" + arrivalTime +
                    ", receiveFinishLocation='" + receiveFinishLocation + '\'' +
                    ", distince=" + distince +
                    ", deliveryLogoUrl='" + deliveryLogoUrl + '\'' +
                    ", courierPhone='" + courierPhone + '\'' +
                    ", logisticsStatus='" + logisticsStatus + '\'' +
                    ", riderDistanceStr=" + riderDistanceStr +
                    ", longitude=" + longitude +
                    ", receiveFinishImgList=" + receiveFinishImgList +
                    '}';
        }
    }
}
