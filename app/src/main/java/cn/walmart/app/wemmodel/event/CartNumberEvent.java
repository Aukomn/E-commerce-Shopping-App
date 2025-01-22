package cn.walmart.app.wemmodel.event;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/8/11 21:38
 * @description : 更新购物车数量
 */
public class CartNumberEvent extends BaseEvent {
    private int num;
    private String ids;
    private int[] startLocation;

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public int[] getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(int[] startLocation) {
        this.startLocation = startLocation;
    }

    public String getIds() {
        return ids;
    }

    public void setIds(String ids) {
        this.ids = ids;
    }
}
