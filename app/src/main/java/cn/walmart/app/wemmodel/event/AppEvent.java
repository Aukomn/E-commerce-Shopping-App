package cn.walmart.app.wemmodel.event;

//app事件
public class AppEvent extends BaseEvent {

    public static final int TYPE_ENTER_FOREGROUND = 0; //进入前台

    public AppEvent(Object sender, int type) {
        super(sender, type);
    }
}
