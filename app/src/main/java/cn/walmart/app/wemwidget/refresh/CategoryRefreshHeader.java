package cn.walmart.app.wemwidget.refresh;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.constant.SpinnerStyle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import cn.walmart.app.R;

public class CategoryRefreshHeader extends RefreshHeader {

    TextView mRefreshStateTV;

    ImageView mRefreshGifIV;

    LinearLayout ly_refresh_bg;

    public CategoryRefreshHeader(@NonNull Context context) {
        this(context, null);
    }

    public CategoryRefreshHeader(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CategoryRefreshHeader(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        LayoutInflater.from(getContext()).inflate(R.layout.layout_refresh_category_header, this, true);

        mRefreshStateTV = findViewById(R.id.tv_state);

        mRefreshGifIV = findViewById(R.id.iv_refresh);

        ly_refresh_bg = findViewById(R.id.ly_refresh_bg);
    }

    @NonNull
    @Override
    public SpinnerStyle getSpinnerStyle() {
        return SpinnerStyle.Translate;
    }

    @Override
    public void onStateChanged(@NonNull RefreshLayout refreshLayout, @NonNull RefreshState oldState, @NonNull RefreshState newState) {
        super.onStateChanged(refreshLayout, oldState, newState);
        switch (newState) {
            case PullDownToRefresh:
                mRefreshStateTV.setText("下拉 至上一分类");

                Glide.with(getContext()).load(R.mipmap.icon_double_arrow_down).fitCenter().into(mRefreshGifIV);
                break;
            case Refreshing:
                mRefreshStateTV.setText("释放 至上一分类");
                Glide.with(getContext()).load(R.mipmap.icon_double_arrow_up).fitCenter().into(mRefreshGifIV);
                break;
            case ReleaseToRefresh:
                mRefreshStateTV.setText("释放 至上一分类");
                Glide.with(getContext()).load(R.mipmap.icon_double_arrow_up).fitCenter().into(mRefreshGifIV);
                break;
        }
    }

    public void setBgColor(String color){
        ly_refresh_bg.setBackgroundColor(Color.parseColor(color));
    }

}
