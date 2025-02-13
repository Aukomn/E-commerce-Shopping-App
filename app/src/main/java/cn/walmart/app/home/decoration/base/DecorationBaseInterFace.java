package cn.walmart.app.home.decoration.base;

import android.view.View;

import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;

public abstract interface DecorationBaseInterFace {
    void setClickListener(View view, Object item,int position);
    void setBuriedPointListener(View view, Object item,int parentPosition,int childPosition,boolean isClick);
}
