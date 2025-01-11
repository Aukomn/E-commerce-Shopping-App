package cn.walmart.app.wemutil.constant;

import cn.walmart.app.BuildConfig;

///常量
public interface Constant {
    int CHOOSE_REQUEST = 1888;//图片回调

    static String getHost2() {
        return environment.develop.ODY;    // 正式环境地址
//        return Env.QA.equals(BuildConfig.FLAVOR) ? environment.develop.ODY : environment.online.ODY;
    }

    static String getWapHost() {
//        return environment.online.WAP_HOST;
        return Env.QA.equals(BuildConfig.FLAVOR) ? environment.develop.WAP_HOST : environment.online.WAP_HOST;
    }

    static String getHost() {
//        return environment.online.HOST;
        return Env.QA.equals(BuildConfig.FLAVOR) ? environment.develop.HOST : environment.online.HOST;
    }

    static String getDomain() {
//        return environment.online.DOMAIN;
        return Env.QA.equals(BuildConfig.FLAVOR) ? environment.develop.DOMAIN : environment.online.DOMAIN;
    }

    interface service {
        String HOT_LINE = "400-079-2999";
    }

    static boolean isOnline() {
        return Constant.getHost2().startsWith("http://www.yijiago.com/");
    }

    /**
     *
     */
    interface web {
        /* 商品详情 - https://pre.yijiago.com/h5/#/goods/ */
        String URL_GOODS_DETAIL = Constant.getWapHost() + "goods/";

        /* 首页发现 - https://pre.yijiago.com/h5/#/channel-recommend */
        String URL_HOME_DISCOVER = Constant.getWapHost() + "channel-recommend";

        /* 店铺首页 - https://pre.yijiago.com/h5/#/shopcenter/ */
        String URL_SHOP_HOME = Constant.getWapHost() + "shopcenter/";


        /* 电子购物卡 - https://pre.yijiago.com/h5/#/member-change */
        String URL_GIFT_CARD = Constant.getWapHost() + "member-change";

        /* 申请退款 - https://pre.yijiago.com/h5/#/member-refund/%s?from=app */
        String URL_APPLY_REFUND = Constant.getWapHost() + "member-refund/%s?from=app";


        /* 申请售后（退货退款） - https://pre.yijiago.com/h5/#/member-aftersales/%s?from=app */
        String URL_APPLY_AFTER_SALES_RETURN = Constant.getWapHost() + "member-aftersales-refund/%s/REFUND_GOODS/%b?from=app";

        /* 申请售后（仅退款） - https://pre.yijiago.com/h5/#/member-aftersales/%s?from=app */
        String URL_APPLY_AFTER_SALES_REFUND = Constant.getWapHost() + "member-aftersales-refund/%s/ONLY_REFUND/%b?from=app";

        /* 退款详情 - https://pre.yijiago.com/h5/#/member-aftersales-detail/%s?from=app */
        String URL_REFUND_DETAIL = Constant.getWapHost() + "member-aftersales-detail/%s";


        /* 普通订单 - 评价 - https://pre.yijiago.com/h5/#/member-rate-add/%s/%s?from=app */
        String URL_COMMENT_ADD = Constant.getWapHost() + "member-rate-add/%s/%s?from=app";


        /* 超市到家 - 评价 - https://pre.yijiago.com/h5/#/member-rate-add/%s/%s?from=app */
        String URL_MARKETS_RATE = Constant.getWapHost() + "member-Chaorate/%s/%s?from=app";

        /* 联盛团主页 分享 */
        String URL_GROUP_INDEX = "pages/lsTuan/pages/index/index?hermesId=%s&shareCode=%s";
        String URL_GROUP_INDEX_PAGE = "pages/lsTuan/pages/index/index";

        /* 联盛团活动 分享 */
        String URL_GROUP_ACTIVE = "pages/lsTuan/pages/lstSearch/index?hermesId=%s&shareCode=%s";
        String URL_GROUP_ACTIVE_PAGE = "pages/lsTuan/pages/lstSearch/index";

        /* 秒杀 分享 */
        String URL_SECOND_KILL = "pages/activity/pages/seckill/index";
        String URL_SECOND_KILL_PAGE = "pages/activity/pages/seckill/index?scene=%s";

        /*领红包*/
        String URL_REDPACKET="pages/redPacket/pages/index2/index?orderCode=%s";

