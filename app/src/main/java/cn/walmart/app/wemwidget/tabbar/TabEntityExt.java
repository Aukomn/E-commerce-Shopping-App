package cn.walmart.app.wemwidget.tabbar;

import com.flyco.tablayout.listener.CustomTabEntity;

public interface TabEntityExt extends CustomTabEntity {

    String getTabSelectedIconByUrl();

    String getTabUnselectedIconByUrl();

}
