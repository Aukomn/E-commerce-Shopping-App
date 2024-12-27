package cn.walmart.app.wemmodel.event;

/**
 * @author j0d0pdy
 */
public class PushOnlineEvent {
    private final String payload;
    private final String taskId;
    private final String messageId;

    public PushOnlineEvent(String payload, String taskId, String messageId) {
        this.payload = payload;
        this.taskId = taskId;
        this.messageId = messageId;
    }

    public String getPayload() {
        return payload;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getMessageId() {
        return messageId;
    }
}
