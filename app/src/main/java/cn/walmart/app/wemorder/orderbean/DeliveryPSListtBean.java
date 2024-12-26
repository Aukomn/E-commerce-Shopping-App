package cn.walmart.app.wemorder.orderbean;

import java.util.List;

public class DeliveryPSListtBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public Object deliveryProviderInfo;
        public OrderInfoDeliveryDTO orderInfoDelivery;
        public List<LogisticsStatusLogsDTO> logisticsStatusLogs;
        public String latestUpdateTime;
        public String deliveryLogoUrl;
        public String remark;
        public String deliveryCompanyName;
        public String deliveryCompanyPhone;

        @Override
        public String toString() {
            return "DataDTO{" +
                    "deliveryProviderInfo=" + deliveryProviderInfo +
                    ", orderInfoDelivery=" + orderInfoDelivery +
                    ", logisticsStatusLogs=" + logisticsStatusLogs +
                    ", latestUpdateTime='" + latestUpdateTime + '\'' +
                    ", deliveryLogoUrl='" + deliveryLogoUrl + '\'' +
                    ", remark='" + remark + '\'' +
                    ", deliveryCompanyName='" + deliveryCompanyName + '\'' +
                    ", deliveryCompanyPhone='" + deliveryCompanyPhone + '\'' +
                    '}';
        }

        public static class OrderInfoDeliveryDTO {
            public String storeId;
            public String orderId;
            public String externalOrderSequence;
            public String channelId;
            public String finalizeTime;
            public String goodReceiverName;
            public String province;
            public String city;
            public String district;
            public Object streetName;
            public String address;
            public Object zipcode;
            public String goodReceiverMobile;
            public int logisticsType;
            public double deliveryPackageWeight;
            public double deliveryPackageVolume;
            public double logisticsSendPrice;
            public Object goodsType;
            public int isQuote;
            public double questAccount;
            public Object deliveryJdPackageWeight;
            public String deliverySupplierId;
            public String deliveryBusinessId;
            public String deliverySheetCompanyName;
            public Object getOrderTime;
            public Object deliveryFinishTime;
            public Object recName;
            public Object recMobile;
            public Object expressReceivedRate;
            public Object logisticsCost;
            public String logisticsStatus;
            public Object logisticsEndStatusRemark;
            public Object logisticeRemark;
            public Object sendTime;
            public Object logisticsUpdateTime;
            public Object logisticeSummaryTime;
            public String createTime;
            public String updateTime;
            public int boxNumber;
            public Object reservedField1;
            public Object reservedField2;
            public Object senderName;
            public Object senderMobile;
            public int isAfterSale;
            public Object isPacking;
            public int isBilling;
            public String externalSeq;
            public String userId;
            public Object externalReturnId;
            public String currentCourierName;
            public String currentCourierTle;
            public String warehouseCode;
            public Object orderPrice;
            public Object orderQuantity;
            public String deliveryStartTime;
            public String deliveryEndTime;
            public Object changeLogisticsStatus;
            public String deliveryId;
            public Object adapterDeliveryId;
            public Object secondaryLogisticsStatus;
            public Object secondaryDeliveryBusinessId;
            public String operationType;
            public Object pickUpLocal;
            public int cancelPushChannel;
            public Object exchangeType;
            public Object requestType;
            public String pickStoreId;
            public Object commonType;
            public Object parentDeliverySupplierId;
            public Object logisticsRemark;
            public Object distributionArea;
            public Object thirdDeliveryPackageVolume;
            public Object thirdDeliveryPackageWeight;
            public Object thirdDeliveryFee;
            public Object thirdDeliveryDistance;
            public double receiverLng;
            public double receiverLat;
            public Object planPickupTime;
            public Object distributionBlock;
            public Object secondDistributionBlock;
            public Object secondDistributionBlockDescribe;
            public Object isFragile;
            public double deliveryDistance;
            public Object walkingDeliveryDistance;
            public Object subDeliveryId;
            public Object delayPublishTime;
            public Object sorting;
            public Object planDeliveryTime;
            public Object addTimeliness;
            public Object timelinessTaskNo;
            public Object subDeliveryCompanyName;
            public Object carNumber;
            public Object productCode;
            public Object externalOrderStatus;
            public Object isNeedInstall;
            public Object txDeliveredDetail;
            public Object receiveFinishType;
            public Object receiveFinishLocation;
            public Object receiveFinishImgs;
            public Object receiveFinishImgList;
            public Object hasFrozen;
            public Object usePackage;
            public Object deliveryOperateSource;
            public Object currentCourierTleType;
            public Object forceFinishUpload;
            public String hubId;
            public boolean desensitizedFlag;
            public Object orderChannelTag;
            public Object fulfillOrderNo;
            public Object fulfillRorderNo;
            public Object viaOfc;
            public Object operateTime;
            public Object waybillRouteId;

            @Override
            public String toString() {
                return "OrderInfoDeliveryDTO{" +
                        "storeId='" + storeId + '\'' +
                        ", orderId='" + orderId + '\'' +
                        ", externalOrderSequence='" + externalOrderSequence + '\'' +
                        ", channelId='" + channelId + '\'' +
                        ", finalizeTime='" + finalizeTime + '\'' +
                        ", goodReceiverName='" + goodReceiverName + '\'' +
                        ", province='" + province + '\'' +
                        ", city='" + city + '\'' +
                        ", district='" + district + '\'' +
                        ", streetName=" + streetName +
                        ", address='" + address + '\'' +
                        ", zipcode=" + zipcode +
                        ", goodReceiverMobile='" + goodReceiverMobile + '\'' +
                        ", logisticsType=" + logisticsType +
                        ", deliveryPackageWeight=" + deliveryPackageWeight +
                        ", deliveryPackageVolume=" + deliveryPackageVolume +
                        ", logisticsSendPrice=" + logisticsSendPrice +
                        ", goodsType=" + goodsType +
                        ", isQuote=" + isQuote +
                        ", questAccount=" + questAccount +
                        ", deliveryJdPackageWeight=" + deliveryJdPackageWeight +
                        ", deliverySupplierId='" + deliverySupplierId + '\'' +
                        ", deliveryBusinessId='" + deliveryBusinessId + '\'' +
                        ", deliverySheetCompanyName='" + deliverySheetCompanyName + '\'' +
                        ", getOrderTime=" + getOrderTime +
                        ", deliveryFinishTime=" + deliveryFinishTime +
                        ", recName=" + recName +
                        ", recMobile=" + recMobile +
                        ", expressReceivedRate=" + expressReceivedRate +
                        ", logisticsCost=" + logisticsCost +
                        ", logisticsStatus='" + logisticsStatus + '\'' +
                        ", logisticsEndStatusRemark=" + logisticsEndStatusRemark +
                        ", logisticeRemark=" + logisticeRemark +
                        ", sendTime=" + sendTime +
                        ", logisticsUpdateTime=" + logisticsUpdateTime +
                        ", logisticeSummaryTime=" + logisticeSummaryTime +
                        ", createTime='" + createTime + '\'' +
                        ", updateTime='" + updateTime + '\'' +
                        ", boxNumber=" + boxNumber +
                        ", reservedField1=" + reservedField1 +
                        ", reservedField2=" + reservedField2 +
                        ", senderName=" + senderName +
                        ", senderMobile=" + senderMobile +
                        ", isAfterSale=" + isAfterSale +
                        ", isPacking=" + isPacking +
                        ", isBilling=" + isBilling +
                        ", externalSeq='" + externalSeq + '\'' +
                        ", userId='" + userId + '\'' +
                        ", externalReturnId=" + externalReturnId +
                        ", currentCourierName='" + currentCourierName + '\'' +
                        ", currentCourierTle='" + currentCourierTle + '\'' +
                        ", warehouseCode='" + warehouseCode + '\'' +
                        ", orderPrice=" + orderPrice +
                        ", orderQuantity=" + orderQuantity +
                        ", deliveryStartTime='" + deliveryStartTime + '\'' +
                        ", deliveryEndTime='" + deliveryEndTime + '\'' +
                        ", changeLogisticsStatus=" + changeLogisticsStatus +
                        ", deliveryId='" + deliveryId + '\'' +
                        ", adapterDeliveryId=" + adapterDeliveryId +
                        ", secondaryLogisticsStatus=" + secondaryLogisticsStatus +
                        ", secondaryDeliveryBusinessId=" + secondaryDeliveryBusinessId +
                        ", operationType='" + operationType + '\'' +
                        ", pickUpLocal=" + pickUpLocal +
                        ", cancelPushChannel=" + cancelPushChannel +
                        ", exchangeType=" + exchangeType +
                        ", requestType=" + requestType +
                        ", pickStoreId='" + pickStoreId + '\'' +
                        ", commonType=" + commonType +
                        ", parentDeliverySupplierId=" + parentDeliverySupplierId +
                        ", logisticsRemark=" + logisticsRemark +
                        ", distributionArea=" + distributionArea +
                        ", thirdDeliveryPackageVolume=" + thirdDeliveryPackageVolume +
                        ", thirdDeliveryPackageWeight=" + thirdDeliveryPackageWeight +
                        ", thirdDeliveryFee=" + thirdDeliveryFee +
                        ", thirdDeliveryDistance=" + thirdDeliveryDistance +
                        ", receiverLng=" + receiverLng +
                        ", receiverLat=" + receiverLat +
                        ", planPickupTime=" + planPickupTime +
                        ", distributionBlock=" + distributionBlock +
                        ", secondDistributionBlock=" + secondDistributionBlock +
                        ", secondDistributionBlockDescribe=" + secondDistributionBlockDescribe +
                        ", isFragile=" + isFragile +
                        ", deliveryDistance=" + deliveryDistance +
                        ", walkingDeliveryDistance=" + walkingDeliveryDistance +
                        ", subDeliveryId=" + subDeliveryId +
                        ", delayPublishTime=" + delayPublishTime +
                        ", sorting=" + sorting +
                        ", planDeliveryTime=" + planDeliveryTime +
                        ", addTimeliness=" + addTimeliness +
                        ", timelinessTaskNo=" + timelinessTaskNo +
                        ", subDeliveryCompanyName=" + subDeliveryCompanyName +
                        ", carNumber=" + carNumber +
                        ", productCode=" + productCode +
                        ", externalOrderStatus=" + externalOrderStatus +
                        ", isNeedInstall=" + isNeedInstall +
                        ", txDeliveredDetail=" + txDeliveredDetail +
                        ", receiveFinishType=" + receiveFinishType +
                        ", receiveFinishLocation=" + receiveFinishLocation +
                        ", receiveFinishImgs=" + receiveFinishImgs +
                        ", receiveFinishImgList=" + receiveFinishImgList +
                        ", hasFrozen=" + hasFrozen +
                        ", usePackage=" + usePackage +
                        ", deliveryOperateSource=" + deliveryOperateSource +
                        ", currentCourierTleType=" + currentCourierTleType +
                        ", forceFinishUpload=" + forceFinishUpload +
                        ", hubId='" + hubId + '\'' +
                        ", desensitizedFlag=" + desensitizedFlag +
                        ", orderChannelTag=" + orderChannelTag +
                        ", fulfillOrderNo=" + fulfillOrderNo +
                        ", fulfillRorderNo=" + fulfillRorderNo +
                        ", viaOfc=" + viaOfc +
                        ", operateTime=" + operateTime +
                        ", waybillRouteId=" + waybillRouteId +
                        '}';
            }
        }

        public static class LogisticsStatusLogsDTO {
            public String storeId;
            public String deliverySupplierId;
            public int statusBefore;
            public int status;
            public String statusName;
            public String opeTitle;
            public String opeTime;
            public Object courier;
            public String opeRemark;
            public String opeName;
            public String courierTel;
            public String waybillCode;
            public int lat;
            public int lng;
            public Object gpsTime;
            public String createTime;
            public int isUse;
            public Object deliveryBusinessId;
            public String updateTime;
            public Object deliverySupplierIdList;
            public Object opeLat;
            public Object opeLng;
            public String statusAndCreateTime;
        }
    }
}
