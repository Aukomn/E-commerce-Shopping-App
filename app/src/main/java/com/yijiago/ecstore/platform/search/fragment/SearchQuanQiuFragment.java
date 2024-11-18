package com.yijiago.ecstore.platform.search.fragment;

import android.os.Bundle;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

/**
 * 搜索结果全球购展示fragment
 */
public class SearchQuanQiuFragment extends BaseFragment {

    private static final String EXTRA_KEY_WORD = "keyword";

    public static SearchQuanQiuFragment newInstance(String keyword) {
        SearchQuanQiuFragment fragment = new SearchQuanQiuFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_search_all;
    }
}
