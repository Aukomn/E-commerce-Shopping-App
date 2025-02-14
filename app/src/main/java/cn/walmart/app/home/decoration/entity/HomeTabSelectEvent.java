package cn.walmart.app.home.decoration.entity;

public class HomeTabSelectEvent {
    private int index;
    public HomeTabSelectEvent(int i) {
        index = i;
    }

    public int getIndex() {
        return index;
    }
}
