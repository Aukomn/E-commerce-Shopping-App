package cn.walmart.app.wemmodel.event;


public class AddCartEvent extends BaseEvent {

    private int type = 0;

    @Override
    public int getType() {
        return type;
    }

    public AddCartEvent setType(int type) {
        this.type = type;
        return this;
    }

}
