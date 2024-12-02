package cn.walmart.app.order.platform.bean;

import java.util.List;

/**
 * 首页优惠券信息
 */
public class CouponInfo {

    private int totalPage;
    private int pageNow;
    private List<CouponItem> listObj;
    private int total;

    class CouponItem{
        private int id;

        private String title;

        private String startTime;

        private String endTime;

        // 促销状态 0 未审核 1 待审核 2未开始 3 审核不通过 4 进行中 5 已结束 6 已关闭
        private int status;
        private int type;
        private int subType;
        private String descZh;
        private String descEn;
        private String remark;
        // 领取类型 0 常规领取 1 积分兑换 2 好友助力
        private int receiveType;
        private String faceValue;  //面值
        private int useLimit;  // 使用条件 有值：满XX元可用，无值：无使用门槛
        private int spentPoints;
        private int sortValue;
        private int couponType;  // 券类型 0-商品券 1-运费券
        List<CouponConfig> configs;
        private String customTitle;  //自定义标签
        private String customSubTitle;  //自定义副标题 必须
        private Object ext;

        class CouponConfig{
            private int refType;
            private int refId;
            private int type;
            private String value;
        }
    }

}
