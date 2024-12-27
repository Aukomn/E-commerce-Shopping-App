package cn.walmart.app.wemmodel.event;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/28 0:30
 * @description : 主页切换页卡事件
 */
public class MainTabSelectEvent extends BaseEvent {

    private int position;

    public MainTabSelectEvent(int position) {
        this.position = position;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}
