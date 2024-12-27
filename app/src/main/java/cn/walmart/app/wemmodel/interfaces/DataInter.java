package cn.walmart.app.wemmodel.interfaces;

import com.kk.taurus.playerbase.assist.InterEvent;

public interface DataInter {

    interface Event extends InterEvent {

        int EVENT_CODE_REQUEST_BACK = -100;

        int EVENT_CODE_REQUEST_CLOSE = -101;

        int EVENT_CODE_REQUEST_OFF_VOLUME = -102;

        int EVENT_CODE_REQUEST_ON_VOLUME = -103;

        int EVENT_CODE_REQUEST_TOGGLE_SCREEN = -104;

        int EVENT_CODE_ERROR_SHOW = -111;

    }
}
