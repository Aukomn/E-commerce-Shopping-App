package com.yijiago.ecstore.constant;

import com.yijiago.ecstore.bean.model.ShareInfo;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * ClassName: SysGloabl
 * Description:全局常量
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.constant
 * @date 2021/7/2 5:44 PM
 */
public class SysGlobal {
    /**
     *
     */
    public static final String PLATFORM_1 = "1";

    /**
     *
     */
    public static final String PLATFORM_2 = "2";

    /**
     *
     */
    public static final String PLATFORM_3 = "3";

    /**
     *
     */
    public static final String PLATFORM_4 = "4";

    /**
     *
     */
    public static final String PLATFORM_5 = "5";

    public static class SortType {
        /**
         * 排序方式
         * "10","综合",
         * "12", "最新发布",
         * "13","价格从低到高",
         * "14", "价格从高到低",
         * "15", "销量从高到低",
         * "16", "评分从高到低",
         * "17","评论数量从高到低",
         * "23","积分价格从低到高",
         * "24", "积分价格从高到低"
         */
        public static final String SORT_10 = "30";
        public static final String SORT_12 = "12";
        public static final String SORT_13 = "13";
        public static final String SORT_14 = "14";
        public static final String SORT_15 = "15";
        public static final String SORT_16 = "16";
        public static final String SORT_17 = "17";
        public static final String SORT_23 = "23";
        public static final String SORT_24 = "24";
    }

    /**
     * 协议信息类型
     */
    public static class EntryType {
        /**
         * 用户协议
         */
        public static final String TYPE_3 = "3";
        /**
         * 隐私协议
         */
        public static final String TYPE_11 = "11";
        /**
         * 注销协议
         */
        public static final String TYPE_13 = "13";
        /**
         * 优惠券说明
         */
        public static final String TYPE_14 = "14";

        public static final String TYPE_15 = "15";

        /**
         * 处方单协议说明
         */
        public static final String TYPE_16 = "16";

        /**
         * 进口个人申报委托协议说明
         */
        public static final String TYPE_17 = "17";

        // PLUS会员使用规则及权益说明
        public static final String TYPE_18 = "18";
        // 自提团用户服务协议
        public static final String TYPE_25 = "25";

        //沃尔玛会员省钱包规则
        public static final String TYPE_26 = "26";
        //VIP会员服务协议
        public static final String TYPE_27 = "27";
        //沃尔玛会员省钱包协议
        public static final String TYPE_28 = "28";
    }

    /**
     * 最外层类型
     */
    public static class ChannelType {
        /**
         * 0到家商家
         */
        public static final int TYPE_0 = 0;

        /**
         * 1实物类商家
         */
        public static final int TYPE_1 = 1;

        /**
         * 2跨境购商家
         */
        public static final int TYPE_2 = 2;

        /**
         * 3服务类商家
         */
        public static final int TYPE_3 = 3;

        /**
         * 4全平台
         */
        public static final int TYPE_4 = 4;

        /**
         * 5联盛团
         */
        public static final int TYPE_5 = 5;
    }

    /**
     * 店铺类型
     */
    public static class OperateType {
        /**
         * 0到家商家
         */
        public static final int TYPE_0 = 0;

        /**
         * 1实物类商家
         */
        public static final int TYPE_1 = 1;

        /**
         * 2跨境购商家
         */
        public static final int TYPE_2 = 2;

        /**
         * 3服务类商家
         */
        public static final int TYPE_3 = 3;

        /**
         * 4全平台
         */
        public static final int TYPE_4 = 4;

        /**
         * 5联盛团
         */
        public static final int TYPE_5 = 5;
    }

    private static SupportFragment mainFragment;

    public static SupportFragment getMainFragment() {
        return mainFragment;
    }

    public static void setMainFragment(SupportFragment fragment) {
        mainFragment = fragment;
    }

    /**
     * 获取AreaCode
     */
    public static String getAreaCode() {
        ShareInfo shareInfo = ShareInfo.getInstance();
        //用定位的区号
        return shareInfo != null ? shareInfo.getPriceAreaCode() : "";
        //return shareInfo != null ? shareInfo.getAreaCode() : "";
    }
}
