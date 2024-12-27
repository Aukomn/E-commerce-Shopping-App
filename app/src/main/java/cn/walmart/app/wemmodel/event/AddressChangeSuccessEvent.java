package cn.walmart.app.wemmodel.event;


//重新定位成功
public class AddressChangeSuccessEvent extends BaseEvent {

    public static final int TYPE_CHANGE_SUCCESS = 0; //定位成功

    public AddressChangeSuccessEvent(Object sender, int type) {
        super(sender, type);
    }
}
