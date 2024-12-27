package cn.walmart.app.wemorder.order.aftersales.bean;

import java.util.List;

public class OrderlogisticsBean {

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
        private String deliveryCompanyId;
        private String deliveryExpressNbr;
        private String deliveryCompanyName;
        private String deliveryCompanyPhone;
        private Integer deliveryType;
        private String deliveryRemark;
        private String receiveStatusStr;
        private List<DetailVOListDTO> detailVOList;

        public String getDeliveryCompanyId() {
            return deliveryCompanyId;
        }

        public void setDeliveryCompanyId(String deliveryCompanyId) {
            this.deliveryCompanyId = deliveryCompanyId;
        }

        public String getDeliveryExpressNbr() {
            return deliveryExpressNbr;
        }

        public void setDeliveryExpressNbr(String deliveryExpressNbr) {
            this.deliveryExpressNbr = deliveryExpressNbr;
        }

        public String getDeliveryCompanyName() {
            return deliveryCompanyName;
        }

        public void setDeliveryCompanyName(String deliveryCompanyName) {
            this.deliveryCompanyName = deliveryCompanyName;
        }

        public String getDeliveryCompanyPhone() {
            return deliveryCompanyPhone;
        }

        public void setDeliveryCompanyPhone(String deliveryCompanyPhone) {
            this.deliveryCompanyPhone = deliveryCompanyPhone;
        }

        public Integer getDeliveryType() {
            return deliveryType;
        }

        public void setDeliveryType(Integer deliveryType) {
            this.deliveryType = deliveryType;
        }

        public String getDeliveryRemark() {
            return deliveryRemark;
        }

        public void setDeliveryRemark(String deliveryRemark) {
            this.deliveryRemark = deliveryRemark;
        }

        public String getReceiveStatusStr() {
            return receiveStatusStr;
        }

        public void setReceiveStatusStr(String receiveStatusStr) {
            this.receiveStatusStr = receiveStatusStr;
        }

        public List<DetailVOListDTO> getDetailVOList() {
            return detailVOList;
        }

        public void setDetailVOList(List<DetailVOListDTO> detailVOList) {
            this.detailVOList = detailVOList;
        }

        public static class DetailVOListDTO {
            private String remark;
            private String logisticsTime;
               private String select;
            private String name;

            public String getName() {
                return name;
            }

            public String getSelect() {
                return select;
            }

            public void setSelect(String select) {
                this.select = select;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getRemark() {
                return remark;
            }

            public void setRemark(String remark) {
                this.remark = remark;
            }

            public String getLogisticsTime() {
                return logisticsTime;
            }

            public void setLogisticsTime(String logisticsTime) {
                this.logisticsTime = logisticsTime;
            }
        }
    }
}

