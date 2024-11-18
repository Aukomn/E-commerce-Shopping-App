package com.yijiago.ecstore.platform.search.fragment.classify;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.search.event.RefreshSearchResultEvent;
import com.yijiago.ecstore.platform.search.fragment.SearchAllFragment;
import com.yijiago.ecstore.platform.search.fragment.SearchJiSuFragment;

import org.greenrobot.eventbus.EventBus;

import butterknife.BindView;
import butterknife.OnClick;

public class GlobalSearchFragment extends BaseFragment {

    private SearchAllFragment fragment;
    @BindView(R.id.et_keyword)
    EditText et_keyword;

    @Override
    protected int getLayoutId() {
        return R.layout.daojia_search;
    }

    public static GlobalSearchFragment newInstance(String keyword, String storeId){
        GlobalSearchFragment fragment = new GlobalSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString("keyword", keyword);
        bundle.putString("fromId", storeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static GlobalSearchFragment newInstance(String keyword, String storeId,boolean isGlobal,boolean isJinXuan){
        GlobalSearchFragment fragment = new GlobalSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString("keyword", keyword);
        bundle.putString("fromId", storeId);
        bundle.putBoolean("isGlobal", isGlobal);
        bundle.putBoolean("isJinXuan", isJinXuan);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static GlobalSearchFragment newInstance(String keyword, String storeId,String navCategoryIds,boolean isGlobal,boolean isJinXuan){
        GlobalSearchFragment fragment = new GlobalSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString("keyword", keyword);
        bundle.putString("fromId", storeId);
        bundle.putString("navCategoryIds", navCategoryIds);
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
        String storeId = getArguments().getString("fromId");
        boolean isJinXuan = getArguments().getBoolean("isJinXuan",false);
        boolean isGlobal = getArguments().getBoolean("isGlobal",false);
        String navCategoryIds = getArguments().getString("navCategoryIds");
        et_keyword.setText(keyword);
        if (!TextUtils.isEmpty(storeId)) {
            fragment = SearchAllFragment.newInstanceStore(storeId, keyword, false);
        }else {
            fragment = SearchAllFragment.newInstance(navCategoryIds, keyword, isGlobal,isJinXuan);
        }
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
