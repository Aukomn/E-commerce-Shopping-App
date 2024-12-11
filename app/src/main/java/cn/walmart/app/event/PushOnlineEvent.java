package cn.walmart.app.event;

/**
 * @author j0d0pdy
 */
public class PushOnlineEvent {
    private final String payload;

    public PushOnlineEvent(String payload) {
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }
}
