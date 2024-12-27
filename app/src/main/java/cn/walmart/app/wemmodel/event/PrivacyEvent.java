package cn.walmart.app.wemmodel.event;

public class PrivacyEvent extends BaseEvent {

    //类型
    public static final int TYPE_SECRECY_PRIVACY = 1001; //隐私政策
    public static final int TYPE_USER_PRIVACY = 1002; //用户服务协议
    public static final int TYPE_SDK_PRIVACY = 1003; //SDK获取个人信息条款
    public static final int TYPE_THIRD_PRIVACY = 1004; //与第三方共享信息条款
    public static final int TYPE_PERSION_PRIVACY = 1005; //个人信息收集与使用清单


    //授权码
    private final String mCode;

    public PrivacyEvent(Object sender, int type, String code) {
        super(sender, type);
        mCode = code;
    }

    public String getCode() {
        return mCode;
    }{

    }
}
