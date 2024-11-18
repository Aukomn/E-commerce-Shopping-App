package com.yijiago.ecstore.order.o2ohome.model;

/**
 * ClassName: Type
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.model
 * @date 2021/6/28 2:09 PM
 */
public interface DistributeType {
    /**
     * 快递物流
     */
    String TYPE_10 = "10";

    /**
     * 现场提货--现提
     */
    String TYPE_20 = "20";

    /**
     * 现场提货--择日提
     */
    String TYPE_21 = "21";

    /**
     * 外面配送
     */
    String TYPE_22 = "22";

    /**
     * 商家自配送
     */
    String TYPE_23 = "23";

    /**
     * 到店自提
     */
    String TYPE_24 = "24";

}
