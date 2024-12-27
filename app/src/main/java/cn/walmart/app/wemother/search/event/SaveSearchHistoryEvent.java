package cn.walmart.app.wemother.search.event;

public class SaveSearchHistoryEvent {
    public String keyword;

    public SaveSearchHistoryEvent(String keyword) {
        this.keyword = keyword;
    }
}
