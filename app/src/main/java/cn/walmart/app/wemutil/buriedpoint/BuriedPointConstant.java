package cn.walmart.app.wemutil.buriedpoint;

/**
 * 所有埋点的key都定义在这里，不要重复定义
 */
public class BuriedPointConstant {
    // app退出后启动时
    public static final String app_launch="app_launch";
    // app退到后台或者失去焦点
    public static final String exit_wxapp="exit_wxapp";


    // 用户进入浏览页时
    public static final String browse_wxapp_page="browse_wxapp_page";
    // 用户离开当前页面时，任何形式 eg:离开app，返回上一页，点击底部tab等
    public static final String leave_wxapp_page="leave_wxapp_page";

    // app安装后首次打开时才触发
    public static final String app_install="app_install";

}
