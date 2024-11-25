package cn.walmart.app.event;

/**
 * 页签选中事件
 */
public class TabSelectEvent extends BaseEvent{

    public static final int EVENT_TYPE_CHANGED = 0;// 切换 Tab

    private String moduleId;
    public TabSelectEvent(Object sender, int type,String moduleId) {
        super(sender, type);
        this.moduleId = moduleId;
    }

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }
}
