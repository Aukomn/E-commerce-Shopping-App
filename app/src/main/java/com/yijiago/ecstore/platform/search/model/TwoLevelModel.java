package com.yijiago.ecstore.platform.search.model;

public class TwoLevelModel {
    private String screen_string;
    private int screen_id;
    boolean check;

    public String getScreen_string() {
        return screen_string;
    }

    public void setScreen_string(String screen_string) {
        this.screen_string = screen_string;
    }

    public int getScreen_id() {
        return screen_id;
    }

    public void setScreen_id(int screen_id) {
        this.screen_id = screen_id;
    }

    public boolean isCheck() {
        return check;
    }

    public void setCheck(boolean check) {
        this.check = check;
    }
}
