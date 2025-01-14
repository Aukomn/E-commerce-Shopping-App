package cn.walmart.app.wemhome.bean;

import cn.walmart.app.home.decoration.engine.inf.EngineEntity;

public class ThreeColumnsTitle implements EngineEntity {

    private String title;

    private String name;

    private boolean check;

    //  tab图片地址链接
    private String pic;

    private int width;

    public ThreeColumnsTitle(String title, String name, boolean check) {
        this.title = title;
        this.name = name;
        this.check = check;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean getCheck() {
        return check;
    }

    public void setCheck(boolean check) {
        this.check = check;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }
}
