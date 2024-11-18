package com.yijiago.ecstore.address.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.model.PoiInfo;

//地址搜索列表item
public class AddressSearchItem extends RelativeLayout {

    //名称
    private TextView mNameTextView;

    //地址
    private TextView mAddressTextView;

    //距离
    private TextView mDistanceTextView;

    //分割线
    private View mDivider;

    //地址信息
    private PoiInfo mPoiInfo;

    public AddressSearchItem(Context context) {
        super(context);
    }

    public AddressSearchItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public AddressSearchItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mNameTextView = findViewById(R.id.name);
        mAddressTextView = findViewById(R.id.address);
        mDistanceTextView = findViewById(R.id.distance);
        mDivider = findViewById(R.id.divider);
    }

    public void setPoiInfo(PoiInfo poiInfo) {
        if (mPoiInfo != poiInfo) {
            mPoiInfo = poiInfo;
            mNameTextView.setText(mPoiInfo.poiItem.getTitle());
            mAddressTextView.setText(mPoiInfo.poiItem.getSnippet());
            mDistanceTextView.setText(mPoiInfo.distance);

            mNameTextView.setTextColor(mPoiInfo.support ? ContextCompat.getColor(getContext(), R.color.color_333333) : Color
                    .parseColor
                            ("#bababa"));
            mAddressTextView.setTextColor(Color.parseColor(mPoiInfo.support ? "#999999" : "#bababa"));
        }
    }
}
