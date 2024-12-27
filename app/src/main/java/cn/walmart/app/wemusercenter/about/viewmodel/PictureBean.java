package cn.walmart.app.wemusercenter.about.viewmodel;

/**
 * 文件名：cn.walmart.app.platform.about.viewmodel.PictureBean
 * 描  述：
 */
public class PictureBean {
    private int id;
    private boolean isSelect;
    private int icon;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }

    public int getIcon() {
        return icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public PictureBean(int id, boolean isSelect,int icon) {
        this.id = id;
        this.isSelect = isSelect;
        this.icon = icon;
    }
}
