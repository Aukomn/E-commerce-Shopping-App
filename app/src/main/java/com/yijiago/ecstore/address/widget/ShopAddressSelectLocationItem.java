package com.yijiago.ecstore.address.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.utils.ViewUtil;
import com.yijiago.ecstore.widget.listener.OnSingleClickListener;

//店铺地址选择定位item
public class ShopAddressSelectLocationItem extends RelativeLayout {

    //标题
    private TextView mTitleTextView;

    //其他信息
    private TextView mOtherTextView;

    //刷新
    private TextView mRefreshImageView;

    //是否可以选择
    private boolean mSelectEnable = false;

    //是否不在服务范围内
    private boolean mOutside = false;

    //是否可以点击
    private boolean mClickEnable = true;

    public ShopAddressSelectLocationItem(Context context) {
        super(context);
    }

    public ShopAddressSelectLocationItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ShopAddressSelectLocationItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public TextView getRefreshImageView() {
        return mRefreshImageView;
    }

    public TextView getTitleTextView() {
        return mTitleTextView;
    }

    public boolean isSelectEnable() {
        return mSelectEnable;
    }

    public boolean isOutside() {
        return mOutside;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mTitleTextView = findViewById(R.id.title);
        mOtherTextView = findViewById(R.id.other);
        mRefreshImageView = findViewById(R.id.try_again);
        mOtherTextView.setClickable(false);
        mOtherTextView.setText("");
        mOtherTextView.setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                LocationManager.getInstance().openAppSettings();
            }
        });
    }

    //没有店铺
    public void noShop() {
        mSelectEnable = false;
        mOutside = true;
        mOtherTextView.setText("附近暂无服务门店");
        mOtherTextView.setClickable(false);
        mOtherTextView.setTextColor(Color.parseColor("#666666"));
        mOtherTextView.setTextSize(11);
        mOtherTextView.setVisibility(INVISIBLE);
        setClickEnable(true);
    }

    //没有定位权限
    public void locationPermissionDenied() {
        mSelectEnable = false;
        mOutside = false;
        mTitleTextView.setText("定位服务未开启");
        mOtherTextView.setText("去开启");
        mOtherTextView.setClickable(true);
        mOtherTextView.setTextColor(Color.parseColor("#fe0f1a"));
        mOtherTextView.setTextSize(12);
        mOtherTextView.setVisibility(INVISIBLE);
        setClickEnable(false);
    }

    //其他
    public void other() {
        mSelectEnable = true;
        mOutside = false;
        mOtherTextView.setText("");
        mOtherTextView.setVisibility(INVISIBLE);
        setClickEnable(true);
    }

    //定位失败
    public void locateFail() {
        mSelectEnable = false;
        mOutside = false;
        mTitleTextView.setText("定位失败");
        mOtherTextView.setText("");
        mOtherTextView.setVisibility(INVISIBLE);
        setClickEnable(false);
    }

    //定位中
    public void locating() {
        mSelectEnable = false;
        mOutside = false;
        mTitleTextView.setText("定位中...");
        mOtherTextView.setText("");
        mOtherTextView.setVisibility(INVISIBLE);
        setClickEnable(false);
    }

    //设置是否可以点击
    private void setClickEnable(boolean enable) {
        if (mClickEnable != enable) {
            mClickEnable = enable;
            if (mClickEnable) {
                ViewUtil.setBackground(ContextCompat.getDrawable(getContext(),
                        R.drawable.list_view_gray_selector), this);
            } else {
                setBackgroundColor(Color.WHITE);
            }
        }
    }
}
