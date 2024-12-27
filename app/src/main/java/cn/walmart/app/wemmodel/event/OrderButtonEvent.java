package cn.walmart.app.wemmodel.event;

public class OrderButtonEvent {
    private boolean isUpData;

    public boolean isUpData() {
        return isUpData;
    }

    public void setUpData(boolean upData) {
        isUpData = upData;
    }

    public OrderButtonEvent(boolean isUpData) {
        this.isUpData = isUpData;
    }
}
