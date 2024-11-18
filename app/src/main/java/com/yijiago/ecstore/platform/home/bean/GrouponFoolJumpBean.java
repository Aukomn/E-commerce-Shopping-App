package com.yijiago.ecstore.platform.home.bean;

public class GrouponFoolJumpBean {

    private int maxVal;
    private boolean foolJumpSwitch;
    private String foolJumpTitle;
    private Link link;
    public void setMaxVal(int maxVal) {
        this.maxVal = maxVal;
    }
    public int getMaxVal() {
        return maxVal;
    }

    public void setFoolJumpSwitch(boolean foolJumpSwitch) {
        this.foolJumpSwitch = foolJumpSwitch;
    }
    public boolean getFoolJumpSwitch() {
        return foolJumpSwitch;
    }

    public void setFoolJumpTitle(String foolJumpTitle) {
        this.foolJumpTitle = foolJumpTitle;
    }
    public String getFoolJumpTitle() {
        return foolJumpTitle;
    }

    public void setLink(Link link) {
        this.link = link;
    }
    public Link getLink() {
        return link;
    }

}