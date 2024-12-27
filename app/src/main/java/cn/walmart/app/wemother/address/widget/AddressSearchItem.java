package cn.walmart.app.wemother.address.widget;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import cn.walmart.app.R;
import cn.walmart.app.wemother.address.model.PoiInfo;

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

    public void setPoiInfo(String searchKey, PoiInfo poiInfo) {
        if (mPoiInfo != poiInfo) {
            mPoiInfo = poiInfo;
            String poiItemTitle = mPoiInfo.poiItem.getTitle();
            if (!TextUtils.isEmpty(searchKey)) {
                poiItemTitle = poiItemTitle.replace(searchKey, "<font color='#0787F3'>" + searchKey + "</font>");
            }
            mNameTextView.setText(Html.fromHtml(poiItemTitle));
            mAddressTextView.setText(mPoiInfo.getProvinceName() + mPoiInfo.getCityName() + mPoiInfo.getAdName() + mPoiInfo.poiItem.getSnippet());
            mDistanceTextView.setText(mPoiInfo.distance);

            mNameTextView.setTextColor(mPoiInfo.support ? ContextCompat.getColor(getContext(), R.color.color_333333) : Color
                    .parseColor
                            ("#bababa"));
            mAddressTextView.setTextColor(Color.parseColor(mPoiInfo.support ? "#999999" : "#bababa"));
        }
    }
}
