package cn.walmart.app.address.widget;

import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import cn.walmart.app.R;
import cn.walmart.app.address.fragment.AddressSearchFragment;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.platform.home.selectcity.activities.SelectCityActivity;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.SeaEditText;
import cn.walmart.app.widget.drawable.CornerBorderDrawable;
import cn.walmart.app.widget.listener.OnSingleClickListener;

//店铺地址搜索栏
public class ShopAddressSearchBar extends RelativeLayout {

    //输入框RelativeLayout
    private RelativeLayout edittext_rl;

    //输入框
    private SeaEditText mEditText;

    //尘世选择
    private TextView city_name;

    //搜索按钮
    private TextView mSearchTextView;

    //半透明视图
    private View mTranslucentView;

    //关联的fragment
    private Fragment mFragment;

    //搜索视图fragment容器
    private FrameLayout mFragmentContainer;

    //搜索视图
    private AddressSearchFragment mSearchFragment;

    //是否正在搜索
    private boolean mSearching;

    //设置键盘出现
    private boolean mKeyboardVisible = false;

    //搜索回调
    private AddressSearchFragment.AddressSearchHandler mAddressSearchHandler;

    public ShopAddressSearchBar(@NonNull Context context) {
        super(context);
    }

    public ShopAddressSearchBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ShopAddressSearchBar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setTranslucentView(View translucentView) {
        if (mTranslucentView != translucentView) {
            mTranslucentView = translucentView;
            if (mTranslucentView != null) {
                mTranslucentView.setOnClickListener(new OnSingleClickListener() {
                    @Override
                    public void onSingleClick(View v) {
                        cancelSearch();
                    }
                });
            }
        }
    }

    public void setFragment(Fragment fragment) {
        mFragment = fragment;
    }

    public void setFragmentContainer(FrameLayout fragmentContainer) {
        mFragmentContainer = fragmentContainer;
    }

    public void setKeyboardVisible(boolean keyboardVisible) {
        if (mKeyboardVisible != keyboardVisible) {
            mKeyboardVisible = keyboardVisible;
            if (mKeyboardVisible) {
                if (mTranslucentView != null && StringUtil.isEmpty(mEditText.getText().toString())) {
                    mTranslucentView.setVisibility(VISIBLE);
                }
                mSearchTextView.setVisibility(VISIBLE);
                LayoutParams params = (LayoutParams) mEditText.getLayoutParams();
                params.rightMargin = SizeUtil.pxFormDip(0, getContext());
                mSearching = true;
            } else {
                if (StringUtil.isEmpty(mEditText.getText().toString())) {
                    cancelSearch();
                }
            }
            //mEditText.setCursorVisible(mKeyboardVisible);
        }
    }

    public void setAddressSearchHandler(AddressSearchFragment.AddressSearchHandler addressSearchHandler) {
        mAddressSearchHandler = addressSearchHandler;
    }

    public SeaEditText getEditText() {
        return mEditText;
    }

    //是否可以返回
    public boolean backEnable() {
        if (mSearching) {
            cancelSearch();
            return false;
        }

        return true;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        edittext_rl = findViewById(R.id.edittext_rl);

        mEditText = findViewById(R.id.edit_text);
        //mEditText.setCursorVisible(false);
        mSearchTextView = findViewById(R.id.search_btn);

        /*city_name = findViewById(R.id.city_name);*/

        CornerBorderDrawable.setDrawable(edittext_rl, SizeUtil.pxFormDip(15, getContext()),
                ColorUtil.colorWithAlpha
                        ("#f0f0f0", 0.8f));

        mSearchTextView.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                search();
            }
        });

        /*city_name.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                checkCity();
            }
        });*/

        mEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {

                    search();
                    return true;
                }
                return false;
            }
        });
        mEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                ShopAddressSearchBar.this.afterTextChanged();
            }
        });
    }

    //取消搜索
    private void cancelSearch() {

        mSearching = false;
        if (mTranslucentView != null) {
            mTranslucentView.setVisibility(GONE);
        }

        if (mFragmentContainer != null) {
            mFragmentContainer.setVisibility(GONE);
        }

        AppUtil.hideSoftInputMethod(getContext(), mEditText);
        mEditText.setText("");
        mSearchTextView.setVisibility(GONE);
        LayoutParams params = (LayoutParams) mEditText.getLayoutParams();
        params.rightMargin = SizeUtil.pxFormDip(15, getContext());
    }

    /*public void checkCity() {
        getContext().startActivity(new Intent(getContext(), SelectCityActivity.class));
    }*/

    //搜索
    public void search() {
        if (mEditText == null) return;
        String text = mEditText.getText().toString();
        if (StringUtil.isEmpty(text)) {
            ToastUtil.alert(getContext(), "请输入搜索关键字");
            return;
        }

        if (mSearchFragment != null) {
            mSearchFragment.setSearchKey(text);
            mSearchFragment.search();
        }
    }

    //文字输入改变
    private void afterTextChanged() {
        String text = mEditText.getText().toString();
        String selectCity = ShareInfo.getInstance().getSelectCity();
        if (TextUtils.isEmpty(selectCity) && !TextUtils.isEmpty(text)) {
            ToastUtil.alertCenter(getContext(), "请先选择收货城市 ");
            mFragmentContainer.setVisibility(INVISIBLE);
            return;
        }
        if (mSearchFragment == null) {
            mSearchFragment = new AddressSearchFragment(mFragment.getContext());
            mSearchFragment.setSearchBar(this);
            mSearchFragment.setAddressSearchHandler(mAddressSearchHandler);
            FragmentTransaction transaction = mFragment.getChildFragmentManager().beginTransaction();
            transaction.add(mFragmentContainer.getId(), mSearchFragment);
            transaction.commitAllowingStateLoss();
        }
        mSearchFragment.setSearchKey(text);
        mSearchFragment.search();

        mFragmentContainer.setVisibility(StringUtil.isEmpty(text) ? INVISIBLE : VISIBLE);
    }
}
