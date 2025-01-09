package cn.walmart.app.wemmodel.event;

public class BuriedPointEvent {
    public  int pointType = 0; //停止滑动，开始曝光埋点

    public BuriedPointEvent(int pointType) {
        this.pointType = pointType;
    }
}
