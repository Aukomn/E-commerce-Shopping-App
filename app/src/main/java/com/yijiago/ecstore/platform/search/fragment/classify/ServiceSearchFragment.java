package com.yijiago.ecstore.platform.search.fragment.classify;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.search.event.RefreshSearchResultEvent;
import com.yijiago.ecstore.platform.search.fragment.SearchAllFragment;
import com.yijiago.ecstore.platform.search.fragment.SearchYouXuanFragment;

import org.greenrobot.eventbus.EventBus;

import butterknife.BindView;
import butterknife.OnClick;

public class ServiceSearchFragment extends BaseFragment {

    private SearchYouXuanFragment fragment;
    @BindView(R.id.et_keyword)
    EditText et_keyword;

    @Override
    protected int getLayoutId() {
        return R.layout.daojia_search;
    }

    public static ServiceSearchFragment newInstance(){
        ServiceSearchFragment fragment = new ServiceSearchFragment();
        return fragment;
    }

    public static ServiceSearchFragment newInstance(String keyword){
        ServiceSearchFragment fragment = new ServiceSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString("keyword", keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static ServiceSearchFragment newInstance(String keyword,String categoryId){
        ServiceSearchFragment fragment = new ServiceSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString("keyword", keyword);
        bundle.putString("categoryId", categoryId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        String keyword = getArguments().getString("keyword");
        String categoryId = getArguments().getString("categoryId","");
        fragment = SearchYouXuanFragment.newInstance(categoryId,keyword);
        loadRootFragment(R.id.fl_container, fragment);

        et_keyword.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String string = et_keyword.getText().toString();
//                    if (!TextUtils.isEmpty(string)){
//                        EventBus.getDefault().post(new RefreshSearchResultEvent(string));
//                    }
                    EventBus.getDefault().post(new RefreshSearchResultEvent(string));
                    return true;
                }
                return false;
            }
        });
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view){
        switch (view.getId()){
            case R.id.iv_goback:
                pop();
                break;
        }
    }
}
