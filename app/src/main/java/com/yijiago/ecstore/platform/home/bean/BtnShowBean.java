package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

/**
 *
 */
public class BtnShowBean {

    private boolean displayScan;
    private boolean displayLocation;
    private boolean displayLang;
    private boolean displayNews;

    private boolean displayShare;
    private boolean isKF;
    public void setIsKF(boolean isKF) {
        this.isKF = isKF;
    }
    public boolean getIsKF() {
        return isKF;
    }
    public void setDisplayScan(boolean displayScan) {
        this.displayScan = displayScan;
    }
    public boolean getDisplayScan() {
        return displayScan;
    }

    public void setDisplayLocation(boolean displayLocation) {
        this.displayLocation = displayLocation;
    }
    public boolean getDisplayLocation() {
        return displayLocation;
    }

    public void setDisplayLang(boolean displayLang) {
        this.displayLang = displayLang;
    }
    public boolean getDisplayLang() {
        return displayLang;
    }

    public void setDisplayNews(boolean displayNews) {
        this.displayNews = displayNews;
    }
    public boolean getDisplayNews() {
        return displayNews;
    }

    public void setDisplayShare(boolean displayShare) {
        this.displayShare = displayShare;
    }
    public boolean getDisplayShare() {
        return displayShare;
    }

}
