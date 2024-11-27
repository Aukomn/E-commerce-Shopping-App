package cn.walmart.app.order.map;

import java.util.List;

public class LogisticInfoDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public String deliveryCompanyId;
        public String deliveryExpressNbr;
        public String deliveryCompanyName;
        public String deliveryCompanyPhone;
        public int deliveryType;
        public String deliveryRemark;
        public String receiveStatusStr;
        public List<DetailVOListDTO> detailVOList;

        public static class DetailVOListDTO {
            public String remark;
            public String logisticsTime;
        }
    }
}
