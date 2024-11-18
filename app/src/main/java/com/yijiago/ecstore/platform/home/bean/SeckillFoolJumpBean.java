package com.yijiago.ecstore.platform.home.bean;

public class SeckillFoolJumpBean {

    private int maxVal;
    private boolean foolJumpSwitch;
    private Link link;
    private String foolJumpTitle;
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

    public void setLink(Link link) {
        this.link = link;
    }
    public Link getLink() {
        return link;
    }

    public void setFoolJumpTitle(String foolJumpTitle) {
        this.foolJumpTitle = foolJumpTitle;
    }
    public String getFoolJumpTitle() {
        return foolJumpTitle;
    }

}