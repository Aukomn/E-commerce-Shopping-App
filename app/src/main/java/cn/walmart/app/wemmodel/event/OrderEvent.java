package cn.walmart.app.wemmodel.event;

//订单事件
public class OrderEvent extends BaseEvent {

    //订单取消时间到了
    public static final int TYPE_SYSTEM_CANCELED = 1;

    public static final int TYPE_UPDATE_DATA = 99;

    //操作
    public int mOperation;

    //订单号
    public String mOrderNo;

    public boolean changedTab;

    public OrderEvent(Object sender, int type) {
        super(sender, type);
    }

    public OrderEvent(Object sender, int type, String orderNo) {
        super(sender, type);
        mOrderNo = orderNo;
    }

    public OrderEvent(Object sender, int type, int operation, String orderNo) {
        super(sender, type);
        mOperation = operation;
        mOrderNo = orderNo;
    }

    public int getOperation() {
        return mOperation;
    }

    public String getOrderNo() {
        return mOrderNo;
    }

    public boolean isChangedTab() {
        return changedTab;
    }

    public void setChangedTab(boolean changedTab) {
        this.changedTab = changedTab;
    }
}
