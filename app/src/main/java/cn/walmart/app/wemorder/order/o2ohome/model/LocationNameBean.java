package cn.walmart.app.wemorder.order.o2ohome.model;

public class LocationNameBean {
    /** 标签名 */
    private String name;
    /** 是否选中 */
    public boolean isSelect;
    /** 是否是自定义标签 */
    public boolean isDiyTag;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }

    public boolean isDiyTag() {
        return isDiyTag;
    }

    public void setDiyTag(boolean diyTag) {
        isDiyTag = diyTag;
    }
}
