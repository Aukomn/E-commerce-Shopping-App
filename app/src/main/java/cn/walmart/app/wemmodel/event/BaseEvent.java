package cn.walmart.app.wemmodel.event;

//事件基础对象
public class BaseEvent {

    //发送通知对象
    private Object mSender;

    //类型
    private int mType;

    public Object getSender() {
        return mSender;
    }

    public int getType() {
        return mType;
    }

    public BaseEvent() {
    }

    public BaseEvent(Object sender, int type) {
        mSender = sender;
        mType = type;
    }
}
