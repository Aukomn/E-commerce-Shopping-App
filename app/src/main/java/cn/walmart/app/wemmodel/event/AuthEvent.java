package cn.walmart.app.wemmodel.event;

//授权事件
public class AuthEvent extends BaseEvent {

    //类型
    public static final int TYPE_WEIXIN = 0; //微信授权

    //授权码
    private final String mCode;

    public AuthEvent(Object sender, int type, String code) {
        super(sender, type);
        mCode = code;
    }

    public String getCode() {
        return mCode;
    }
}
