package cn.walmart.app.wemmodel.event;

//用户事件
public class UserEvent extends BaseEvent {

    public static final int TYPE_LOGIN = 0; //登录
    public static final int TYPE_LOGOUT = 1; //登出

    public UserEvent(Object sender, int type) {
        super(sender, type);
    }
}
