package cn.walmart.app.search;

import android.app.Activity;
import android.media.Image;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.scwang.smartrefresh.layout.SmartRefreshLayout;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.activity.BaseActivity;
import cn.walmart.app.platform.cart.fragment.CartFragment;

public class SearchActivity extends BaseActivity implements View.OnClickListener {

    private final SearchAssistant searchAssistant = new SearchAssistant();

    @BindView(R.id.search_layout)
    LinearLayout searchLayout;
    @BindView(R.id.search_history_layout)
    LinearLayout searchHistoryLayout;
    @BindView(R.id.keyword_suggest_layout)
    LinearLayout keywordSuggestLayout;
    @BindView(R.id.filter_layout)
    LinearLayout filterLayout;
    @BindView(R.id.content_layout)
    FrameLayout contentLayout;
    @BindView(R.id.search_result_refresh_layout)
    SmartRefreshLayout searchResultRefreshLayout;
    @BindView(R.id.filter_detail_layout)
    LinearLayout filterDetailLayout;

    @BindView(R.id.go_back)
    ImageView goBack;
    @BindView(R.id.search_editText)
    EditText searchEditText;
    @BindView(R.id.search_confirm)
    TextView searchConfirm;
    @BindView(R.id.go_to_cart_layout)
    RelativeLayout gotoCartLayout;

    @BindView(R.id.keyword_history_recycleView)
    RecyclerView historyKeywordsRecycleView;
    @BindView(R.id.keyword_suggest_recyclerView)
    RecyclerView suggestKeywordsRecycleView;
    @BindView(R.id.search_result_recycleView)
    RecyclerView searchResultRecycleView;
    @BindView(R.id.search_suggest_recyclerView)
    RecyclerView searchSuggestRecycleView;

    @Override
    protected int getLayoutId() {
        return R.layout.search_activity;
    }

    @Override
    protected void init(View view) {
        List<String> historyKeyWord = searchAssistant.getHistoryWords(this);
        setPageState(STATE_FIRST_IN);
    }

    @OnClick({R.id.go_back, R.id.search_editText, R.id.search_confirm, R.id.go_to_cart_layout,})
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.go_back:
                finish();
                break;
            case R.id.go_to_cart_layout:
                start(CartFragment.newInstance(true));
                finish();
                break;
            case R.id.search_editText:
                setPageState(STATE_INPUT);
                break;
            case R.id.search_confirm:
                String keyWord = searchEditText.getText().toString();
                searchAssistant.searchItems(keyWord, itemList -> {

                });
                break;
        }
    }

    private static final int STATE_FIRST_IN = 0;
    private static final int STATE_INPUT = 1;
    private static final int STATE_SEARCH_LIST_RESULT = 2;
    private static final int STATE_SEARCH_NO_RESULT = 3;
    private static final int STATE_OPEN_FILTER = 4;

    private void setPageState(int state) {
        switch (state) {
            case STATE_FIRST_IN:
                searchHistoryLayout.setVisibility(View.VISIBLE);
                keywordSuggestLayout.setVisibility(View.GONE);
                filterLayout.setVisibility(View.GONE);
                contentLayout.setVisibility(View.GONE);
                searchResultRefreshLayout.setVisibility(View.GONE);
                filterDetailLayout.setVisibility(View.GONE);

                searchConfirm.setVisibility(View.VISIBLE);
                gotoCartLayout.setVisibility(View.GONE);
                break;
            case STATE_INPUT:
                searchHistoryLayout.setVisibility(View.GONE);
                keywordSuggestLayout.setVisibility(View.VISIBLE);
                filterLayout.setVisibility(View.GONE);
                contentLayout.setVisibility(View.GONE);
                searchResultRefreshLayout.setVisibility(View.GONE);
                filterDetailLayout.setVisibility(View.GONE);

                searchConfirm.setVisibility(View.VISIBLE);
                gotoCartLayout.setVisibility(View.GONE);
                break;
            case STATE_SEARCH_LIST_RESULT:
                searchHistoryLayout.setVisibility(View.GONE);
                keywordSuggestLayout.setVisibility(View.GONE);
                filterLayout.setVisibility(View.VISIBLE);
                contentLayout.setVisibility(View.VISIBLE);
                searchResultRefreshLayout.setVisibility(View.VISIBLE);
                filterDetailLayout.setVisibility(View.GONE);

                searchConfirm.setVisibility(View.GONE);
                gotoCartLayout.setVisibility(View.VISIBLE);
                break;
            case STATE_SEARCH_NO_RESULT:
                searchHistoryLayout.setVisibility(View.GONE);
                keywordSuggestLayout.setVisibility(View.GONE);
                filterLayout.setVisibility(View.GONE);
                contentLayout.setVisibility(View.VISIBLE);
                searchResultRefreshLayout.setVisibility(View.VISIBLE);
                filterDetailLayout.setVisibility(View.GONE);

                searchConfirm.setVisibility(View.GONE);
                gotoCartLayout.setVisibility(View.VISIBLE);
                break;
            case STATE_OPEN_FILTER:
                searchHistoryLayout.setVisibility(View.GONE);
                keywordSuggestLayout.setVisibility(View.GONE);
                filterLayout.setVisibility(View.VISIBLE);
                contentLayout.setVisibility(View.VISIBLE);
                searchResultRefreshLayout.setVisibility(View.VISIBLE);
                filterDetailLayout.setVisibility(View.VISIBLE);

                searchConfirm.setVisibility(View.GONE);
                gotoCartLayout.setVisibility(View.VISIBLE);
                break;
        }
    }

}
