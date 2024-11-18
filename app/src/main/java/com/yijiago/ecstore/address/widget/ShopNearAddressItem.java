package com.yijiago.ecstore.address.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.SizeUtil;

//店铺附近地址
public class ShopNearAddressItem extends FrameLayout {

    //标题
    private TextView mTitleTextView;

    //分割线
    private View mDivider;

    //是否可以选中
    private boolean mSelectEnable = true;

    //是否是最后一个
    private boolean mLast = false;

    public ShopNearAddressItem(@NonNull Context context) {
        super(context);
    }

    public ShopNearAddressItem(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ShopNearAddressItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public TextView getTitleTextView() {
        return mTitleTextView;
    }

    public void setSelectEnable(boolean selectEnable) {
        if (mSelectEnable != selectEnable) {
            mSelectEnable = selectEnable;
            mTitleTextView.setTextColor(mSelectEnable ? ContextCompat.getColor(getContext(), R.color.color_333333) : Color
                    .parseColor
                            ("#adadad"));
        }
    }

    public void setLast(boolean last) {
        if (mLast != last) {
            mLast = last;
            LayoutParams params = (LayoutParams) mDivider.getLayoutParams();
            params.leftMargin = SizeUtil.pxFormDip(mLast ? 0 : 15, getContext());
        }
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mTitleTextView = findViewById(R.id.title);
        mDivider = findViewById(R.id.divider);
    }
}
