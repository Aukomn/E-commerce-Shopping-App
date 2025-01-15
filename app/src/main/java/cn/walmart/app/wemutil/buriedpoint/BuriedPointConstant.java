package cn.walmart.app.wemutil.buriedpoint;

/**
 * 所有埋点的key都定义在这里，不要重复定义
 */
public class BuriedPointConstant {
    // app退出后启动时
    public static final String app_launch = "app_launch";
    // app退到后台或者失去焦点
    public static final String exit_app = "exit_wxapp";



    // 用户进入浏览页时
    public static final String browse_wxapp_page = "browse_wxapp_page";
    // 用户离开当前页面时，任何形式 eg:离开app，返回上一页，点击底部tab等
    public static final String leave_wxapp_page = "leave_wxapp_page";

    // app安装后首次打开时才触发
    public static final String app_install = "app_install";

    // 点击 type
    public static final String type_tap = "tap";
    // 分类页商品卡曝光 type
    public static final String type_expose_sku_component = "expose_sku_component";

    // 分类页商品卡点击 type
    public static final String type_trigger_sku_component = "trigger_sku_component";

    // 分类页商品加购 type
    public static final String type_add_to_cart = "add_to_cart";




    // 商品一级分类点击 name
    public static final String name_tap_category1 = "tap_category1";
    // 商品二级分类点击 name
    public static final String name_tap_category2 = "tap_category2";
    // 商品三级分类点击 name
    public static final String name_tap_category3 = "tap_category3";
    // 分类页商品卡曝光 name
    public static final String name_view_sku_card = "view_sku_card";
    // 分类页商品卡点击 name
    public static final String name_tap_sku_card = "tap_sku_card";
    // 分类页商品加购 name
    public static final String name_add_to_cart = "add_to_cart";

    // 手动点击搜索 name
    public static final String name_tap__manual_word_search = "tap__manual_word_search";
    // 联想词曝光 name
    public static final String name_view_sugword_search = "view_sugword_search";
    // 联想词点击 name
    public static final String name_tap_sugword_search = "tap_sugword_search";
    // 最近搜索曝光 name
    public static final String name_view_latest_search = "view_latest_search";
    // 最近搜索点击 name
    public static final String name_tap_latest_search = "tap_latest_search";

    // 曝光
    public static final String type_view = "view";

    public static final String desktop="desktop";
    public static final String deeplink="deeplink";
    public static final String other="other";
    public static final String return_status="return_status";





}
