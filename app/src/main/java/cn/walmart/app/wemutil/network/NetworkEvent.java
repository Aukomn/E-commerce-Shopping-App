package cn.walmart.app.wemutil.network;

public class NetworkEvent {
    private boolean old;
    private boolean now;
    public NetworkEvent(boolean old,boolean now) {
        this.old = old;
        this.now = now;
    }

    public boolean isOld() {
        return old;
    }

    public boolean isNow() {
        return now;
    }
}
