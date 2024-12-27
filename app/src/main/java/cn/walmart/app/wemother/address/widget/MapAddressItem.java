package cn.walmart.app.wemother.address.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import cn.walmart.app.R;
import cn.walmart.app.wemother.address.model.PoiInfo;

//地图地址item
public class MapAddressItem extends RelativeLayout {

    //地址
    private TextView mAddressTextView;

    //标题
    private TextView mTitleTextView;

    //当前位置
    private TextView mCurrentTextView;

    //图标
    private ImageView mImageView;

    //不在服务范围内
    private View mOutsideView;

    //分割线
    private View mDivider;

    //地址信息
    private PoiInfo mPoiInfo;

    //是否是当前
    private boolean mCurrent = true;

    public MapAddressItem(Context context) {
        super(context);
    }

    public MapAddressItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MapAddressItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mTitleTextView = findViewById(R.id.title);
        mAddressTextView = findViewById(R.id.address);
        mCurrentTextView = findViewById(R.id.current);
        mImageView = findViewById(R.id.icon);
        mDivider = findViewById(R.id.divider);
        mOutsideView = findViewById(R.id.outside);
    }

    public void setCurrent(boolean current) {
        if (mCurrent != current) {
            mCurrent = current;
            mTitleTextView.setTextColor(mCurrent ? Color.parseColor("#ff2832") : ContextCompat.getColor(getContext()
                    , R.color.color_333333));
            mAddressTextView.setTextColor(Color.parseColor(mCurrent ? "#ff2832" : "#666666"));
            mImageView.setImageResource(mCurrent ? R.mipmap.map_red_min : R.mipmap.map_gray_min);
            mCurrentTextView.setText(mCurrent ? "当前位置" : "");
        }
    }

    public void setPoiInfo(PoiInfo poiInfo) {
        if (mPoiInfo != poiInfo) {
            mPoiInfo = poiInfo;
            mTitleTextView.setText(mPoiInfo.poiItem.getTitle());
            mAddressTextView.setText(mPoiInfo.poiItem.getSnippet());
            mOutsideView.setVisibility(mPoiInfo.support || mCurrent ? INVISIBLE : VISIBLE);
        }
    }
}
