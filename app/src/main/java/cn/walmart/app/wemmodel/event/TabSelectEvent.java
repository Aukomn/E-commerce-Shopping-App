package cn.walmart.app.wemmodel.event;

import java.util.List;

import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;

/**
 * 页签选中事件
 */
public class TabSelectEvent extends BaseEvent{

    public static final int EVENT_TYPE_CHANGED = 0;// 切换 Tab

    public static final int EVENT_SHOW_TAB_WINDOW = 1; //  显示tab 弹窗
    private  List<ThreeColumnsTitle> allCates;

    private int mPos;
    public TabSelectEvent(Object sender, int type,int pos) {
        super(sender, type);
        this.mPos = pos;
    }

    public TabSelectEvent(Object sender, int type, List<ThreeColumnsTitle> allCate) {
        super(sender, type);
        this.allCates = allCate;
    }

    public List<ThreeColumnsTitle> getAllCates() {
        return allCates;
    }

    public void setAllCates(List<ThreeColumnsTitle> allCates) {
        this.allCates = allCates;
    }

    public int getPos() {
        return mPos;
    }

    public void setPos(int pos) {
        this.mPos = pos;
    }
}
