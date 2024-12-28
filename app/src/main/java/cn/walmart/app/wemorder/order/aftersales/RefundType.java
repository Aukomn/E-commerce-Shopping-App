package cn.walmart.app.wemorder.order.aftersales;

public class RefundType {

    public static String getType(int type) {
        String ret = "";
        switch (type) {
            case 1://实物
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_10";
                break;
            case 0://到家
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_9";
                break;
            case 2://跨境
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_11";
                break;
            case 3://服务
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_12";
                break;
        }

        return ret;
    }

    public static String getSHType(int type) {
        String ret = "";
        switch (type) {
            case 1://实物
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_14";
                break;
            case 0://到家
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_13";
                break;
            case 2://跨境
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_15";
                break;
            case 3://服务
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_16";
                break;
            case 4://券商品
                ret = "oms-api/public/order/code/listByCategory/RETURN_REASON_22";
                break;
        }

        return ret;
    }

}
