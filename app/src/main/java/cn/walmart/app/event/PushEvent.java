package cn.walmart.app.event;

/**
 * @author j0d0pdy
 */
public class PushEvent {
    private final String payload;

    public PushEvent(String payload) {
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }
}
