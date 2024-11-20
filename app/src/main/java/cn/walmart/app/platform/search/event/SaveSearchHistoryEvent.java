package cn.walmart.app.platform.search.event;

public class SaveSearchHistoryEvent {
    public String keyword;

    public SaveSearchHistoryEvent(String keyword) {
        this.keyword = keyword;
    }
}
