package com.yijiago.ecstore.widget.tabBar;

import androidx.annotation.DrawableRes;

import com.flyco.tablayout.listener.CustomTabEntity;

public class TabEntity implements CustomTabEntity {

    public String title;
    @DrawableRes
    public int unSelectedIcon;
    @DrawableRes
    public int selectedIcon;

    private String normalIconUrl;
    private String selectedIconUrl;

    public TabEntity(String title) {
        this.title = title;
    }

    public TabEntity(String title, @DrawableRes int selectedIcon, @DrawableRes int unSelectedIcon) {
        this.title = title;
        this.selectedIcon = selectedIcon;
        this.unSelectedIcon = unSelectedIcon;
    }

    @Override
    public String getTabTitle() {
        return title;
    }

    @Override
    public int getTabSelectedIcon() {
        return selectedIcon;
    }

    @Override
    public int getTabUnselectedIcon() {
        return unSelectedIcon;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNormalIconUrl() {
        return normalIconUrl;
    }

    public void setNormalIconUrl(String normalIconUrl) {
        this.normalIconUrl = normalIconUrl;
    }

    public String getSelectedIconUrl() {
        return selectedIconUrl;
    }

    public void setSelectedIconUrl(String selectedIconUrl) {
        this.selectedIconUrl = selectedIconUrl;
    }
}
