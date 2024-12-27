package cn.walmart.app.wemwidget.tabBar;

import com.flyco.tablayout.listener.CustomTabEntity;

public interface TabEntityExt extends CustomTabEntity {

    String getTabSelectedIconByUrl();

    String getTabUnselectedIconByUrl();

}
