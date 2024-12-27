package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;

import cn.walmart.app.R;

import razerdp.basepopup.BasePopupWindow;

public class PlatformShopDetailsPopup extends BasePopupWindow {

    public PlatformShopDetailsPopup(Context context) {
        super(context);

        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_platform_shop_details);
    }
}
