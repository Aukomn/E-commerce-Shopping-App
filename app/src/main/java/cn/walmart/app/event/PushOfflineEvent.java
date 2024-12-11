package cn.walmart.app.event;

/**
 * @author j0d0pdy
 */
public class PushOfflineEvent {
    private final String payload;

    public PushOfflineEvent(String payload) {
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }
}
