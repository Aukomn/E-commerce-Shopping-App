package cn.walmart.app.search;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public class SearchAssistant {

    public List<String> getHistoryWords(Context context) {
        List<String> words = new ArrayList<>();
        words.add("极摩客");
        words.add("自行车");
        words.add("6800");
        words.add("RG406H");
        words.add("烘干机");
        words.add("Switch");
        return words;
    }

    public void getSuggestKeywords(getSuggestKeywordsCallback callback) {
        callback.onSuggestKeywordsGet(getHistoryWords(null));
    }

    public interface getSuggestKeywordsCallback {
        void onSuggestKeywordsGet(List<String> keywords);
    }

    public void searchItems(String keywords, SearchItemsCallback callback) {
        callback.onSearchResultReceive(getHistoryWords(null));
    }

    public interface SearchItemsCallback {
        void onSearchResultReceive(List<String> itemList);
    }
}
