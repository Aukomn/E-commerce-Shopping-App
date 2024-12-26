package cn.walmart.app.wemorder.orderbean;

import java.util.List;

public class LogisticInfoDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    @Override
    public String toString() {
        return "LogisticInfoDataBean{" +
                "code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", success=" + success +
                '}';
    }

    public static class DataDTO {



        public String deliveryCompanyId;
        public String deliveryExpressNbr;
        public String deliveryCompanyName;
        public String deliveryCompanyPhone;
        public int deliveryType;
        public String deliveryRemark;
        public String deliveryLogoUrl;
        public String receiveStatusStr;
        public List<DetailVOListDTO> detailVOList;

        public static class DetailVOListDTO {
            public String remark;
            public String logisticsTime;

            @Override
            public String toString() {
                return "DetailVOListDTO{" +
                        "remark='" + remark + '\'' +
                        ", logisticsTime='" + logisticsTime + '\'' +
                        '}';
            }
        }
    }
}
