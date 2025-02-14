package cn.walmart.app.home.decoration.entity;

import android.view.View;

public class HomeTabSelectEvent {
    private int index;
    private int type;//1:点击，2：滚动
    private View v;
    public HomeTabSelectEvent(int i,int type) {
        index = i;
        this.type = type;
    }

    public int getIndex() {
        return index;
    }

    public int getType() {
        return type;
    }

    public View getV() {
        return v;
    }

    public void setV(View v) {
        this.v = v;
    }
}