        /* 普通、全球购店铺首页路径 */
        String URL_GLOBAL_HOME_ACTIVE = "pages/shopHome/pages/putongStore/index/index?storeId=%s&shareCode=%s";
        /* 服务类店铺首页路径 */
        String URL_SERVICE_HOME_ACTIVE = "pages/shopHome/pages/fuwuStore/index/index?storeId=%s&shareCode=%s";
        /* 平台营销页路径 */
        String URL_PLATFORM_HOME_ACTIVE = "pages/artHome/pages/index/index?pageId=%s&shareCode=%s";
        /* 店铺营销页路径 */
        String URL_SHOP_HOME_ACTIVE = "pages/artHome/pages/index/index?pageId=%s&storeId=%s&shareCode=%s";
        /* 店铺营销页路径 */
        String URL_DAO_JIA_HOME_ACTIVE = "pages/shopHome/pages/daojiaStore/index/index?storeId=%s&shareCode=%s";

    }


    interface environment {

        interface online {

            String HOST = "https://api-hyper.walmartmobile.cn/";

            String WAP_HOST = "https://api-hyper.walmartmobile.cn/";

            String DOMAIN = "api-hyper.walmartmobile.cn";

            //String ODY = "http://www.yijiago.com/";
//            String ODY = "http://mbco-wem-dev.oudianyun.com/";
            String ODY = "https://api-hyper.walmartmobile.cn/";
        }

        interface preview {

            String HOST = "https://pre.yijiago.com/index.php/topapi/";

            String WAP_HOST = "https://pre.yijiago.com/h5/#/";

            String DOMAIN = "pre.yijiago.com";

            String ODY = "http://dev.yijiago.com/";
        }

        interface develop {

            String HOST = "https://www.yijiago.com/index.php/topapi/";

            String WAP_HOST = "https://www.yijiago.com/h5/#/";

            String DOMAIN = "www.yijiago.com";

            //String ODY = "http://www.yijiago.com/";
//            String ODY = "http://mbco-wem-dev.oudianyun.com/";
            String ODY = "https://api-qa-hyper.walmartmobile.cn/";

        }
    }

    interface prefs {
        String KEY_LAST_APP_CODE = "LAUNCHER_VERSION_CODE";

        String KEY_PRIVACY_AGREEMENT = "LAUNCHER_PRIVACY_AGREEMENT";
        String KEY_PRIVACY_NOTIFICATION = "LAUNCHER_PRIVACY_NOTIFICATION";

        String KEY_SEARCH_RECORD = "searchHistory";

        String KEY_ENVIRONMENT_SWITCHING = "KEY_ENVIRONMENT_SWITCHING";

        String KEY_APP_VERSION = "key_app_version";

    }

    interface permissionDialog {
        String LOCATION_ALLOW_ONCE = "location_allow_once";

        String CAMERA_ALLOW_ONCE = "camera_allow_once";

        String CONTACTS_ALLOW_ONCE = "contacts_allow_once";

        String LOCATION_SHOU_YE_ALLOW_ONCE = "location_shou_ye_allow_once";
    }

    interface sdk {
        interface tencent {
            String WE_CHAT_APP_ID = "wxbb30c30e6704ff16";

            String WE_CHAT_APPSECRET = "abc3afaa8b6a682e17f599d85781a338";

            String MINI_APP_ID = "gh_2bdd4e3d12f4";
        }

        interface bank {
            String CMB_APP_ID = "0791630127";
        }

        interface dx {
            String APP_ID = "bbc8f84a0e63e8f94d2fd6cc9d93d124";
        }

        //一键登录
        interface oneKey {
            String APP_ID_OL = "1a678199abaad63e3da19a28692718ea";
        }
    }

    /**
     * 智齿客服api
     */
    interface SobotApi {
        //默认SaaS平台域名为:https://api.sobot.com
        //String API_HOST = "https://api.sobot.com";

        //腾讯云服务
        String API_HOST = "https://www.soboten.com";

        // 平台Id  必填 请联系对应的客服申请
        String PLATFORM_UNION_CODE = "1071";

        // 平台标识 秘钥 请联系对应的客服申请
        String PLATFORM_SECRET_KEY = "r2fk403U0V17";

        //APP_KEY
        String APP_KEY = "3a74867af5f84a969b134c99e37756f5";

        //预设技能组编号
        String GROUP_ID = "0f778f84335d4f51ad5f19ee7c1842c8";
        //预设技能组名称，选填
        String GROUP_NAME = "平台客服";

        //1仅机器人 2仅人工 3机器人优先 4人工优先
        int SERVICE_MODE = 2;
    }

    interface cz {
        String PAY_ORDER_TYPE = "4";
        String PLATFORM_ID = "0";
        String NEED_ORDER = "0";
        String COMPANY_ID = "3000";
    }
    String POSITION="POSITION";
    int POSTDELAYED=1500;

    String CURRENTADDRESSINFO="CurrentAddressInfo";

    interface Env {
        String PRO = "pro";
        String QA = "qa";
    }
}
